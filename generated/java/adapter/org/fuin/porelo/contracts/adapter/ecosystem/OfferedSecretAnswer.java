package org.fuin.porelo.contracts.adapter.ecosystem;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of OfferedSecret.
 *
 * @param value The member value.
 */
public record OfferedSecretAnswer(String value) implements WireRecord {

    /** How it is read. */
    public static final Shape<OfferedSecretAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String value = members_.required("value", Shapes.TEXT);
                        if (!members_.sound() || value == null) {
                            return null;
                        }
                        return new OfferedSecretAnswer(value);
                    });

    /** Refuses a missing member and copies the lists. */
    public OfferedSecretAnswer {
        Objects.requireNonNull(value, "value");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<OfferedSecretAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("value", this.value);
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
        return new Builder().value(this.value);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "OfferedSecretAnswer[value]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String value;

        private Builder() {}

        /**
         * Sets value.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder value(final String value) {
            this.value = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public OfferedSecretAnswer build() {
            return new OfferedSecretAnswer(Objects.requireNonNull(this.value, "value"));
        }
    }
}
