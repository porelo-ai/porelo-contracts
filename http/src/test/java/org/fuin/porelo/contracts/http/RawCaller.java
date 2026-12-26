package org.fuin.porelo.contracts.http;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/** Sends bytes as they are and reads what comes back, with none of the library's own code. */
final class RawCaller implements AutoCloseable {

    /** What came back for one request. */
    record Answer(int status, String head, String body) {}

    final SocketChannel channel;

    private final InputStream in;

    RawCaller(final Path socket) throws IOException {
        this(SocketChannel.open(UnixDomainSocketAddress.of(socket)));
    }

    RawCaller(final SocketChannel channel) {
        this.channel = channel;
        in = new BufferedInputStream(Channels.newInputStream(channel));
    }

    RawCaller send(final String text) throws IOException {
        final ByteBuffer bytes = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        while (bytes.hasRemaining()) {
            channel.write(bytes);
        }
        return this;
    }

    static String request(final String path, final String body, final String... headers) {
        final StringBuilder request = new StringBuilder("POST " + path + " HTTP/1.1\r\n");
        request.append("Host: localhost\r\n");
        for (final String header : headers) {
            request.append(header).append("\r\n");
        }
        return request.append("Content-Length: ")
                .append(body.getBytes(StandardCharsets.UTF_8).length)
                .append("\r\n\r\n")
                .append(body)
                .toString();
    }

    RawCaller post(final String path, final String body, final String... headers)
            throws IOException {
        return send(request(path, body, headers));
    }

    /** Reads a line with its CR LF taken off. */
    String line() throws IOException {
        final StringBuilder line = new StringBuilder();
        while (true) {
            final int each = in.read();
            if (each < 0) {
                throw new IOException("The connection ended after '" + line + "'");
            }
            if (each == '\n') {
                return line.substring(0, line.length() - 1);
            }
            line.append((char) each);
        }
    }

    String head() throws IOException {
        final StringBuilder head = new StringBuilder();
        for (String line = line(); !line.isEmpty(); line = line()) {
            head.append(line).append("\r\n");
        }
        return head.toString();
    }

    /** Reads a chunk, empty for the last one. */
    String chunk() throws IOException {
        final int size = Integer.parseInt(line(), 16);
        final String chunk = new String(in.readNBytes(size), StandardCharsets.UTF_8);
        line();
        return chunk;
    }

    Answer answer() throws IOException {
        final String head = head();
        final int status = Integer.parseInt(head.substring(9, 12));
        if (head.contains("Transfer-Encoding: chunked")) {
            final StringBuilder body = new StringBuilder();
            for (String chunk = chunk(); !chunk.isEmpty(); chunk = chunk()) {
                body.append(chunk);
            }
            return new Answer(status, head, body.toString());
        }
        final int at = head.indexOf("Content-Length: ") + 16;
        final int length = Integer.parseInt(head.substring(at, head.indexOf("\r\n", at)));
        return new Answer(status, head, new String(in.readNBytes(length), StandardCharsets.UTF_8));
    }

    /** Waits for the connection's end and tells how many bytes came before it. */
    int bytesUntilTheEnd() {
        int count = 0;
        try {
            while (in.read() >= 0) {
                count++;
            }
        } catch (final IOException ex) {
            // Closed with bytes of ours unread: the end too.
        }
        return count;
    }

    @Override
    public void close() throws IOException {
        channel.close();
    }
}
