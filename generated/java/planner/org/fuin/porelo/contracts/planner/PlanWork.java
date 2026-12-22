package org.fuin.porelo.contracts.planner;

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
 * The record PlanWork.
 *
 * @param run A story's run, drawn by the planner when the run starts and kept while it stands;
 *     opaque to the window, which compares it only for equality.
 * @param tasks The member tasks.
 * @param coordinator The member coordinator.
 * @param since The member since.
 * @param atWork The member atWork.
 * @param repositories The member repositories.
 * @param comment The member comment.
 * @param readingRounds The member readingRounds.
 * @param issueReadingRounds The member issueReadingRounds.
 * @param issues The member issues.
 * @param starts The run's offers made without a request of the window's, which wait for their
 *     Start: an author sent back to answer the points open at the gate push its work waits at, with
 *     the role that built the work and that push as its place, started under that push's name; an
 *     author sent back to answer the points open at its task's own pull request, once Porelo
 *     forwarded the gate push there, with the same role and place ownPullRequest, started under the
 *     same task's name; or an author of an issue that was built before, started again in the task
 *     of that build, with the place ownPullRequest, while its pull request is open, as a new task
 *     with no place that goes on in that pull request where the task is gone or somebody else's
 *     commit stands on its branch, and as a new task with no place from the default branch once it
 *     is merged, which is asked right before the Start; or, where the reading rule names a role
 *     that reads another task's work, a task of that role at a new head at the place the work waits
 *     at, with that place, started under a task name of its own, never the name of the task whose
 *     work it reads; or the building work of an issue the run's Start held back by a blocker or a
 *     wait not done, once each of them stands in review or closed, with the building rule's role,
 *     no place and no result, for that one issue, which the run's repositories then list, started
 *     under a task name of its own, and served only while nothing holds the issue back on the board
 *     as it stands. The planner starts each once through Porelo's Start, so the window only shows
 *     them; empty when none waits, and for a stopped or halted run.
 * @param groups Each group of the run's work with its lane and sub-agents, and the reason of one
 *     the plan holds back; absent where the plan names no groups.
 */
