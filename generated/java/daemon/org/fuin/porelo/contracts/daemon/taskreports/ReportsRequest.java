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
 * The request of Reports.
 *
 * @param task The member task.
 * @param after The member after.
 */
public record ReportsRequest(String task, @Nullable Long after) implements WireRecord {

    /** How it is read. */
    public static final Shape<ReportsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final Long after = members_.optional("after", Shapes.WHOLE);
                        if (!members_.sound() || task == null) {
                            return null;
                        }
                        return new ReportsRequest(task, after);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReportsRequest {
        Objects.requireNonNull(task, "task");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReportsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        if (this.after != null) {
            document.put("after", this.after);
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
        return new Builder().task(this.task).after(this.after);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReportsRequest[task, after]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable Long after;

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
         * Sets after.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder after(final @Nullable Long value) {
            this.after = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReportsRequest build() {
            return new ReportsRequest(Objects.requireNonNull(this.task, "task"), this.after);
        }
    }
}
