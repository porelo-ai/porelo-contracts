package org.fuin.porelo.contracts.daemon.machine;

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
 * The answer of Folder.
 *
 * @param path The folder as it was named, without . and .. in it; a link in it stays.
 * @param parent The folder above it, absent for the root.
 * @param home The account's home.
 * @param checkout Whether the folder is itself a checkout.
 * @param entries The member entries.
 * @param next The member next.
 */
public record FolderAnswer(
        String path,
        @Nullable String parent,
        String home,
        boolean checkout,
        List<FolderEntry> entries,
        @Nullable Long next)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<FolderAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String parent = members_.optional("parent", Shapes.TEXT);
                        final String home = members_.required("home", Shapes.TEXT);
                        final Boolean checkout = members_.required("checkout", Shapes.TRUTH);
                        final List<FolderEntry> entries =
                                members_.required("entries", Shapes.list(FolderEntry.SHAPE));
                        final Long next = members_.optional("next", Shapes.WHOLE);
                        if (!members_.sound()
                                || path == null
                                || home == null
                                || checkout == null
                                || entries == null) {
                            return null;
                        }
                        return new FolderAnswer(path, parent, home, checkout, entries, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public FolderAnswer {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(home, "home");
        entries = List.copyOf(entries);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FolderAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("path", this.path);
        if (this.parent != null) {
            document.put("parent", this.parent);
        }
        document.put("home", this.home);
        document.put("checkout", this.checkout);
        document.put("entries", Shapes.each(this.entries, each1 -> each1.toDocument()));
        if (this.next != null) {
            document.put("next", this.next);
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
                .path(this.path)
                .parent(this.parent)
                .home(this.home)
                .checkout(this.checkout)
                .entries(this.entries)
                .next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FolderAnswer[path, parent, home, checkout, entries, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String path;
        private @Nullable String parent;
        private @Nullable String home;
        private @Nullable Boolean checkout;
        private @Nullable List<FolderEntry> entries;
        private @Nullable Long next;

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
         * Sets parent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder parent(final @Nullable String value) {
            this.parent = value;
            return this;
        }

        /**
         * Sets home.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder home(final String value) {
            this.home = value;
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
         * Sets entries.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder entries(final List<FolderEntry> value) {
            this.entries = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable Long value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FolderAnswer build() {
            return new FolderAnswer(
                    Objects.requireNonNull(this.path, "path"),
                    this.parent,
                    Objects.requireNonNull(this.home, "home"),
                    Objects.requireNonNull(this.checkout, "checkout"),
                    Objects.requireNonNull(this.entries, "entries"),
                    this.next);
        }
    }
}
