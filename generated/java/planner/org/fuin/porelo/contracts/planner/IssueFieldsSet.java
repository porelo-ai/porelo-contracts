package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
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
 * One issue's fields to set; a member left out stays as it is, and at least one is named.
 *
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param priority A story's priority, the highest first.
 * @param size The member size.
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 */
public record IssueFieldsSet(
        String issue,
        @Nullable Priority priority,
        @Nullable Given<String> size,
        @Nullable String story)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<IssueFieldsSet> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final Priority priority =
                                members_.optional("priority", Shapes.word(Priority::of));
                        final Given<String> size = members_.given("size", Shapes.TEXT);
                        final String story = members_.optional("story", Shapes.TEXT);
                        if (!members_.sound() || issue == null) {
                            return null;
                        }
                        return new IssueFieldsSet(issue, priority, size, story);
                    });

    /** Refuses a missing member and copies the lists. */
    public IssueFieldsSet {
        Objects.requireNonNull(issue, "issue");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssueFieldsSet> read(final @Nullable Object document) {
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
        if (this.priority != null) {
            document.put("priority", this.priority.text());
        }
        if (this.size != null) {
            document.put("size", Shapes.given(this.size, each0 -> each0));
        }
        if (this.story != null) {
            document.put("story", this.story);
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
                .priority(this.priority)
                .size(this.size)
                .story(this.story);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssueFieldsSet[issue, priority, size, story]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param issue As {@link IssueFieldsSet#issue}.
     * @param priority As {@link IssueFieldsSet#priority}.
     * @param size As {@link IssueFieldsSet#size}.
     * @param story As {@link IssueFieldsSet#story}.
     */
    public record Draft(
            @Nullable String issue,
            @Nullable Priority priority,
            @Nullable Given<String> size,
            @Nullable String story) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("issue", Shapes.TEXT),
                                        members_.optional("priority", Shapes.word(Priority::of)),
                                        members_.given("size", Shapes.TEXT),
                                        members_.optional("story", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "IssueFieldsSet.Draft[issue, priority, size, story]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable Priority priority;
        private @Nullable Given<String> size;
        private @Nullable String story;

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public IssueFieldsSet build() {
            return new IssueFieldsSet(
                    Objects.requireNonNull(this.issue, "issue"),
                    this.priority,
                    this.size,
                    this.story);
        }
    }
}
