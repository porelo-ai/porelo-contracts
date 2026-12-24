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

    private final SocketChannel channel;

    private final Selector selector;

    private final SelectionKey key;

    private final ByteBuffer reading = ByteBuffer.allocate(16 * 1024);

    private @Nullable Deadline deadline;

    /** Whether the last request was not sent whole, so the server may have closed on the rest. */
    private boolean unsent;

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
     * Writes a request to its end, or until the server says something, or ends, while there is no
     * room for more: it may have refused the request and read no further.
     *
     * @param request The request, which knows whether it was sent whole.
     * @param written Told how much the kernel took, part by part.
     * @throws IOException If it cannot be written, or not in time.
     */
    void write(final Outgoing request, final IntConsumer written) throws IOException {
        unsent = true;
        while (!request.whole()) {
            final int part = channel.write(request.next());
            if (part > 0) {
                written.accept(part);
                if (!request.whole()) {
                    // Also when there is always room: an upload never quiet has an end too.
                    checkTheTime();
                }
            } else {
                if (buffer().size() > 0 || fill(false) != 0) {
                    return;
                }
                await(SelectionKey.OP_WRITE | SelectionKey.OP_READ);
            }
        }
        unsent = false;
    }

    @Override
    int fill(final boolean wait) throws IOException {
        while (true) {
            // What is there is read before the clock is looked at, so an answer that came in time
            // is never refused because this thread was scheduled late.
            reading.clear();
            final int read = received();
            if (read > 0) {
                buffer().append(reading.array(), 0, read);
            }
            if (read != 0 || !wait) {
                return read;
            }
            await(SelectionKey.OP_READ);
        }
    }

    /**
     * Reads what is there. A server that closed on a request it did not read to its end resets the
     * connection, which here ends what it said as a close does.
     */
    private int received() throws IOException {
        try {
            return channel.read(reading);
        } catch (final IOException ex) {
            if (unsent && channel.isOpen()) {
                return -1;
            }
            throw ex;
        }
    }

    /**
     * Ends a call that never has to wait, once its limits are over or its thread is interrupted.
     */
    void checkTheTime() throws IOException {
        uninterrupted();
        final Deadline limits = deadline;
        if (limits != null) {
            limits.left();
        }
    }

    private void await(final int operations) throws IOException {
        final Deadline limits = deadline;
        final long left = limits == null ? Deadline.LONGEST : limits.left();
        // A select returns at once for an interrupted thread: it would spin until the limit.
        uninterrupted();
        try {
            key.interestOps(operations);
            selector.select(Math.max(1, TimeUnit.NANOSECONDS.toMillis(left + 999_999)));
            selector.selectedKeys().clear();
        } catch (final ClosedSelectorException | CancelledKeyException ex) {
            final ClosedChannelException closed = new ClosedChannelException();
            closed.initCause(ex);
            throw closed;
        }
    }

    private static void uninterrupted() throws InterruptedIOException {
        if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedIOException("Interrupted during the call");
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
