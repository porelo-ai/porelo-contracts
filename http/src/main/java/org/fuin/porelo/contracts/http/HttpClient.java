package org.fuin.porelo.contracts.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedByInterruptException;
import java.nio.channels.SocketChannel;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.base.JsonException;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.StrictJson;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.http.CallFailedException.Why;
import org.jspecify.annotations.Nullable;

/**
 * Calls contracts over one kept connection to a Unix socket; any number of generated clients stand
 * on it. Calls of several threads run one after another, and the wait for one's turn counts against
 * the call's limits. A connection found closed before a call is opened anew; after a broken call, a
 * limit, an unreadable answer or a consumer that threw, it is never used again.
 *
 * <p>A server that answers while a request is still being sent, and has no room for more of it, is
 * heard: sending ends, its answer is read, and the connection is never used again.
 *
 * <p>What a consumer throws leaves {@link #stream} and {@link #plainStream} unchanged, and so does
 * what an upload's stream or a download's sink throws. An answer is held to the framing a server
 * holds a request to, and every bound holds while the bytes arrive: of the status line, the
 * headers, a chunk's line, the trailer, and of an event that never ends. A thread interrupted
 * during a call has its connection closed and the call end as {@link
 * CallFailedException.Why#CLOSED}. A client called again from its own stream's consumer refuses
 * with {@link IllegalStateException}, since that call would wait for its own end.
 */
public final class HttpClient implements AutoCloseable {

    private static final String EVENTS = "text/event-stream";

    private static final Pattern STATUS_LINE =
            Pattern.compile("HTTP/1\\.1 ([1-9][0-9]{2})(?: .*)?");

    /** The most answers of status 1xx passed over before the one that counts. */
    private static final int MOST_INTERIM = 8;

    /** Reads an answer whose head came. */
    @FunctionalInterface
    private interface Answer<T> {
        T read(ClientConnection from, Head head, Body body) throws IOException;
    }

    /** What is known of a call under way. */
    private static final class Attempt {

        private final Deadline deadline;

        private long written;

        /** What cut the writing off, if anything did. */
        private @Nullable IOException cut;

        private @Nullable Integer status;

        /** Whether the answer ended where the connection can serve another call. */
        private boolean whole;

        /** What the caller's own code threw, which goes on unchanged. */
        private @Nullable Throwable thrown;

        Attempt(final Limits limits) {
            this.deadline = new Deadline(limits);
        }

        CallFailedException failed(
                final Why why, final String message, final @Nullable Throwable cause) {
            return new CallFailedException(why, written > 0, status, message, cause);
        }

        boolean succeeded() {
            return status != null && status >= 200 && status <= 299;
        }

        /** The status that came; asked only once a head was read. */
        int answered() {
            return status == null ? 0 : status;
        }
    }

    private final Settings settings;

    private final @Nullable ClientTracer tracer;

    private final Object turn = new Object();

    /** Who has the turn. Guarded by turn. */
    private @Nullable Thread holder;

    /** Whether the client is closed for good. Written under turn. */
    private volatile boolean closed;

    /** The kept connection, opened and dropped by who has the turn. Guarded by turn. */
    private @Nullable ClientConnection connection;

    /** What a connect under way waits for. Guarded by turn. */
    private @Nullable CompletableFuture<Boolean> connecting;

    /** The channel being opened and checked. Guarded by turn. */
    private @Nullable SocketChannel opening;

    private HttpClient(final Settings settings, final @Nullable ClientTracer tracer) {
        this.settings = settings;
        this.tracer = tracer;
    }

    /**
     * How a client is made.
     *
     * @param socket The server's socket.
     * @param connectWithin How long each connect may take.
     * @param verify Checks a connection before anything is written, and throws to refuse it; {@code
     *     null} for none, as where the platform names no peer.
     */
    public record Settings(
            Path socket, Duration connectWithin, @Nullable Consumer<SocketChannel> verify) {}

    /**
     * Makes a client that connects at its first call.
     *
     * @param settings How.
     * @return The client.
     */
    public static HttpClient of(final Settings settings) {
        return new HttpClient(settings, null);
    }

    /**
     * Makes a client that connects at its first call and has every call of a contract traced.
     *
     * @param settings How.
     * @param tracer Asked at each call of a contract, never at a plain request.
     * @return The client.
     */
    public static HttpClient of(final Settings settings, final ClientTracer tracer) {
        return new HttpClient(settings, tracer);
    }

    /**
     * Connects now, so that a caller can say that nothing answers before its first call.
     *
     * @return This client.
     * @throws CallFailedException If nothing answers in time or the check refuses it.
     */
    public HttpClient connect() throws CallFailedException {
        final Attempt attempt = new Attempt(Limits.none());
        take(attempt);
        try {
            if (kept(attempt) == null) {
                open(attempt);
            }
        } finally {
            release();
        }
        return this;
    }

