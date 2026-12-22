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
 * The request of Result.
 *
 * @param task The member task.
 * @param now Take the file now before answering, as at an end that is not Done. Absent or false
 *     answers what was taken.
 */
public record ResultRequest(String task, @Nullable Boolean now) implements WireRecord {

    /** How it is read. */
    public static final Shape<ResultRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final Boolean now = members_.optional("now", Shapes.TRUTH);
                        if (!members_.sound() || task == null) {
                            return null;
                        }
                        return new ResultRequest(task, now);
                    });

    /** Refuses a missing member and copies the lists. */
    public ResultRequest {
        Objects.requireNonNull(task, "task");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ResultRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        if (this.now != null) {
            document.put("now", this.now);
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
        return new Builder().task(this.task).now(this.now);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ResultRequest[task, now]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable Boolean now;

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
         * Sets now.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder now(final @Nullable Boolean value) {
            this.now = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ResultRequest build() {
            return new ResultRequest(Objects.requireNonNull(this.task, "task"), this.now);
        }
    }
}
