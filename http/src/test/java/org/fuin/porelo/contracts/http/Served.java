package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

/** A server of the tests' contract, running, and what it said in its log. */
final class Served implements AutoCloseable {

    final HttpServer server;

    final Thread accepting;

    final List<String> said;

    private Served(final HttpServer server, final List<String> said) {
        this.server = server;
        this.said = said;
        this.accepting = Thread.ofPlatform().daemon().start(server);
    }

    static Served by(final Path directory, final Handler handler) throws IOException {
        return by(directory, TestOperation.routes(handler), null, null);
    }

    static Served by(
            final Path directory,
            final ContractRoutes routes,
            final @Nullable CallerSource callers,
            final @Nullable Supplier<byte[]> description)
            throws IOException {
        return by(directory, routes, callers, description, Limits.LARGEST_ANSWER);
    }

    static Served by(
            final Path directory,
            final ContractRoutes routes,
            final @Nullable CallerSource callers,
            final @Nullable Supplier<byte[]> description,
            final int largest)
            throws IOException {
        final List<String> said = new CopyOnWriteArrayList<>();
        return new Served(
                HttpServer.bind(
                        new HttpServer.Settings(
                                directory.resolve("d.sock"),
                                List.of(routes),
                                callers,
                                null,
                                description,
                                largest,
                                largest,
                                said::add)),
                said);
    }

    Path socket() {
        return server.socket();
    }

    HttpClient client() {
        return client(socket());
    }

    static HttpClient client(final Path socket) {
        return HttpClient.of(new HttpClient.Settings(socket, Duration.ofSeconds(5), null));
    }

    @Override
    public void close() {
        server.close();
    }
}
