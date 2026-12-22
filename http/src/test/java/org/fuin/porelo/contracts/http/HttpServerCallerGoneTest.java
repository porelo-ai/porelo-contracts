package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/**
 * A call that ends with its caller: its thread is told when the connection that asked for it ends
 * while it runs, and only then.
 */
@Timeout(30)
class HttpServerCallerGoneTest {

    private static final String BODY = "{\"text\":\"a\"}";

    /** Entered by the handler once it runs. */
    private final CountDownLatch entered = new CountDownLatch(1);

    /** Counted down once the handler was told, by an interrupt, to stop. */
    private final CountDownLatch told = new CountDownLatch(1);

    /** Lets a handler that was not told finish. */
    private final CountDownLatch release = new CountDownLatch(1);

    private final AtomicBoolean finished = new AtomicBoolean();

    private final AtomicBoolean after = new AtomicBoolean();

    private static Served served(final Path dir, final Handler handler) throws IOException {
        return Served.by(
                dir,
                TestOperation.routes(handler).endingWithItsCaller(TestOperation.TAIL),
                null,
                null);
    }

    /** Waits for the release, and says whether it was told to stop meanwhile. */
    private Handler blocking() {
        return (call, answers) -> {
            call.afterAnswer(() -> after.set(true));
            if (call.as(Text.class).request().text().equals("ping")) {
                answers.last(new Text("pong"));
                return;
            }
            entered.countDown();
            try {
                release.await();
            } catch (final InterruptedException ex) {
                told.countDown();
                throw new IllegalStateException("stopped", ex);
            }
            finished.set(true);
            answers.last(new Text("done"));
        };
    }

    private static void await(final java.util.function.BooleanSupplier what) {
        final long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (!what.getAsBoolean() && System.nanoTime() < until) {
            Thread.onSpinWait();
        }
    }

    @Test
    void aBlockingCallIsToldWhenItsCallerCloses(@TempDir final Path dir) throws Exception {
        // A review nobody waits for any more went on reading git to its end.
        try (Served served = served(dir, blocking())) {
            try (RawCaller caller = new RawCaller(served.socket())) {
                caller.post("/Test/Tail", BODY);
                assertThat(entered.await(5, TimeUnit.SECONDS)).as("the call runs").isTrue();
            }
            assertThat(told.await(2, TimeUnit.SECONDS)).isTrue();
            await(() -> !served.said.isEmpty());
            assertThat(served.said)
                    .as("one line says the caller went, none a failure")
                    .singleElement()
                    .asString()
                    .contains("Test/Tail", "caller went")
                    .doesNotContain("failed");
            assertThat(after).isFalse();
        } finally {
            release.countDown();
        }
    }

    @Test
    void aCallerThatSendsMoreAheadThanIsKeptCountsAsGone(@TempDir final Path dir) throws Exception {
        // Nothing reads on behind the bound, so its end would never be seen.
        final var routes = TestOperation.routes(blocking()).endingWithItsCaller(TestOperation.TAIL);
        try (Served served = Served.by(dir, routes, null, null, 100);
                RawCaller caller = new RawCaller(served.socket())) {
            caller.post("/Test/Tail", BODY);
            assertThat(entered.await(5, TimeUnit.SECONDS)).as("the call runs").isTrue();
            caller.send("x".repeat(100 + Head.LARGEST_HEADERS + 8192));
            assertThat(told.await(5, TimeUnit.SECONDS)).isTrue();
        } finally {
            release.countDown();
        }
    }

    @Test
    void aCallWhoseCallerStaysIsNotToldAndWhatIsSentMeanwhileIsKept(@TempDir final Path dir)
            throws Exception {
        try (Served served = served(dir, blocking());
                RawCaller caller = new RawCaller(served.socket())) {
            caller.post("/Test/Tail", BODY);
            assertThat(entered.await(5, TimeUnit.SECONDS)).as("the call runs").isTrue();
            caller.post("/Test/Echo", "{\"text\":\"ping\"}");
            assertThat(told.await(300, TimeUnit.MILLISECONDS))
                    .as("a caller that is still there is not said to have gone")
                    .isFalse();
            release.countDown();
            assertThat(caller.answer().body()).isEqualTo("{\"text\":\"done\"}");
            assertThat(caller.answer().body()).isEqualTo("{\"text\":\"pong\"}");
            assertThat(caller.post("/Test/Echo", "{\"text\":\"ping\"}").answer().body())
                    .as("the connection serves further calls")
                    .isEqualTo("{\"text\":\"pong\"}");
            assertThat(served.said).isEmpty();
        }
    }

