package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A target an ItemChanged refusal names, as the store holds it now: exactly one of issue, story and
 * unlisted, with gone false; or gone true and none of them when the store holds no one readable
 * item by that id any more.
 *
 * @param id The member id.
 * @param gone The member gone.
 * @param issue One issue on the board. Two issues share an id only when each carries the warning
 *     IdTwice; neither is then worked, moved or edited, and a read of the issue by that id answers
 *     NoSuchIssue.
 * @param story One story as the board shows it. Two stories share an id only when each carries the
 *     warning IdTwice; neither is then worked, moved or edited, and a read of the story by that id
 *     answers NoSuchStory.
 * @param unlisted An open issue of one of the project's repositories that is no item of the
 *     project. Its title is the tracker's text, shown as plain text.
 */
public record ChangedItem(
        String id,
        boolean gone,
        @Nullable Issue issue,
        @Nullable Story story,
        @Nullable UnlistedIssue unlisted)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ChangedItem> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final Boolean gone = members_.required("gone", Shapes.TRUTH);
                        final Issue issue = members_.optional("issue", Issue.SHAPE);
                        final Story story = members_.optional("story", Story.SHAPE);
                        final UnlistedIssue unlisted =
                                members_.optional("unlisted", UnlistedIssue.SHAPE);
                        if (!members_.sound() || id == null || gone == null) {
                            return null;
                        }
                        return new ChangedItem(id, gone, issue, story, unlisted);
                    });

    /** Refuses a missing member and copies the lists. */
    public ChangedItem {
        Objects.requireNonNull(id, "id");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ChangedItem> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("gone", this.gone);
        if (this.issue != null) {
            document.put("issue", this.issue.toDocument());
        }
        if (this.story != null) {
            document.put("story", this.story.toDocument());
        }
        if (this.unlisted != null) {
            document.put("unlisted", this.unlisted.toDocument());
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
                .id(this.id)
                .gone(this.gone)
                .issue(this.issue)
                .story(this.story)
                .unlisted(this.unlisted);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ChangedItem[id, gone, issue, story, unlisted]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable Boolean gone;
        private @Nullable Issue issue;
        private @Nullable Story story;
        private @Nullable UnlistedIssue unlisted;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets gone.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder gone(final boolean value) {
            this.gone = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable Issue value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets story.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder story(final @Nullable Story value) {
            this.story = value;
            return this;
        }

        /**
         * Sets unlisted.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder unlisted(final @Nullable UnlistedIssue value) {
            this.unlisted = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ChangedItem build() {
            return new ChangedItem(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.gone, "gone"),
                    this.issue,
                    this.story,
                    this.unlisted);
        }
    }
}
