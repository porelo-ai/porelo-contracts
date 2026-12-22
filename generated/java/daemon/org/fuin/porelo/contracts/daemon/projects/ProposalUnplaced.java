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
 * What an adapter read and could place nowhere.
 *
 * @param file The member file.
 * @param line The member line.
 * @param note The member note.
 * @param adapter The member adapter.
 */
public record ProposalUnplaced(String file, long line, String note, String adapter)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProposalUnplaced> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String file = members_.required("file", Shapes.TEXT);
                        final Long line = members_.required("line", Shapes.WHOLE);
                        final String note = members_.required("note", Shapes.TEXT);
                        final String adapter = members_.required("adapter", Shapes.TEXT);
                        if (!members_.sound()
                                || file == null
                                || line == null
                                || note == null
                                || adapter == null) {
                            return null;
                        }
                        return new ProposalUnplaced(file, line, note, adapter);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProposalUnplaced {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(note, "note");
        Objects.requireNonNull(adapter, "adapter");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProposalUnplaced> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("file", this.file);
        document.put("line", this.line);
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
        return new Builder().file(this.file).line(this.line).note(this.note).adapter(this.adapter);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProposalUnplaced[file, line, note, adapter]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String file;
        private @Nullable Long line;
        private @Nullable String note;
        private @Nullable String adapter;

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
        public ProposalUnplaced build() {
            return new ProposalUnplaced(
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.line, "line"),
                    Objects.requireNonNull(this.note, "note"),
                    Objects.requireNonNull(this.adapter, "adapter"));
        }
    }
}
