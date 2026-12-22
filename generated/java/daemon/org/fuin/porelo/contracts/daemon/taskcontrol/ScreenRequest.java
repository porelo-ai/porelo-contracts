package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Screen.
 *
 * @param task Container name.
 * @param last How many of its last lines, at most the 10 000 a session keeps. 20 when absent.
 * @param escapes Keep the colour and attribute escapes, for a client that draws them. Plain text
 *     when absent.
 */
public record ScreenRequest(String task, @Nullable Long last, @Nullable Boolean escapes)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ScreenRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final Long last = members_.optional("last", Shapes.WHOLE);
                        final Boolean escapes = members_.optional("escapes", Shapes.TRUTH);
                        if (!members_.sound() || task == null) {
                            return null;
                        }
                        return new ScreenRequest(task, last, escapes);
                    });

    /** Refuses a missing member and copies the lists. */
    public ScreenRequest {
        Objects.requireNonNull(task, "task");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ScreenRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        if (this.last != null) {
            document.put("last", this.last);
        }
        if (this.escapes != null) {
            document.put("escapes", this.escapes);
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
        return new Builder().task(this.task).last(this.last).escapes(this.escapes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ScreenRequest[task, last, escapes]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable Long last;
        private @Nullable Boolean escapes;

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
         * Sets last.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder last(final @Nullable Long value) {
            this.last = value;
            return this;
        }

        /**
         * Sets escapes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder escapes(final @Nullable Boolean value) {
            this.escapes = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ScreenRequest build() {
            return new ScreenRequest(
                    Objects.requireNonNull(this.task, "task"), this.last, this.escapes);
        }
    }
}
