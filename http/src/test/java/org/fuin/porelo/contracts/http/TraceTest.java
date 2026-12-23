package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.fuin.porelo.contracts.http.HttpClient.Answered;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** The trace of a call, from the client's tracer to the handler, and what the tracer learns. */
@Timeout(30)
class TraceTest {

    private static final String TRACE = "0af7651916cd43dd8448eb211c80319c";

    private static final String SPAN = "b7ad6b7169203331";

    private static final String PARENT = "00-" + TRACE + "-" + SPAN + "-01";

    private static final String ANSWER = "{\"text\":\"b\"}";

    private static final String BUSY = "{\"error\":\"Busy\",\"parameters\":{}}";

    private static final Text A = new Text("a");

    private static final Limits SOON = Limits.within(Duration.ofSeconds(10));

    /** What the tracer was told, in order. */
    private final List<String> told = new CopyOnWriteArrayList<>();

    private final List<String> seen = new CopyOnWriteArrayList<>();

    /** A tracer that notes what it is told and gives one trace for every call. */
    private ClientTracer giving(final @Nullable TraceContext trace) {
        return operation -> {
            told.add("begin " + operation.path());
            return new ClientCall() {
                @Override
                public @Nullable TraceContext trace() {
                    return trace;
                }

                @Override
                public void ended(final @Nullable String error) {
                    told.add("ended " + error);
                }
            };
        };
    }

    private static HttpClient client(final Path socket, final ClientTracer tracer) {
        return HttpClient.of(new HttpClient.Settings(socket, Duration.ofSeconds(5), null), tracer);
    }

    private static @Nullable Answered<Text> stream(
            final HttpClient client, final Limits limits, final Predicate<Answered<Text>> more)
            throws CallFailedException {
        return client.stream(TestOperation.TAIL, A, Text::read, limits, more);
    }

    private static Answered<Text> call(final HttpClient client, final Limits limits)
            throws CallFailedException {
        return client.call(TestOperation.ECHO, A, Text::read, limits);
    }

    private static String words(final @Nullable TraceContext trace) {
        return trace == null ? "none" : trace.traceparent() + " " + trace.tracestate();
    }

    /** Routes whose wrapper, as a server's span would, reads the trace of each call. */
    private ContractRoutes noting() {
        final Handler handler = (call, answers) -> answers.last(new Text("b"));
        return TestOperation.routes(handler)
                .wrapped(
                        (route, own) ->
                                (call, answers) -> {
                                    seen.add(words(call.trace()));
                                    own.handle(call, answers);
                                });
    }

    @Test
    void aTraceTheTracerGivesArrivesAtTheHandlerForAnAnswerAndForAStream(@TempDir final Path dir)
            throws Exception {
        final TraceContext trace = new TraceContext(PARENT, "vendor=a b,other=1");
        try (Served served = Served.by(dir, noting(), null, null);
                HttpClient client = client(served.socket(), giving(trace))) {
            call(client, SOON);
            stream(client, SOON, more -> true);
        }
        assertThat(seen)
                .as("the trace the handlers saw")
                .containsExactly(PARENT + " vendor=a b,other=1", PARENT + " vendor=a b,other=1");
        assertThat(told)
                .as("what the tracer was told")
                .containsExactly(
                        "begin /Test/Echo", "ended null", "begin /Test/Tail", "ended null");
    }

    private static String request(final String call, final String accept, final String trace) {
        return "POST /Test/"
                + call
                + " HTTP/1.1\r\nHost: localhost\r\nContent-Type: application/json\r\nAccept: "
                + accept
                + "\r\n"
                + trace
                + "Content-Length: 12\r\n\r\n{\"text\":\"a\"}";
    }

