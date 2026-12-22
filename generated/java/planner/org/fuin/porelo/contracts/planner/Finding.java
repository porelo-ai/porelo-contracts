package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The record Finding.
 *
 * @param number The member number.
 * @param severity The member severity.
 * @param file A display-only relative label, without a leading slash or backslash or any parent
 *     segment.
 * @param line The member line.
 * @param text The member text.
 */
public record Finding(
        long number, String severity, @Nullable String file, @Nullable Long line, String text)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Finding> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long number = members_.required("number", Shapes.WHOLE);
                        final String severity = members_.required("severity", Shapes.TEXT);
                        final String file = members_.optional("file", Shapes.TEXT);
                        final Long line = members_.optional("line", Shapes.WHOLE);
                        final String text = members_.required("text", Shapes.TEXT);
                        if (!members_.sound()
                                || number == null
                                || severity == null
                                || text == null) {
                            return null;
                        }
                        return new Finding(number, severity, file, line, text);
                    });

    /** Refuses a missing member and copies the lists. */
    public Finding {
        Objects.requireNonNull(severity, "severity");
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Finding> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("number", this.number);
        document.put("severity", this.severity);
        if (this.file != null) {
            document.put("file", this.file);
        }
        if (this.line != null) {
            document.put("line", this.line);
        }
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
        return new Builder()
                .number(this.number)
                .severity(this.severity)
                .file(this.file)
                .line(this.line)
                .text(this.text);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Finding[number, severity, file, line, text]";
    }

    /** The words {@code severity} has today; a reader passes over one it does not know. */
    public static final class SeverityWords {
        /** BLOCKING. */
        public static final String BLOCKING = "BLOCKING";

        /** NOTE. */
        public static final String NOTE = "NOTE";

        private SeverityWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long number;
        private @Nullable String severity;
        private @Nullable String file;
        private @Nullable Long line;
        private @Nullable String text;

        private Builder() {}

        /**
         * Sets number.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder number(final long value) {
            this.number = value;
            return this;
        }

        /**
         * Sets severity.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder severity(final String value) {
            this.severity = value;
            return this;
        }

        /**
         * Sets file.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder file(final @Nullable String value) {
            this.file = value;
            return this;
        }

        /**
         * Sets line.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder line(final @Nullable Long value) {
            this.line = value;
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
        public Finding build() {
            return new Finding(
                    Objects.requireNonNull(this.number, "number"),
                    Objects.requireNonNull(this.severity, "severity"),
                    this.file,
                    this.line,
                    Objects.requireNonNull(this.text, "text"));
        }
    }
}
