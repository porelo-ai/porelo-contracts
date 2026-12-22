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
 * One item read anew at one revision: `story` when the item is a story, with its issues, `issue`
 * when it is an issue; exactly one of the two is present.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param story One story with its description.
 * @param issue One issue with its text and sub-issues.
 */
public record ItemRefreshed(
        String revision, @Nullable StoryDetail story, @Nullable IssueDetail issue)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ItemRefreshed> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final StoryDetail story = members_.optional("story", StoryDetail.SHAPE);
                        final IssueDetail issue = members_.optional("issue", IssueDetail.SHAPE);
                        if (!members_.sound() || revision == null) {
                            return null;
                        }
                        return new ItemRefreshed(revision, story, issue);
                    });

    /** Refuses a missing member and copies the lists. */
    public ItemRefreshed {
        Objects.requireNonNull(revision, "revision");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ItemRefreshed> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        if (this.story != null) {
            document.put("story", this.story.toDocument());
        }
        if (this.issue != null) {
            document.put("issue", this.issue.toDocument());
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
        return new Builder().revision(this.revision).story(this.story).issue(this.issue);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ItemRefreshed[revision, story, issue]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable StoryDetail story;
        private @Nullable IssueDetail issue;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final String value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets story.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder story(final @Nullable StoryDetail value) {
            this.story = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable IssueDetail value) {
            this.issue = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ItemRefreshed build() {
            return new ItemRefreshed(
                    Objects.requireNonNull(this.revision, "revision"), this.story, this.issue);
        }
    }
}
