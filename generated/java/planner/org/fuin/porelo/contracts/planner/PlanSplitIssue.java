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
 * One new issue of a split.
 *
 * @param title One line without control characters, as NewIssueRequest takes it.
 * @param mustBeTrue The paragraph the issue's text opens with, as NewIssueRequest takes it.
 * @param estimateMinutes Its estimate, which counts against the story's bound.
 * @param repository The repository of the project it is made in.
 */
public record PlanSplitIssue(
        String title, String mustBeTrue, long estimateMinutes, String repository)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanSplitIssue> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String title = members_.required("title", Shapes.TEXT);
                        final String mustBeTrue = members_.required("mustBeTrue", Shapes.TEXT);
                        final Long estimateMinutes =
                                members_.required("estimateMinutes", Shapes.WHOLE);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        if (!members_.sound()
                                || title == null
                                || mustBeTrue == null
                                || estimateMinutes == null
                                || repository == null) {
                            return null;
                        }
                        return new PlanSplitIssue(title, mustBeTrue, estimateMinutes, repository);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanSplitIssue {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(mustBeTrue, "mustBeTrue");
        Objects.requireNonNull(repository, "repository");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanSplitIssue> read(final @Nullable Object document) {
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
        document.put("title", this.title);
        document.put("mustBeTrue", this.mustBeTrue);
        document.put("estimateMinutes", this.estimateMinutes);
        document.put("repository", this.repository);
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
                .title(this.title)
                .mustBeTrue(this.mustBeTrue)
                .estimateMinutes(this.estimateMinutes)
                .repository(this.repository);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanSplitIssue[title, mustBeTrue, estimateMinutes, repository]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param title As {@link PlanSplitIssue#title}.
     * @param mustBeTrue As {@link PlanSplitIssue#mustBeTrue}.
     * @param estimateMinutes As {@link PlanSplitIssue#estimateMinutes}.
     * @param repository As {@link PlanSplitIssue#repository}.
     */
    public record Draft(
            @Nullable String title,
            @Nullable String mustBeTrue,
            @Nullable Long estimateMinutes,
            @Nullable String repository) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("title", Shapes.TEXT),
                                        members_.required("mustBeTrue", Shapes.TEXT),
                                        members_.required("estimateMinutes", Shapes.WHOLE),
                                        members_.required("repository", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanSplitIssue.Draft[title, mustBeTrue, estimateMinutes, repository]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String title;
        private @Nullable String mustBeTrue;
        private @Nullable Long estimateMinutes;
        private @Nullable String repository;

        private Builder() {}

        /**
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets mustBeTrue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mustBeTrue(final String value) {
            this.mustBeTrue = value;
            return this;
        }

        /**
         * Sets estimateMinutes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder estimateMinutes(final long value) {
            this.estimateMinutes = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanSplitIssue build() {
            return new PlanSplitIssue(
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.mustBeTrue, "mustBeTrue"),
                    Objects.requireNonNull(this.estimateMinutes, "estimateMinutes"),
                    Objects.requireNonNull(this.repository, "repository"));
        }
    }
}
