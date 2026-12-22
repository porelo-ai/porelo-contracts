package org.fuin.porelo.contracts.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.jspecify.annotations.Nullable;

/**
 * Reads the events of a {@code text/event-stream} as they arrive. The bound counts one event's data
 * and holds while it arrives; an event that never ends is refused once it is over it.
 */
final class EventReader {

    /** What an event may hold beside its data: its name, and fields and comments nobody reads. */
    private static final int BESIDE = 8 * 1024;

    /**
     * An event.
     *
     * @param name Its name.
     * @param data Its data's bytes.
     */
    record Event(String name, byte[] data) {

        /** Names no data. */
        @Override
        public String toString() {
            return "Event[" + name + "]";
        }
    }

    private final ClientConnection connection;

    private final Body body;

    private final int largest;

    private final ReceiveBuffer text = new ReceiveBuffer();

    private final byte[] part = new byte[16 * 1024];

    EventReader(final ClientConnection connection, final Body body, final int largest) {
        this.connection = connection;
        this.body = body;
        this.largest = largest;
    }

    /**
     * Waits for the next event that has data.
     *
     * @return The event, or {@code null} when the stream's body ended before one was whole.
     * @throws WireFault If an event is over the bound or the connection ended in the body.
     * @throws IOException If it cannot be read, or not in time.
     */
    @Nullable Event next() throws IOException {
        String name = "message";
        ByteArrayOutputStream data = null;
        long beside = 0;
        while (true) {
            final byte[] line = line((data == null ? 0 : data.size()) + beside);
            if (line == null) {
                return null;
            }
            if (line.length == 0) {
                if (data != null) {
                    return new Event(name, data.toByteArray());
                }
                // Nothing but a comment or a name: the server says that it is still there.
                connection.checkTheTime();
                name = "message";
                beside = 0;
                continue;
            }
            final int colon = colon(line);
            final String field = new String(line, 0, colon, StandardCharsets.UTF_8);
            final boolean blank = colon + 1 < line.length && line[colon + 1] == ' ';
            final int from = Math.min(line.length, blank ? colon + 2 : colon + 1);
            if (field.equals("data")) {
                if (data == null) {
                    data = new ByteArrayOutputStream(line.length);
                } else {
                    data.write('\n');
                }
                data.write(line, from, line.length - from);
                if (data.size() > largest) {
                    throw new WireFault(WireFault.Kind.BODY_TOO_LARGE);
                }
            } else {
                beside += line.length + 1;
                if (beside > BESIDE) {
                    throw new WireFault(WireFault.Kind.BODY_TOO_LARGE);
                }
                if (field.equals("event")) {
                    name = new String(line, from, line.length - from, StandardCharsets.UTF_8);
                }
            }
        }
    }

    private static int colon(final byte[] line) {
        for (int i = 0; i < line.length; i++) {
            if (line[i] == ':') {
                return i;
            }
        }
        return line.length;
    }

    /**
     * Takes the next line.
     *
     * @param held What the event holds already.
     * @return The line without its end, or {@code null} at the body's end.
     */
    private byte @Nullable [] line(final long held) throws IOException {
        while (true) {
            final int end = text.lineEnd();
            if (end >= 0) {
                final byte[] line = text.line(end);
                final boolean returned = end > 0 && line[end - 1] == '\r';
                return returned ? Arrays.copyOf(line, end - 1) : line;
            }
            if (held + text.size() > (long) largest + BESIDE) {
                throw new WireFault(WireFault.Kind.BODY_TOO_LARGE);
            }
            final int read = body.read(part, true);
            if (read < 0) {
                return null;
            }
            text.append(part, 0, read);
        }
    }

    /**
     * Tells, without waiting, whether nothing but the body's end came behind the last event, so
     * that the connection can serve the next call.
     */
    boolean endedCleanly() throws IOException {
        return text.size() == 0 && body.read(part, false) < 0;
    }
}
