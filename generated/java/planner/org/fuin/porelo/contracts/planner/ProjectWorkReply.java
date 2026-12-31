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
 * The record ProjectWorkReply.
 *
 * @param runs Each run with a task at work, an issue asking the person, an issue that waits for its
 *     story's analysis or an unattended offer waiting for a key, by story.
 * @param needsYou Each open item that asks the person, an issue or an analysis: the issues by story
 *     and issue, then the analyses, the oldest first, one item for each, also over several stories.
 *     An issue that waits for its story's analysis is no item. An issue of a running plan's run
 *     that waits for a key, as no released task is left or its repository is not released, is no
 *     item here: its plan's stock in `planStocks` says `needsYou` for all of them, one item for the
 *     plan.
 * @param planHeld Each reason why the project's plan starts nothing now, or keeps some of its
 *     starts back as PlanHeldReason says, the board's held line; absent or empty where none stands.
 * @param placedAt When the plan's placements were read; where VAULT_LOCKED stands they rest on this
 *     earlier read.
 * @param stories Each story with a recorded run, by story; one left out has none. Absent while the
 *     planner holds no board to read them against, which is not known yet.
 * @param issues Each issue with work, by issue; one left out has none, as `IssueWork` says. Absent
 *     while the planner holds no board to read them against, which is not known yet.
 * @param plan The id of the project's newest running plan, as getProjectPlans lists it; absent
 *     while no plan runs.
 * @param planStocks The one stock of certified keys of each running plan that has a recorded run,
 *     by the plan's id; absent where no such plan runs.
 * @param plansOverBound Each running plan that starts nothing more, or nothing more of a model, as
 *     a usage bound of its own is reached: one item a plan that asks the person, beside `needsYou`,
 *     by the plan's id. Its tasks at work go on, and so do the project's other plans. It leaves
 *     once the person raises the bound with setPlanInputs or ends the plan, or once a sum that was
 *     not known is known and below the bound. Absent where no plan reached one.
 * @param installation This computer's installation, which decides whether the planner makes plans;
 *     a window that reads none takes plans as available.
 */
