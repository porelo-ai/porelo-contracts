package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One item that asks the person: an issue, with `issue`, `story` and `reason`, or an analysis, with
 * `analysis` alone. Exactly one of the two stands, and `since` always.
 *
 * @param issue The issue that asks; absent for an analysis.
 * @param story The issue's story, present exactly with `issue`.
 * @param reason The reason the board gives the issue, the values of an issue's `attention`; present
 *     exactly with `issue`.
 * @param analysis The analysis that asks; absent for an issue.
 * @param since For an issue when the last task that worked it ended, else when its run started; for
 *     an analysis when it came to the standing it asks with.
 */
public record ProjectWorkNeed(
        @Nullable String issue,
        @Nullable String story,
        @Nullable String reason,
        @Nullable AnalysisNeed analysis,
        String since)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProjectWorkNeed> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.optional("issue", Shapes.TEXT);
                        final String story = members_.optional("story", Shapes.TEXT);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final AnalysisNeed analysis =
                                members_.optional("analysis", AnalysisNeed.SHAPE);
                        final String since = members_.required("since", Shapes.TEXT);
                        if (!members_.sound() || since == null) {
                            return null;
                        }
                        return new ProjectWorkNeed(issue, story, reason, analysis, since);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProjectWorkNeed {
        Objects.requireNonNull(since, "since");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProjectWorkNeed> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.issue != null) {
            document.put("issue", this.issue);
        }
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.analysis != null) {
            document.put("analysis", this.analysis.toDocument());
        }
        document.put("since", this.since);
        return document;
    }

    /**
     * Starts a builder with nothing set.
     *
     * @return The builder.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Starts a builder with this record's members.
     *
     * @return The builder.
     */
    public Builder toBuilder() {
        return new Builder()
                .issue(this.issue)
                .story(this.story)
                .reason(this.reason)
                .analysis(this.analysis)
                .since(this.since);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProjectWorkNeed[issue, story, reason, analysis, since]";
    }

    /** The words {@code reason} has today; a reader passes over one it does not know. */
    public static final class ReasonWords {
        /** BLOCKING_FINDINGS. */
        public static final String BLOCKING_FINDINGS = "BLOCKING_FINDINGS";

        /** ROUND_LIMIT. */
        public static final String ROUND_LIMIT = "ROUND_LIMIT";

        /** UNPUSHED. */
        public static final String UNPUSHED = "UNPUSHED";

        /** NOTHING_PUSHED. */
        public static final String NOTHING_PUSHED = "NOTHING_PUSHED";

        /** FAILED. */
        public static final String FAILED = "FAILED";

        /** BLOCKED. */
        public static final String BLOCKED = "BLOCKED";

        /** STOPPED. */
        public static final String STOPPED = "STOPPED";

        /** INVALID_FINDINGS. */
        public static final String INVALID_FINDINGS = "INVALID_FINDINGS";

        /** SAVE_REFUSED. */
        public static final String SAVE_REFUSED = "SAVE_REFUSED";

        /** NEXT_STEP_UNAVAILABLE. */
        public static final String NEXT_STEP_UNAVAILABLE = "NEXT_STEP_UNAVAILABLE";

        /** PLACE_CHANGED. */
        public static final String PLACE_CHANGED = "PLACE_CHANGED";

        /** REJECTED_WITHOUT_POINTS. */
        public static final String REJECTED_WITHOUT_POINTS = "REJECTED_WITHOUT_POINTS";

        /** REVIEW_ROUNDS_USED. */
        public static final String REVIEW_ROUNDS_USED = "REVIEW_ROUNDS_USED";

        /** PLACE_UNREADABLE. */
        public static final String PLACE_UNREADABLE = "PLACE_UNREADABLE";

        /** START_REFUSED. */
        public static final String START_REFUSED = "START_REFUSED";

        /** STOP_HELD. */
        public static final String STOP_HELD = "STOP_HELD";

        /** NO_CERTIFIED_KEY. */
        public static final String NO_CERTIFIED_KEY = "NO_CERTIFIED_KEY";

        /** NOT_RELEASED. */
        public static final String NOT_RELEASED = "NOT_RELEASED";

        /** RESULT_WAITS. */
        public static final String RESULT_WAITS = "RESULT_WAITS";

        /** PLACE_CLOSED. */
        public static final String PLACE_CLOSED = "PLACE_CLOSED";

        /** MERGED_OTHER_HEAD. */
        public static final String MERGED_OTHER_HEAD = "MERGED_OTHER_HEAD";

        /** STOPPED_ON_REPORT. */
        public static final String STOPPED_ON_REPORT = "STOPPED_ON_REPORT";

        private ReasonWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable String story;
        private @Nullable String reason;
        private @Nullable AnalysisNeed analysis;
        private @Nullable String since;

        private Builder() {}

        /**
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets story.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder story(final @Nullable String value) {
            this.story = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets analysis.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder analysis(final @Nullable AnalysisNeed value) {
            this.analysis = value;
            return this;
        }

        /**
         * Sets since.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder since(final String value) {
            this.since = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProjectWorkNeed build() {
            return new ProjectWorkNeed(
                    this.issue,
                    this.story,
                    this.reason,
                    this.analysis,
                    Objects.requireNonNull(this.since, "since"));
        }
    }
}