    /**
     * Makes a call answered once.
     *
     * @param <A> The answer.
     * @param operation Which call.
     * @param request Its request.
     * @param reader Reads its answer.
     * @param limits How long and how much.
     * @return The answer and what its document held beside it.
     * @throws CallFailedException If no whole answer came.
     * @throws ContractException If the server answered an error.
     */
    public <A extends WireRecord> Answered<A> call(
            final ContractOperation operation,
            final WireRecord request,
            final RecordReader<A> reader,
            final Limits limits)
            throws CallFailedException {
        final Attempt attempt = new Attempt(limits);
        return traced(
                attempt,
                operation,
                request,
                "application/json",
                (from, head, body) -> {
                    if (head.names("Content-Type", EVENTS)) {
                        throw attempt.failed(
                                Why.UNREADABLE, "A stream came where one answer was asked", null);
                    }
                    return once(attempt, reader, head, body, limits);
                });
    }

    /**
     * Makes a call answered as a stream; what arrived before a failure was handed on already.
     *
     * @param <A> The answer.
     * @param operation Which call.
     * @param request Its request.
     * @param reader Reads each answer.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow, on this thread, and answers whether to read
     *     on; at {@code false} the connection is closed at once, without waiting for a next answer.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     * @throws ContractException If the server answered an error, before or after the first answer.
     */
    public <A extends WireRecord> @Nullable Answered<A> stream(
            final ContractOperation operation,
            final WireRecord request,
            final RecordReader<A> reader,
            final Limits limits,
            final Predicate<Answered<A>> more)
            throws CallFailedException {
        final Attempt attempt = new Attempt(limits);
        return this.<Optional<Answered<A>>>traced(
                        attempt,
                        operation,
                        request,
                        EVENTS,
                        (from, head, body) -> {
                            if (!attempt.succeeded() || !head.names("Content-Type", EVENTS)) {
                                return Optional.of(once(attempt, reader, head, body, limits));
                            }
                            final EventReader events =
                                    new EventReader(from, body, limits.largestAnswer());
                            long answers = 0;
                            while (true) {
                                final EventReader.Event event = following(attempt, events);
                                if (event.name().equals("error")) {
                                    final ContractException error = error(attempt, event.data());
                                    ends(attempt, from, head, body, events);
                                    throw error;
                                }
                                final boolean last = event.name().equals("last");
                                if (!last && !event.name().equals("more")) {
                                    throw attempt.failed(
                                            Why.UNREADABLE,
                                            "An event is none a contract has",
                                            null);
                                }
                                counted(attempt, ++answers, limits);
                                final Answered<A> answer = answered(attempt, reader, event.data());
                                if (last) {
                                    ends(attempt, from, head, body, events);
                                    return Optional.of(answer);
                                }
                                if (!goesOn(attempt, more, answer)) {
                                    return Optional.empty();
                                }
                                attempt.deadline.nextAnswer();
                            }
                        })
                .orElse(null);
    }

    /**
     * Sends a request exactly as given, with one {@code Host: localhost} and the body's length
     * added and nothing else, and follows no redirect. A request without a body gets no length.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer, whatever its status.
     * @throws CallFailedException If no whole answer came.
     * @throws IllegalArgumentException If the request is no HTTP, or names its own host or length.
     */
    public PlainAnswer plain(final PlainRequest request, final Limits limits)
            throws CallFailedException {
        final Attempt attempt = new Attempt(limits);
        return exchange(
                attempt,
                new Outgoing(given(request)),
                request.method().equals("HEAD"),
                (from, head, body) -> plainAnswer(attempt, head, body, limits));
    }

    /**
     * Sends a request with a body read from a stream, of which only one small piece is held at a
     * time; otherwise as {@link #plain}. The client serves one call at a time, so a transfer gets a
     * client of its own.
     *
     * <p>Exactly the length named is sent and no byte beyond it read. A stream that ends before it
     * breaks the call and its connection, as {@link CallFailedException.Why#BROKEN_OFF}, and so
     * does a server that answers a success without having taken the whole body. What the stream
     * throws leaves this method unchanged, never as a {@link CallFailedException}. The stream is
     * not closed. No limit and no {@link #close()} ends a read of the stream itself; each is seen
     * after it. {@link #close()} from another thread ends the call as {@link
     * CallFailedException.Why#CLOSED}.
     *
     * @param request The request, without a body.
     * @param body Its body.
     * @param limits How long, and how much of an answer.
     * @return The answer, whatever its status; a refusal given before the body was sent whole too.
     * @throws CallFailedException If no whole answer came.
     * @throws IOException What the stream throws.
     * @throws IllegalArgumentException If the request holds a body, is no HTTP, or names its own
     *     host or length.
     */
    public PlainAnswer upload(final PlainRequest request, final Upload body, final Limits limits)
            throws IOException {
        if (request.body() != null) {
            throw new IllegalArgumentException("The request of an upload holds a body of its own");
        }
        final Attempt attempt = new Attempt(limits);
        final Outgoing outgoing =
                new Outgoing(
                        given(request, body.length()),
                        (into, most) -> piece(attempt, body, into, most),
                        body.length());
        return exchange(
                attempt,
                outgoing,
                request.method().equals("HEAD"),
                (from, head, answer) -> {
                    if (attempt.succeeded() && !outgoing.whole()) {
                        throw attempt.failed(
                                Why.BROKEN_OFF,
                                "The server answered a success before the upload was sent whole",
                                null);
                    }
                    return plainAnswer(attempt, head, answer, limits);
                });
    }

