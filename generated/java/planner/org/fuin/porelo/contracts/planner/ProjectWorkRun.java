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
 * The record ProjectWorkRun.
 *
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param run The planner's id of the ordered run, as `getStoryWork` answers it; the stock of the
 *     run's certified keys has the purpose `planner/&lt;run&gt;`, unless the run names a `plan`.
 * @param plan The id of the running plan whose stock the run draws its keys from, one of
 *     `planStocks`; absent for a run with a stock of its own, as a start from the board makes, and
 *     once the plan ended.
 * @param since When the run started.
 * @param tasks The member tasks.
 * @param keysWanted How many of the run's offers the planner starts from its stock, without a
 *     press, are not started yet, so how many certified keys the stock is to hold: unattended
 *     offers by a role that starts no one, not refused by Porelo; in a run that names a `plan`,
 *     also one for each issue it holds back until a blocker or a wait is done; 0 for a stopped or
 *     halted run.
 * @param keysLeft The certified keys left in the run's stock; absent where Porelo did not say,
 *     which is never none, for a stopped or halted run, whose stock is ended, and for a run that
 *     names a `plan`, whose keys `planStocks` counts.
 * @param releaseRepositories What the release of the run's stock has to name, in the order of the
 *     names: each repository of an offer that waits or of an open issue an agent works in the run's
 *     story, those held back included, once, so an issue added to the story in a new repository
 *     stands here before any task of it is offered; `wanted` adds up to `keysWanted`, a task that
 *     reads every repository and names none counted in the project's own. Absent for a run that
 *     names a `plan`, whose stock `planStocks` holds, and while it is not known yet, as without a
 *     board or where a task's repository cannot be told.
 * @param wholeProject Whether a task that waits for a key of the run's stock reads every repository
 *     of the project; present with `releaseRepositories`.
 * @param issue The one issue the run's work is for: the one its Start named, where it named exactly
 *     one and the run holds back no other issue; absent for the work of a story.
 * @param lastReleaseEnd The latest end of a release the planner saw in the run's stock, whenever a
 *     pass read the stock, also while the run's plan is held or its work waits; kept with the run
 *     so it holds after a restart: a run that waits for a key with an end here had a release whose
 *     keys were used or expired; for one without, the planner saw none, which may still have
 *     expired unseen. Absent while the planner saw no release for the run.
 * @param held Each group of the run the plan holds back now, with its reason; absent or empty where
 *     none waits.
 */
