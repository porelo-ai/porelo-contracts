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
 * The board in short, as getOutline answers it.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param stories The member stories.
 * @param issues The issues no story names that are not sub-issues of an issue a story names.
 * @param next The next page cursor, or null when the selection is complete.
 */
public record Outline(
        String revision,
        List<OutlineStory> stories,
        List<OutlineIssue> issues,
        @Nullable String next)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Outline> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final List<OutlineStory> stories =
                                members_.required("stories", Shapes.list(OutlineStory.SHAPE));
                        final List<OutlineIssue> issues =
                                members_.required("issues", Shapes.list(OutlineIssue.SHAPE));
                        final String next = members_.nullable("next", Shapes.TEXT);
                        if (!members_.sound()
                                || revision == null
                                || stories == null
                                || issues == null) {
                            return null;
                        }
                        return new Outline(revision, stories, issues, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public Outline {
        Objects.requireNonNull(revision, "revision");
        stories = List.copyOf(stories);
        issues = List.copyOf(issues);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Outline> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("stories", Shapes.each(this.stories, each1 -> each1.toDocument()));
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        document.put("next", this.next);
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
                .revision(this.revision)
                .stories(this.stories)
                .issues(this.issues)
                .next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Outline[revision, stories, issues, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable List<OutlineStory> stories;
        private @Nullable List<OutlineIssue> issues;
        private @Nullable String next;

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
         * Sets stories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stories(final List<OutlineStory> value) {
            this.stories = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<OutlineIssue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable String value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Outline build() {
            return new Outline(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.stories, "stories"),
                    Objects.requireNonNull(this.issues, "issues"),
                    this.next);
        }
    }
}
