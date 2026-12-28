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
        @Nullable Long threads)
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
                                threads);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProjectWorkTask {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(task, "task");
        issues = List.copyOf(issues);
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(since, "since");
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
                .threads(this.threads);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProjectWorkTask[key, task, issues, role, state, since, atWork, lastReport, place,"
                   + " threads]";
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
                    this.threads);
        }
    }
}
