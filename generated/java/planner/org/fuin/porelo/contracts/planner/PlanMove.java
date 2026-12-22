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
 * A group the inputs move.
 *
 * @param group The group, as its placement names it.
 * @param from Where a group stands.
 * @param to Where a group stands.
 */
public record PlanMove(String group, PlanSpot from, PlanSpot to) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanMove> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String group = members_.required("group", Shapes.TEXT);
                        final PlanSpot from = members_.required("from", PlanSpot.SHAPE);
                        final PlanSpot to = members_.required("to", PlanSpot.SHAPE);
                        if (!members_.sound() || group == null || from == null || to == null) {
                            return null;
                        }
                        return new PlanMove(group, from, to);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanMove {
        Objects.requireNonNull(group, "group");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanMove> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("group", this.group);
        document.put("from", this.from.toDocument());
        document.put("to", this.to.toDocument());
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
        return new Builder().group(this.group).from(this.from).to(this.to);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanMove[group, from, to]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String group;
        private @Nullable PlanSpot from;
        private @Nullable PlanSpot to;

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
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final PlanSpot value) {
            this.from = value;
            return this;
        }

        /**
         * Sets to.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder to(final PlanSpot value) {
            this.to = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanMove build() {
            return new PlanMove(
                    Objects.requireNonNull(this.group, "group"),
                    Objects.requireNonNull(this.from, "from"),
                    Objects.requireNonNull(this.to, "to"));
        }
    }
}
