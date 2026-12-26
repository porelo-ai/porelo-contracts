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
 * A story currently closed as completed, with the time of that close.
 *
 * @param id A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param title The member title.
 * @param link The member link.
 * @param closedAt The member closedAt.
 */
public record FinishedStory(String id, String title, @Nullable String link, String closedAt)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<FinishedStory> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String link = members_.nullable("link", Shapes.TEXT);
                        final String closedAt = members_.required("closedAt", Shapes.TEXT);
                        if (!members_.sound() || id == null || title == null || closedAt == null) {
                            return null;
                        }
                        return new FinishedStory(id, title, link, closedAt);
                    });

    /** Refuses a missing member and copies the lists. */
    public FinishedStory {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(closedAt, "closedAt");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FinishedStory> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("title", this.title);
        document.put("link", this.link);
        document.put("closedAt", this.closedAt);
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
        return new Builder().id(this.id).title(this.title).link(this.link).closedAt(this.closedAt);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FinishedStory[id, title, link, closedAt]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String title;
        private @Nullable String link;
        private @Nullable String closedAt;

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
         * Sets link.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder link(final @Nullable String value) {
            this.link = value;
            return this;
        }

        /**
         * Sets closedAt.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder closedAt(final String value) {
            this.closedAt = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FinishedStory build() {
            return new FinishedStory(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.title, "title"),
                    this.link,
                    Objects.requireNonNull(this.closedAt, "closedAt"));
        }
    }
}
