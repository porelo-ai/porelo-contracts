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
 * One value an adapter found.
 *
 * @param part TOOLS, RULES or VIEW.
 * @param key The member key.
 * @param value "" when unknown.
 * @param file Where it was read, relative to the checkout or the person's home; "" for the
 *     machine's own.
 * @param line Its line there, 0 when the file says it as a whole.
 * @param origin YOURS (the account porelod runs as), CHECKOUT or MACHINE.
 * @param unknown The adapter knows the key and could not read its value.
 * @param note What the adapter says of it, or "".
 * @param adapter The adapter that found it.
 */
public record ProposedValue(
        String part,
        String key,
        String value,
        String file,
        long line,
        String origin,
        boolean unknown,
        String note,
        String adapter)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProposedValue> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String part = members_.required("part", Shapes.TEXT);
                        final String key = members_.required("key", Shapes.TEXT);
                        final String value = members_.required("value", Shapes.TEXT);
                        final String file = members_.required("file", Shapes.TEXT);
                        final Long line = members_.required("line", Shapes.WHOLE);
                        final String origin = members_.required("origin", Shapes.TEXT);
                        final Boolean unknown = members_.required("unknown", Shapes.TRUTH);
                        final String note = members_.required("note", Shapes.TEXT);
                        final String adapter = members_.required("adapter", Shapes.TEXT);
                        if (!members_.sound()
                                || part == null
                                || key == null
                                || value == null
                                || file == null
                                || line == null
                                || origin == null
                                || unknown == null
                                || note == null
                                || adapter == null) {
                            return null;
                        }
                        return new ProposedValue(
                                part, key, value, file, line, origin, unknown, note, adapter);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProposedValue {
        Objects.requireNonNull(part, "part");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(note, "note");
        Objects.requireNonNull(adapter, "adapter");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProposedValue> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("part", this.part);
        document.put("key", this.key);
        document.put("value", this.value);
        document.put("file", this.file);
        document.put("line", this.line);
        document.put("origin", this.origin);
        document.put("unknown", this.unknown);
        document.put("note", this.note);
        document.put("adapter", this.adapter);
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
                .part(this.part)
                .key(this.key)
                .value(this.value)
                .file(this.file)
                .line(this.line)
                .origin(this.origin)
                .unknown(this.unknown)
                .note(this.note)
                .adapter(this.adapter);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProposedValue[part, key, value, file, line, origin, unknown, note, adapter]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String part;
        private @Nullable String key;
        private @Nullable String value;
        private @Nullable String file;
        private @Nullable Long line;
        private @Nullable String origin;
        private @Nullable Boolean unknown;
        private @Nullable String note;
        private @Nullable String adapter;

        private Builder() {}

        /**
         * Sets part.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder part(final String value) {
            this.part = value;
            return this;
        }

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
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
        public Builder origin(final String value) {
            this.origin = value;
            return this;
        }

        /**
         * Sets unknown.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unknown(final boolean value) {
            this.unknown = value;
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
         * Sets adapter.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder adapter(final String value) {
            this.adapter = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProposedValue build() {
            return new ProposedValue(
                    Objects.requireNonNull(this.part, "part"),
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.value, "value"),
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.line, "line"),
                    Objects.requireNonNull(this.origin, "origin"),
                    Objects.requireNonNull(this.unknown, "unknown"),
                    Objects.requireNonNull(this.note, "note"),
                    Objects.requireNonNull(this.adapter, "adapter"));
        }
    }
}
