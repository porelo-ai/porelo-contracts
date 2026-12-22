package org.fuin.porelo.contracts.daemon.common;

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
 * The build of one commit the task pushed, as Porelo handed it into the task: build-&lt;first 12 of
 * commit&gt;.txt in /porelo/files, and each delivered log beside it. A log's text is in the task
 * only.
 *
 * @param commit The member commit.
 * @param verdict "queued" | "running" | "success" | "failure" | "cancelled" | "unknown"
 * @param jobs Every job the forge reports for the commit, in its order, once the verdict is
 *     "failure" or final: with the project's builds.logs "failure" (the default) a log for each
 *     failed job, with "all" a log for every job once the verdict is final. Empty while queued or
 *     running, and for "unknown". At most 50.
 * @param since UTC, when the verdict last changed.
 * @param detail Why "unknown" - a rate limit, a credential the forge refused, the vault shut, no
 *     build for that commit, no verdict within the deadline - or what more the forge said; empty
 *     otherwise.
 * @param runs Each run of a workflow for the commit, with its own state, at every answer of the
 *     reader - also while queued or running, one line each on a tile. Empty when the reader names
 *     none. At most 50.
 */
public record Build(
        String commit,
        String verdict,
        List<BuildJob> jobs,
        String since,
        String detail,
        List<BuildRun> runs)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Build> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String verdict = members_.required("verdict", Shapes.TEXT);
                        final List<BuildJob> jobs =
                                members_.required("jobs", Shapes.list(BuildJob.SHAPE));
                        final String since = members_.required("since", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final List<BuildRun> runs =
                                members_.required("runs", Shapes.list(BuildRun.SHAPE));
                        if (!members_.sound()
                                || commit == null
                                || verdict == null
                                || jobs == null
                                || since == null
                                || detail == null
                                || runs == null) {
                            return null;
                        }
                        return new Build(commit, verdict, jobs, since, detail, runs);
                    });

    /** Refuses a missing member and copies the lists. */
    public Build {
        Objects.requireNonNull(commit, "commit");
        Objects.requireNonNull(verdict, "verdict");
        jobs = List.copyOf(jobs);
        Objects.requireNonNull(since, "since");
        Objects.requireNonNull(detail, "detail");
        runs = List.copyOf(runs);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Build> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("commit", this.commit);
        document.put("verdict", this.verdict);
        document.put("jobs", Shapes.each(this.jobs, each1 -> each1.toDocument()));
        document.put("since", this.since);
        document.put("detail", this.detail);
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
                .commit(this.commit)
                .verdict(this.verdict)
                .jobs(this.jobs)
                .since(this.since)
                .detail(this.detail)
                .runs(this.runs);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Build[commit, verdict, jobs, since, detail, runs]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String commit;
        private @Nullable String verdict;
        private @Nullable List<BuildJob> jobs;
        private @Nullable String since;
        private @Nullable String detail;
        private @Nullable List<BuildRun> runs;

        private Builder() {}

        /**
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
            return this;
        }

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
        public Builder jobs(final List<BuildJob> value) {
            this.jobs = value;
            return this;
        }

        /**
         * Sets since.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder since(final String value) {
            this.since = value;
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
         * @param value The value.
         * @return This builder.
         */
        public Builder runs(final List<BuildRun> value) {
            this.runs = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Build build() {
            return new Build(
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.verdict, "verdict"),
                    Objects.requireNonNull(this.jobs, "jobs"),
                    Objects.requireNonNull(this.since, "since"),
                    Objects.requireNonNull(this.detail, "detail"),
                    Objects.requireNonNull(this.runs, "runs"));
        }
    }
}
