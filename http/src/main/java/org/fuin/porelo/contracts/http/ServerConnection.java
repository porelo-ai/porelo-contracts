package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import org.jspecify.annotations.Nullable;

/**
 * One connection of a server: its calls are read and answered on one thread, and a watched call's
 * caller is read meanwhile on another. What a caller sends ahead while a call runs is kept up to a
 * bound.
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

    private final Object callLock = new Object();

    /** Whether a call is under way. Guarded by callLock. */
    private boolean calling;

    /** Whether the server has closed. Guarded by callLock. */
    private boolean ending;

    ServerConnection(final SocketChannel channel, final int mostAhead) {
        this.channel = channel;
        this.mostAhead = mostAhead;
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
            at += channel.write(ByteBuffer.wrap(bytes, at, Math.min(PIECE, length - at)));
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
        } while (channel.read(reading) >= 0);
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
        return readInto(reading);
    }

    private int readInto(final ByteBuffer into) throws IOException {
        into.clear();
        final int read = channel.read(into);
        if (read > 0) {
            buffer().append(into.array(), 0, read);
        }
        return read;
    }

    private boolean tooFarAhead() {
        return buffer().size() > mostAhead;
    }

    /**
     * Tells whether the peer has closed its side, without waiting: what it sent meanwhile is kept
     * for the next call. A peer that sends more ahead than a call may have is taken for gone.
     *
     * <p>Only on this connection's one thread: it switches the channel to non-blocking for one
     * read.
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
            channel.configureBlocking(false);
            try {
                return readInto(reading) < 0 || tooFarAhead();
            } finally {
                channel.configureBlocking(true);
            }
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
                ended = readInto(watched) < 0;
            } while (readsOn(ended));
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
    }
}