    @Test
    void theRequestCarriesTheHeadersOfATraceAndNothingWithoutOne(@TempDir final Path dir)
            throws Exception {
        try (RawServer server =
                new RawServer(
                        dir,
                        line -> {
                            while (true) {
                                line.request();
                                line.json(ANSWER);
                            }
                        })) {
            for (final HttpClient client :
                    List.of(
                            server.client(),
                            client(server.socket, giving(null)),
                            client(server.socket, giving(new TraceContext(PARENT, null))))) {
                try (client) {
                    call(client, SOON);
                    stream(client, SOON, more -> true);
                }
            }
            final String once = request("Echo", "application/json", "");
            final String streamed = request("Tail", "text/event-stream", "");
            final String header = "traceparent: " + PARENT + "\r\n";
            assertThat(server.requests)
                    .as("without a tracer, with one that gives no trace, with one that does")
                    .containsExactly(
                            once,
                            streamed,
                            once,
                            streamed,
                            request("Echo", "application/json", header),
                            request("Tail", "text/event-stream", header));
        }
    }

    @Test
    void theTracerIsAskedOnTheCallersThreadBeforeAConnectionIsOpened(@TempDir final Path dir)
            throws Exception {
        final Thread caller = Thread.currentThread();
        try (RawServer server =
                new RawServer(
                        dir,
                        line -> {
                            line.request();
                            line.json(ANSWER);
                        })) {
            final ClientTracer tracer =
                    operation -> {
                        assertThat(Thread.currentThread()).as("the thread").isSameAs(caller);
                        assertThat(server.connections).as("connections by then").isEmpty();
                        return giving(null).begin(operation);
                    };
            try (HttpClient client = client(server.socket, tracer)) {
                call(client, SOON);
            }
        }
        assertThat(told).as("asked once").containsExactly("begin /Test/Echo", "ended null");
    }

