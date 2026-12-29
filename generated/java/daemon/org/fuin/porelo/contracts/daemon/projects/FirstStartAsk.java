package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One place that asks for a tool, and what it asks.
 *
 * @param value The version or range the place asks for.
 * @param source Where, as in Finding.
 */
public record FirstStartAsk(String value, String source) implements WireRecord {

    /** How it is read. */
    public static final Shape<FirstStartAsk> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String value = members_.required("value", Shapes.TEXT);
                        final String source = members_.required("source", Shapes.TEXT);
                        if (!members_.sound() || value == null || source == null) {
                            return null;
                        }
                        return new FirstStartAsk(value, source);
                    });

    /** Refuses a missing member and copies the lists. */
    public FirstStartAsk {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(source, "source");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FirstStartAsk> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("value", this.value);
        document.put("source", this.source);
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
        return new Builder().value(this.value).source(this.source);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FirstStartAsk[value, source]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String value;
        private @Nullable String source;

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
         * Sets source.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder source(final String value) {
            this.source = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FirstStartAsk build() {
            return new FirstStartAsk(
                    Objects.requireNonNull(this.value, "value"),
                    Objects.requireNonNull(this.source, "source"));
        }
    }
}
