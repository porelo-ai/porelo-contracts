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
 * One issue of the idea, saved in the workflow's first state in its repository.
 *
 * @param repository One of the project's repositories, named by no other issue of the idea.
 * @param title One line.
 * @param mustBeTrue The paragraph the issue's file opens with; not blank.
 * @param size The member size.
 * @param worker Who works the issue, as the person chose it.
 */
public record IdeaIssue(
        String repository, String title, String mustBeTrue, @Nullable Size size, IdeaWorker worker)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<IdeaIssue> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String mustBeTrue = members_.required("mustBeTrue", Shapes.TEXT);
                        final Size size = members_.optional("size", Shapes.word(Size::of));
                        final IdeaWorker worker =
                                members_.required("worker", Shapes.word(IdeaWorker::of));
                        if (!members_.sound()
                                || repository == null
                                || title == null
                                || mustBeTrue == null
                                || worker == null) {
                            return null;
                        }
                        return new IdeaIssue(repository, title, mustBeTrue, size, worker);
                    });

    /** Refuses a missing member and copies the lists. */
    public IdeaIssue {
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(mustBeTrue, "mustBeTrue");
        Objects.requireNonNull(worker, "worker");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IdeaIssue> read(final @Nullable Object document) {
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
        document.put("repository", this.repository);
        document.put("title", this.title);
        document.put("mustBeTrue", this.mustBeTrue);
        if (this.size != null) {
            document.put("size", this.size.text());
        }
        document.put("worker", this.worker.text());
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
                .repository(this.repository)
                .title(this.title)
                .mustBeTrue(this.mustBeTrue)
                .size(this.size)
                .worker(this.worker);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IdeaIssue[repository, title, mustBeTrue, size, worker]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param repository As {@link IdeaIssue#repository}.
     * @param title As {@link IdeaIssue#title}.
     * @param mustBeTrue As {@link IdeaIssue#mustBeTrue}.
     * @param size As {@link IdeaIssue#size}.
     * @param worker As {@link IdeaIssue#worker}.
     */
    public record Draft(
            @Nullable String repository,
            @Nullable String title,
            @Nullable String mustBeTrue,
            @Nullable Size size,
            @Nullable IdeaWorker worker) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("repository", Shapes.TEXT),
                                        members_.required("title", Shapes.TEXT),
                                        members_.required("mustBeTrue", Shapes.TEXT),
                                        members_.optional("size", Shapes.word(Size::of)),
                                        members_.required("worker", Shapes.word(IdeaWorker::of))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "IdeaIssue.Draft[repository, title, mustBeTrue, size, worker]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable String title;
        private @Nullable String mustBeTrue;
        private @Nullable Size size;
        private @Nullable IdeaWorker worker;

        private Builder() {}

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
         * Sets size.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder size(final @Nullable Size value) {
            this.size = value;
            return this;
        }

        /**
         * Sets worker.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder worker(final IdeaWorker value) {
            this.worker = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public IdeaIssue build() {
            return new IdeaIssue(
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.mustBeTrue, "mustBeTrue"),
                    this.size,
                    Objects.requireNonNull(this.worker, "worker"));
        }
    }
}
