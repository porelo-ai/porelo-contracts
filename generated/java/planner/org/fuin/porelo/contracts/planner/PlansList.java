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
 * Every plan of every project, as listPlans answers it.
 *
 * @param plans The plans, by project name, then in the order they started or were drafted.
 */
public record PlansList(List<PlanSummary> plans) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlansList> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<PlanSummary> plans =
                                members_.required("plans", Shapes.list(PlanSummary.SHAPE));
                        if (!members_.sound() || plans == null) {
                            return null;
                        }
                        return new PlansList(plans);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlansList {
        plans = List.copyOf(plans);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlansList> read(final @Nullable Object document) {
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
        return "PlansList[plans]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<PlanSummary> plans;

        private Builder() {}

        /**
         * Sets plans.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder plans(final List<PlanSummary> value) {
            this.plans = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlansList build() {
            return new PlansList(Objects.requireNonNull(this.plans, "plans"));
        }
    }
}
