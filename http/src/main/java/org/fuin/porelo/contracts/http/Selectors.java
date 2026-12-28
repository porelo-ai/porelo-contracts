package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * The selectors a server's connections wait with, used again by the next connection: Java makes and
 * deletes a file for each one on Windows, and when those files are slow, connections that come
 * faster take every place of the server.
 */
final class Selectors implements AutoCloseable {

    /** Opens a selector. */
    @FunctionalInterface
    interface Opener {
        Selector open() throws IOException;
    }

    /** The most kept for later; what a crowd of connections gives back beyond that is closed. */
    private static final int MOST_IDLE = 32;

    private final Opener opener;

    /** Guarded by this. */
    private final Deque<Selector> idle = new ArrayDeque<>();

    /** Guarded by this. */
    private boolean closed;

    Selectors(final Opener opener) {
        this.opener = opener;
    }

    /**
     * Gives a selector nobody else uses.
     *
     * @return One with no channel.
     * @throws UncheckedIOException If the system gives none: never taken for a peer that went,
     *     which nobody would hear of.
     */
    Selector take() {
        synchronized (this) {
            final Selector kept = idle.pollLast();
            if (kept != null) {
                return kept;
            }
        }
        try {
            return opener.open();
        } catch (final IOException ex) {
            throw new UncheckedIOException("No selector to wait on a connection with", ex);
        }
    }

    /**
     * Takes a selector back on which nobody waits any more, and frees its channel, which it holds
     * open until then.
     */
    void giveBack(final Selector selector) {
        try {
            selector.keys().forEach(SelectionKey::cancel);
            // Drops the cancelled keys, and a wake-up nobody waited for.
            selector.selectNow();
            selector.selectedKeys().clear();
            synchronized (this) {
                if (!closed && idle.size() < MOST_IDLE && selector.keys().isEmpty()) {
                    idle.addLast(selector);
                    return;
                }
            }
        } catch (final IOException ex) {
            // It is of no more use.
        }
        end(selector);
    }

    /** Closes those nobody uses; one given back later is closed then. */
    @Override
    public void close() {
        synchronized (this) {
            closed = true;
            idle.forEach(Selectors::end);
            idle.clear();
        }
    }

    private static void end(final Selector selector) {
        try {
            selector.close();
        } catch (final IOException ex) {
            // Nothing is left to do with it.
        }
    }
}
