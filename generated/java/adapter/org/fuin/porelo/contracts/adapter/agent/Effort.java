package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * How an agent takes a reasoning effort, and which values. Both members are given, or neither.
 *
 * @param arguments What is added to the agent's command, with "{effort}" where the value goes.
 * @param values The values it takes, in its own order, each one short lower-case word.
 */
public record Effort(@Nullable List<String> arguments, @Nullable List<String> values)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Effort> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> arguments =
                                members_.optional("arguments", Shapes.list(Shapes.TEXT));
                        final List<String> values =
                                members_.optional("values", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new Effort(arguments, values);
                    });

    /** Refuses a missing member and copies the lists. */
    public Effort {
        arguments = arguments == null ? null : List.copyOf(arguments);
        values = values == null ? null : List.copyOf(values);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Effort> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.arguments != null) {
            document.put("arguments", this.arguments);
        }
        if (this.values != null) {
            document.put("values", this.values);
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
        return new Builder().arguments(this.arguments).values(this.values);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Effort[arguments, values]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> arguments;
        private @Nullable List<String> values;

        private Builder() {}

        /**
         * Sets arguments.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder arguments(final @Nullable List<String> value) {
            this.arguments = value;
            return this;
        }

        /**
         * Sets values.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder values(final @Nullable List<String> value) {
            this.values = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Effort build() {
            return new Effort(this.arguments, this.values);
        }
    }
}