    /**
     * Sends a request as {@link #plain} does and writes a successful answer's body to a sink as it
     * comes, with only one small piece of it held at a time. The client serves one call at a time,
     * so a transfer gets a client of its own.
     *
     * <p>The sink is asked for only when the status is 2xx and the length the server names, if it
     * names one, is within the bound. Any other answer is read whole within {@link
     * Limits#largestAnswer()} and never reaches the sink. When the call fails, the sink may hold a
     * part of the body: at a body that turns out longer than the bound, never more than the bound.
     * The sink is neither flushed nor closed; that is the caller's, however the call ends.
     *
     * <p>What {@code to} or its sink throws leaves this method unchanged, never as a {@link
     * CallFailedException}. No limit and no {@link #close()} ends a write to the sink itself; each
     * is seen after it. {@link #close()} from another thread ends the call as {@link
     * CallFailedException.Why#CLOSED}.
     *
     * @param request The request.
     * @param most The most bytes a successful answer's body may have.
     * @param to Says where that body goes.
     * @param limits How long, and how much of any other answer.
     * @return The answer, whatever its status, with an empty body when it went to the sink.
     * @throws CallFailedException If no whole answer came, as {@link
     *     CallFailedException.Why#TOO_LARGE} when it is over a bound.
     * @throws IOException What {@code to} or its sink throws.
     * @throws IllegalArgumentException If the request is no HTTP, or names its own host or length.
     */
    public PlainAnswer download(
            final PlainRequest request, final long most, final Download to, final Limits limits)
            throws IOException {
        final Attempt attempt = new Attempt(limits);
        return exchange(
                attempt,
                new Outgoing(given(request)),
                request.method().equals("HEAD"),
                (from, head, body) -> {
                    if (!attempt.succeeded()) {
                        return plainAnswer(attempt, head, body, limits);
                    }
                    if (body.saysMoreThan(most)) {
                        throw new WireFault(WireFault.Kind.BODY_TOO_LARGE);
                    }
                    hand(attempt, from, head, body, most, to);
                    attempt.whole = keeps(head, body);
                    return new PlainAnswer(attempt.answered(), head.headers(), new byte[0]);
                });
    }

    /**
     * Sends a request exactly as given and hands on each event as it comes.
     *
     * @param request The request; it asks for the stream by its own Accept header.
     * @param limits How long and how much.
     * @param events Takes each event, {@code last} and {@code error} included, on this thread, and
     *     answers whether to read on; at {@code false} the connection is closed at once.
     * @return The answer when the server began no stream, or {@code null} once a stream ended with
     *     last or error, or {@code events} ended it.
     * @throws CallFailedException If the stream ended otherwise.
     * @throws IllegalArgumentException If the request is no HTTP, or names its own host or length.
     */
    public @Nullable PlainAnswer plainStream(
            final PlainRequest request, final Limits limits, final Predicate<PlainEvent> events)
            throws CallFailedException {
        final Attempt attempt = new Attempt(limits);
        return this.<Optional<PlainAnswer>>exchange(
                        attempt,
                        new Outgoing(given(request)),
                        request.method().equals("HEAD"),
                        (from, head, body) -> {
                            if (!head.names("Content-Type", EVENTS)) {
                                return Optional.of(plainAnswer(attempt, head, body, limits));
                            }
                            final EventReader reader =
                                    new EventReader(from, body, limits.largestAnswer());
                            long answers = 0;
                            while (true) {
                                final EventReader.Event event = following(attempt, reader);
                                final boolean error = event.name().equals("error");
                                if (!error) {
                                    counted(attempt, ++answers, limits);
                                }
                                final PlainEvent came =
                                        new PlainEvent(event.name(), text(attempt, event.data()));
                                if (!goesOn(attempt, events, came)) {
                                    return Optional.empty();
                                }
                                if (error || event.name().equals("last")) {
                                    ends(attempt, from, head, body, reader);
                                    return Optional.empty();
                                }
                                attempt.deadline.nextAnswer();
                            }
                        })
                .orElse(null);
    }

