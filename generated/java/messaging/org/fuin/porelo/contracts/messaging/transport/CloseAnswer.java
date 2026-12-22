package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What `close` prints.
 *
 * @param closed The room that is closed.
 */
public record CloseAnswer(@Nullable String closed) implements WireRecord {

    /** How it is read. */
    public static final Shape<CloseAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String closed = members_.optional("closed", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new CloseAnswer(closed);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CloseAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.closed != null) {
            document.put("closed", this.closed);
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
        return new Builder().closed(this.closed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CloseAnswer[closed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String closed;

        private Builder() {}

        /**
         * Sets closed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder closed(final @Nullable String value) {
            this.closed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CloseAnswer build() {
            return new CloseAnswer(this.closed);
        }
    }
}
