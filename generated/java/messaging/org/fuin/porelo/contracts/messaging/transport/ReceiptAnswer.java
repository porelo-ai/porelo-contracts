package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What `receipt` prints.
 *
 * @param state "read", "delivered" or "unknown".
 * @param at When it was read, where the transport knows.
 */
public record ReceiptAnswer(@Nullable String state, @Nullable String at) implements WireRecord {

    /** How it is read. */
    public static final Shape<ReceiptAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String state = members_.optional("state", Shapes.TEXT);
                        final String at = members_.optional("at", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new ReceiptAnswer(state, at);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReceiptAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.state != null) {
            document.put("state", this.state);
        }
        if (this.at != null) {
            document.put("at", this.at);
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
        return new Builder().state(this.state).at(this.at);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReceiptAnswer[state, at]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String state;
        private @Nullable String at;

        private Builder() {}

        /**
         * Sets state.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder state(final @Nullable String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets at.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder at(final @Nullable String value) {
            this.at = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReceiptAnswer build() {
            return new ReceiptAnswer(this.state, this.at);
        }
    }
}
