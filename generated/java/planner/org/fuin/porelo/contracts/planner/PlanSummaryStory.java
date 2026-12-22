package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A story of a plan's scope, or an issue of no story it holds. It names exactly one of `story` and
 * `issue`.
 *
 * @param story The story; absent for an issue of no story.
 * @param issue The issue of no story the scope holds; absent for a story.
 * @param title Its title on the board the store holds; absent while it holds none or holds no such
 *     item.
 */
public record PlanSummaryStory(
        @Nullable String story, @Nullable String issue, @Nullable String title)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanSummaryStory> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String story = members_.optional("story", Shapes.TEXT);
                        final String issue = members_.optional("issue", Shapes.TEXT);
                        final String title = members_.optional("title", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PlanSummaryStory(story, issue, title);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanSummaryStory> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.issue != null) {
            document.put("issue", this.issue);
        }
        if (this.title != null) {
            document.put("title", this.title);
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
        return new Builder().story(this.story).issue(this.issue).title(this.title);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanSummaryStory[story, issue, title]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String story;
        private @Nullable String issue;
        private @Nullable String title;

        private Builder() {}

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
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable String value) {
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanSummaryStory build() {
            return new PlanSummaryStory(this.story, this.issue, this.title);
        }
    }
}
