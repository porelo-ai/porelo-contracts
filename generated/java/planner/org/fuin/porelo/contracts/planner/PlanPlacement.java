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
 * Where a group is placed: a group is one issue of a story or one issue of no story, one of its
 * sub-issues as a step of it, or a step the issue takes beside its build, placed on the lane of the
 * agent that works it and, when one of the agent's sub-agents works it, on that sub-agent's
 * sub-lane. A reader ignores a placement whose kind it does not know.
 *
 * @param group The group, which it keeps over the plan's life: `&lt;story&gt;:&lt;issue&gt;` for an
 *     issue of a story, `&lt;issue&gt;` for an issue of no story,
 *     `&lt;story&gt;:&lt;issue&gt;:&lt;sub-issue&gt;` or `&lt;issue&gt;:&lt;sub-issue&gt;` for a
 *     sub-issue placed as a step of its issue, and `&lt;story&gt;:&lt;issue&gt;&#64;&lt;kind&gt;`
 *     or `&lt;issue&gt;&#64;&lt;kind&gt;` for a step beside the issue's build.
 * @param issue The issue the group belongs to; for a step, a sub-issue's too, the issue it is a
 *     step of.
 * @param shortName The short name of the group's own issue: the sub-issue's for a sub-issue placed
 *     as a step, else that of `issue`; absent where the board does not hold it.
 * @param lane The lane, the agent responsible for the repository whose task works the group, by its
 *     name, such as `Planner`, as the work rules' `plan.owners` name it; a repository no agent is
 *     named for is a lane of its own, named by the repository.
 * @param subLane The sub-lane, the agent's sub-agent that works the group, such as `sub-agent 1`,
 *     or `readings` for a reading of the issue's plan or code by a sub-agent of another model;
 *     absent when the agent works it itself. No two groups stand on one sub-lane at once: an issue
 *     at work that finds the agent's row and every sub-agent's taken by others at work stands on a
 *     further sub-lane of its own, numbered on past the lane's sub-agents.
 * @param repository The repository whose task works the group, by its name; absent where the
 *     planner names none.
 * @param kind GROUP for an issue's own work, its build, and for a sub-issue placed as a step of it;
 *     for a step beside the build, in the order an issue takes them, PLAN_READING (the plan's
 *     reading before the build), CODE_READING (the code's reading with its fixes), VM_RUN (the
 *     native build and the run on a VM), PUSH, FORGE_BUILD (the forge's Build of the pushed commit)
 *     and PIN_RAISE (the raise of the issue's pin where an issue of another repository waits for
 *     it). Only a GROUP starts a task. A reader ignores a kind it does not know.
 * @param needs The groups this one waits for, by their group; it starts once each has ended. An
 *     early delivery, such as an agreed contract, is a sub-issue of the delivering issue placed as
 *     a group of its own, so a group that needs only the contract names that sub-issue's group,
 *     never its parent's. Absent where it needs none.
 * @param critical Whether the group is on the critical path: the chain from the plan's last end
 *     back through what each group waited for, the group before it on its lane or the need released
 *     last.
 * @param unestimated True for a group whose issue has no estimate, absent for any other. It is
 *     placed in its turn and counts zero minutes, so its start and end say when its turn comes, not
 *     how long it takes, and the ends of its story count only what is estimated. The reason may
 *     name something else that holds it.
 * @param title The title of the group's issue as the tracker holds it, where the group is one
 *     issue; absent otherwise.
 * @param size The size of the group's issue, where it is one issue and sized; absent otherwise.
 * @param priority The priority of the group's issue, where it is one issue; absent otherwise.
 * @param link The group's issue on the tracker, where it is one issue; absent otherwise.
 * @param parent Where the group is a sub-issue placed as a step of its own: its parent issue's
 *     group, on whose row it stands before the parent's remaining work; for a step beside an
 *     issue's build, that issue's group. Absent for an issue's own group.
 * @param step The sub-issue the step is, by its id, where the group is a sub-issue; absent
 *     otherwise.
 * @param order The group's place, counted from 1.
 * @param reason Why it stands there. A group at work reads AT_WORK; a group that starts now reads
 *     what decided it over another group of its lane, STORY_ORDER, PRIORITY, CRITICAL_PATH or
 *     ISSUE_ID, or LANE_FREE when no other could start; any other reads what it waits for:
 *     LANE_BUSY, BLOCKED_BY, STORY_ORDER, PRIORITY, CRITICAL_PATH, ISSUE_ID, WIP_LIMIT,
 *     UNESTIMATED, WAITS_AT_GATE or ELSEWHERE. A reader takes a code it does not know as a wait.
 * @param startsNow Whether the group's task is at work or starts now.
 * @param start When the forecast starts the group; absent for a group at its gate, one a wait holds
 *     or one that waits on such a group. A group not started keeps the start of its last placement
 *     while only time passes.
 * @param end When the forecast ends the group; absent for a group at its gate or one without a
 *     time.
 * @param tasks Each task of the group at work or ended that the plan's runs started. The three
 *     members are absent for one no record of Porelo's was read for, which reads as weaker. Absent
 *     where the planner knows no task of the group.
 */
public record PlanPlacement(
        String group,
        String issue,
        @Nullable String shortName,
        String lane,
        @Nullable String subLane,
        @Nullable String repository,
        String kind,
        @Nullable List<String> needs,
        @Nullable Boolean critical,
        @Nullable Boolean unestimated,
        @Nullable String title,
        @Nullable String size,
        @Nullable String priority,
        @Nullable String link,
        @Nullable String parent,
        @Nullable String step,
        long order,
        PlanReason reason,
        @Nullable Boolean startsNow,
        @Nullable String start,
        @Nullable String end,
        @Nullable List<PlanPlacementTask> tasks)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanPlacement> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String group = members_.required("group", Shapes.TEXT);
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String shortName = members_.optional("shortName", Shapes.TEXT);
                        final String lane = members_.required("lane", Shapes.TEXT);
                        final String subLane = members_.optional("subLane", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final List<String> needs =
                                members_.optional("needs", Shapes.list(Shapes.TEXT));
                        final Boolean critical = members_.optional("critical", Shapes.TRUTH);
                        final Boolean unestimated = members_.optional("unestimated", Shapes.TRUTH);
                        final String title = members_.optional("title", Shapes.TEXT);
                        final String size = members_.optional("size", Shapes.TEXT);
                        final String priority = members_.optional("priority", Shapes.TEXT);
                        final String link = members_.optional("link", Shapes.TEXT);
                        final String parent = members_.optional("parent", Shapes.TEXT);
                        final String step = members_.optional("step", Shapes.TEXT);
                        final Long order = members_.required("order", Shapes.WHOLE);
                        final PlanReason reason = members_.required("reason", PlanReason.SHAPE);
                        final Boolean startsNow = members_.optional("startsNow", Shapes.TRUTH);
                        final String start = members_.optional("start", Shapes.TEXT);
                        final String end = members_.optional("end", Shapes.TEXT);
                        final List<PlanPlacementTask> tasks =
                                members_.optional("tasks", Shapes.list(PlanPlacementTask.SHAPE));
                        if (!members_.sound()
                                || group == null
                                || issue == null
                                || lane == null
                                || kind == null
                                || order == null
                                || reason == null) {
                            return null;
                        }
                        return new PlanPlacement(
                                group,
                                issue,
                                shortName,
                                lane,
                                subLane,
                                repository,
                                kind,
                                needs,
                                critical,
                                unestimated,
                                title,
                                size,
                                priority,
                                link,
                                parent,
                                step,
                                order,
                                reason,
                                startsNow,
                                start,
                                end,
                                tasks);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanPlacement {
        Objects.requireNonNull(group, "group");
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(lane, "lane");
        Objects.requireNonNull(kind, "kind");
        needs = needs == null ? null : List.copyOf(needs);
        Objects.requireNonNull(reason, "reason");
        tasks = tasks == null ? null : List.copyOf(tasks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanPlacement> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("group", this.group);
        document.put("issue", this.issue);
        if (this.shortName != null) {
            document.put("shortName", this.shortName);
        }
        document.put("lane", this.lane);
        if (this.subLane != null) {
            document.put("subLane", this.subLane);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        document.put("kind", this.kind);
        if (this.needs != null) {
            document.put("needs", this.needs);
        }
        if (this.critical != null) {
            document.put("critical", this.critical);
        }
        if (this.unestimated != null) {
            document.put("unestimated", this.unestimated);
        }
        if (this.title != null) {
            document.put("title", this.title);
        }
        if (this.size != null) {
            document.put("size", this.size);
        }
        if (this.priority != null) {
            document.put("priority", this.priority);
        }
        if (this.link != null) {
            document.put("link", this.link);
        }
        if (this.parent != null) {
            document.put("parent", this.parent);
        }
        if (this.step != null) {
            document.put("step", this.step);
        }
        document.put("order", this.order);
        document.put("reason", this.reason.toDocument());
        if (this.startsNow != null) {
            document.put("startsNow", this.startsNow);
        }
        if (this.start != null) {
            document.put("start", this.start);
        }
        if (this.end != null) {
            document.put("end", this.end);
        }
        if (this.tasks != null) {
            document.put("tasks", Shapes.each(this.tasks, each1 -> each1.toDocument()));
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
                .group(this.group)
                .issue(this.issue)
                .shortName(this.shortName)
                .lane(this.lane)
                .subLane(this.subLane)
                .repository(this.repository)
                .kind(this.kind)
                .needs(this.needs)
                .critical(this.critical)
                .unestimated(this.unestimated)
                .title(this.title)
                .size(this.size)
                .priority(this.priority)
                .link(this.link)
                .parent(this.parent)
                .step(this.step)
                .order(this.order)
                .reason(this.reason)
                .startsNow(this.startsNow)
                .start(this.start)
                .end(this.end)
                .tasks(this.tasks);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanPlacement[group, issue, shortName, lane, subLane, repository, kind, needs,"
                   + " critical, unestimated, title, size, priority, link, parent, step, order,"
                   + " reason, startsNow, start, end, tasks]";
    }

    /** The words {@code size} has today; a reader passes over one it does not know. */
    public static final class SizeWords {
        /** XS. */
        public static final String XS = "XS";

        /** S. */
        public static final String S = "S";

        /** M. */
        public static final String M = "M";

        /** L. */
        public static final String L = "L";

        /** XL. */
        public static final String XL = "XL";

        private SizeWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code priority} has today; a reader passes over one it does not know. */
    public static final class PriorityWords {
        /** Highest. */
        public static final String HIGHEST = "Highest";

        /** High. */
        public static final String HIGH = "High";

        /** Medium. */
        public static final String MEDIUM = "Medium";

        /** Low. */
        public static final String LOW = "Low";

        /** Lowest. */
        public static final String LOWEST = "Lowest";

        private PriorityWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String group;
        private @Nullable String issue;
        private @Nullable String shortName;
        private @Nullable String lane;
        private @Nullable String subLane;
        private @Nullable String repository;
        private @Nullable String kind;
        private @Nullable List<String> needs;
        private @Nullable Boolean critical;
        private @Nullable Boolean unestimated;
        private @Nullable String title;
        private @Nullable String size;
        private @Nullable String priority;
        private @Nullable String link;
        private @Nullable String parent;
        private @Nullable String step;
        private @Nullable Long order;
        private @Nullable PlanReason reason;
        private @Nullable Boolean startsNow;
        private @Nullable String start;
        private @Nullable String end;
        private @Nullable List<PlanPlacementTask> tasks;

        private Builder() {}

        /**
         * Sets group.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder group(final String value) {
            this.group = value;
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
         * Sets shortName.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder shortName(final @Nullable String value) {
            this.shortName = value;
            return this;
        }

        /**
         * Sets lane.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lane(final String value) {
            this.lane = value;
            return this;
        }

        /**
         * Sets subLane.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder subLane(final @Nullable String value) {
            this.subLane = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets needs.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder needs(final @Nullable List<String> value) {
            this.needs = value;
            return this;
        }

        /**
         * Sets critical.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder critical(final @Nullable Boolean value) {
            this.critical = value;
            return this;
        }

        /**
         * Sets unestimated.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder unestimated(final @Nullable Boolean value) {
            this.unestimated = value;
            return this;
        }

        /**
         * Sets title.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder title(final @Nullable String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets size.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder size(final @Nullable String value) {
            this.size = value;
            return this;
        }

        /**
         * Sets priority.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder priority(final @Nullable String value) {
            this.priority = value;
            return this;
        }

        /**
         * Sets link.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder link(final @Nullable String value) {
            this.link = value;
            return this;
        }

        /**
         * Sets parent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder parent(final @Nullable String value) {
            this.parent = value;
            return this;
        }

        /**
         * Sets step.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder step(final @Nullable String value) {
            this.step = value;
            return this;
        }

        /**
         * Sets order.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder order(final long value) {
            this.order = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final PlanReason value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets startsNow.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder startsNow(final @Nullable Boolean value) {
            this.startsNow = value;
            return this;
        }

        /**
         * Sets start.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder start(final @Nullable String value) {
            this.start = value;
            return this;
        }

        /**
         * Sets end.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder end(final @Nullable String value) {
            this.end = value;
            return this;
        }

        /**
         * Sets tasks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tasks(final @Nullable List<PlanPlacementTask> value) {
            this.tasks = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanPlacement build() {
            return new PlanPlacement(
                    Objects.requireNonNull(this.group, "group"),
                    Objects.requireNonNull(this.issue, "issue"),
                    this.shortName,
                    Objects.requireNonNull(this.lane, "lane"),
                    this.subLane,
                    this.repository,
                    Objects.requireNonNull(this.kind, "kind"),
                    this.needs,
                    this.critical,
                    this.unestimated,
                    this.title,
                    this.size,
                    this.priority,
                    this.link,
                    this.parent,
                    this.step,
                    Objects.requireNonNull(this.order, "order"),
                    Objects.requireNonNull(this.reason, "reason"),
                    this.startsNow,
                    this.start,
                    this.end,
                    this.tasks);
        }
    }
}
