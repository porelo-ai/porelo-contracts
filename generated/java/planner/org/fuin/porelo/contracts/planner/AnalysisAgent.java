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
 * One agent of an analysis.
 *
 * @param name The member name.
 * @param kind LANE, the agent of the repositories one owner works; REVIEWER, a whole-set reviewer.
 * @param repositories The member repositories.
 * @param wholeProject Whether its task reads all repositories of the project, read only.
 * @param role The member role.
 * @param model The member model.
 * @param task An agent's Porelo task, absent before its start: its machine, its project on Porelo
 *     and its name, which together open its terminal.
 * @param live WAITING before its start; RUNNING while it works or answers another agent, also with
 *     a result to the current revision that is not finished; ASKING while it waits for the person;
 *     RESULT_GIVEN with a finished result to the current revision, one that analyzes every issue it
 *     was to and leaves no question open; REVISING with its newest result to an older revision;
 *     ENDED once its task was stopped by a bound, by the acceptance or by the end of the analysis,
 *     and before that once its task ended without a finished result to the current revision. An
 *     agent whose task ends by itself after its finished result stays RESULT_GIVEN.
 * @param results How many results of it were read.
 * @param resultRevision The revision its newest result is to, 0 before its first.
 * @param refused The faults of its newest result where that was refused, which its task was told;
 *     else empty.
 * @param found What Porelo's latest take of its result file found where it found no usable file;
 *     absent else.
 */
public record AnalysisAgent(
        String name,
        String kind,
        List<String> repositories,
        boolean wholeProject,
        String role,
        String model,
        @Nullable AnalysisTask task,
        String live,
        long results,
        long resultRevision,
        List<String> refused,
        @Nullable String found)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisAgent> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final List<String> repositories =
                                members_.required("repositories", Shapes.list(Shapes.TEXT));
                        final Boolean wholeProject =
                                members_.required("wholeProject", Shapes.TRUTH);
                        final String role = members_.required("role", Shapes.TEXT);
                        final String model = members_.required("model", Shapes.TEXT);
                        final AnalysisTask task = members_.optional("task", AnalysisTask.SHAPE);
                        final String live = members_.required("live", Shapes.TEXT);
                        final Long results = members_.required("results", Shapes.WHOLE);
                        final Long resultRevision =
                                members_.required("resultRevision", Shapes.WHOLE);
                        final List<String> refused =
                                members_.required("refused", Shapes.list(Shapes.TEXT));
                        final String found = members_.optional("found", Shapes.TEXT);
                        if (!members_.sound()
                                || name == null
                                || kind == null
                                || repositories == null
                                || wholeProject == null
                                || role == null
                                || model == null
                                || live == null
                                || results == null
                                || resultRevision == null
                                || refused == null) {
                            return null;
                        }
                        return new AnalysisAgent(
                                name,
                                kind,
                                repositories,
                                wholeProject,
                                role,
                                model,
                                task,
                                live,
                                results,
                                resultRevision,
                                refused,
                                found);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisAgent {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(kind, "kind");
        repositories = List.copyOf(repositories);
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(live, "live");
        refused = List.copyOf(refused);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisAgent> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("kind", this.kind);
        document.put("repositories", this.repositories);
        document.put("wholeProject", this.wholeProject);
        document.put("role", this.role);
        document.put("model", this.model);
        if (this.task != null) {
            document.put("task", this.task.toDocument());
        }
        document.put("live", this.live);
        document.put("results", this.results);
        document.put("resultRevision", this.resultRevision);
        document.put("refused", this.refused);
        if (this.found != null) {
            document.put("found", this.found);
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
                .name(this.name)
                .kind(this.kind)
                .repositories(this.repositories)
                .wholeProject(this.wholeProject)
                .role(this.role)
                .model(this.model)
                .task(this.task)
                .live(this.live)
                .results(this.results)
                .resultRevision(this.resultRevision)
                .refused(this.refused)
                .found(this.found);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisAgent[name, kind, repositories, wholeProject, role, model, task, live,"
                   + " results, resultRevision, refused, found]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** LANE. */
        public static final String LANE = "LANE";

        /** REVIEWER. */
        public static final String REVIEWER = "REVIEWER";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code live} has today; a reader passes over one it does not know. */
    public static final class LiveWords {
        /** WAITING. */
        public static final String WAITING = "WAITING";

        /** RUNNING. */
        public static final String RUNNING = "RUNNING";

        /** ASKING. */
        public static final String ASKING = "ASKING";

        /** RESULT_GIVEN. */
        public static final String RESULT_GIVEN = "RESULT_GIVEN";

        /** REVISING. */
        public static final String REVISING = "REVISING";

        /** ENDED. */
        public static final String ENDED = "ENDED";

        private LiveWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code found} has today; a reader passes over one it does not know. */
    public static final class FoundWords {
        /** missing. */
        public static final String MISSING = "missing";

        /** too-large. */
        public static final String TOO_LARGE = "too-large";

        /** unreadable. */
        public static final String UNREADABLE = "unreadable";

        private FoundWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String kind;
        private @Nullable List<String> repositories;
        private @Nullable Boolean wholeProject;
        private @Nullable String role;
        private @Nullable String model;
        private @Nullable AnalysisTask task;
        private @Nullable String live;
        private @Nullable Long results;
        private @Nullable Long resultRevision;
        private @Nullable List<String> refused;
        private @Nullable String found;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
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
         * Sets repositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repositories(final List<String> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Sets wholeProject.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder wholeProject(final boolean value) {
            this.wholeProject = value;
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
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable AnalysisTask value) {
            this.task = value;
            return this;
        }

        /**
         * Sets live.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder live(final String value) {
            this.live = value;
            return this;
        }

        /**
         * Sets results.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder results(final long value) {
            this.results = value;
            return this;
        }

        /**
         * Sets resultRevision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder resultRevision(final long value) {
            this.resultRevision = value;
            return this;
        }

        /**
         * Sets refused.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder refused(final List<String> value) {
            this.refused = value;
            return this;
        }

        /**
         * Sets found.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder found(final @Nullable String value) {
            this.found = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisAgent build() {
            return new AnalysisAgent(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.repositories, "repositories"),
                    Objects.requireNonNull(this.wholeProject, "wholeProject"),
                    Objects.requireNonNull(this.role, "role"),
                    Objects.requireNonNull(this.model, "model"),
                    this.task,
                    Objects.requireNonNull(this.live, "live"),
                    Objects.requireNonNull(this.results, "results"),
                    Objects.requireNonNull(this.resultRevision, "resultRevision"),
                    Objects.requireNonNull(this.refused, "refused"),
                    this.found);
        }
    }
}
