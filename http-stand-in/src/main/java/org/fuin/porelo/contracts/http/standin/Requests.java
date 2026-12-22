package org.fuin.porelo.contracts.http.standin;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.fuin.porelo.contracts.http.HttpClient.Header;
import org.jspecify.annotations.Nullable;

/** Reads the requests of one connection. */
final class Requests {

    private final InputStream in;

    Requests(final InputStream in) {
        this.in = in;
    }

    /** Reads the next request whole, or gives {@code null} at the caller's end. */
    @Nullable Received next() throws IOException {
        final String start = line();
        if (start == null) {
            return null;
        }
        final String[] parts = start.split(" ", -1);
        if (parts.length != 3) {
            throw new IOException("The request line is no HTTP");
        }
        final List<Header> headers = new ArrayList<>();
        int length = 0;
        boolean chunked = false;
        while (true) {
            final String line = required();
            if (line.isEmpty()) {
                break;
            }
            final int colon = line.indexOf(':');
            if (colon < 1) {
                throw new IOException("A header is no HTTP");
            }
            final Header header =
                    new Header(line.substring(0, colon), line.substring(colon + 1).strip());
            headers.add(header);
            if (header.name().equalsIgnoreCase("Content-Length")) {
                length = Integer.parseInt(header.value());
            } else if (header.name().equalsIgnoreCase("Transfer-Encoding")) {
                chunked = true;
            }
        }
        return new Received(parts[0], parts[1], headers, chunked ? chunks() : bytes(length));
    }

    /** Waits until the caller ends the connection. */
    void untilTheEnd() throws IOException {
        while (in.read() >= 0) {
            // What still comes answers nothing.
        }
    }

    private byte[] chunks() throws IOException {
        final ByteArrayOutputStream body = new ByteArrayOutputStream();
        while (true) {
            final int size = Integer.parseInt(required().split(";", 2)[0], 16);
            if (size == 0) {
                while (!required().isEmpty()) {
                    // The trailer is passed over.
                }
                return body.toByteArray();
            }
            body.writeBytes(bytes(size));
            required();
        }
    }

    private byte[] bytes(final int length) throws IOException {
        final byte[] bytes = in.readNBytes(length);
        if (bytes.length < length) {
            throw new EOFException("The request was cut off");
        }
        return bytes;
    }

    private String required() throws IOException {
        final String line = line();
        if (line == null) {
            throw new EOFException("The request was cut off");
        }
        return line;
    }

    private @Nullable String line() throws IOException {
        final ByteArrayOutputStream line = new ByteArrayOutputStream();
        while (true) {
            final int each = in.read();
            if (each < 0) {
                return null;
            }
            if (each == '\n') {
                final String text = line.toString(StandardCharsets.ISO_8859_1);
                return text.endsWith("\r") ? text.substring(0, text.length() - 1) : text;
            }
            line.write(each);
        }
    }
}
