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
 * A running plan that reached a usage bound of its own, with what its tasks used.
 *
 * @param plan The plan's id, as getPlans names it.
 * @param reached The plan's total alone once it is reached, as it keeps every start, else each
 *     model's bound reached.
 */
public record PlanOverBound(String plan, List<PlanBoundReached> reached) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanOverBound> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String plan = members_.required("plan", Shapes.TEXT);
                        final List<PlanBoundReached> reached =
                                members_.required("reached", Shapes.list(PlanBoundReached.SHAPE));
                        if (!members_.sound() || plan == null || reached == null) {
                            return null;
                        }
                        return new PlanOverBound(plan, reached);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanOverBound {
        Objects.requireNonNull(plan, "plan");
        reached = List.copyOf(reached);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanOverBound> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("plan", this.plan);
        document.put("reached", Shapes.each(this.reached, each1 -> each1.toDocument()));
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
        return new Builder().plan(this.plan).reached(this.reached);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanOverBound[plan, reached]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String plan;
        private @Nullable List<PlanBoundReached> reached;

        private Builder() {}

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
         * Sets reached.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reached(final List<PlanBoundReached> value) {
            this.reached = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanOverBound build() {
            return new PlanOverBound(
                    Objects.requireNonNull(this.plan, "plan"),
                    Objects.requireNonNull(this.reached, "reached"));
        }
    }
}
