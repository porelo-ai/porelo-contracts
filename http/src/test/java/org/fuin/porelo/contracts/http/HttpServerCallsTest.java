package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** What one call is answered, and what becomes of its connection. */
@Timeout(30)
class HttpServerCallsTest {

    private static final String BODY = "{\"text\":\"a\"}";

    private final List<String> ran = new CopyOnWriteArrayList<>();

    private static String failed(final String message) {
        return "{\"error\":\"Failed\",\"parameters\":{\"message\":\"" + message + "\"}}";
    }

    @Test
    void anErrorOfTheContractIsAnsweredByItsNameWithItsStatus(@TempDir final Path dir)
            throws Exception {
        final Handler handler =
                (call, answers) -> {
                    throw new ContractException("Busy", 409, Map.of("by", "x"));
                };
        try (Served served = Served.by(dir, handler);
                RawCaller caller = new RawCaller(served.socket())) {
            for (int i = 0; i < 2; i++) {
                final RawCaller.Answer answer = caller.post("/Test/Echo", BODY).answer();
                assertThat(answer.status()).isEqualTo(409);
                assertThat(answer.head()).contains("Content-Type: application/json\r\n");
                assertThat(answer.body())
                        .isEqualTo("{\"error\":\"Busy\",\"parameters\":{\"by\":\"x\"}}");
            }
        }
    }

    @Test
    void aHandlersExceptionIsAnsweredFailedAndTheConnectionStays(@TempDir final Path dir)
            throws Exception {
        final Handler handler =
                (call, answers) -> {
                    switch (call.as(Text.class).request().text()) {
                        case "runtime" -> throw new IllegalStateException("it broke");
                        case "none" -> throw new IllegalStateException();
                        case "io" -> throw new IOException("no such file");
                        case "silent" -> ran.add("silent");
                        default -> answers.last(new Text("fine"));
                    }
                };
        try (Served served = Served.by(dir, handler);
                RawCaller caller = new RawCaller(served.socket())) {
            final Map<String, String> messages =
                    Map.of(
                            "runtime", "it broke",
                            "none", "java.lang.IllegalStateException",
                            "io", "no such file",
                            "silent", "The call ended without an answer");
            for (final var each : messages.entrySet()) {
                caller.post("/Test/Echo", "{\"text\":\"" + each.getKey() + "\"}");
                final RawCaller.Answer answer = caller.answer();
                assertThat(answer.status()).isEqualTo(500);
                assertThat(answer.body()).isEqualTo(failed(each.getValue()));
            }
            assertThat(caller.post("/Test/Echo", BODY).answer().status()).isEqualTo(200);
        }
    }

    @Test
    void anErrorOfTheMachineIsLoggedAnsweredAndEndsTheConnection(@TempDir final Path dir)
            throws Exception {
        final Handler handler =
                (call, answers) -> {
                    throw new StackOverflowError("deep");
                };
        try (Served served = Served.by(dir, handler);
                RawCaller caller = new RawCaller(served.socket())) {
            final RawCaller.Answer answer = caller.post("/Test/Echo", BODY).answer();
            assertThat(answer.status()).isEqualTo(500);
            assertThat(answer.head()).contains("Connection: close");
            assertThat(answer.body()).isEqualTo(failed("java.lang.StackOverflowError: deep"));
            assertThat(caller.bytesUntilTheEnd()).isZero();
            assertThat(served.said).singleElement().asString().contains("Test/Echo", "deep");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "no JSON", "[]", "\"text\"", "null", "{\"text\":\"a\"", "{} {}"})
    void aBodyThatIsNoObjectIsAnInvalidParameterEvenForAHandlerThatReadsNone(
            final String body, @TempDir final Path dir) throws Exception {
        final Handler handler =
                (call, answers) -> {
                    ran.add("ran");
                    answers.last(new Text("fine"));
                };
        try (Served served = Served.by(dir, handler);
                RawCaller caller = new RawCaller(served.socket())) {
            final RawCaller.Answer answer = caller.post("/Test/Echo", body).answer();
            assertThat(answer.status()).isEqualTo(422);
            assertThat(answer.body())
                    .isEqualTo(
                            "{\"error\":\"InvalidParameter\",\"parameters\":{\"parameter\":\"\"}}");
            assertThat(caller.post("/Test/Echo", "{}").answer().status()).isEqualTo(200);
        }
        assertThat(ran).containsExactly("ran");
    }

