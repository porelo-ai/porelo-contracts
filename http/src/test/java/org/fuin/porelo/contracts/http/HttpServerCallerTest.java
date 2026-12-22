package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.channels.SocketChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Who is answered, and what one who is not learns: nothing. */
@Timeout(30)
class HttpServerCallerTest {

    private static final Caller OWNER = new Caller.Owner("somebody");

    private static final Caller TASK = new Caller.Task("project", "task");

    private static final String BODY = "{\"text\":\"a\"}";

    private final List<String> ran = new CopyOnWriteArrayList<>();

    private final Handler handler =
            (call, answers) -> {
                ran.add(call.caller().toString());
                answers.last(new Text("ran"));
            };

    private static CallerSource perCall(final CallerSource source) {
        return new CallerSource() {
            @Override
            public Caller of(final SocketChannel channel, final @Nullable Map<String, Object> call)
                    throws IOException {
                return source.of(channel, call);
            }

            @Override
            public boolean readsTheCall() {
                return true;
            }
        };
    }

    static Stream<Arguments> refusing() {
        final CallerSource unknown = (channel, call) -> new Caller.Unknown("not established");
        final CallerSource failing =
                (channel, call) -> {
                    throw new IOException("the credentials cannot be read");
                };
        final CallerSource breaking =
                (channel, call) -> {
                    throw new IllegalStateException("the source broke");
                };
        final List<Arguments> all = new ArrayList<>();
        for (final String request :
                List.of(
                        RawCaller.request("/Test/Echo", BODY),
                        RawCaller.request("/Test/Missing", BODY),
                        RawCaller.request("/Test/Echo", "no JSON"),
                        "GET /openapi HTTP/1.1\r\n\r\n",
                        "no HTTP\r\n\r\n",
                        RawCaller.request("/Test/Echo", "x".repeat(2000)))) {
            for (final CallerSource source : List.of(unknown, failing, breaking)) {
                all.add(Arguments.of(source, request));
                all.add(Arguments.of(perCall(source), request));
            }
        }
        return all.stream();
    }

    @ParameterizedTest
    @MethodSource("refusing")
    void aCallerNotEstablishedGetsNotOneByteWhateverItSends(
            final CallerSource source, final String request, @TempDir final Path dir)
            throws Exception {
        // One byte, a 404 for an unknown path too, tells a stranger that something serves here.
        try (Served served =
                        Served.by(
                                dir,
                                TestOperation.routes(handler),
                                source,
                                () -> new byte[] {'{', '}'},
                                1000);
                RawCaller caller = new RawCaller(served.socket())) {
            try {
                caller.send(request);
            } catch (final IOException ex) {
                // Closed before all of it was taken.
            }
            assertThat(caller.bytesUntilTheEnd()).isZero();
        }
        assertThat(ran).isEmpty();
    }

    @Test
    void aSourceBoundToTheConnectionIsAskedOnceBeforeAByteIsRead(@TempDir final Path dir)
            throws Exception {
        final List<Boolean> asked = new CopyOnWriteArrayList<>();
        final CallerSource source =
                (channel, call) -> {
                    asked.add(call == null);
                    return OWNER;
                };
        try (Served served = Served.by(dir, TestOperation.routes(handler), source, null);
                RawCaller caller = new RawCaller(served.socket())) {
            final long until = System.nanoTime() + 5_000_000_000L;
            while (asked.isEmpty() && System.nanoTime() < until) {
                Thread.onSpinWait();
            }
            assertThat(asked).as("asked although nothing was sent").containsExactly(true);
            caller.post("/Test/Echo", BODY).answer();
            caller.post("/Test/Echo", BODY).answer();
            assertThat(asked).as("and never again").containsExactly(true);
        }
    }

    @Test
    void aSourceThatReadsTheCallIsAskedAtEveryOneAndSeesIt(@TempDir final Path dir)
            throws Exception {
        final List<Object> seen = new CopyOnWriteArrayList<>();
        final CallerSource source =
                perCall(
                        (channel, call) -> {
                            seen.add(call == null ? "none" : call);
                            return call != null && "Test/Tail".equals(call.get("method"))
                                    ? new Caller.Unknown("not this one")
                                    : OWNER;
                        });
        try (Served served =
                        Served.by(
                                dir,
                                TestOperation.routes(handler),
                                source,
                                () -> new byte[] {'{', '}'});
                RawCaller caller = new RawCaller(served.socket())) {
            assertThat(caller.post("/Test/Echo", BODY).answer().status()).isEqualTo(200);
            assertThat(caller.post("/Test/Missing", "x").answer().status()).isEqualTo(404);
            caller.send("GET /openapi HTTP/1.1\r\n\r\n");
            assertThat(caller.answer().status()).isEqualTo(200);
            caller.post("/Test/Tail", BODY);
            assertThat(caller.bytesUntilTheEnd()).isZero();
        }
        assertThat(seen)
                .containsExactly(
                        Map.of("method", "Test/Echo", "parameters", Map.of("text", "a")),
                        Map.of("method", "Test/Missing"),
                        Map.of("method", "openapi"),
                        Map.of("method", "Test/Tail", "parameters", Map.of("text", "a")));
        assertThat(ran).hasSize(1);
    }

