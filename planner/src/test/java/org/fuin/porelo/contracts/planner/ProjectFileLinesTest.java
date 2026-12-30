package org.fuin.porelo.contracts.planner;

import static org.assertj.core.api.Assertions.assertThat;

import org.fuin.porelo.contracts.base.Json;
import org.junit.jupiter.api.Test;

/** What the person is told when the project's file does not release the assistant's tools. */
class ProjectFileLinesTest {

    /** Harm: the window says that the start is refused, but not which lines to add. */
    @Test
    void aRefusedStartKeepsTheLinesTheProjectFileLacksWithTheirIndents() {
        final String json =
                "{\"type\":\"urn:porelo-planner:ProjectFileLacks\",\"title\":\"ProjectFileLacks\","
                        + "\"status\":400,\"detail\":\"d\",\"parameters\":{\"project\":\"shop\","
                        + "\"projectFileLines\":[\"tools:\",\"    planner:\",\"        access: read\"]}}";

        assertThat(Json.write(PlanProblem.read(Json.parseExact(json)).orThrow().toDocument()))
                .as("written as read")
                .isEqualTo(json);
    }
}
