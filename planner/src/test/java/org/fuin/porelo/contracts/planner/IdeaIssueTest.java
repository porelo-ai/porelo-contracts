package org.fuin.porelo.contracts.planner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Fault;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.base.UnreadableException;
import org.junit.jupiter.api.Test;

class IdeaIssueTest {

    private static final String TWO_FAULTS =
            "{\"repository\":\"app\",\"mustBeTrue\":7,\"worker\":\"Agent\",\"token\":\"s3cret\"}";

    @Test
    void aDraftHoldsWhatCouldBeReadBesideEveryFault() {
        final DraftReading<IdeaIssue.Draft> reading =
                IdeaIssue.readDraft(Json.parseExact(TWO_FAULTS));

        assertThat(reading.draft().repository()).as("the readable member").isEqualTo("app");
        assertThat(reading.faults())
                .as("a missing and a wrongly typed member, told together")
                .containsExactlyInAnyOrder(
                        new Fault("title", Fault.Kind.MISSING),
                        new Fault("mustBeTrue", Fault.Kind.WRONG_TYPE));
        assertThat(reading.unknown()).as("the unknown member, by its object").containsExactly("");
        assertThat(reading + " " + reading.draft())
                .as("nothing that was sent")
                .doesNotContain("s3cret", "app", "token");
    }

    @Test
    void aRecordAskedForWithFaultsThrowsAndNamesPlacesAlone() {
        assertThatThrownBy(() -> IdeaIssue.read(Json.parseExact(TWO_FAULTS)).orThrow())
                .isInstanceOf(UnreadableException.class)
                .hasMessageContaining("title")
                .hasMessageNotContaining("s3cret");
    }

    @Test
    void aRecordWritesWhatItRead() {
        final String sent =
                "{\"repository\":\"app\",\"title\":\"One\",\"mustBeTrue\":\"It is.\","
                        + "\"worker\":\"Manual\"}";

        assertThat(IdeaIssue.read(Json.parseExact(sent)).orThrow().toJson())
                .as("members in the contract's order, none that was left out")
                .isEqualTo(sent);
    }
}
