package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Given;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Changes of one existing issue; a member left out stays as it is, a part null is removed as
 * setIssueText removes it, and blockedBy is the whole new list.
 *
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param title The member title.
 * @param parts An issue's text by its parts, each by the name setIssueText writes it under; a part
 *     the text does not hold is absent.
 * @param size The member size.
 * @param estimateMinutes The issue's estimate in minutes, written beside its size as setIssueFields
 *     writes it; null clears it. A store that keeps no estimate refuses the update as
 *     setIssueFields does.
 * @param through Taken only beside state: the states the issue passes before its target, in order,
 *     each judged and saved as a move of its own on the board the steps before it leave, so the
 *     issue's history shows each stage. A step the rules refuse refuses the whole move with that
 *     step named (its from and to), and no step of it is saved, while the update's other members
 *     written before it stand and answer PartlySaved; a store failure after a step stood answers
 *     the issue PartlySaved, naming the steps that stand. No closed state is passed, none twice,
 *     and neither the issue's own state nor its target. An issue someone else moved since the call
 *     read it, into a state passed or the target too, is answered ItemChanged and not moved.
 * @param state The member state.
 * @param priority A story's priority, the highest first.
 * @param worker Who works an issue, an agent through the tasks the planner starts or a person by
 *     hand.
 * @param story An existing issue's or story's id, or the key of a new issue of the same body.
 * @param blockedBy The member blockedBy.
 */
public record ItemUpdate(
        String issue,
        @Nullable String title,
        @Nullable ItemUpdateParts parts,
        @Nullable Given<String> size,
        @Nullable Given<Long> estimateMinutes,
        @Nullable List<String> through,
        @Nullable String state,
        @Nullable Priority priority,
        @Nullable Worker worker,
        @Nullable String story,
        @Nullable List<String> blockedBy)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ItemUpdate> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String title = members_.optional("title", Shapes.TEXT);
                        final ItemUpdateParts parts =
                                members_.optional("parts", ItemUpdateParts.SHAPE);
                        final Given<String> size = members_.given("size", Shapes.TEXT);
                        final Given<Long> estimateMinutes =
                                members_.given("estimateMinutes", Shapes.WHOLE);
                        final List<String> through =
                                members_.optional("through", Shapes.list(Shapes.TEXT));
                        final String state = members_.optional("state", Shapes.TEXT);
                        final Priority priority =
                                members_.optional("priority", Shapes.word(Priority::of));
                        final Worker worker = members_.optional("worker", Shapes.word(Worker::of));
                        final String story = members_.optional("story", Shapes.TEXT);
                        final List<String> blockedBy =
                                members_.optional("blockedBy", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || issue == null) {
                            return null;
                        }
                        return new ItemUpdate(
                                issue,
                                title,
                                parts,
                                size,
                                estimateMinutes,
                                through,
                                state,
                                priority,
                                worker,
                                story,
                                blockedBy);
                    });

    /** Refuses a missing member and copies the lists. */
    public ItemUpdate {
        Objects.requireNonNull(issue, "issue");
        through = through == null ? null : List.copyOf(through);
        blockedBy = blockedBy == null ? null : List.copyOf(blockedBy);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ItemUpdate> read(final @Nullable Object document) {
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
        if (this.title != null) {
            document.put("title", this.title);
        }
        if (this.parts != null) {
            document.put("parts", this.parts.toDocument());
        }
        if (this.size != null) {
            document.put("size", Shapes.given(this.size, each0 -> each0));
        }
        if (this.estimateMinutes != null) {
            document.put("estimateMinutes", Shapes.given(this.estimateMinutes, each0 -> each0));
        }
        if (this.through != null) {
            document.put("through", this.through);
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
                .issue(this.issue)
                .title(this.title)
                .parts(this.parts)
                .size(this.size)
                .estimateMinutes(this.estimateMinutes)
                .through(this.through)
                .state(this.state)
                .priority(this.priority)
                .worker(this.worker)
                .story(this.story)
                .blockedBy(this.blockedBy);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ItemUpdate[issue, title, parts, size, estimateMinutes, through, state, priority,"
                   + " worker, story, blockedBy]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param issue As {@link ItemUpdate#issue}.
     * @param title As {@link ItemUpdate#title}.
     * @param parts As {@link ItemUpdate#parts}.
     * @param size As {@link ItemUpdate#size}.
     * @param estimateMinutes As {@link ItemUpdate#estimateMinutes}.
     * @param through As {@link ItemUpdate#through}.
     * @param state As {@link ItemUpdate#state}.
     * @param priority As {@link ItemUpdate#priority}.
     * @param worker As {@link ItemUpdate#worker}.
     * @param story As {@link ItemUpdate#story}.
     * @param blockedBy As {@link ItemUpdate#blockedBy}.
     */
    public record Draft(
            @Nullable String issue,
            @Nullable String title,
            ItemUpdateParts.@Nullable Draft parts,
            @Nullable Given<String> size,
            @Nullable Given<Long> estimateMinutes,
            @Nullable List<@Nullable String> through,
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
                                        members_.required("issue", Shapes.TEXT),
                                        members_.optional("title", Shapes.TEXT),
                                        members_.optional("parts", ItemUpdateParts.Draft.SHAPE),
                                        members_.given("size", Shapes.TEXT),
                                        members_.given("estimateMinutes", Shapes.WHOLE),
                                        members_.optional("through", Shapes.draftList(Shapes.TEXT)),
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
            return "ItemUpdate.Draft[issue, title, parts, size, estimateMinutes, through, state,"
                       + " priority, worker, story, blockedBy]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable String title;
        private @Nullable ItemUpdateParts parts;
        private @Nullable Given<String> size;
        private @Nullable Given<Long> estimateMinutes;
        private @Nullable List<String> through;
        private @Nullable String state;
        private @Nullable Priority priority;
        private @Nullable Worker worker;
        private @Nullable String story;
        private @Nullable List<String> blockedBy;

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
         * Sets title.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder title(final @Nullable String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets parts.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder parts(final @Nullable ItemUpdateParts value) {
            this.parts = value;
            return this;
        }

        /**
         * Sets size.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder size(final @Nullable Given<String> value) {
            this.size = value;
            return this;
        }

        /**
         * Sets estimateMinutes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder estimateMinutes(final @Nullable Given<Long> value) {
            this.estimateMinutes = value;
            return this;
        }

        /**
         * Sets through.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder through(final @Nullable List<String> value) {
            this.through = value;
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
        public ItemUpdate build() {
            return new ItemUpdate(
                    Objects.requireNonNull(this.issue, "issue"),
                    this.title,
                    this.parts,
                    this.size,
                    this.estimateMinutes,
                    this.through,
                    this.state,
                    this.priority,
                    this.worker,
                    this.story,
                    this.blockedBy);
        }
    }
}
