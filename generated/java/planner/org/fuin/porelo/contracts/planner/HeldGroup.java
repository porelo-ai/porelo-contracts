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
 * One group of a run's work the plan holds back: it is offered by itself once the plan places it to
 * start, with the settings the person chose. An offer whose Start is in flight is never held back,
 * and a started task is never stopped by a placement.
 *
 * @param group The plan's name of the group; the repository for an offer of no group, a reading, a
 *     rework or one the person pressed for, that its plan's usage bound holds back, and for every
 *     offer of a plan that cannot be read now.
 * @param lane The lane the group runs in; empty where the plan places no group of it.
 * @param task One task for Porelo's Start. The members `readOnly`, `allRepositories`, `noGate`,
 *     `place`, `rights`, `readLanded` and `projectServices` are named as Start takes them and are
 *     handed to it as given: the window derives none of them and adds none. The order has no other
 *     member for Start's parts but Start's `toolGrants`, which the planner hands on by itself, from
 *     the role's tools in the work rules, for the person's assistant as startAssistant says, or as
 *     an empty list, and names here nowhere; and none for `credentials`, `clearance` or `upstream`,
 *     which the planner never hands on. No member names the kind of the workspace: `readOnly` is
 *     one repository read only, `allRepositories`, which stands without `readOnly`, is every
 *     repository of the project read only, `noGate` is no workspace, a `place` at another task's
 *     push or pull request is that task's work, and anything else is the task's own work.
 *     repository and role are present for work and absent for the person's assistant; repositoryKey
 *     goes with repository and is also absent where project.yml names no such repository; result is
 *     present only for a task whose role hands back a result, and given only for it.
 * @param reason Why the group waits, by its placement's code, such as LANE_BUSY (another group, or
 *     a task Porelo's restart took and that may come back, works in its lane), PLAN_USAGE_REACHED
 *     (a usage bound of its plan is reached, which keeps a reading, a rework and an offer the
 *     person pressed for too) or NOT_PLACED (the plan does not place it yet, or cannot be read now,
 *     which keeps every offer of it); a code not known is shown by its text. Absent where the plan
 *     places the group to start and only the plan's own reasons (`planHeld`) keep it.
 * @param reasonText The reason in words, present with `reason`.
 */
public record HeldGroup(
        String group,
        String lane,
        PlanningStartTask task,
        @Nullable String reason,
        @Nullable String reasonText)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldGroup> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String group = members_.required("group", Shapes.TEXT);
                        final String lane = members_.required("lane", Shapes.TEXT);
                        final PlanningStartTask task =
                                members_.required("task", PlanningStartTask.SHAPE);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final String reasonText = members_.optional("reasonText", Shapes.TEXT);
                        if (!members_.sound() || group == null || lane == null || task == null) {
                            return null;
                        }
                        return new HeldGroup(group, lane, task, reason, reasonText);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldGroup {
        Objects.requireNonNull(group, "group");
        Objects.requireNonNull(lane, "lane");
        Objects.requireNonNull(task, "task");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldGroup> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("group", this.group);
        document.put("lane", this.lane);
        document.put("task", this.task.toDocument());
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.reasonText != null) {
            document.put("reasonText", this.reasonText);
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
                .lane(this.lane)
                .task(this.task)
                .reason(this.reason)
                .reasonText(this.reasonText);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldGroup[group, lane, task, reason, reasonText]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String group;
        private @Nullable String lane;
        private @Nullable PlanningStartTask task;
        private @Nullable String reason;
        private @Nullable String reasonText;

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
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final PlanningStartTask value) {
            this.task = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets reasonText.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reasonText(final @Nullable String value) {
            this.reasonText = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldGroup build() {
            return new HeldGroup(
                    Objects.requireNonNull(this.group, "group"),
                    Objects.requireNonNull(this.lane, "lane"),
                    Objects.requireNonNull(this.task, "task"),
                    this.reason,
                    this.reasonText);
        }
    }
}
