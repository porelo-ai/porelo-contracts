package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * How the work of a task ended, and why.
 *
 * @param outcome How the work ended. FAILED is derived, never declared by a task. One of `DONE`,
 *     `BLOCKED`, `FAILED`.
 * @param why The task's reason, or agentEnded.error for a derived FAILED.
 * @param at When the task declared it, or agentEnded.at for a derived FAILED, ISO-8601.
 */
public record TaskEnded(String outcome, String why, String at) implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskEnded> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String why = members_.required("why", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        if (!members_.sound() || outcome == null || why == null || at == null) {
                            return null;
                        }
                        return new TaskEnded(outcome, why, at);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskEnded {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(why, "why");
        Objects.requireNonNull(at, "at");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskEnded> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("why", this.why);
        document.put("at", this.at);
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
        return new Builder().outcome(this.outcome).why(this.why).at(this.at);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskEnded[outcome, why, at]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String why;
        private @Nullable String at;

        private Builder() {}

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
         * Sets why.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder why(final String value) {
            this.why = value;
            return this;
        }

        /**
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskEnded build() {
            return new TaskEnded(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.why, "why"),
                    Objects.requireNonNull(this.at, "at"));
        }
    }
}
