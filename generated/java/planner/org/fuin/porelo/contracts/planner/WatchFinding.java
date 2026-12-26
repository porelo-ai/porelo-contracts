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
 * One finding of the plan's watch.
 *
 * @param finding STALLED: no sign of work for longer than the estimate times the factor.
 *     ROUNDS_EXCEEDED: the reading rounds are used up. STARTS_REFUSED: a start was refused as often
 *     as the bound says.
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param task The task at work it is about; absent where none is, always for STARTS_REFUSED.
 * @param measured What was counted: minutes without a sign of work, rounds or refused starts.
 * @param bound The bound it passed or reached, in the same unit.
 */
public record WatchFinding(
        String finding, String issue, @Nullable String task, long measured, long bound)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WatchFinding> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String finding = members_.required("finding", Shapes.TEXT);
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String task = members_.optional("task", Shapes.TEXT);
                        final Long measured = members_.required("measured", Shapes.WHOLE);
                        final Long bound = members_.required("bound", Shapes.WHOLE);
                        if (!members_.sound()
                                || finding == null
                                || issue == null
                                || measured == null
                                || bound == null) {
                            return null;
                        }
                        return new WatchFinding(finding, issue, task, measured, bound);
                    });

    /** Refuses a missing member and copies the lists. */
    public WatchFinding {
        Objects.requireNonNull(finding, "finding");
        Objects.requireNonNull(issue, "issue");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WatchFinding> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("finding", this.finding);
        document.put("issue", this.issue);
        if (this.task != null) {
            document.put("task", this.task);
        }
        document.put("measured", this.measured);
        document.put("bound", this.bound);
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
                .finding(this.finding)
                .issue(this.issue)
                .task(this.task)
                .measured(this.measured)
                .bound(this.bound);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WatchFinding[finding, issue, task, measured, bound]";
    }

    /** The words {@code finding} has today; a reader passes over one it does not know. */
    public static final class FindingWords {
        /** STALLED. */
        public static final String STALLED = "STALLED";

        /** ROUNDS_EXCEEDED. */
        public static final String ROUNDS_EXCEEDED = "ROUNDS_EXCEEDED";

        /** STARTS_REFUSED. */
        public static final String STARTS_REFUSED = "STARTS_REFUSED";

        private FindingWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String finding;
        private @Nullable String issue;
        private @Nullable String task;
        private @Nullable Long measured;
        private @Nullable Long bound;

        private Builder() {}

        /**
         * Sets finding.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder finding(final String value) {
            this.finding = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issue(final String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets measured.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder measured(final long value) {
            this.measured = value;
            return this;
        }

        /**
         * Sets bound.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bound(final long value) {
            this.bound = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WatchFinding build() {
            return new WatchFinding(
                    Objects.requireNonNull(this.finding, "finding"),
                    Objects.requireNonNull(this.issue, "issue"),
                    this.task,
                    Objects.requireNonNull(this.measured, "measured"),
                    Objects.requireNonNull(this.bound, "bound"));
        }
    }
}
