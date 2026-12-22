package org.fuin.porelo.contracts.planner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Fault;
import org.fuin.porelo.contracts.base.Given;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.UnreadableException;
import org.junit.jupiter.api.Test;

/** What the planner sees of a request a person or an agent got wrong in places. */
class RequestDraftsTest {

    private static final String STORY =
            "{\"title\":\"t\",\"gain\":\"g\",\"test\":\"e\",\"priority\":\"High\"}";

    private static String issue(final String more) {
        return "{\"mustBeTrue\":\"m\",\"worker\":\"Agent\"" + more + "}";
    }

    private static DraftReading<Idea.Draft> idea(final String story, final String... issues) {
        return Idea.readDraft(
                Json.parseExact(
                        "{\"story\":" + story + ",\"issues\":[" + String.join(",", issues) + "]}"));
    }

    private static Reading<IssueTextRequest> text(final String more) {
        return IssueTextRequest.read(Json.parseExact("{" + more + "\"seen\":{}}"));
    }

    @Test
    void aFaultInOneIssueLeavesTheOtherIssuesRepositoryToBeChecked() {
        final DraftReading<Idea.Draft> reading =
                idea(
                        STORY,
                        issue(",\"repository\":\"app\""),
                        issue(",\"repository\":\"web\",\"title\":\"Two\""));

        assertThat(reading.faults())
                .as("the first issue's title alone")
                .containsExactly(new Fault("issues[0].title", Fault.Kind.MISSING));
        assertThat(reading.draft().issues())
                .extracting(each -> each == null ? null : each.repository())
                .as("both repositories")
                .containsExactly("app", "web");
    }

    @Test
    void aModelInsideARequestIsADraftToo() {
        final DraftReading<Idea.Draft> reading = idea("{\"title\":\"t\",\"gain\":7}");

        final IdeaStory.Draft story = reading.draft().story();
        assertThat(story).as("the story in spite of its faults").isNotNull();
        assertThat(story.title()).isEqualTo("t");
        assertThat(reading.faults())
                .as("told together, in the contract's order")
                .containsExactly(
                        new Fault("story.gain", Fault.Kind.WRONG_TYPE),
                        new Fault("story.test", Fault.Kind.MISSING),
                        new Fault("story.priority", Fault.Kind.MISSING));
    }

    @Test
    void anEntryThatCannotBeReadKeepsItsPlace() {
        final DraftReading<Idea.Draft> reading =
                idea(STORY, "7", "null", issue(",\"repository\":\"web\""));

        final List<IdeaIssue.Draft> issues = reading.draft().issues();
        assertThat(issues).as("three entries were sent").hasSize(3);
        assertThat(issues.subList(0, 2)).as("the unreadable ones").containsOnlyNulls();
        assertThat(issues.get(2)).as("the third").isNotNull();
        assertThat(reading.faults())
                .as("a fault shifted by one would be shown at another person's issue")
                .containsExactly(
                        new Fault("issues[0]", Fault.Kind.WRONG_TYPE),
                        new Fault("issues[1]", Fault.Kind.WRONG_TYPE),
                        new Fault("issues[2].title", Fault.Kind.MISSING));
    }

    @Test
    void nullForARequiredMemberIsAWrongTypeAndNoMissingOne() {
        assertThat(idea("null").faults())
                .containsExactly(new Fault("story", Fault.Kind.WRONG_TYPE));
    }

    @Test
    void aRequestWithFaultsIsNeverCarriedOut() {
        final Reading<Idea> reading = Idea.read(Json.parseExact("{\"story\":" + STORY + "}"));

        assertThatThrownBy(reading::orThrow)
                .isInstanceOf(UnreadableException.class)
                .hasMessageContaining("issues");
    }

    @Test
    void aPartLeftOutStaysAndAPartSentAsNullIsRemoved() {
        final Reading<IssueTextRequest> reading =
                text("\"title\":null,\"plan\":null,\"acceptance\":\"a\",");
        final IssueTextRequest request = reading.orThrow();

        assertThat(request.plan()).as("to be removed").isEqualTo(Given.cleared());
        assertThat(request.acceptance()).as("to be written").isEqualTo(Given.of("a"));
        assertThat(request.findings()).as("to stay as it is").isNull();
        assertThat(reading.nulls())
                .as("null is a slip for the title alone")
                .containsExactly("title");
        assertThat(request.toJson())
                .as("a part left out that came back as null would delete a person's text")
                .isEqualTo("{\"plan\":null,\"acceptance\":\"a\",\"seen\":{}}");
    }

    @Test
    void aWholeNumberMayBeWrittenWithAFractionOfZeroAlone() {
        final String bound = "{\"issues\":%s,\"minutes\":90.0}";

        assertThat(PlanStoryBound.read(Json.parseExact(bound.formatted("1"))).orThrow().minutes())
                .isEqualTo(90);
        assertThat(PlanStoryBound.read(Json.parseExact(bound.formatted("90.5"))).faults())
                .as("never rounded")
                .containsExactly(new Fault("issues", Fault.Kind.WRONG_TYPE));
    }

    @Test
    void aCellWithoutAValueRefusesNoPage() {
        final String page =
                "{\"revision\":\"r\",\"view\":\"v\",\"columns\":[],\"rows\":[[\"a\",null,1]],\"total\":1,\"next\":null}";

        assertThat(QueryAnswer.read(Json.parseExact(page)).orThrow().toJson())
                .as("the null keeps its column")
                .isEqualTo(page);
    }
}
