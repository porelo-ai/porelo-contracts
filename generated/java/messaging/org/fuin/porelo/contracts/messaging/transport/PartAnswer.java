package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What `part` prints: an empty object when nothing remained to be removed.
 *
 * @param removed The account taken out.
 */
public record PartAnswer(@Nullable String removed) implements WireRecord {

    /** How it is read. */
    public static final Shape<PartAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String removed = members_.optional("removed", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PartAnswer(removed);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PartAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.removed != null) {
            document.put("removed", this.removed);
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
        return new Builder().removed(this.removed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PartAnswer[removed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String removed;

        private Builder() {}

        /**
         * Sets removed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder removed(final @Nullable String value) {
            this.removed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PartAnswer build() {
            return new PartAnswer(this.removed);
        }
    }
}
