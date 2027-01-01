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
 * The idea format, as a new story carries it: one story and an issue in each repository it
 * concerns, each repository named once, or the story alone. One line means no control character or
 * line break (U+0000 to U+001F, U+007F to U+009F, U+2028, U+2029); the spaces around a title, gain
 * or test are dropped, and lengths count code points.
 *
 * @param story A new story's title, what a user gains, its test and its priority, saved in the
 *     project's own repository; its state is the one the request that carries it gives it: the
 *     workflow's first state for an idea, its issues' for a story over issues that stand.
 * @param issues The story's new issues, in its order; empty for a story made without an issue, and
 *     never left out.
 */
public record Idea(IdeaStory story, List<IdeaIssue> issues) implements WireRecord {

    /** How it is read. */
    public static final Shape<Idea> SHAPE =
            Shapes.object(
                    members_ -> {
                        final IdeaStory story = members_.required("story", IdeaStory.SHAPE);
                        final List<IdeaIssue> issues =
                                members_.required("issues", Shapes.list(IdeaIssue.SHAPE));
                        if (!members_.sound() || story == null || issues == null) {
                            return null;
                        }
                        return new Idea(story, issues);
                    });

    /** Refuses a missing member and copies the lists. */
    public Idea {
        Objects.requireNonNull(story, "story");
        issues = List.copyOf(issues);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Idea> read(final @Nullable Object document) {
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
        document.put("story", this.story.toDocument());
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
        return new Builder().story(this.story).issues(this.issues);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Idea[story, issues]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param story As {@link Idea#story}.
     * @param issues As {@link Idea#issues}.
     */
    public record Draft(
            IdeaStory.@Nullable Draft story, @Nullable List<IdeaIssue.@Nullable Draft> issues) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("story", IdeaStory.Draft.SHAPE),
                                        members_.required(
                                                "issues",
                                                Shapes.draftList(IdeaIssue.Draft.SHAPE))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "Idea.Draft[story, issues]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable IdeaStory story;
        private @Nullable List<IdeaIssue> issues;

        private Builder() {}

        /**
         * Sets story.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder story(final IdeaStory value) {
            this.story = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<IdeaIssue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Idea build() {
            return new Idea(
                    Objects.requireNonNull(this.story, "story"),
                    Objects.requireNonNull(this.issues, "issues"));
        }
    }
}
