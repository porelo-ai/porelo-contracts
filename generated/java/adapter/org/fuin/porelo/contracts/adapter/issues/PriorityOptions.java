package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The option of the priority's field that stands for each word. Each names an option the field has.
 * A word left out has none and cannot be set; an option that stands for no word is read as no
 * priority.
 *
 * @param highest The member highest.
 * @param high The member high.
 * @param medium The member medium.
 * @param low The member low.
 * @param lowest The member lowest.
 */
public record PriorityOptions(
        @Nullable String highest,
        @Nullable String high,
        @Nullable String medium,
        @Nullable String low,
        @Nullable String lowest)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PriorityOptions> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String highest = members_.optional("highest", Shapes.TEXT);
                        final String high = members_.optional("high", Shapes.TEXT);
                        final String medium = members_.optional("medium", Shapes.TEXT);
                        final String low = members_.optional("low", Shapes.TEXT);
                        final String lowest = members_.optional("lowest", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PriorityOptions(highest, high, medium, low, lowest);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PriorityOptions> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.highest != null) {
            document.put("highest", this.highest);
        }
        if (this.high != null) {
            document.put("high", this.high);
        }
        if (this.medium != null) {
            document.put("medium", this.medium);
        }
        if (this.low != null) {
            document.put("low", this.low);
        }
        if (this.lowest != null) {
            document.put("lowest", this.lowest);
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
        return new Builder()
                .highest(this.highest)
                .high(this.high)
                .medium(this.medium)
                .low(this.low)
                .lowest(this.lowest);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PriorityOptions[highest, high, medium, low, lowest]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String highest;
        private @Nullable String high;
        private @Nullable String medium;
        private @Nullable String low;
        private @Nullable String lowest;

        private Builder() {}

        /**
         * Sets highest.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder highest(final @Nullable String value) {
            this.highest = value;
            return this;
        }

        /**
         * Sets high.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder high(final @Nullable String value) {
            this.high = value;
            return this;
        }

        /**
         * Sets medium.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder medium(final @Nullable String value) {
            this.medium = value;
            return this;
        }

        /**
         * Sets low.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder low(final @Nullable String value) {
            this.low = value;
            return this;
        }

        /**
         * Sets lowest.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lowest(final @Nullable String value) {
            this.lowest = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PriorityOptions build() {
            return new PriorityOptions(this.highest, this.high, this.medium, this.low, this.lowest);
        }
    }
}
