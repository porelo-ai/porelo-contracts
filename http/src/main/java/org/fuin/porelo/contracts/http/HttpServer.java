package org.fuin.porelo.contracts.http;

import java.io.Closeable;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.UserPrincipal;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.fuin.porelo.contracts.base.JsonException;
import org.fuin.porelo.contracts.base.StrictJson;
import org.fuin.porelo.contracts.http.ContractRoutes.Route;
import org.jspecify.annotations.Nullable;

/**
 * Serves contracts over HTTP/1.1 on an owner-only Unix socket, one platform thread for each
 * connection.
 *
 * <p>A caller source bound to the connection is asked before a byte of a call is read; one that
 * {@linkplain CallerSource#readsTheCall() reads the call} is asked at every call, {@code GET
 * /openapi} included, and before any answer, one for an unknown path too. A caller it does not
 * establish has the connection closed with no answer.
 *
 * <p>The socket's directory and every directory above it are judged before the socket is made: each
 * is this account's or root's, and not writable by others unless it has the sticky bit, as root's
 * {@code /tmp} does; no link stands in the socket's own place, and a socket a live server answers
 * on is not taken over.
 *
 * <p>On Windows, access lists that name this account alone stand for the modes: a directory that is
 * there already with another list is refused, not repaired, and since Windows does not name the
 * caller, the lists of directory and socket are read again at each connection. Only Linux, macOS
 * and Windows are served on.
 *
 * <p>A handler's {@link RuntimeException} is answered as {@code Failed} with its message; an {@link
 * Error} is logged, answered so, and ends the connection. A request with both a length and a
 * transfer encoding, with two lengths, or with a header section over a fixed bound is refused and
 * ends the connection.
 *
 * <p>A refused call's body is read to its end before the connection takes the next request; a body
 * over the largest request, one that ends early and one whose chunks are broken end the connection.
 * The path is compared exactly as sent: nothing in it is decoded, and {@code //}, {@code .} and
 * {@code ..} are not folded, so {@code /x%2Fy}, {@code //x/y} and {@code /x/y/} are unknown paths.
 * At most 512 connections are open at once; a further one is closed. Calls on one connection run
 * one after another in the order sent, and the next one starts once the handler and what it left
 * for {@link Call#afterAnswer} have ended. Every bound holds while the bytes arrive: of the request
 * line, the headers, a chunk's line, the trailer, the body, and of what a caller sends ahead while
 * a call runs.
 */
public final class HttpServer implements AutoCloseable, Runnable {

    private static final String DESCRIPTION = "/openapi";

    /** The most connections at once, so no caller takes every thread of the program. */
    static final int MOST_CONNECTIONS = 512;

    /** What an answer runs. */
    @FunctionalInterface
    private interface Work {
        void run() throws IOException;
    }

    private final Settings settings;

    private final ServerSocketChannel channel;

    private final CallerSource callers;

    private final Set<ServerConnection> connections = ConcurrentHashMap.newKeySet();

    private final AtomicBoolean closed = new AtomicBoolean();

    /** One for each connection that may still be opened. */
    private final Semaphore room = new Semaphore(MOST_CONNECTIONS);

    private final SocketGuard guard;

    /** What connections wait with on Windows, or {@code null} where their own reads wait. */
    private final @Nullable Selectors selectors;

    /** The socket's file as this server made it, to tell it from another server's. */
    private final @Nullable Object made;

    private HttpServer(
            final Settings settings,
            final ServerSocketChannel channel,
            final CallerSource callers,
            final SocketGuard guard,
            final @Nullable Object made,
            final @Nullable Selectors selectors) {
        this.settings = settings;
        this.channel = channel;
        this.callers = callers;
        this.guard = guard;
        this.made = made;
        this.selectors = selectors;
    }

