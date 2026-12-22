package org.fuin.porelo.contracts.base;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** What the shapes take for a value, and what a record keeps of one it was given. */
class ShapesTest {

    @ParameterizedTest
    @ValueSource(strings = {"1.5", "1.0000000000000000001", "4503599627370496.5", "1e-400"})
    void aFractionIsNoWholeNumberEvenWhereADoubleLosesIt(final String sent) {
        final Findings findings = new Findings();

        Shapes.WHOLE.read(java.util.Objects.requireNonNull(Json.parseExact(sent)), "n", findings);

        assertThat(findings.faultySince(new int[3]))
                .as("a port or a size cut off is another one")
                .isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"7", "7.0", "70e-1", "9223372036854775807"})
    void aWholeNumberIsReadHoweverItIsWritten(final String sent) {
        final Findings findings = new Findings();

        Shapes.WHOLE.read(java.util.Objects.requireNonNull(Json.parseExact(sent)), "n", findings);

        assertThat(findings.faultySince(new int[3])).as("nothing is lost of it").isFalse();
    }

    @Test
    void aCopyKeepsNoListOrMapOfTheGiver() {
        final List<Object> inner = new ArrayList<>(List.of(1L));
        final Map<String, Object> given =
                new HashMap<>(Map.of("a", new HashMap<>(Map.of("b", inner))));

        final Map<String, Object> copy = Shapes.copy(given);
        inner.add(2L);

        assertThat(copy)
                .as("a record does not change once made")
                .isEqualTo(Map.of("a", Map.of("b", List.of(1L))));
        assertThatThrownBy(() -> ((Map<?, ?>) copy.get("a")).clear())
                .as("nor through what it hands out")
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void aNumberJsonHasNoWordForIsNeverWritten(final double number) {
        assertThatThrownBy(() -> Json.write(Map.of("a", number)))
                .as("no reader takes it, so the writer says so")
                .isInstanceOf(JsonException.class);
    }
}
