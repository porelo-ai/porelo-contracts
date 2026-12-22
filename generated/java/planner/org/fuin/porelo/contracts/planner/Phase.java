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
 * One column of the board and its states.
 *
 * @param name The member name.
 * @param states The names of the column's states, in order.
 */
public record Phase(String name, List<String> states) implements WireRecord {

    /** How it is read. */
    public static final Shape<Phase> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final List<String> states =
                                members_.required("states", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || name == null || states == null) {
                            return null;
                        }
                        return new Phase(name, states);
                    });

    /** Refuses a missing member and copies the lists. */
    public Phase {
        Objects.requireNonNull(name, "name");
        states = List.copyOf(states);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Phase> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("states", this.states);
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
        return new Builder().name(this.name).states(this.states);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Phase[name, states]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable List<String> states;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets states.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder states(final List<String> value) {
            this.states = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Phase build() {
            return new Phase(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.states, "states"));
        }
    }
}
