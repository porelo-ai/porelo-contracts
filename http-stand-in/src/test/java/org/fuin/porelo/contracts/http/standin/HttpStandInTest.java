package org.fuin.porelo.contracts.http.standin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.CallFailedException.Why;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ContractOperation;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.HttpClient.Header;
import org.fuin.porelo.contracts.http.HttpClient.PlainAnswer;
import org.fuin.porelo.contracts.http.HttpClient.PlainEvent;
import org.fuin.porelo.contracts.http.HttpClient.PlainRequest;
import org.fuin.porelo.contracts.http.Limits;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/** The stand-in, called by the library's own client: what a consumer's tests rest on. */
@Timeout(30)
class HttpStandInTest {

    /** The calls of the tests' contract. */
    private enum Operation implements ContractOperation {
        ECHO,
        TAIL;

        @Override
        public String contract() {
            return "Test";
        }

        @Override
        public String call() {
            return this == ECHO ? "Echo" : "Tail";
        }

        @Override
        public String function() {
            return "";
        }

        @Override
        public boolean streams() {
            return this == TAIL;
        }

        @Override
        public Set<String> members() {
            return Set.of("text");
        }
    }

    private static final String REQUEST =
            "POST /Test/Echo HTTP/1.1\r\nHost: x\r\nContent-Length: 2\r\n\r\n{}";

    private static final Limits SOON = Limits.within(Duration.ofSeconds(10));

    /** Long enough for an answer's head on a loaded machine, since some calls expect its status. */
    private static final Limits BRIEF = Limits.within(Duration.ofSeconds(2));

    private static final Text A = new Text("a");

    @TempDir private Path dir;

    private HttpStandIn standIn;

    private HttpClient client;

    @BeforeEach
    void start() throws Exception {
        standIn = HttpStandIn.at(dir.resolve("s.sock"));
        client =
                HttpClient.of(
                        new HttpClient.Settings(standIn.socket(), Duration.ofSeconds(5), null));
    }

    @AfterEach
    void stop() {
        client.close();
        standIn.close();
        assertThat(standIn.socket()).doesNotExist();
    }

    private Text echo(final Limits limits) throws CallFailedException {
        return client.call(Operation.ECHO, A, Text::read, limits).value();
    }

    private PlainAnswer get(final String target) throws CallFailedException {
        return client.plain(new PlainRequest("GET", target, List.of(), null), SOON);
    }

    private static String text(final PlainAnswer answer) {
        return new String(answer.body(), StandardCharsets.UTF_8);
    }

