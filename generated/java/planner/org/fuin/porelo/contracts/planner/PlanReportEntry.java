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
 * One event of a plan under the group the person reads it in.
 *
 * @param group DECISION: what was decided. LEFT_FOR_PERSON: what waits for the person.
 *     TASK_STOPPED: a task stopped. AT_GATE: work waits at the gate. LANDED: work landed.
 *     ISSUE_CREATED: a new issue. FORECAST_MOVED: an end moved. USAGE: usage spent, or a bound
 *     reached. PLANNER_AWAY: the planner did not run.
 * @param event One change of the plan.
 * @param cause For FORECAST_MOVED the event that moved it, for TASK_STOPPED the attention raised
 *     for the same run, which says why; absent for any other group, and where that event is no
 *     longer kept.
 */
public record PlanReportEntry(String group, PlanEvent event, @Nullable PlanEvent cause)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanReportEntry> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String group = members_.required("group", Shapes.TEXT);
                        final PlanEvent event = members_.required("event", PlanEvent.SHAPE);
                        final PlanEvent cause = members_.optional("cause", PlanEvent.SHAPE);
                        if (!members_.sound() || group == null || event == null) {
                            return null;
                        }
                        return new PlanReportEntry(group, event, cause);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanReportEntry {
        Objects.requireNonNull(group, "group");
        Objects.requireNonNull(event, "event");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanReportEntry> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("group", this.group);
        document.put("event", this.event.toDocument());
        if (this.cause != null) {
            document.put("cause", this.cause.toDocument());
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
        return new Builder().group(this.group).event(this.event).cause(this.cause);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanReportEntry[group, event, cause]";
    }

    /** The words {@code group} has today; a reader passes over one it does not know. */
    public static final class GroupWords {
        /** DECISION. */
        public static final String DECISION = "DECISION";

        /** LEFT_FOR_PERSON. */
        public static final String LEFT_FOR_PERSON = "LEFT_FOR_PERSON";

        /** TASK_STOPPED. */
        public static final String TASK_STOPPED = "TASK_STOPPED";

        /** AT_GATE. */
        public static final String AT_GATE = "AT_GATE";

        /** LANDED. */
        public static final String LANDED = "LANDED";

        /** ISSUE_CREATED. */
        public static final String ISSUE_CREATED = "ISSUE_CREATED";

        /** FORECAST_MOVED. */
        public static final String FORECAST_MOVED = "FORECAST_MOVED";

        /** USAGE. */
        public static final String USAGE = "USAGE";

        /** PLANNER_AWAY. */
        public static final String PLANNER_AWAY = "PLANNER_AWAY";

        private GroupWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String group;
        private @Nullable PlanEvent event;
        private @Nullable PlanEvent cause;

        private Builder() {}

        /**
         * Sets group.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder group(final String value) {
            this.group = value;
            return this;
        }

        /**
         * Sets event.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder event(final PlanEvent value) {
            this.event = value;
            return this;
        }

        /**
         * Sets cause.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder cause(final @Nullable PlanEvent value) {
            this.cause = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanReportEntry build() {
            return new PlanReportEntry(
                    Objects.requireNonNull(this.group, "group"),
                    Objects.requireNonNull(this.event, "event"),
                    this.cause);
        }
    }
}
