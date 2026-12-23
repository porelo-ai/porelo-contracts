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
 * Where the planner keeps a project's stories and issues.
 *
 * @param kind `local` when the planner keeps them in a directory of this computer, which the person
 *     may choose; `adapter` when a tracker keeps them that the planner reads and writes through an
 *     adapter, whatever forge it is.
 * @param adapter Present only for `adapter`, and always then: the name of the adapter, as its
 *     executable is found.
 * @param displayName Present only for `adapter`: the name of the tracker's product to show to a
 *     person, such as GitHub, as the adapter names it; absent where it names none, and a window
 *     then shows `adapter`.
 * @param items Present only for `local`: the directory the planner uses, the default included. It
 *     is named absolute, unlike a path in a refusal's reason, since it is the person's own choice,
 *     shown to them and offered as where a folder dialog opens, and the answer goes only over the
 *     person's socket. A kept or default directory that is no ItemsDirectory is never answered
 *     here: the project's reads are refused as ItemsDirectoryRefused instead.
 * @param default_ Present only for `local`: the project's default directory, which `items` equals
 *     while no other directory is kept and which a PUT of `null` goes back to; a window offers
 *     going back to it only while `items` differs.
 */
public record Tracker(
        String kind,
        @Nullable String adapter,
        @Nullable String displayName,
        @Nullable String items,
        @Nullable String default_)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Tracker> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String adapter = members_.optional("adapter", Shapes.TEXT);
                        final String displayName = members_.optional("displayName", Shapes.TEXT);
                        final String items = members_.optional("items", Shapes.TEXT);
                        final String default_ = members_.optional("default", Shapes.TEXT);
                        if (!members_.sound() || kind == null) {
                            return null;
                        }
                        return new Tracker(kind, adapter, displayName, items, default_);
                    });

    /** Refuses a missing member and copies the lists. */
    public Tracker {
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Tracker> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        if (this.adapter != null) {
            document.put("adapter", this.adapter);
        }
        if (this.displayName != null) {
            document.put("displayName", this.displayName);
        }
        if (this.items != null) {
            document.put("items", this.items);
        }
        if (this.default_ != null) {
            document.put("default", this.default_);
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
                .kind(this.kind)
                .adapter(this.adapter)
                .displayName(this.displayName)
                .items(this.items)
                .default_(this.default_);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Tracker[kind, adapter, displayName, items, default_]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** adapter. */
        public static final String ADAPTER = "adapter";

        /** local. */
        public static final String LOCAL = "local";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String adapter;
        private @Nullable String displayName;
        private @Nullable String items;
        private @Nullable String default_;

        private Builder() {}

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
         * Sets adapter.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder adapter(final @Nullable String value) {
            this.adapter = value;
            return this;
        }

        /**
         * Sets displayName.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder displayName(final @Nullable String value) {
            this.displayName = value;
            return this;
        }

        /**
         * Sets items.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder items(final @Nullable String value) {
            this.items = value;
            return this;
        }

        /**
         * Sets default_.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder default_(final @Nullable String value) {
            this.default_ = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Tracker build() {
            return new Tracker(
                    Objects.requireNonNull(this.kind, "kind"),
                    this.adapter,
                    this.displayName,
                    this.items,
                    this.default_);
        }
    }
}