    /**
     * Closes the client for good, from any thread: a connect, call or stream under way ends as
     * {@link CallFailedException.Why#CLOSED}, and no later call opens a connection.
     */
    @Override
    public void close() {
        final ClientConnection open;
        final SocketChannel half;
        final CompletableFuture<Boolean> waiting;
        synchronized (turn) {
            closed = true;
            open = connection;
            half = opening;
            waiting = connecting;
            turn.notifyAll();
        }
        if (waiting != null) {
            waiting.completeExceptionally(new IOException("The client was closed"));
        }
        if (half != null) {
            quietly(half);
        }
        if (open != null) {
            open.close();
        }
    }

    /** Writes a call of a contract as a request. */
    private static byte[] asked(
            final ContractOperation operation,
            final WireRecord request,
            final String accept,
            final @Nullable TraceContext trace) {
        final ByteBuffer json = Json.writeUtf8(request.toDocument(), (byte) 0);
        final int length = json.limit() - 1;
        final String head =
                "POST "
                        + operation.path()
                        + " HTTP/1.1\r\n"
                        + "Host: localhost\r\n"
                        + "Content-Type: application/json\r\n"
                        + "Accept: "
                        + accept
                        + headers(trace)
                        + "\r\nContent-Length: "
                        + length
                        + "\r\n\r\n";
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(head.length() + length);
        bytes.writeBytes(head.getBytes(StandardCharsets.ISO_8859_1));
        bytes.write(json.array(), 0, length);
        return bytes.toByteArray();
    }

    private static String headers(final @Nullable TraceContext trace) {
        if (trace == null) {
            return "";
        }
        final String parent = "\r\ntraceparent: " + trace.traceparent();
        final String state = trace.tracestate();
        return state == null ? parent : parent + "\r\ntracestate: " + state;
    }

    /** Writes a request as it was given, its body included. */
    private static byte[] given(final PlainRequest request) {
        final byte[] body = request.body();
        if (body == null) {
            return given(request, null);
        }
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bytes.writeBytes(given(request, (long) body.length));
        bytes.writeBytes(body);
        return bytes.toByteArray();
    }

    /** Writes a request's head; what is wrong with it is said without its values. */
    private static byte[] given(final PlainRequest request, final @Nullable Long length) {
        if (!Head.token(request.method()) || !Head.target(request.target())) {
            throw new IllegalArgumentException("The method or the target is no HTTP");
        }
        final StringBuilder head = new StringBuilder();
        head.append(request.method()).append(' ').append(request.target());
        head.append(" HTTP/1.1\r\nHost: localhost\r\n");
        for (final Header header : request.headers()) {
            final String name = header.name();
            if (!Head.token(name) || !Head.printable(header.value())) {
                throw new IllegalArgumentException("A header is no HTTP");
            }
            if (name.equalsIgnoreCase("Host")
                    || name.equalsIgnoreCase("Content-Length")
                    || name.equalsIgnoreCase("Transfer-Encoding")) {
                throw new IllegalArgumentException("The client itself writes the header " + name);
            }
            head.append(name).append(": ").append(header.value()).append("\r\n");
        }
        if (length != null) {
            head.append("Content-Length: ").append(length).append("\r\n");
        }
        head.append("\r\n");
        return head.toString().getBytes(StandardCharsets.ISO_8859_1);
    }

    /** Reads an upload's next bytes; what its stream throws goes on as it is. */
    private static int piece(
            final Attempt attempt, final Upload body, final byte[] into, final int most)
            throws IOException {
        final int read;
        try {
            read = body.content().read(into, 0, most);
        } catch (final Throwable ex) {
            attempt.thrown = ex;
            throw ex;
        }
        if (read < 1) {
            throw attempt.failed(
                    Why.BROKEN_OFF,
                    "The upload's stream ended before its " + body.length() + " bytes",
                    null);
        }
        return read;
    }

    /** Writes a body to the caller's sink; what the caller's own code throws goes on as it is. */
    private void hand(
            final Attempt attempt,
            final ClientConnection from,
            final Head head,
            final Body body,
            final long most,
            final Download to)
            throws IOException {
        final OutputStream sink;
        try {
            sink = to.into(attempt.answered(), head.headers());
        } catch (final Throwable ex) {
            attempt.thrown = ex;
            throw ex;
        }
        final byte[] part = new byte[16 * 1024];
        long left = most;
        while (true) {
            if (closed) {
                throw attempt.failed(Why.CLOSED, "The client was closed", null);
            }
            if (!body.ended()) {
                // Also when the next bytes are there already: a body never quiet has an end too.
                from.checkTheTime();
            }
            final int read = body.read(part, true);
            if (read < 0) {
                return;
            }
            if (read > left) {
                throw new WireFault(WireFault.Kind.BODY_TOO_LARGE);
            }
            left -= read;
            try {
                sink.write(part, 0, read);
            } catch (final Throwable ex) {
                attempt.thrown = ex;
                throw ex;
            }
        }
    }