    @Test
    void aPlainRequestIsSentWithoutAskingTheTracer(@TempDir final Path dir) throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.json(ANSWER);
                                });
                HttpClient client = client(server.socket, giving(new TraceContext(PARENT, null)))) {
            client.plain(new HttpClient.PlainRequest("GET", "/a", List.of(), null), SOON);
            assertThat(server.requests)
                    .as("the request as given")
                    .containsExactly("GET /a HTTP/1.1\r\nHost: localhost\r\n\r\n");
        }
        assertThat(told).as("what the tracer was told").isEmpty();
    }

    /** One way a call ends. */
    @FunctionalInterface
    private interface Calling {
        void by(HttpClient client) throws CallFailedException;
    }

    private static Arguments ending(
            final String name,
            final RawServer.Talk talk,
            final Calling calling,
            final @Nullable String error) {
        return Arguments.of(name, talk, calling, error);
    }

    private static void refuse(final RawServer.Line line) throws java.io.IOException {
        line.say(
                "HTTP/1.1 409 Conflict\r\nContent-Type: application/json\r\nContent-Length: "
                        + BUSY.length()
                        + "\r\n\r\n"
                        + BUSY);
    }

    static Stream<Arguments> endings() {
        final Limits brief = Limits.within(Duration.ofMillis(100));
        final RawServer.Talk one =
                line -> {
                    line.beginEvents();
                    line.event("more", "1");
                    line.untilTheCallerEnds();
                };
        return Stream.of(
                ending("an answer", line -> line.json(ANSWER), c -> call(c, SOON), null),
                ending("a contract's error", TraceTest::refuse, c -> call(c, SOON), "Busy"),
                ending("a broken connection", line -> {}, c -> call(c, SOON), "BROKEN_OFF"),
                ending(
                        "a time limit",
                        RawServer.Line::untilTheCallerEnds,
                        c -> call(c, brief),
                        "WHOLE_DEADLINE"),
                ending(
                        "a stream to its last answer",
                        line -> {
                            line.beginEvents();
                            line.event("more", "1");
                            line.event("last", "2");
                            line.say("0\r\n\r\n");
                        },
                        c -> stream(c, SOON, more -> true),
                        null),
                ending(
                        "a stream's error",
                        line -> {
                            line.beginEvents();
                            line.chunk("event: error\ndata: " + BUSY + "\n\n");
                        },
                        c -> stream(c, SOON, more -> true),
                        "Busy"),
                ending("a stream cut off", one, c -> stream(c, brief, m -> true), "WHOLE_DEADLINE"),
                ending(
                        "a stream its consumer ended",
                        one,
                        c -> stream(c, SOON, more -> false),
                        null),
                ending(
                        "a consumer that threw",
                        one,
                        c ->
                                stream(
                                        c,
                                        SOON,
                                        more -> {
                                            throw new UnsupportedOperationException("its own");
                                        }),
                        "java.lang.UnsupportedOperationException"),
                ending(
                        "a consumer that threw another call's error",
                        one,
                        c ->
                                stream(
                                        c,
                                        SOON,
                                        more -> {
                                            throw new ContractException("Other", 404, Map.of());
                                        }),
                        ContractException.class.getName()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("endings")
    void theTracerLearnsOnceHowACallEnded(
            final String name,
            final RawServer.Talk talk,
            final Calling calling,
            final @Nullable String error,
            @TempDir final Path dir)
            throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    talk.with(line);
                                });
                HttpClient client = client(server.socket, giving(null))) {
            catchThrowable(() -> calling.by(client));
        }
        assertThat(told).as(name).hasSize(2).last().isEqualTo("ended " + error);
    }

    @Test
    void theTracerLearnsThatNothingAnswers(@TempDir final Path dir) {
        try (HttpClient client = client(dir.resolve("absent.sock"), giving(null))) {
            catchThrowable(() -> call(client, SOON));
        }
        assertThat(told)
                .as("what the tracer was told")
                .containsExactly("begin /Test/Echo", "ended NOT_CONNECTED");
    }

    /** A call whose end the tracer cannot take. */
    private ClientCall failingAtItsEnd() {
        return new ClientCall() {
            @Override
            public @Nullable TraceContext trace() {
                return null;
            }

            @Override
            public void ended(final @Nullable String error) {
                told.add("ended " + error);
                throw new IllegalStateException("the tracer broke");
            }
        };
    }

    @Test
    void aTracerThatThrowsAtTheEndHidesNoErrorAndLeavesTheConnection(@TempDir final Path dir)
            throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    refuse(line);
                                    line.request();
                                    line.json(ANSWER);
                                    line.request();
                                    refuse(line);
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = client(server.socket, operation -> failingAtItsEnd())) {
            for (int i = 0; i < 2; i++) {
                assertThatThrownBy(() -> call(client, SOON))
                        .as("the call's own error, the tracer's beside it")
                        .isInstanceOf(ContractException.class)
                        .satisfies(
                                ex ->
                                        assertThat(ex.getSuppressed())
                                                .singleElement()
                                                .isInstanceOf(IllegalStateException.class));
                if (i == 0) {
                    assertThatThrownBy(() -> call(client, SOON))
                            .as("the tracer's error after an answer")
                            .isInstanceOf(IllegalStateException.class)
                            .hasMessage("the tracer broke");
                }
            }
            assertThat(server.connections).as("one connection served all").hasSize(1);
        }
        assertThat(told)
                .as("one end for each call, also when the tracer threw at it")
                .containsExactly("ended Busy", "ended null", "ended Busy");
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void aTracerThatThrowsBeforeTheCallKeepsItFromBeingMade(
            final boolean atBegin, @TempDir final Path dir) throws Exception {
        final ClientTracer tracer =
                operation -> {
                    if (atBegin) {
                        throw new IllegalStateException("the tracer broke");
                    }
                    return new ClientCall() {
                        @Override
                        public @Nullable TraceContext trace() {
                            throw new IllegalStateException("the tracer broke");
                        }

                        @Override
                        public void ended(final @Nullable String error) {
                            told.add("ended " + error);
                        }
                    };
                };
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.json(ANSWER);
                                });
                HttpClient client = client(server.socket, tracer)) {
            assertThatThrownBy(() -> call(client, SOON))
                    .as("the tracer's error")
                    .hasMessage("the tracer broke");
            assertThat(server.connections).as("no connection was opened").isEmpty();
            client.plain(new HttpClient.PlainRequest("GET", "/a", List.of(), null), SOON);
            assertThat(server.requests).as("the client still serves").hasSize(1);
        }
        assertThat(told)
                .as("a call that began is told its end")
                .isEqualTo(atBegin ? List.of() : List.of("ended java.lang.IllegalStateException"));
    }

    static Stream<Arguments> received() {
        final String long512 = "a=" + "x".repeat(510);
        return Stream.of(
                Arguments.of("none", List.of(), "none"),
                Arguments.of("a good one", List.of("Traceparent: " + PARENT), PARENT + " null"),
                Arguments.of(
                        "no hexadecimal",
                        List.of("traceparent: 00-" + "g".repeat(32) + "-" + SPAN + "-01"),
                        "none"),
                Arguments.of("cut short", List.of("traceparent: 00-" + TRACE), "none"),
                Arguments.of("too long", List.of("traceparent: " + PARENT + "-01"), "none"),
                Arguments.of(
                        "a trace id of zeros",
                        List.of("traceparent: 00-" + "0".repeat(32) + "-" + SPAN + "-01"),
                        "none"),
                Arguments.of(
                        "a span id of zeros",
                        List.of("traceparent: 00-" + TRACE + "-" + "0".repeat(16) + "-01"),
                        "none"),
                Arguments.of(
                        "two of them",
                        List.of("traceparent: " + PARENT, "traceparent: " + PARENT),
                        "none"),
                Arguments.of("a state alone", List.of("tracestate: a=1"), "none"),
                Arguments.of(
                        "the longest state",
                        List.of("traceparent: " + PARENT, "tracestate: " + long512),
                        PARENT + " " + long512),
                Arguments.of(
                        "a state too long",
                        List.of("traceparent: " + PARENT, "tracestate: " + long512 + "x"),
                        PARENT + " null"),
                Arguments.of(
                        "a state with a control character",
                        List.of("traceparent: " + PARENT, "tracestate: a=1,\tb=2"),
                        PARENT + " null"),
                Arguments.of(
                        "a state past ASCII",
                        List.of("traceparent: " + PARENT, "tracestate: a=\u00fc"),
                        PARENT + " null"),
                Arguments.of(
                        "a state in two headers",
                        List.of("traceparent: " + PARENT, "tracestate: a=1", "tracestate: b=2"),
                        PARENT + " a=1,b=2"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("received")
    void aMalformedTraceRefusesNoCallAndIsNotSeen(
            final String name,
            final List<String> headers,
            final String expected,
            @TempDir final Path dir)
            throws Exception {
        try (Served served = Served.by(dir, noting(), null, null);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.post("/Test/Echo", "{\"text\":\"a\"}", headers.toArray(String[]::new));
            assertThat(caller.answer().status()).as("the status with %s", name).isEqualTo(200);
        }
        assertThat(seen).as("what the handler saw of %s", name).containsExactly(expected);
    }

    @Test
    void aTraceIsMadeOfWellFormedValuesAloneAndItsTextLeavesTheStateOut() {
        assertThatThrownBy(() -> new TraceContext("s3cret", null))
                .as("a malformed traceparent")
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageNotContaining("s3cret");
        for (final String state : List.of("", " s3cret", "s3cret ", "s3cret\r\nHost: other")) {
            assertThatThrownBy(() -> new TraceContext(PARENT, state))
                    .as("a malformed tracestate")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageNotContaining("s3cret");
        }
        assertThat(new TraceContext(PARENT, "a=s3cret").toString())
                .as("what a log would show")
                .contains(PARENT)
                .doesNotContain("s3cret");
    }
}
