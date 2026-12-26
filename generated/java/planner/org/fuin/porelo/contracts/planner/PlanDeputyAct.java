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
 * One act of a plan's deputy: an answer, with `answer` alone, or a report, with `finding` and
 * `outcome`.
 *
 * @param at The member at.
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param answer A DeputyAnswer as the planner's answers name it, or one a later planner adds.
 * @param finding A ReportFinding as the planner's answers name it, or one a later planner adds.
 * @param outcome What became of a report. STOPPED: the task is stopped and its issues ask the
 *     person. PERSON_ASKED: this answer stops no task, either because the plan's stops of this hour
 *     are used up and the task works on, or because its stop is still pending or held; its issues
 *     ask the person.
 */
public record PlanDeputyAct(
        String at,
        String issue,
        @Nullable String answer,
        @Nullable String finding,
        @Nullable String outcome)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDeputyAct> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String at = members_.required("at", Shapes.TEXT);
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String answer = members_.optional("answer", Shapes.TEXT);
                        final String finding = members_.optional("finding", Shapes.TEXT);
                        final String outcome = members_.optional("outcome", Shapes.TEXT);
                        if (!members_.sound() || at == null || issue == null) {
                            return null;
                        }
                        return new PlanDeputyAct(at, issue, answer, finding, outcome);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDeputyAct {
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(issue, "issue");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDeputyAct> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("at", this.at);
        document.put("issue", this.issue);
        if (this.answer != null) {
            document.put("answer", this.answer);
        }
        if (this.finding != null) {
            document.put("finding", this.finding);
        }
        if (this.outcome != null) {
            document.put("outcome", this.outcome);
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
                .at(this.at)
                .issue(this.issue)
                .answer(this.answer)
                .finding(this.finding)
                .outcome(this.outcome);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDeputyAct[at, issue, answer, finding, outcome]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String at;
        private @Nullable String issue;
        private @Nullable String answer;
        private @Nullable String finding;
        private @Nullable String outcome;

        private Builder() {}

        /**
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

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
         * Sets answer.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder answer(final @Nullable String value) {
            this.answer = value;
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
         * Sets outcome.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder outcome(final @Nullable String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDeputyAct build() {
            return new PlanDeputyAct(
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.issue, "issue"),
                    this.answer,
                    this.finding,
                    this.outcome);
        }
    }
}
