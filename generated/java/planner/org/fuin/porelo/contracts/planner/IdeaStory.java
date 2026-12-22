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
 * A new story's title, what a user gains, its test and its priority, saved in the project's own
 * repository; its state is the one the request that carries it gives it: the workflow's first state
 * for an idea, its issues' for a story over issues that stand.
 *
 * @param title One line.
 * @param gain What a user gains, one line.
 * @param test How a person sees it work, one line.
 * @param priority A story's priority, the highest first.
 */
public record IdeaStory(String title, String gain, String test, Priority priority)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<IdeaStory> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String title = members_.required("title", Shapes.TEXT);
                        final String gain = members_.required("gain", Shapes.TEXT);
                        final String test = members_.required("test", Shapes.TEXT);
                        final Priority priority =
                                members_.required("priority", Shapes.word(Priority::of));
                        if (!members_.sound()
                                || title == null
                                || gain == null
                                || test == null
                                || priority == null) {
                            return null;
                        }
                        return new IdeaStory(title, gain, test, priority);
                    });

    /** Refuses a missing member and copies the lists. */
    public IdeaStory {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(gain, "gain");
        Objects.requireNonNull(test, "test");
        Objects.requireNonNull(priority, "priority");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IdeaStory> read(final @Nullable Object document) {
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
        document.put("gain", this.gain);
        document.put("test", this.test);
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
        return new Builder()
                .title(this.title)
                .gain(this.gain)
                .test(this.test)
                .priority(this.priority);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IdeaStory[title, gain, test, priority]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param title As {@link IdeaStory#title}.
     * @param gain As {@link IdeaStory#gain}.
     * @param test As {@link IdeaStory#test}.
     * @param priority As {@link IdeaStory#priority}.
     */
    public record Draft(
            @Nullable String title,
            @Nullable String gain,
            @Nullable String test,
            @Nullable Priority priority) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("title", Shapes.TEXT),
                                        members_.required("gain", Shapes.TEXT),
                                        members_.required("test", Shapes.TEXT),
                                        members_.required("priority", Shapes.word(Priority::of))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "IdeaStory.Draft[title, gain, test, priority]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String title;
        private @Nullable String gain;
        private @Nullable String test;
        private @Nullable Priority priority;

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
         * Sets gain.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder gain(final String value) {
            this.gain = value;
            return this;
        }

        /**
         * Sets test.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder test(final String value) {
            this.test = value;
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
        public IdeaStory build() {
            return new IdeaStory(
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.gain, "gain"),
                    Objects.requireNonNull(this.test, "test"),
                    Objects.requireNonNull(this.priority, "priority"));
        }
    }
}
