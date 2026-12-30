package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.fuin.porelo.contracts.http.Failures.assertFailed;
import static org.fuin.porelo.contracts.http.Failures.later;
import static org.fuin.porelo.contracts.http.Failures.outcome;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import org.fuin.porelo.contracts.http.CallFailedException.Why;
import org.fuin.porelo.contracts.http.HttpClient.Answered;
import org.fuin.porelo.contracts.http.HttpClient.PlainEvent;
import org.fuin.porelo.contracts.http.HttpClient.PlainRequest;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Reading a stream, and the ways it ends. */
@Timeout(30)
class HttpClientStreamTest {

    private static final Text A = new Text("a");

    private static final PlainRequest PLAIN =
            new PlainRequest(
                    "GET",
                    "/events?after=1",
                    List.of(new HttpClient.Header("Accept", "text/event-stream")),
                    null);

    private final List<String> got = new CopyOnWriteArrayList<>();

    private @Nullable Answered<Text> stream(final HttpClient client, final Limits limits)
            throws CallFailedException {
        return stream(client, limits, more -> true);
    }

    private @Nullable Answered<Text> stream(
            final HttpClient client, final Limits limits, final Predicate<Answered<Text>> more)
            throws CallFailedException {
        return client.stream(
                TestOperation.TAIL,
                A,
                Text::read,
                limits,
                answer -> {
                    got.add(answer.value().text());
                    return more.test(answer);
                });
    }

    @Test
    void aStreamsAnswersArriveInOrderAndTheConnectionServesTheNextCall(@TempDir final Path dir)
            throws Exception {
        final String large = "x".repeat(300_000);
        final Handler handler =
                (call, answers) -> {
                    if (answers.streaming()) {
                        answers.more(new Text("1"));
                        answers.more(new Text(large));
                    }
                    answers.last(new Text(large + "end"));
                };
        try (Served served = Served.by(dir, handler);
                HttpClient client = served.client()) {
            for (int i = 0; i < 50; i++) {
                got.clear();
                assertThat(stream(client, Limits.none()))
                        .isNotNull()
                        .satisfies(
                                last -> assertThat(last.value().text()).isEqualTo(large + "end"));
                assertThat(got).containsExactly("1", large);
                client.call(TestOperation.ECHO, A, Text::read, Limits.none());
            }
        }
    }

