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
 * A package, a tool or another setting a first start found, and the file it was read from. Where
 * something is set and could not be read without running something, value starts with "unknown: "
 * and says why.
 *
 * @param what The member what.
 * @param value The member value.
 * @param source The member source.
 * @param note The member note.
 */
public record Finding(String what, String value, String source, String note) implements WireRecord {

    /** How it is read. */
    public static final Shape<Finding> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String what = members_.required("what", Shapes.TEXT);
                        final String value = members_.required("value", Shapes.TEXT);
                        final String source = members_.required("source", Shapes.TEXT);
                        final String note = members_.required("note", Shapes.TEXT);
                        if (!members_.sound()
                                || what == null
                                || value == null
                                || source == null
                                || note == null) {
                            return null;
                        }
                        return new Finding(what, value, source, note);
                    });

    /** Refuses a missing member and copies the lists. */
    public Finding {
        Objects.requireNonNull(what, "what");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(note, "note");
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
        document.put("what", this.what);
        document.put("value", this.value);
        document.put("source", this.source);
        document.put("note", this.note);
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
        return new Builder().what(this.what).value(this.value).source(this.source).note(this.note);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Finding[what, value, source, note]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String what;
        private @Nullable String value;
        private @Nullable String source;
        private @Nullable String note;

        private Builder() {}

        /**
         * Sets what.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder what(final String value) {
            this.what = value;
            return this;
        }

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
         * Sets note.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder note(final String value) {
            this.note = value;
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
                    Objects.requireNonNull(this.what, "what"),
                    Objects.requireNonNull(this.value, "value"),
                    Objects.requireNonNull(this.source, "source"),
                    Objects.requireNonNull(this.note, "note"));
        }
    }
}
