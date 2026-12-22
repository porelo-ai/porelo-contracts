package org.fuin.porelo.contracts.daemon.taskreports;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A picture a task showed its person, as Porelo kept it: Porelo's own copy, named by Porelo's
 * number.
 *
 * @param number The task's own sequence, 1, 2, ...; never reused, also after the task is removed.
 * @param at When the host kept it, ISO-8601 UTC.
 * @param kind png, jpeg, webp, gif or svg, as Porelo read it from the bytes, never from the file's
 *     name.
 * @param size The kept bytes; for an svg, the cleaned ones.
 * @param sha256 Lower-case hex SHA-256 of the kept bytes; for an svg, of the cleaned ones.
 * @param width In pixels, read from the picture's header; for an svg from its root's width and
 *     height, else its viewBox, and absent when it states none.
 * @param height The member height.
 * @param name The file name the agent gave, cleaned to display text (at most 128 characters, no
 *     control or bidirectional characters, no path). Shown only as text: never a path, link or name
 *     to open.
 * @param dropped true when this draft was pushed out past limits.shown: Porelo no longer keeps it,
 *     and ShownContent answers NoSuchDraft for it. Absent otherwise.
 */
public record ShownDraft(
        long number,
        String at,
        String kind,
        long size,
        String sha256,
        @Nullable Long width,
        @Nullable Long height,
        String name,
        @Nullable Boolean dropped)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ShownDraft> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long number = members_.required("number", Shapes.WHOLE);
                        final String at = members_.required("at", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final Long size = members_.required("size", Shapes.WHOLE);
                        final String sha256 = members_.required("sha256", Shapes.TEXT);
                        final Long width = members_.optional("width", Shapes.WHOLE);
                        final Long height = members_.optional("height", Shapes.WHOLE);
                        final String name = members_.required("name", Shapes.TEXT);
                        final Boolean dropped = members_.optional("dropped", Shapes.TRUTH);
                        if (!members_.sound()
                                || number == null
                                || at == null
                                || kind == null
                                || size == null
                                || sha256 == null
                                || name == null) {
                            return null;
                        }
                        return new ShownDraft(
                                number, at, kind, size, sha256, width, height, name, dropped);
                    });

    /** Refuses a missing member and copies the lists. */
    public ShownDraft {
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ShownDraft> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("number", this.number);
        document.put("at", this.at);
        document.put("kind", this.kind);
        document.put("size", this.size);
        document.put("sha256", this.sha256);
        if (this.width != null) {
            document.put("width", this.width);
        }
        if (this.height != null) {
            document.put("height", this.height);
        }
        document.put("name", this.name);
        if (this.dropped != null) {
            document.put("dropped", this.dropped);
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
                .number(this.number)
                .at(this.at)
                .kind(this.kind)
                .size(this.size)
                .sha256(this.sha256)
                .width(this.width)
                .height(this.height)
                .name(this.name)
                .dropped(this.dropped);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ShownDraft[number, at, kind, size, sha256, width, height, name, dropped]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long number;
        private @Nullable String at;
        private @Nullable String kind;
        private @Nullable Long size;
        private @Nullable String sha256;
        private @Nullable Long width;
        private @Nullable Long height;
        private @Nullable String name;
        private @Nullable Boolean dropped;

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
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets size.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder size(final long value) {
            this.size = value;
            return this;
        }

        /**
         * Sets sha256.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sha256(final String value) {
            this.sha256 = value;
            return this;
        }

        /**
         * Sets width.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder width(final @Nullable Long value) {
            this.width = value;
            return this;
        }

        /**
         * Sets height.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder height(final @Nullable Long value) {
            this.height = value;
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
         * Sets dropped.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder dropped(final @Nullable Boolean value) {
            this.dropped = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ShownDraft build() {
            return new ShownDraft(
                    Objects.requireNonNull(this.number, "number"),
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.size, "size"),
                    Objects.requireNonNull(this.sha256, "sha256"),
                    this.width,
                    this.height,
                    Objects.requireNonNull(this.name, "name"),
                    this.dropped);
        }
    }
}
