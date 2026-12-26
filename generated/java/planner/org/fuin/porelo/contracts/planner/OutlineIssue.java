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
 * One issue in short; size and priority are null where the board shows none.
 *
 * @param id An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param title The member title.
 * @param state The member state.
 * @param size The member size.
 * @param priority The member priority.
 */
public record OutlineIssue(
        String id, String title, String state, @Nullable String size, @Nullable String priority)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<OutlineIssue> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String size = members_.nullable("size", Shapes.TEXT);
                        final String priority = members_.nullable("priority", Shapes.TEXT);
                        if (!members_.sound() || id == null || title == null || state == null) {
                            return null;
                        }
                        return new OutlineIssue(id, title, state, size, priority);
                    });

    /** Refuses a missing member and copies the lists. */
    public OutlineIssue {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<OutlineIssue> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("title", this.title);
        document.put("state", this.state);
        document.put("size", this.size);
        document.put("priority", this.priority);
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
                .title(this.title)
                .state(this.state)
                .size(this.size)
                .priority(this.priority);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "OutlineIssue[id, title, state, size, priority]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String title;
        private @Nullable String state;
        private @Nullable String size;
        private @Nullable String priority;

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
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets size.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder size(final @Nullable String value) {
            this.size = value;
            return this;
        }

        /**
         * Sets priority.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder priority(final @Nullable String value) {
            this.priority = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public OutlineIssue build() {
            return new OutlineIssue(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.state, "state"),
                    this.size,
                    this.priority);
        }
    }
}
