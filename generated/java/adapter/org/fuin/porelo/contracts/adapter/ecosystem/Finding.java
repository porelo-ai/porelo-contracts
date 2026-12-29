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
 * One value an adapter recognized. part says what it belongs to; file and line where it is set,
 * line 0 when the file has no line for it. origin says who wrote it: YOURS the person, file
 * relative to the home; CHECKOUT the checkout, file relative to the directory; MACHINE neither,
 * such as a parent in a local repository or the tool's built-in default, file relative to the home,
 * absolute when it lies outside the home, or "" with line 0 when the value comes from no file. Only
 * MACHINE may have no file or an absolute one, and no file holds "..". unknown says the key is set
 * where it cannot be read without running something; value is then "", and refused otherwise. A
 * credential is named by its id only: never its value.
 *
 * @param part What a value belongs to. One of `TOOLS`, `RULES`, `VIEW`. VIEW proposes a view of the
 *     task's virtual screen for the repository. Its key is `browser` and its value `true` where the
 *     view needs a browser, else `false`. An adapter answers at most one such finding, never an
 *     unknown one; none means that it recognized nothing to view. file may be any file of the
 *     checkout, a source file too, with line 0 where the file's presence is the sign. Resolve
 *     answers it unchanged. Of several adapters' answers `true` wins.
 * @param key The member key.
 * @param value The member value.
 * @param file The member file.
 * @param line The member line.
 * @param origin Who wrote a value. One of `YOURS`, `CHECKOUT`, `MACHINE`.
 * @param unknown The member unknown.
 * @param note The member note.
 */
public record Finding(
        FindingPart part,
        String key,
        String value,
        String file,
        long line,
        Origin origin,
        boolean unknown,
        String note)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Finding> SHAPE =
            Shapes.object(
                    members_ -> {
                        final FindingPart part =
                                members_.required("part", Shapes.word(FindingPart::of));
                        final String key = members_.required("key", Shapes.TEXT);
                        final String value = members_.required("value", Shapes.TEXT);
                        final String file = members_.required("file", Shapes.TEXT);
                        final Long line = members_.required("line", Shapes.WHOLE);
                        final Origin origin = members_.required("origin", Shapes.word(Origin::of));
                        final Boolean unknown = members_.required("unknown", Shapes.TRUTH);
                        final String note = members_.required("note", Shapes.TEXT);
                        if (!members_.sound()
                                || part == null
                                || key == null
                                || value == null
                                || file == null
                                || line == null
                                || origin == null
                                || unknown == null
                                || note == null) {
                            return null;
                        }
                        return new Finding(part, key, value, file, line, origin, unknown, note);
                    });

    /** Refuses a missing member and copies the lists. */
    public Finding {
        Objects.requireNonNull(part, "part");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(origin, "origin");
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
        document.put("part", this.part.text());
        document.put("key", this.key);
        document.put("value", this.value);
        document.put("file", this.file);
        document.put("line", this.line);
        document.put("origin", this.origin.text());
        document.put("unknown", this.unknown);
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
        return new Builder()
                .part(this.part)
                .key(this.key)
                .value(this.value)
                .file(this.file)
                .line(this.line)
                .origin(this.origin)
                .unknown(this.unknown)
                .note(this.note);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Finding[part, key, value, file, line, origin, unknown, note]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable FindingPart part;
        private @Nullable String key;
        private @Nullable String value;
        private @Nullable String file;
        private @Nullable Long line;
        private @Nullable Origin origin;
        private @Nullable Boolean unknown;
        private @Nullable String note;

        private Builder() {}

        /**
         * Sets part.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder part(final FindingPart value) {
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
        public Builder origin(final Origin value) {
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Finding build() {
            return new Finding(
                    Objects.requireNonNull(this.part, "part"),
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.value, "value"),
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.line, "line"),
                    Objects.requireNonNull(this.origin, "origin"),
                    Objects.requireNonNull(this.unknown, "unknown"),
                    Objects.requireNonNull(this.note, "note"));
        }
    }
}
