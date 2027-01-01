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
 * The record PlanWorkTask.
 *
 * @param task The member task.
 * @param containerId The member containerId.
 * @param machine The machine's name as the person sees it, kept and answered back verbatim, never
 *     used as a path, a file name or a URL. Null until a report names it. Length is measured in
 *     Unicode code points, not UTF-16 code units.
 * @param repository The name of a project or a repository.
 * @param issues The member issues.
 * @param state The member state.
 * @param done The member done.
 * @param mode The member mode.
 * @param agent The member agent.
 * @param model The member model.
 * @param effort The effort the task's order said it starts with, as the person's order sent it
 *     back; null when nobody said, as for a task that started by itself, never the offered effort.
 * @param role The role the task was started with, as the project's work rules defined it then.
 * @param readLanded The Porelo task names whose forwarded work the task was started to read
 *     besides; empty for none.
 * @param since The member since.
 * @param atWork The member atWork.
 * @param ended The member ended.
 * @param place Where the run works, as the offer the task was bound to handed it to Start. Absent
 *     for a new task's own gate push, which Start takes as the default. A pull request is an
 *     address from outside, to be shown as plain text and never opened by itself.
 * @param held How many held items that wait for the owner account Porelo's newest record of this
 *     task gives, as that record was read since the planner started. Absent when it is unknown: no
 *     record of the task was read, or Porelo's record gives no count because the task's hold
 *     journal cannot be read or the record predates the count. Absent is shown as unknown, never as
 *     0; the number is shown as served and nothing is judged from it.
 * @param weaker Whether the task runs or ran with less protection than Porelo's own, as Porelo's
 *     record of it says. The planner keeps no rule of its own. Absent, it reads as true.
 * @param runtime The runtime the task's container runs or ran under, in the word of Porelo's
 *     record, one not known here too. Absent, it is not known.
 * @param lacks The protections the task does not have, in the words of Porelo's record, those not
 *     known here too. Empty, it lacks none; absent, nothing is known, which is never read as
 *     lacking none.
 */
