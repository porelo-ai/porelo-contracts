package org.fuin.porelo.contracts.adapter.build;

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
 * The answer of Build.
 *
 * @param verdict The member verdict.
 * @param jobs The member jobs.
 * @param detail The member detail.
 * @param runs The member runs.
 */
public record BuildAnswer(String verdict, List<Job> jobs, String detail, @Nullable List<Run> runs)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<BuildAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String verdict = members_.required("verdict", Shapes.TEXT);
                        final List<Job> jobs = members_.required("jobs", Shapes.list(Job.SHAPE));
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final List<Run> runs = members_.optional("runs", Shapes.list(Run.SHAPE));
                        if (!members_.sound()
                                || verdict == null
                                || jobs == null
                                || detail == null) {
                            return null;
                        }
                        return new BuildAnswer(verdict, jobs, detail, runs);
                    });

    /** Refuses a missing member and copies the lists. */
    public BuildAnswer {
        Objects.requireNonNull(verdict, "verdict");
        jobs = List.copyOf(jobs);
        Objects.requireNonNull(detail, "detail");
        runs = runs == null ? null : List.copyOf(runs);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<BuildAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("verdict", this.verdict);
        document.put("jobs", Shapes.each(this.jobs, each1 -> each1.toDocument()));
        document.put("detail", this.detail);
        if (this.runs != null) {
            document.put("runs", Shapes.each(this.runs, each1 -> each1.toDocument()));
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
                .verdict(this.verdict)
                .jobs(this.jobs)
                .detail(this.detail)
                .runs(this.runs);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "BuildAnswer[verdict, jobs, detail, runs]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String verdict;
        private @Nullable List<Job> jobs;
        private @Nullable String detail;
        private @Nullable List<Run> runs;

        private Builder() {}

        /**
         * Sets verdict.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder verdict(final String value) {
            this.verdict = value;
            return this;
        }

        /**
         * Sets jobs.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder jobs(final List<Job> value) {
            this.jobs = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets runs.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder runs(final @Nullable List<Run> value) {
            this.runs = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public BuildAnswer build() {
            return new BuildAnswer(
                    Objects.requireNonNull(this.verdict, "verdict"),
                    Objects.requireNonNull(this.jobs, "jobs"),
                    Objects.requireNonNull(this.detail, "detail"),
                    this.runs);
        }
    }
}
