package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Tail.
 *
 * @param lines As they go on the wire, escaped and formatted, the lines of one reply fit one
 *     message: the lines that do not are the next reply's, and one line too long alone comes cut to
 *     its first part.
 * @param offset Byte position in the log where this reply's first line starts, so a client can
 *     later ask for what lies before it.
 * @param of What offset is a position in: an opaque name of this log, from its file key and
 *     creation time. A new run's log, made anew in its place, has another; a client passes it on to
 *     LogBefore.
 */
public record TailAnswer(List<String> lines, long offset, String of) implements WireRecord {

    /** How it is read. */
    public static final Shape<TailAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> lines =
                                members_.required("lines", Shapes.list(Shapes.TEXT));
                        final Long offset = members_.required("offset", Shapes.WHOLE);
                        final String of = members_.required("of", Shapes.TEXT);
                        if (!members_.sound() || lines == null || offset == null || of == null) {
                            return null;
                        }
                        return new TailAnswer(lines, offset, of);
                    });

    /** Refuses a missing member and copies the lists. */
    public TailAnswer {
        lines = List.copyOf(lines);
        Objects.requireNonNull(of, "of");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TailAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("lines", this.lines);
        document.put("offset", this.offset);
        document.put("of", this.of);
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
        return new Builder().lines(this.lines).offset(this.offset).of(this.of);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TailAnswer[lines, offset, of]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> lines;
        private @Nullable Long offset;
        private @Nullable String of;

        private Builder() {}

        /**
         * Sets lines.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lines(final List<String> value) {
            this.lines = value;
            return this;
        }

        /**
         * Sets offset.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder offset(final long value) {
            this.offset = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TailAnswer build() {
            return new TailAnswer(
                    Objects.requireNonNull(this.lines, "lines"),
                    Objects.requireNonNull(this.offset, "offset"),
                    Objects.requireNonNull(this.of, "of"));
        }
    }
}
