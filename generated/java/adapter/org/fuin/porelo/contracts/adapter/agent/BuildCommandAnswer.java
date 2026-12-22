package org.fuin.porelo.contracts.adapter.agent;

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
 * The answer of BuildCommand.
 *
 * @param command The member command.
 */
public record BuildCommandAnswer(List<String> command) implements WireRecord {

    /** How it is read. */
    public static final Shape<BuildCommandAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> command =
                                members_.required("command", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || command == null) {
                            return null;
                        }
                        return new BuildCommandAnswer(command);
                    });

    /** Refuses a missing member and copies the lists. */
    public BuildCommandAnswer {
        command = List.copyOf(command);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<BuildCommandAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("command", this.command);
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
        return new Builder().command(this.command);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "BuildCommandAnswer[command]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> command;

        private Builder() {}

        /**
         * Sets command.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder command(final List<String> value) {
            this.command = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public BuildCommandAnswer build() {
            return new BuildCommandAnswer(Objects.requireNonNull(this.command, "command"));
        }
    }
}
