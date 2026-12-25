package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What changes: exactly one of the members; none or several are refused as InvalidSettings.
 *
 * @param remainingEstimate What is left of an issue of the plan, from now on. The issue's estimate
 *     on the tracker stays.
 * @param planBlocker One more blocker of an issue, which counts in this plan alone. The tracker's
 *     blockers stay. One the issue already has in this plan or on the tracker changes nothing, and
 *     no call takes one away again.
 * @param subAgents How many sub-agents one lane has, at most as many as the person set for it, and
 *     none where the person set none.
 * @param wip The most tasks at work at once, at most what the person set.
 */
public record PlanInputChange(
        @Nullable PlanRemainingChange remainingEstimate,
        @Nullable PlanBlockerChange planBlocker,
        @Nullable PlanSubAgentsChange subAgents,
        @Nullable PlanWipChange wip)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanInputChange> SHAPE =
            Shapes.object(
                    members_ -> {
                        final PlanRemainingChange remainingEstimate =
                                members_.optional("remainingEstimate", PlanRemainingChange.SHAPE);
                        final PlanBlockerChange planBlocker =
                                members_.optional("planBlocker", PlanBlockerChange.SHAPE);
                        final PlanSubAgentsChange subAgents =
                                members_.optional("subAgents", PlanSubAgentsChange.SHAPE);
                        final PlanWipChange wip = members_.optional("wip", PlanWipChange.SHAPE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PlanInputChange(remainingEstimate, planBlocker, subAgents, wip);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanInputChange> read(final @Nullable Object document) {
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
        if (this.remainingEstimate != null) {
            document.put("remainingEstimate", this.remainingEstimate.toDocument());
        }
        if (this.planBlocker != null) {
            document.put("planBlocker", this.planBlocker.toDocument());
        }
        if (this.subAgents != null) {
            document.put("subAgents", this.subAgents.toDocument());
        }
        if (this.wip != null) {
            document.put("wip", this.wip.toDocument());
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
                .remainingEstimate(this.remainingEstimate)
                .planBlocker(this.planBlocker)
                .subAgents(this.subAgents)
                .wip(this.wip);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanInputChange[remainingEstimate, planBlocker, subAgents, wip]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param remainingEstimate As {@link PlanInputChange#remainingEstimate}.
     * @param planBlocker As {@link PlanInputChange#planBlocker}.
     * @param subAgents As {@link PlanInputChange#subAgents}.
     * @param wip As {@link PlanInputChange#wip}.
     */
    public record Draft(
            PlanRemainingChange.@Nullable Draft remainingEstimate,
            PlanBlockerChange.@Nullable Draft planBlocker,
            PlanSubAgentsChange.@Nullable Draft subAgents,
            PlanWipChange.@Nullable Draft wip) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional(
                                                "remainingEstimate",
                                                PlanRemainingChange.Draft.SHAPE),
                                        members_.optional(
                                                "planBlocker", PlanBlockerChange.Draft.SHAPE),
                                        members_.optional(
                                                "subAgents", PlanSubAgentsChange.Draft.SHAPE),
                                        members_.optional("wip", PlanWipChange.Draft.SHAPE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanInputChange.Draft[remainingEstimate, planBlocker, subAgents, wip]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable PlanRemainingChange remainingEstimate;
        private @Nullable PlanBlockerChange planBlocker;
        private @Nullable PlanSubAgentsChange subAgents;
        private @Nullable PlanWipChange wip;

        private Builder() {}

        /**
         * Sets remainingEstimate.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder remainingEstimate(final @Nullable PlanRemainingChange value) {
            this.remainingEstimate = value;
            return this;
        }

        /**
         * Sets planBlocker.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder planBlocker(final @Nullable PlanBlockerChange value) {
            this.planBlocker = value;
            return this;
        }

        /**
         * Sets subAgents.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder subAgents(final @Nullable PlanSubAgentsChange value) {
            this.subAgents = value;
            return this;
        }

        /**
         * Sets wip.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder wip(final @Nullable PlanWipChange value) {
            this.wip = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanInputChange build() {
            return new PlanInputChange(
                    this.remainingEstimate, this.planBlocker, this.subAgents, this.wip);
        }
    }
}
