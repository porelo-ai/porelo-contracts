package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Where a request begins and ends, on the raw socket. */
@Timeout(30)
class HttpServerFramingTest {

    private static final String BODY = "{\"text\":\"a\"}";

    private static final String START = "POST /Test/Echo HTTP/1.1\r\nHost: localhost\r\n";

    private static final int LARGEST = 1000;

    private final List<String> ran = new CopyOnWriteArrayList<>();

    private Served served(final Path dir) throws Exception {
        return Served.by(
                dir,
                TestOperation.routes(
                        (call, answers) -> {
                            final Text text = call.as(Text.class).request();
                            ran.add(text.text());
                            answers.last(text);
                        }),
                null,
                null,
                LARGEST);
    }

    static Stream<Arguments> unsound() {
        final String chunked = START + "Transfer-Encoding: chunked\r\n";
        final String length = "Content-Length: " + BODY.length() + "\r\n";
        final String whole = "c\r\n" + BODY + "\r\n0\r\n\r\n";
        return Stream.of(
                Arguments.of("a length and a coding", chunked + length + "\r\n" + whole, 400),
                Arguments.of("two lengths", START + length + length + "\r\n" + BODY, 400),
                Arguments.of("a signed length", START + "Content-Length: +12\r\n\r\n" + BODY, 400),
                Arguments.of("a listed length", START + "Content-Length: 12,12\r\n\r\n", 400),
                Arguments.of("an empty length", START + "Content-Length:\r\n\r\n", 400),
                Arguments.of(
                        "a huge length",
                        START + "Content-Length: 9999999999999999999\r\n\r\n",
                        400),
                Arguments.of("another coding", START + "Transfer-Encoding: gzip\r\n\r\n", 400),
                Arguments.of(
                        "two codings", START + "Transfer-Encoding: gzip, chunked\r\n\r\n", 400),
                Arguments.of("chunked twice", chunked + "Transfer-Encoding: chunked\r\n\r\n", 400),
                Arguments.of("a bare line feed", START + "A: b\nC: d\r\n\r\n", 400),
                Arguments.of("a bare return", START + "A: b\rC: d\r\n\r\n", 400),
                Arguments.of("a folded header", START + "A: b\r\n c\r\n\r\n", 400),
                Arguments.of("a blank before the colon", START + "A : b\r\n\r\n", 400),
                Arguments.of("a header with no name", START + ": b\r\n\r\n", 400),
                Arguments.of("a blank line first", "\r\n" + START + "\r\n", 400),
                Arguments.of("another version", "POST /Test/Echo HTTP/1.0\r\n\r\n", 400),
                Arguments.of("two blanks", "POST  /Test/Echo HTTP/1.1\r\n\r\n", 400),
                Arguments.of(
                        "a bare return in a chunk's line",
                        chunked + "\r\nc;a\rb\r\n" + BODY + "\r\n0\r\n\r\n",
                        400),
                Arguments.of("a chunk with no size", chunked + "\r\n\r\n", 400),
                Arguments.of(
                        "a control character beside a chunk's size",
                        chunked + "\r\nc;x=\u0001\r\n" + BODY + "\r\n0\r\n\r\n",
                        400),
                Arguments.of("a chunk of a signed size", chunked + "\r\n+c\r\n" + BODY, 400),
                Arguments.of(
                        "a chunk longer than said", chunked + "\r\nb\r\n" + BODY + "\r\n", 400),
                Arguments.of("a body over the bound", START + "Content-Length: 1001\r\n\r\n", 413),
                Arguments.of(
                        "chunks over the bound",
                        chunked + "\r\n3e8\r\n" + "x".repeat(1000) + "\r\n1\r\n",
                        // The bound is told once the first byte over it is there.
                        0));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("unsound")
    void aRequestTwoReadersCouldReadDifferentlyEndsTheConnection(
            final String what, final String request, final int status, @TempDir final Path dir)
            throws Exception {
        // A second request hidden behind an ambiguous end would be answered as another caller's.
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.send(request);
            if (status == 0) {
                caller.send("x");
                assertThat(caller.answer().status()).isEqualTo(413);
            } else {
                assertThat(caller.answer().status()).as(what).isEqualTo(status);
            }
            caller.channel.shutdownOutput();
            assertThat(caller.bytesUntilTheEnd()).as("nothing more is answered").isZero();
        }
        assertThat(ran).as("no handler ran").isEmpty();
    }