    @Test
    void theRequestIsReadLateAndWhatWasSentIsKnownBeforeIt(@TempDir final Path dir)
            throws Exception {
        final AtomicReference<Thread> guarding = new AtomicReference<>();
        final Guard<TestOperation> guard =
                (operation, call, answers, next) -> {
                    guarding.set(Thread.currentThread());
                    ran.add(operation + " " + call.sent() + " " + call.text("text"));
                    ran.add("no text: " + call.text("secret") + call.text("absent"));
                    ran.add("unknown " + call.unknown());
                    if ("narrow".equals(call.text("text"))) {
                        next.handle(call.as(Text.class).with(new Text("narrowed")), answers);
                    } else {
                        next.handle(call, answers);
                    }
                };
        final Handler handler =
                (call, answers) -> {
                    assertThat(Thread.currentThread()).isSameAs(guarding.get());
                    assertThat(Thread.currentThread().isVirtual()).isFalse();
                    ran.add("handler");
                    answers.last(call.as(Text.class).request());
                };
        try (Served served =
                        Served.by(
                                dir,
                                TestOperation.routes(Allowed.OWNER, guard, handler),
                                null,
                                null);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.post("/Test/Echo", "{\"text\":\"a\",\"secret\":7,\"more\":null}");
            final RawCaller.Answer answer = caller.answer();
            assertThat(answer.status()).isEqualTo(422);
            assertThat(answer.body()).contains("\"parameter\":\"secret\"");
            assertThat(ran)
                    .containsExactly(
                            "ECHO [text, secret, more] a",
                            "no text: nullnull",
                            "unknown []",
                            "handler");
            caller.post("/Test/Echo", "{\"text\":\"narrow\"}");
            assertThat(caller.answer().body()).isEqualTo("{\"text\":\"narrowed\"}");
        }
    }

    @Test
    void whatRunsAfterTheAnswerRunsOnlyWhenTheAnswerWasWritten(@TempDir final Path dir)
            throws Exception {
        final CountDownLatch gone = new CountDownLatch(1);
        final CountDownLatch over = new CountDownLatch(1);
        final Handler handler =
                (call, answers) -> {
                    final String text = call.as(Text.class).request().text();
                    final Thread own = Thread.currentThread();
                    call.afterAnswer(() -> ran.add(text + (own == Thread.currentThread())));
                    try {
                        if (text.equals("refused")) {
                            throw new ContractException("Busy", 409, Map.of());
                        }
                        if (text.equals("gone")) {
                            gone.await();
                            answers.last(new Text("x".repeat(4_000_000)));
                        }
                        answers.last(new Text("fine"));
                    } catch (final InterruptedException ex) {
                        throw new IllegalStateException(ex);
                    } finally {
                        if (text.equals("gone")) {
                            over.countDown();
                        }
                    }
                };
        try (Served served = Served.by(dir, handler)) {
            try (RawCaller caller = new RawCaller(served.socket())) {
                caller.post("/Test/Echo", "{\"text\":\"refused\"}").answer();
                caller.post("/Test/Echo", BODY).answer();
                caller.post("/Test/Echo", "{\"text\":\"gone\"}");
            }
            gone.countDown();
            assertThat(over.await(5, TimeUnit.SECONDS)).isTrue();
            Thread.sleep(200);
            assertThat(ran).containsExactly("atrue");
        }
    }

    @Test
    void anAnswerOverTheBoundIsNeverSentAndSaidInTheLog(@TempDir final Path dir) throws Exception {
        final Handler handler =
                (call, answers) -> {
                    final String text = call.as(Text.class).request().text();
                    if (text.equals("error")) {
                        throw new ContractException(
                                "Busy", 409, Map.of("by", "secret".repeat(200)));
                    }
                    answers.last(new Text("secret".repeat(text.equals("large") ? 200 : 1)));
                };
        try (Served served =
                        Served.by(
                                dir,
                                TestOperation.routes(handler),
                                null,
                                () -> new byte[1001],
                                1000);
                RawCaller caller = new RawCaller(served.socket())) {
            for (final String text : List.of("large", "error")) {
                caller.post("/Test/Echo", "{\"text\":\"" + text + "\"}");
                final RawCaller.Answer answer = caller.answer();
                assertThat(answer.status()).isEqualTo(500);
                assertThat(answer.body()).contains("Failed", "1000").doesNotContain("secret");
            }
            caller.send("GET /openapi HTTP/1.1\r\n\r\n");
            assertThat(caller.answer().status()).isEqualTo(500);
            assertThat(served.said)
                    .hasSize(3)
                    .allSatisfy(line -> assertThat(line).contains("1000").doesNotContain("secret"));
            assertThat(caller.post("/Test/Echo", BODY).answer().status()).isEqualTo(200);
        }
    }

