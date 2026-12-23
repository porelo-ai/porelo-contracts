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
 * What became of a report.
 *
 * @param task The member task.
 * @param outcome What became of a report. STOPPED: the task is stopped and its issues ask the
 *     person. PERSON_ASKED: this answer stops no task, either because the plan's stops of this hour
 *     are used up and the task works on, or because its stop is still pending or held; its issues
 *     ask the person.
 * @param revision The plan's revision that holds it; the same one for the same report sent again.
 */
public record TaskReported(String task, String outcome, long revision) implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskReported> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        if (!members_.sound()
                                || task == null
                                || outcome == null
                                || revision == null) {
                            return null;
                        }
                        return new TaskReported(task, outcome, revision);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskReported {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(outcome, "outcome");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskReported> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("outcome", this.outcome);
        document.put("revision", this.revision);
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
        return new Builder().task(this.task).outcome(this.outcome).revision(this.revision);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskReported[task, outcome, revision]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String outcome;
        private @Nullable Long revision;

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
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final long value) {
            this.revision = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskReported build() {
            return new TaskReported(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.revision, "revision"));
        }
    }
}
