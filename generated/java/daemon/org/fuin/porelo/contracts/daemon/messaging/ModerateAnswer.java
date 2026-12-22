package org.fuin.porelo.contracts.daemon.messaging;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Moderate.
 *
 * @param name The member name.
 * @param mode The member mode.
 * @param held The member held.
 */
public record ModerateAnswer(String name, String mode, boolean held) implements WireRecord {

    /** How it is read. */
    public static final Shape<ModerateAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String mode = members_.required("mode", Shapes.TEXT);
                        final Boolean held = members_.required("held", Shapes.TRUTH);
                        if (!members_.sound() || name == null || mode == null || held == null) {
                            return null;
                        }
                        return new ModerateAnswer(name, mode, held);
                    });

    /** Refuses a missing member and copies the lists. */
    public ModerateAnswer {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(mode, "mode");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ModerateAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("mode", this.mode);
        document.put("held", this.held);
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
        return new Builder().name(this.name).mode(this.mode).held(this.held);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ModerateAnswer[name, mode, held]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String mode;
        private @Nullable Boolean held;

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
         * Sets mode.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mode(final String value) {
            this.mode = value;
            return this;
        }

        /**
         * Sets held.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder held(final boolean value) {
            this.held = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ModerateAnswer build() {
            return new ModerateAnswer(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.mode, "mode"),
                    Objects.requireNonNull(this.held, "held"));
        }
    }
}
