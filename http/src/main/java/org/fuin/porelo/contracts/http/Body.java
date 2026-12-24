package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.util.Arrays;

/** A message's body, read as it arrives and never past its end. */
final class Body {

    /** The most bytes of a chunk's size line, its extensions included. */
    static final int LARGEST_CHUNK_LINE = 256;

    /** The most bytes of the trailer after the last chunk. */
    static final int LARGEST_TRAILER = 8 * 1024;

    /** What comes next in the body. */
    private enum Next {
        DATA,
        CHUNK_END,
        SIZE,
        TRAILER,
        NOTHING
    }

    private final Incoming in;

    private final boolean chunked;

    private final boolean untilTheEnd;

    private Next next;

    /** What is left of the body, or of the chunk; for a body with no length, always some. */
    private long left;

    private int trailerLeft = LARGEST_TRAILER;

    private Body(
            final Incoming in,
            final boolean chunked,
            final boolean untilTheEnd,
            final Next next,
            final long left) {
        this.in = in;
        this.chunked = chunked;
        this.untilTheEnd = untilTheEnd;
        this.next = next;
        this.left = left;
    }

    static Body ofLength(final Incoming in, final long length) {
        return new Body(in, false, false, length == 0 ? Next.NOTHING : Next.DATA, length);
    }

    static Body chunked(final Incoming in) {
        return new Body(in, true, false, Next.SIZE, 0);
    }

    static Body untilTheEnd(final Incoming in) {
        return new Body(in, false, true, Next.DATA, Long.MAX_VALUE);
    }

    /** Tells whether the connection can serve another message after this body. */
    boolean leavesTheConnection() {
        return !untilTheEnd;
    }

    /**
     * Reads what is there.
     *
     * @param into Where it goes.
     * @param wait Whether to wait until something is there.
     * @return How many bytes were read, {@code -1} at the body's end, {@code 0} when nothing is
     *     there yet and it was not to wait.
     * @throws WireFault If the peer ended before the body did, or a chunk is not well-formed.
     * @throws IOException If it cannot be read.
     */
    int read(final byte[] into, final boolean wait) throws IOException {
        while (next != Next.NOTHING) {
            if (next != Next.DATA) {
                if (!line(wait)) {
                    return 0;
                }
                continue;
            }
            final int taken = in.buffer().take(into, (int) Math.min(into.length, left));
            if (taken > 0) {
                took(taken);
                return taken;
            }
            final int filled = in.fill(wait);
            if (filled == 0) {
                return 0;
            }
            if (filled < 0) {
                if (!untilTheEnd) {
                    throw new WireFault(WireFault.Kind.ENDED);
                }
                next = Next.NOTHING;
            }
        }
        return -1;
    }

    private void took(final int taken) {
        if (untilTheEnd) {
            return;
        }
        left -= taken;
        if (left == 0) {
            next = chunked ? Next.CHUNK_END : Next.NOTHING;
        }
    }

    /** Takes a line between the chunks or after them, and tells whether one was there. */
    private boolean line(final boolean wait) throws IOException {
        final WireFault.Kind tooLong =
                next == Next.CHUNK_END ? WireFault.Kind.MALFORMED : WireFault.Kind.HEAD_TOO_LARGE;
        final int most =
                switch (next) {
                    case SIZE -> LARGEST_CHUNK_LINE;
                    case TRAILER -> trailerLeft;
                    default -> 0;
                };
        final String line = in.line(most, tooLong, wait);
        if (line == null) {
            return false;
        }
        if (next == Next.CHUNK_END) {
            next = Next.SIZE;
        } else if (next == Next.SIZE) {
            left = size(line);
            next = left == 0 ? Next.TRAILER : Next.DATA;
        } else if (line.isEmpty()) {
            next = Next.NOTHING;
        } else {
            Head.header(line);
            trailerLeft = Math.max(0, trailerLeft - line.length() - 2);
        }
        return true;
    }

    private static long size(final String line) throws WireFault {
        final int extension = line.indexOf(';');
        final String digits = extension < 0 ? line : line.substring(0, extension);
        if (digits.isEmpty() || digits.length() > 15) {
            throw new WireFault(WireFault.Kind.MALFORMED);
        }
        // What an extension says is passed over, but none holds a control character.
        for (int i = digits.length(); i < line.length(); i++) {
            final char each = line.charAt(i);
            if (each < 0x20 && each != '\t' || each == 0x7F) {
                throw new WireFault(WireFault.Kind.MALFORMED);
            }
        }
        long size = 0;
        for (int i = 0; i < digits.length(); i++) {
            // The line holds one byte a character, so no other script's digits are taken here.
            final int digit = Character.digit(digits.charAt(i), 16);
            if (digit < 0) {
                throw new WireFault(WireFault.Kind.MALFORMED);
            }
            size = size * 16 + digit;
        }
        return size;
    }

    /** Tells whether the peer says a length over a bound, before a byte is read. */
    boolean saysMoreThan(final long most) {
        return next == Next.DATA && !untilTheEnd && left > most;
    }

    /** Tells whether its end was read. */
    boolean ended() {
        return next == Next.NOTHING;
    }

    /**
     * Reads the whole body.
     *
     * @param most The most bytes it may have; a length over it is refused before a byte is read.
     * @return The body.
     * @throws WireFault If it is larger, not well-formed or cut off.
     * @throws IOException If it cannot be read.
     */
    byte[] whole(final int most) throws IOException {
        if (saysMoreThan(most)) {
            throw new WireFault(WireFault.Kind.BODY_TOO_LARGE);
        }
        // Grown by what came, never by the length the peer claims.
        byte[] all = new byte[0];
        int length = 0;
        final byte[] part = new byte[16 * 1024];
        while (true) {
            final int read = read(part, true);
            if (read < 0) {
                return length == all.length ? all : Arrays.copyOf(all, length);
            }
            if (read > most - length) {
                throw new WireFault(WireFault.Kind.BODY_TOO_LARGE);
            }
            if (length + read > all.length) {
                final long wanted = Math.max(all.length * 2L, length + (long) read);
                all = Arrays.copyOf(all, (int) Math.min(wanted, most));
            }
            System.arraycopy(part, 0, all, length, read);
            length += read;
        }
    }
}
