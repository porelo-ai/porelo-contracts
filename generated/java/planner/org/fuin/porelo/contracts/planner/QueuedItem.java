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
 * An item a batch of moves names, QUEUED in its save, or UNCHANGED when the batch queued none.
 *
 * @param id An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param state The member state.
 */
public record QueuedItem(String id, String state) implements WireRecord {

    /** How it is read. */
    public static final Shape<QueuedItem> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        if (!members_.sound() || id == null || state == null) {
                            return null;
                        }
                        return new QueuedItem(id, state);
                    });

    /** Refuses a missing member and copies the lists. */
    public QueuedItem {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<QueuedItem> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("state", this.state);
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
        return new Builder().id(this.id).state(this.state);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "QueuedItem[id, state]";
    }

    /** The words {@code state} has today; a reader passes over one it does not know. */
    public static final class StateWords {
        /** QUEUED. */
        public static final String QUEUED = "QUEUED";

        /** UNCHANGED. */
        public static final String UNCHANGED = "UNCHANGED";

        private StateWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String state;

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public QueuedItem build() {
            return new QueuedItem(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.state, "state"));
        }
    }
}
