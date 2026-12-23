package org.fuin.porelo.contracts.planner;

import static org.assertj.core.api.Assertions.assertThat;

import org.fuin.porelo.contracts.base.Json;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** What an issue and a plan say of a deputy, in each form it may have. */
class DeputyFormsTest {

    private static final String WORK =
            "{\"issue\":\"web#1\",\"atWork\":false,\"needsYou\":true,\"readingStopped\":false,"
                    + "\"noRunHere\":false,\"attention\":\"STOPPED_ON_REPORT\"";

    @ParameterizedTest
    @ValueSource(
            strings = {
                "",
                ",\"answered\":{\"answer\":\"LEAVE\",\"plan\":\"p1\",\"at\":\"2026-05-04T09:41:10Z\","
                        + "\"reason\":\"r\",\"askedFor\":\"START_REFUSED\"}",
                ",\"reported\":{\"finding\":\"STALLED\",\"plan\":\"p1\",\"measured\":61,\"bound\":60,\"reason\":\"r\","
                        + "\"outcome\":\"STOPPED\"}",
                ",\"reported\":{\"finding\":\"RULE_BROKEN\",\"plan\":\"p1\",\"rule\":\"tests\",\"reason\":\"r\","
                        + "\"outcome\":\"PERSON_ASKED\"}"
            })
    void anIssuesWorkKeepsWhatTheDeputyDid(final String more) {
        final String json = WORK + more + "}";
        final IssueWork work = IssueWork.read(Json.parseExact(json)).orThrow();
        assertThat(Json.write(work.toDocument())).as("nothing added, nothing lost").isEqualTo(json);
        assertThat(work.answered() != null).as("an answer").isEqualTo(more.contains("answered"));
        assertThat(work.reported() != null).as("a report").isEqualTo(more.contains("reported"));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "",
                ",\"deputy\":{\"ran\":[],\"acts\":[]}",
                ",\"deputy\":{\"ran\":[{\"since\":\"2026-05-04T09:00:00Z\",\"until\":\"2026-05-04T10:00:00Z\"},"
                        + "{\"since\":\"2026-05-04T10:10:00Z\"}],\"acts\":[{\"at\":\"2026-05-04T09:30:00Z\","
                        + "\"issue\":\"web#1\",\"answer\":\"RETRY_START\"},{\"at\":\"2026-05-04T10:30:00Z\","
                        + "\"issue\":\"web#2\",\"finding\":\"STALLED\",\"outcome\":\"STOPPED\"}]}"
            })
    void aPlanTellsNoDeputyFromOneNotStartedAndOneThatActed(final String more) {
        final String json =
                "{\"id\":\"p1\",\"state\":\"RUNNING\",\"revision\":3,\"bounds\":{\"end\":\"2026-05-04T20:00:00Z\","
                        + "\"tokens\":5},\"held\":[],\"stories\":[],\"calibration\":{\"factor\":1,"
                        + "\"source\":\"NONE\",\"stories\":0,\"plans\":0}"
                        + more
                        + "}";
        final Plan plan = Plan.read(Json.parseExact(json)).orThrow();
        assertThat(plan.deputy() != null).as("a deputy").isEqualTo(!more.isEmpty());
        assertThat(Plan.read(plan.toDocument()).orThrow()).as("read back equal").isEqualTo(plan);
        assertThat(Json.write(plan.toDocument()))
                .as("its deputy as sent")
                .endsWith(more + "}")
                .matches(text -> text.contains("\"deputy\"") == !more.isEmpty(), "none told");
    }

    @Test
    void aStartMayPassOverATaskStoppedOnAReport() {
        final String json = "{\"issue\":\"web#1\",\"reason\":\"STOPPED_ON_REPORT\",\"run\":\"r1\"}";
        final PassOver passOver = PassOver.read(Json.parseExact(json)).orThrow();
        assertThat(Json.write(passOver.toDocument())).as("the reason as sent").isEqualTo(json);
    }

    @Test
    void aRoleMayHoldEveryRightTheDeputysAmongThem() {
        final String json =
                "{\"name\":\"Deputy\",\"endKind\":\"HANDS_BACK_RESULT\",\"workspace\":\"none\","
                        + "\"readLanded\":false,\"projectServices\":false,\"rights\":[\"push\",\"reply\","
                        + "\"openThreads\",\"resolveThreads\",\"start\",\"stop\",\"done\",\"report\","
                        + "\"reject\",\"decide\"]}";
        final TaskRole role = TaskRole.read(Json.parseExact(json)).orThrow();
        assertThat(Json.write(role.toDocument())).as("the rights as sent").isEqualTo(json);
    }
}
