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
 * A settings file for the task. path is relative to the task user's home: names joined by single
 * slashes, none blank, "." or "..", with no quote, backslash or control character. ownerOnly says
 * whether only that user may read it.
 *
 * @param path The member path.
 * @param content The member content.
 * @param ownerOnly The member ownerOnly.
 */
public record File(String path, String content, boolean ownerOnly) implements WireRecord {

    /** How it is read. */
    public static final Shape<File> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String content = members_.required("content", Shapes.TEXT);
                        final Boolean ownerOnly = members_.required("ownerOnly", Shapes.TRUTH);
                        if (!members_.sound()
                                || path == null
                                || content == null
                                || ownerOnly == null) {
                            return null;
                        }
                        return new File(path, content, ownerOnly);
                    });

    /** Refuses a missing member and copies the lists. */
    public File {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(content, "content");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<File> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("path", this.path);
        document.put("content", this.content);
        document.put("ownerOnly", this.ownerOnly);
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
        return new Builder().path(this.path).content(this.content).ownerOnly(this.ownerOnly);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "File[path, content, ownerOnly]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String path;
        private @Nullable String content;
        private @Nullable Boolean ownerOnly;

        private Builder() {}

        /**
         * Sets path.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder path(final String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets content.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder content(final String value) {
            this.content = value;
            return this;
        }

        /**
         * Sets ownerOnly.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ownerOnly(final boolean value) {
            this.ownerOnly = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public File build() {
            return new File(
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.content, "content"),
                    Objects.requireNonNull(this.ownerOnly, "ownerOnly"));
        }
    }
}
