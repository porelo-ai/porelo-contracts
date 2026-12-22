package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Which parts of a message's list are text.
 *
 * @param record The fields a text part has, as in the record of a last message.
 * @param text The field of a part holding its text.
 */
public record MessagePart(Map<String, @Nullable Object> record, String text) implements WireRecord {

    /** How it is read. */
    public static final Shape<MessagePart> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Map<String, @Nullable Object> record =
                                members_.required("record", Shapes.freeObject());
                        final String text = members_.required("text", Shapes.TEXT);
                        if (!members_.sound() || record == null || text == null) {
                            return null;
                        }
                        return new MessagePart(record, text);
                    });

    /** Refuses a missing member and copies the lists. */
    public MessagePart {
        record = Shapes.copy(record);
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MessagePart> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("record", this.record);
        document.put("text", this.text);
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
        return new Builder().record(this.record).text(this.text);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MessagePart[record, text]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Map<String, @Nullable Object> record;
        private @Nullable String text;

        private Builder() {}

        /**
         * Sets record.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder record(final Map<String, @Nullable Object> value) {
            this.record = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MessagePart build() {
            return new MessagePart(
                    Objects.requireNonNull(this.record, "record"),
                    Objects.requireNonNull(this.text, "text"));
        }
    }
}
