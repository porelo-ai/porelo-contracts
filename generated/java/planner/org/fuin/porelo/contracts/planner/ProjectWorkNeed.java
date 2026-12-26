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
 * The record ProjectWorkNeed.
 *
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param reason The reason the board gives the issue, the values of an issue's `attention`.
 * @param since When the last task that worked the issue ended, else when its run started.
 */
public record ProjectWorkNeed(String issue, String story, String reason, String since)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProjectWorkNeed> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String story = members_.required("story", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String since = members_.required("since", Shapes.TEXT);
                        if (!members_.sound()
                                || issue == null
                                || story == null
                                || reason == null
                                || since == null) {
                            return null;
                        }
                        return new ProjectWorkNeed(issue, story, reason, since);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProjectWorkNeed {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(story, "story");
        Objects.requireNonNull(reason, "reason");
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
        document.put("issue", this.issue);
        document.put("story", this.story);
        document.put("reason", this.reason);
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
                .since(this.since);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProjectWorkNeed[issue, story, reason, since]";
    }

    /** The words {@code reason} has today; a reader passes over one it does not know. */
    public static final class ReasonWords {
        /** BLOCKING_FINDINGS. */
        public static final String BLOCKING_FINDINGS = "BLOCKING_FINDINGS";

        /** ROUND_LIMIT. */
        public static final String ROUND_LIMIT = "ROUND_LIMIT";

        /** UNPUSHED. */
        public static final String UNPUSHED = "UNPUSHED";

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

        /** ANALYSIS_WAITS. */
        public static final String ANALYSIS_WAITS = "ANALYSIS_WAITS";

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
        private @Nullable String since;

        private Builder() {}

        /**
         * Sets issue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issue(final String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets story.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder story(final String value) {
            this.story = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final String value) {
            this.reason = value;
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
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.story, "story"),
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.since, "since"));
        }
    }
}
