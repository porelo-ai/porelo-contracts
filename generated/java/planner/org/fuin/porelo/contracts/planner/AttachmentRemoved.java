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
 * The answer to a removed attachment: the save, and that the file stays.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param versions The new version of each item a write changed, by item id, read from the board the
 *     save left, in the form `seen` takes: the items the write targets, any item it made, and every
 *     story that held or now holds an issue it wrote, so a next write that changes such a story's
 *     list finds its version here. A caller sends its next write's `seen` from it and needs no read
 *     between two writes. An item the board no longer holds as one item is left out. If the
 *     read-back fails, items whose new versions are unknown are left out. A write that changes
 *     nothing answers its targets' current versions. The keys are the planner's own item ids, so no
 *     pattern is repeated for them here and an agent's tool takes the answer whole.
 * @param fileStays Always true: the file stays at the tracker for whoever has its address and may
 *     read it; only the text no longer links it.
 */
public record AttachmentRemoved(String revision, Map<String, String> versions, boolean fileStays)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AttachmentRemoved> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final Map<String, String> versions =
                                members_.required("versions", Shapes.map(Shapes.TEXT));
                        final Boolean fileStays = members_.required("fileStays", Shapes.TRUTH);
                        if (!members_.sound()
                                || revision == null
                                || versions == null
                                || fileStays == null) {
                            return null;
                        }
                        return new AttachmentRemoved(revision, versions, fileStays);
                    });

    /** Refuses a missing member and copies the lists. */
    public AttachmentRemoved {
        Objects.requireNonNull(revision, "revision");
        versions = Shapes.copy(versions);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AttachmentRemoved> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("versions", this.versions);
        document.put("fileStays", this.fileStays);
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
                .revision(this.revision)
                .versions(this.versions)
                .fileStays(this.fileStays);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AttachmentRemoved[revision, versions, fileStays]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable Map<String, String> versions;
        private @Nullable Boolean fileStays;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final String value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets versions.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder versions(final Map<String, String> value) {
            this.versions = value;
            return this;
        }

        /**
         * Sets fileStays.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fileStays(final boolean value) {
            this.fileStays = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AttachmentRemoved build() {
            return new AttachmentRemoved(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.versions, "versions"),
                    Objects.requireNonNull(this.fileStays, "fileStays"));
        }
    }
}
