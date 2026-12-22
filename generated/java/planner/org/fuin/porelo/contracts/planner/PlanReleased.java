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
 * A released plan as it started, with what became of the order of each of its stories and issues of
 * no story.
 *
 * @param plan A project's plan as last computed.
 * @param orders Each order, in the plan's order.
 */
public record PlanReleased(Plan plan, List<PlanOrder> orders) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanReleased> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Plan plan = members_.required("plan", Plan.SHAPE);
                        final List<PlanOrder> orders =
                                members_.required("orders", Shapes.list(PlanOrder.SHAPE));
                        if (!members_.sound() || plan == null || orders == null) {
                            return null;
                        }
                        return new PlanReleased(plan, orders);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanReleased {
        Objects.requireNonNull(plan, "plan");
        orders = List.copyOf(orders);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanReleased> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("plan", this.plan.toDocument());
        document.put("orders", Shapes.each(this.orders, each1 -> each1.toDocument()));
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
        return new Builder().plan(this.plan).orders(this.orders);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanReleased[plan, orders]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Plan plan;
        private @Nullable List<PlanOrder> orders;

        private Builder() {}

        /**
         * Sets plan.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder plan(final Plan value) {
            this.plan = value;
            return this;
        }

        /**
         * Sets orders.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder orders(final List<PlanOrder> value) {
            this.orders = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanReleased build() {
            return new PlanReleased(
                    Objects.requireNonNull(this.plan, "plan"),
                    Objects.requireNonNull(this.orders, "orders"));
        }
    }
}
