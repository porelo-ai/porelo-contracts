package org.fuin.porelo.contracts.daemon.taskreports;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of ShownContent.
 *
 * @param task The member task.
 * @param number The member number.
 * @param offset The member offset.
 */
public record ShownContentRequest(String task, long number, @Nullable Long offset)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ShownContentRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final Long number = members_.required("number", Shapes.WHOLE);
                        final Long offset = members_.optional("offset", Shapes.WHOLE);
                        if (!members_.sound() || task == null || number == null) {
                            return null;
                        }
                        return new ShownContentRequest(task, number, offset);
                    });

    /** Refuses a missing member and copies the lists. */
    public ShownContentRequest {
        Objects.requireNonNull(task, "task");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ShownContentRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("number", this.number);
        if (this.offset != null) {
            document.put("offset", this.offset);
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
        return new Builder().task(this.task).number(this.number).offset(this.offset);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ShownContentRequest[task, number, offset]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable Long number;
        private @Nullable Long offset;

        private Builder() {}

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets number.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder number(final long value) {
            this.number = value;
            return this;
        }

        /**
         * Sets offset.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder offset(final @Nullable Long value) {
            this.offset = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ShownContentRequest build() {
            return new ShownContentRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.number, "number"),
                    this.offset);
        }
    }
}
