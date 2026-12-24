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
 * One file attached to an issue or a story, as its text links it.
 *
 * @param id An attachment's id, opaque. It holds only for the version of the item it was read with:
 *     read the item again after any write to it.
 * @param name The link's words, without control characters and marks of the writing direction; the
 *     id when nothing else is left.
 * @param url The file's address at the tracker, as the text holds it.
 * @param image Whether the text shows it as an image, or its type is one of the board's `images`.
 * @param contentType The media type told from the name's ending, or null when it tells none;
 *     fetchAttachment answers the file's own.
 * @param size The size in bytes as the text names it, so rounded as it is written there, or null
 *     when it names none.
 * @param place ATTACHMENTS for an entry of the item's section Attachments, of one line or of two
 *     parts, TEXT for a link elsewhere in its text, which removeAttachment does not take out. A
 *     caller takes a word it does not know as TEXT.
 */
public record Attachment(
        String id,
        String name,
        String url,
        boolean image,
        @Nullable String contentType,
        @Nullable Long size,
        String place)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Attachment> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String url = members_.required("url", Shapes.TEXT);
                        final Boolean image = members_.required("image", Shapes.TRUTH);
                        final String contentType = members_.nullable("contentType", Shapes.TEXT);
                        final Long size = members_.nullable("size", Shapes.WHOLE);
                        final String place = members_.required("place", Shapes.TEXT);
                        if (!members_.sound()
                                || id == null
                                || name == null
                                || url == null
                                || image == null
                                || place == null) {
                            return null;
                        }
                        return new Attachment(id, name, url, image, contentType, size, place);
                    });

    /** Refuses a missing member and copies the lists. */
    public Attachment {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(place, "place");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Attachment> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("name", this.name);
        document.put("url", this.url);
        document.put("image", this.image);
        document.put("contentType", this.contentType);
        document.put("size", this.size);
        document.put("place", this.place);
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
                .id(this.id)
                .name(this.name)
                .url(this.url)
                .image(this.image)
                .contentType(this.contentType)
                .size(this.size)
                .place(this.place);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Attachment[id, name, url, image, contentType, size, place]";
    }

    /** The words {@code place} has today; a reader passes over one it does not know. */
    public static final class PlaceWords {
        /** ATTACHMENTS. */
        public static final String ATTACHMENTS = "ATTACHMENTS";

        /** TEXT. */
        public static final String TEXT = "TEXT";

        private PlaceWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String name;
        private @Nullable String url;
        private @Nullable Boolean image;
        private @Nullable String contentType;
        private @Nullable Long size;
        private @Nullable String place;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets url.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder url(final String value) {
            this.url = value;
            return this;
        }

        /**
         * Sets image.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder image(final boolean value) {
            this.image = value;
            return this;
        }

        /**
         * Sets contentType.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder contentType(final @Nullable String value) {
            this.contentType = value;
            return this;
        }

        /**
         * Sets size.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder size(final @Nullable Long value) {
            this.size = value;
            return this;
        }

        /**
         * Sets place.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder place(final String value) {
            this.place = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Attachment build() {
            return new Attachment(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.url, "url"),
                    Objects.requireNonNull(this.image, "image"),
                    this.contentType,
                    this.size,
                    Objects.requireNonNull(this.place, "place"));
        }
    }
}