    /** Waits for the turn, within the call's limits. */
    private void take(final Attempt attempt) throws CallFailedException {
        synchronized (turn) {
            if (holder == Thread.currentThread()) {
                throw new IllegalStateException("The client is called from its own stream");
            }
            try {
                while (holder != null && !closed) {
                    TimeUnit.NANOSECONDS.timedWait(turn, attempt.deadline.left());
                }
            } catch (final Deadline.Passed ex) {
                throw attempt.failed(ex.why(), "Another call of this client took too long", ex);
            } catch (final InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw attempt.failed(Why.CLOSED, "Interrupted while waiting for the turn", ex);
            }
            if (closed) {
                throw attempt.failed(Why.CLOSED, "The client is closed", null);
            }
            holder = Thread.currentThread();
        }
    }

    private void release() {
        synchronized (turn) {
            holder = null;
            turn.notifyAll();
        }
    }

    /** Gives the kept connection if a call can still be written to it, and drops it if not. */
    private @Nullable ClientConnection kept(final Attempt attempt) throws CallFailedException {
        final ClientConnection kept;
        synchronized (turn) {
            kept = connection;
        }
        if (kept == null || kept.usable()) {
            return kept;
        }
        if (closed) {
            throw attempt.failed(Why.CLOSED, "The client was closed", null);
        }
        drop(kept);
        return null;
    }

    private void drop(final ClientConnection dropped) {
        synchronized (turn) {
            if (connection == dropped) {
                connection = null;
            }
        }
        dropped.close();
    }

    /** Opens a connection, has it checked, and keeps it. */
    private ClientConnection open(final Attempt attempt) throws CallFailedException {
        final SocketChannel channel;
        try {
            channel = SocketChannel.open(StandardProtocolFamily.UNIX);
        } catch (final IOException | UnsupportedOperationException ex) {
            throw attempt.failed(Why.NOT_CONNECTED, "No Unix socket can be opened here", ex);
        }
        boolean kept = false;
        try {
            connect(attempt, channel);
            verify(attempt, channel);
            final ClientConnection opened = new ClientConnection(channel);
            synchronized (turn) {
                if (!closed) {
                    connection = opened;
                    kept = true;
                    return opened;
                }
            }
            opened.close();
            throw attempt.failed(Why.CLOSED, "The client was closed", null);
        } catch (final CallFailedException ex) {
            throw ex;
        } catch (final IOException ex) {
            throw attempt.failed(
                    closed ? Why.CLOSED : Why.NOT_CONNECTED,
                    "Nothing answers at " + settings.socket(),
                    ex);
        } finally {
            synchronized (turn) {
                opening = null;
                connecting = null;
            }
            if (!kept) {
                quietly(channel);
            }
        }
    }

    private void verify(final Attempt attempt, final SocketChannel channel)
            throws CallFailedException {
        final Consumer<SocketChannel> verify = settings.verify();
        if (verify == null) {
            return;
        }
        try {
            verify.accept(channel);
        } catch (final RuntimeException ex) {
            throw closed
                    ? attempt.failed(Why.CLOSED, "The client was closed", ex)
                    : attempt.failed(
                            Why.WRONG_OWNER,
                            "The check refused the socket " + settings.socket(),
                            ex);
        }
    }

    /**
     * Connects a channel within its limit: a blocking connect has none of its own, so it runs on a
     * platform thread of its own, and closing the channel ends it.
     */
    private void connect(final Attempt attempt, final SocketChannel channel) throws IOException {
        final CompletableFuture<Boolean> connected = new CompletableFuture<>();
        synchronized (turn) {
            if (closed) {
                throw attempt.failed(Why.CLOSED, "The client is closed", null);
            }
            opening = channel;
            connecting = connected;
        }
        final long own = Deadline.nanos(settings.connectWithin());
        try {
            final long left = attempt.deadline.left();
            ServingThreads.start(
                    "porelo-http-connect",
                    () -> {
                        try {
                            connected.complete(
                                    channel.connect(UnixDomainSocketAddress.of(settings.socket())));
                        } catch (final IOException | RuntimeException | Error ex) {
                            connected.completeExceptionally(ex);
                        }
                    });
            if (own > left) {
                // The call's limit ends first; asked again after it, the clock says which one.
                connected.get(left, TimeUnit.NANOSECONDS);
            } else {
                connected.get(own, TimeUnit.NANOSECONDS);
            }
        } catch (final Deadline.Passed ex) {
            throw attempt.failed(ex.why(), "No connection within the call's limit", ex);
        } catch (final TimeoutException ex) {
            try {
                attempt.deadline.left();
            } catch (final Deadline.Passed passed) {
                throw attempt.failed(passed.why(), "No connection within the call's limit", passed);
            }
            throw attempt.failed(
                    Why.NOT_CONNECTED, "No connection to " + settings.socket() + " in time", ex);
        } catch (final InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw attempt.failed(Why.CLOSED, "Interrupted while connecting", ex);
        } catch (final ExecutionException ex) {
            if (ex.getCause() instanceof final Error error) {
                throw error;
            }
            throw new IOException("The connect failed", ex.getCause());
        }
    }

