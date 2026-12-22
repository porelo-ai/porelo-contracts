package org.fuin.porelo.contracts.adapter.issues;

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
 * Commands carried out in their order, once every expectation holds.
 *
 * @param id The member id.
 * @param expectations The member expectations.
 * @param commands The member commands.
 */
public record Batch(String id, List<Expectation> expectations, List<Command> commands)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Batch> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final List<Expectation> expectations =
                                members_.required("expectations", Shapes.list(Expectation.SHAPE));
                        final List<Command> commands =
                                members_.required("commands", Shapes.list(Command.SHAPE));
                        if (!members_.sound()
                                || id == null
                                || expectations == null
                                || commands == null) {
                            return null;
                        }
                        return new Batch(id, expectations, commands);
                    });

    /** Refuses a missing member and copies the lists. */
    public Batch {
        Objects.requireNonNull(id, "id");
        expectations = List.copyOf(expectations);
        commands = List.copyOf(commands);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Batch> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("expectations", Shapes.each(this.expectations, each1 -> each1.toDocument()));
        document.put("commands", Shapes.each(this.commands, each1 -> each1.toDocument()));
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
        return new Builder().id(this.id).expectations(this.expectations).commands(this.commands);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Batch[id, expectations, commands]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable List<Expectation> expectations;
        private @Nullable List<Command> commands;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets expectations.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder expectations(final List<Expectation> value) {
            this.expectations = value;
            return this;
        }

        /**
         * Sets commands.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commands(final List<Command> value) {
            this.commands = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Batch build() {
            return new Batch(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.expectations, "expectations"),
                    Objects.requireNonNull(this.commands, "commands"));
        }
    }
}
