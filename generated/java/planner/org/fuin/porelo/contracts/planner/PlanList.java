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
 * A project's plans, in the order they started, the oldest first.
 *
 * @param plans The member plans.
 */
public record PlanList(List<PlanListed> plans) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanList> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<PlanListed> plans =
                                members_.required("plans", Shapes.list(PlanListed.SHAPE));
                        if (!members_.sound() || plans == null) {
                            return null;
                        }
                        return new PlanList(plans);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanList {
        plans = List.copyOf(plans);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanList> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("plans", Shapes.each(this.plans, each1 -> each1.toDocument()));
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
        return new Builder().plans(this.plans);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanList[plans]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<PlanListed> plans;

        private Builder() {}

        /**
         * Sets plans.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder plans(final List<PlanListed> value) {
            this.plans = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanList build() {
            return new PlanList(Objects.requireNonNull(this.plans, "plans"));
        }
    }
}
