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
 * One story's recorded run; an issue of no story a released plan works has its run under its own
 * id.
 *
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param work The member work.
 * @param resavable The held saves of the run that `resaveWork` takes: each keeps a task's end the
 *     store refused before it wrote while the run is not halted; empty for none.
 */
public record StoryWork(String story, PlanWork work, List<String> resavable) implements WireRecord {

    /** How it is read. */
    public static final Shape<StoryWork> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String story = members_.required("story", Shapes.TEXT);
                        final PlanWork work = members_.required("work", PlanWork.SHAPE);
                        final List<String> resavable =
                                members_.required("resavable", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || story == null
                                || work == null
                                || resavable == null) {
                            return null;
                        }
                        return new StoryWork(story, work, resavable);
                    });

    /** Refuses a missing member and copies the lists. */
    public StoryWork {
        Objects.requireNonNull(story, "story");
        Objects.requireNonNull(work, "work");
        resavable = List.copyOf(resavable);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StoryWork> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("story", this.story);
        document.put("work", this.work.toDocument());
        document.put("resavable", this.resavable);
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
        return new Builder().story(this.story).work(this.work).resavable(this.resavable);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StoryWork[story, work, resavable]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String story;
        private @Nullable PlanWork work;
        private @Nullable List<String> resavable;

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
         * Sets work.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder work(final PlanWork value) {
            this.work = value;
            return this;
        }

        /**
         * Sets resavable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder resavable(final List<String> value) {
            this.resavable = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StoryWork build() {
            return new StoryWork(
                    Objects.requireNonNull(this.story, "story"),
                    Objects.requireNonNull(this.work, "work"),
                    Objects.requireNonNull(this.resavable, "resavable"));
        }
    }
}
