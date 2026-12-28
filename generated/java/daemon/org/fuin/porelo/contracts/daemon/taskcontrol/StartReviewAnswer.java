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
 * The answer of StartReview.
 *
 * @param task The review's task, on every reply.
 * @param start What Start answers with steps: true.
 */
public record StartReviewAnswer(String task, StartAnswer start) implements WireRecord {

    /** How it is read. */
    public static final Shape<StartReviewAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final StartAnswer start = members_.required("start", StartAnswer.SHAPE);
                        if (!members_.sound() || task == null || start == null) {
                            return null;
                        }
                        return new StartReviewAnswer(task, start);
                    });

    /** Refuses a missing member and copies the lists. */
    public StartReviewAnswer {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(start, "start");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StartReviewAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("start", this.start.toDocument());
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
        return new Builder().task(this.task).start(this.start);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StartReviewAnswer[task, start]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable StartAnswer start;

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
         * Sets start.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder start(final StartAnswer value) {
            this.start = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StartReviewAnswer build() {
            return new StartReviewAnswer(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.start, "start"));
        }
    }
}
