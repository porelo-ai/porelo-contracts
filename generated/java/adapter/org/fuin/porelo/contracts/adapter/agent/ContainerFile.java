package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A file to place in the container. path is where; ownerOnly says whether only the task's user may
 * read it.
 *
 * @param path The member path.
 * @param content The member content.
 * @param ownerOnly The member ownerOnly.
 */
public record ContainerFile(String path, String content, boolean ownerOnly) implements WireRecord {

    /** How it is read. */
    public static final Shape<ContainerFile> SHAPE =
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
                        return new ContainerFile(path, content, ownerOnly);
                    });

    /** Refuses a missing member and copies the lists. */
    public ContainerFile {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(content, "content");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ContainerFile> read(final @Nullable Object document) {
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
        return "ContainerFile[path, content, ownerOnly]";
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
        public ContainerFile build() {
            return new ContainerFile(
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.content, "content"),
                    Objects.requireNonNull(this.ownerOnly, "ownerOnly"));
        }
    }
}
