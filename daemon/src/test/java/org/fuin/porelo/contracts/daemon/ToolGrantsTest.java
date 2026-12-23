package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.daemon.common.ToolAccess;
import org.fuin.porelo.contracts.daemon.common.ToolGrant;
import org.fuin.porelo.contracts.daemon.taskcertificates.OperationKind;
import org.fuin.porelo.contracts.daemon.taskcertificates.ToolOperation;
import org.fuin.porelo.contracts.daemon.taskcontrol.CanStartRequest;
import org.fuin.porelo.contracts.daemon.taskcontrol.StartRequest;
import org.junit.jupiter.api.Test;

/** What a start grants, where leaving it out and granting nothing are two things. */
class ToolGrantsTest {

    private static final String WHOLE =
            """
            {"service":"planner","tools":["getStory"],"patterns":["list.*"],"access":"read",\
            "resources":{"names":["r"],"patterns":["r.*"]},"prompts":{"names":["p"]},"sampling":true}\
            """;

    private static StartRequest start(final String json) {
        return StartRequest.read(Json.parseExact(json)).orThrow();
    }

    @Test
    void aStartThatGrantsNothingIsNotOneThatNamesNoGrant() {
        final StartRequest none = start("{\"toolGrants\":[]}");
        final StartRequest silent = start("{}");

        assertThat(none.toolGrants()).as("an empty list grants nothing").isEmpty();
        assertThat(silent.toolGrants()).as("left out takes the release").isNull();
        assertThat(none).as("read back as different").isNotEqualTo(silent);
        assertThat(Json.write(none.toDocument())).isEqualTo("{\"toolGrants\":[]}");
        assertThat(Json.write(silent.toDocument())).isEqualTo("{}");
    }

    @Test
    void aQuestionForAStartKeepsTheSameDifference() {
        for (final String json : List.of("{\"toolGrants\":[]}", "{}")) {
            final CanStartRequest asked = CanStartRequest.read(Json.parseExact(json)).orThrow();
            assertThat(asked.toolGrants() == null).as("left out").isEqualTo(json.equals("{}"));
            assertThat(Json.write(asked.toDocument())).as("as it was asked").isEqualTo(json);
        }
    }

    @Test
    void aGrantIsReadAndWrittenWithEveryMemberAndWithItsServiceAlone() {
        for (final String json : List.of(WHOLE, "{\"service\":\"planner\"}")) {
            final ToolGrant grant = ToolGrant.read(Json.parseExact(json)).orThrow();
            assertThat(Json.write(grant.toDocument()))
                    .as("nothing added, nothing lost")
                    .isEqualTo(json);
        }
        assertThat(ToolGrant.read(Json.parseExact(WHOLE)).orThrow().access())
                .isEqualTo(ToolAccess.READ);
    }

    @Test
    void anOperationIsReadAndWrittenWithEveryMemberAndWithItsKindAlone() {
        for (final String json :
                List.of(
                        "{\"name\":\"getStory\",\"kind\":\"tool\",\"access\":\"read\"}",
                        "{\"kind\":\"sampling\"}")) {
            final ToolOperation operation = ToolOperation.read(Json.parseExact(json)).orThrow();
            assertThat(Json.write(operation.toDocument())).as("as it was asked").isEqualTo(json);
        }
        assertThat(ToolOperation.read(Json.parseExact("{\"kind\":\"sampling\"}")).orThrow().kind())
                .isEqualTo(OperationKind.SAMPLING);
    }
}