    /** What never ends, sent until just over its bound: refused while it still arrives. */
    static Stream<Arguments> endless() {
        final String chunked = START + "Transfer-Encoding: chunked\r\n\r\n";
        return Stream.of(
                Arguments.of("the request line", "POST /" + "x".repeat(8 * 1024)),
                Arguments.of("one header", START + "A: " + "x".repeat(64 * 1024)),
                Arguments.of("many headers", START + "A: b\r\n".repeat(64 * 1024 / 6 + 1)),
                Arguments.of("a chunk's line", chunked + "1;" + "x".repeat(300)),
                Arguments.of(
                        "the trailer", chunked + "0\r\n" + "A: b\r\n".repeat(8 * 1024 / 6 + 2)),
                Arguments.of("a trailer's line", chunked + "0\r\nA: " + "x".repeat(8 * 1024)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("endless")
    void whatNeverEndsIsRefusedWhileItArrives(
            final String what, final String request, @TempDir final Path dir) throws Exception {
        // Kept until its end, it would take all the memory of a daemon that holds the vault.
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.send(request);
            assertThat(caller.answer().status()).as(what).isEqualTo(431);
            assertThat(caller.bytesUntilTheEnd()).isZero();
        }
        assertThat(ran).isEmpty();
    }

    @Test
    void aBodyInChunksWithATrailerIsReadAsOneBody(@TempDir final Path dir) throws Exception {
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.send(START + "Transfer-Encoding: Chunked\r\n\r\n");
            caller.send("5;x=y\r\n" + BODY.substring(0, 5) + "\r\n");
            caller.send("7\r\n" + BODY.substring(5) + "\r\n0\r\nA: b\r\n\r\n");
            assertThat(caller.answer().body()).isEqualTo(BODY);
            caller.post("/Test/Echo", BODY);
            assertThat(caller.answer().body()).as("the next call").isEqualTo(BODY);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"text\":\"a\nb\"}", "{\f\"text\":\"a\"}"})
    void aBodyThatIsNoStrictJsonNeverRuns(final String body, @TempDir final Path dir)
            throws Exception {
        // Read leniently, the call would run on something else than what was sent.
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            assertThat(caller.post("/Test/Echo", body).answer().status()).isEqualTo(422);
        }
        assertThat(ran).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/Test/Missing", "/Test/Echo"})
    void aRefusedCallsBodyIsReadToItsEndBeforeTheNextOne(final String path, @TempDir final Path dir)
            throws Exception {
        // Left in the connection, the body would be read as the next request: here as a call.
        final String hidden = RawCaller.request("/Test/Echo", "{\"text\":\"hidden\"}");
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.post(path, hidden);
            final RawCaller.Answer refused = caller.answer();
            assertThat(refused.status()).isEqualTo(path.endsWith("Missing") ? 404 : 422);
            caller.send(START + "Transfer-Encoding: chunked\r\n\r\n");
            caller.send(Integer.toHexString(hidden.length()) + "\r\n" + hidden + "\r\n0\r\n\r\n");
            assertThat(caller.answer().status()).isEqualTo(422);
            caller.post("/Test/Echo", BODY);
            assertThat(caller.answer().body()).isEqualTo(BODY);
        }
        assertThat(ran).as("what stood in a body never ran").containsExactly("a");
    }

