package org.fuin.porelo.contracts.daemon.taskcontrol;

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
 * One start, whoever began it: a client, the planner, a task or the command line. It is here from
 * the moment its arguments are accepted; a dry run is not.
 *
 * <p>It has succeeded when its task is handed to its session or its run, whether the call of Start
 * has returned or not. It then goes, and never before its task is in tasks. One that was stopped
 * goes too. One that failed stays until a start of the same project is accepted that names the same
 * task or the same callerKey, "" never matching, at most 24 hours after it failed, and through a
 * restart of the daemon. One whose process is gone before it ended, such as a start inside a daemon
 * that was stopped, is FAILED.
 *
 * <p>Its task can be in tasks at the same time: while it is brought back, once its container
 * exists, and after a failure that kept it. container is then the task's name.
 *
 * @param id Names this start to StopStart. Opaque, and never given to another start.
 * @param project Project the task belongs to, or "" when it has none.
 * @param task Task name within the project.
 * @param display What a client shows for the task, as Task.display.
 * @param agent The agent it starts, by the name Agents reports; "" when it has none or none is
 *     settled yet.
 * @param mode SHELL, AGENT or UNATTENDED, as Task.mode.
 * @param callerKey The key Start's callerKey gave, as given; "" when the start was given none.
 * @param container The task's container, by the name every other call takes. Absent while it does
 *     not exist, also once it is removed.
 * @param startedAt When the start began, ISO-8601 in UTC.
 * @param state Where a listed start stands. - `STARTING`: It is under way. - `FAILED`: It ended
 *     without success. reason and detail say why; its task may be there all the same.
 * @param step The step it is at; for FAILED the one that failed, with its cause. Absent where the
 *     first had not begun.
 * @param done How many of the repositories are fetched, and of how many. Both only while
 *     repositories are fetched.
 * @param of The member of.
 * @param progress How much of the start is done, from 0 to 1. It never goes back, and it moves only
 *     when something is really done, never by a clock.
 * @param secondsLeft How many seconds are probably left, by the earlier starts on this machine.
 *     Absent where none was measured, and for FAILED.
 * @param reason Always with FAILED, else absent: why, the word StartAnswer.reason has;
 *     "start_failed" where the start had none.
 * @param detail Always with FAILED, else absent: the lines that say why, for a person.
 * @param refusal With FAILED, where the start was refused with a named error; absent where it was
 *     not, as from the command line.
 */
