package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.fuin.porelo.contracts.http.Failures.assertFailed;
import static org.fuin.porelo.contracts.http.Failures.later;
import static org.fuin.porelo.contracts.http.Failures.outcome;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;
import org.fuin.porelo.contracts.http.CallFailedException.Why;
import org.fuin.porelo.contracts.http.HttpClient.Download;
import org.fuin.porelo.contracts.http.HttpClient.PlainRequest;
import org.fuin.porelo.contracts.http.HttpClient.Upload;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** A file sent and taken as a stream. */
@Timeout(60)
class HttpClientTransferTest {

    private static final Limits SOON = Limits.within(Duration.ofSeconds(10));

    private static final PlainRequest UP = new PlainRequest("POST", "/up", List.of(), null);

    private static final PlainRequest DOWN = new PlainRequest("GET", "/down", List.of(), null);

    /** More than a socket holds, so that a send of it waits for the server. */
    private static final int MUCH = 4_000_000;

    @Test
    void aFileGoesThroughAProgramWhoseHeapCouldNotHoldIt(@TempDir final Path dir) throws Exception {
        final MessageDigest whole = MessageDigest.getInstance("SHA-256");
        new TransferProgram.Made(TransferProgram.LENGTH)
                .transferTo(
                        new java.security.DigestOutputStream(
                                OutputStream.nullOutputStream(), whole));
        final String file = TransferProgram.hex(whole);
        final CompletableFuture<String> arrived = new CompletableFuture<>();
        try (RawServer server =
                new RawServer(
                        dir,
                        line -> {
                            line.head();
                            arrived.complete(digest(line.in(), TransferProgram.LENGTH));
                            line.say("HTTP/1.1 201 \r\nContent-Length: 0\r\n\r\n");
                            line.head();
                            line.say(
                                    "HTTP/1.1 200 \r\nContent-Length: "
                                            + TransferProgram.LENGTH
                                            + "\r\n\r\n");
                            new TransferProgram.Made(TransferProgram.LENGTH).transferTo(line.out());
                            line.untilTheCallerEnds();
                        })) {
            final Process program =
                    new ProcessBuilder(
                                    Path.of(System.getProperty("java.home"), "bin", "java")
                                            .toString(),
                                    "-Xmx20m",
                                    "-cp",
                                    System.getProperty("java.class.path"),
                                    TransferProgram.class.getName(),
                                    server.socket.toString())
                            .redirectErrorStream(true)
                            .start();
            final String said =
                    new String(program.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(said.strip()).isEqualTo("201 " + file + " 200 " + file);
            assertThat(arrived).isCompletedWithValue(file);
        }
    }

    private static String digest(final InputStream in, final int length) throws IOException {
        try {
            final MessageDigest digest = MessageDigest.getInstance("SHA-256");
            final byte[] part = new byte[64 * 1024];
            int left = length;
            while (left > 0) {
                final int read = in.read(part, 0, Math.min(part.length, left));
                if (read < 0) {
                    return "ended " + left + " bytes early";
                }
                digest.update(part, 0, read);
                left -= read;
            }
            return TransferProgram.hex(digest);
        } catch (final java.security.NoSuchAlgorithmException ex) {
            throw new IOException(ex);
        }
    }

    @Test
    void exactlyTheLengthIsSentAndNothingBeyondItIsRead(@TempDir final Path dir) throws Exception {
        final TransferProgram.Made more = new TransferProgram.Made(100);
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.json("{}");
                                    line.request();
                                    line.json("{}");
                                });
                HttpClient client = server.client()) {
            client.upload(UP, new Upload(3, more), SOON);
            client.upload(UP, new Upload(0, InputStream.nullInputStream()), SOON);
            assertThat(more.at).isEqualTo(3);
            assertThat(server.requests)
                    .containsExactly(
                            "POST /up HTTP/1.1\r\n"
                                    + "Host: localhost\r\n"
                                    + "Content-Length: 3\r\n\r\n"
                                    + "\0\1\2",
                            "POST /up HTTP/1.1\r\nHost: localhost\r\nContent-Length: 0\r\n\r\n");
            assertThat(server.connections).as("the connection is kept").hasSize(1);
        }
    }

    @Test
    void anUploadWithABodyOfItsOwnIsRefused(@TempDir final Path dir) {
        try (HttpClient client = Served.client(dir.resolve("absent.sock"))) {
            final PlainRequest both = new PlainRequest("POST", "/", List.of(), new byte[1]);
            assertThatThrownBy(() -> client.upload(both, new Upload(1, made(1)), SOON))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void aRefusalGivenBeforeTheFileWasSentIsRead(final boolean closes, @TempDir final Path dir)
            throws Exception {
        // Windows drops what a server said when it closes with a body unread.
        org.junit.jupiter.api.Assumptions.assumeFalse(
                closes && OS.WINDOWS.isCurrentOs(), "the answer outlives its connection");
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.head();
                                    if (line.number == 2) {
                                        line.json("{}");
                                        return;
                                    }
                                    line.say("HTTP/1.1 413 \r\nContent-Length: 4\r\n\r\nlong");
                                    if (!closes) {
                                        Thread.sleep(Duration.ofMinutes(1));
                                    }
                                });
                HttpClient client = server.client()) {
            final var answer = client.upload(UP, new Upload(MUCH, made(MUCH)), SOON);
            assertThat(answer.status()).isEqualTo(413);
            assertThat(answer.body()).asString(StandardCharsets.UTF_8).isEqualTo("long");
            assertThat(client.plain(DOWN, SOON).status()).isEqualTo(200);
            assertThat(server.connections)
                    .as("what was sent in part is never followed by another request")
                    .hasSize(2);
        }
    }

    @Test
    @DisabledOnOs(
            value = OS.WINDOWS,
            disabledReason = "Windows drops what a server said when it closes with a body unread")
    void aRefusalThatEndsWithItsConnectionIsReadToo(@TempDir final Path dir) throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.head();
                                    line.say("HTTP/1.1 413 \r\nConnection: close\r\n\r\nlong");
                                });
                HttpClient client = server.client()) {
            final var answer = client.upload(UP, new Upload(MUCH, made(MUCH)), SOON);
            assertThat(answer.status()).isEqualTo(413);
            assertThat(answer.body()).asString(StandardCharsets.UTF_8).isEqualTo("long");
        }
    }

    @Test
    void aSuccessGivenBeforeTheFileWasSentIsNoSuccess(@TempDir final Path dir) throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.head();
                                    line.json("{}");
                                    Thread.sleep(Duration.ofMinutes(1));
                                });
                HttpClient client = server.client()) {
            assertFailed(
                    () -> client.upload(UP, new Upload(MUCH, made(MUCH)), SOON),
                    Why.BROKEN_OFF,
                    true,
                    200);
        }
    }

    @Test
    void anUploadOverAConnectionTheServerClosedIsSentWholeOnce(@TempDir final Path dir)
            throws Exception {
        final CompletableFuture<String> arrived = new CompletableFuture<>();
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    if (line.number == 1) {
                                        line.request();
                                        line.json("{}");
                                        return;
                                    }
                                    line.head();
                                    arrived.complete(digest(line.in(), MUCH));
                                    line.json("{}");
                                });
                HttpClient client = server.client()) {
            client.plain(DOWN, SOON);
            client.upload(UP, new Upload(MUCH, made(MUCH)), SOON);
            assertThat(arrived.join()).isEqualTo(digest(new TransferProgram.Made(MUCH), MUCH));
        }
    }

    @Test
    void closeInTheSinkEndsADownloadWhoseBodyIsThereAlready(@TempDir final Path dir)
            throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.head();
                                    line.json("{}");
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            final Download to =
                    (status, headers) -> {
                        client.close();
                        return OutputStream.nullOutputStream();
                    };
            assertFailed(() -> client.download(DOWN, 9, to, SOON), Why.CLOSED, true, 200);
        }
    }

    @Test
    void anInterimAnswerDoesNotEndTheSending(@TempDir final Path dir) throws Exception {
        final CompletableFuture<String> arrived = new CompletableFuture<>();
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.head();
                                    line.say("HTTP/1.1 100 Continue\r\n\r\n");
                                    Thread.sleep(200);
                                    arrived.complete(digest(line.in(), MUCH));
                                    line.json("{}");
                                });
                HttpClient client = server.client()) {
            assertThat(client.upload(UP, new Upload(MUCH, made(MUCH)), SOON).status())
                    .isEqualTo(200);
            assertThat(arrived.join()).isEqualTo(digest(new TransferProgram.Made(MUCH), MUCH));
        }
    }

    @Test
    void aSourceThatEndsEarlyBreaksTheCallAndItsConnection(@TempDir final Path dir)
            throws Exception {
        final CompletableFuture<String> arrived = new CompletableFuture<>();
        try (RawServer server = new RawServer(dir, line -> takes(line, arrived));
                HttpClient client = server.client()) {
            final CallFailedException failure =
                    Failures.failed(() -> client.upload(UP, new Upload(10, made(4)), SOON));
            assertThat(failure.why()).isEqualTo(Why.BROKEN_OFF);
            assertThat(failure).hasMessageContaining("ended before its 10 bytes");
            assertThat(arrived.join()).isEqualTo("ended 6 bytes early");
        }
    }

    @Test
    void whatASourceThrowsComesOutUnchangedAndEndsTheConnection(@TempDir final Path dir)
            throws Exception {
        final CompletableFuture<String> arrived = new CompletableFuture<>();
        final IOException thrown = new IOException("the disk");
        final InputStream broken =
                new InputStream() {
                    @Override
                    public int read() throws IOException {
                        throw thrown;
                    }

                    @Override
                    public int read(final byte[] into, final int from, final int most)
                            throws IOException {
                        throw thrown;
                    }
                };
        try (RawServer server = new RawServer(dir, line -> takes(line, arrived));
                HttpClient client = server.client()) {
            assertThat(catchThrowable(() -> client.upload(UP, new Upload(10, broken), SOON)))
                    .isSameAs(thrown);
            assertThat(arrived.join()).isEqualTo("ended 10 bytes early");
        }
    }

    /** Takes an upload of ten bytes and says how much of it came. */
    private static void takes(final RawServer.Line line, final CompletableFuture<String> arrived)
            throws IOException {
        line.head();
        arrived.complete(digest(line.in(), 10));
        line.json("{}");
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void oneByteOverTheBoundIsRefused(final boolean chunked, @TempDir final Path dir)
            throws Exception {
        final ByteArrayOutputStream sink = new ByteArrayOutputStream();
        final AtomicLong asked = new AtomicLong();
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.head();
                                    answers(line, chunked, "12345");
                                    line.head();
                                    answers(line, chunked, "123456");
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            final Download to =
                    (status, headers) -> {
                        asked.incrementAndGet();
                        return sink;
                    };
            assertThat(client.download(DOWN, 5, to, SOON).body()).isEmpty();
            assertThat(sink.toString(StandardCharsets.UTF_8)).isEqualTo("12345");
            sink.reset();
            assertFailed(() -> client.download(DOWN, 5, to, SOON), Why.TOO_LARGE, true, 200);
            assertThat(asked).as("times asked").hasValue(chunked ? 2 : 1);
            assertThat(sink.size()).isLessThanOrEqualTo(5);
        }
    }

    private static void answers(final RawServer.Line line, final boolean chunked, final String text)
            throws IOException {
        if (!chunked) {
            line.json(text);
            return;
        }
        line.say("HTTP/1.1 200 \r\nTransfer-Encoding: chunked\r\n\r\n");
        line.chunk(text.substring(0, 3));
        line.chunk(text.substring(3));
        line.say("0\r\n\r\n");
    }

    @Test
    void aRefusalNeverReachesTheSink(@TempDir final Path dir) throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.head();
                                    line.say("HTTP/1.1 404 \r\nContent-Length: 4\r\n\r\ngone");
                                });
                HttpClient client = server.client()) {
            final var answer =
                    client.download(
                            DOWN,
                            1,
                            (status, headers) -> {
                                throw new AssertionError("The sink was asked for");
                            },
                            SOON);
            assertThat(answer.status()).isEqualTo(404);
            assertThat(answer.body()).asString(StandardCharsets.UTF_8).isEqualTo("gone");
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void whatASinkThrowsComesOutUnchanged(final boolean asked, @TempDir final Path dir)
            throws Exception {
        final IOException thrown = new IOException("the disk is full");
        final OutputStream full =
                new OutputStream() {
                    @Override
                    public void write(final int each) throws IOException {
                        throw thrown;
                    }
                };
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.head();
                                    line.json("{}");
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            final Download to =
                    (status, headers) -> {
                        if (asked) {
                            throw thrown;
                        }
                        return full;
                    };
            assertThat(catchThrowable(() -> client.download(DOWN, 9, to, SOON))).isSameAs(thrown);
        }
    }

    @Test
    void closeEndsAnUploadAndADownload(@TempDir final Path dir) throws Exception {
        final CountDownLatch both = new CountDownLatch(2);
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    if (line.head().startsWith("GET")) {
                                        line.say("HTTP/1.1 200 \r\nContent-Length: 9\r\n\r\npart");
                                    }
                                    both.countDown();
                                    Thread.sleep(Duration.ofMinutes(1));
                                });
                HttpClient up = server.client();
                HttpClient down = server.client()) {
            final CompletableFuture<Void> sending =
                    later(() -> up.upload(UP, new Upload(MUCH, made(MUCH)), SOON));
            final CompletableFuture<Void> taking =
                    later(
                            () ->
                                    down.download(
                                            DOWN,
                                            9,
                                            (status, headers) -> OutputStream.nullOutputStream(),
                                            SOON));
            both.await();
            up.close();
            down.close();
            assertThat(Failures.failed(outcome(sending)).why()).isEqualTo(Why.CLOSED);
            assertThat(Failures.failed(outcome(taking)).why()).isEqualTo(Why.CLOSED);
        }
    }

    private static InputStream made(final int length) throws IOException {
        return new ByteArrayInputStream(new TransferProgram.Made(length).readAllBytes());
    }
}
