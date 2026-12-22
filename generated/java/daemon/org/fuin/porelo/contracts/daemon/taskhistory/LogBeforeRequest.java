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
 * The request of LogBefore.
 *
 * @param task Container name.
 * @param log File name within the task's state directory, ending in .log. Not a path.
 * @param of Tail's of for the log the position is in. A log made anew since, as a new run's, is
 *     NoSuchLog, though the new one has grown past the position; a call without it is
 *     InvalidParameter.
 * @param before A byte position Tail or this method returned as offset; the lines end just before
 *     it. Any line start is taken, and so is the start of a piece of a line longer than a page,
 *     which comes in pieces from its end; any other position inside a line, or below 0, is
 *     InvalidParameter, never a guess, and one past the log's end is NoSuchLog.
 * @param lines How many lines at most, 1 to 1000; anything else is InvalidParameter.
 * @param formatted As for Tail.
 */
public record LogBeforeRequest(
        String task, String log, String of, long before, long lines, @Nullable Boolean formatted)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<LogBeforeRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String log = members_.required("log", Shapes.TEXT);
                        final String of = members_.required("of", Shapes.TEXT);
                        final Long before = members_.required("before", Shapes.WHOLE);
                        final Long lines = members_.required("lines", Shapes.WHOLE);
                        final Boolean formatted = members_.optional("formatted", Shapes.TRUTH);
                        if (!members_.sound()
                                || task == null
                                || log == null
                                || of == null
                                || before == null
                                || lines == null) {
                            return null;
                        }
                        return new LogBeforeRequest(task, log, of, before, lines, formatted);
                    });

    /** Refuses a missing member and copies the lists. */
    public LogBeforeRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(log, "log");
        Objects.requireNonNull(of, "of");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LogBeforeRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("log", this.log);
        document.put("of", this.of);
        document.put("before", this.before);
        document.put("lines", this.lines);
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
                .of(this.of)
                .before(this.before)
                .lines(this.lines)
                .formatted(this.formatted);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LogBeforeRequest[task, log, of, before, lines, formatted]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String log;
        private @Nullable String of;
        private @Nullable Long before;
        private @Nullable Long lines;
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
         * Sets of.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder of(final String value) {
            this.of = value;
            return this;
        }

        /**
         * Sets before.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder before(final long value) {
            this.before = value;
            return this;
        }

        /**
         * Sets lines.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lines(final long value) {
            this.lines = value;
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
        public LogBeforeRequest build() {
            return new LogBeforeRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.log, "log"),
                    Objects.requireNonNull(this.of, "of"),
                    Objects.requireNonNull(this.before, "before"),
                    Objects.requireNonNull(this.lines, "lines"),
                    this.formatted);
        }
    }
}
