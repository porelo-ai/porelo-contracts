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
 * One breach of the stories' rules. IssueInNoStory - an issue that is not closed stands in a state
 * past the workflow's first and in no story, directly or under a parent. StoryPriorityBelowIssue -
 * a story's priority is below the highest priority of its open issues, its sub-issues included; an
 * issue without a priority is not ranked. IssueFinishedOverOpenBlocker - an issue stands in the
 * workflow's first closed state while an issue it waits on, on the board or outside it, is open; an
 * issue closed as not planned waits on nothing. IssueClosedOverOpenSubIssue - an issue is closed
 * while a sub-issue of its own is open. StoryFinishedOverOpenIssue - a story stands in the
 * workflow's first closed state while one of its issues, its sub-issues included, is neither closed
 * nor in review; a story whose issues are not all known is not judged.
 *
 * @param item The story's or the issue's id.
 * @param rule The member rule.
 * @param words The breach in the planner's fixed words, naming items only by their ids.
 */
public record RuleBreach(String item, String rule, String words) implements WireRecord {

    /** How it is read. */
    public static final Shape<RuleBreach> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String item = members_.required("item", Shapes.TEXT);
                        final String rule = members_.required("rule", Shapes.TEXT);
                        final String words = members_.required("words", Shapes.TEXT);
                        if (!members_.sound() || item == null || rule == null || words == null) {
                            return null;
                        }
                        return new RuleBreach(item, rule, words);
                    });

    /** Refuses a missing member and copies the lists. */
    public RuleBreach {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(rule, "rule");
        Objects.requireNonNull(words, "words");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RuleBreach> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("item", this.item);
        document.put("rule", this.rule);
        document.put("words", this.words);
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
        return new Builder().item(this.item).rule(this.rule).words(this.words);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RuleBreach[item, rule, words]";
    }

    /** The words {@code rule} has today; a reader passes over one it does not know. */
    public static final class RuleWords {
        /** IssueInNoStory. */
        public static final String ISSUE_IN_NO_STORY = "IssueInNoStory";

        /** StoryPriorityBelowIssue. */
        public static final String STORY_PRIORITY_BELOW_ISSUE = "StoryPriorityBelowIssue";

        /** IssueFinishedOverOpenBlocker. */
        public static final String ISSUE_FINISHED_OVER_OPEN_BLOCKER =
                "IssueFinishedOverOpenBlocker";

        /** IssueClosedOverOpenSubIssue. */
        public static final String ISSUE_CLOSED_OVER_OPEN_SUB_ISSUE = "IssueClosedOverOpenSubIssue";

        /** StoryFinishedOverOpenIssue. */
        public static final String STORY_FINISHED_OVER_OPEN_ISSUE = "StoryFinishedOverOpenIssue";

        private RuleWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String item;
        private @Nullable String rule;
        private @Nullable String words;

        private Builder() {}

        /**
         * Sets item.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder item(final String value) {
            this.item = value;
            return this;
        }

        /**
         * Sets rule.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder rule(final String value) {
            this.rule = value;
            return this;
        }

        /**
         * Sets words.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder words(final String value) {
            this.words = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RuleBreach build() {
            return new RuleBreach(
                    Objects.requireNonNull(this.item, "item"),
                    Objects.requireNonNull(this.rule, "rule"),
                    Objects.requireNonNull(this.words, "words"));
        }
    }
}
