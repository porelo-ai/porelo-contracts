package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Fetch; every member but continues is absent while continues is true, and every one
 * is there once it is false.
 *
 * @param name The name the issue's body gives the attachment, else one made from its address;
 *     cleaned so that it is a file's name: at most 255 bytes, no "/", no control character, not "."
 *     or "..". Its ending need not fit its type.
 * @param contentType Its media type as type/subtype without parameters, as the tracker says it;
 *     application/octet-stream where the tracker says none or one of another form.
 * @param size The bytes written.
 * @param continues The member continues.
 */
public record FetchAnswer(
        @Nullable String name, @Nullable String contentType, @Nullable Long size, boolean continues)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<FetchAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String contentType = members_.optional("contentType", Shapes.TEXT);
                        final Long size = members_.optional("size", Shapes.WHOLE);
                        final Boolean continues = members_.required("continues", Shapes.TRUTH);
                        if (!members_.sound() || continues == null) {
                            return null;
                        }
                        return new FetchAnswer(name, contentType, size, continues);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FetchAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.name != null) {
            document.put("name", this.name);
        }
        if (this.contentType != null) {
            document.put("contentType", this.contentType);
        }
        if (this.size != null) {
            document.put("size", this.size);
        }
        document.put("continues", this.continues);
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
                .name(this.name)
                .contentType(this.contentType)
                .size(this.size)
                .continues(this.continues);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FetchAnswer[name, contentType, size, continues]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String contentType;
        private @Nullable Long size;
        private @Nullable Boolean continues;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
            this.name = value;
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
         * Sets continues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder continues(final boolean value) {
            this.continues = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FetchAnswer build() {
            return new FetchAnswer(
                    this.name,
                    this.contentType,
                    this.size,
                    Objects.requireNonNull(this.continues, "continues"));
        }
    }
}
