package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ClosedByInterruptException;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Both ways a server's connection waits, on every system. Harm: an answer cut short, a connection
 * that outlives its server or its caller, a thread that spins.
 */
// Alone: another class counts the threads that watch callers, and the ends need the machine's
// speed.
@Isolated
@Timeout(60)
class ServerConnectionTest {

    /** What a caller has and the server's side of it. */
    private record Pair(SocketChannel caller, SocketChannel accepted, ServerConnection connection)
            implements AutoCloseable {

        static Pair in(final Path dir, final boolean bySelector) throws IOException {
            final var address = UnixDomainSocketAddress.of(dir.resolve("c.sock"));
            try (ServerSocketChannel server =
                    ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
                server.bind(address);
                final SocketChannel caller = SocketChannel.open(address);
                final SocketChannel accepted = server.accept();
                return new Pair(
                        caller,
                        accepted,
                        new ServerConnection(
                                accepted,
                                1 << 20,
                                bySelector ? new Selectors(Selector::open) : null));
            }
        }

        @Override
        public void close() throws IOException {
            connection.close();
            caller.close();
        }
    }

    /** Runs something on a thread of its own and gives what it threw, or {@code null}. */
    private static CompletableFuture<Throwable> thrownBy(
            final CompletableFuture<Thread> thread, final ThrowingCallable work) {
        final CompletableFuture<Throwable> thrown = new CompletableFuture<>();
        thread.complete(
                Thread.ofPlatform()
                        .daemon()
                        .start(
                                () -> {
                                    try {
                                        work.call();
                                        thrown.complete(null);
                                    } catch (final Throwable ex) {
                                        thrown.complete(ex);
                                    }
                                }));
        return thrown;
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void aLargeAnswerArrivesWholeWhileTheCallerIsReadAndSlow(
            final boolean bySelector, @TempDir final Path dir) throws Exception {
        final byte[] answer = new byte[3 << 20];
        new Random(1).nextBytes(answer);
        try (Pair pair = Pair.in(dir, bySelector)) {
            final var watch = CallerWatch.start(pair.connection());
            final var thrown =
                    thrownBy(
                            new CompletableFuture<>(),
                            () -> pair.connection().write(answer, answer.length));
            Thread.sleep(200);
            pair.caller().write(ByteBuffer.wrap("ahead\r\n".getBytes()));
            final var in = Channels.newInputStream(pair.caller());
            assertThat(Arrays.equals(in.readNBytes(answer.length), answer)).isTrue();
            assertThat(thrown.get(5, TimeUnit.SECONDS)).isNull();
            watch.end();
            assertThat(pair.connection().line(10, WireFault.Kind.MALFORMED, true))
                    .as("what the caller sent meanwhile is kept")
                    .isEqualTo("ahead");
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void aCloseEndsAWaitToReadAndOneToWriteAndTheCallerSeesIt(
            final boolean bySelector, @TempDir final Path dir) throws Exception {
        try (Pair pair = Pair.in(dir, bySelector)) {
            final ServerConnection connection = pair.connection();
            final var reads = thrownBy(new CompletableFuture<>(), () -> connection.fill(true));
            final byte[] much = new byte[8 << 20];
            final var writes =
                    thrownBy(new CompletableFuture<>(), () -> connection.write(much, much.length));
            Thread.sleep(300);
            assertThat(reads).as("nothing to read yet").isNotDone();
            assertThat(writes).as("no room to write").isNotDone();
            connection.close();
            assertThat(reads.get(5, TimeUnit.SECONDS)).isInstanceOf(ClosedChannelException.class);
            assertThat(writes.get(5, TimeUnit.SECONDS)).isInstanceOf(ClosedChannelException.class);
            // The end, as an end or as a reset.
            final ByteBuffer into = ByteBuffer.allocate(1 << 16);
            try {
                while (pair.caller().read(into.clear()) >= 0) {
                    assertThat(into.position()).isPositive();
                }
            } catch (final IOException ex) {
                // A reset.
            }
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void anInterruptEndsAWaitAndTheConnection(final boolean bySelector, @TempDir final Path dir)
            throws Exception {
        try (Pair pair = Pair.in(dir, bySelector)) {
            final var thread = new CompletableFuture<Thread>();
            final var reads = thrownBy(thread, () -> pair.connection().fill(true));
            Thread.sleep(200);
            thread.get().interrupt();
            assertThat(reads.get(5, TimeUnit.SECONDS))
                    .isInstanceOf(ClosedByInterruptException.class);
            assertThatThrownBy(() -> pair.connection().write(new byte[1], 1))
                    .isInstanceOf(ClosedChannelException.class);
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void aCallerIsThereUntilItCloses(final boolean bySelector, @TempDir final Path dir)
            throws Exception {
        try (Pair pair = Pair.in(dir, bySelector)) {
            assertThat(pair.connection().peerGone()).isFalse();
            pair.caller().write(ByteBuffer.wrap("next\r\n".getBytes()));
            assertThat(pair.connection().peerGone()).isFalse();
            assertThat(pair.connection().line(10, WireFault.Kind.MALFORMED, true))
                    .isEqualTo("next");
            pair.caller().close();
            assertThat(pair.connection().fill(true)).as("the end").isNegative();
            assertThat(pair.connection().peerGone()).isTrue();
        }
    }

    private static ServerConnection withoutSelectors(final Pair pair, final int failing)
            throws IOException {
        final var opened = new AtomicInteger();
        return new ServerConnection(
                pair.accepted(),
                1 << 20,
                new Selectors(
                        () -> {
                            if (opened.incrementAndGet() >= failing) {
                                throw new IOException("Too many open files");
                            }
                            return Selector.open();
                        }));
    }

    @Test
    void anAnswerThatCannotBeWaitedForIsNeverFollowedByAnother(@TempDir final Path dir)
            throws Exception {
        final List<String> said = new CopyOnWriteArrayList<>();
        try (Pair pair = Pair.in(dir, true);
                ServerConnection connection = withoutSelectors(pair, 1)) {
            final Reply reply = new Reply(connection, false, null, 1 << 24, said::add, false);
            assertThatThrownBy(() -> reply.last(new Text("x".repeat(8 << 20))))
                    .isInstanceOf(Reply.CallerGone.class);
            assertThat(said).singleElement().asString().contains("Too many open files");
            assertThat(reply.finished()).as("no error follows it").isTrue();
            assertThatThrownBy(() -> connection.write(new byte[1], 1))
                    .isInstanceOf(ClosedChannelException.class);
        }
    }

    @Test
    void aCallIsNotStoppedBecauseItsCallerCannotBeWatched(@TempDir final Path dir)
            throws Exception {
        try (Pair pair = Pair.in(dir, true);
                ServerConnection connection = withoutSelectors(pair, 1)) {
            final CallerWatch watch = CallerWatch.start(connection);
            Thread.sleep(300);
            assertThat(watch.callerGone()).isFalse();
            assertThat(watch.end()).as("told to stop").isFalse();
            assertThatThrownBy(
                            () -> {
                                while (connection.fill(true) > 0) {
                                    // The watch's end first.
                                }
                            })
                    .as("the next read says it")
                    .hasRootCauseMessage("Too many open files");
        }
    }

    @Test
    void aSelectorIsUsedAgainAndTheConnectionBeforeIsClosedByThen(@TempDir final Path dir)
            throws Exception {
        final var opened = new AtomicInteger();
        final var selectors =
                new Selectors(
                        () -> {
                            opened.incrementAndGet();
                            return Selector.open();
                        });
        for (int i = 0; i < 50; i++) {
            try (Pair pair = Pair.in(dir, true)) {
                final var connection = new ServerConnection(pair.accepted(), 1 << 20, selectors);
                final var reads = thrownBy(new CompletableFuture<>(), () -> connection.fill(true));
                if (i % 2 == 0) {
                    // Closed while a thread waits, or about to.
                    Thread.sleep(i % 4);
                    connection.close();
                    assertThat(reads.get(5, TimeUnit.SECONDS))
                            .isInstanceOf(ClosedChannelException.class);
                } else {
                    pair.caller().write(ByteBuffer.wrap("x".getBytes()));
                    assertThat(reads.get(5, TimeUnit.SECONDS)).isNull();
                    connection.close();
                }
                assertThat(pair.caller().read(ByteBuffer.allocate(1)))
                        .as("the caller sees the end")
                        .isNegative();
            }
            Files.delete(dir.resolve("c.sock"));
        }
        assertThat(opened).as("selectors opened for 50 connections").hasValueLessThan(5);
    }

    /** Calls whose callers read the answer and close at once, several side by side. */
    private static void callAndLeave(final Path socket, final int calls) throws Exception {
        final List<CompletableFuture<Void>> callers = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            callers.add(
                    Failures.later(
                            () -> {
                                for (int each = 0; each < calls / 4; each++) {
                                    try (RawCaller caller = new RawCaller(socket)) {
                                        caller.post("/Test/Echo", "{\"text\":\"a\"}");
                                        assertThat(caller.answer().status()).isEqualTo(200);
                                    }
                                }
                            }));
        }
        for (final CompletableFuture<Void> each : callers) {
            each.get(50, TimeUnit.SECONDS);
        }
    }

    private static long held() {
        return Thread.getAllStackTraces().keySet().stream()
                .filter(each -> each.getName().equals("porelo-http-connection"))
                .count();
    }

    @Test
    @EnabledOnOs(OS.WINDOWS)
    void theServerKeepsNoConnectionItsCallerHasClosed(@TempDir final Path dir) throws Exception {
        // Windows misses an end only now and then, and mostly under load.
        final long before = held();
        try (Served served = Served.by(dir, (call, answers) -> answers.last(new Text("b")))) {
            callAndLeave(served.socket(), 12_000);
            final long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (held() > before && System.nanoTime() < until) {
                Thread.sleep(50);
            }
            assertThat(held()).as("connections still held").isEqualTo(before);
        }
    }
}
