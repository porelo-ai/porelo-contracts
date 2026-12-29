package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;

import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.daemon.gate.ReviewAnswer;
import org.junit.jupiter.api.Test;

/** What a review was read against, for a review of a single page. */
class ReviewBaseTest {

    /** Harm: a review that does not say its base is shown as one of the whole history. */
    @Test
    void aReviewWithoutItsBaseIsRefused() {
        assertThat(ReviewAnswer.read(Json.parse(review(""))).faults())
                .singleElement()
                .satisfies(fault -> assertThat(fault.toString()).contains("base"));
    }

    @Test
    void theBaseAndItsBranchAreReadAndWritten() {
        final ReviewAnswer answer =
                ReviewAnswer.read(Json.parse(review(",\"base\":\"4d2c\",\"baseBranch\":\"main\"")))
                        .orThrow();

        assertThat(answer.base()).as("the commit").isEqualTo("4d2c");
        assertThat(answer.baseBranch()).as("its branch").isEqualTo("main");
        assertThat(ReviewAnswer.read(answer.toDocument()).orThrow())
                .as("written back")
                .isEqualTo(answer);
    }

    /** Harm: a base without a known branch is shown as read from one. */
    @Test
    void theWholeHistoryNamesNoBranch() {
        final ReviewAnswer answer =
                ReviewAnswer.read(Json.parse(review(",\"base\":\"\""))).orThrow();

        assertThat(answer.base()).as("the whole history").isEmpty();
        assertThat(answer.baseBranch()).as("absent, not empty").isNull();
        assertThat(answer.toDocument()).as("not written").doesNotContainKey("baseBranch");
    }

    private static String review(final String more) {
        return "{\"diff\":\"\",\"log\":\"\",\"files\":[]" + more + "}";
    }
}
