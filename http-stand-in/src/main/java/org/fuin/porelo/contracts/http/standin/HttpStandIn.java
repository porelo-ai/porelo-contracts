package org.fuin.porelo.contracts.http.standin;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.channels.Channels;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.fuin.porelo.contracts.http.ContractOperation;
import org.fuin.porelo.contracts.http.HttpClient.Header;

/**
 * A server for tests that answers each request as a script says and keeps every request as it came.
 * A request no script stands for is answered {@code MethodNotFound} with status 404, as a server
 * answers an unknown path, unless {@link #otherwise} says how.
 */
public final class HttpStandIn implements AutoCloseable {

    private final Path socket;

    private final ServerSocketChannel channel;

    /** The scripts by method and target, a blank between them. */
    private final Map<String, Script> scripts = new ConcurrentHashMap<>();

    private final List<Received> received = new CopyOnWriteArrayList<>();

    private final Set<SocketChannel> connections = ConcurrentHashMap.newKeySet();

    private volatile Script otherwise = HttpStandIn::notFound;

    /** What scripts threw once their answer was out. */
    private final List<Throwable> late = new CopyOnWriteArrayList<>();

    private volatile boolean closed;

    private HttpStandIn(final Path socket, final ServerSocketChannel channel) {
        this.socket = socket;
        this.channel = channel;
    }

    private static void notFound(final Received received, final Answering answering)
            throws IOException {
        final String target = received.target();
        final String method = target.startsWith("/") ? target.substring(1) : target;
        answering.error("MethodNotFound", 404, Map.of("method", method));
    }

    /**
     * Serves at a socket from now on, on threads of its own.
     *
     * @param socket Where the socket is created; its directory must exist.
     * @return The stand-in.
     * @throws IOException If the socket cannot be created.
     */
    public static HttpStandIn at(final Path socket) throws IOException {
        final ServerSocketChannel channel = ServerSocketChannel.open(StandardProtocolFamily.UNIX);
        try {
            channel.bind(UnixDomainSocketAddress.of(socket));
        } catch (final IOException | RuntimeException ex) {
            channel.close();
            throw ex;
        }
        final HttpStandIn standIn = new HttpStandIn(socket, channel);
        Thread.ofPlatform().daemon().name("http-stand-in").start(standIn::accept);
        return standIn;
    }

    /**
     * Gives the socket's path.
     *
     * @return The path.
     */
    public Path socket() {
        return socket;
    }

    /**
     * Scripts a call of a contract; a later script for the same call takes the earlier one's place.
     *
     * @param operation The call.
     * @param script What answers it, each time it comes.
     * @return This stand-in.
     */
    public HttpStandIn on(final ContractOperation operation, final Script script) {
        return on("POST", operation.path(), script);
    }

    /**
     * Scripts any other request.
     *
     * @param method The HTTP method.
     * @param target The target: with its query, for that target alone; without one, for the path
     *     with any query no script of its own stands for.
     * @param script What answers it, each time it comes.
     * @return This stand-in.
     */
    public HttpStandIn on(final String method, final String target, final Script script) {
        scripts.put(method + " " + target, script);
        return this;
    }

    /**
     * Answers {@code GET /openapi} with a text, as JSON.
     *
     * @param text The text, sent as it is.
     * @return This stand-in.
     */
    public HttpStandIn describing(final String text) {
        final byte[] body = text.getBytes(StandardCharsets.UTF_8);
        final List<Header> headers = List.of(new Header("Content-Type", "application/json"));
        return on("GET", "/openapi", (call, answering) -> answering.raw(200, headers, body));
    }

    /**
     * Scripts every request no other script stands for, {@code GET /openapi} without {@link
     * #describing} included. Without it such a request is answered {@code MethodNotFound} with
     * status 404.
     *
     * @param script What answers them, each time one comes.
     * @return This stand-in.
     */
    public HttpStandIn otherwise(final Script script) {
        otherwise = script;
        return this;
    }

    /**
     * Gives every request received whole, in order, those no script stands for included.
     *
     * @return The requests until now.
     */
    public List<Received> received() {
        return List.copyOf(received);
    }

    /**
     * Closes every connection open now, a kept one between two calls above all; the next one is
     * accepted. The caller sees the end as soon as this returns, on Windows a moment later.
     */
    public void closeConnections() {
        connections.forEach(HttpStandIn::end);
    }

    /**
     * Closes every connection and removes the socket.
     *
     * @throws AssertionError If a script failed after its answer, where the caller could not be
     *     told.
     */
    @Override
    public void close() {
        closed = true;
        try {
            channel.close();
            Files.deleteIfExists(socket);
        } catch (final IOException ex) {
            // The test's directory goes with whatever is left in it.
        }
        closeConnections();
        if (!late.isEmpty()) {
            final AssertionError failed =
                    new AssertionError("A script failed after its answer", late.get(0));
            late.stream().skip(1).forEach(failed::addSuppressed);
            throw failed;
        }
    }

    private static void end(final SocketChannel connection) {
        try {
            // Closing alone takes effect only once the thread that reads has left the channel; the
            // caller is to see the end as soon as this returns.
            connection.shutdownOutput();
        } catch (final IOException ex) {
            // It has ended already.
        }
        try {
            connection.close();
        } catch (final IOException ex) {
            // It is gone either way.
        }
    }

    private void accept() {
        while (true) {
            final SocketChannel connection;
            try {
                connection = channel.accept();
            } catch (final IOException ex) {
                return;
            }
            Thread.ofPlatform()
                    .daemon()
                    .name("http-stand-in-connection")
                    .start(() -> serve(connection));
        }
    }

    private void serve(final SocketChannel connection) {
        connections.add(connection);
        try (connection) {
            final var in = new BufferedInputStream(Channels.newInputStream(connection));
            final var out = Channels.newOutputStream(connection);
            final Requests requests = new Requests(in);
            boolean kept = !closed;
            while (kept) {
                final Received request = requests.next();
                if (request == null) {
                    return;
                }
                received.add(request);
                kept =
                        new Answered(connection, out, requests, late::add)
                                .by(script(request), request);
            }
        } catch (final IOException | NumberFormatException ex) {
            // The caller went, or sent what is no request: the connection ends.
        } finally {
            connections.remove(connection);
        }
    }

    private Script script(final Received request) {
        final String target = request.target();
        final int query = target.indexOf('?');
        final String path = query < 0 ? target : target.substring(0, query);
        final Script own = scripts.get(request.method() + " " + target);
        return own != null ? own : scripts.getOrDefault(request.method() + " " + path, otherwise);
    }
}