    /**
     * How a server is made.
     *
     * @param socket Where the socket is created.
     * @param routes The contracts served; a name given twice is refused.
     * @param callers Who calls, or {@code null} for the same-user rule.
     * @param opener Opens the channel, or {@code null} for a plain one.
     * @param description Gives the JSON of {@code GET /openapi} at each call, or {@code null} when
     *     the server has none.
     * @param largestRequest The most bytes of a request's body.
     * @param largestAnswer The most bytes of an answer, or of one event.
     * @param log Where the server says what goes wrong beyond an answer.
     */
    public record Settings(
            Path socket,
            List<ContractRoutes> routes,
            @Nullable CallerSource callers,
            @Nullable ChannelOpener opener,
            @Nullable Supplier<byte[]> description,
            int largestRequest,
            int largestAnswer,
            Consumer<String> log) {

        /** Copies the routes. */
        public Settings {
            routes = List.copyOf(routes);
        }

        /**
         * Gives the settings most servers take.
         *
         * @param socket Where the socket is created.
         * @param routes The contracts served.
         * @return The settings: the same-user rule, no description, 8 MiB each way, standard error.
         */
        public static Settings of(final Path socket, final List<ContractRoutes> routes) {
            return new Settings(
                    socket,
                    routes,
                    null,
                    null,
                    null,
                    Limits.LARGEST_ANSWER,
                    Limits.LARGEST_ANSWER,
                    System.err::println);
        }
    }

    /**
     * Creates the socket; {@link #run()} serves it.
     *
     * @param settings How.
     * @return The server.
     * @throws IOException If the socket cannot be created, or its directory is not the owner's.
     * @throws IllegalArgumentException If two of the contracts have one name.
     */
    public static HttpServer bind(final Settings settings) throws IOException {
        return bind(settings, null);
    }

    /** Binds with other readers of this account and of the directory's owner, for a test. */
    static HttpServer bind(
            final Settings settings,
            final SocketDirectory.UidReader ownUid,
            final SocketDirectory.OwnerReader owners)
            throws IOException {
        return bind(settings, new PosixSocketGuard(ownUid, owners));
    }

    /** Binds with another guard than this system's own, for a test. */
    static HttpServer bind(final Settings settings, final @Nullable SocketGuard other)
            throws IOException {
        final Set<String> names = new HashSet<>();
        for (final ContractRoutes routes : settings.routes()) {
            if (!names.add(routes.contract().contract())) {
                throw new IllegalArgumentException(
                        "The contract " + routes.contract().contract() + " is given twice");
            }
        }
        final Path socket = settings.socket();
        try {
            final HostSystem system = HostSystem.here();
            final SocketGuard guard = other != null ? other : system.guard();
            system.refuseTooLong(socket);
            final UserPrincipal owner = guard.prepare(socket);
            final ChannelOpener opener = settings.opener();
            final ServerSocketChannel channel =
                    opener != null
                            ? opener.open()
                            : ServerSocketChannel.open(StandardProtocolFamily.UNIX);
            final CallerSource given = settings.callers();
            final CallerSource callers;
            final @Nullable Object made;
            try {
                channel.bind(UnixDomainSocketAddress.of(socket));
                guard.keepToTheOwner(socket);
                made = guard.fileAt(socket);
                callers =
                        given != null
                                ? given
                                : new PeerCallerSource(
                                        guard.peers(socket, owner),
                                        new Caller.Owner(owner.getName()));
            } catch (final IOException | RuntimeException | Error ex) {
                channel.close();
                throw ex;
            }
            return new HttpServer(
                    settings,
                    channel,
                    callers,
                    guard,
                    made,
                    system == HostSystem.WINDOWS ? new Selectors(Selector::open) : null);
        } catch (final IOException ex) {
            throw new IOException(
                    "Cannot create the socket at " + socket + ": " + ex.getMessage(), ex);
        }
    }

