package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.fuin.porelo.contracts.http.HttpClient.Header;
import org.fuin.porelo.contracts.http.HttpClient.PlainRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/** A request sent as given: a task's signature covers it, so nothing may be added or changed. */
@Timeout(30)
class HttpClientPlainTest {

    private static final Limits SOON = Limits.within(Duration.ofSeconds(10));

    @Test
    void exactlyWhatWasGivenIsSentWithOneHostAndTheLength(@TempDir final Path dir)
            throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    while (true) {
                                        line.request();
                                        line.json("{}");
                                    }
                                });
                HttpClient client = server.client()) {
            client.plain(new PlainRequest("GET", "/a%2Fb/../c?x=%20&y", List.of(), null), SOON);
            client.plainStream(
                    new PlainRequest("DELETE", "/d", List.of(), null), SOON, event -> true);
            client.plain(
                    new PlainRequest(
                            "PATCH",
                            "/e",
                            List.of(
                                    new Header("x-B", "2"),
                                    new Header("X-a", "1  1"),
                                    new Header("x-B", "")),
                            " {}\n".getBytes(StandardCharsets.UTF_8)),
                    SOON);
            client.plain(new PlainRequest("POST", "/f", List.of(), new byte[0]), SOON);
            assertThat(server.requests)
                    .containsExactly(
                            "GET /a%2Fb/../c?x=%20&y HTTP/1.1\r\nHost: localhost\r\n\r\n",
                            "DELETE /d HTTP/1.1\r\nHost: localhost\r\n\r\n",
                            "PATCH /e HTTP/1.1\r\n"
                                    + "Host: localhost\r\n"
                                    + "x-B: 2\r\n"
                                    + "X-a: 1  1\r\n"
                                    + "x-B: \r\n"
                                    + "Content-Length: 4\r\n\r\n"
                                    + " {}\n",
                            "POST /f HTTP/1.1\r\nHost: localhost\r\nContent-Length: 0\r\n\r\n");
        }
    }

    @Test
    void everyStatusComesBackAndNoRedirectIsFollowed(@TempDir final Path dir) throws Exception {
        final List<Integer> statuses = List.of(200, 204, 302, 304, 401, 404, 500, 599);
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    for (final int status : statuses) {
                                        line.request();
                                        final boolean none = status == 204 || status == 304;
                                        line.say(
                                                "HTTP/1.1 100 Continue\r\n\r\nHTTP/1.1 "
                                                        + status
                                                        + " \r\n"
                                                        + "Location: /elsewhere\r\n"
                                                        + "A: 1\r\n"
                                                        + "A: 2\r\n"
                                                        + (none
                                                                ? "\r\n"
                                                                : "Content-Length: 2\r\n\r\nhi"));
                                    }
                                    line.untilTheCallerEnds();
                                });
                HttpClient client = server.client()) {
            for (final int status : statuses) {
                final var answer =
                        client.plain(new PlainRequest("GET", "/", List.of(), null), SOON);
                assertThat(answer.status()).isEqualTo(status);
                assertThat(answer.headers())
                        .startsWith(
                                new Header("Location", "/elsewhere"),
                                new Header("A", "1"),
                                new Header("A", "2"));
                assertThat(answer.body()).hasSize(status == 204 || status == 304 ? 0 : 2);
            }
            assertThat(server.requests).hasSize(statuses.size());
            assertThat(server.connections).hasSize(1);
        }
    }

    @Test
    void theAnswerToHeadHasNoBodyAndOneThatClosesEndsWithItsConnection(@TempDir final Path dir)
            throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.request();
                                    line.say("HTTP/1.1 200 \r\nContent-Length: 7\r\n\r\n");
                                    line.request();
                                    line.say(
                                            "HTTP/1.1 200 \r\nConnection: close\r\n\r\nto the end");
                                });
                HttpClient client = server.client()) {
            assertThat(client.plain(new PlainRequest("HEAD", "/", List.of(), null), SOON).body())
                    .isEmpty();
            assertThat(client.plain(new PlainRequest("GET", "/", List.of(), null), SOON).body())
                    .asString(StandardCharsets.UTF_8)
                    .isEqualTo("to the end");
            assertThat(server.connections).hasSize(1);
        }
    }

    @Test
    void aRequestThatWouldBeAnotherOneOnTheWireIsRefused(@TempDir final Path dir) {
        final String secret = "hunter2";
        try (HttpClient client = Served.client(dir.resolve("absent.sock"))) {
            for (final PlainRequest request :
                    List.of(
                            new PlainRequest("GET", "/a b", List.of(), null),
                            new PlainRequest("GET", "/a\r\nX: y", List.of(), null),
                            new PlainRequest("GET", "", List.of(), null),
                            new PlainRequest("G T", "/", List.of(), null),
                            with("X", secret + "\r\nY: z"),
                            with("X\r\nY", secret),
                            with("host", secret),
                            with("content-length", "1"),
                            with("Transfer-Encoding", "chunked"))) {
                assertThatThrownBy(() -> client.plain(request, SOON))
                        .isInstanceOf(IllegalArgumentException.class)
                        .message()
                        .doesNotContain(secret);
            }
        }
    }

    @Test
    void anAnswerToARequestTheServerReadsNoFurtherIsHeard(@TempDir final Path dir)
            throws Exception {
        try (RawServer server =
                        new RawServer(
                                dir,
                                line -> {
                                    line.head();
                                    line.say("HTTP/1.1 413 \r\nContent-Length: 4\r\n\r\nlong");
                                    Thread.sleep(Duration.ofMinutes(1));
                                });
                HttpClient client = server.client()) {
            final var answer =
                    client.plain(
                            new PlainRequest("POST", "/", List.of(), new byte[4_000_000]),
                            Limits.within(Duration.ofSeconds(3)));
            assertThat(answer.status()).as("the refusal, not a passed limit").isEqualTo(413);
            assertThat(answer.body()).asString(StandardCharsets.UTF_8).isEqualTo("long");
        }
    }

    private static PlainRequest with(final String name, final String value) {
        return new PlainRequest("GET", "/", List.of(new Header(name, value)), null);
    }
}
