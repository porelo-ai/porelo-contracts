package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What a transport that says `"secrets": "input"` is handed on its standard input, which is closed
 * after it. A member the verb is given nothing for is left out, and with neither nothing is
 * written.
 *
 * @param settings What this machine says to the transport, for a lifecycle verb; empty when it says
 *     nothing.
 * @param secrets Every secret Porelo kept for the verb, the whole map the transport printed, key
 *     for key.
 */
public record Input(
        @Nullable Map<String, @Nullable Object> settings, @Nullable Map<String, String> secrets)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Input> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Map<String, @Nullable Object> settings =
                                members_.optional("settings", Shapes.freeObject());
                        final Map<String, String> secrets =
                                members_.optional("secrets", Shapes.map(Shapes.TEXT));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new Input(settings, secrets);
                    });

    /** Refuses a missing member and copies the lists. */
    public Input {
        settings = settings == null ? null : Shapes.copy(settings);
        secrets = secrets == null ? null : Shapes.copy(secrets);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Input> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.settings != null) {
            document.put("settings", this.settings);
        }
        if (this.secrets != null) {
            document.put("secrets", this.secrets);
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
        return new Builder().settings(this.settings).secrets(this.secrets);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Input[settings, secrets]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Map<String, @Nullable Object> settings;
        private @Nullable Map<String, String> secrets;

        private Builder() {}

        /**
         * Sets settings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder settings(final @Nullable Map<String, @Nullable Object> value) {
            this.settings = value;
            return this;
        }

        /**
         * Sets secrets.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder secrets(final @Nullable Map<String, String> value) {
            this.secrets = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Input build() {
            return new Input(this.settings, this.secrets);
        }
    }
}
