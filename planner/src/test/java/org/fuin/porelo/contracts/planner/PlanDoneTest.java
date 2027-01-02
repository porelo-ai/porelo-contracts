package org.fuin.porelo.contracts.planner;

import static org.assertj.core.api.Assertions.assertThat;

import org.fuin.porelo.contracts.base.Json;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** What a running plan says of its work that is done. */
class PlanDoneTest {

    @ParameterizedTest
    @ValueSource(
            strings = {
                "",
                ",\"shortName\":\"web#1\",\"title\":\"t\",\"size\":\"S\",\"link\":\"https://forge.example/1\""
            })
    void aRunningPlanKeepsItsDoneWorkApartFromItsPlacements(final String more) {
        final String done =
                "{\"group\":\"web#9:web#1\",\"issue\":\"web#1\""
                        + more
                        + ",\"lane\":\"Web\",\"start\":\"2026-05-04T09:00:00Z\","
                        + "\"end\":\"2026-05-04T09:30:00Z\"}";
        final String json =
                "{\"id\":\"p1\",\"state\":\"RUNNING\",\"revision\":3,\"bounds\":{\"end\":\"2026-05-04T20:00:00Z\","
                        + "\"tokens\":5},\"held\":[],\"stories\":[],\"placements\":[],\"done\":["
                        + done
                        + "],\"agents\":[\"Web\",\"Planner\"],\"calibration\":{\"factor\":1,\"source\":\"NONE\",\"stories\":0,\"plans\":0}}";
        final Plan plan = Plan.read(Json.parseExact(json)).orThrow();
        assertThat(plan.placements()).as("nothing done counts as open work").isEmpty();
        assertThat(plan.agents()).as("in the order of the rules").containsExactly("Web", "Planner");
        assertThat(Json.write(plan.toDocument()))
                .as("the done work as sent")
                .contains("\"done\":[" + done + "]");
    }
}
