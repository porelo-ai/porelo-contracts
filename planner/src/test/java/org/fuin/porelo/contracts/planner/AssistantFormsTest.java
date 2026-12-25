package org.fuin.porelo.contracts.planner;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;
import org.fuin.porelo.contracts.base.Json;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** What a plan's assistant sends and is told. */
class AssistantFormsTest {

    private static final String PLAN =
            "{\"id\":\"p1\",\"state\":\"RUNNING\",\"revision\":3,\"bounds\":{\"end\":\"2026-05-04T20:00:00Z\","
                    + "\"tokens\":5%s},\"held\":[],\"stories\":[],\"calibration\":{\"factor\":1,"
                    + "\"source\":\"NONE\",\"stories\":0,\"plans\":0}%s}";

    /** Harm: a change reaches the planner as another one, or as several. */
    @ParameterizedTest
    @ValueSource(
            strings = {
                "\"remainingEstimate\":{\"issue\":\"web#1\",\"minutes\":30}",
                "\"planBlocker\":{\"issue\":\"web#1\",\"blockedBy\":\"web#2\"}",
                "\"subAgents\":{\"lane\":\"web\",\"count\":0}",
                "\"wip\":{\"count\":2}",
                "\"wip\":{}"
            })
    void aChangeHoldsTheOneInputThatWasSent(final String change) {
        final String json =
                "{\"change\":{" + change + "},\"reason\":\"r\",\"seen\":{\"revision\":7}}";
        final PlanInputChangeRequest request =
                PlanInputChangeRequest.read(Json.parseExact(json)).orThrow();
        final PlanInputChange read = request.change();

        assertThat(Json.write(request.toDocument())).as("written as sent").isEqualTo(json);
        assertThat(
                        Stream.of(
                                        read.remainingEstimate(),
                                        read.planBlocker(),
                                        read.subAgents(),
                                        read.wip())
                                .filter(java.util.Objects::nonNull))
                .as("one alone")
                .hasSize(1);
    }

    /** Harm: an issue that may stand is taken for one refused, and is made a second time. */
    @Test
    void aSplitTellsAnIssueThatStandsFromOneRefusedAndOneNotKnown() {
        final String json =
                "{\"issues\":[{\"issue\":\"web#5\"},{\"refusal\":{"
                        + "\"type\":\"urn:porelo-planner:TextDated\",\"title\":\"TextDated\",\"status\":422,"
                        + "\"detail\":\"d\",\"parameters\":{}}},{}]}";
        final PlanSplit split = PlanSplit.read(Json.parseExact(json)).orThrow();

        assertThat(split.revision()).as("no revision while one is not known").isNull();
        assertThat(split.issues())
                .extracting(each -> each.issue() != null, each -> each.refusal() != null)
                .as("made, refused, not known")
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(true, false),
                        org.assertj.core.groups.Tuple.tuple(false, true),
                        org.assertj.core.groups.Tuple.tuple(false, false));
        assertThat(Json.write(split.toDocument())).as("written back").isEqualTo(json);
    }

    /** Harm: a limit nobody set is shown, or one that is set is not. */
    @Test
    void aPlanTellsItsInputsInForceAndOneOfBeforeTellsNone() {
        final String used = ",\"storyUsed\":{\"web#9\":{\"issues\":1,\"minutes\":40}}";
        final String inputs =
                ",\"inputs\":{\"wip\":2,\"subAgents\":{\"web\":1},\"remainingEstimates\":{\"web#1\":{"
                        + "\"minutes\":30,\"at\":\"2026-05-04T10:00:00Z\"}},\"blockers\":{\"web#1\":[\"web#2\"]}}";
        final Plan told = Plan.read(Json.parseExact(PLAN.formatted(used, inputs))).orThrow();
        final Plan before = Plan.read(Json.parseExact(PLAN.formatted("", ""))).orThrow();

        assertThat(told.inputs()).as("in force").isNotNull();
        assertThat(told.inputs().wip()).as("the limit").isEqualTo(2L);
        assertThat(Json.write(told.toDocument()))
                .as("written back")
                .contains(used.substring(1), inputs.substring(1));
        assertThat(before.inputs()).as("nothing told").isNull();
        assertThat(before.bounds().storyUsed()).as("nothing told of the bound").isNull();
    }
}
