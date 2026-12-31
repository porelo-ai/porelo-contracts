package org.fuin.porelo.contracts.planner;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.fuin.porelo.contracts.base.Json;
import org.junit.jupiter.api.Test;

/** What an analysis's start, its state and its acceptance say on the wire. */
class AnalysisFormsTest {

    private static final String PROPOSAL =
            "{\"modes\":[\"ATTENDED\"],\"repositories\":[],\"coordinator\":\"START\",\"revision\":\"r1\","
                    + "\"comment\":\"\",\"readingRounds\":2,\"issueReadingRounds\":[],\"held\":[],"
                    + "\"manual\":[],\"noModel\":[],\"releaseRepositories\":[],\"wholeProject\":true%s}";
    private static final String ORDER =
            "{\"project\":\"shop\",\"story\":\"shop#1\",\"to\":\"In analysis\",\"mode\":\"ATTENDED\",\"seen\":{}%s}";
    private static final String ANALYSIS =
            "{\"analysis\":\"a1\",\"stories\":[\"shop#1\"],\"chat\":\"analysis-a1\",\"revision\":1,"
                    + "\"state\":\"RUNNING\",\"bound\":1,\"usage\":0,\"release\":{"
                    + "\"stock\":\"planner/analysis/a1\",\"tasksWanted\":1,\"releaseRepositories\":[],"
                    + "\"wholeProject\":true,\"until\":\"2026-05-04T20:00:00Z\"},\"agents\":[],"
                    + "\"points\":[],\"questions\":[],\"between\":[],\"changes\":[],\"waiting\":[],"
                    + "\"endable\":true,\"changed\":[],\"notAnalyzed\":[]%s}";

    /** Harm: the work runs on an agent, a model or an effort the person was not shown. */
    @Test
    void aProposalNamesTheAnalysisItsStartMakes() {
        final String analysis =
                ",\"analysis\":{\"agents\":[{\"name\":\"web\",\"kind\":\"LANE\",\"repositories\":[\"web\"],"
                        + "\"wholeProject\":false,\"agent\":\"a\",\"model\":\"m\",\"effort\":\"high\","
                        + "\"offered\":[{\"agent\":\"a\",\"model\":\"m\"}]}],\"hours\":2,"
                        + "\"tokensPerIssue\":40000000}";

        assertKept(PROPOSAL, analysis, json -> StoryWorkProposal.read(json).orThrow().toDocument());
        assertAbsent(
                PROPOSAL, "analysis", json -> StoryWorkProposal.read(json).orThrow().toDocument());
    }

    /** Harm: the person's choice is lost, and the analysis runs with other bounds. */
    @Test
    void anOrderCarriesThePersonsChoicesBack() {
        final String analysis =
                ",\"analysis\":{\"agents\":[{\"name\":\"web\",\"agent\":\"a\",\"model\":\"m\"},"
                        + "{\"name\":\"api\",\"agent\":\"a\",\"model\":\"m\",\"effort\":\"high\"}],"
                        + "\"hours\":3,\"tokensPerIssue\":5}";

        assertKept(ORDER, analysis, json -> StoryWorkRequest.read(json).orThrow().toDocument());
        assertAbsent(ORDER, "analysis", json -> StoryWorkRequest.read(json).orThrow().toDocument());
    }

    /** Harm: the window opens no analysis, or another one, after the start. */
    @Test
    void theAnswerToAStartNamesTheAnalysisMade() {
        final String order = "{\"revision\":\"r1\",\"tasks\":[],\"starts\":[]%s}";

        assertKept(
                order,
                ",\"analysis\":\"a1\"",
                json -> StoryWorkOrder.read(json).orThrow().toDocument());
        assertAbsent(order, "analysis", json -> StoryWorkOrder.read(json).orThrow().toDocument());
    }

    /** Harm: a need of one kind is taken for the other, or the whole answer is refused. */
    @Test
    void oneListHoldsTheNeedOfAnIssueAndThatOfAnAnalysis() {
        final String json =
                "{\"runs\":[],\"needsYou\":[{\"issue\":\"web#1\",\"story\":\"shop#1\",\"reason\":\"FAILED\","
                        + "\"since\":\"s\"},{\"analysis\":{\"analysis\":\"a1\",\"stories\":[\"shop#2\"],"
                        + "\"standing\":\"READY\"},\"since\":\"s\"}]}";
        final ProjectWorkReply reply = ProjectWorkReply.read(Json.parseExact(json)).orThrow();
        final List<ProjectWorkNeed> needs = reply.needsYou();

        assertThat(needs.get(0).issue()).as("the issue").isNotNull();
        assertThat(needs.get(0).analysis()).as("no analysis").isNull();
        assertThat(needs.get(1).issue()).as("no issue").isNull();
        assertThat(needs.get(1).analysis().standing()).as("what is wanted").hasToString("READY");
        assertThat(Json.write(reply.toDocument())).as("written back").isEqualTo(json);
    }

    /** Harm: a running analysis nobody sees. */
    @Test
    void aProjectsRowNamesItsOpenAnalyses() {
        final String row = "{\"name\":\"shop\",\"state\":\"open\"%s}";
        final String analyses =
                ",\"analyses\":[{\"analysis\":\"a1\",\"stories\":[\"shop#1\"],\"standing\":\"RUNNING\","
                        + "\"tasks\":[{\"machine\":\"m\",\"project\":\"shop\",\"name\":\"t\"}],"
                        + "\"plan\":\"p1\"}]";

        assertKept(row, analyses, json -> ProjectRow.read(json).orThrow().toDocument());
        assertAbsent(row, "analyses", json -> ProjectRow.read(json).orThrow().toDocument());
    }

