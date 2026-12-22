package org.fuin.porelo.contracts.http;

import java.util.Arrays;

/**
 * What was read from a peer and not yet taken: appended to at its end, searched for the end of a
 * line only from where the last search stopped, so what arrives in many reads costs time in
 * proportion to its size, never to its size times its reads.
 *
 * <p>Its methods hold its own monitor, so a watching thread may append while the connection's
 * thread takes a line.
 */
final class ReceiveBuffer {

    /** What a buffer keeps when it is empty again after much was in it. */
    private static final int KEPT = 8192;

    private byte[] bytes = new byte[KEPT];

    private int start;

    private int length;

    /** This many bytes from the start hold no line feed. */
    private int scanned;

    synchronized void append(final byte[] source, final int offset, final int count) {
        if (count > bytes.length - start - length) {
            final byte[] room =
                    count > bytes.length - length
                            ? new byte[Math.max(bytes.length * 2, length + count)]
                            : bytes;
            System.arraycopy(bytes, start, room, 0, length);
            bytes = room;
            start = 0;
        }
        System.arraycopy(source, offset, bytes, start + length, count);
        length += count;
    }

    synchronized int size() {
        return length;
    }

    /**
     * Finds the first line's end.
     *
     * @return How many bytes stand before its line feed, or {@code -1} when none is there yet.
     */
    synchronized int lineEnd() {
        for (int i = scanned; i < length; i++) {
            if (bytes[start + i] == '\n') {
                scanned = i;
                return i;
            }
        }
        scanned = length;
        return -1;
    }

    /**
     * Takes the line whose end {@link #lineEnd()} found, and its line feed.
     *
     * @param end How many bytes stand before the line feed.
     * @return Those bytes.
     */
    synchronized byte[] line(final int end) {
        final byte[] line = Arrays.copyOfRange(bytes, start, start + end);
        drop(end + 1);
        return line;
    }

    /**
     * Takes what is there.
     *
     * @param into Where it goes.
     * @param most The most bytes to take.
     * @return How many were taken.
     */
    synchronized int take(final byte[] into, final int most) {
        final int count = Math.min(most, length);
        System.arraycopy(bytes, start, into, 0, count);
        drop(count);
        return count;
    }

    private void drop(final int count) {
        start += count;
        length -= count;
        scanned = 0;
        if (length == 0) {
            start = 0;
            if (bytes.length > KEPT) {
                bytes = new byte[KEPT];
            }
        }
    }

    @Override
    public String toString() {
        return "ReceiveBuffer[" + size() + " bytes]";
    }
}