public record ProjectWorkRun(
        String story,
        String run,
        @Nullable String plan,
        String since,
        List<ProjectWorkTask> tasks,
        long keysWanted,
        @Nullable Long keysLeft,
        @Nullable List<ReleaseRepository> releaseRepositories,
        @Nullable Boolean wholeProject,
        @Nullable String issue,
        @Nullable String lastReleaseEnd,
        @Nullable List<HeldGroup> held)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProjectWorkRun> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String story = members_.required("story", Shapes.TEXT);
                        final String run = members_.required("run", Shapes.TEXT);
                        final String plan = members_.optional("plan", Shapes.TEXT);
                        final String since = members_.required("since", Shapes.TEXT);
                        final List<ProjectWorkTask> tasks =
                                members_.required("tasks", Shapes.list(ProjectWorkTask.SHAPE));
                        final Long keysWanted = members_.required("keysWanted", Shapes.WHOLE);
                        final Long keysLeft = members_.optional("keysLeft", Shapes.WHOLE);
                        final List<ReleaseRepository> releaseRepositories =
                                members_.optional(
                                        "releaseRepositories",
                                        Shapes.list(ReleaseRepository.SHAPE));
                        final Boolean wholeProject =
                                members_.optional("wholeProject", Shapes.TRUTH);
                        final String issue = members_.optional("issue", Shapes.TEXT);
                        final String lastReleaseEnd =
                                members_.optional("lastReleaseEnd", Shapes.TEXT);
                        final List<HeldGroup> held =
                                members_.optional("held", Shapes.list(HeldGroup.SHAPE));
                        if (!members_.sound()
                                || story == null
                                || run == null
                                || since == null
                                || tasks == null
                                || keysWanted == null) {
                            return null;
                        }
                        return new ProjectWorkRun(
                                story,
                                run,
                                plan,
                                since,
                                tasks,
                                keysWanted,
                                keysLeft,
                                releaseRepositories,
                                wholeProject,
                                issue,
                                lastReleaseEnd,
                                held);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProjectWorkRun {
        Objects.requireNonNull(story, "story");
        Objects.requireNonNull(run, "run");
        Objects.requireNonNull(since, "since");
        tasks = List.copyOf(tasks);
        releaseRepositories = releaseRepositories == null ? null : List.copyOf(releaseRepositories);
        held = held == null ? null : List.copyOf(held);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProjectWorkRun> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("story", this.story);
        document.put("run", this.run);
        if (this.plan != null) {
            document.put("plan", this.plan);
        }
        document.put("since", this.since);
        document.put("tasks", Shapes.each(this.tasks, each1 -> each1.toDocument()));
        document.put("keysWanted", this.keysWanted);
        if (this.keysLeft != null) {
            document.put("keysLeft", this.keysLeft);
        }
        if (this.releaseRepositories != null) {
            document.put(
                    "releaseRepositories",
                    Shapes.each(this.releaseRepositories, each1 -> each1.toDocument()));
        }
        if (this.wholeProject != null) {
            document.put("wholeProject", this.wholeProject);
        }
        if (this.issue != null) {
            document.put("issue", this.issue);
        }
        if (this.lastReleaseEnd != null) {
            document.put("lastReleaseEnd", this.lastReleaseEnd);
        }
        if (this.held != null) {
            document.put("held", Shapes.each(this.held, each1 -> each1.toDocument()));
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
                .story(this.story)
                .run(this.run)
                .plan(this.plan)
                .since(this.since)
                .tasks(this.tasks)
                .keysWanted(this.keysWanted)
                .keysLeft(this.keysLeft)
                .releaseRepositories(this.releaseRepositories)
                .wholeProject(this.wholeProject)
                .issue(this.issue)
                .lastReleaseEnd(this.lastReleaseEnd)
                .held(this.held);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProjectWorkRun[story, run, plan, since, tasks, keysWanted, keysLeft,"
                   + " releaseRepositories, wholeProject, issue, lastReleaseEnd, held]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String story;
        private @Nullable String run;
        private @Nullable String plan;
        private @Nullable String since;
        private @Nullable List<ProjectWorkTask> tasks;
        private @Nullable Long keysWanted;
        private @Nullable Long keysLeft;
        private @Nullable List<ReleaseRepository> releaseRepositories;
        private @Nullable Boolean wholeProject;
        private @Nullable String issue;
        private @Nullable String lastReleaseEnd;
        private @Nullable List<HeldGroup> held;

        private Builder() {}

        /**
         * Sets story.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder story(final String value) {
            this.story = value;
            return this;
        }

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
         * Sets plan.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder plan(final @Nullable String value) {
            this.plan = value;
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
         * Sets tasks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tasks(final List<ProjectWorkTask> value) {
            this.tasks = value;
            return this;
        }

        /**
         * Sets keysWanted.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder keysWanted(final long value) {
            this.keysWanted = value;
            return this;
        }

        /**
         * Sets keysLeft.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder keysLeft(final @Nullable Long value) {
            this.keysLeft = value;
            return this;
        }

        /**
         * Sets releaseRepositories.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder releaseRepositories(final @Nullable List<ReleaseRepository> value) {
            this.releaseRepositories = value;
            return this;
        }

        /**
         * Sets wholeProject.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder wholeProject(final @Nullable Boolean value) {
            this.wholeProject = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets lastReleaseEnd.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lastReleaseEnd(final @Nullable String value) {
            this.lastReleaseEnd = value;
            return this;
        }

        /**
         * Sets held.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder held(final @Nullable List<HeldGroup> value) {
            this.held = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProjectWorkRun build() {
            return new ProjectWorkRun(
                    Objects.requireNonNull(this.story, "story"),
                    Objects.requireNonNull(this.run, "run"),
                    this.plan,
                    Objects.requireNonNull(this.since, "since"),
                    Objects.requireNonNull(this.tasks, "tasks"),
                    Objects.requireNonNull(this.keysWanted, "keysWanted"),
                    this.keysLeft,
                    this.releaseRepositories,
                    this.wholeProject,
                    this.issue,
                    this.lastReleaseEnd,
                    this.held);
        }
    }
}
