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
 * The request of Done.
 *
 * @param task The member task.
 * @param outcome How a task says its work ended. One of `DONE`, `BLOCKED`.
 * @param why The member why.
 */
public record DoneRequest(String task, @Nullable DoneOutcome outcome, @Nullable String why)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DoneRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final DoneOutcome outcome =
                                members_.optional("outcome", Shapes.word(DoneOutcome::of));
                        final String why = members_.optional("why", Shapes.TEXT);
                        if (!members_.sound() || task == null) {
                            return null;
                        }
                        return new DoneRequest(task, outcome, why);
                    });

    /** Refuses a missing member and copies the lists. */
    public DoneRequest {
        Objects.requireNonNull(task, "task");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DoneRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        if (this.outcome != null) {
            document.put("outcome", this.outcome.text());
        }
        if (this.why != null) {
            document.put("why", this.why);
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
        return new Builder().task(this.task).outcome(this.outcome).why(this.why);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DoneRequest[task, outcome, why]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable DoneOutcome outcome;
        private @Nullable String why;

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
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder outcome(final @Nullable DoneOutcome value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets why.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder why(final @Nullable String value) {
            this.why = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DoneRequest build() {
            return new DoneRequest(
                    Objects.requireNonNull(this.task, "task"), this.outcome, this.why);
        }
    }
}
