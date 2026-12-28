package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of HeldItemFile.
 *
 * @param commit The commit new is read at, in full: HeldItem.originalCommit where the item has one,
 *     whose base is not known, else HeldItem.commit.
 * @param base The commit old is read at, in full, as Porelo kept it when the item was held; named
 *     also when the mirror no longer holds it. Absent when there is none to compare with, and old
 *     is absent then too, or when it is not known, and old is withheld as commitGone.
 * @param old The file at base. Absent only when it has none at the item's path, as for a file added
 *     or renamed, or without a base.
 * @param new_ The file at commit. Absent only when it has none at the item's path, as for a file
 *     removed or renamed.
 */
public record HeldItemFileAnswer(
        String commit,
        @Nullable String base,
        @Nullable HeldItemFileSide old,
        @Nullable HeldItemFileSide new_)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldItemFileAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String base = members_.optional("base", Shapes.TEXT);
                        final HeldItemFileSide old =
                                members_.optional("old", HeldItemFileSide.SHAPE);
                        final HeldItemFileSide new_ =
                                members_.optional("new", HeldItemFileSide.SHAPE);
                        if (!members_.sound() || commit == null) {
                            return null;
                        }
                        return new HeldItemFileAnswer(commit, base, old, new_);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldItemFileAnswer {
        Objects.requireNonNull(commit, "commit");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldItemFileAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("commit", this.commit);
        if (this.base != null) {
            document.put("base", this.base);
        }
        if (this.old != null) {
            document.put("old", this.old.toDocument());
        }
        if (this.new_ != null) {
            document.put("new", this.new_.toDocument());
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
        return new Builder().commit(this.commit).base(this.base).old(this.old).new_(this.new_);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldItemFileAnswer[commit, base, old, new_]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String commit;
        private @Nullable String base;
        private @Nullable HeldItemFileSide old;
        private @Nullable HeldItemFileSide new_;

        private Builder() {}

        /**
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
            return this;
        }

        /**
         * Sets base.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder base(final @Nullable String value) {
            this.base = value;
            return this;
        }

        /**
         * Sets old.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder old(final @Nullable HeldItemFileSide value) {
            this.old = value;
            return this;
        }

        /**
         * Sets new_.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder new_(final @Nullable HeldItemFileSide value) {
            this.new_ = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldItemFileAnswer build() {
            return new HeldItemFileAnswer(
                    Objects.requireNonNull(this.commit, "commit"), this.base, this.old, this.new_);
        }
    }
}
