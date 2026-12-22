package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A list of names to hold: exactly, or added and removed.
 *
 * @param exactly The member exactly.
 * @param added The member added.
 * @param removed The member removed.
 */
public record Members(
        @Nullable List<String> exactly,
        @Nullable List<String> added,
        @Nullable List<String> removed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Members> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> exactly =
                                members_.optional("exactly", Shapes.list(Shapes.TEXT));
                        final List<String> added =
                                members_.optional("added", Shapes.list(Shapes.TEXT));
                        final List<String> removed =
                                members_.optional("removed", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new Members(exactly, added, removed);
                    });

    /** Refuses a missing member and copies the lists. */
    public Members {
        exactly = exactly == null ? null : List.copyOf(exactly);
        added = added == null ? null : List.copyOf(added);
        removed = removed == null ? null : List.copyOf(removed);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Members> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.exactly != null) {
            document.put("exactly", this.exactly);
        }
        if (this.added != null) {
            document.put("added", this.added);
        }
        if (this.removed != null) {
            document.put("removed", this.removed);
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
        return new Builder().exactly(this.exactly).added(this.added).removed(this.removed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Members[exactly, added, removed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> exactly;
        private @Nullable List<String> added;
        private @Nullable List<String> removed;

        private Builder() {}

        /**
         * Sets exactly.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder exactly(final @Nullable List<String> value) {
            this.exactly = value;
            return this;
        }

        /**
         * Sets added.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder added(final @Nullable List<String> value) {
            this.added = value;
            return this;
        }

        /**
         * Sets removed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder removed(final @Nullable List<String> value) {
            this.removed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Members build() {
            return new Members(this.exactly, this.added, this.removed);
        }
    }
}