public record PlanWorkTask(
        String task,
        String containerId,
        @Nullable String machine,
        String repository,
        List<String> issues,
        String state,
        String done,
        String mode,
        String agent,
        String model,
        @Nullable String effort,
        TaskRole role,
        List<String> readLanded,
        String since,
        boolean atWork,
        @Nullable TaskEnded ended,
        @Nullable RunPlace place,
        @Nullable Long held,
        @Nullable Boolean weaker,
        @Nullable String runtime,
        @Nullable List<String> lacks)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanWorkTask> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String containerId = members_.required("containerId", Shapes.TEXT);
                        final String machine = members_.nullable("machine", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final List<String> issues =
                                members_.required("issues", Shapes.list(Shapes.TEXT));
                        final String state = members_.required("state", Shapes.TEXT);
                        final String done = members_.required("done", Shapes.TEXT);
                        final String mode = members_.required("mode", Shapes.TEXT);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String model = members_.required("model", Shapes.TEXT);
                        final String effort = members_.nullable("effort", Shapes.TEXT);
                        final TaskRole role = members_.required("role", TaskRole.SHAPE);
                        final List<String> readLanded =
                                members_.required("readLanded", Shapes.list(Shapes.TEXT));
                        final String since = members_.required("since", Shapes.TEXT);
                        final Boolean atWork = members_.required("atWork", Shapes.TRUTH);
                        final TaskEnded ended = members_.nullable("ended", TaskEnded.SHAPE);
                        final RunPlace place = members_.optional("place", RunPlace.SHAPE);
                        final Long held = members_.optional("held", Shapes.WHOLE);
                        final Boolean weaker = members_.optional("weaker", Shapes.TRUTH);
                        final String runtime = members_.optional("runtime", Shapes.TEXT);
                        final List<String> lacks =
                                members_.optional("lacks", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || task == null
                                || containerId == null
                                || repository == null
                                || issues == null
                                || state == null
                                || done == null
                                || mode == null
                                || agent == null
                                || model == null
                                || role == null
                                || readLanded == null
                                || since == null
                                || atWork == null) {
                            return null;
                        }
                        return new PlanWorkTask(
                                task,
                                containerId,
                                machine,
                                repository,
                                issues,
                                state,
                                done,
                                mode,
                                agent,
                                model,
                                effort,
                                role,
                                readLanded,
                                since,
                                atWork,
                                ended,
                                place,
                                held,
                                weaker,
                                runtime,
                                lacks);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanWorkTask {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(containerId, "containerId");
        Objects.requireNonNull(repository, "repository");
        issues = List.copyOf(issues);
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(done, "done");
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(role, "role");
        readLanded = List.copyOf(readLanded);
        Objects.requireNonNull(since, "since");
        lacks = lacks == null ? null : List.copyOf(lacks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanWorkTask> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("containerId", this.containerId);
        document.put("machine", this.machine);
        document.put("repository", this.repository);
        document.put("issues", this.issues);
        document.put("state", this.state);
        document.put("done", this.done);
        document.put("mode", this.mode);
        document.put("agent", this.agent);
        document.put("model", this.model);
        document.put("effort", this.effort);
        document.put("role", this.role.toDocument());
        document.put("readLanded", this.readLanded);
        document.put("since", this.since);
        document.put("atWork", this.atWork);
        document.put("ended", this.ended == null ? null : this.ended.toDocument());
        if (this.place != null) {
            document.put("place", this.place.toDocument());
        }
        if (this.held != null) {
            document.put("held", this.held);
        }
        if (this.weaker != null) {
            document.put("weaker", this.weaker);
        }
        if (this.runtime != null) {
            document.put("runtime", this.runtime);
        }
        if (this.lacks != null) {
            document.put("lacks", this.lacks);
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
                .task(this.task)
                .containerId(this.containerId)
                .machine(this.machine)
                .repository(this.repository)
                .issues(this.issues)
                .state(this.state)
                .done(this.done)
                .mode(this.mode)
                .agent(this.agent)
                .model(this.model)
                .effort(this.effort)
                .role(this.role)
                .readLanded(this.readLanded)
                .since(this.since)
                .atWork(this.atWork)
                .ended(this.ended)
                .place(this.place)
                .held(this.held)
                .weaker(this.weaker)
                .runtime(this.runtime)
                .lacks(this.lacks);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanWorkTask[task, containerId, machine, repository, issues, state, done, mode,"
                   + " agent, model, effort, role, readLanded, since, atWork, ended, place, held,"
                   + " weaker, runtime, lacks]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String containerId;
        private @Nullable String machine;
        private @Nullable String repository;
        private @Nullable List<String> issues;
        private @Nullable String state;
        private @Nullable String done;
        private @Nullable String mode;
        private @Nullable String agent;
        private @Nullable String model;
        private @Nullable String effort;
        private @Nullable TaskRole role;
        private @Nullable List<String> readLanded;
        private @Nullable String since;
        private @Nullable Boolean atWork;
        private @Nullable TaskEnded ended;
        private @Nullable RunPlace place;
        private @Nullable Long held;
        private @Nullable Boolean weaker;
        private @Nullable String runtime;
        private @Nullable List<String> lacks;

        private Builder() {}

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
         * Sets containerId.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder containerId(final String value) {
            this.containerId = value;
            return this;
        }

        /**
         * Sets machine.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder machine(final @Nullable String value) {
            this.machine = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<String> value) {
            this.issues = value;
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
         * Sets done.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder done(final String value) {
            this.done = value;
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
         * Sets model.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder model(final String value) {
            this.model = value;
            return this;
        }

        /**
         * Sets effort.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder effort(final @Nullable String value) {
            this.effort = value;
            return this;
        }

        /**
         * Sets role.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder role(final TaskRole value) {
            this.role = value;
            return this;
        }

        /**
         * Sets readLanded.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readLanded(final List<String> value) {
            this.readLanded = value;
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
         * Sets ended.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ended(final @Nullable TaskEnded value) {
            this.ended = value;
            return this;
        }

        /**
         * Sets place.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder place(final @Nullable RunPlace value) {
            this.place = value;
            return this;
        }

        /**
         * Sets held.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder held(final @Nullable Long value) {
            this.held = value;
            return this;
        }

        /**
         * Sets weaker.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder weaker(final @Nullable Boolean value) {
            this.weaker = value;
            return this;
        }

        /**
         * Sets runtime.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder runtime(final @Nullable String value) {
            this.runtime = value;
            return this;
        }

        /**
         * Sets lacks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lacks(final @Nullable List<String> value) {
            this.lacks = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanWorkTask build() {
            return new PlanWorkTask(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.containerId, "containerId"),
                    this.machine,
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.done, "done"),
                    Objects.requireNonNull(this.mode, "mode"),
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.model, "model"),
                    this.effort,
                    Objects.requireNonNull(this.role, "role"),
                    Objects.requireNonNull(this.readLanded, "readLanded"),
                    Objects.requireNonNull(this.since, "since"),
                    Objects.requireNonNull(this.atWork, "atWork"),
                    this.ended,
                    this.place,
                    this.held,
                    this.weaker,
                    this.runtime,
                    this.lacks);
        }
    }
}
