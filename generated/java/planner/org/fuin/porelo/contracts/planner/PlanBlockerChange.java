package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One more blocker of an issue, which counts in this plan alone. The tracker's blockers stay. One
 * the issue already has in this plan or on the tracker changes nothing, and no call takes one away
 * again.
 *
 * @param issue The issue that waits.
 * @param blockedBy The issue it waits for.
 */
public record PlanBlockerChange(String issue, String blockedBy) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanBlockerChange> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String blockedBy = members_.required("blockedBy", Shapes.TEXT);
                        if (!members_.sound() || issue == null || blockedBy == null) {
                            return null;
                        }
                        return new PlanBlockerChange(issue, blockedBy);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanBlockerChange {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(blockedBy, "blockedBy");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanBlockerChange> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("issue", this.issue);
        document.put("blockedBy", this.blockedBy);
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
        return new Builder().issue(this.issue).blockedBy(this.blockedBy);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanBlockerChange[issue, blockedBy]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param issue As {@link PlanBlockerChange#issue}.
     * @param blockedBy As {@link PlanBlockerChange#blockedBy}.
     */
    public record Draft(@Nullable String issue, @Nullable String blockedBy) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("issue", Shapes.TEXT),
                                        members_.required("blockedBy", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanBlockerChange.Draft[issue, blockedBy]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable String blockedBy;

        private Builder() {}

        /**
         * Sets issue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issue(final String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets blockedBy.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder blockedBy(final String value) {
            this.blockedBy = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanBlockerChange build() {
            return new PlanBlockerChange(
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.blockedBy, "blockedBy"));
        }
    }
}
