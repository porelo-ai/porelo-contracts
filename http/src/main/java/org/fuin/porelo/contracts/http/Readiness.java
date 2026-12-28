package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;

/**
 * Waits until a channel that does not block can be read, or written: a selector for each direction,
 * so one thread may wait to read while another waits to write. In one direction one thread waits at
 * a time.
 */
final class Readiness implements AutoCloseable {

    private final Selectors selectors;

    private final Selector selector;

    /** Whether a thread waits, which then gives the selector back. Guarded by this. */
    private boolean waiting;

    /** Guarded by this. */
    private boolean closed;

    /**
     * Registers a channel, which must not block.
     *
     * @param selectors Where the selector comes from and goes back to.
     * @param channel The channel.
     * @param operation What to wait for, of {@link SelectionKey}.
     * @throws ClosedChannelException If the channel is closed.
     * @throws UncheckedIOException If the system gives no selector.
     */
    Readiness(final Selectors selectors, final SocketChannel channel, final int operation)
            throws ClosedChannelException {
        this.selectors = selectors;
        this.selector = selectors.take();
        try {
            channel.register(selector, operation);
        } catch (final ClosedChannelException | RuntimeException ex) {
            selectors.giveBack(selector);
            throw ex;
        }
    }

    /**
     * Waits without a limit; also returns when the thread is interrupted, whose status stays.
     *
     * @throws ClosedChannelException If this was closed, meanwhile too.
     * @throws UncheckedIOException If the system cannot wait.
     */
    void await() throws ClosedChannelException {
        synchronized (this) {
            if (closed) {
                throw new ClosedChannelException();
            }
            waiting = true;
        }
        try {
            selector.select();
            selector.selectedKeys().clear();
        } catch (final IOException ex) {
            throw new UncheckedIOException("The wait on a connection failed", ex);
        } finally {
            final boolean ended;
            synchronized (this) {
                waiting = false;
                ended = closed;
            }
            if (ended) {
                selectors.giveBack(selector);
            }
        }
        synchronized (this) {
            if (closed) {
                throw new ClosedChannelException();
            }
        }
    }

    /** Ends a wait on another thread, and frees the channel, which a selector holds open. */
    @Override
    public void close() {
        synchronized (this) {
            if (closed) {
                return;
            }
            closed = true;
            if (waiting) {
                selector.wakeup();
                return;
            }
        }
        selectors.giveBack(selector);
    }
}
