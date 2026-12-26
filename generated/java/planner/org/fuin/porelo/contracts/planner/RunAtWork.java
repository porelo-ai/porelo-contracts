package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A run with tasks at work over a batch of moves, with what its stop ends.
 *
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param from The story's state now.
 * @param to The state the batch moves the story to; empty when it moves only issues of it.
 * @param run A story's run, drawn by the planner when the run starts and kept while it stands;
 *     opaque to the window, which compares it only for equality.
 * @param tasks Each task at work, which the stop ends.
 * @param offers Each offer not yet started, which the stop withdraws.
 */
public record RunAtWork(
        String story, String from, String to, String run, List<String> tasks, List<String> offers)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RunAtWork> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String story = members_.required("story", Shapes.TEXT);
                        final String from = members_.required("from", Shapes.TEXT);
                        final String to = members_.required("to", Shapes.TEXT);
                        final String run = members_.required("run", Shapes.TEXT);
                        final List<String> tasks =
                                members_.required("tasks", Shapes.list(Shapes.TEXT));
                        final List<String> offers =
                                members_.required("offers", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || story == null
                                || from == null
                                || to == null
                                || run == null
                                || tasks == null
                                || offers == null) {
                            return null;
                        }
                        return new RunAtWork(story, from, to, run, tasks, offers);
                    });

    /** Refuses a missing member and copies the lists. */
    public RunAtWork {
        Objects.requireNonNull(story, "story");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(run, "run");
        tasks = List.copyOf(tasks);
        offers = List.copyOf(offers);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RunAtWork> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("story", this.story);
        document.put("from", this.from);
        document.put("to", this.to);
        document.put("run", this.run);
        document.put("tasks", this.tasks);
        document.put("offers", this.offers);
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
                .story(this.story)
                .from(this.from)
                .to(this.to)
                .run(this.run)
                .tasks(this.tasks)
                .offers(this.offers);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RunAtWork[story, from, to, run, tasks, offers]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String story;
        private @Nullable String from;
        private @Nullable String to;
        private @Nullable String run;
        private @Nullable List<String> tasks;
        private @Nullable List<String> offers;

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
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final String value) {
            this.from = value;
            return this;
        }

        /**
         * Sets to.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder to(final String value) {
            this.to = value;
            return this;
        }

        /**
         * Sets run.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder run(final String value) {
            this.run = value;
            return this;
        }

        /**
         * Sets tasks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tasks(final List<String> value) {
            this.tasks = value;
            return this;
        }

        /**
         * Sets offers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder offers(final List<String> value) {
            this.offers = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RunAtWork build() {
            return new RunAtWork(
                    Objects.requireNonNull(this.story, "story"),
                    Objects.requireNonNull(this.from, "from"),
                    Objects.requireNonNull(this.to, "to"),
                    Objects.requireNonNull(this.run, "run"),
                    Objects.requireNonNull(this.tasks, "tasks"),
                    Objects.requireNonNull(this.offers, "offers"));
        }
    }
}
