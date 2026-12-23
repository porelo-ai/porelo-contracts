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
 * A deputy's report of the task that works an issue.
 *
 * @param finding A ReportFinding as the planner's answers name it, or one a later planner adds.
 * @param plan The plan whose deputy reported.
 * @param measured What the plan's watch had counted, in the unit WatchFinding gives; absent for
 *     RULE_BROKEN.
 * @param bound The bound it passed or reached, in the same unit; absent for RULE_BROKEN.
 * @param rule The work rule's name, for RULE_BROKEN alone.
 * @param reason The deputy's own words for why.
 * @param outcome What became of a report. STOPPED: the task is stopped and its issues ask the
 *     person. PERSON_ASKED: this answer stops no task, either because the plan's stops of this hour
 *     are used up and the task works on, or because its stop is still pending or held; its issues
 *     ask the person.
 */
public record IssueReported(
        String finding,
        String plan,
        @Nullable Long measured,
        @Nullable Long bound,
        @Nullable String rule,
        String reason,
        String outcome)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<IssueReported> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String finding = members_.required("finding", Shapes.TEXT);
                        final String plan = members_.required("plan", Shapes.TEXT);
                        final Long measured = members_.optional("measured", Shapes.WHOLE);
                        final Long bound = members_.optional("bound", Shapes.WHOLE);
                        final String rule = members_.optional("rule", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        if (!members_.sound()
                                || finding == null
                                || plan == null
                                || reason == null
                                || outcome == null) {
                            return null;
                        }
                        return new IssueReported(
                                finding, plan, measured, bound, rule, reason, outcome);
                    });

    /** Refuses a missing member and copies the lists. */
    public IssueReported {
        Objects.requireNonNull(finding, "finding");
        Objects.requireNonNull(plan, "plan");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(outcome, "outcome");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssueReported> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("finding", this.finding);
        document.put("plan", this.plan);
        if (this.measured != null) {
            document.put("measured", this.measured);
        }
        if (this.bound != null) {
            document.put("bound", this.bound);
        }
        if (this.rule != null) {
            document.put("rule", this.rule);
        }
        document.put("reason", this.reason);
        document.put("outcome", this.outcome);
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
                .finding(this.finding)
                .plan(this.plan)
                .measured(this.measured)
                .bound(this.bound)
                .rule(this.rule)
                .reason(this.reason)
                .outcome(this.outcome);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssueReported[finding, plan, measured, bound, rule, reason, outcome]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String finding;
        private @Nullable String plan;
        private @Nullable Long measured;
        private @Nullable Long bound;
        private @Nullable String rule;
        private @Nullable String reason;
        private @Nullable String outcome;

        private Builder() {}

        /**
         * Sets finding.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder finding(final String value) {
            this.finding = value;
            return this;
        }

        /**
         * Sets plan.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder plan(final String value) {
            this.plan = value;
            return this;
        }

        /**
         * Sets measured.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder measured(final @Nullable Long value) {
            this.measured = value;
            return this;
        }

        /**
         * Sets bound.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder bound(final @Nullable Long value) {
            this.bound = value;
            return this;
        }

        /**
         * Sets rule.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rule(final @Nullable String value) {
            this.rule = value;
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
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public IssueReported build() {
            return new IssueReported(
                    Objects.requireNonNull(this.finding, "finding"),
                    Objects.requireNonNull(this.plan, "plan"),
                    this.measured,
                    this.bound,
                    this.rule,
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.outcome, "outcome"));
        }
    }
}
