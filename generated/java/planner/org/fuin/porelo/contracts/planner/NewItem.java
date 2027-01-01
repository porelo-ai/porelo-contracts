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
 * One new issue. Without a state the issue is made in the workflow's first state. Under a story
 * that stands in the pre-analysis it is made in the first state after it, whatever open state is
 * named; a closed or unknown state is refused.
 *
 * @param key A key of the caller's naming a new issue inside one body.
 * @param repository The name of a project or a repository.
 * @param title The member title.
 * @param parts The text by parts; whatMustBeTrue is required.
 * @param size The member size.
 * @param estimateMinutes The issue's estimate in minutes, written with its other field values in
 *     the save that makes it, within the bounds setIssueFields takes; one out of bounds refuses the
 *     whole change before anything is written. Left out, the issue has none.
 * @param state The member state.
 * @param priority A story's priority, the highest first.
 * @param worker Who works an issue, an agent through the tasks the planner starts or a person by
 *     hand.
 * @param story An existing issue's or story's id, or the key of a new issue of the same body.
 * @param blockedBy The member blockedBy.
 */
public record NewItem(
        String key,
        String repository,
        String title,
        TextParts parts,
        @Nullable Size size,
        @Nullable Long estimateMinutes,
        @Nullable String state,
        @Nullable Priority priority,
        @Nullable Worker worker,
        @Nullable String story,
        @Nullable List<String> blockedBy)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<NewItem> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final TextParts parts = members_.required("parts", TextParts.SHAPE);
                        final Size size = members_.optional("size", Shapes.word(Size::of));
                        final Long estimateMinutes =
                                members_.optional("estimateMinutes", Shapes.WHOLE);
                        final String state = members_.optional("state", Shapes.TEXT);
                        final Priority priority =
                                members_.optional("priority", Shapes.word(Priority::of));
                        final Worker worker = members_.optional("worker", Shapes.word(Worker::of));
                        final String story = members_.optional("story", Shapes.TEXT);
                        final List<String> blockedBy =
                                members_.optional("blockedBy", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || key == null
                                || repository == null
                                || title == null
                                || parts == null) {
                            return null;
                        }
                        return new NewItem(
                                key,
                                repository,
                                title,
                                parts,
                                size,
                                estimateMinutes,
                                state,
                                priority,
                                worker,
                                story,
                                blockedBy);
                    });

    /** Refuses a missing member and copies the lists. */
    public NewItem {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(parts, "parts");
        blockedBy = blockedBy == null ? null : List.copyOf(blockedBy);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NewItem> read(final @Nullable Object document) {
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
        document.put("key", this.key);
        document.put("repository", this.repository);
        document.put("title", this.title);
        document.put("parts", this.parts.toDocument());
        if (this.size != null) {
            document.put("size", this.size.text());
        }
        if (this.estimateMinutes != null) {
            document.put("estimateMinutes", this.estimateMinutes);
        }
        if (this.state != null) {
            document.put("state", this.state);
        }
        if (this.priority != null) {
            document.put("priority", this.priority.text());
        }
        if (this.worker != null) {
            document.put("worker", this.worker.text());
        }
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.blockedBy != null) {
            document.put("blockedBy", this.blockedBy);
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
                .key(this.key)
                .repository(this.repository)
                .title(this.title)
                .parts(this.parts)
                .size(this.size)
                .estimateMinutes(this.estimateMinutes)
                .state(this.state)
                .priority(this.priority)
                .worker(this.worker)
                .story(this.story)
                .blockedBy(this.blockedBy);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NewItem[key, repository, title, parts, size, estimateMinutes, state, priority,"
                   + " worker, story, blockedBy]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param key As {@link NewItem#key}.
     * @param repository As {@link NewItem#repository}.
     * @param title As {@link NewItem#title}.
     * @param parts As {@link NewItem#parts}.
     * @param size As {@link NewItem#size}.
     * @param estimateMinutes As {@link NewItem#estimateMinutes}.
     * @param state As {@link NewItem#state}.
     * @param priority As {@link NewItem#priority}.
     * @param worker As {@link NewItem#worker}.
     * @param story As {@link NewItem#story}.
     * @param blockedBy As {@link NewItem#blockedBy}.
     */
    public record Draft(
            @Nullable String key,
            @Nullable String repository,
            @Nullable String title,
            TextParts.@Nullable Draft parts,
            @Nullable Size size,
            @Nullable Long estimateMinutes,
            @Nullable String state,
            @Nullable Priority priority,
            @Nullable Worker worker,
            @Nullable String story,
            @Nullable List<@Nullable String> blockedBy) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("key", Shapes.TEXT),
                                        members_.required("repository", Shapes.TEXT),
                                        members_.required("title", Shapes.TEXT),
                                        members_.required("parts", TextParts.Draft.SHAPE),
                                        members_.optional("size", Shapes.word(Size::of)),
                                        members_.optional("estimateMinutes", Shapes.WHOLE),
                                        members_.optional("state", Shapes.TEXT),
                                        members_.optional("priority", Shapes.word(Priority::of)),
                                        members_.optional("worker", Shapes.word(Worker::of)),
                                        members_.optional("story", Shapes.TEXT),
                                        members_.optional(
                                                "blockedBy", Shapes.draftList(Shapes.TEXT))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY =
                new Draft(null, null, null, null, null, null, null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "NewItem.Draft[key, repository, title, parts, size, estimateMinutes, state,"
                       + " priority, worker, story, blockedBy]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable String repository;
        private @Nullable String title;
        private @Nullable TextParts parts;
        private @Nullable Size size;
        private @Nullable Long estimateMinutes;
        private @Nullable String state;
        private @Nullable Priority priority;
        private @Nullable Worker worker;
        private @Nullable String story;
        private @Nullable List<String> blockedBy;

        private Builder() {}

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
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
         * Sets parts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder parts(final TextParts value) {
            this.parts = value;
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
         * Sets estimateMinutes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder estimateMinutes(final @Nullable Long value) {
            this.estimateMinutes = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder state(final @Nullable String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets priority.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder priority(final @Nullable Priority value) {
            this.priority = value;
            return this;
        }

        /**
         * Sets worker.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder worker(final @Nullable Worker value) {
            this.worker = value;
            return this;
        }

        /**
         * Sets story.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder story(final @Nullable String value) {
            this.story = value;
            return this;
        }

        /**
         * Sets blockedBy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder blockedBy(final @Nullable List<String> value) {
            this.blockedBy = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NewItem build() {
            return new NewItem(
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.parts, "parts"),
                    this.size,
                    this.estimateMinutes,
                    this.state,
                    this.priority,
                    this.worker,
                    this.story,
                    this.blockedBy);
        }
    }
}
