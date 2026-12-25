package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Splits a story of a running plan into new issues.
 *
 * @param issues The new issues, in the order they are made.
 * @param reason Why, one line of words, kept in the plan's events.
 * @param seen The plan's revision the person saw.
 */
public record PlanSplitRequest(List<PlanSplitIssue> issues, String reason, PlanSeen seen)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanSplitRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<PlanSplitIssue> issues =
                                members_.required("issues", Shapes.list(PlanSplitIssue.SHAPE));
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final PlanSeen seen = members_.required("seen", PlanSeen.SHAPE);
                        if (!members_.sound() || issues == null || reason == null || seen == null) {
                            return null;
                        }
                        return new PlanSplitRequest(issues, reason, seen);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanSplitRequest {
        issues = List.copyOf(issues);
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(seen, "seen");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanSplitRequest> read(final @Nullable Object document) {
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
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        document.put("reason", this.reason);
        document.put("seen", this.seen.toDocument());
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
        return new Builder().issues(this.issues).reason(this.reason).seen(this.seen);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanSplitRequest[issues, reason, seen]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param issues As {@link PlanSplitRequest#issues}.
     * @param reason As {@link PlanSplitRequest#reason}.
     * @param seen As {@link PlanSplitRequest#seen}.
     */
    public record Draft(
            @Nullable List<PlanSplitIssue.@Nullable Draft> issues,
            @Nullable String reason,
            PlanSeen.@Nullable Draft seen) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required(
                                                "issues",
                                                Shapes.draftList(PlanSplitIssue.Draft.SHAPE)),
                                        members_.required("reason", Shapes.TEXT),
                                        members_.required("seen", PlanSeen.Draft.SHAPE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanSplitRequest.Draft[issues, reason, seen]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<PlanSplitIssue> issues;
        private @Nullable String reason;
        private @Nullable PlanSeen seen;

        private Builder() {}

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<PlanSplitIssue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets seen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seen(final PlanSeen value) {
            this.seen = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanSplitRequest build() {
            return new PlanSplitRequest(
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.seen, "seen"));
        }
    }
}