    private static void quietly(final SocketChannel channel) {
        try {
            channel.close();
        } catch (final IOException ex) {
            // Nothing is left to do with it.
        }
    }

    /** Makes a call of a contract, with the tracer around it when there is one. */
    private <T> T traced(
            final Attempt attempt,
            final ContractOperation operation,
            final WireRecord request,
            final String accept,
            final Answer<T> answer)
            throws CallFailedException {
        if (tracer == null) {
            final byte[] bytes = asked(operation, request, accept, null);
            return exchange(attempt, new Outgoing(bytes), false, answer);
        }
        final ClientCall call = tracer.begin(operation);
        final T answered;
        try {
            final byte[] bytes = asked(operation, request, accept, call.trace());
            answered = exchange(attempt, new Outgoing(bytes), false, answer);
        } catch (final Throwable ex) {
            try {
                call.ended(reason(attempt, ex));
            } catch (final Throwable hook) {
                // An exception cannot suppress itself.
                if (hook != ex) {
                    ex.addSuppressed(hook);
                }
            }
            throw ex;
        }
        // Outside the try: a tracer that throws here must not be told a second end.
        call.ended(null);
        return answered;
    }

    /** Names why a call failed; what the caller's own code threw is no error of this call. */
    private static String reason(final Attempt attempt, final Throwable ex) {
        if (ex != attempt.thrown) {
            if (ex instanceof final ContractException error) {
                return error.error();
            }
            if (ex instanceof final CallFailedException failure) {
                return failure.why().name();
            }
        }
        return ex.getClass().getName();
    }

    /**
     * Writes a request in its turn, reads its answer and keeps the connection only when the answer
     * ended whole. The request is written once.
     */
    private <T> T exchange(
            final Attempt attempt,
            final Outgoing request,
            final boolean bodyless,
            final Answer<T> answer)
            throws CallFailedException {
        take(attempt);
        ClientConnection used = null;
        try {
            used = kept(attempt);
            if (used != null) {
                write(attempt, used, request);
                if (attempt.cut != null && attempt.written == 0 && !closed) {
                    // The server closed it between the look and the first byte: nothing was sent.
                    drop(used);
                    used = null;
                }
            }
            if (used == null) {
                used = open(attempt);
                write(attempt, used, request);
            }
            try {
                // Also after a write that was cut off: a server that refuses a request it did not
                // read to its end has said why.
                final Head head = head(attempt, used, request);
                final int status = attempt.answered();
                final boolean none = bodyless || status == 204 || status == 304;
                return answer.read(used, head, head.body(used, true, none));
            } catch (final IOException ex) {
                if (attempt.cut != null && ex != attempt.thrown) {
                    ex.addSuppressed(attempt.cut);
                }
                throw ex;
            }
        } catch (final CallFailedException ex) {
            throw ex;
        } catch (final IOException ex) {
            if (ex == attempt.thrown) {
                throw HttpClient.<RuntimeException>unchanged(ex);
            }
            throw failure(attempt, ex);
        } finally {
            if (used != null && !(attempt.whole && request.whole())) {
                drop(used);
            }
            release();
        }
    }

    /** Writes the request as far as the server takes it, and keeps what cut the writing off. */
    private static void write(
            final Attempt attempt, final ClientConnection to, final Outgoing request)
            throws IOException {
        attempt.cut = null;
        to.within(attempt.deadline);
        try {
            to.write(request, part -> attempt.written += part);
        } catch (final Deadline.Passed
                | InterruptedIOException
                | ClosedByInterruptException
                | CallFailedException ex) {
            throw ex;
        } catch (final IOException ex) {
            if (ex == attempt.thrown) {
                throw ex;
            }
            attempt.cut = ex;
        }
    }

    /** Lets an exception through that the caller's own code threw without declaring it. */
    @SuppressWarnings("unchecked")
    private static <E extends Throwable> E unchanged(final Throwable thrown) throws E {
        throw (E) thrown;
    }

