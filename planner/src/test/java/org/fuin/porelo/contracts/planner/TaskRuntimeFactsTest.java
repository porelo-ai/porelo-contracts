package org.fuin.porelo.contracts.planner;

import static org.assertj.core.api.Assertions.assertThat;

import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.base.WireRecord;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Harm: what a plan's task lacks is lost on its way to the person, who takes it as protected. */
class TaskRuntimeFactsTest {

    private static final String WORK_TASK =
            "{\"task\":\"a\",\"containerId\":\"c\",\"machine\":null,\"repository\":\"web\",\"issues\":[],"
                    + "\"state\":\"s\",\"done\":\"d\",\"mode\":\"AGENT\",\"agent\":\"g\",\"model\":\"m\","
                    + "\"effort\":null,\"role\":{ROLE},\"readLanded\":[],\"since\":\"2026-05-04T09:00:00Z\","
                    + "\"atWork\":true,\"ended\":null";

    private static final String ROLE =
            "{\"name\":\"builder\",\"endKind\":\"PUSHES_WORK\",\"workspace\":\"own\",\"readLanded\":false,"
                    + "\"projectServices\":false,\"rights\":[]}";

    private static final String PROJECT_TASK =
            "{\"key\":\"k\",\"task\":\"a\",\"issues\":[],\"role\":\"r\",\"state\":\"s\","
                    + "\"since\":\"2026-05-04T09:00:00Z\",\"atWork\":true";

    private static final String AGENT =
            "{\"name\":\"n\",\"kind\":\"LANE\",\"repositories\":[],\"wholeProject\":false,\"role\":\"r\","
                    + "\"model\":\"m\",\"live\":\"WAITING\",\"results\":0,\"resultRevision\":0,"
                    + "\"refused\":[]";

    private static final String DEPUTY = "{\"since\":\"2026-05-04T09:00:00Z\"";

    private static final String PLACEMENT =
            "{\"group\":\"web#1\",\"issue\":\"web#1\",\"lane\":\"Web\",\"kind\":\"GROUP\",\"order\":1,"
                    + "\"reason\":{\"code\":\"AT_WORK\",\"text\":\"t\"}";

    @ParameterizedTest
    @ValueSource(
            strings = {
                "",
                ",\"weaker\":true,\"runtime\":\"later\",\"lacks\":[\"gate\",\"moat\"]",
                ",\"weaker\":false,\"runtime\":\"gvisor\",\"lacks\":[]"
            })
    void everyTaskOfAPlanKeepsWhatItSaysAndAddsNothing(final String facts) {
        keeps(
                PlanWorkTask.read(parsed(WORK_TASK.replace("{ROLE}", ROLE) + facts)).orThrow(),
                facts);
        keeps(ProjectWorkTask.read(parsed(PROJECT_TASK + facts)).orThrow(), facts);
        keeps(AnalysisAgent.read(parsed(AGENT + facts)).orThrow(), facts);
        keeps(PlanDeputyRun.read(parsed(DEPUTY + facts)).orThrow(), facts);
        final String tasks = ",\"tasks\":[{\"task\":\"a\"" + facts + "}]";
        keeps(PlanPlacement.read(parsed(PLACEMENT + tasks)).orThrow(), tasks);
    }

    private static Object parsed(final String open) {
        return Json.parseExact(open + "}");
    }

    private static void keeps(final WireRecord read, final String facts) {
        assertThat(Json.write(read.toDocument()))
                .as("%s ends with what was sent", read)
                .endsWith(facts + "}")
                .matches(text -> text.contains("weaker") == facts.contains("weaker"), "none added");
    }
}
