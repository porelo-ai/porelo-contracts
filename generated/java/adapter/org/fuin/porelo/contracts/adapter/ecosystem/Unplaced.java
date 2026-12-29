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
 * Something an adapter read and can place in no part: where it is, and what it is. A file that
 * keeps the adapter from trusting what it read of the checkout is reported here, naming that file,
 * with a note. Never a credential's value.
 *
 * @param file The member file.
 * @param line The member line.
 * @param note The member note.
 * @param failure Whether it is a failure: a file that could not be read, or something the project
 *     needs and the adapter cannot set up, where no tool's failure says it. False for a remark,
 *     such as a tool only the project's own scripts install, named as not in the image.
 */
public record Unplaced(String file, long line, String note, boolean failure) implements WireRecord {

    /** How it is read. */
    public static final Shape<Unplaced> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String file = members_.required("file", Shapes.TEXT);
                        final Long line = members_.required("line", Shapes.WHOLE);
                        final String note = members_.required("note", Shapes.TEXT);
                        final Boolean failure = members_.required("failure", Shapes.TRUTH);
                        if (!members_.sound()
                                || file == null
                                || line == null
                                || note == null
                                || failure == null) {
                            return null;
                        }
                        return new Unplaced(file, line, note, failure);
                    });

    /** Refuses a missing member and copies the lists. */
    public Unplaced {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(note, "note");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Unplaced> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("file", this.file);
        document.put("line", this.line);
        document.put("note", this.note);
        document.put("failure", this.failure);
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
        return new Builder().file(this.file).line(this.line).note(this.note).failure(this.failure);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Unplaced[file, line, note, failure]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String file;
        private @Nullable Long line;
        private @Nullable String note;
        private @Nullable Boolean failure;

        private Builder() {}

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
         * Sets failure.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder failure(final boolean value) {
            this.failure = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Unplaced build() {
            return new Unplaced(
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.line, "line"),
                    Objects.requireNonNull(this.note, "note"),
                    Objects.requireNonNull(this.failure, "failure"));
        }
    }
}
