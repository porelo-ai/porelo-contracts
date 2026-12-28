package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedByInterruptException;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * One connection of a server: its calls are read and answered on one thread, and a watched call's
 * caller is read meanwhile on another. What a caller sends ahead while a call runs is kept up to a
 * bound.
 *
 * <p>Where a connection waits by a selector, its channel never blocks: on Windows a blocking read
 * of a Unix socket is now and then never told that the peer closed, while a selector is, so such a
 * connection would be held for good.
 */
final class ServerConnection extends Incoming implements AutoCloseable {

    /** The most bytes handed to the kernel at once, which the JDK copies outside the heap. */
    private static final int PIECE = 128 * 1024;

    private final SocketChannel channel;

    /** The most bytes kept of what a caller sends ahead. */
    private final int mostAhead;

    private final ByteBuffer reading = ByteBuffer.allocate(16 * 1024);

    private final Object watchLock = new Object();

    /**
     * The one thread that reads the peer while a watched call runs, and that may still be in its
     * last read after the call ended: the channel is read here only once it has ended, and a
     * watched call that follows takes it on, so no two reads share the channel. Guarded by
     * watchLock.
     */
    private @Nullable Thread watching;

    /** Whether that thread has ended its last read and reads no more. Guarded by watchLock. */
    private boolean watchDone;

    /** The watch of the call that runs now, which the thread tells. Guarded by watchLock. */
    private @Nullable CallerWatch listening;

    /** What it waits with, or {@code null} where the channel's own calls wait. */
    private final @Nullable Selectors selectors;

    private final Object waitLock = new Object();

    /**
     * Waits for what the peer sends. Made at the first wait, since a selector may have to be
     * opened. Guarded by waitLock.
     */
    private @Nullable Readiness readable;

    /** Waits for room to write, made at the first wait. Guarded by waitLock. */
    private @Nullable Readiness writable;

    /** Whether this was closed. Guarded by waitLock. */
    private boolean closed;

    private final Object callLock = new Object();

    /** Whether a call is under way. Guarded by callLock. */
    private boolean calling;

    /** Whether the server has closed. Guarded by callLock. */
    private boolean ending;

    /**
     * Takes a connection on.
     *
     * @param channel The connection, which is closed when this fails.
     * @param mostAhead The most bytes kept of what a caller sends ahead.
     * @param selectors What it waits with, the channel then never blocking, or {@code null} to wait
     *     in the channel's own calls.
     * @throws IOException If the connection is closed already.
     */
    ServerConnection(
            final SocketChannel channel, final int mostAhead, final @Nullable Selectors selectors)
            throws IOException {
        this.channel = channel;
        this.mostAhead = mostAhead;
        this.selectors = selectors;
        if (selectors != null) {
            try {
                channel.configureBlocking(false);
            } catch (final IOException | RuntimeException ex) {
                channel.close();
                throw ex;
            }
        }
    }

    /**
     * Marks the call just read as under way.
     *
     * @return Whether it is to be answered: not once the server has closed.
     */
    boolean begin() {
        synchronized (callLock) {
            calling = !ending;
            return calling;
        }
    }

    /**
     * Marks the call as over.
     *
     * @return Whether the connection serves another one.
     */
    boolean end() {
        synchronized (callLock) {
            calling = false;
            return !ending;
        }
    }

    /** Ends the connection now when no call is under way, else once that call is over. */
    void endAfterItsCall() {
        synchronized (callLock) {
            ending = true;
            if (calling) {
                return;
            }
        }
        close();
    }

    /** Writes bytes, waiting as long as the peer takes. */
    void write(final byte[] bytes, final int length) throws IOException {
        int at = 0;
        while (at < length) {
            endIfInterrupted();
            final int part =
                    channel.write(ByteBuffer.wrap(bytes, at, Math.min(PIECE, length - at)));
            if (part == 0) {
                toWrite().await();
            }
            at += part;
        }
    }

    private Readiness toRead() throws IOException {
        synchronized (waitLock) {
            if (readable == null) {
                readable = readiness(SelectionKey.OP_READ);
            }
            return readable;
        }
    }

    private Readiness toWrite() throws IOException {
        synchronized (waitLock) {
            if (writable == null) {
                writable = readiness(SelectionKey.OP_WRITE);
            }
            return writable;
        }
    }

    /** Only with the waitLock held, so none is made behind the close. */
    private Readiness readiness(final int operation) throws IOException {
        if (closed) {
            throw new ClosedChannelException();
        }
        return new Readiness(Objects.requireNonNull(selectors), channel, operation);
    }

    /** Reads what the peer sends, waiting for it. */
    private int read(final ByteBuffer into) throws IOException {
        while (true) {
            endIfInterrupted();
            final int read = channel.read(into);
            if (read != 0 || selectors == null) {
                return read;
            }
            toRead().await();
        }
    }

    /**
     * Ends the connection of an interrupted thread, as a channel that blocks does by itself: a
     * selector returns at once for it, so it would spin.
     */
    private void endIfInterrupted() throws IOException {
        if (selectors != null && Thread.currentThread().isInterrupted()) {
            close();
            throw new ClosedByInterruptException();
        }
    }