    @Test
    void anAnalysisSaysHowItStandsAndHowFarItsAcceptanceIs() {
        final String accepting =
                ",\"standing\":\"RUNNING\",\"accepting\":{\"steps\":[{\"step\":\"CHECK\"},{\"step\":\"SAVE\","
                        + "\"points\":12,\"issues\":7,\"newIssues\":2},{\"step\":\"MOVE\",\"issues\":7,"
                        + "\"to\":\"Analyzed\"},{\"step\":\"STOP\"}],\"at\":\"SAVE\"},"
                        + "\"movesTo\":\"Analyzed\"";

        assertKept(
                ANALYSIS.replace("\"endable\":true", "\"endable\":false"),
                accepting,
                json -> Analysis.read(json).orThrow().toDocument());
        assertAbsent(ANALYSIS, "standing", json -> Analysis.read(json).orThrow().toDocument());
        assertAbsent(ANALYSIS, "accepting", json -> Analysis.read(json).orThrow().toDocument());
        assertAbsent(ANALYSIS, "movesTo", json -> Analysis.read(json).orThrow().toDocument());
    }

    /** Harm: what a person changed in an issue is written over, and the page names nothing. */
    @Test
    void anAnalysisNamesWhatItWouldWriteOverAndWhatItLeavesOut() {
        final String json =
                ANALYSIS.formatted("")
                        .replace(
                                "\"changed\":[],\"notAnalyzed\":[]",
                                "\"changed\":[{\"key\":\"k1\",\"issue\":\"web#1\",\"part\":\"ESTIMATE\","
                                        + "\"now\":\"45\",\"writes\":\"60\"},{\"key\":\"k2\","
                                        + "\"issue\":\"web#1\",\"part\":\"SIZE\",\"writes\":\"S\"},"
                                        + "{\"key\":\"k3\",\"issue\":\"web#2\",\"part\":\"PLAN\"}],"
                                        + "\"notAnalyzed\":[\"shop#9\"]");
        final Analysis analysis = Analysis.read(Json.parseExact(json)).orThrow();

        assertThat(analysis.endable()).as("endable").isTrue();
        assertThat(analysis.changed().get(1).now()).as("no size on the board").isNull();
        assertThat(analysis.toDocument()).as("written back").isEqualTo(Json.parseExact(json));
    }

    /** Harm: a start that makes an analysis asks the person for the settings of tasks. */
    @Test
    void aWorkRuleSaysWhatItsWorkResultsIn() {
        final String rule =
                "{\"state\":\"In analysis\",\"from\":[\"Backlog\"],\"done\":\"Analyzed\",\"then\":null,"
                        + "\"blocked\":null,\"per\":\"story\",\"modes\":[],\"order\":\"\",\"models\":{}%s}";

        assertKept(
                rule,
                ",\"result\":\"ANALYSIS\"",
                json -> WorkRule.read(json).orThrow().toDocument());
        assertAbsent(rule, "result", json -> WorkRule.read(json).orThrow().toDocument());
    }

    /** Harm: points are accepted that the person was not asked about. */
    @Test
    void anAcceptanceWithoutItsPointsIsRefused() {
        assertThat(AnalysisAcceptRequest.read(Json.parseExact("{}")).faults())
                .singleElement()
                .satisfies(fault -> assertThat(fault.toString()).contains("undecided"));
        assertThat(
                        AnalysisAcceptRequest.read(Json.parseExact("{\"undecided\":[]}"))
                                .orThrow()
                                .undecided())
                .as("none undecided")
                .isEmpty();
        assertKept(
                "{%s}",
                "\"undecided\":[\"web/p1\",\"web/p2\"]",
                json -> AnalysisAcceptRequest.read(json).orThrow().toDocument());
        assertKept(
                "{\"undecided\":[]%s}",
                ",\"changed\":[\"k1\"]",
                json -> AnalysisAcceptRequest.read(json).orThrow().toDocument());
        assertAbsent(
                "{\"undecided\":[]%s}",
                "changed", json -> AnalysisAcceptRequest.read(json).orThrow().toDocument());
    }

    /** Every member of {@code more} is written back as it was sent. */
    private static void assertKept(
            final String form, final String more, final Function<Object, Object> through) {
        final Map<?, ?> added =
                (Map<?, ?>)
                        Json.parseExact(
                                "{" + (more.startsWith(",") ? more.substring(1) : more) + "}");
        final Map<?, ?> written = (Map<?, ?>) through.apply(Json.parseExact(form.formatted(more)));

        assertThat(added).isNotEmpty();
        added.forEach(
                (key, value) ->
                        assertThat(Json.write(written.get(key)))
                                .as("%s written back", key)
                                .isEqualTo(Json.write(value)));
    }

    private static void assertAbsent(
            final String form, final String key, final Function<Object, Object> through) {
        final Map<?, ?> written = (Map<?, ?>) through.apply(Json.parseExact(form.formatted("")));

        assertThat(written.containsKey(key)).as("%s is written", key).isFalse();
    }
}
