package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.ByteBuffer;
import org.jspecify.annotations.Nullable;

/**
 * A request on its way: bytes held whole and, for an upload, what a source gives behind them. It
 * knows how far it was sent, so a send that stopped goes on where it was.
 */
final class Outgoing {

    /** The most bytes handed to the kernel at once, which the JDK copies outside the heap. */
    private static final int PIECE = 128 * 1024;

    /** Gives the next bytes of an upload. */
    @FunctionalInterface
    interface Source {

        /**
         * Reads what is there, at least waiting for one byte.
         *
         * @param into Where it goes, from its start.
         * @param most The most bytes to read.
         * @return How many were read.
         * @throws IOException If there are no more, or they cannot be read.
         */
        int read(byte[] into, int most) throws IOException;
    }

    private final byte[] start;

    private final @Nullable Source source;

    private int startAt;

    /** What the source still has to give. */
    private long left;

    private byte[] store = new byte[0];

    private ByteBuffer piece = ByteBuffer.wrap(store);

    Outgoing(final byte[] start) {
        this(start, null, 0);
    }

    Outgoing(final byte[] start, final @Nullable Source source, final long length) {
        this.start = start;
        this.source = source;
        this.left = length;
    }

    /** Tells whether the kernel took all of it. */
    boolean whole() {
        return !piece.hasRemaining() && startAt == start.length && left == 0;
    }

    /**
     * Gives the bytes to send next; the source is asked only once all before it was taken.
     *
     * @return The bytes, at least one while the request is not sent whole; their position says what
     *     was taken.
     * @throws IOException What the source throws.
     */
    ByteBuffer next() throws IOException {
        if (!piece.hasRemaining()) {
            if (startAt < start.length) {
                final int size = Math.min(PIECE, start.length - startAt);
                piece = ByteBuffer.wrap(start, startAt, size);
                startAt += size;
            } else if (source != null && left > 0) {
                if (store.length == 0) {
                    store = new byte[(int) Math.min(PIECE, left)];
                }
                final int read = source.read(store, (int) Math.min(store.length, left));
                left -= read;
                piece = ByteBuffer.wrap(store, 0, read);
            }
        }
        return piece;
    }
}