public record PlanWork(
        String run,
        List<PlanWorkTask> tasks,
        @Nullable String coordinator,
        String since,
        boolean atWork,
        List<PlanRepositoryWork> repositories,
        String comment,
        long readingRounds,
        List<IssueReadingRounds> issueReadingRounds,
        List<PlanWorkIssue> issues,
        List<PlanningStartTask> starts,
        @Nullable List<PlanWorkGroup> groups)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanWork> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String run = members_.required("run", Shapes.TEXT);
                        final List<PlanWorkTask> tasks =
                                members_.required("tasks", Shapes.list(PlanWorkTask.SHAPE));
                        final String coordinator = members_.nullable("coordinator", Shapes.TEXT);
                        final String since = members_.required("since", Shapes.TEXT);
                        final Boolean atWork = members_.required("atWork", Shapes.TRUTH);
                        final List<PlanRepositoryWork> repositories =
                                members_.required(
                                        "repositories", Shapes.list(PlanRepositoryWork.SHAPE));
                        final String comment = members_.required("comment", Shapes.TEXT);
                        final Long readingRounds = members_.required("readingRounds", Shapes.WHOLE);
                        final List<IssueReadingRounds> issueReadingRounds =
                                members_.required(
                                        "issueReadingRounds",
                                        Shapes.list(IssueReadingRounds.SHAPE));
                        final List<PlanWorkIssue> issues =
                                members_.required("issues", Shapes.list(PlanWorkIssue.SHAPE));
                        final List<PlanningStartTask> starts =
                                members_.required("starts", Shapes.list(PlanningStartTask.SHAPE));
                        final List<PlanWorkGroup> groups =
                                members_.optional("groups", Shapes.list(PlanWorkGroup.SHAPE));
                        if (!members_.sound()
                                || run == null
                                || tasks == null
                                || since == null
                                || atWork == null
                                || repositories == null
                                || comment == null
                                || readingRounds == null
                                || issueReadingRounds == null
                                || issues == null
                                || starts == null) {
                            return null;
                        }
                        return new PlanWork(
                                run,
                                tasks,
                                coordinator,
                                since,
                                atWork,
                                repositories,
                                comment,
                                readingRounds,
                                issueReadingRounds,
                                issues,
                                starts,
                                groups);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanWork {
        Objects.requireNonNull(run, "run");
        tasks = List.copyOf(tasks);
        Objects.requireNonNull(since, "since");
        repositories = List.copyOf(repositories);
        Objects.requireNonNull(comment, "comment");
        issueReadingRounds = List.copyOf(issueReadingRounds);
        issues = List.copyOf(issues);
        starts = List.copyOf(starts);
        groups = groups == null ? null : List.copyOf(groups);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanWork> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("run", this.run);
        document.put("tasks", Shapes.each(this.tasks, each1 -> each1.toDocument()));
        document.put("coordinator", this.coordinator);
        document.put("since", this.since);
        document.put("atWork", this.atWork);
        document.put("repositories", Shapes.each(this.repositories, each1 -> each1.toDocument()));
        document.put("comment", this.comment);
        document.put("readingRounds", this.readingRounds);
        document.put(
                "issueReadingRounds",
                Shapes.each(this.issueReadingRounds, each1 -> each1.toDocument()));
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        document.put("starts", Shapes.each(this.starts, each1 -> each1.toDocument()));
        if (this.groups != null) {
            document.put("groups", Shapes.each(this.groups, each1 -> each1.toDocument()));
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
                .run(this.run)
                .tasks(this.tasks)
                .coordinator(this.coordinator)
                .since(this.since)
                .atWork(this.atWork)
                .repositories(this.repositories)
                .comment(this.comment)
                .readingRounds(this.readingRounds)
                .issueReadingRounds(this.issueReadingRounds)
                .issues(this.issues)
                .starts(this.starts)
                .groups(this.groups);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanWork[run, tasks, coordinator, since, atWork, repositories, comment,"
                   + " readingRounds, issueReadingRounds, issues, starts, groups]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String run;
        private @Nullable List<PlanWorkTask> tasks;
        private @Nullable String coordinator;
        private @Nullable String since;
        private @Nullable Boolean atWork;
        private @Nullable List<PlanRepositoryWork> repositories;
        private @Nullable String comment;
        private @Nullable Long readingRounds;
        private @Nullable List<IssueReadingRounds> issueReadingRounds;
        private @Nullable List<PlanWorkIssue> issues;
        private @Nullable List<PlanningStartTask> starts;
        private @Nullable List<PlanWorkGroup> groups;

        private Builder() {}

        /**
         * Sets run.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder run(final String value) {
            this.run = value;
            return this;
        }

        /**
         * Sets tasks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tasks(final List<PlanWorkTask> value) {
            this.tasks = value;
            return this;
        }

        /**
         * Sets coordinator.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder coordinator(final @Nullable String value) {
            this.coordinator = value;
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
         * Sets atWork.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder atWork(final boolean value) {
            this.atWork = value;
            return this;
        }

        /**
         * Sets repositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repositories(final List<PlanRepositoryWork> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Sets comment.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder comment(final String value) {
            this.comment = value;
            return this;
        }

        /**
         * Sets readingRounds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readingRounds(final long value) {
            this.readingRounds = value;
            return this;
        }

        /**
         * Sets issueReadingRounds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issueReadingRounds(final List<IssueReadingRounds> value) {
            this.issueReadingRounds = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<PlanWorkIssue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets starts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder starts(final List<PlanningStartTask> value) {
            this.starts = value;
            return this;
        }

        /**
         * Sets groups.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder groups(final @Nullable List<PlanWorkGroup> value) {
            this.groups = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanWork build() {
            return new PlanWork(
                    Objects.requireNonNull(this.run, "run"),
                    Objects.requireNonNull(this.tasks, "tasks"),
                    this.coordinator,
                    Objects.requireNonNull(this.since, "since"),
                    Objects.requireNonNull(this.atWork, "atWork"),
                    Objects.requireNonNull(this.repositories, "repositories"),
                    Objects.requireNonNull(this.comment, "comment"),
                    Objects.requireNonNull(this.readingRounds, "readingRounds"),
                    Objects.requireNonNull(this.issueReadingRounds, "issueReadingRounds"),
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.starts, "starts"),
                    this.groups);
        }
    }
}