    private CallFailedException failure(final Attempt attempt, final IOException ex) {
        if (closed) {
            return attempt.failed(Why.CLOSED, "The client was closed", ex);
        }
        if (ex instanceof final Deadline.Passed passed) {
            return attempt.failed(passed.why(), String.valueOf(ex.getMessage()), ex);
        }
        if (ex instanceof InterruptedIOException || ex instanceof ClosedByInterruptException) {
            return attempt.failed(Why.CLOSED, "Interrupted during the call", ex);
        }
        if (ex instanceof final WireFault fault) {
            final Why why =
                    switch (fault.kind()) {
                        case ENDED -> Why.BROKEN_OFF;
                        case MALFORMED -> Why.UNREADABLE;
                        case HEAD_TOO_LARGE, BODY_TOO_LARGE -> Why.TOO_LARGE;
                    };
            return attempt.failed(why, String.valueOf(ex.getMessage()), ex);
        }
        return attempt.failed(Why.BROKEN_OFF, "The connection broke off", ex);
    }

    /** Reads the head of the answer that counts, those of status 1xx before it passed over. */
    private static Head head(
            final Attempt attempt, final ClientConnection from, final Outgoing request)
            throws IOException {
        for (int i = 0; i <= MOST_INTERIM; i++) {
            attempt.status = null;
            final Head head = Head.read(from, line -> attempt.status = status(line));
            if (head == null) {
                throw new WireFault(WireFault.Kind.ENDED);
            }
            if (attempt.status == null) {
                throw new WireFault(WireFault.Kind.MALFORMED);
            }
            if (attempt.answered() >= 200) {
                return head;
            }
            if (!request.whole()) {
                // One of status 1xx stopped the sending, and the server still waits for the rest.
                attempt.status = null;
                write(attempt, from, request);
            }
        }
        throw new WireFault(WireFault.Kind.MALFORMED);
    }

    /** Reads a status line, or gives {@code null} for a line that is none. */
    private static @Nullable Integer status(final String line) {
        final var parts = STATUS_LINE.matcher(line);
        return parts.matches() ? Integer.valueOf(parts.group(1)) : null;
    }

    /** Reads an answer given once, or the error in its place. */
    private static <A extends WireRecord> Answered<A> once(
            final Attempt attempt,
            final RecordReader<A> reader,
            final Head head,
            final Body body,
            final Limits limits)
            throws IOException {
        final byte[] document = body.whole(limits.largestAnswer());
        if (!attempt.succeeded()) {
            final ContractException error = error(attempt, document);
            attempt.whole = keeps(head, body);
            throw error;
        }
        final Answered<A> answer = answered(attempt, reader, document);
        attempt.whole = keeps(head, body);
        return answer;
    }

    private static PlainAnswer plainAnswer(
            final Attempt attempt, final Head head, final Body body, final Limits limits)
            throws IOException {
        final byte[] bytes = body.whole(limits.largestAnswer());
        attempt.whole = keeps(head, body);
        return new PlainAnswer(attempt.answered(), head.headers(), bytes);
    }

    private static boolean keeps(final Head head, final Body body) {
        return body.leavesTheConnection() && !head.closes();
    }

    /** Keeps the connection of a stream that ended; what follows its last event is seen later. */
    private static void ends(
            final Attempt attempt,
            final ClientConnection from,
            final Head head,
            final Body body,
            final EventReader events) {
        from.endsWith(events);
        attempt.whole = keeps(head, body);
    }

    /** Waits for an event; a stream that ends without its last one is broken off. */
    private static EventReader.Event following(final Attempt attempt, final EventReader events)
            throws IOException {
        // Also when the next event is there already: a stream never quiet has an end too.
        attempt.deadline.left();
        final EventReader.Event event = events.next();
        if (event == null) {
            throw attempt.failed(Why.BROKEN_OFF, "The stream ended without its last answer", null);
        }
        return event;
    }

    private static void counted(final Attempt attempt, final long answers, final Limits limits)
            throws CallFailedException {
        final Long most = limits.mostAnswers();
        if (most != null && answers > most) {
            throw attempt.failed(
                    Why.TOO_MANY_ANSWERS, "The stream has more than " + most + " answers", null);
        }
    }

    /** Asks the caller's own code; what it throws goes on as it is. */
    private static <T> boolean goesOn(
            final Attempt attempt, final Predicate<T> consumer, final T given) {
        try {
            return consumer.test(given);
        } catch (final Throwable ex) {
            attempt.thrown = ex;
            throw ex;
        }
    }

    private static @Nullable Object parsed(final Attempt attempt, final byte[] document)
            throws CallFailedException {
        try {
            return StrictJson.parse(document);
        } catch (final JsonException ex) {
            // Without its cause: a parser's words may hold a part of what was sent.
            throw attempt.failed(Why.UNREADABLE, "The answer is no JSON", null);
        }
    }

