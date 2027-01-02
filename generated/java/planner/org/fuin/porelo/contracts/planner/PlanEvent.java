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
 * One change of the plan.
 *
 * @param revision The member revision.
 * @param at The member at.
 * @param kind The member kind.
 * @param maker Who made a change: a kind, and for a task its role and its offer, or the label its
 *     call was certified under when no offer names it; never a person's or an account's name.
 * @param reason A reason as a fixed code and its text.
 * @param rule The work rule or right the change was made under, where one applies.
 * @param subject What the change is about, by its id.
 * @param change What changed, as members of strings.
 */
public record PlanEvent(
        long revision,
        String at,
        String kind,
        PlanMaker maker,
        PlanReason reason,
        @Nullable String rule,
        String subject,
        Map<String, String> change)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanEvent> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        final String at = members_.required("at", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final PlanMaker maker = members_.required("maker", PlanMaker.SHAPE);
                        final PlanReason reason = members_.required("reason", PlanReason.SHAPE);
                        final String rule = members_.optional("rule", Shapes.TEXT);
                        final String subject = members_.required("subject", Shapes.TEXT);
                        final Map<String, String> change =
                                members_.required("change", Shapes.map(Shapes.TEXT));
                        if (!members_.sound()
                                || revision == null
                                || at == null
                                || kind == null
                                || maker == null
                                || reason == null
                                || subject == null
                                || change == null) {
                            return null;
                        }
                        return new PlanEvent(
                                revision, at, kind, maker, reason, rule, subject, change);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanEvent {
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(maker, "maker");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(subject, "subject");
        change = Shapes.copy(change);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanEvent> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("at", this.at);
        document.put("kind", this.kind);
        document.put("maker", this.maker.toDocument());
        document.put("reason", this.reason.toDocument());
        if (this.rule != null) {
            document.put("rule", this.rule);
        }
        document.put("subject", this.subject);
        document.put("change", this.change);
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
                .revision(this.revision)
                .at(this.at)
                .kind(this.kind)
                .maker(this.maker)
                .reason(this.reason)
                .rule(this.rule)
                .subject(this.subject)
                .change(this.change);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanEvent[revision, at, kind, maker, reason, rule, subject, change]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** PLAN_STARTED. */
        public static final String PLAN_STARTED = "PLAN_STARTED";

        /** PLAN_ENDED. */
        public static final String PLAN_ENDED = "PLAN_ENDED";

        /** SCOPE_CHANGED. */
        public static final String SCOPE_CHANGED = "SCOPE_CHANGED";

        /** BOUND_CHANGED. */
        public static final String BOUND_CHANGED = "BOUND_CHANGED";

        /** INPUT_CHANGED. */
        public static final String INPUT_CHANGED = "INPUT_CHANGED";

        /** PLAN_RENAMED. */
        public static final String PLAN_RENAMED = "PLAN_RENAMED";

        /** DEPUTY_SWITCHED_ON. */
        public static final String DEPUTY_SWITCHED_ON = "DEPUTY_SWITCHED_ON";

        /** DEPUTY_SWITCHED_OFF. */
        public static final String DEPUTY_SWITCHED_OFF = "DEPUTY_SWITCHED_OFF";

        /** DRAFT_CHANGED. */
        public static final String DRAFT_CHANGED = "DRAFT_CHANGED";

        /** RUN_ORDERED. */
        public static final String RUN_ORDERED = "RUN_ORDERED";

        /** PLACED. */
        public static final String PLACED = "PLACED";

        /** REVIEW_REACHED. */
        public static final String REVIEW_REACHED = "REVIEW_REACHED";

        /** TASK_STARTED. */
        public static final String TASK_STARTED = "TASK_STARTED";

        /** TASK_ENDED. */
        public static final String TASK_ENDED = "TASK_ENDED";

        /** TASK_STOPPED. */
        public static final String TASK_STOPPED = "TASK_STOPPED";

        /** WORK_AT_GATE. */
        public static final String WORK_AT_GATE = "WORK_AT_GATE";

        /** WORK_LANDED. */
        public static final String WORK_LANDED = "WORK_LANDED";

        /** ISSUE_MOVED. */
        public static final String ISSUE_MOVED = "ISSUE_MOVED";

        /** ISSUE_CREATED. */
        public static final String ISSUE_CREATED = "ISSUE_CREATED";

        /** ATTENTION_RAISED. */
        public static final String ATTENTION_RAISED = "ATTENTION_RAISED";

        /** ATTENTION_ANSWERED. */
        public static final String ATTENTION_ANSWERED = "ATTENTION_ANSWERED";

        /** ATTENTION_LEFT. */
        public static final String ATTENTION_LEFT = "ATTENTION_LEFT";

        /** PLAN_HELD. */
        public static final String PLAN_HELD = "PLAN_HELD";

        /** PLAN_RESUMED. */
        public static final String PLAN_RESUMED = "PLAN_RESUMED";

        /** USAGE_REACHED. */
        public static final String USAGE_REACHED = "USAGE_REACHED";

        /** PLANNER_AWAY. */
        public static final String PLANNER_AWAY = "PLANNER_AWAY";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long revision;
        private @Nullable String at;
        private @Nullable String kind;
        private @Nullable PlanMaker maker;
        private @Nullable PlanReason reason;
        private @Nullable String rule;
        private @Nullable String subject;
        private @Nullable Map<String, String> change;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final long value) {
            this.revision = value;
            return this;
        }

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
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets maker.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder maker(final PlanMaker value) {
            this.maker = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final PlanReason value) {
            this.reason = value;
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
         * Sets subject.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder subject(final String value) {
            this.subject = value;
            return this;
        }

        /**
         * Sets change.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder change(final Map<String, String> value) {
            this.change = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanEvent build() {
            return new PlanEvent(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.maker, "maker"),
                    Objects.requireNonNull(this.reason, "reason"),
                    this.rule,
                    Objects.requireNonNull(this.subject, "subject"),
                    Objects.requireNonNull(this.change, "change"));
        }
    }
}
