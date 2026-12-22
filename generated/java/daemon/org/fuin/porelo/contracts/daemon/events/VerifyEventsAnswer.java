package org.fuin.porelo.contracts.daemon.events;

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
 * The answer of VerifyEvents.
 *
 * @param holds The member holds.
 * @param lines The member lines.
 * @param firstBroken The number of the first line whose chain breaks, or 0.
 * @param notAnchored Lines whose hash the journal does not hold, other than those counted in
 *     beforeAnchor.
 * @param missing Hashes the journal holds that no line has: a line changed or removed afterwards.
 * @param anchorRead Whether the journal could be read at all; false means nothing was checked
 *     against it.
 * @param beforeAnchor Lines ahead of the first anchored one and older than the oldest hash the
 *     journal still holds of this log, and not held: rotated out, vouched for by the chain alone.
 */
public record VerifyEventsAnswer(
        boolean holds,
        long lines,
        long firstBroken,
        List<Long> notAnchored,
        List<String> missing,
        boolean anchorRead,
        long beforeAnchor)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<VerifyEventsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean holds = members_.required("holds", Shapes.TRUTH);
                        final Long lines = members_.required("lines", Shapes.WHOLE);
                        final Long firstBroken = members_.required("firstBroken", Shapes.WHOLE);
                        final List<Long> notAnchored =
                                members_.required("notAnchored", Shapes.list(Shapes.WHOLE));
                        final List<String> missing =
                                members_.required("missing", Shapes.list(Shapes.TEXT));
                        final Boolean anchorRead = members_.required("anchorRead", Shapes.TRUTH);
                        final Long beforeAnchor = members_.required("beforeAnchor", Shapes.WHOLE);
                        if (!members_.sound()
                                || holds == null
                                || lines == null
                                || firstBroken == null
                                || notAnchored == null
                                || missing == null
                                || anchorRead == null
                                || beforeAnchor == null) {
                            return null;
                        }
                        return new VerifyEventsAnswer(
                                holds,
                                lines,
                                firstBroken,
                                notAnchored,
                                missing,
                                anchorRead,
                                beforeAnchor);
                    });

    /** Refuses a missing member and copies the lists. */
    public VerifyEventsAnswer {
        notAnchored = List.copyOf(notAnchored);
        missing = List.copyOf(missing);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<VerifyEventsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("holds", this.holds);
        document.put("lines", this.lines);
        document.put("firstBroken", this.firstBroken);
        document.put("notAnchored", this.notAnchored);
        document.put("missing", this.missing);
        document.put("anchorRead", this.anchorRead);
        document.put("beforeAnchor", this.beforeAnchor);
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
                .holds(this.holds)
                .lines(this.lines)
                .firstBroken(this.firstBroken)
                .notAnchored(this.notAnchored)
                .missing(this.missing)
                .anchorRead(this.anchorRead)
                .beforeAnchor(this.beforeAnchor);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "VerifyEventsAnswer[holds, lines, firstBroken, notAnchored, missing, anchorRead,"
                   + " beforeAnchor]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean holds;
        private @Nullable Long lines;
        private @Nullable Long firstBroken;
        private @Nullable List<Long> notAnchored;
        private @Nullable List<String> missing;
        private @Nullable Boolean anchorRead;
        private @Nullable Long beforeAnchor;

        private Builder() {}

        /**
         * Sets holds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder holds(final boolean value) {
            this.holds = value;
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
         * Sets firstBroken.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder firstBroken(final long value) {
            this.firstBroken = value;
            return this;
        }

        /**
         * Sets notAnchored.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder notAnchored(final List<Long> value) {
            this.notAnchored = value;
            return this;
        }

        /**
         * Sets missing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder missing(final List<String> value) {
            this.missing = value;
            return this;
        }

        /**
         * Sets anchorRead.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder anchorRead(final boolean value) {
            this.anchorRead = value;
            return this;
        }

        /**
         * Sets beforeAnchor.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder beforeAnchor(final long value) {
            this.beforeAnchor = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public VerifyEventsAnswer build() {
            return new VerifyEventsAnswer(
                    Objects.requireNonNull(this.holds, "holds"),
                    Objects.requireNonNull(this.lines, "lines"),
                    Objects.requireNonNull(this.firstBroken, "firstBroken"),
                    Objects.requireNonNull(this.notAnchored, "notAnchored"),
                    Objects.requireNonNull(this.missing, "missing"),
                    Objects.requireNonNull(this.anchorRead, "anchorRead"),
                    Objects.requireNonNull(this.beforeAnchor, "beforeAnchor"));
        }
    }
}