    private static <A extends WireRecord> Answered<A> answered(
            final Attempt attempt, final RecordReader<A> reader, final byte[] document)
            throws CallFailedException {
        final Object parsed = parsed(attempt, document);
        final Reading<A> reading = reader.read(parsed);
        final A value = reading.value();
        if (value == null || !(parsed instanceof final Map<?, ?> members)) {
            throw attempt.failed(
                    Why.UNREADABLE,
                    "The answer is not what the contract says: " + reading.faults(),
                    null);
        }
        final Set<String> sent = new LinkedHashSet<>();
        for (final Object name : members.keySet()) {
            sent.add(String.valueOf(name));
        }
        return new Answered<>(value, reading.unknown(), sent);
    }

    /** Reads an error's document. */
    @SuppressWarnings("unchecked")
    private static ContractException error(final Attempt attempt, final byte[] document)
            throws CallFailedException {
        if (parsed(attempt, document) instanceof final Map<?, ?> members
                && members.get("error") instanceof final String name) {
            final Object parameters = members.get("parameters");
            if (parameters == null) {
                return new ContractException(name, attempt.answered(), Map.of());
            }
            if (parameters instanceof Map<?, ?>) {
                return new ContractException(
                        name, attempt.answered(), (Map<String, @Nullable Object>) parameters);
            }
        }
        throw attempt.failed(Why.UNREADABLE, "The error is not what a contract says", null);
    }

    private static String text(final Attempt attempt, final byte[] data)
            throws CallFailedException {
        try {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(data)).toString();
        } catch (final CharacterCodingException ex) {
            throw attempt.failed(Why.UNREADABLE, "An event is no UTF-8", ex);
        }
    }

    /**
     * An answer and what its document held beside it.
     *
     * @param <A> The answer.
     * @param value The answer.
     * @param unknown For each member the contract does not have, the place of the object it is in.
     * @param sent The names of the answer's own members as they came.
     */
    public record Answered<A extends WireRecord>(A value, List<String> unknown, Set<String> sent) {

        /** Copies the names. */
        public Answered {
            unknown = List.copyOf(unknown);
            sent = Set.copyOf(sent);
        }

        /** Names the answer's kind alone: its values and names are the sender's. */
        @Override
        public String toString() {
            return "Answered[" + value.getClass().getSimpleName() + "]";
        }
    }

    /**
     * One header.
     *
     * @param name Its name.
     * @param value Its value.
     */
    public record Header(String name, String value) {

        /** Names no value: it may hold a secret. */
        @Override
        public String toString() {
            return "Header[" + name + "]";
        }
    }

    /**
     * A request sent as given.
     *
     * @param method The HTTP method.
     * @param target The target, with its query.
     * @param headers The headers, without Host and Content-Length.
     * @param body The body, or {@code null} for none.
     */
    public record PlainRequest(
            String method, String target, List<Header> headers, byte @Nullable [] body) {

        /** Names no header's value and no body: either may hold a secret. */
        @Override
        public String toString() {
            return "PlainRequest[" + method + "]";
        }
    }

    /**
     * The body of an upload.
     *
     * @param length How many bytes are sent.
     * @param content Where they are read from; the caller closes it.
     */
    public record Upload(long length, InputStream content) {

        /** Refuses a length below zero. */
        public Upload {
            if (length < 0) {
                throw new IllegalArgumentException("The length of an upload is below zero");
            }
        }

        /** Names no content. */
        @Override
        public String toString() {
            return "Upload[" + length + "]";
        }
    }

    /** Says where the body of a download goes. */
    @FunctionalInterface
    public interface Download {

        /**
         * Asked once, when the status and the headers of a successful answer are there and before a
         * byte of its body was read.
         *
         * @param status The status, a 2xx.
         * @param headers The headers.
         * @return Where the body goes; the caller closes it.
         * @throws IOException If there is no place for it, which ends the call.
         */
        OutputStream into(int status, List<Header> headers) throws IOException;
    }

    /**
     * An answer as it came.
     *
     * @param status The status.
     * @param headers The headers.
     * @param body The body.
     */
    public record PlainAnswer(int status, List<Header> headers, byte[] body) {

        /** Names no header's value and no body: either may hold a secret. */
        @Override
        public String toString() {
            return "PlainAnswer[" + status + "]";
        }
    }

    /**
     * An event as it came.
     *
     * @param name {@code more}, {@code last}, {@code error}, or the server's own name.
     * @param data Its data.
     */
    public record PlainEvent(String name, String data) {

        /** Names no data. */
        @Override
        public String toString() {
            return "PlainEvent[" + name + "]";
        }
    }
}
