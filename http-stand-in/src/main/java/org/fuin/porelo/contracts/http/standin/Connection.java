package org.fuin.porelo.contracts.http.standin;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedByInterruptException;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.ClosedSelectorException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;

/**
 * One caller's connection. It waits by a selector, never in a read that blocks: on Windows such a
 * read of a Unix socket is now and then never told that the caller closed.
 */
final class Connection extends InputStream {

    /** The most bytes handed to the kernel at once, which the JDK copies outside the heap. */
    private static final int PIECE = 128 * 1024;

    /** How long a write waits for room before it looks whether the connection still is. */
    private static final long LOOK_AGAIN_MILLIS = 100;

    private final SocketChannel channel;

    private final Selector readable;

    private final Object writeLock = new Object();

    /** Takes a connection on, which is closed when this fails. */
    Connection(final SocketChannel channel) throws IOException {
        this.channel = channel;
        try {
            channel.configureBlocking(false);
            readable = Selector.open();
        } catch (final IOException | RuntimeException ex) {
            channel.close();
            throw ex;
        }
        try {
            channel.register(readable, SelectionKey.OP_READ);
        } catch (final IOException | RuntimeException ex) {
            close();
            throw ex;
        }
    }

    @Override
    public int read() throws IOException {
        final byte[] one = new byte[1];
        return read(one, 0, 1) < 0 ? -1 : one[0] & 0xff;
    }

    @Override
    public int read(final byte[] into, final int offset, final int length) throws IOException {
        if (length == 0) {
            return 0;
        }
        while (true) {
            endIfInterrupted();
            final int read = channel.read(ByteBuffer.wrap(into, offset, length));
            if (read != 0) {
                return read;
            }
            try {
                readable.select();
                readable.selectedKeys().clear();
            } catch (final ClosedSelectorException ex) {
                throw new ClosedChannelException();
            }
        }
    }

    /**
     * Writes bytes, waiting as long as the caller takes; a script may do so on several threads, and
     * what one of them writes stays in one piece.
     */
    void write(final byte[] bytes) throws IOException {
        synchronized (writeLock) {
            int at = 0;
            while (at < bytes.length) {
                endIfInterrupted();
                final int part =
                        channel.write(
                                ByteBuffer.wrap(bytes, at, Math.min(PIECE, bytes.length - at)));
                if (part == 0) {
                    try (Selector writable = Selector.open()) {
                        channel.register(writable, SelectionKey.OP_WRITE);
                        writable.select(LOOK_AGAIN_MILLIS);
                    }
                }
                at += part;
            }
        }
    }

    /**
     * Ends the connection of an interrupted thread, as a channel that blocks does by itself: a
     * selector returns at once for it, which would spin.
     */
    private void endIfInterrupted() throws IOException {
        if (Thread.currentThread().isInterrupted()) {
            close();
            throw new ClosedByInterruptException();
        }
    }

    /** Ends the connection from any thread, so that the caller sees the end once this returns. */
    void end() {
        try {
            channel.shutdownOutput();
        } catch (final IOException ex) {
            // It has ended already.
        }
        close();
    }

    @Override
    public void close() {
        try {
            channel.close();
        } catch (final IOException ex) {
            // It is gone either way.
        }
        try {
            // After the channel, which a selector still holds open: this ends a wait and frees it.
            readable.close();
        } catch (final IOException ex) {
            // Nothing is left to do with it.
        }
    }
}
