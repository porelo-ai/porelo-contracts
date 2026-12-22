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
 * The answer of Screen.
 *
 * @param lines The last lines of history and screen, a wrapped line joined into one, the blank
 *     screen below them left out.
 * @param live Whether the task has a terminal session: false for unattended work or a session that
 *     ended, and then lines is empty.
 * @param end Byte position of the end of porelod's recording of the session's output: the first
 *     before for ScreenBefore. Absent when porelod keeps no recording of this session.
 * @param of What end is a position in: an opaque name of this recording, from the session's start.
 *     A new session's recording has another; a client passes it on to ScreenBefore. "" without a
 *     recording.
 */
public record ScreenAnswer(List<String> lines, boolean live, @Nullable Long end, String of)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ScreenAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> lines =
                                members_.required("lines", Shapes.list(Shapes.TEXT));
                        final Boolean live = members_.required("live", Shapes.TRUTH);
                        final Long end = members_.optional("end", Shapes.WHOLE);
                        final String of = members_.required("of", Shapes.TEXT);
                        if (!members_.sound() || lines == null || live == null || of == null) {
                            return null;
                        }
                        return new ScreenAnswer(lines, live, end, of);
                    });

    /** Refuses a missing member and copies the lists. */
    public ScreenAnswer {
        lines = List.copyOf(lines);
        Objects.requireNonNull(of, "of");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ScreenAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("lines", this.lines);
        document.put("live", this.live);
        if (this.end != null) {
            document.put("end", this.end);
        }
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
        return new Builder().lines(this.lines).live(this.live).end(this.end).of(this.of);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ScreenAnswer[lines, live, end, of]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> lines;
        private @Nullable Boolean live;
        private @Nullable Long end;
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
         * Sets live.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder live(final boolean value) {
            this.live = value;
            return this;
        }

        /**
         * Sets end.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder end(final @Nullable Long value) {
            this.end = value;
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
        public ScreenAnswer build() {
            return new ScreenAnswer(
                    Objects.requireNonNull(this.lines, "lines"),
                    Objects.requireNonNull(this.live, "live"),
                    this.end,
                    Objects.requireNonNull(this.of, "of"));
        }
    }
}
