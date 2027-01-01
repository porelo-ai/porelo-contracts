package org.fuin.porelo.contracts.planner;

import static org.assertj.core.api.Assertions.assertThat;

import org.fuin.porelo.contracts.base.Json;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** A story's pre-analysis, as it is asked for and shown. */
class PreAnalysisFormsTest {

    /** Harm: the story is dropped on the way, and the assistant starts for none or unchecked. */
    @ParameterizedTest
    @ValueSource(
            strings = {
                "{\"words\":\"w\"}",
                "{\"words\":\"w\",\"story\":\"web-1\",\"seen\":{\"web-1\":\"v\"}}"
            })
    void anAssistantIsAskedForTheStoryThatWasSent(final String json) {
        final AssistantRequest asked = AssistantRequest.read(Json.parseExact(json)).orThrow();

        assertThat(Json.write(asked.toDocument())).as("as it was asked").isEqualTo(json);
        assertThat(asked.story() != null).as("for a story").isEqualTo(json.contains("story"));
    }

    /** Harm: the terminal of a story's assistant is not found, or another state is taken for it. */
    @Test
    void aStoryNamesItsStartAndAStateSaysThatItIsThePreAnalysis() {
        final String story =
                "{\"version\":\"v\",\"id\":\"web-1\",\"sortKey\":\"1\",\"shortName\":\"1\",\"title\":\"t\","
                        + "\"state\":\"s\",\"closedAt\":null,\"priority\":\"High\",\"leastPriority\":null,"
                        + "\"size\":null,\"labels\":[],\"link\":null,\"issues\":[],\"warnings\":[]%s}";
        final String start =
                ",\"preAnalysis\":{\"offer\":\"6f1e2d3c-0000-4000-8000-000000000001\","
                        + "\"key\":\"6f1e2d3c-0000-4000-8000-000000000001\",\"state\":\"started\","
                        + "\"container\":\"c\",\"machine\":\"m\"}";
        final Story told = Story.read(Json.parseExact(story.formatted(start))).orThrow();

        assertThat(told.preAnalysis()).as("its start").isNotNull();
        assertThat(told.preAnalysis().container()).as("its task").isEqualTo("c");
        assertThat(Json.write(told.toDocument())).as("written").isEqualTo(story.formatted(start));
        assertThat(Story.read(Json.parseExact(story.formatted(""))).orThrow().preAnalysis())
                .as("no pre-analysis")
                .isNull();
        assertThat(state(",\"preAnalysis\":true").preAnalysis()).as("marked").isTrue();
        assertThat(state(",\"preAnalysis\":false").preAnalysis()).as("marked as none").isFalse();
        assertThat(state("").preAnalysis()).as("not marked").isNull();
    }

    private static State state(final String more) {
        return State.read(
                        Json.parseExact(
                                "{\"name\":\"s\",\"kind\":\"WORKING\",\"measured\":false%s}"
                                        .formatted(more)))
                .orThrow();
    }
}
