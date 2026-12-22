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
 * Where the last message is in a run's machine-readable output.
 *
 * @param record The fields that mark the record, each a dotted path of at most four segments, and
 *     the values they must have, at least one: a string, a boolean or a number, each matching only
 *     its own type. They describe a line of the agent's own log.
 * @param text The field holding the message, a dotted path too, or with part the list of parts.
 * @param part Which parts of a list are text; absent when the field holds text.
 */
public record LastMessage(
        Map<String, @Nullable Object> record, String text, @Nullable MessagePart part)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<LastMessage> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Map<String, @Nullable Object> record =
                                members_.required("record", Shapes.freeObject());
                        final String text = members_.required("text", Shapes.TEXT);
                        final MessagePart part = members_.optional("part", MessagePart.SHAPE);
                        if (!members_.sound() || record == null || text == null) {
                            return null;
                        }
                        return new LastMessage(record, text, part);
                    });

    /** Refuses a missing member and copies the lists. */
    public LastMessage {
        record = Shapes.copy(record);
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LastMessage> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("record", this.record);
        document.put("text", this.text);
        if (this.part != null) {
            document.put("part", this.part.toDocument());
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
        return new Builder().record(this.record).text(this.text).part(this.part);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LastMessage[record, text, part]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Map<String, @Nullable Object> record;
        private @Nullable String text;
        private @Nullable MessagePart part;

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
         * Sets part.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder part(final @Nullable MessagePart value) {
            this.part = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LastMessage build() {
            return new LastMessage(
                    Objects.requireNonNull(this.record, "record"),
                    Objects.requireNonNull(this.text, "text"),
                    this.part);
        }
    }
}
