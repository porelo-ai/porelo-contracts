package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.CancelledKeyException;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.ClosedSelectorException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;
import org.jspecify.annotations.Nullable;

/**
 * One connection of a client. The channel never blocks, since a Unix socket has no timeout of its
 * own: every wait is on the selector, within the call's limits, and ends when the connection is
 * closed from another thread.
 */
final class ClientConnection extends Incoming implements AutoCloseable {

    /** The most bytes handed to the kernel at once, which the JDK copies outside the heap. */
    private static final int PIECE = 128 * 1024;

    private final SocketChannel channel;

    private final Selector selector;

    private final SelectionKey key;

    private final ByteBuffer reading = ByteBuffer.allocate(16 * 1024);

    private @Nullable Deadline deadline;

    /** What may still come of the last answer, behind the event that ended it. */
    private @Nullable EventReader unfinished;

    ClientConnection(final SocketChannel channel) throws IOException {
        this.channel = channel;
        this.selector = Selector.open();
        try {
            channel.configureBlocking(false);
            this.key = channel.register(selector, 0);
        } catch (final IOException | RuntimeException ex) {
            selector.close();
            throw ex;
        }
    }

    /** Has every wait from now on end with a call's limits. */
    void within(final Deadline limits) {
        this.deadline = limits;
    }

    /** Leaves the end of a stream to be looked for before the next call. */
    void endsWith(final EventReader events) {
        this.unfinished = events;
    }

    /**
     * Tells whether a call can be written: the server has not closed the connection, and nothing
     * stands in it that no call asked for.
     */
    boolean usable() {
        try {
            final EventReader events = unfinished;
            if (events != null) {
                if (!events.endedCleanly()) {
                    return false;
                }
                unfinished = null;
            }
            return buffer().size() == 0 && fill(false) == 0;
        } catch (final IOException ex) {
            return false;
        }
    }

    /**
     * Writes a request.
     *
     * @param bytes The request.
     * @param written Told how much the kernel took, part by part.
     * @throws IOException If it cannot be written, or not in time.
     */
    void write(final byte[] bytes, final IntConsumer written) throws IOException {
        int at = 0;
        while (at < bytes.length) {
            final int part =
                    channel.write(ByteBuffer.wrap(bytes, at, Math.min(PIECE, bytes.length - at)));
            if (part == 0) {
                await(SelectionKey.OP_WRITE);
            } else {
                at += part;
                written.accept(part);
            }
        }
    }

    @Override
    int fill(final boolean wait) throws IOException {
        while (true) {
            // What is there is read before the clock is looked at, so an answer that came in time
            // is never refused because this thread was scheduled late.
            reading.clear();
            final int read = channel.read(reading);
            if (read > 0) {
                buffer().append(reading.array(), 0, read);
            }
            if (read != 0 || !wait) {
                return read;
            }
            await(SelectionKey.OP_READ);
        }
    }

    /** Ends a call whose limits are over, for a peer that sends without end what is no answer. */
    void checkTheTime() throws IOException {
        final Deadline limits = deadline;
        if (limits != null) {
            limits.left();
        }
    }

    private void await(final int operation) throws IOException {
        final Deadline limits = deadline;
        final long left = limits == null ? Deadline.LONGEST : limits.left();
        if (Thread.currentThread().isInterrupted()) {
            // A select returns at once for an interrupted thread: it would spin until the limit.
            throw new InterruptedIOException("Interrupted while waiting for the server");
        }
        try {
            key.interestOps(operation);
            selector.select(Math.max(1, TimeUnit.NANOSECONDS.toMillis(left + 999_999)));
            selector.selectedKeys().clear();
        } catch (final ClosedSelectorException | CancelledKeyException ex) {
            final ClosedChannelException closed = new ClosedChannelException();
            closed.initCause(ex);
            throw closed;
        }
    }

    /** Closes the connection, from any thread: a wait on another one ends at once. */
    @Override
    public void close() {
        try {
            channel.close();
        } catch (final IOException ex) {
            // Nothing is left to do with it.
        }
        try {
            // Also what ends the wait, and what frees the channel registered with it.
            selector.close();
        } catch (final IOException ex) {
            // Nothing is left to do with it.
        }
    }
}
