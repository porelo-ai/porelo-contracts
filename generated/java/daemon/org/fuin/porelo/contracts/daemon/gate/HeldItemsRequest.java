package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of HeldItems.
 *
 * @param task A task's name; absent lists every task's items on this machine.
 * @param cursor From a previous answer's cursor; absent for the first page.
 */
public record HeldItemsRequest(@Nullable String task, @Nullable String cursor)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldItemsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.optional("task", Shapes.TEXT);
                        final String cursor = members_.optional("cursor", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new HeldItemsRequest(task, cursor);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldItemsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.task != null) {
            document.put("task", this.task);
        }
        if (this.cursor != null) {
            document.put("cursor", this.cursor);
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
        return new Builder().task(this.task).cursor(this.cursor);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldItemsRequest[task, cursor]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String cursor;

        private Builder() {}

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldItemsRequest build() {
            return new HeldItemsRequest(this.task, this.cursor);
        }
    }
}