    @Test
    void aBodyThatEndsEarlyRunsNothing(@TempDir final Path dir) throws Exception {
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.send(START + "Content-Length: 13\r\n\r\n" + BODY);
            caller.channel.shutdownOutput();
            assertThat(caller.bytesUntilTheEnd()).isZero();
        }
        assertThat(ran).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "/Test%2FEcho",
                "//Test/Echo",
                "/Test/Echo/",
                "/Test//Echo",
                "/Test/./Echo",
                "/x/../Test/Echo",
                "/test/echo",
                "/Test/Echo?a=b",
                "/Test/",
                "/Test",
                "/",
                "/openapi",
                "Test/Echo",
                "http://localhost/Test/Echo"
            })
    void aPathIsComparedExactlyAsSent(final String path, @TempDir final Path dir) throws Exception {
        // A second spelling of a path passes whatever looks at the first one, such as a cut.
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            final RawCaller.Answer answer = caller.post(path, BODY).answer();
            assertThat(answer.status()).isEqualTo(404);
            final String name = path.startsWith("/") ? path.substring(1) : path;
            assertThat(answer.body())
                    .isEqualTo(
                            "{\"error\":\"MethodNotFound\",\"parameters\":{\"method\":\""
                                    + name
                                    + "\"}}");
        }
        assertThat(ran).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"GET", "PUT", "HEAD", "post"})
    void anotherMethodOnACallsPathIsUnknown(final String method, @TempDir final Path dir)
            throws Exception {
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.send(RawCaller.request("/Test/Echo", BODY).replace("POST", method));
            assertThat(caller.answer().status()).isEqualTo(404);
        }
        assertThat(ran).isEmpty();
    }

    @Test
    void callsSentAtOnceRunOneAfterAnotherEachAfterTheOnesAfterAnswer(@TempDir final Path dir)
            throws Exception {
        final CountDownLatch release = new CountDownLatch(1);
        final Handler handler =
                (call, answers) -> {
                    final Text text = call.as(Text.class).request();
                    ran.add("start " + text.text());
                    call.afterAnswer(
                            () -> {
                                try {
                                    release.await(5, TimeUnit.SECONDS);
                                } catch (final InterruptedException ex) {
                                    ran.add("interrupted");
                                }
                                ran.add("after " + text.text());
                            });
                    answers.last(text);
                };
        try (Served served = Served.by(dir, handler);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.send(
                    RawCaller.request("/Test/Echo", "{\"text\":\"1\"}")
                            + RawCaller.request("/Test/Echo", "{\"text\":\"2\"}"));
            assertThat(caller.answer().body()).isEqualTo("{\"text\":\"1\"}");
            // The first answer is here, and what it left to run has not ended.
            Thread.sleep(200);
            assertThat(ran).containsExactly("start 1");
            release.countDown();
            assertThat(caller.answer().body()).isEqualTo("{\"text\":\"2\"}");
            caller.post("/Test/Echo", BODY).answer();
            assertThat(ran).startsWith("start 1", "after 1", "start 2", "after 2");
        }
    }

    @Test
    void aConnectionServesMoreThanAHundredCalls(@TempDir final Path dir) throws Exception {
        // Tomcat's limit of 100 calls broke kept connections in the middle of a series.
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            for (int i = 0; i < 150; i++) {
                final RawCaller.Answer answer = caller.post("/Test/Echo", BODY).answer();
                assertThat(answer.status()).as("call %s", i + 1).isEqualTo(200);
                assertThat(answer.head()).doesNotContain("Connection");
            }
        }
    }

    @Test
    void aCallerThatAsksForItHasTheConnectionClosedAfterItsAnswer(@TempDir final Path dir)
            throws Exception {
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.post("/Test/Echo", BODY, "Connection: close");
            assertThat(caller.answer().head()).contains("Connection: close");
            assertThat(caller.bytesUntilTheEnd()).isZero();
        }
    }
}