public record ProjectWorkReply(
        List<ProjectWorkRun> runs,
        List<ProjectWorkNeed> needsYou,
        @Nullable List<PlanHeldReason> planHeld,
        @Nullable String placedAt,
        @Nullable List<StoryWork> stories,
        @Nullable List<IssueWork> issues,
        @Nullable String plan,
        @Nullable List<PlanStock> planStocks,
        @Nullable List<PlanOverBound> plansOverBound,
        @Nullable Installation installation)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProjectWorkReply> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ProjectWorkRun> runs =
                                members_.required("runs", Shapes.list(ProjectWorkRun.SHAPE));
                        final List<ProjectWorkNeed> needsYou =
                                members_.required("needsYou", Shapes.list(ProjectWorkNeed.SHAPE));
                        final List<PlanHeldReason> planHeld =
                                members_.optional("planHeld", Shapes.list(PlanHeldReason.SHAPE));
                        final String placedAt = members_.optional("placedAt", Shapes.TEXT);
                        final List<StoryWork> stories =
                                members_.optional("stories", Shapes.list(StoryWork.SHAPE));
                        final List<IssueWork> issues =
                                members_.optional("issues", Shapes.list(IssueWork.SHAPE));
                        final String plan = members_.optional("plan", Shapes.TEXT);
                        final List<PlanStock> planStocks =
                                members_.optional("planStocks", Shapes.list(PlanStock.SHAPE));
                        final List<PlanOverBound> plansOverBound =
                                members_.optional(
                                        "plansOverBound", Shapes.list(PlanOverBound.SHAPE));
                        final Installation installation =
                                members_.optional("installation", Installation.SHAPE);
                        if (!members_.sound() || runs == null || needsYou == null) {
                            return null;
                        }
                        return new ProjectWorkReply(
                                runs,
                                needsYou,
                                planHeld,
                                placedAt,
                                stories,
                                issues,
                                plan,
                                planStocks,
                                plansOverBound,
                                installation);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProjectWorkReply {
        runs = List.copyOf(runs);
        needsYou = List.copyOf(needsYou);
        planHeld = planHeld == null ? null : List.copyOf(planHeld);
        stories = stories == null ? null : List.copyOf(stories);
        issues = issues == null ? null : List.copyOf(issues);
        planStocks = planStocks == null ? null : List.copyOf(planStocks);
        plansOverBound = plansOverBound == null ? null : List.copyOf(plansOverBound);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProjectWorkReply> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("runs", Shapes.each(this.runs, each1 -> each1.toDocument()));
        document.put("needsYou", Shapes.each(this.needsYou, each1 -> each1.toDocument()));
        if (this.planHeld != null) {
            document.put("planHeld", Shapes.each(this.planHeld, each1 -> each1.toDocument()));
        }
        if (this.placedAt != null) {
            document.put("placedAt", this.placedAt);
        }
        if (this.stories != null) {
            document.put("stories", Shapes.each(this.stories, each1 -> each1.toDocument()));
        }
        if (this.issues != null) {
            document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        }
        if (this.plan != null) {
            document.put("plan", this.plan);
        }
        if (this.planStocks != null) {
            document.put("planStocks", Shapes.each(this.planStocks, each1 -> each1.toDocument()));
        }
        if (this.plansOverBound != null) {
            document.put(
                    "plansOverBound",
                    Shapes.each(this.plansOverBound, each1 -> each1.toDocument()));
        }
        if (this.installation != null) {
            document.put("installation", this.installation.toDocument());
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
                .runs(this.runs)
                .needsYou(this.needsYou)
                .planHeld(this.planHeld)
                .placedAt(this.placedAt)
                .stories(this.stories)
                .issues(this.issues)
                .plan(this.plan)
                .planStocks(this.planStocks)
                .plansOverBound(this.plansOverBound)
                .installation(this.installation);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProjectWorkReply[runs, needsYou, planHeld, placedAt, stories, issues, plan,"
                   + " planStocks, plansOverBound, installation]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ProjectWorkRun> runs;
        private @Nullable List<ProjectWorkNeed> needsYou;
        private @Nullable List<PlanHeldReason> planHeld;
        private @Nullable String placedAt;
        private @Nullable List<StoryWork> stories;
        private @Nullable List<IssueWork> issues;
        private @Nullable String plan;
        private @Nullable List<PlanStock> planStocks;
        private @Nullable List<PlanOverBound> plansOverBound;
        private @Nullable Installation installation;

        private Builder() {}

        /**
         * Sets runs.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder runs(final List<ProjectWorkRun> value) {
            this.runs = value;
            return this;
        }

        /**
         * Sets needsYou.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder needsYou(final List<ProjectWorkNeed> value) {
            this.needsYou = value;
            return this;
        }

        /**
         * Sets planHeld.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder planHeld(final @Nullable List<PlanHeldReason> value) {
            this.planHeld = value;
            return this;
        }

        /**
         * Sets placedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder placedAt(final @Nullable String value) {
            this.placedAt = value;
            return this;
        }

        /**
         * Sets stories.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder stories(final @Nullable List<StoryWork> value) {
            this.stories = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issues(final @Nullable List<IssueWork> value) {
            this.issues = value;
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
         * Sets planStocks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder planStocks(final @Nullable List<PlanStock> value) {
            this.planStocks = value;
            return this;
        }

        /**
         * Sets plansOverBound.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder plansOverBound(final @Nullable List<PlanOverBound> value) {
            this.plansOverBound = value;
            return this;
        }

        /**
         * Sets installation.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder installation(final @Nullable Installation value) {
            this.installation = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProjectWorkReply build() {
            return new ProjectWorkReply(
                    Objects.requireNonNull(this.runs, "runs"),
                    Objects.requireNonNull(this.needsYou, "needsYou"),
                    this.planHeld,
                    this.placedAt,
                    this.stories,
                    this.issues,
                    this.plan,
                    this.planStocks,
                    this.plansOverBound,
                    this.installation);
        }
    }
}
