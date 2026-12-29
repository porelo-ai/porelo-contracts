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
 * One place that asks for a tool, and what it asks. file, line and origin are as for Finding.
 *
 * @param value The version or range the place asks for, as written where it writes one; never "".
 * @param file The member file.
 * @param line The member line.
 * @param origin Who wrote a value. One of `YOURS`, `CHECKOUT`, `MACHINE`.
 */
public record ToolAsk(String value, String file, long line, Origin origin) implements WireRecord {

    /** How it is read. */
    public static final Shape<ToolAsk> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String value = members_.required("value", Shapes.TEXT);
                        final String file = members_.required("file", Shapes.TEXT);
                        final Long line = members_.required("line", Shapes.WHOLE);
                        final Origin origin = members_.required("origin", Shapes.word(Origin::of));
                        if (!members_.sound()
                                || value == null
                                || file == null
                                || line == null
                                || origin == null) {
                            return null;
                        }
                        return new ToolAsk(value, file, line, origin);
                    });

    /** Refuses a missing member and copies the lists. */
    public ToolAsk {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(origin, "origin");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ToolAsk> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("value", this.value);
        document.put("file", this.file);
        document.put("line", this.line);
        document.put("origin", this.origin.text());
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
        return new Builder().value(this.value).file(this.file).line(this.line).origin(this.origin);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ToolAsk[value, file, line, origin]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String value;
        private @Nullable String file;
        private @Nullable Long line;
        private @Nullable Origin origin;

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
         * Sets file.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder file(final String value) {
            this.file = value;
            return this;
        }

        /**
         * Sets line.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder line(final long value) {
            this.line = value;
            return this;
        }

        /**
         * Sets origin.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder origin(final Origin value) {
            this.origin = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ToolAsk build() {
            return new ToolAsk(
                    Objects.requireNonNull(this.value, "value"),
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.line, "line"),
                    Objects.requireNonNull(this.origin, "origin"));
        }
    }
}
