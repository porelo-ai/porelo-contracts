package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A report of a task that stalls or breaks a rule.
 *
 * @param finding What a deputy reports a task for. STALLED and ROUNDS_EXCEEDED are checked against
 *     the plan's watch. RULE_BROKEN is a work rule no measure tells and stands on the deputy's
 *     word. A request holds it, so it is a closed list here.
 * @param rule The work rule's name, with RULE_BROKEN alone, where it is required.
 * @param reason Why, one line of words, kept in the plan's events.
 * @param seen The task's mark, as getPlanWatch gave it.
 */
public record TaskReportRequest(
        ReportFinding finding, @Nullable String rule, String reason, String seen)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskReportRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final ReportFinding finding =
                                members_.required("finding", Shapes.word(ReportFinding::of));
                        final String rule = members_.optional("rule", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String seen = members_.required("seen", Shapes.TEXT);
                        if (!members_.sound()
                                || finding == null
                                || reason == null
                                || seen == null) {
                            return null;
                        }
                        return new TaskReportRequest(finding, rule, reason, seen);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskReportRequest {
        Objects.requireNonNull(finding, "finding");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(seen, "seen");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskReportRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("finding", this.finding.text());
        if (this.rule != null) {
            document.put("rule", this.rule);
        }
        document.put("reason", this.reason);
        document.put("seen", this.seen);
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
                .rule(this.rule)
                .reason(this.reason)
                .seen(this.seen);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskReportRequest[finding, rule, reason, seen]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param finding As {@link TaskReportRequest#finding}.
     * @param rule As {@link TaskReportRequest#rule}.
     * @param reason As {@link TaskReportRequest#reason}.
     * @param seen As {@link TaskReportRequest#seen}.
     */
    public record Draft(
            @Nullable ReportFinding finding,
            @Nullable String rule,
            @Nullable String reason,
            @Nullable String seen) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required(
                                                "finding", Shapes.word(ReportFinding::of)),
                                        members_.optional("rule", Shapes.TEXT),
                                        members_.required("reason", Shapes.TEXT),
                                        members_.required("seen", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "TaskReportRequest.Draft[finding, rule, reason, seen]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable ReportFinding finding;
        private @Nullable String rule;
        private @Nullable String reason;
        private @Nullable String seen;

        private Builder() {}

        /**
         * Sets finding.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder finding(final ReportFinding value) {
            this.finding = value;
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
         * Sets seen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seen(final String value) {
            this.seen = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskReportRequest build() {
            return new TaskReportRequest(
                    Objects.requireNonNull(this.finding, "finding"),
                    this.rule,
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.seen, "seen"));
        }
    }
}
