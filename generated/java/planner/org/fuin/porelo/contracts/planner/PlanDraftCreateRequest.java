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
 * The issues of a new draft, in the person's order.
 *
 * @param issues The member issues.
 */
public record PlanDraftCreateRequest(List<PlanDraftIssue> issues) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDraftCreateRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<PlanDraftIssue> issues =
                                members_.required("issues", Shapes.list(PlanDraftIssue.SHAPE));
                        if (!members_.sound() || issues == null) {
                            return null;
                        }
                        return new PlanDraftCreateRequest(issues);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDraftCreateRequest {
        issues = List.copyOf(issues);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDraftCreateRequest> read(final @Nullable Object document) {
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
        return new Builder().issues(this.issues);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDraftCreateRequest[issues]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param issues As {@link PlanDraftCreateRequest#issues}.
     */
    public record Draft(@Nullable List<PlanDraftIssue.@Nullable Draft> issues) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required(
                                                "issues",
                                                Shapes.draftList(PlanDraftIssue.Draft.SHAPE))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanDraftCreateRequest.Draft[issues]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<PlanDraftIssue> issues;

        private Builder() {}

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<PlanDraftIssue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDraftCreateRequest build() {
            return new PlanDraftCreateRequest(Objects.requireNonNull(this.issues, "issues"));
        }
    }
}
