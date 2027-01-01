package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.daemon.taskcontrol.CanStartRequest;
import org.junit.jupiter.api.Test;

/**
 * The question about a start without an agent. Harm: the member is dropped on the way, and the
 * question is answered for another start than the one meant.
 */
class CanStartNoAgentTest {

    @Test
    void aQuestionForAStartWithoutAnAgentKeepsSayingSo() {
        for (final String json : List.of("{\"noAgent\":true}", "{\"noAgent\":false}", "{}")) {
            final CanStartRequest asked = CanStartRequest.read(Json.parseExact(json)).orThrow();
            assertThat(Json.write(asked.toDocument())).as("as it was asked").isEqualTo(json);
        }
        assertThat(CanStartRequest.read(Json.parseExact("{\"noAgent\":true}")).orThrow().noAgent())
                .as("without an agent")
                .isTrue();
    }
}
