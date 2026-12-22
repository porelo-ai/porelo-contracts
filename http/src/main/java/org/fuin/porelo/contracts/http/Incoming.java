package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.jspecify.annotations.Nullable;

/** The bytes a peer sends on a connection, read as far as they are needed. */
abstract class Incoming {

    private final ReceiveBuffer buffer = new ReceiveBuffer();

    /** Holds what was read and not yet taken. */
    final ReceiveBuffer buffer() {
        return buffer;
    }

    /**
     * Reads once more into the buffer.
     *
     * @param wait Whether to wait until something is there.
     * @return {@code -1} at the peer's end, {@code 0} when nothing is there and it was not to wait,
     *     otherwise more, after which the buffer is looked at again.
     * @throws IOException If it cannot be read, or not in time.
     */
    abstract int fill(boolean wait) throws IOException;

    /**
     * Takes a line that ends in CR LF. The bound holds while the bytes arrive: a line that has not
     * ended within it is refused without waiting for its end.
     *
     * @param most The most bytes it may have, its end not counted.
     * @param tooLong What is wrong with a longer one.
     * @param wait Whether to wait for it.
     * @return The line without its end, or {@code null} when it is not whole yet and was not to be
     *     waited for.
     * @throws WireFault If it is too long, ends in a bare LF, holds a bare CR, or the peer ended.
     * @throws IOException If it cannot be read.
     */
    final @Nullable String line(final int most, final WireFault.Kind tooLong, final boolean wait)
            throws IOException {
        while (true) {
            final int end = buffer.lineEnd();
            if (end > most + 1 || end < 0 && buffer.size() > most + 1) {
                throw new WireFault(tooLong);
            }
            if (end >= 0) {
                final byte[] line = buffer.line(end);
                if (end == 0 || line[end - 1] != '\r') {
                    throw new WireFault(WireFault.Kind.MALFORMED);
                }
                for (int i = 0; i < end - 1; i++) {
                    if (line[i] == '\r') {
                        throw new WireFault(WireFault.Kind.MALFORMED);
                    }
                }
                return new String(line, 0, end - 1, StandardCharsets.ISO_8859_1);
            }
            final int read = fill(wait);
            if (read < 0) {
                throw new WireFault(WireFault.Kind.ENDED);
            }
            if (read == 0) {
                return null;
            }
        }
    }
}
