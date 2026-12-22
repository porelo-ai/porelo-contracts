package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/** This library's client against its own server. */
@Timeout(30)
class EndToEndTest {

    private static final Limits SOON = Limits.within(Duration.ofSeconds(10));

    @Test
    void aCallItsErrorAndTheDescriptionShareOneConnection(@TempDir final Path dir)
            throws Exception {
        final Handler handler =
                (call, answers) -> {
                    final Text request = call.as(Text.class).request();
                    if (request.text().equals("missing")) {
                        throw new ContractException(
                                "NoSuchText", 404, Map.of("text", request.text()));
                    }
                    answers.last(new Text(request.text() + "!"));
                };
        final byte[] description = "{\"openapi\":\"3.1.0\"}".getBytes(StandardCharsets.UTF_8);
        try (Served served =
                        Served.by(dir, TestOperation.routes(handler), null, () -> description);
                HttpClient client = served.client()) {
            final var answer =
                    client.call(TestOperation.ECHO, new Text("gr\u00fc\u00df"), Text::read, SOON);
            assertThat(answer.value()).isEqualTo(new Text("gr\u00fc\u00df!"));
            assertThat(answer.sent()).containsExactly("text");
            assertThatThrownBy(
                            () ->
                                    client.call(
                                            TestOperation.ECHO,
                                            new Text("missing"),
                                            Text::read,
                                            SOON))
                    .isInstanceOfSatisfying(
                            ContractException.class,
                            ex -> {
                                assertThat(ex.error()).isEqualTo("NoSuchText");
                                assertThat(ex.status()).isEqualTo(404);
                                assertThat(ex.parameters()).isEqualTo(Map.of("text", "missing"));
                            });
            final var plain =
                    client.plain(
                            new HttpClient.PlainRequest("GET", "/openapi", List.of(), null), SOON);
            assertThat(plain.status()).isEqualTo(200);
            assertThat(plain.body()).isEqualTo(description);
        }
    }
}
