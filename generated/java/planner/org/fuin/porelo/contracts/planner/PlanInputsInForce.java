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
 * The inputs in force of a running plan. The WIP limit and the sub-agents are the assistant's where
 * it set them, at most the person's, and a WIP limit also where the person set none; else the
 * person's.
 *
 * @param wip The most tasks at work at once; absent where there is no limit.
 * @param subAgents The sub-agents of each lane one is set for, by the lane as the placements name
 *     it.
 * @param remainingEstimates The remaining estimates set in this plan, by the issue's id; the
 *     issue's estimate on the tracker is another.
 * @param blockers The blockers that count in this plan alone, by the id of the issue they hold
 *     back; those on the tracker are not among them.
 */
public record PlanInputsInForce(
        @Nullable Long wip,
        Map<String, Long> subAgents,
        Map<String, PlanRemaining> remainingEstimates,
        Map<String, List<String>> blockers)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanInputsInForce> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long wip = members_.optional("wip", Shapes.WHOLE);
                        final Map<String, Long> subAgents =
                                members_.required("subAgents", Shapes.map(Shapes.WHOLE));
                        final Map<String, PlanRemaining> remainingEstimates =
                                members_.required(
                                        "remainingEstimates", Shapes.map(PlanRemaining.SHAPE));
                        final Map<String, List<String>> blockers =
                                members_.required("blockers", Shapes.map(Shapes.list(Shapes.TEXT)));
                        if (!members_.sound()
                                || subAgents == null
                                || remainingEstimates == null
                                || blockers == null) {
                            return null;
                        }
                        return new PlanInputsInForce(wip, subAgents, remainingEstimates, blockers);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanInputsInForce {
        subAgents = Shapes.copy(subAgents);
        remainingEstimates = Shapes.copy(remainingEstimates);
        blockers = Shapes.copy(blockers);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanInputsInForce> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.wip != null) {
            document.put("wip", this.wip);
        }
        document.put("subAgents", this.subAgents);
        document.put(
                "remainingEstimates",
                Shapes.eachValue(this.remainingEstimates, each1 -> each1.toDocument()));
        document.put("blockers", this.blockers);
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
                .wip(this.wip)
                .subAgents(this.subAgents)
                .remainingEstimates(this.remainingEstimates)
                .blockers(this.blockers);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanInputsInForce[wip, subAgents, remainingEstimates, blockers]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long wip;
        private @Nullable Map<String, Long> subAgents;
        private @Nullable Map<String, PlanRemaining> remainingEstimates;
        private @Nullable Map<String, List<String>> blockers;

        private Builder() {}

        /**
         * Sets wip.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder wip(final @Nullable Long value) {
            this.wip = value;
            return this;
        }

        /**
         * Sets subAgents.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder subAgents(final Map<String, Long> value) {
            this.subAgents = value;
            return this;
        }

        /**
         * Sets remainingEstimates.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder remainingEstimates(final Map<String, PlanRemaining> value) {
            this.remainingEstimates = value;
            return this;
        }

        /**
         * Sets blockers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder blockers(final Map<String, List<String>> value) {
            this.blockers = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanInputsInForce build() {
            return new PlanInputsInForce(
                    this.wip,
                    Objects.requireNonNull(this.subAgents, "subAgents"),
                    Objects.requireNonNull(this.remainingEstimates, "remainingEstimates"),
                    Objects.requireNonNull(this.blockers, "blockers"));
        }
    }
}
