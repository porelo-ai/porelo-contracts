package org.fuin.porelo.contracts.daemon.gate;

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
 * The answer of HeldItems.
 *
 * @param items The member items.
 * @param cursor The next page's cursor; absent on the last page.
 * @param unreadable Without a task: each entry of the hold store whose journal cannot be read, or
 *     that is no task's, by name; its items are left out and every other task's listed. Absent when
 *     every journal was read.
 */
public record HeldItemsAnswer(
        List<HeldItem> items, @Nullable String cursor, @Nullable List<String> unreadable)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldItemsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<HeldItem> items =
                                members_.required("items", Shapes.list(HeldItem.SHAPE));
                        final String cursor = members_.optional("cursor", Shapes.TEXT);
                        final List<String> unreadable =
                                members_.optional("unreadable", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || items == null) {
                            return null;
                        }
                        return new HeldItemsAnswer(items, cursor, unreadable);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldItemsAnswer {
        items = List.copyOf(items);
        unreadable = unreadable == null ? null : List.copyOf(unreadable);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldItemsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("items", Shapes.each(this.items, each1 -> each1.toDocument()));
        if (this.cursor != null) {
            document.put("cursor", this.cursor);
        }
        if (this.unreadable != null) {
            document.put("unreadable", this.unreadable);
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
        return new Builder().items(this.items).cursor(this.cursor).unreadable(this.unreadable);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldItemsAnswer[items, cursor, unreadable]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<HeldItem> items;
        private @Nullable String cursor;
        private @Nullable List<String> unreadable;

        private Builder() {}

        /**
         * Sets items.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder items(final List<HeldItem> value) {
            this.items = value;
            return this;
        }

        /**
         * Sets cursor.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder cursor(final @Nullable String value) {
            this.cursor = value;
            return this;
        }

        /**
         * Sets unreadable.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder unreadable(final @Nullable List<String> value) {
            this.unreadable = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldItemsAnswer build() {
            return new HeldItemsAnswer(
                    Objects.requireNonNull(this.items, "items"), this.cursor, this.unreadable);
        }
    }
}