    @Test
    void aCallerThatLeavesRightAfterItsAnswerIsNotSaidToHaveGone(@TempDir final Path dir)
            throws Exception {
        // The watch ends before the last answer is written, else reading it and closing at once
        // is taken for having gone during the call.
        final Handler handler =
                (call, answers) -> {
                    answers.last(new Text("done"));
                    try {
                        release.await(1, TimeUnit.SECONDS);
                    } catch (final InterruptedException ex) {
                        told.countDown();
                    }
                    entered.countDown();
                };
        try (Served served = served(dir, handler)) {
            for (final String accept : List.of("application/json", "text/event-stream")) {
                try (RawCaller caller = new RawCaller(served.socket())) {
                    caller.post("/Test/Tail", BODY, "Accept: " + accept);
                    assertThat(caller.answer().status()).isEqualTo(200);
                }
            }
            assertThat(told.await(300, TimeUnit.MILLISECONDS)).isFalse();
            release.countDown();
            assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();
            Thread.sleep(200);
            assertThat(served.said).as("nothing is said of a call that answered").isEmpty();
        }
    }

    @Test
    void watchedCallsSentTogetherShareOneReaderOfTheConnection(@TempDir final Path dir)
            throws Exception {
        // Two threads reading one socket could keep its parts out of order.
        final List<Thread> readers = new CopyOnWriteArrayList<>();
        final Handler handler =
                (call, answers) -> {
                    Thread.getAllStackTraces().entrySet().stream()
                            .filter(
                                    each ->
                                            each.getKey()
                                                            .getName()
                                                            .equals("porelo-http-caller-watch")
                                                    && !readers.contains(each.getKey()))
                            .forEach(each -> readers.add(each.getKey()));
                    answers.last(new Text("n"));
                };
        try (Served served = served(dir, handler);
                RawCaller caller = new RawCaller(served.socket())) {
            final String one = RawCaller.request("/Test/Tail", BODY);
            caller.send(one + one + one);
            for (int i = 0; i < 3; i++) {
                assertThat(caller.answer().status()).isEqualTo(200);
            }
            assertThat(readers).hasSize(1).allSatisfy(t -> assertThat(t.isVirtual()).isFalse());
        }
    }

    @Test
    void aStreamThatEndsWithItsCallerIsStoppedWhileItIsQuiet(@TempDir final Path dir)
            throws Exception {
        final Handler handler =
                (call, answers) -> {
                    answers.more(new Text("first"));
                    assertThat(answers.open()).isTrue();
                    assertThat(answers.open()).isTrue();
                    blocking().handle(call, answers);
                };
        try (Served served = served(dir, handler)) {
            try (RawCaller caller = new RawCaller(served.socket())) {
                caller.post("/Test/Tail", BODY, "Accept: text/event-stream");
                caller.head();
                assertThat(caller.chunk()).startsWith("event: more");
                assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();
            }
            assertThat(told.await(2, TimeUnit.SECONDS)).isTrue();
        } finally {
            release.countDown();
        }
    }

    @Test
    void aCallNotMarkedRunsToItsEndWhenItsCallerGoes(@TempDir final Path dir) throws Exception {
        try (Served served = served(dir, blocking())) {
            try (RawCaller caller = new RawCaller(served.socket())) {
                caller.post("/Test/Echo", BODY);
                assertThat(entered.await(5, TimeUnit.SECONDS)).as("the call runs").isTrue();
            }
            assertThat(told.await(300, TimeUnit.MILLISECONDS)).as("it is not told").isFalse();
            release.countDown();
            await(finished::get);
            assertThat(finished).as("it ran to its end").isTrue();
        }
    }
}
