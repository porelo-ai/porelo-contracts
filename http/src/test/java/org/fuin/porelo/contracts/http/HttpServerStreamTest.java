package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/** A stream on the raw socket. */
@Timeout(30)
class HttpServerStreamTest {

    private static final String STREAM = "Accept: text/event-stream";

    private static final String EMPTY = "{\"text\":\"\"}";

    private final CountDownLatch release = new CountDownLatch(1);

    private final List<Object> seen = new CopyOnWriteArrayList<>();

    /** Does what the request's words say, one after another. */
    private Handler scripted() {
        return (call, answers) -> {
            for (final String step : call.as(Text.class).request().text().split(" ")) {
                switch (step) {
                    case "more" -> answers.more(new Text("m"));
                    case "last" -> answers.last(new Text("l"));
                    case "large" -> answers.more(new Text("secret".repeat(200)));
                    case "busy" -> throw new ContractException("Busy", 409, Map.of("by", "x"));
                    case "break" -> throw new IllegalStateException("it broke");
                    case "wait" -> {
                        try {
                            release.await();
                        } catch (final InterruptedException ex) {
                            throw new IllegalStateException(ex);
                        }
                    }
                    default -> seen.add(answers.streaming());
                }
            }
        };
    }

    private Served served(final Path dir) throws Exception {
        return Served.by(dir, TestOperation.routes(scripted()), null, null, 1000);
    }

    private static String text(final String steps) {
        return "{\"text\":\"" + steps + "\"}";
    }

