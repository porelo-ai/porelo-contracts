package org.fuin.porelo.contracts.daemon.machine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One folder in a folder.
 *
 * @param name The member name.
 * @param path The member path.
 * @param checkout Whether it holds a .git, a worktree's file too. False when the account cannot
 *     open it.
 * @param link Whether it is a link to a folder.
 * @param readable Whether the account can open it and list what is in it.
 */
public record FolderEntry(
        String name, String path, boolean checkout, boolean link, boolean readable)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<FolderEntry> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String path = members_.required("path", Shapes.TEXT);
                        final Boolean checkout = members_.required("checkout", Shapes.TRUTH);
                        final Boolean link = members_.required("link", Shapes.TRUTH);
                        final Boolean readable = members_.required("readable", Shapes.TRUTH);
                        if (!members_.sound()
                                || name == null
                                || path == null
                                || checkout == null
                                || link == null
                                || readable == null) {
                            return null;
                        }
                        return new FolderEntry(name, path, checkout, link, readable);
                    });

    /** Refuses a missing member and copies the lists. */
    public FolderEntry {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(path, "path");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FolderEntry> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("path", this.path);
        document.put("checkout", this.checkout);
        document.put("link", this.link);
        document.put("readable", this.readable);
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
                .path(this.path)
                .checkout(this.checkout)
                .link(this.link)
                .readable(this.readable);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FolderEntry[name, path, checkout, link, readable]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String path;
        private @Nullable Boolean checkout;
        private @Nullable Boolean link;
        private @Nullable Boolean readable;

        private Builder() {}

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
         * Sets checkout.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder checkout(final boolean value) {
            this.checkout = value;
            return this;
        }

        /**
         * Sets link.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder link(final boolean value) {
            this.link = value;
            return this;
        }

        /**
         * Sets readable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readable(final boolean value) {
            this.readable = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FolderEntry build() {
            return new FolderEntry(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.checkout, "checkout"),
                    Objects.requireNonNull(this.link, "link"),
                    Objects.requireNonNull(this.readable, "readable"));
        }
    }
}
