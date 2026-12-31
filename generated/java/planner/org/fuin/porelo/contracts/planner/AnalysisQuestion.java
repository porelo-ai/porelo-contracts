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
 * One question of an agent to the person. Once answered, it is written as a decision into each
 * issue it names at the acceptance, whether it carries a finding or not.
 *
 * @param key The question's key, which an answer names. It stands for the question as it reads: one
 *     a newer result changed has another key, so an answer holds only for the question it was given
 *     to; one that stayed as it was keeps its key.
 * @param agent The member agent.
 * @param task An agent's Porelo task, absent before its start: its machine, its project on Porelo
 *     and its name, which together open its terminal.
 * @param text The member text.
 * @param example The member example.
 * @param issues The member issues.
 * @param finding The id of the blocking SCOPE finding of the same agent's result the question
 *     carries: a part of an issue's proposed plan that neither the order nor an approved design the
 *     story names. The analysis is not accepted while the question is open, and the person's answer
 *     settles the finding. Absent for a question that carries none.
 * @param choices The choices offered; empty for a question for a fact, whose answer is the person's
 *     words alone.
 * @param standing The member standing.
 * @param answer The person's answer to one question, a choice it offers, the person's own words, or
 *     both.
 */
public record AnalysisQuestion(
        String key,
        String agent,
        @Nullable AnalysisTask task,
        String text,
        String example,
        List<String> issues,
        @Nullable String finding,
        List<AnalysisChoice> choices,
        String standing,
        @Nullable AnalysisQuestionAnswer answer)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisQuestion> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final AnalysisTask task = members_.optional("task", AnalysisTask.SHAPE);
                        final String text = members_.required("text", Shapes.TEXT);
                        final String example = members_.required("example", Shapes.TEXT);
                        final List<String> issues =
                                members_.required("issues", Shapes.list(Shapes.TEXT));
                        final String finding = members_.optional("finding", Shapes.TEXT);
                        final List<AnalysisChoice> choices =
                                members_.required("choices", Shapes.list(AnalysisChoice.SHAPE));
                        final String standing = members_.required("standing", Shapes.TEXT);
                        final AnalysisQuestionAnswer answer =
                                members_.optional("answer", AnalysisQuestionAnswer.SHAPE);
                        if (!members_.sound()
                                || key == null
                                || agent == null
                                || text == null
                                || example == null
                                || issues == null
                                || choices == null
                                || standing == null) {
                            return null;
                        }
                        return new AnalysisQuestion(
                                key, agent, task, text, example, issues, finding, choices, standing,
                                answer);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisQuestion {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(example, "example");
        issues = List.copyOf(issues);
        choices = List.copyOf(choices);
        Objects.requireNonNull(standing, "standing");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisQuestion> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        document.put("agent", this.agent);
        if (this.task != null) {
            document.put("task", this.task.toDocument());
        }
        document.put("text", this.text);
        document.put("example", this.example);
        document.put("issues", this.issues);
        if (this.finding != null) {
            document.put("finding", this.finding);
        }
        document.put("choices", Shapes.each(this.choices, each1 -> each1.toDocument()));
        document.put("standing", this.standing);
        if (this.answer != null) {
            document.put("answer", this.answer.toDocument());
        }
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
                .key(this.key)
                .agent(this.agent)
                .task(this.task)
                .text(this.text)
                .example(this.example)
                .issues(this.issues)
                .finding(this.finding)
                .choices(this.choices)
                .standing(this.standing)
                .answer(this.answer);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisQuestion[key, agent, task, text, example, issues, finding, choices,"
                   + " standing, answer]";
    }

    /** The words {@code standing} has today; a reader passes over one it does not know. */
    public static final class StandingWords {
        /** OPEN. */
        public static final String OPEN = "OPEN";

        /** IN_DISCUSSION. */
        public static final String IN_DISCUSSION = "IN_DISCUSSION";

        /** ANSWERED. */
        public static final String ANSWERED = "ANSWERED";

        private StandingWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable String agent;
        private @Nullable AnalysisTask task;
        private @Nullable String text;
        private @Nullable String example;
        private @Nullable List<String> issues;
        private @Nullable String finding;
        private @Nullable List<AnalysisChoice> choices;
        private @Nullable String standing;
        private @Nullable AnalysisQuestionAnswer answer;

        private Builder() {}

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
            return this;
        }

        /**
         * Sets agent.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agent(final String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable AnalysisTask value) {
            this.task = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets example.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder example(final String value) {
            this.example = value;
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
         * Sets finding.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder finding(final @Nullable String value) {
            this.finding = value;
            return this;
        }

        /**
         * Sets choices.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder choices(final List<AnalysisChoice> value) {
            this.choices = value;
            return this;
        }

        /**
         * Sets standing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder standing(final String value) {
            this.standing = value;
            return this;
        }

        /**
         * Sets answer.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder answer(final @Nullable AnalysisQuestionAnswer value) {
            this.answer = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisQuestion build() {
            return new AnalysisQuestion(
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.agent, "agent"),
                    this.task,
                    Objects.requireNonNull(this.text, "text"),
                    Objects.requireNonNull(this.example, "example"),
                    Objects.requireNonNull(this.issues, "issues"),
                    this.finding,
                    Objects.requireNonNull(this.choices, "choices"),
                    Objects.requireNonNull(this.standing, "standing"),
                    this.answer);
        }
    }
}
