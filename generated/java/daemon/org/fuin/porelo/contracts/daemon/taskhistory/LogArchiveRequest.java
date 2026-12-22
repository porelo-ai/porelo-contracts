package org.fuin.porelo.contracts.daemon.taskhistory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of LogArchive.
 *
 * @param task The member task.
 * @param withAgentOutput The member withAgentOutput.
 */
public record LogArchiveRequest(String task, @Nullable Boolean withAgentOutput)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<LogArchiveRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final Boolean withAgentOutput =
                                members_.optional("withAgentOutput", Shapes.TRUTH);
                        if (!members_.sound() || task == null) {
                            return null;
                        }
                        return new LogArchiveRequest(task, withAgentOutput);
                    });

    /** Refuses a missing member and copies the lists. */
    public LogArchiveRequest {
        Objects.requireNonNull(task, "task");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LogArchiveRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        if (this.withAgentOutput != null) {
            document.put("withAgentOutput", this.withAgentOutput);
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
        return new Builder().task(this.task).withAgentOutput(this.withAgentOutput);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LogArchiveRequest[task, withAgentOutput]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable Boolean withAgentOutput;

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
         * Sets withAgentOutput.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder withAgentOutput(final @Nullable Boolean value) {
            this.withAgentOutput = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LogArchiveRequest build() {
            return new LogArchiveRequest(
                    Objects.requireNonNull(this.task, "task"), this.withAgentOutput);
        }
    }
}
