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
 *     may choose; `github` when GitHub's tracker keeps them, as the mock mode answers too.
 * @param items Present only for `local`: the directory the planner uses, the default included. It
 *     is named absolute, unlike a path in a refusal's reason, since it is the person's own choice,
 *     shown to them and offered as where a folder dialog opens, and the answer goes only over the
 *     person's socket. A kept or default directory that is no ItemsDirectory is never answered
 *     here: the project's reads are refused as ItemsDirectoryRefused instead.
 * @param default_ Present only for `local`: the project's default directory, which `items` equals
 *     while no other directory is kept and which a PUT of `null` goes back to; a window offers
 *     going back to it only while `items` differs.
 */
public record Tracker(String kind, @Nullable String items, @Nullable String default_)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Tracker> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String items = members_.optional("items", Shapes.TEXT);
                        final String default_ = members_.optional("default", Shapes.TEXT);
                        if (!members_.sound() || kind == null) {
                            return null;
                        }
                        return new Tracker(kind, items, default_);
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
        return new Builder().kind(this.kind).items(this.items).default_(this.default_);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Tracker[kind, items, default_]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** github. */
        public static final String GITHUB = "github";

        /** local. */
        public static final String LOCAL = "local";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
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
                    Objects.requireNonNull(this.kind, "kind"), this.items, this.default_);
        }
    }
}