    @Test
    void anErrorArrivesByNameBeforeAndAfterTheFirstAnswer(@TempDir final Path dir)
            throws Exception {
        final Handler handler =
                (call, answers) -> {
                    if (call.as(Text.class).request().text().equals("a")) {
                        answers.more(new Text("1"));
                    }
                    throw new ContractException("Busy", 409, Map.of("by", "x"));
                };
        try (Served served = Served.by(dir, handler);
                HttpClient client = served.client()) {
            final Throwable after = catchThrowable(() -> stream(client, Limits.none()));
            assertThat(got).containsExactly("1");
            final Throwable before =
                    catchThrowable(
                            () ->
                                    client.stream(
                                            TestOperation.TAIL,
                                            new Text("b"),
                                            Text::read,
                                            Limits.none(),
                                            more -> true));
            for (final Throwable each : List.of(after, before)) {
                assertThat(each)
                        .isInstanceOfSatisfying(
                                ContractException.class,
                                ex -> {
                                    assertThat(ex.error()).isEqualTo("Busy");
                                    assertThat(ex.parameters()).isEqualTo(Map.of("by", "x"));
                                    assertThat(ex.status()).isEqualTo(each == after ? 200 : 409);
                                });
            }
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void aStreamThatEndsWithoutLastOrErrorIsBrokenOff(
            final boolean bodyEnds, @TempDir final Path dir) throws Exception {
        // Taken for the end, a daemon that died in the middle would look like one that is done.
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.beginEvents();
                                    line.event("more", "1");
                                    if (bodyEnds) {
                                        line.say("0\r\n\r\n");
                                        line.untilTheCallerEnds();
                                    }
                                });
                HttpClient client = server.client()) {
            assertFailed(() -> stream(client, Limits.none()), Why.BROKEN_OFF, true, 200);
            assertFailed(
                    () -> client.plainStream(PLAIN, Limits.none(), event -> true),
                    Why.BROKEN_OFF,
                    true,
                    200);
            assertThat(got).containsExactly("1");
            assertThat(server.connections).hasSize(2);
        }
    }

    @Test
    void eachLimitOfAStreamHasItsOwnReason(@TempDir final Path dir) throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.beginEvents();
                                    for (int i = 0; line.number != 1 || i < 3; i++) {
                                        line.event("more", String.valueOf(i));
                                        Thread.sleep(50);
                                    }
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            // Longer than a loaded machine pauses between two answers.
            final Duration brief = Duration.ofSeconds(2);
            final Duration ages = Duration.ofSeconds(20);
            assertFailed(
                    () -> stream(client, new Limits(brief, ages, null, 1000)),
                    Why.ANSWER_DEADLINE,
                    true,
                    200);
            assertThat(got).as("each was handed on before the failure").hasSize(3);
            assertFailed(
                    () -> stream(client, new Limits(brief, Duration.ofMillis(2500), null, 1000)),
                    Why.WHOLE_DEADLINE,
                    true,
                    200);
            assertThat(got).as("each answer has the wait of its own").hasSizeGreaterThan(8);
            got.clear();
            assertFailed(
                    () -> stream(client, new Limits(ages, ages, 2L, 1000)),
                    Why.TOO_MANY_ANSWERS,
                    true,
                    200);
            assertThat(got).containsExactly("0", "1");
        }
    }

    @Test
    void aStreamThatIsNeverQuietEndsAtItsWholeLimitToo(@TempDir final Path dir) throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.beginEvents();
                                    while (true) {
                                        // A sign of life that is no answer, or an answer.
                                        line.chunk(line.number == 1 ? ":\n\n" : "data: {}\n\n");
                                    }
                                });
                HttpClient client = server.client()) {
            final Limits limits = Limits.within(Duration.ofSeconds(2));
            for (int i = 0; i < 2; i++) {
                assertFailed(
                        () -> client.plainStream(PLAIN, limits, event -> true),
                        Why.WHOLE_DEADLINE,
                        true,
                        200);
            }
        }
    }

    @Test
    void theBoundCountsOneEventAndNeverTheWholeStream(@TempDir final Path dir) throws Exception {
        final String fits = "x".repeat(20_000 - "{\"text\":\"\"}".length());
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.beginEvents();
                                    for (int i = 0; i < 20; i++) {
                                        line.event("more", fits);
                                    }
                                    if (line.number == 1) {
                                        line.event("more", fits + "x");
                                    } else {
                                        final String endless =
                                                line.number == 2 ? "data: x" : ": " + "x\n: ";
                                        line.chunk(endless);
                                        for (int i = 0; i < 40; i++) {
                                            line.chunk("xxxxxxxxxxxxxxx".repeat(100));
                                        }
                                    }
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            final Limits limits = new Limits(null, Duration.ofSeconds(10), null, 20_000);
            for (int i = 1; i <= 3; i++) {
                got.clear();
                assertFailed(() -> stream(client, limits), Why.TOO_LARGE, true, 200);
                assertThat(got).hasSize(20);
            }
        }
    }

    @Test
    void aConsumerThatEndsTheStreamOrThrowsHasTheConnectionClosedAtOnce(@TempDir final Path dir)
            throws Exception {
        final CountDownLatch ended = new CountDownLatch(6);
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.beginEvents();
                                    line.event("more", "1");
                                    // Nothing follows: whoever waits for a next answer hangs.
                                    line.untilTheCallerEnds();
                                    ended.countDown();
                                });
                HttpClient client = server.client()) {
            assertThat(stream(client, Limits.none(), more -> false)).isNull();
            assertThat(client.plainStream(PLAIN, Limits.none(), event -> false)).isNull();
            final RuntimeException own = new IllegalStateException("mine");
            final IOException undeclared = new IOException("mine too");
            for (final Throwable each : List.of(own, undeclared)) {
                assertThatThrownBy(() -> stream(client, Limits.none(), more -> sneaky(each)))
                        .isSameAs(each);
                assertThatThrownBy(
                                () ->
                                        client.plainStream(
                                                PLAIN, Limits.none(), event -> sneaky(each)))
                        .isSameAs(each);
            }
            assertThat(own.getSuppressed()).isEmpty();
            assertThat(ended.await(5, TimeUnit.SECONDS)).isTrue();
            assertThat(server.connections).hasSize(6);
        }
    }

    /** Throws anything from where nothing is declared, as code of another language does. */
    @SuppressWarnings("unchecked")
    private static <E extends Throwable> boolean sneaky(final Throwable thrown) throws E {
        throw (E) thrown;
    }

    @Test
    void aConsumerThatCallsItsOwnClientIsToldInsteadOfHanging(@TempDir final Path dir)
            throws Exception {
        final Handler handler =
                (call, answers) -> {
                    answers.more(A);
                    answers.last(A);
                };
        try (Served served = Served.by(dir, handler);
                HttpClient client = served.client()) {
            assertThatThrownBy(
                            () ->
                                    client.stream(
                                            TestOperation.TAIL,
                                            A,
                                            Text::read,
                                            Limits.none(),
                                            more -> {
                                                try {
                                                    client.connect();
                                                } catch (final CallFailedException ex) {
                                                    throw new AssertionError(ex);
                                                }
                                                return true;
                                            }))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("own stream");
        }
    }

    @Test
    void closeEndsAStreamUnderWayFromAnotherThreadAndFromItsConsumer(@TempDir final Path dir)
            throws Exception {
        final CountDownLatch first = new CountDownLatch(1);
        final RawServer.Talk quiet =
                line -> {
                    line.request();
                    line.beginEvents();
                    line.event("more", "1");
                    line.untilTheCallerEnds();
                };
        try (RawServer server = new RawServer(dir, quiet)) {
            final HttpClient client = server.client();
            final var reading =
                    later(
                            () ->
                                    stream(
                                            client,
                                            Limits.none(),
                                            more -> {
                                                first.countDown();
                                                return true;
                                            }));
            assertThat(first.await(5, TimeUnit.SECONDS)).isTrue();
            Thread.sleep(100);
            client.close();
            assertFailed(outcome(reading), Why.CLOSED, true, 200);

            final HttpClient other = server.client();
            assertFailed(
                    () ->
                            stream(
                                    other,
                                    Limits.none(),
                                    more -> {
                                        other.close();
                                        return true;
                                    }),
                    Why.CLOSED,
                    true,
                    200);
        }
    }

    @Test
    void anUnknownEventOrAnAnswerThatIsNoneIsUnreadable(@TempDir final Path dir) throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.beginEvents();
                                    line.chunk(
                                            switch (line.number) {
                                                case 1 ->
                                                        "event: other\ndata: {\"text\":\"a\"}\n\n";
                                                case 2 -> "event: more\ndata: {}\n\n";
                                                case 3 -> "event: last\ndata: x\n\n";
                                                default -> "event: error\ndata: {}\n\n";
                                            });
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            for (int i = 0; i < 4; i++) {
                assertFailed(() -> stream(client, Limits.none()), Why.UNREADABLE, true, 200);
            }
            assertThat(server.connections).hasSize(4);
        }
    }

    @Test
    void whatFollowsTheLastEventIsNeverTakenForTheNextAnswer(@TempDir final Path dir)
            throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    if (line.number == 1) {
                                        line.beginEvents();
                                        line.event("last", "1");
                                        line.event("more", "late");
                                        line.say("0\r\n\r\n");
                                    } else if (line.number == 2) {
                                        line.beginEvents();
                                        // The body's end does not come.
                                        line.event("last", "2");
                                    } else {
                                        line.json("{\"text\":\"3\"}");
                                    }
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            for (int i = 1; i <= 2; i++) {
                assertThat(stream(client, Limits.none()))
                        .extracting(answer -> answer.value().text())
                        .isEqualTo(String.valueOf(i));
                Thread.sleep(50);
            }
            assertThat(stream(client, Limits.none()))
                    .as("a call without a stream answers it once")
                    .extracting(answer -> answer.value().text())
                    .isEqualTo("3");
            assertThat(got).isEmpty();
        }
    }

    @Test
    void aPlainStreamHandsOnEveryEventAsItCame(@TempDir final Path dir) throws Exception {
        final List<PlainEvent> events = new CopyOnWriteArrayList<>();
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.beginEvents();
                                    // Cut anywhere: within a line, a name and a character.
                                    final String text =
                                            ": alive\n\nevent: board\r\nid: 7\r\ndata: a\r\ndata:b"
                                                    + "\r\n\r\ndata: \u00fc\n\nevent: none\n\n";
                                    for (final byte each :
                                            text.getBytes(
                                                    java.nio.charset.StandardCharsets.UTF_8)) {
                                        line.say("1\r\n");
                                        line.channel.write(
                                                java.nio.ByteBuffer.wrap(new byte[] {each}));
                                        line.say("\r\n");
                                    }
                                    // In one piece: a client that does not see the body's end opens
                                    // another connection.
                                    final String error = "event: error\ndata: e\n\n";
                                    line.say(
                                            Integer.toHexString(error.length())
                                                    + "\r\n"
                                                    + error
                                                    + "\r\n0\r\n\r\n");
                                    line.request();
                                    line.json("{}");
                                });
                HttpClient client = server.client()) {
            assertThat(
                            client.plainStream(
                                    PLAIN,
                                    new Limits(null, null, 2L, 1000),
                                    event -> {
                                        events.add(event);
                                        return true;
                                    }))
                    .isNull();
            assertThat(events)
                    .containsExactly(
                            new PlainEvent("board", "a\nb"),
                            new PlainEvent("message", "\u00fc"),
                            new PlainEvent("error", "e"));
            assertThat(client.plainStream(PLAIN, Limits.none(), event -> true))
                    .as("no stream was begun: the answer itself, on the same connection")
                    .isNotNull()
                    .satisfies(answer -> assertThat(answer.status()).isEqualTo(200));
            assertThat(server.connections).hasSize(1);
        }
    }
}