    @Test
    void eachAnswerIsOneEventAndTheConnectionServesTheNextCall(@TempDir final Path dir)
            throws Exception {
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            for (int i = 0; i < 2; i++) {
                caller.post("/Test/Tail", text("more more last"), STREAM);
                final RawCaller.Answer answer = caller.answer();
                assertThat(answer.status()).isEqualTo(200);
                assertThat(answer.head())
                        .contains("Content-Type: text/event-stream\r\n")
                        .contains("Transfer-Encoding: chunked\r\n")
                        .doesNotContain("Content-Length");
                assertThat(answer.body())
                        .isEqualTo(
                                "event: more\ndata: {\"text\":\"m\"}\n\n".repeat(2)
                                        + "event: last\ndata: {\"text\":\"l\"}\n\n");
            }
        }
    }

    @Test
    void theStatusLineGoesOutWithTheFirstEventAndNotBefore(@TempDir final Path dir)
            throws Exception {
        // Sent when the call arrives, it could not say any more that the call was refused.
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.post("/Test/Tail", text("wait more last"), STREAM);
            Thread.sleep(200);
            caller.channel.configureBlocking(false);
            assertThat(caller.channel.read(java.nio.ByteBuffer.allocate(1))).isZero();
            caller.channel.configureBlocking(true);
            release.countDown();
            assertThat(caller.answer().status()).isEqualTo(200);
        }
    }

    @Test
    void anErrorIsPlainBeforeTheFirstEventAndTheEventErrorAfterIt(@TempDir final Path dir)
            throws Exception {
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            final String busy = "{\"error\":\"Busy\",\"parameters\":{\"by\":\"x\"}}";
            final RawCaller.Answer plain = caller.post("/Test/Tail", text("busy"), STREAM).answer();
            assertThat(plain.status()).isEqualTo(409);
            assertThat(plain.head()).contains("application/json");
            assertThat(plain.body()).isEqualTo(busy);

            final RawCaller.Answer after =
                    caller.post("/Test/Tail", text("more busy"), STREAM).answer();
            assertThat(after.status()).isEqualTo(200);
            assertThat(after.body()).endsWith("\n\nevent: error\ndata: " + busy + "\n\n");

            final RawCaller.Answer broken =
                    caller.post("/Test/Tail", text("more break"), STREAM).answer();
            assertThat(broken.body()).contains("event: error", "Failed", "it broke");

            final RawCaller.Answer unfinished =
                    caller.post("/Test/Tail", text("more"), STREAM).answer();
            assertThat(unfinished.body())
                    .as("a handler that forgets its last answer ends no stream in silence")
                    .contains("event: error", "Failed");
            caller.post("/Test/Tail", text("last"), STREAM);
            assertThat(caller.answer().body()).startsWith("event: last");
        }
    }

    @Test
    void anEventOverTheBoundIsNeverSent(@TempDir final Path dir) throws Exception {
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.post("/Test/Tail", text("large more last"), STREAM);
            final RawCaller.Answer first = caller.answer();
            assertThat(first.status()).isEqualTo(500);
            assertThat(first.body()).contains("Failed", "1000").doesNotContain("secret");
            caller.post("/Test/Tail", text("more large more last"), STREAM);
            assertThat(caller.answer().body())
                    .contains("event: more", "event: error", "Failed", "1000")
                    .doesNotContain("secret", "event: last");
            assertThat(served.said).hasSize(2);
        }
    }

    @Test
    void withoutAcceptACallAnswersOnceAndOneThatOnlyStreamsSaysSo(@TempDir final Path dir)
            throws Exception {
        try (Served served = served(dir);
                RawCaller caller = new RawCaller(served.socket())) {
            final RawCaller.Answer once =
                    caller.post("/Test/Tail", text("ask last"), "Accept: application/json")
                            .answer();
            assertThat(once.body()).isEqualTo("{\"text\":\"l\"}");
            assertThat(caller.post("/Test/Tail", text("more last")).answer().status())
                    .as("more without a stream")
                    .isEqualTo(500);
            final RawCaller.Answer required = caller.post("/Test/Watch", text("ask last")).answer();
            assertThat(required.status()).isEqualTo(422);
            assertThat(required.body())
                    .isEqualTo(
                            "{\"error\":\"StreamRequired\",\"parameters\":{\"method\":\"Watch\"}}");
            caller.post(
                    "/Test/Watch",
                    text("ask last"),
                    "accept: application/json;q=0.5, Text/Event-Stream;q=1");
            assertThat(caller.answer().body()).startsWith("event: last");
            assertThat(caller.post("/Test/Echo", text("ask last"), STREAM).answer().body())
                    .as("a call that has no stream answers once")
                    .isEqualTo("{\"text\":\"l\"}");
        }
        assertThat(seen).containsExactly(false, true, false);
    }

    @Test
    void aStreamThatAsksEndsOnceItsCallerIsGoneAndNotBefore(@TempDir final Path dir)
            throws Exception {
        final CountDownLatch over = new CountDownLatch(1);
        final Handler handler =
                (call, answers) -> {
                    seen.add(answers.open());
                    answers.more(new Text("first"));
                    while (answers.open()) {
                        Thread.onSpinWait();
                    }
                    over.countDown();
                };
        try (Served served = Served.by(dir, handler)) {
            try (RawCaller caller = new RawCaller(served.socket())) {
                caller.post("/Test/Tail", EMPTY, STREAM);
                caller.channel.shutdownOutput();
                assertThat(over.await(5, TimeUnit.SECONDS))
                        .as("the end of its half ends the stream")
                        .isTrue();
            }
            assertThat(seen).as("the first time it is there").containsExactly(true);
        }
    }

    @Test
    void whatACallerSendsAheadDuringAStreamIsKeptUpToABound(@TempDir final Path dir)
            throws Exception {
        final CountDownLatch over = new CountDownLatch(1);
        final Handler handler =
                (call, answers) -> {
                    if (call.as(Text.class).request().text().equals("next")) {
                        answers.last(new Text("next"));
                        return;
                    }
                    answers.more(new Text("first"));
                    try {
                        while (answers.open() && !release.await(1, TimeUnit.MILLISECONDS)) {
                            seen.add("open");
                        }
                    } catch (final InterruptedException ex) {
                        throw new IllegalStateException(ex);
                    }
                    over.countDown();
                    answers.last(new Text("end"));
                };
        try (Served served = Served.by(dir, TestOperation.routes(handler), null, null, 1000)) {
            try (RawCaller caller = new RawCaller(served.socket())) {
                caller.post("/Test/Tail", EMPTY, STREAM);
                caller.post("/Test/Echo", text("next"));
                assertThat(over.await(300, TimeUnit.MILLISECONDS)).isFalse();
                release.countDown();
                assertThat(caller.answer().body()).endsWith("{\"text\":\"end\"}\n\n");
                assertThat(caller.answer().body())
                        .as("a call sent ahead is answered in its turn")
                        .isEqualTo(text("next"));
            }
        }
    }

    @Test
    void aCallerThatSendsWithoutEndDuringAStreamIsTakenForGone(@TempDir final Path dir)
            throws Exception {
        final CountDownLatch over = new CountDownLatch(1);
        final Handler handler =
                (call, answers) -> {
                    answers.more(new Text("first"));
                    while (answers.open()) {
                        Thread.onSpinWait();
                    }
                    over.countDown();
                };
        try (Served served = Served.by(dir, TestOperation.routes(handler), null, null, 1000);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.post("/Test/Tail", EMPTY, STREAM);
            // One call's most, its headers and its body, and a little.
            try {
                caller.send("x".repeat(64 * 1024 + 1000 + 20_000));
            } catch (final IOException ex) {
                // The server took it for gone before the last byte was sent.
            }
            assertThat(over.await(5, TimeUnit.SECONDS)).isTrue();
        }
    }
}
