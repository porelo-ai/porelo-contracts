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
 * The request of ScreenBefore.
 *
 * @param task Container name.
 * @param of Screen's of for the recording the position is in. A recording begun anew since, as a
 *     new session's, is NoSuchLog, though the new one has grown past the position; a call without
 *     it is InvalidParameter.
 * @param before A byte position Screen gave as end or this method gave as offset; the lines end
 *     just before it. Any line start is taken, and so is a piece's start in a line longer than a
 *     page; any other position inside a line, or below 0, is InvalidParameter, one past the
 *     recording's end is NoSuchLog, and one older than what is kept answers atStart true.
 * @param lines How many lines at most, 1 to 1000; anything else is InvalidParameter.
 * @param escapes As for Screen.
 */
public record ScreenBeforeRequest(
        String task, String of, long before, long lines, @Nullable Boolean escapes)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ScreenBeforeRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String of = members_.required("of", Shapes.TEXT);
                        final Long before = members_.required("before", Shapes.WHOLE);
                        final Long lines = members_.required("lines", Shapes.WHOLE);
                        final Boolean escapes = members_.optional("escapes", Shapes.TRUTH);
                        if (!members_.sound()
                                || task == null
                                || of == null
                                || before == null
                                || lines == null) {
                            return null;
                        }
                        return new ScreenBeforeRequest(task, of, before, lines, escapes);
                    });

    /** Refuses a missing member and copies the lists. */
    public ScreenBeforeRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(of, "of");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ScreenBeforeRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("of", this.of);
        document.put("before", this.before);
        document.put("lines", this.lines);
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
        return new Builder()
                .task(this.task)
                .of(this.of)
                .before(this.before)
                .lines(this.lines)
                .escapes(this.escapes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ScreenBeforeRequest[task, of, before, lines, escapes]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String of;
        private @Nullable Long before;
        private @Nullable Long lines;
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
        public ScreenBeforeRequest build() {
            return new ScreenBeforeRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.of, "of"),
                    Objects.requireNonNull(this.before, "before"),
                    Objects.requireNonNull(this.lines, "lines"),
                    this.escapes);
        }
    }
}
