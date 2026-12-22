package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One breach of a stories' rule, with the story it concerns and the issues it names.
 *
 * @param rule The member rule.
 * @param story The story the breach concerns, or null for a breach of an issue's own.
 * @param issues The member issues.
 * @param words The member words.
 */
public record Breach(String rule, @Nullable String story, List<String> issues, String words)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Breach> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String rule = members_.required("rule", Shapes.TEXT);
                        final String story = members_.nullable("story", Shapes.TEXT);
                        final List<String> issues =
                                members_.required("issues", Shapes.list(Shapes.TEXT));
                        final String words = members_.required("words", Shapes.TEXT);
                        if (!members_.sound() || rule == null || issues == null || words == null) {
                            return null;
                        }
                        return new Breach(rule, story, issues, words);
                    });

    /** Refuses a missing member and copies the lists. */
    public Breach {
        Objects.requireNonNull(rule, "rule");
        issues = List.copyOf(issues);
        Objects.requireNonNull(words, "words");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Breach> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("rule", this.rule);
        document.put("story", this.story);
        document.put("issues", this.issues);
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
        return new Builder()
                .rule(this.rule)
                .story(this.story)
                .issues(this.issues)
                .words(this.words);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Breach[rule, story, issues, words]";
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
        private @Nullable String rule;
        private @Nullable String story;
        private @Nullable List<String> issues;
        private @Nullable String words;

        private Builder() {}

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
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<String> value) {
            this.issues = value;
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
        public Breach build() {
            return new Breach(
                    Objects.requireNonNull(this.rule, "rule"),
                    this.story,
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.words, "words"));
        }
    }
}
