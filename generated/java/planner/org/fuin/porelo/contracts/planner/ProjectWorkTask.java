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
 * The record ProjectWorkTask.
 *
 * @param key The key the task's offer was started by, which Porelo records as the caller's key.
 * @param task The member task.
 * @param issues The member issues.
 * @param role The name of the role the task was started with.
 * @param state The working state the task works its issues in.
 * @param since When the task started.
 * @param atWork False for a task that ended and is named because an item of `needsYou` names one of
 *     its issues.
 * @param lastReport When the task's end was reported. Absent while it works, since the record keeps
 *     no time for a report before the end.
 * @param place Where the task works, as PlanWorkTask gives it; absent for a new task's own gate
 *     push.
 * @param threads How many held items that wait for the owner account Porelo's newest record of the
 *     task gives, as PlanWorkTask's `held` does; absent when it is unknown, never 0.
 * @param weaker Whether the task runs or ran with less protection than Porelo's own, as Porelo's
 *     record of it says. The planner keeps no rule of its own. Absent, it reads as true.
 * @param runtime The runtime the task's container runs or ran under, in the word of Porelo's
 *     record, one not known here too. Absent, it is not known.
 * @param lacks The protections the task does not have, in the words of Porelo's record, those not
 *     known here too. Empty, it lacks none; absent, nothing is known, which is never read as
 *     lacking none.
 */
public record ProjectWorkTask(
        String key,
        String task,
        List<String> issues,
        String role,
        String state,
        String since,
        boolean atWork,
        @Nullable String lastReport,
        @Nullable RunPlace place,
        @Nullable Long threads,
        @Nullable Boolean weaker,
        @Nullable String runtime,
        @Nullable List<String> lacks)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProjectWorkTask> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String task = members_.required("task", Shapes.TEXT);
                        final List<String> issues =
                                members_.required("issues", Shapes.list(Shapes.TEXT));
                        final String role = members_.required("role", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String since = members_.required("since", Shapes.TEXT);
                        final Boolean atWork = members_.required("atWork", Shapes.TRUTH);
                        final String lastReport = members_.optional("lastReport", Shapes.TEXT);
                        final RunPlace place = members_.optional("place", RunPlace.SHAPE);
                        final Long threads = members_.optional("threads", Shapes.WHOLE);
                        final Boolean weaker = members_.optional("weaker", Shapes.TRUTH);
                        final String runtime = members_.optional("runtime", Shapes.TEXT);
                        final List<String> lacks =
                                members_.optional("lacks", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || key == null
                                || task == null
                                || issues == null
                                || role == null
                                || state == null
                                || since == null
                                || atWork == null) {
                            return null;
                        }
                        return new ProjectWorkTask(
                                key,
                                task,
                                issues,
                                role,
                                state,
                                since,
                                atWork,
                                lastReport,
                                place,
                                threads,
                                weaker,
                                runtime,
                                lacks);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProjectWorkTask {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(task, "task");
        issues = List.copyOf(issues);
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(since, "since");
        lacks = lacks == null ? null : List.copyOf(lacks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProjectWorkTask> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        document.put("task", this.task);
        document.put("issues", this.issues);
        document.put("role", this.role);
        document.put("state", this.state);
        document.put("since", this.since);
        document.put("atWork", this.atWork);
        if (this.lastReport != null) {
            document.put("lastReport", this.lastReport);
        }
        if (this.place != null) {
            document.put("place", this.place.toDocument());
        }
        if (this.threads != null) {
            document.put("threads", this.threads);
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
                .key(this.key)
                .task(this.task)
                .issues(this.issues)
                .role(this.role)
                .state(this.state)
                .since(this.since)
                .atWork(this.atWork)
                .lastReport(this.lastReport)
                .place(this.place)
                .threads(this.threads)
                .weaker(this.weaker)
                .runtime(this.runtime)
                .lacks(this.lacks);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProjectWorkTask[key, task, issues, role, state, since, atWork, lastReport, place,"
                   + " threads, weaker, runtime, lacks]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable String task;
        private @Nullable List<String> issues;
        private @Nullable String role;
        private @Nullable String state;
        private @Nullable String since;
        private @Nullable Boolean atWork;
        private @Nullable String lastReport;
        private @Nullable RunPlace place;
        private @Nullable Long threads;
        private @Nullable Boolean weaker;
        private @Nullable String runtime;
        private @Nullable List<String> lacks;

        private Builder() {}

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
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
         * Sets role.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder role(final String value) {
            this.role = value;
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
         * Sets lastReport.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lastReport(final @Nullable String value) {
            this.lastReport = value;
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
         * Sets threads.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder threads(final @Nullable Long value) {
            this.threads = value;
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
        public ProjectWorkTask build() {
            return new ProjectWorkTask(
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.role, "role"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.since, "since"),
                    Objects.requireNonNull(this.atWork, "atWork"),
                    this.lastReport,
                    this.place,
                    this.threads,
                    this.weaker,
                    this.runtime,
                    this.lacks);
        }
    }
}
