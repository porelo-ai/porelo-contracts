package org.fuin.porelo.contracts.daemon.gate;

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
 * The answer of ReviewSummary.
 *
 * @param openFindings Findings not yet answered.
 * @param openThreads Threads still open; a resolved thread is not counted.
 * @param runs Each run that reviewed the push; empty when none did, never a run made up.
 */
public record ReviewSummaryAnswer(long openFindings, long openThreads, List<ReviewRun> runs)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewSummaryAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long openFindings = members_.required("openFindings", Shapes.WHOLE);
                        final Long openThreads = members_.required("openThreads", Shapes.WHOLE);
                        final List<ReviewRun> runs =
                                members_.required("runs", Shapes.list(ReviewRun.SHAPE));
                        if (!members_.sound()
                                || openFindings == null
                                || openThreads == null
                                || runs == null) {
                            return null;
                        }
                        return new ReviewSummaryAnswer(openFindings, openThreads, runs);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewSummaryAnswer {
        runs = List.copyOf(runs);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewSummaryAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("openFindings", this.openFindings);
        document.put("openThreads", this.openThreads);
        document.put("runs", Shapes.each(this.runs, each1 -> each1.toDocument()));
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
                .openFindings(this.openFindings)
                .openThreads(this.openThreads)
                .runs(this.runs);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewSummaryAnswer[openFindings, openThreads, runs]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long openFindings;
        private @Nullable Long openThreads;
        private @Nullable List<ReviewRun> runs;

        private Builder() {}

        /**
         * Sets openFindings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder openFindings(final long value) {
            this.openFindings = value;
            return this;
        }

        /**
         * Sets openThreads.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder openThreads(final long value) {
            this.openThreads = value;
            return this;
        }

        /**
         * Sets runs.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder runs(final List<ReviewRun> value) {
            this.runs = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReviewSummaryAnswer build() {
            return new ReviewSummaryAnswer(
                    Objects.requireNonNull(this.openFindings, "openFindings"),
                    Objects.requireNonNull(this.openThreads, "openThreads"),
                    Objects.requireNonNull(this.runs, "runs"));
        }
    }
}