    private static byte[] bytes(final String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static void assertFailed(
            final ThrowingCallable call, final Why why, final @Nullable Integer status) {
        assertThatThrownBy(call)
                .isInstanceOfSatisfying(
                        CallFailedException.class,
                        ex -> {
                            assertThat(ex.why()).isEqualTo(why);
                            assertThat(ex.written()).isTrue();
                            assertThat(ex.status()).isEqualTo(status);
                        });
    }

    @Test
    void aScriptsFailureAfterItsAnswerReachesTheTestAtTheEnd() throws Exception {
        // The caller got its answer, so without this the test would pass on a failed assertion.
        final HttpStandIn other = HttpStandIn.at(dir.resolve("o.sock"));
        other.on(
                Operation.ECHO,
                (received, answering) -> {
                    answering.document(Map.of("text", "a"));
                    throw new AssertionError("the call was another one");
                });
        try (SocketChannel caller =
                SocketChannel.open(UnixDomainSocketAddress.of(other.socket()))) {
            caller.write(
                    ByteBuffer.wrap(
                            bytes(
                                    "POST /Test/Echo HTTP/1.1\r\nHost: localhost\r\n"
                                            + "Content-Length: 12\r\n\r\n{\"text\":\"a\"}")));
            // Until the end, which comes once the failure is kept.
            assertThat(
                            new String(
                                    Channels.newInputStream(caller).readAllBytes(),
                                    StandardCharsets.UTF_8))
                    .startsWith("HTTP/1.1 200");
        }
        assertThatThrownBy(other::close)
                .isInstanceOf(AssertionError.class)
                .hasRootCauseMessage("the call was another one");
    }

    @Test
    void anAnswerThatIsNoStrictJsonIsUnreadable() {
        standIn.on(
                Operation.ECHO,
                (received, answering) ->
                        answering.raw(
                                200,
                                List.of(new Header("Content-Type", "application/json")),
                                bytes("{\"text\":\"a\nb\"}")));

        assertFailed(() -> echo(SOON), Why.UNREADABLE, 200);
    }

    @Test
    void aScriptGetsTheCallAndAnswersADocumentOrAnError() throws Exception {
        standIn.on(
                Operation.ECHO,
                (received, answering) ->
                        answering.document(Map.of("text", received.document().get("text") + "!")));
        assertThat(echo(SOON)).isEqualTo(new Text("a!"));
        standIn.on(
                Operation.ECHO,
                (received, answering) -> answering.error("Busy", 409, Map.of("by", "x")));
        assertThatThrownBy(() -> echo(SOON))
                .isInstanceOfSatisfying(
                        ContractException.class,
                        ex -> {
                            assertThat(ex.error()).isEqualTo("Busy");
                            assertThat(ex.status()).isEqualTo(409);
                            assertThat(ex.parameters()).isEqualTo(Map.of("by", "x"));
                        });
    }

    @Test
    void everyRequestIsKeptAsItCame() throws Exception {
        final byte[] body = {0, (byte) 0xFF, '\r', '\n'};
        client.plain(
                new PlainRequest(
                        "PUT",
                        "/a%2Fb?c=d",
                        List.of(new Header("X-a", "1"), new Header("x-A", "2")),
                        body),
                SOON);
        get("/other");
        assertThat(standIn.received()).hasSize(2);
        final Received first = standIn.received().getFirst();
        assertThat(first.method()).isEqualTo("PUT");
        assertThat(first.target()).isEqualTo("/a%2Fb?c=d");
        assertThat(first.headers())
                .containsExactly(
                        new Header("Host", "localhost"),
                        new Header("X-a", "1"),
                        new Header("x-A", "2"),
                        new Header("Content-Length", "4"));
        assertThat(first.header("x-a")).isEqualTo("1");
        assertThat(first.header("absent")).isNull();
        assertThat(first.body()).isEqualTo(body);
        assertThat(first.toString()).doesNotContain("a%2Fb", "localhost");
    }

    @Test
    void aTargetStandsForItsQueriesUntilOneHasAScriptOfItsOwn() throws Exception {
        standIn.on(
                        "GET",
                        "/items",
                        (received, answering) -> answering.raw(200, List.of(), bytes("all")))
                .on(
                        "GET",
                        "/items?id=1",
                        (received, answering) -> answering.raw(201, List.of(), bytes("one")));
        assertThat(text(get("/items"))).isEqualTo("all");
        assertThat(text(get("/items?id=2"))).isEqualTo("all");
        assertThat(get("/items?id=1").status()).isEqualTo(201);
    }

    @Test
    void whatNoScriptStandsForIsNotFoundUnlessOtherwiseSays() throws Exception {
        for (final String target : List.of("/openapi", "/Test/Echo")) {
            final PlainAnswer missing = get(target);
            assertThat(missing.status()).isEqualTo(404);
            assertThat(text(missing))
                    .isEqualTo(
                            "{\"error\":\"MethodNotFound\",\"parameters\":{\"method\":\""
                                    + target.substring(1)
                                    + "\"}}");
        }
        standIn.on(Operation.TAIL, (received, answering) -> answering.document(Map.of("text", "t")))
                .otherwise(
                        (received, answering) ->
                                answering.document(Map.of("text", received.target())));
        assertThat(echo(SOON)).isEqualTo(new Text("/Test/Echo"));
        assertThat(text(get("/openapi"))).isEqualTo("{\"text\":\"/openapi\"}");
        assertThat(client.call(Operation.TAIL, A, Text::read, SOON).value())
                .as("one with a script of its own keeps it")
                .isEqualTo(new Text("t"));
        assertThat(standIn.received()).hasSize(5);
    }

    @Test
    void anyTextIsGivenAsTheDescription() throws Exception {
        standIn.otherwise((received, answering) -> answering.breakOff())
                .describing("no JSON \u00fc");
        final PlainAnswer answer = get("/openapi");
        assertThat(answer.status()).isEqualTo(200);
        assertThat(text(answer)).isEqualTo("no JSON \u00fc");
        assertThat(answer.headers()).contains(new Header("Content-Type", "application/json"));
    }

    @Test
    void eventsAreSentOneByOneUnderAnyName() throws Exception {
        final CountDownLatch first = new CountDownLatch(1);
        standIn.on(
                Operation.TAIL,
                (received, answering) -> {
                    answering.more(Map.of("text", "1"));
                    try {
                        // Only a caller that has the first event lets the second one go.
                        assertThat(first.await(5, TimeUnit.SECONDS)).isTrue();
                    } catch (final InterruptedException ex) {
                        throw new IllegalStateException(ex);
                    }
                    answering.last(Map.of("text", "2"));
                });
        final var last =
                client.stream(
                        Operation.TAIL,
                        A,
                        Text::read,
                        SOON,
                        more -> {
                            first.countDown();
                            return true;
                        });
        assertThat(last).isNotNull().satisfies(it -> assertThat(it.value().text()).isEqualTo("2"));

        standIn.on(
                "GET",
                "/events",
                (received, answering) -> {
                    answering.event("board", "a\nb");
                    answering.error("Busy", 409, Map.of());
                });
        final List<PlainEvent> events = new ArrayList<>();
        client.plainStream(new PlainRequest("GET", "/events", List.of(), null), SOON, events::add);
        assertThat(events)
                .containsExactly(
                        new PlainEvent("board", "a\nb"),
                        new PlainEvent("error", "{\"error\":\"Busy\",\"parameters\":{}}"));
        standIn.on("GET", "/events", (received, answering) -> answering.event("board", "c"));
        assertFailed(
                () ->
                        client.plainStream(
                                new PlainRequest("GET", "/events", List.of(), null),
                                SOON,
                                event -> true),
                Why.BROKEN_OFF,
                200);
    }

    @Test
    void nothingLeavesACallUnansweredAndAStreamQuietUntilTheCallerCloses() throws Throwable {
        final CountDownLatch closed = new CountDownLatch(3);
        standIn.on(
                Operation.ECHO,
                (received, answering) -> {
                    answering.nothing();
                    closed.countDown();
                });
        assertFailed(() -> echo(BRIEF), Why.WHOLE_DEADLINE, null);
        standIn.on(
                Operation.TAIL,
                (received, answering) -> {
                    answering.more(Map.of("text", "1"));
                    answering.nothing();
                    closed.countDown();
                });
        for (final boolean cancels : List.of(true, false)) {
            final ThrowingCallable stream =
                    () -> client.stream(Operation.TAIL, A, Text::read, BRIEF, more -> !cancels);
            if (cancels) {
                stream.call();
            } else {
                assertFailed(stream, Why.WHOLE_DEADLINE, 200);
            }
        }
        assertThat(closed.await(5, TimeUnit.SECONDS)).as("each script saw the end").isTrue();
    }

    @Test
    void nothingReturnsWhenTheStandInClosesTheConnection() throws Exception {
        final CountDownLatch entered = new CountDownLatch(1);
        final CountDownLatch returned = new CountDownLatch(1);
        standIn.on(
                Operation.ECHO,
                (received, answering) -> {
                    entered.countDown();
                    answering.nothing();
                    returned.countDown();
                });
        final Thread closing =
                Thread.ofPlatform()
                        .start(
                                () -> {
                                    try {
                                        entered.await();
                                        Thread.sleep(50);
                                    } catch (final InterruptedException ex) {
                                        return;
                                    }
                                    standIn.closeConnections();
                                });
        assertFailed(() -> echo(SOON), Why.BROKEN_OFF, null);
        assertThat(returned.await(5, TimeUnit.SECONDS)).isTrue();
        closing.join();
    }

    @Test
    void aCallIsBrokenOffBeforeAndInTheMiddleOfAnAnswer() {
        standIn.on(Operation.ECHO, (received, answering) -> answering.breakOff());
        assertFailed(() -> echo(SOON), Why.BROKEN_OFF, null);
        standIn.on(
                Operation.ECHO,
                (received, answering) ->
                        answering.breakOffInAnswer(200, List.of(), bytes("{\"text\":\"b\"}"), 5));
        assertFailed(() -> echo(SOON), Why.BROKEN_OFF, 200);
        assertThat(standIn.received()).as("each was read whole first").hasSize(2);
    }

    @Test
    void aStreamIsBrokenOffBetweenAndInTheMiddleOfEvents() {
        final List<String> got = new ArrayList<>();
        final ThrowingCallable stream =
                () ->
                        client.stream(
                                Operation.TAIL,
                                A,
                                Text::read,
                                SOON,
                                more -> got.add(more.value().text()));
        standIn.on(
                Operation.TAIL,
                (received, answering) -> {
                    answering.more(Map.of("text", "1"));
                    answering.breakOff();
                });
        assertFailed(stream, Why.BROKEN_OFF, 200);
        standIn.on(
                Operation.TAIL,
                (received, answering) -> {
                    answering.more(Map.of("text", "2"));
                    answering.breakOffInEvent("last", "{\"text\":\"3\"}", 6);
                });
        assertFailed(stream, Why.BROKEN_OFF, 200);
        assertThat(got).containsExactly("1", "2");
    }

    @Test
    void aKeptConnectionIsClosedOnDemandAndByAnAnswerThatSaysSo() throws Exception {
        standIn.on(
                Operation.ECHO, (received, answering) -> answering.document(Map.of("text", "b")));
        // Often: an end the caller sees only a moment later breaks the next call now and then.
        final boolean windows = OS.WINDOWS.isCurrentOs();
        final int times = windows ? 20 : 300;
        for (int i = 0; i < times; i++) {
            assertThat(echo(SOON)).isEqualTo(new Text("b"));
            standIn.closeConnections();
            if (windows) {
                Thread.sleep(100);
            }
        }
        standIn.on(
                Operation.ECHO,
                (received, answering) ->
                        answering.raw(
                                200,
                                List.of(new Header("Connection", "close")),
                                bytes("{\"text\":\"c\"}")));
        assertThat(echo(SOON)).isEqualTo(new Text("c"));
        assertThat(echo(SOON)).isEqualTo(new Text("c"));
        assertThat(standIn.received()).as("no call came twice").hasSize(times + 2);
    }

    @Test
    void aRawBodyThatIsFramedAlreadyGetsNoLength() throws Exception {
        final Header chunked = new Header("Transfer-Encoding", "chunked");
        standIn.on(
                "GET",
                "/raw",
                (received, answering) ->
                        answering.raw(418, List.of(chunked), bytes("2\r\nhi\r\n0\r\n\r\n")));
        for (int i = 0; i < 2; i++) {
            final PlainAnswer answer = get("/raw");
            assertThat(answer.status()).isEqualTo(418);
            assertThat(answer.headers()).containsExactly(chunked);
            assertThat(text(answer)).isEqualTo("hi");
        }
    }

    @Test
    void aRawAnswerShorterThanItsLengthStaysUnfinishedWithNothingBehindIt() {
        final List<Header> longer = List.of(new Header("Content-Length", "100"));
        standIn.on(
                "GET",
                "/raw",
                (received, answering) -> {
                    answering.raw(200, longer, bytes("{"));
                    answering.nothing();
                });
        final var request = new PlainRequest("GET", "/raw", List.of(), null);
        assertFailed(() -> client.plain(request, BRIEF), Why.WHOLE_DEADLINE, 200);
        standIn.on("GET", "/raw", (received, answering) -> answering.raw(200, longer, bytes("{")));
        assertFailed(() -> client.plain(request, SOON), Why.BROKEN_OFF, 200);
    }

    @Test
    void aScriptThatFailsOrForgetsItsAnswerIsHeardByTheCaller() {
        standIn.on(Operation.ECHO, (received, answering) -> {});
        assertThatThrownBy(() -> echo(SOON))
                .isInstanceOfSatisfying(
                        ContractException.class, ex -> assertThat(ex.error()).isEqualTo("Failed"));
        standIn.on(
                Operation.ECHO,
                (received, answering) -> {
                    throw new AssertionError("not what was expected");
                });
        assertThatThrownBy(() -> echo(SOON))
                .isInstanceOfSatisfying(
                        ContractException.class,
                        ex ->
                                assertThat(String.valueOf(ex.parameters().get("message")))
                                        .contains("not what was expected"));
    }

    @Test
    void aLargeAnswerReachesACallerThatReadsLate() throws Exception {
        final String large = "x".repeat(4 << 20);
        standIn.on(
                Operation.ECHO, (received, answering) -> answering.document(Map.of("text", large)));
        try (SocketChannel caller =
                SocketChannel.open(UnixDomainSocketAddress.of(standIn.socket()))) {
            caller.write(ByteBuffer.wrap(bytes(REQUEST)));
            Thread.sleep(300);
            caller.shutdownOutput();
            final String answer =
                    new String(
                            Channels.newInputStream(caller).readAllBytes(), StandardCharsets.UTF_8);
            assertThat(answer).startsWith("HTTP/1.1 200").endsWith(large + "\"}");
        }
    }

    /** A stream whose large event another thread writes, with no room for all of it yet. */
    private void whileAnEventIsHalfWritten(final String large, final Script then) {
        standIn.on(
                Operation.TAIL,
                (received, answering) -> {
                    answering.more(Map.of("text", "1"));
                    final Thread writing =
                            Thread.ofPlatform()
                                    .daemon()
                                    .name("half-written")
                                    .start(
                                            () -> {
                                                try {
                                                    answering.event("more", large);
                                                } catch (final IOException ex) {
                                                    // What the caller sees is asserted.
                                                }
                                            });
                    try {
                        Thread.sleep(300);
                        then.answer(received, answering);
                        writing.join();
                    } catch (final InterruptedException ex) {
                        throw new IllegalStateException(ex);
                    }
                });
    }

    private String streamed(final Duration late) throws Exception {
        try (SocketChannel caller =
                SocketChannel.open(UnixDomainSocketAddress.of(standIn.socket()))) {
            caller.write(ByteBuffer.wrap(bytes(REQUEST.replace("Echo", "Tail"))));
            Thread.sleep(late);
            caller.shutdownOutput();
            return new String(
                    Channels.newInputStream(caller).readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void eventsWrittenByTwoThreadsNeverMix() throws Exception {
        final String large = "x".repeat(4 << 20);
        whileAnEventIsHalfWritten(large, (received, answering) -> answering.event("more", "2"));
        assertThat(streamed(Duration.ofMillis(600)).contains(large)).as("in one piece").isTrue();
    }

    @Test
    void anInterruptedWriteEndsTheConnection() throws Exception {
        whileAnEventIsHalfWritten(
                "x".repeat(4 << 20),
                (received, answering) -> {
                    Thread.getAllStackTraces().keySet().stream()
                            .filter(each -> each.getName().equals("half-written"))
                            .forEach(Thread::interrupt);
                    // Else it waits for the caller, and the caller for the rest of the event.
                    answering.nothing();
                });
        try (SocketChannel caller =
                SocketChannel.open(UnixDomainSocketAddress.of(standIn.socket()))) {
            caller.write(ByteBuffer.wrap(bytes(REQUEST.replace("Echo", "Tail"))));
            Thread.sleep(600);
            final var ended =
                    CompletableFuture.supplyAsync(
                            () -> {
                                final ByteBuffer into = ByteBuffer.allocate(1 << 16);
                                try {
                                    while (caller.read(into.clear()) >= 0) {
                                        // What was written before the interrupt.
                                    }
                                } catch (final IOException ex) {
                                    // A reset, which is an end too.
                                }
                                return true;
                            });
            assertThat(ended.get(5, TimeUnit.SECONDS)).isTrue();
        }
    }

    @Test
    @EnabledOnOs(OS.WINDOWS)
    void noConnectionIsKeptThatItsCallerHasClosed() throws Exception {
        // Windows misses an end only now and then, and mostly under load.
        standIn.on(
                Operation.ECHO, (received, answering) -> answering.document(Map.of("text", "b")));
        final List<CompletableFuture<Void>> callers = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            callers.add(
                    CompletableFuture.runAsync(
                            this::callAndLeaveOften,
                            Executors.newThreadPerTaskExecutor(
                                    Thread.ofPlatform().daemon().factory())));
        }
        for (final CompletableFuture<Void> each : callers) {
            each.get(25, TimeUnit.SECONDS);
        }
        final long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (standIn.open() > 0 && System.nanoTime() < until) {
            Thread.sleep(50);
        }
        assertThat(standIn.open()).as("connections still kept").isZero();
    }

    private void callAndLeaveOften() {
        for (int i = 0; i < 3000; i++) {
            try (SocketChannel caller =
                    SocketChannel.open(UnixDomainSocketAddress.of(standIn.socket()))) {
                caller.write(ByteBuffer.wrap(bytes(REQUEST)));
                final ByteBuffer into = ByteBuffer.allocate(1024);
                String got = "";
                while (!got.endsWith("{\"text\":\"b\"}")) {
                    assertThat(caller.read(into)).as("read behind '%s'", got).isPositive();
                    got = new String(into.array(), 0, into.position(), StandardCharsets.UTF_8);
                }
            } catch (final IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }
    }
}
