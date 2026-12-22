package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What `send` prints.
 *
 * @param reference What `receipt` and `read` name the message by.
 */
public record SendAnswer(@Nullable String reference) implements WireRecord {

    /** How it is read. */
    public static final Shape<SendAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reference = members_.optional("reference", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new SendAnswer(reference);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SendAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.reference != null) {
            document.put("reference", this.reference);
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
        return new Builder().reference(this.reference);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SendAnswer[reference]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String reference;

        private Builder() {}

        /**
         * Sets reference.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reference(final @Nullable String value) {
            this.reference = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SendAnswer build() {
            return new SendAnswer(this.reference);
        }
    }
}