    /**
     * Ends the answers and reads what the peer still sends until it closes, keeping nothing:
     * Windows takes back an answer not read yet when the connection closes with bytes unread. Until
     * then it takes a connection's place, as an idle one does, and ends with the server.
     */
    void readAway() throws IOException {
        channel.shutdownOutput();
        do {
            reading.clear();
        } while (read(reading) >= 0);
    }

    @Override
    int fill(final boolean wait) throws IOException {
        if (!wait) {
            throw new UnsupportedOperationException("A server waits for its calls");
        }
        final Thread watched = watcher();
        if (watched != null) {
            // Its read returns with what the peer sends next, or with the peer's end.
            try {
                watched.join();
            } catch (final InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new InterruptedIOException("Interrupted while waiting for a call");
            }
            joined(watched);
            // The buffer is looked at again before the channel is read here.
            return 1;
        }
        reading.clear();
        return kept(reading, read(reading));
    }

    /** Keeps what a read brought, and gives how much that was. */
    private int kept(final ByteBuffer from, final int read) {
        if (read > 0) {
            buffer().append(from.array(), 0, read);
        }
        return read;
    }

    private int readWhatIsThere() throws IOException {
        reading.clear();
        if (selectors != null) {
            return kept(reading, channel.read(reading));
        }
        channel.configureBlocking(false);
        try {
            return kept(reading, channel.read(reading));
        } finally {
            channel.configureBlocking(true);
        }
    }

    private boolean tooFarAhead() {
        return buffer().size() > mostAhead;
    }

    /**
     * Tells whether the peer has closed its side, without waiting: what it sent meanwhile is kept
     * for the next call. A peer that sends more ahead than a call may have is taken for gone.
     *
     * <p>Only on this connection's one thread: it switches a channel that blocks to non-blocking
     * for one read.
     *
     * @return {@code true} once the peer has closed, or the connection cannot be read any more.
     */
    boolean peerGone() {
        if (tooFarAhead()) {
            return true;
        }
        synchronized (watchLock) {
            if (watching != null) {
                if (!watchDone) {
                    // Its read under way says when the peer goes; until then it is there.
                    return false;
                }
                watching = null;
            }
        }
        try {
            return readWhatIsThere() < 0 || tooFarAhead();
        } catch (final IOException ex) {
            return true;
        }
    }

    /**
     * Has the peer read on a thread of its own while a call runs on this connection's thread, which
     * then only writes, and tells the call's watch when the peer ends. The thread of an earlier
     * call still in its last read is taken on, never joined by a second one.
     *
     * @param watch The watch of the call that runs now.
     */
    void watchFor(final CallerWatch watch) {
        synchronized (watchLock) {
            listening = watch;
            if (watching == null || watchDone) {
                watchDone = false;
                watching = ServingThreads.start("porelo-http-caller-watch", this::watchPeer);
            }
        }
    }

    /**
     * Ends the telling of a call's watch: the reading thread ends with its read under way.
     *
     * @param watch The watch of the call that ended.
     */
    void unwatch(final CallerWatch watch) {
        synchronized (watchLock) {
            if (listening == watch) {
                listening = null;
            }
        }
    }

    private void watchPeer() {
        // A buffer of its own, so this read never shares one with the connection's thread.
        final ByteBuffer watched = ByteBuffer.allocate(8192);
        try {
            boolean ended;
            do {
                watched.clear();
                ended = kept(watched, read(watched)) < 0;
            } while (readsOn(ended));
        } catch (final UncheckedIOException ex) {
            // The system cannot wait, which says nothing of the caller: its call runs on unwatched,
            // and the read of the next one says what is wrong.
            synchronized (watchLock) {
                watchDone = true;
            }
        } catch (final IOException | RuntimeException ex) {
            // A connection that cannot be read any more has no caller left to answer.
            readsOn(true);
        }
    }

    /**
     * Decides after one read whether the watch reads on: only while a call runs, the peer is there
     * and less is kept than one call may have. Past that bound it reads no more and the peer counts
     * as gone; calls it sends ahead within the bound stay kept for later.
     */
    private boolean readsOn(final boolean ended) {
        final @Nullable CallerWatch told;
        synchronized (watchLock) {
            if (!ended && listening != null && !tooFarAhead()) {
                return true;
            }
            watchDone = true;
            // Nothing reads on, so nothing would say when it goes: it counts as gone, as peerGone
            // says.
            told = ended || tooFarAhead() ? listening : null;
        }
        // Outside the lock: a watch's end takes its own lock first, then this one.
        if (told != null) {
            told.gone();
        }
        return false;
    }

    private @Nullable Thread watcher() {
        synchronized (watchLock) {
            return watching;
        }
    }

    private void joined(final Thread watched) {
        synchronized (watchLock) {
            if (watching == watched) {
                watching = null;
            }
        }
    }

    @Override
    public void close() {
        try {
            channel.close();
        } catch (final IOException ex) {
            // Nothing is left to do with it.
        }
        // After the channel, which a selector still holds open: this ends the waits and frees it.
        synchronized (waitLock) {
            closed = true;
            if (readable != null) {
                readable.close();
            }
            if (writable != null) {
                writable.close();
            }
        }
    }
}