public record RunningStart(
        String id,
        String project,
        String task,
        String display,
        String agent,
        String mode,
        String callerKey,
        @Nullable String container,
        String startedAt,
        String state,
        @Nullable StartStep step,
        @Nullable Long done,
        @Nullable Long of,
        double progress,
        @Nullable Long secondsLeft,
        @Nullable String reason,
        @Nullable List<String> detail,
        @Nullable StartRefusal refusal)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RunningStart> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String task = members_.required("task", Shapes.TEXT);
                        final String display = members_.required("display", Shapes.TEXT);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String mode = members_.required("mode", Shapes.TEXT);
                        final String callerKey = members_.required("callerKey", Shapes.TEXT);
                        final String container = members_.optional("container", Shapes.TEXT);
                        final String startedAt = members_.required("startedAt", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final StartStep step = members_.optional("step", StartStep.SHAPE);
                        final Long done = members_.optional("done", Shapes.WHOLE);
                        final Long of = members_.optional("of", Shapes.WHOLE);
                        final Double progress = members_.required("progress", Shapes.NUMBER);
                        final Long secondsLeft = members_.optional("secondsLeft", Shapes.WHOLE);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final List<String> detail =
                                members_.optional("detail", Shapes.list(Shapes.TEXT));
                        final StartRefusal refusal =
                                members_.optional("refusal", StartRefusal.SHAPE);
                        if (!members_.sound()
                                || id == null
                                || project == null
                                || task == null
                                || display == null
                                || agent == null
                                || mode == null
                                || callerKey == null
                                || startedAt == null
                                || state == null
                                || progress == null) {
                            return null;
                        }
                        return new RunningStart(
                                id,
                                project,
                                task,
                                display,
                                agent,
                                mode,
                                callerKey,
                                container,
                                startedAt,
                                state,
                                step,
                                done,
                                of,
                                progress,
                                secondsLeft,
                                reason,
                                detail,
                                refusal);
                    });

    /** Refuses a missing member and copies the lists. */
    public RunningStart {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(display, "display");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(callerKey, "callerKey");
        Objects.requireNonNull(startedAt, "startedAt");
        Objects.requireNonNull(state, "state");
        detail = detail == null ? null : List.copyOf(detail);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RunningStart> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("project", this.project);
        document.put("task", this.task);
        document.put("display", this.display);
        document.put("agent", this.agent);
        document.put("mode", this.mode);
        document.put("callerKey", this.callerKey);
        if (this.container != null) {
            document.put("container", this.container);
        }
        document.put("startedAt", this.startedAt);
        document.put("state", this.state);
        if (this.step != null) {
            document.put("step", this.step.toDocument());
        }
        if (this.done != null) {
            document.put("done", this.done);
        }
        if (this.of != null) {
            document.put("of", this.of);
        }
        document.put("progress", this.progress);
        if (this.secondsLeft != null) {
            document.put("secondsLeft", this.secondsLeft);
        }
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.detail != null) {
            document.put("detail", this.detail);
        }
        if (this.refusal != null) {
            document.put("refusal", this.refusal.toDocument());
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
                .id(this.id)
                .project(this.project)
                .task(this.task)
                .display(this.display)
                .agent(this.agent)
                .mode(this.mode)
                .callerKey(this.callerKey)
                .container(this.container)
                .startedAt(this.startedAt)
                .state(this.state)
                .step(this.step)
                .done(this.done)
                .of(this.of)
                .progress(this.progress)
                .secondsLeft(this.secondsLeft)
                .reason(this.reason)
                .detail(this.detail)
                .refusal(this.refusal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RunningStart[id, project, task, display, agent, mode, callerKey, container,"
                   + " startedAt, state, step, done, of, progress, secondsLeft, reason, detail,"
                   + " refusal]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String project;
        private @Nullable String task;
        private @Nullable String display;
        private @Nullable String agent;
        private @Nullable String mode;
        private @Nullable String callerKey;
        private @Nullable String container;
        private @Nullable String startedAt;
        private @Nullable String state;
        private @Nullable StartStep step;
        private @Nullable Long done;
        private @Nullable Long of;
        private @Nullable Double progress;
        private @Nullable Long secondsLeft;
        private @Nullable String reason;
        private @Nullable List<String> detail;
        private @Nullable StartRefusal refusal;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets display.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder display(final String value) {
            this.display = value;
            return this;
        }

        /**
         * Sets agent.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agent(final String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets mode.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mode(final String value) {
            this.mode = value;
            return this;
        }

        /**
         * Sets callerKey.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder callerKey(final String value) {
            this.callerKey = value;
            return this;
        }

        /**
         * Sets container.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder container(final @Nullable String value) {
            this.container = value;
            return this;
        }

        /**
         * Sets startedAt.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder startedAt(final String value) {
            this.startedAt = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets step.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder step(final @Nullable StartStep value) {
            this.step = value;
            return this;
        }

        /**
         * Sets done.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder done(final @Nullable Long value) {
            this.done = value;
            return this;
        }

        /**
         * Sets of.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder of(final @Nullable Long value) {
            this.of = value;
            return this;
        }

        /**
         * Sets progress.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder progress(final double value) {
            this.progress = value;
            return this;
        }

        /**
         * Sets secondsLeft.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder secondsLeft(final @Nullable Long value) {
            this.secondsLeft = value;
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
         * Sets detail.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder detail(final @Nullable List<String> value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets refusal.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refusal(final @Nullable StartRefusal value) {
            this.refusal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RunningStart build() {
            return new RunningStart(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.display, "display"),
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.mode, "mode"),
                    Objects.requireNonNull(this.callerKey, "callerKey"),
                    this.container,
                    Objects.requireNonNull(this.startedAt, "startedAt"),
                    Objects.requireNonNull(this.state, "state"),
                    this.step,
                    this.done,
                    this.of,
                    Objects.requireNonNull(this.progress, "progress"),
                    this.secondsLeft,
                    this.reason,
                    this.detail,
                    this.refusal);
        }
    }
}