    @Test
    void theDescriptionIsAskedAtEachCallAndAFailureOfItIsAnswered(@TempDir final Path dir)
            throws Exception {
        final AtomicReference<String> text = new AtomicReference<>("{}");
        try (Served served =
                        Served.by(
                                dir,
                                TestOperation.routes((call, answers) -> {}),
                                null,
                                () -> {
                                    if (text.get().isEmpty()) {
                                        throw new IllegalStateException("no file");
                                    }
                                    return text.get().getBytes(StandardCharsets.UTF_8);
                                });
                RawCaller caller = new RawCaller(served.socket())) {
            assertThat(caller.send("GET /openapi HTTP/1.1\r\n\r\n").answer().body())
                    .isEqualTo("{}");
            text.set("{\"a\":1}");
            assertThat(caller.send("GET /openapi HTTP/1.1\r\n\r\n").answer().body())
                    .isEqualTo("{\"a\":1}");
            text.set("");
            assertThat(caller.send("GET /openapi HTTP/1.1\r\n\r\n").answer().body())
                    .isEqualTo(failed("no file"));
            assertThat(caller.send("GET /openapi/ HTTP/1.1\r\n\r\n").answer().status())
                    .isEqualTo(404);
        }
    }

    @Test
    void aSecondAnswerIsRefusedAndTheFirstStands(@TempDir final Path dir) throws Exception {
        final Handler handler =
                (call, answers) -> {
                    answers.last(new Text("first"));
                    answers.last(new Text("second"));
                };
        try (Served served = Served.by(dir, handler);
                RawCaller caller = new RawCaller(served.socket())) {
            for (int i = 0; i < 2; i++) {
                assertThat(caller.post("/Test/Echo", BODY).answer().body())
                        .isEqualTo("{\"text\":\"first\"}");
            }
            assertThat(served.said).isNotEmpty();
        }
    }

    @Test
    void aContractGivenTwiceIsRefusedBeforeTheSocketIsMade(@TempDir final Path dir) {
        final var routes = TestOperation.routes((call, answers) -> {});
        final Path socket = dir.resolve("d.sock");
        assertThatThrownBy(
                        () ->
                                HttpServer.bind(
                                        HttpServer.Settings.of(socket, List.of(routes, routes))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Test");
        assertThat(socket).doesNotExist();
    }

    @Test
    void closeEndsAnIdleConnectionNowAndABusyOneOnceItIsAnswered(@TempDir final Path dir)
            throws Exception {
        final CountDownLatch entered = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        final Handler handler =
                (call, answers) -> {
                    if (call.as(Text.class).request().text().equals("slow")) {
                        entered.countDown();
                        try {
                            release.await();
                        } catch (final InterruptedException ex) {
                            throw new IllegalStateException(ex);
                        }
                    }
                    answers.last(new Text("whole"));
                };
        try (Served served = Served.by(dir, handler);
                RawCaller idle = new RawCaller(served.socket());
                RawCaller fresh = new RawCaller(served.socket());
                RawCaller busy = new RawCaller(served.socket())) {
            idle.post("/Test/Echo", BODY).answer();
            busy.post("/Test/Echo", "{\"text\":\"slow\"}");
            assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();
            served.close();
            assertThat(served.socket()).doesNotExist();
            assertThat(idle.bytesUntilTheEnd()).isZero();
            assertThat(fresh.bytesUntilTheEnd()).isZero();
            served.accepting.join(5000);
            assertThat(served.accepting.isAlive()).isFalse();
            release.countDown();
            assertThat(busy.answer().body()).isEqualTo("{\"text\":\"whole\"}");
            assertThat(busy.bytesUntilTheEnd()).isZero();
        }
    }

    @Test
    void aHandlerMayCloseTheServerFromItsOwnCall(@TempDir final Path dir) throws Exception {
        final AtomicReference<Served> own = new AtomicReference<>();
        final Handler handler =
                (call, answers) -> {
                    own.get().close();
                    answers.last(new Text("stopped"));
                };
        try (Served served = Served.by(dir, handler);
                RawCaller caller = new RawCaller(served.socket())) {
            own.set(served);
            final RawCaller.Answer answer = caller.post("/Test/Echo", BODY).answer();
            assertThat(answer.body()).isEqualTo("{\"text\":\"stopped\"}");
            assertThat(caller.bytesUntilTheEnd()).isZero();
        }
    }

    @Test
    void aSecondCloseLeavesTheNextServersSocketAlone(@TempDir final Path dir) throws Exception {
        final Served first = Served.by(dir, (call, answers) -> {});
        first.close();
        try (Served second = Served.by(dir, (call, answers) -> {})) {
            first.close();
            assertThat(Files.exists(second.socket())).isTrue();
        }
    }

    @Test
    void servingOnAVirtualThreadAcceptsOnAPlatformOne(@TempDir final Path dir) throws Exception {
        final HttpServer server =
                HttpServer.bind(
                        HttpServer.Settings.of(
                                dir.resolve("d.sock"),
                                List.of(
                                        TestOperation.routes(
                                                (call, answers) ->
                                                        answers.last(new Text("fine"))))));
        final Thread virtual = Thread.ofVirtual().start(server);
        try (RawCaller caller = new RawCaller(server.socket())) {
            assertThat(caller.post("/Test/Echo", BODY).answer().status()).isEqualTo(200);
        } finally {
            server.close();
        }
        assertThat(virtual.join(java.time.Duration.ofSeconds(5))).isTrue();
    }
}
