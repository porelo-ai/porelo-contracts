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
 * One lane's answer from the plan's analysis.
 *
 * @param lane The lane, as its placements name it.
 * @param subAgentsMost The most sub-agents that make sense for the lane's work; the person sets as
 *     many or fewer.
 */
public record PlanLane(String lane, long subAgentsMost) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanLane> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String lane = members_.required("lane", Shapes.TEXT);
                        final Long subAgentsMost = members_.required("subAgentsMost", Shapes.WHOLE);
                        if (!members_.sound() || lane == null || subAgentsMost == null) {
                            return null;
                        }
                        return new PlanLane(lane, subAgentsMost);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanLane {
        Objects.requireNonNull(lane, "lane");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanLane> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("lane", this.lane);
        document.put("subAgentsMost", this.subAgentsMost);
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
        return new Builder().lane(this.lane).subAgentsMost(this.subAgentsMost);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanLane[lane, subAgentsMost]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String lane;
        private @Nullable Long subAgentsMost;

        private Builder() {}

        /**
         * Sets lane.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lane(final String value) {
            this.lane = value;
            return this;
        }

        /**
         * Sets subAgentsMost.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder subAgentsMost(final long value) {
            this.subAgentsMost = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanLane build() {
            return new PlanLane(
                    Objects.requireNonNull(this.lane, "lane"),
                    Objects.requireNonNull(this.subAgentsMost, "subAgentsMost"));
        }
    }
}