    /**
     * Gives the directory a socket stands in, as a server judges it: its last name is that
     * directory's own, so a check that follows no link looks at the directory itself.
     *
     * @param socket The socket, as given.
     * @return Its directory, absolute but not normalized.
     * @throws IOException If the socket has no name, or its directory is reached by {@code ..}.
     */
    public static Path directoryOf(final Path socket) throws IOException {
        return SocketDirectory.directoryOf(socket);
    }

    /**
     * Gives the socket's path.
     *
     * @return The path.
     */
    public Path socket() {
        return settings.socket();
    }

    /** Accepts connections until the server is closed, on a platform thread. */
    @Override
    public void run() {
        if (!Thread.currentThread().isVirtual()) {
            accept();
            return;
        }
        try {
            ServingThreads.start("porelo-http-accept", this::accept).join();
        } catch (final InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private void accept() {
        boolean full = false;
        while (!closed.get()) {
            final SocketChannel client;
            try {
                client = channel.accept();
            } catch (final IOException ex) {
                if (closed.get()) {
                    return;
                }
                throw new UncheckedIOException("The socket failed", ex);
            }
            if (!room.tryAcquire()) {
                if (!full) {
                    say(MOST_CONNECTIONS + " connections are open; further ones are closed");
                }
                full = true;
                end(client);
                continue;
            }
            full = false;
            ServingThreads.start("porelo-http-connection", () -> serveAndLeave(client));
        }
    }

    /**
     * Stops accepting and removes the socket, and does not wait: an idle connection ends now, one
     * with a call under way once that call is answered. A handler may call it from its own call.
     */
    @Override
    public void close() {
        // Once: another server may have the path by the time a second close comes.
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        // The file goes while the socket still answers, and only this server's own: nobody else
        // takes the path before that, and what another put there stays.
        try {
            if (Objects.equals(made, guard.fileAt(settings.socket()))) {
                Files.deleteIfExists(settings.socket());
            }
        } catch (final IOException ex) {
            // It is gone, or the next start unlinks it.
        }
        end(channel);
        connections.forEach(ServerConnection::endAfterItsCall);
        if (selectors != null) {
            selectors.close();
        }
    }

    private static void end(final Closeable channel) {
        try {
            channel.close();
        } catch (final IOException ex) {
            // It is gone either way.
        }
    }

    private void serveAndLeave(final SocketChannel client) {
        try {
            serve(client);
        } finally {
            room.release();
        }
    }

    private void serve(final SocketChannel client) {
        final long ahead = (long) settings.largestRequest() + Head.LARGEST_HEADERS;
        try (ServerConnection connection =
                new ServerConnection(
                        client, (int) Math.min(ahead, Integer.MAX_VALUE - 65536), selectors)) {
            connections.add(connection);
            try {
                // Asked once, before a byte of the connection is read, when bound to it.
                final Caller bound = callers.readsTheCall() ? null : established(client, null);
                if (bound == null && !callers.readsTheCall()) {
                    return;
                }
                while (!closed.get()) {
                    if (!next(connection, client, bound)) {
                        return;
                    }
                }
            } finally {
                connections.remove(connection);
            }
        } catch (final IOException ex) {
            // The caller went; one broken connection does not take the server down.
        } catch (final RuntimeException ex) {
            report("serving a connection", ex);
        } catch (final Error ex) {
            report("serving a connection", ex);
            throw ex;
        }
    }

    /**
     * Asks the source who calls.
     *
     * @return The caller, or {@code null} when it cannot be established: the source answered {@link
     *     Caller.Unknown} or failed, which the log says, and nothing is answered.
     */
    private @Nullable Caller established(
            final SocketChannel client, final @Nullable Map<String, Object> call) {
        final Caller caller;
        try {
            caller = callers.of(client, call);
        } catch (final IOException | RuntimeException ex) {
            report("establishing a caller", ex);
            return null;
        }
        if (caller instanceof final Caller.Unknown unknown) {
            say("a caller was refused: " + unknown.why());
            return null;
        }
        return caller;
    }

    /**
     * Reads a request whole and answers it.
     *
     * @param bound The connection's caller, or {@code null} when each call names its own.
     * @return Whether the connection serves another one.
     */
    private boolean next(
            final ServerConnection connection,
            final SocketChannel client,
            final @Nullable Caller bound)
            throws IOException {
        final Request request;
        try {
            request = Request.read(connection, settings.largestRequest());
        } catch (final WireFault ex) {
            // Nobody is told anything before the source knows who calls, and a source that reads
            // the call has none to read here.
            if (bound != null && ex.kind() != WireFault.Kind.ENDED) {
                final byte[] refusal = Reply.refusal(ex.kind().status());
                connection.write(refusal, refusal.length);
                if (HostSystem.here() == HostSystem.WINDOWS) {
                    connection.readAway();
                }
            }
            return false;
        }
        if (request == null || !connection.begin()) {
            return false;
        }
        final boolean serves;
        try {
            serves = answer(connection, client, bound, request);
        } finally {
            // An interrupt left behind would close the connection at its next read.
            Thread.interrupted();
        }
        return connection.end() && serves;
    }

    private boolean answer(
            final ServerConnection connection,
            final SocketChannel client,
            final @Nullable Caller bound,
            final Request request) {
        final String name = request.name();
        final Object document = request.isCall() ? parsed(request.body()) : null;
        final Caller caller = bound != null ? bound : established(client, received(name, document));
        if (caller == null) {
            return false;
        }
        final boolean closing = request.head().closes() || closed.get();
        final Supplier<byte[]> description = settings.description();
        if (description != null && request.isFor("GET", DESCRIPTION)) {
            final Reply reply = reply(connection, name, false, null, closing);
            return answered(name, reply, List.of(), () -> reply.document(description.get()))
                    && !closing;
        }
        final Route route;
        try {
            route = request.isCall() ? admitted(name, caller) : null;
        } catch (final RuntimeException ex) {
            // The cut could not be read, so nothing of the contract is offered.
            final Reply reply = reply(connection, name, false, null, closing);
            return answered(
                            name,
                            reply,
                            List.of(),
                            () -> {
                                throw ex;
                            })
                    && !closing;
        }
        if (route == null) {
            final Reply reply = reply(connection, name, false, null, closing);
            return answered(
                            name,
                            reply,
                            List.of(),
                            () -> {
                                throw new MethodNotFound(name);
                            })
                    && !closing;
        }
        final CallerWatch watch = route.endsWithItsCaller() ? CallerWatch.start(connection) : null;
        final boolean streaming =
                route.operation().streams() && request.head().names("Accept", "text/event-stream");
        final Reply reply = reply(connection, name, streaming, watch, closing);
        final TraceContext trace = TraceContext.of(request.head());
        final var call = ReceivedCall.of(caller, trace, document, route.reader());
        final boolean serves =
                answered(
                        name, reply, call.afterAnswer(), () -> route.handler().handle(call, reply));
        if (watch != null && watch.end()) {
            say(name + ": the caller went, and the call was stopped");
            return false;
        }
        return serves && !closing;
    }

    private Reply reply(
            final ServerConnection connection,
            final String name,
            final boolean streaming,
            final @Nullable CallerWatch watch,
            final boolean closing) {
        return new Reply(
                connection,
                streaming,
                watch,
                settings.largestAnswer(),
                line -> say(name + ": " + line),
                closing);
    }

    /** Finds the route of a call its caller may make, by its path exactly as sent. */
    private @Nullable Route admitted(final String name, final Caller caller) {
        for (final ContractRoutes routes : settings.routes()) {
            final String prefix = routes.contract().contract() + "/";
            if (name.startsWith(prefix)) {
                final Optional<Route> route = routes.route(name.substring(prefix.length()));
                return route.filter(found -> found.allowed().admits(caller)).orElse(null);
            }
        }
        return null;
    }

    private static @Nullable Object parsed(final byte[] body) {
        try {
            return StrictJson.parse(body);
        } catch (final JsonException ex) {
            return null;
        }
    }

    /** The call as a source that reads it sees it: its name, and its parameters when it has any. */
    private static Map<String, Object> received(
            final String name, final @Nullable Object document) {
        final Map<String, Object> call = new LinkedHashMap<>();
        call.put("method", name);
        if (document instanceof Map<?, ?>) {
            call.put("parameters", document);
        }
        return call;
    }

    /**
     * Runs one call and sees to it that it is answered.
     *
     * @param name The call, as its path names it.
     * @param reply Where its answer goes.
     * @param afterAnswer What it left to run once its answer is written.
     * @param work What runs it.
     * @return Whether the connection serves further calls: not after an {@link Error}, nor once the
     *     caller went.
     */
    private boolean answered(
            final String name,
            final Reply reply,
            final List<Runnable> afterAnswer,
            final Work work) {
        try {
            boolean serves = true;
            try {
                work.run();
                if (!reply.finished() && !reply.gone() && !reply.stopped()) {
                    say(name + ": the call ended without its last answer");
                    fail(reply, "The call ended without an answer");
                }
            } catch (final MethodNotFound ex) {
                // By the path, whatever the exception names, so it is the answer of an unknown one.
                refuse(name, reply, new MethodNotFound(name));
            } catch (final ContractException ex) {
                refuse(name, reply, ex);
            } catch (final Reply.CallerGone ex) {
                return false;
            } catch (final IOException | RuntimeException ex) {
                if (!reply.finished()) {
                    fail(reply, text(ex));
                } else if (!(ex instanceof Reply.TooLarge) && !reply.gone()) {
                    report(name + " after its answer", ex);
                }
            } catch (final Error ex) {
                report(name, ex);
                serves = false;
                reply.closeAfterwards();
                fail(reply, text(ex));
            }
            return serves && !reply.gone() && (!reply.answered() || ranAll(name, afterAnswer));
        } catch (final IOException ex) {
            return false;
        }
    }

    private boolean ranAll(final String name, final List<Runnable> afterAnswer) {
        // By index: what runs may leave something more to run.
        for (int i = 0; i < afterAnswer.size(); i++) {
            try {
                afterAnswer.get(i).run();
            } catch (final RuntimeException ex) {
                report(name + " after its answer", ex);
            } catch (final Error ex) {
                report(name + " after its answer", ex);
                return false;
            }
        }
        return true;
    }

    private void refuse(final String name, final Reply reply, final ContractException ex)
            throws IOException {
        if (reply.finished()) {
            if (!reply.gone()) {
                report(name + " after its answer", ex);
            }
            return;
        }
        final boolean isError = ex.status() >= 400 && ex.status() <= 599;
        final int status = isError ? ex.status() : ErrorKind.FAILED.status();
        try {
            reply.error(ex.error(), status, ex.parameters());
        } catch (final JsonException unwritable) {
            fail(reply, text(unwritable));
        }
    }

    private static void fail(final Reply reply, final String message) throws IOException {
        reply.error("Failed", ErrorKind.FAILED.status(), Map.of("message", message));
    }

    /**
     * What a failure says of itself: its message, or its class's name when it has none, so a Failed
     * never goes out empty.
     */
    private static String text(final Throwable ex) {
        final String message = ex.getMessage();
        if (message == null || message.isBlank()) {
            return ex.getClass().getName();
        }
        return ex instanceof Error ? ex.getClass().getName() + ": " + message : message;
    }

    /** Says in the log what went wrong beyond a call's answer. */
    private void report(final String doing, final Throwable ex) {
        say(doing + " failed: " + text(ex));
    }

    private void say(final String line) {
        try {
            settings.log().accept(line);
        } catch (final RuntimeException | Error lost) {
            // The log is where this would have gone; nothing is left to say it with.
        }
    }
}
