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
 * The recorded offer of the person's assistant and what became of its start, as for a story's work.
 *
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
 * @param start What became of the start of one offer. `key` is the callerKey the planner gave
 *     Start, always the offer's id, by which the task is found again in Porelo's task list and
 *     records. The task is named by its container and its machine, which together open its
 *     terminal.
 */
public record AssistantStarted(PlanningStartTask task, StartedTask start) implements WireRecord {

    /** How it is read. */
    public static final Shape<AssistantStarted> SHAPE =
            Shapes.object(
                    members_ -> {
                        final PlanningStartTask task =
                                members_.required("task", PlanningStartTask.SHAPE);
                        final StartedTask start = members_.required("start", StartedTask.SHAPE);
                        if (!members_.sound() || task == null || start == null) {
                            return null;
                        }
                        return new AssistantStarted(task, start);
                    });

    /** Refuses a missing member and copies the lists. */
    public AssistantStarted {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(start, "start");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AssistantStarted> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task.toDocument());
        document.put("start", this.start.toDocument());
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
        return new Builder().task(this.task).start(this.start);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AssistantStarted[task, start]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable PlanningStartTask task;
        private @Nullable StartedTask start;

        private Builder() {}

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
         * Sets start.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder start(final StartedTask value) {
            this.start = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AssistantStarted build() {
            return new AssistantStarted(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.start, "start"));
        }
    }
}
