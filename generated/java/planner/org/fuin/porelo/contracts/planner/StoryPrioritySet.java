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
 * One story's priority to set.
 *
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param priority A story's priority, the highest first.
 */
public record StoryPrioritySet(String story, Priority priority) implements WireRecord {

    /** How it is read. */
    public static final Shape<StoryPrioritySet> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String story = members_.required("story", Shapes.TEXT);
                        final Priority priority =
                                members_.required("priority", Shapes.word(Priority::of));
                        if (!members_.sound() || story == null || priority == null) {
                            return null;
                        }
                        return new StoryPrioritySet(story, priority);
                    });

    /** Refuses a missing member and copies the lists. */
    public StoryPrioritySet {
        Objects.requireNonNull(story, "story");
        Objects.requireNonNull(priority, "priority");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StoryPrioritySet> read(final @Nullable Object document) {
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
        document.put("story", this.story);
        document.put("priority", this.priority.text());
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
        return new Builder().story(this.story).priority(this.priority);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StoryPrioritySet[story, priority]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param story As {@link StoryPrioritySet#story}.
     * @param priority As {@link StoryPrioritySet#priority}.
     */
    public record Draft(@Nullable String story, @Nullable Priority priority) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("story", Shapes.TEXT),
                                        members_.required("priority", Shapes.word(Priority::of))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "StoryPrioritySet.Draft[story, priority]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String story;
        private @Nullable Priority priority;

        private Builder() {}

        /**
         * Sets story.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder story(final String value) {
            this.story = value;
            return this;
        }

        /**
         * Sets priority.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder priority(final Priority value) {
            this.priority = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StoryPrioritySet build() {
            return new StoryPrioritySet(
                    Objects.requireNonNull(this.story, "story"),
                    Objects.requireNonNull(this.priority, "priority"));
        }
    }
}
