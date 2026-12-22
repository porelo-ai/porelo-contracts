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
 * A list of issues to hold: exactly, or added and removed.
 *
 * @param exactly The member exactly.
 * @param added The member added.
 * @param removed The member removed.
 */
public record MembersOfIssues(
        @Nullable List<IssueId> exactly,
        @Nullable List<IssueId> added,
        @Nullable List<IssueId> removed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<MembersOfIssues> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<IssueId> exactly =
                                members_.optional("exactly", Shapes.list(IssueId.SHAPE));
                        final List<IssueId> added =
                                members_.optional("added", Shapes.list(IssueId.SHAPE));
                        final List<IssueId> removed =
                                members_.optional("removed", Shapes.list(IssueId.SHAPE));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new MembersOfIssues(exactly, added, removed);
                    });

    /** Refuses a missing member and copies the lists. */
    public MembersOfIssues {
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
    public static Reading<MembersOfIssues> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.exactly != null) {
            document.put("exactly", Shapes.each(this.exactly, each1 -> each1.toDocument()));
        }
        if (this.added != null) {
            document.put("added", Shapes.each(this.added, each1 -> each1.toDocument()));
        }
        if (this.removed != null) {
            document.put("removed", Shapes.each(this.removed, each1 -> each1.toDocument()));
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
        return "MembersOfIssues[exactly, added, removed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<IssueId> exactly;
        private @Nullable List<IssueId> added;
        private @Nullable List<IssueId> removed;

        private Builder() {}

        /**
         * Sets exactly.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder exactly(final @Nullable List<IssueId> value) {
            this.exactly = value;
            return this;
        }

        /**
         * Sets added.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder added(final @Nullable List<IssueId> value) {
            this.added = value;
            return this;
        }

        /**
         * Sets removed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder removed(final @Nullable List<IssueId> value) {
            this.removed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MembersOfIssues build() {
            return new MembersOfIssues(this.exactly, this.added, this.removed);
        }
    }
}
