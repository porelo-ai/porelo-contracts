package org.fuin.porelo.contracts.base;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StrictJsonTest {

    @ParameterizedTest
    @ValueSource(
            strings = {
                "{\"a\":\"one\ntwo\"}",
                "{\"a\":\"\\\n\"}",
                "{\f\"a\":1}",
                "{\u00A0\"a\":1}",
                "{\"a\":\"\\\\\n\"}"
            })
    void aCharacterJsonDoesNotAllowIsRefused(final String sent) {
        assertThatThrownBy(() -> StrictJson.parse(sent.getBytes(StandardCharsets.UTF_8)))
                .as("a raw control character or another whitespace")
                .isInstanceOf(JsonException.class);
    }

    @Test
    void bytesThatAreNoUtf8AreRefusedAndNeverReplaced() {
        final byte[] sent = {'{', '"', 'a', '"', ':', '"', (byte) 0xC3, '"', '}'};

        assertThatThrownBy(() -> StrictJson.parse(sent)).isInstanceOf(JsonException.class);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "{\"s3cret\":1,\"s3cret\":2}",
                "{\"a\":\"\\us3cret\"}",
                "{\"a\":\"\\s3cret\"}",
                "{\"a\":s3cret}",
                "{\"a\":3e999}"
            })
    void aRefusalQuotesNothingOfTheDocument(final String sent) {
        assertThatThrownBy(() -> StrictJson.parse(sent.getBytes(StandardCharsets.UTF_8)))
                .as("a document may hold a secret, and a message ends in a log")
                .isInstanceOf(JsonException.class)
                .hasNoCause()
                .message()
                .matches("The document is no JSON( at offset [0-9]+)?");
    }

    @Test
    void whatJsonAllowsIsReadAsBefore() {
        final String sent = " {\t\"a\\\"\\\\\" :\r\n\"ü \uD83D\uDE00 \\n\"} ";

        assertThat(StrictJson.parse(sent.getBytes(StandardCharsets.UTF_8)))
                .as("escapes, umlauts and a pair of surrogates")
                .isEqualTo(Map.of("a\"\\", "ü \uD83D\uDE00 \n"));
    }
}
