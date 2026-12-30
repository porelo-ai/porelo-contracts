package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.fuin.porelo.contracts.http.Failures.assertFailed;
import static org.fuin.porelo.contracts.http.Failures.failed;
import static org.fuin.porelo.contracts.http.Failures.later;
import static org.fuin.porelo.contracts.http.Failures.outcome;

import java.io.IOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.fuin.porelo.contracts.http.CallFailedException.Why;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** A call answered once: its connection, its limits and what a failure says. */
@Timeout(30)
class HttpClientTest {

    private static final Limits SOON = Limits.within(Duration.ofSeconds(10));

    private static final Text A = new Text("a");

    private static final String OK = "HTTP/1.1 200 OK\r\n";

    private static Text echo(final HttpClient client) throws CallFailedException {
        return client.call(TestOperation.ECHO, A, Text::read, SOON).value();
    }

    @Test
    void nothingAnsweringIsToldByConnectAndByTheFirstCall(@TempDir final Path dir) {
        try (HttpClient client = Served.client(dir.resolve("absent.sock"))) {
            assertFailed(client::connect, Why.NOT_CONNECTED, false);
            assertFailed(() -> echo(client), Why.NOT_CONNECTED, false);
        }
    }

    @Test
    void connectOpensTheConnectionTheFirstCallTakes(@TempDir final Path dir) throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.json("{\"text\":\"b\"}");
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            assertThat(client.connect().connect()).isSameAs(client);
            assertThat(echo(client)).isEqualTo(new Text("b"));
            assertThat(server.connections).hasSize(1);
            assertThat(server.requests)
                    .containsExactly(
                            "POST /Test/Echo HTTP/1.1\r\n"
                                    + "Host: localhost\r\n"
                                    + "Content-Type: application/json\r\n"
                                    + "Accept: application/json\r\n"
                                    + "Content-Length: 12\r\n\r\n"
                                    + "{\"text\":\"a\"}");
        }
    }

    /** Fills a socket's backlog, so that the next connect waits until somebody accepts. */
    private static ServerSocketChannel full(final Path socket, final List<SocketChannel> held)
            throws IOException {
        final ServerSocketChannel server = ServerSocketChannel.open(StandardProtocolFamily.UNIX);
        server.bind(UnixDomainSocketAddress.of(socket), 1);
        for (int i = 0; i < 2; i++) {
            held.add(SocketChannel.open(UnixDomainSocketAddress.of(socket)));
        }
        return server;
    }

    // Elsewhere a full queue refuses a connection and makes none wait.
    @Test
    @EnabledOnOs(OS.LINUX)
    void aConnectEndsAtItsOwnLimitAtTheCallsAndWhenTheClientIsClosed(@TempDir final Path dir)
            throws Exception {
        final List<SocketChannel> held = new ArrayList<>();
        final Path socket = dir.resolve("full.sock");
        try (ServerSocketChannel server = full(socket, held)) {
            try (HttpClient client =
                    HttpClient.of(new HttpClient.Settings(socket, Duration.ofMillis(100), null))) {
                assertFailed(client::connect, Why.NOT_CONNECTED, false);
                assertFailed(() -> echo(client), Why.NOT_CONNECTED, false);
            }
            final HttpClient patient = Served.client(socket);
            assertFailed(
                    () ->
                            patient.call(
                                    TestOperation.ECHO,
                                    A,
                                    Text::read,
                                    Limits.within(Duration.ofMillis(100))),
                    Why.WHOLE_DEADLINE,
                    false);
            final var connecting = later(() -> echo(patient));
            Thread.sleep(200);
            assertThat(connecting).isNotDone();
            patient.close();
            assertFailed(outcome(connecting), Why.CLOSED, false);
        } finally {
            for (final SocketChannel each : held) {
                each.close();
            }
        }
    }

    @Test
    void everyNewConnectionIsCheckedBeforeAByteIsWritten(@TempDir final Path dir) throws Exception {
        final List<SocketChannel> checked = new CopyOnWriteArrayList<>();
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.json("{\"text\":\"b\"}");
                                });
                HttpClient client =
                        HttpClient.of(
                                new HttpClient.Settings(
                                        server.socket,
                                        Duration.ofSeconds(5),
                                        channel -> {
                                            checked.add(channel);
                                            if (checked.size() == 3) {
                                                throw new SecurityException("another account's");
                                            }
                                        }))) {
            echo(client);
            awaitClosed(server.connections.getFirst());
            echo(client);
            awaitClosed(server.connections.get(1));
            assertFailed(() -> echo(client), Why.WRONG_OWNER, false);
            assertThat(checked).hasSize(3).doesNotHaveDuplicates();
            assertThat(checked.get(2).isOpen()).isFalse();
            assertThat(server.requests).as("the refused one got no byte").hasSize(2);
        }
    }

    private static void awaitClosed(final SocketChannel channel) {
        final long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (channel.isOpen() && System.nanoTime() < until) {
            Thread.onSpinWait();
        }
        assertThat(channel.isOpen()).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "Connection: close\r\n"})
    void aKeptConnectionTheServerClosedIsOpenedAnewAndEachCallSentOnce(
            final String closing, @TempDir final Path dir) throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.say(
                                            OK
                                                    + closing
                                                    + "Content-Length: 12\r\n\r\n{\"text\":\"b\"}");
                                    if (!closing.isEmpty()) {
                                        // Said to be closed, and open for a while yet.
                                        line.untilTheCallerEnds();
                                    }
                                });
                HttpClient client = server.client()) {
            for (int i = 1; i <= 3; i++) {
                assertThat(echo(client)).isEqualTo(new Text("b"));
                if (closing.isEmpty()) {
                    awaitClosed(server.connections.get(i - 1));
                }
            }
            assertThat(server.connections).hasSize(3);
            assertThat(server.requests).hasSize(3);
        }
    }

    @Test
    void whatTheServerSentUnaskedIsNeverTakenForAnAnswer(@TempDir final Path dir) throws Exception {
        final CountDownLatch said = new CountDownLatch(1);
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    if (line.number == 1) {
                                        line.json("{\"text\":\"b\"}");
                                        line.json("{\"text\":\"unasked\"}");
                                        said.countDown();
                                    } else {
                                        line.json("{\"text\":\"c\"}");
                                    }
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            assertThat(echo(client)).isEqualTo(new Text("b"));
            said.await();
            assertThat(echo(client)).isEqualTo(new Text("c"));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "HTTP/1.1 2"})
    void aCallCutOffAfterItWasWrittenIsSaidSoAndNotSentAgain(
            final String part, @TempDir final Path dir) throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.say(part);
                                });
                HttpClient client = server.client()) {
            assertFailed(() -> echo(client), Why.BROKEN_OFF, true);
            Thread.sleep(100);
            assertThat(server.requests).hasSize(1);
            assertThat(server.connections).hasSize(1);
        }
    }

    static Stream<Arguments> unreadable() {
        final String json = "{\"text\":\"b\"}";
        return Stream.of(
                Arguments.of("no JSON", OK + "Content-Length: 1\r\n\r\nx", Why.UNREADABLE),
                Arguments.of("no object", OK + "Content-Length: 2\r\n\r\n[]", Why.UNREADABLE),
                Arguments.of("a fault", OK + "Content-Length: 2\r\n\r\n{}", Why.UNREADABLE),
                Arguments.of(
                        "two lengths",
                        OK + "Content-Length: 12\r\nContent-Length: 12\r\n\r\n" + json,
                        Why.UNREADABLE),
                Arguments.of(
                        "a length and a coding",
                        OK + "Content-Length: 12\r\nTransfer-Encoding: chunked\r\n\r\n" + json,
                        Why.UNREADABLE),
                Arguments.of(
                        "a length that is none",
                        OK + "Content-Length: 0x1\r\n\r\n",
                        Why.UNREADABLE),
                Arguments.of(
                        "another coding", OK + "Transfer-Encoding: gzip\r\n\r\n", Why.UNREADABLE),
                Arguments.of("no length at all", OK + "\r\n" + json, Why.UNREADABLE),
                Arguments.of("a bare line feed", OK + "A: b\n\r\n", Why.UNREADABLE),
                Arguments.of("a folded header", OK + "A: b\r\n c\r\n\r\n", Why.UNREADABLE),
                Arguments.of(
                        "a broken chunk",
                        OK + "Transfer-Encoding: chunked\r\n\r\nz\r\n",
                        Why.UNREADABLE),
                Arguments.of(
                        "a chunk without its end",
                        OK + "Transfer-Encoding: chunked\r\n\r\n1\r\nabc\r\n",
                        Why.UNREADABLE),
                Arguments.of(
                        "a stream",
                        OK
                                + "Content-Type: text/event-stream\r\nTransfer-Encoding: chunked\r\n\r\n",
                        Why.UNREADABLE),
                Arguments.of(
                        "a length over the bound",
                        OK + "Content-Length: 101\r\n\r\n",
                        Why.TOO_LARGE),
                Arguments.of(
                        "chunks over the bound",
                        OK + "Transfer-Encoding: chunked\r\n\r\n65\r\n" + "x".repeat(101),
                        Why.TOO_LARGE),
                Arguments.of("endless headers", OK + "A: b\r\n".repeat(11_000), Why.TOO_LARGE),
                Arguments.of("an endless header", OK + "A: " + "x".repeat(66_000), Why.TOO_LARGE),
                Arguments.of(
                        "an endless chunk line",
                        OK + "Transfer-Encoding: chunked\r\n\r\n1;" + "x".repeat(300),
                        Why.TOO_LARGE),
                Arguments.of(
                        "an endless trailer",
                        OK + "Transfer-Encoding: chunked\r\n\r\n0\r\n" + "A: b\r\n".repeat(1500),
                        Why.TOO_LARGE));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("unreadable")
    void anAnswerThatIsNoneEndsTheConnectionAndTellsItsStatus(
            final String what, final String answer, final Why why, @TempDir final Path dir)
            throws Exception {
        final Limits small = new Limits(null, Duration.ofSeconds(10), null, 100);
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    if (line.number == 1) {
                                        line.say(answer);
                                        // Open on: the client ends it, not the server.
                                        line.untilTheCallerEnds();
                                    } else {
                                        line.json("{\"text\":\"b\"}");
                                    }
                                });
                HttpClient client = server.client()) {
            final CallFailedException failure =
                    failed(() -> client.call(TestOperation.ECHO, A, Text::read, small));
            assertThat(failure.why()).as(what).isEqualTo(why);
            assertThat(failure.written()).isTrue();
            assertThat(failure.status()).isEqualTo(200);
            assertThat(echo(client)).as("on a new connection").isEqualTo(new Text("b"));
            assertThat(server.connections).hasSize(2);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"HTTP/1.0 200 OK\r\n", "HTTP/1.1 20 OK\r\n", "220 smtp\r\n", "\r\n"})
    void aFirstLineThatIsNoStatusHasNone(final String start, @TempDir final Path dir)
            throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.say(start + "Content-Length: 0\r\n\r\n");
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            assertFailed(() -> echo(client), Why.UNREADABLE, true);
        }
    }

    @Test
    void anEndlessStatusLineIsRefusedWhileItArrives(@TempDir final Path dir) throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.say("HTTP/1.1 200 " + "x".repeat(9000));
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            assertFailed(() -> echo(client), Why.TOO_LARGE, true);
        }
    }

    @Test
    void anErrorsNameStatusAndParametersArriveAndTheConnectionStays(@TempDir final Path dir)
            throws Exception {
        final String error = "{\"error\":\"NewOne\",\"parameters\":{\"n\":9007199254740993}}";
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    while (true) {
                                        line.request();
                                        line.say(
                                                "HTTP/1.1 409 \r\nContent-Length: "
                                                        + error.length()
                                                        + "\r\n\r\n"
                                                        + error);
                                    }
                                });
                HttpClient client = server.client()) {
            for (int i = 0; i < 2; i++) {
                assertThatThrownBy(() -> echo(client))
                        .isInstanceOfSatisfying(
                                ContractException.class,
                                ex -> {
                                    assertThat(ex.error()).isEqualTo("NewOne");
                                    assertThat(ex.status()).isEqualTo(409);
                                    assertThat(ex.parameters())
                                            .isEqualTo(Map.of("n", 9007199254740993L));
                                });
            }
            assertThat(server.connections).hasSize(1);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{}", "{\"error\":1}", "{\"error\":\"X\",\"parameters\":[]}"})
    void anErrorThatIsNoneOfAContractIsUnreadableWithItsStatus(
            final String body, @TempDir final Path dir) throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.say(
                                            "HTTP/1.1 502 \r\nContent-Length: "
                                                    + body.length()
                                                    + "\r\n\r\n"
                                                    + body);
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            assertFailed(() -> echo(client), Why.UNREADABLE, true, 502);
        }
    }

    @Test
    void eachLimitHasItsReasonAndTheConnectionIsNotUsedAgain(@TempDir final Path dir)
            throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    switch (line.number) {
                                        case 1 -> line.untilTheCallerEnds();
                                        case 2 -> {
                                            // A byte now and then is no answer in time.
                                            line.say(OK + "Content-Length: 1000\r\n\r\n");
                                            while (true) {
                                                line.say(" ");
                                                Thread.sleep(20);
                                            }
                                        }
                                        default -> line.json("{\"text\":\"b\"}");
                                    }
                                });
                HttpClient client = server.client()) {
            final Duration brief = Duration.ofMillis(150);
            client.connect();
            assertFailed(
                    () ->
                            client.call(
                                    TestOperation.ECHO,
                                    A,
                                    Text::read,
                                    new Limits(brief, Duration.ofSeconds(9), null, 5000)),
                    Why.ANSWER_DEADLINE,
                    true);
            assertFailed(
                    () ->
                            client.call(
                                    TestOperation.ECHO,
                                    A,
                                    Text::read,
                                    // Long enough for the head, which holds the status.
                                    Limits.within(Duration.ofSeconds(2))),
                    Why.WHOLE_DEADLINE,
                    true,
                    200);
            assertThat(echo(client)).isEqualTo(new Text("b"));
            assertThat(server.connections).hasSize(3);
        }
    }

    @Test
    void aRequestTheServerTakesTooSlowlyEndsAtTheLimit(@TempDir final Path dir) throws Exception {
        try (RawServer server = new RawServer(dir, line -> Thread.sleep(10_000));
                HttpClient client = server.client()) {
            assertFailed(
                    () ->
                            client.call(
                                    TestOperation.ECHO,
                                    new Text("x".repeat(4_000_000)),
                                    Text::read,
                                    Limits.within(Duration.ofSeconds(2))),
                    Why.WHOLE_DEADLINE,
                    true);
        }
    }

    @Test
    void aRefusalOfARequestNotReadToItsEndIsTold(@TempDir final Path dir) throws Exception {
        final Handler handler = (call, answers) -> answers.last(new Text("fine"));
        try (Served served = Served.by(dir, TestOperation.routes(handler), null, null, 1000);
                HttpClient client = served.client()) {
            assertFailed(
                    () ->
                            client.call(
                                    TestOperation.ECHO,
                                    new Text("x".repeat(4_000_000)),
                                    Text::read,
                                    SOON),
                    Why.UNREADABLE,
                    true,
                    413);
            assertThat(echo(client)).isEqualTo(new Text("fine"));
        }
    }

    @Test
    void callsOfSeveralThreadsRunOneAfterAnotherAndTheWaitCounts(@TempDir final Path dir)
            throws Exception {
        final CountDownLatch entered = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    while (true) {
                                        line.request();
                                        entered.countDown();
                                        release.await();
                                        line.json("{\"text\":\"b\"}");
                                    }
                                });
                HttpClient client = server.client()) {
            final var first = later(() -> echo(client));
            assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();
            final var others = Stream.generate(() -> later(() -> echo(client))).limit(8).toList();
            final Duration brief = Duration.ofMillis(100);
            assertFailed(
                    () -> client.call(TestOperation.ECHO, A, Text::read, Limits.within(brief)),
                    Why.WHOLE_DEADLINE,
                    false);
            assertFailed(
                    () ->
                            client.call(
                                    TestOperation.ECHO,
                                    A,
                                    Text::read,
                                    new Limits(brief, null, null, 1000)),
                    Why.ANSWER_DEADLINE,
                    false);
            assertThat(server.requests).as("no second call on the wire").hasSize(1);
            release.countDown();
            first.get(5, TimeUnit.SECONDS);
            for (final var each : others) {
                each.get(5, TimeUnit.SECONDS);
            }
            assertThat(server.connections).hasSize(1);
            assertThat(server.requests).hasSize(9);
        }
    }

    @Test
    void closeEndsACallUnderWayAndEveryoneWaiting(@TempDir final Path dir) throws Exception {
        final CountDownLatch entered = new CountDownLatch(1);
        try (RawServer server =
                new RawServer(
                        dir,
                        line -> {
                            line.request();
                            entered.countDown();
                            line.untilTheCallerEnds();
                        })) {
            final HttpClient client = server.client();
            final var running =
                    later(() -> client.call(TestOperation.ECHO, A, Text::read, Limits.none()));
            assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();
            final var waiting =
                    later(() -> client.call(TestOperation.ECHO, A, Text::read, Limits.none()));
            Thread.sleep(100);
            client.close();
            assertFailed(outcome(running), Why.CLOSED, true);
            assertFailed(outcome(waiting), Why.CLOSED, false);
            assertFailed(client::connect, Why.CLOSED, false);
            client.close();
            assertThat(server.connections).hasSize(1);
        }
    }

    @Test
    void closeBeforeTheFirstCallHoldsForEveryKindOfCall(@TempDir final Path dir) throws Exception {
        try (RawServer server = new RawServer(dir, RawServer.Line::untilTheCallerEnds)) {
            final HttpClient client = server.client();
            client.close();
            final var plain = new HttpClient.PlainRequest("GET", "/", List.of(), null);
            assertFailed(() -> echo(client), Why.CLOSED, false);
            assertFailed(
                    () -> client.stream(TestOperation.TAIL, A, Text::read, SOON, more -> true),
                    Why.CLOSED,
                    false);
            assertFailed(() -> client.plain(plain, SOON), Why.CLOSED, false);
            assertFailed(() -> client.plainStream(plain, SOON, event -> true), Why.CLOSED, false);
            Thread.sleep(100);
            assertThat(server.connections).isEmpty();
        }
    }

    @Test
    void anInterruptedCallEndsAndTheThreadStaysInterrupted(@TempDir final Path dir)
            throws Exception {
        final CountDownLatch entered = new CountDownLatch(1);
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    entered.countDown();
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            final List<Boolean> interrupted = new CopyOnWriteArrayList<>();
            final List<Thread> calling = new CopyOnWriteArrayList<>();
            final var call =
                    later(
                            () -> {
                                calling.add(Thread.currentThread());
                                try {
                                    client.call(TestOperation.ECHO, A, Text::read, Limits.none());
                                } finally {
                                    interrupted.add(Thread.currentThread().isInterrupted());
                                }
                            });
            assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();
            calling.getFirst().interrupt();
            assertFailed(outcome(call), Why.CLOSED, true);
            assertThat(interrupted).containsExactly(true);
        }
    }

    @Test
    void noMessageCarriesWhatWasSentOrAnswered(@TempDir final Path dir) throws Exception {
        final String secret = "hunter2";
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.say(
                                            OK
                                                    + "X-Token: "
                                                    + secret
                                                    + "\r\nContent-Length: 22\r\n\r\n");
                                    line.say(
                                            line.number == 1
                                                    ? "{\"text\":[\"" + secret + "\"]}  "
                                                    : "{\"text\":\"" + secret + "\"xxxxx");
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            for (int i = 0; i < 2; i++) {
                Throwable at =
                        failed(
                                () ->
                                        client.call(
                                                TestOperation.ECHO,
                                                new Text("a", secret),
                                                Text::read,
                                                SOON));
                while (at != null) {
                    assertThat(at.toString()).doesNotContain(secret);
                    at = at.getCause();
                }
            }
        }
        final var header = new HttpClient.Header("Authorization", secret);
        assertThat(header.toString()).doesNotContain(secret);
        final byte[] bytes = secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(new HttpClient.PlainRequest("GET", "/" + secret, List.of(header), bytes))
                .asString()
                .doesNotContain(secret);
        assertThat(new HttpClient.PlainAnswer(200, List.of(header), bytes))
                .asString()
                .doesNotContain(secret);
        assertThat(new HttpClient.PlainEvent("more", secret)).asString().doesNotContain(secret);
        assertThat(new ContractException("X", 409, Map.of("a", secret)))
                .asString()
                .doesNotContain(secret);
    }

    @Test
    void theClientLoadsAndConnectsWithoutTheModuleOfThePeersCredentials(@TempDir final Path dir)
            throws Exception {
        // The IDE's runtime has no jdk.net; a client that names it would not load there.
        final Process java =
                new ProcessBuilder(
                                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                                "--limit-modules",
                                "java.base",
                                "-cp",
                                System.getProperty("java.class.path"),
                                WithoutJdkNet.class.getName(),
                                dir.resolve("absent.sock").toString())
                        .redirectErrorStream(true)
                        .start();
        final String said = new String(java.getInputStream().readAllBytes());
        assertThat(said).contains("jdk.net false", "NOT_CONNECTED");
        assertThat(java.waitFor()).isZero();
    }

    /** What the runtime without that module runs. */
    static final class WithoutJdkNet {

        private WithoutJdkNet() {}

        public static void main(final String[] arguments) {
            System.out.println("jdk.net " + ModuleLayer.boot().findModule("jdk.net").isPresent());
            try (HttpClient client = Served.client(Path.of(arguments[0]))) {
                client.connect();
            } catch (final CallFailedException ex) {
                System.out.println(ex.why());
            }
        }
    }
}