    @Test
    void aCallNotOfferedReadsByteForByteLikeOneThatIsNotThere(@TempDir final Path dir)
            throws Exception {
        // Told apart, the answers would name the owner's calls to a task.
        final AtomicReference<Set<TestOperation>> offered =
                new AtomicReference<>(EnumSet.allOf(TestOperation.class));
        final Guard<TestOperation> guard =
                (operation, call, answers, next) -> {
                    if ("foreign".equals(call.text("text"))) {
                        throw MethodNotFound.of(operation);
                    }
                    next.handle(call, answers);
                };
        final var routes = TestOperation.routes(Allowed.TASK, guard, handler).only(offered::get);
        final var owners = TestOperation.routes(Allowed.OWNER, guard, handler);
        final Path other = Files.createDirectory(dir.resolve("o"));
        try (Served served = Served.by(dir, routes, (channel, call) -> TASK, null);
                Served forOwners = Served.by(other, owners, (channel, call) -> TASK, null);
                RawCaller caller = new RawCaller(served.socket());
                RawCaller refused = new RawCaller(forOwners.socket())) {
            assertThat(caller.post("/Test/Echo", BODY).answer().status()).isEqualTo(200);
            final RawCaller.Answer missing = caller.post("/Test/Ecco", BODY).answer();
            assertThat(missing.status()).isEqualTo(404);
            final String expected = missing.toString().replace("Ecco", "Echo");

            assertThat(refused.post("/Test/Echo", BODY).answer())
                    .as("a kind the call does not admit")
                    .hasToString(expected);
            assertThat(refused.post("/Test/Echo", "no JSON", "Accept: text/event-stream").answer())
                    .as("on the same connection")
                    .hasToString(expected);
            for (final String body :
                    List.of("{\"text\":\"foreign\"}", "{\"text\":\"foreign\",\"secret\":1}")) {
                assertThat(caller.post("/Test/Echo", body).answer())
                        .as("refused by the guard, before a malformed member is told")
                        .hasToString(expected);
            }
            offered.set(EnumSet.of(TestOperation.TAIL));
            assertThat(caller.post("/Test/Echo", BODY).answer())
                    .as("cut from now on")
                    .hasToString(expected);
            assertThat(caller.post("/Test/Tail", BODY).answer().status()).isEqualTo(200);
        }
        assertThat(ran).hasSize(2);
    }

    @Test
    void withoutASourceTheKernelSaysWhoCallsAndTheHandlerGetsTheDirectorysOwner(
            @TempDir final Path dir) throws Exception {
        try (Served served = Served.by(dir, handler);
                RawCaller caller = new RawCaller(served.socket())) {
            assertThat(caller.post("/Test/Echo", BODY).answer().status()).isEqualTo(200);
        }
        assertThat(ran).containsExactly(new Caller.Owner(Files.getOwner(dir).getName()).toString());
    }

    @Test
    void aPeerOfAnotherAccountGetsNotOneByte(@TempDir final Path dir) throws Exception {
        final CallerSource source =
                new PeerCallerSource(
                        channel -> new Peer(2000, 123, false), new Caller.Owner("somebody"));
        try (Served served = Served.by(dir, TestOperation.routes(handler), source, null);
                RawCaller caller = new RawCaller(served.socket())) {
            assertThat(caller.bytesUntilTheEnd()).isZero();
            assertThat(served.said).singleElement().asString().contains("refused");
        }
        assertThat(ran).isEmpty();
    }

    @Test
    void aCutThatCannotBeReadOffersNothing(@TempDir final Path dir) throws Exception {
        final var routes =
                TestOperation.routes(handler)
                        .only(
                                () -> {
                                    throw new IllegalStateException("the project file is broken");
                                });
        try (Served served = Served.by(dir, routes, null, null);
                RawCaller caller = new RawCaller(served.socket())) {
            final RawCaller.Answer answer = caller.post("/Test/Echo", BODY).answer();
            assertThat(answer.status()).isEqualTo(500);
            assertThat(answer.body()).contains("the project file is broken");
        }
        assertThat(ran).isEmpty();
    }
}
