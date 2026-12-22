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
 * The request of Tail.
 *
 * @param task Container name.
 * @param log File name within the task's state directory, ending in .log. Not a path.
 * @param last Start this many lines before the end instead of at the first line; then follow. A
 *     long log is never sent whole for a client that shows its end.
 * @param formatted Through the task's agent: each line as the agent shows it, the lines it hides
 *     left out. As they are when the task has no agent here, or its agent formats nothing.
 */
public record TailRequest(String task, String log, @Nullable Long last, @Nullable Boolean formatted)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TailRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String log = members_.required("log", Shapes.TEXT);
                        final Long last = members_.optional("last", Shapes.WHOLE);
                        final Boolean formatted = members_.optional("formatted", Shapes.TRUTH);
                        if (!members_.sound() || task == null || log == null) {
                            return null;
                        }
                        return new TailRequest(task, log, last, formatted);
                    });

    /** Refuses a missing member and copies the lists. */
    public TailRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(log, "log");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TailRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("log", this.log);
        if (this.last != null) {
            document.put("last", this.last);
        }
        if (this.formatted != null) {
            document.put("formatted", this.formatted);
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
        return new Builder()
                .task(this.task)
                .log(this.log)
                .last(this.last)
                .formatted(this.formatted);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TailRequest[task, log, last, formatted]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String log;
        private @Nullable Long last;
        private @Nullable Boolean formatted;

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
         * Sets log.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder log(final String value) {
            this.log = value;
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
         * Sets formatted.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder formatted(final @Nullable Boolean value) {
            this.formatted = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TailRequest build() {
            return new TailRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.log, "log"),
                    this.last,
                    this.formatted);
        }
    }
}
