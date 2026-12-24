package org.fuin.porelo.contracts.http;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.channels.Channels;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** A server that says on each connection what the test wrote, with none of the library's code. */
final class RawServer implements AutoCloseable {

    /** What is said on a connection; it ends with the return. */
    @FunctionalInterface
    interface Talk {
        void with(Line line) throws IOException, InterruptedException;
    }

    /** One connection, seen from the server. */
    static final class Line {

        final SocketChannel channel;

        private final InputStream in;

        private final OutputStream out;

        private final List<String> requests;

        /** The connection's number, from 1. */
        final int number;

        Line(final SocketChannel channel, final List<String> requests, final int number) {
            this.channel = channel;
            this.in = new BufferedInputStream(Channels.newInputStream(channel));
            this.out = Channels.newOutputStream(channel);
            this.requests = requests;
            this.number = number;
        }

        /** Reads a request with its body and gives it as it came. */
        String request() throws IOException {
            final StringBuilder request = new StringBuilder();
            while (request.indexOf("\r\n\r\n") < 0) {
                final int each = in.read();
                if (each < 0) {
                    throw new IOException("The caller ended");
                }
                request.append((char) each);
            }
            final int at = request.indexOf("Content-Length: ");
            if (at >= 0) {
                final int end = request.indexOf("\r\n", at);
                final int length = Integer.parseInt(request.substring(at + 16, end));
                request.append(new String(in.readNBytes(length), StandardCharsets.ISO_8859_1));
            }
            requests.add(request.toString());
            return request.toString();
        }

        /** Reads a request's head alone, so what follows it stays unread. */
        String head() throws IOException {
            final StringBuilder head = new StringBuilder();
            while (head.indexOf("\r\n\r\n") < 0) {
                final int each = in.read();
                if (each < 0) {
                    throw new IOException("The caller ended");
                }
                head.append((char) each);
            }
            return head.toString();
        }

        /** Gives what the caller sends from here on. */
        InputStream in() {
            return in;
        }

        /** Gives the way to the caller, for more than a text. */
        OutputStream out() {
            return out;
        }

        void say(final String text) throws IOException {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        }

        void json(final String document) throws IOException {
            say(
                    "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: "
                            + document.getBytes(StandardCharsets.UTF_8).length
                            + "\r\n\r\n"
                            + document);
        }

        void beginEvents() throws IOException {
            say(
                    "HTTP/1.1 200 OK\r\nContent-Type: text/event-stream;charset=UTF-8\r\n"
                            + "Transfer-Encoding: chunked\r\n\r\n");
        }

        void chunk(final String text) throws IOException {
            final int length = text.getBytes(StandardCharsets.UTF_8).length;
            say(Integer.toHexString(length) + "\r\n" + text + "\r\n");
        }

        void event(final String name, final String text) throws IOException {
            chunk("event: " + name + "\ndata: {\"text\":\"" + text + "\"}\n\n");
        }

        void untilTheCallerEnds() {
            try {
                while (in.read() >= 0) {
                    // What still comes is answered by nobody.
                }
            } catch (final IOException ex) {
                // Ended too.
            }
        }
    }

    final Path socket;

    /** Every request read, on whatever connection. */
    final List<String> requests = new CopyOnWriteArrayList<>();

    /** Every connection accepted. */
    final List<SocketChannel> connections = new CopyOnWriteArrayList<>();

    private final ServerSocketChannel channel;

    RawServer(final Path dir, final Talk talk) throws IOException {
        socket = dir.resolve("raw.sock");
        channel = ServerSocketChannel.open(StandardProtocolFamily.UNIX);
        channel.bind(UnixDomainSocketAddress.of(socket));
        Thread.ofPlatform().daemon().start(() -> accept(talk));
    }

    private void accept(final Talk talk) {
        while (true) {
            final SocketChannel connection;
            try {
                connection = channel.accept();
            } catch (final IOException ex) {
                return;
            }
            connections.add(connection);
            final Line line = new Line(connection, requests, connections.size());
            Thread.ofPlatform()
                    .daemon()
                    .start(
                            () -> {
                                try (connection) {
                                    talk.with(line);
                                    // The end is there before the channel says it is closed.
                                    connection.shutdownOutput();
                                } catch (final IOException | InterruptedException ex) {
                                    // The caller ended first.
                                }
                            });
        }
    }

    HttpClient client() {
        return Served.client(socket);
    }

    @Override
    public void close() throws IOException {
        channel.close();
        for (final SocketChannel connection : connections) {
            connection.close();
        }
    }
}
