package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What a board takes as attachments; every size is in bytes.
 *
 * @param attach Each media type Attach takes, with the largest file of it.
 * @param image The largest image Fetch writes.
 * @param file The largest file Fetch writes that is no image.
 * @param images The media types that count as images.
 * @param addresses The beginnings of the https addresses the tracker serves its attachments under,
 *     compared as written. A caller finds the attachments of a text by them; that an address begins
 *     so does not say that Fetch takes it, since Fetch judges the whole address.
 * @param removalNote The adapter's own words for a person who removes an attachment, at most 500
 *     characters of plain text, such as that the file stays at the tracker; absent where there is
 *     nothing to say.
 */
public record AttachmentLimits(
        Map<String, Long> attach,
        long image,
        long file,
        List<String> images,
        List<String> addresses,
        @Nullable String removalNote)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AttachmentLimits> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Map<String, Long> attach =
                                members_.required("attach", Shapes.map(Shapes.WHOLE));
                        final Long image = members_.required("image", Shapes.WHOLE);
                        final Long file = members_.required("file", Shapes.WHOLE);
                        final List<String> images =
                                members_.required("images", Shapes.list(Shapes.TEXT));
                        final List<String> addresses =
                                members_.required("addresses", Shapes.list(Shapes.TEXT));
                        final String removalNote = members_.optional("removalNote", Shapes.TEXT);
                        if (!members_.sound()
                                || attach == null
                                || image == null
                                || file == null
                                || images == null
                                || addresses == null) {
                            return null;
                        }
                        return new AttachmentLimits(
                                attach, image, file, images, addresses, removalNote);
                    });

    /** Refuses a missing member and copies the lists. */
    public AttachmentLimits {
        attach = Shapes.copy(attach);
        images = List.copyOf(images);
        addresses = List.copyOf(addresses);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AttachmentLimits> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("attach", this.attach);
        document.put("image", this.image);
        document.put("file", this.file);
        document.put("images", this.images);
        document.put("addresses", this.addresses);
        if (this.removalNote != null) {
            document.put("removalNote", this.removalNote);
        }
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
                .attach(this.attach)
                .image(this.image)
                .file(this.file)
                .images(this.images)
                .addresses(this.addresses)
                .removalNote(this.removalNote);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AttachmentLimits[attach, image, file, images, addresses, removalNote]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Map<String, Long> attach;
        private @Nullable Long image;
        private @Nullable Long file;
        private @Nullable List<String> images;
        private @Nullable List<String> addresses;
        private @Nullable String removalNote;

        private Builder() {}

        /**
         * Sets attach.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder attach(final Map<String, Long> value) {
            this.attach = value;
            return this;
        }

        /**
         * Sets image.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder image(final long value) {
            this.image = value;
            return this;
        }

        /**
         * Sets file.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder file(final long value) {
            this.file = value;
            return this;
        }

        /**
         * Sets images.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder images(final List<String> value) {
            this.images = value;
            return this;
        }

        /**
         * Sets addresses.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder addresses(final List<String> value) {
            this.addresses = value;
            return this;
        }

        /**
         * Sets removalNote.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder removalNote(final @Nullable String value) {
            this.removalNote = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AttachmentLimits build() {
            return new AttachmentLimits(
                    Objects.requireNonNull(this.attach, "attach"),
                    Objects.requireNonNull(this.image, "image"),
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.images, "images"),
                    Objects.requireNonNull(this.addresses, "addresses"),
                    this.removalNote);
        }
    }
}
