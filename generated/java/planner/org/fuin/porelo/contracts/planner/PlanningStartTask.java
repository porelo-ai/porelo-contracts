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
 * One task for Porelo's Start. The members `readOnly`, `allRepositories`, `noGate`, `place`,
 * `rights`, `readLanded` and `projectServices` are named as Start takes them and are handed to it
 * as given: the window derives none of them and adds none. The order has no other member for
 * Start's parts but Start's `toolGrants`, which the planner hands on by itself, from the role's
 * tools in the work rules, for the person's assistant as startAssistant says, or as an empty list,
 * and names here nowhere; and none for `credentials`, `clearance` or `upstream`, which the planner
 * never hands on. No member names the kind of the workspace: `readOnly` is one repository read
 * only, `allRepositories`, which stands without `readOnly`, is every repository of the project read
 * only, `noGate` is no workspace, a `place` at another task's push or pull request is that task's
 * work, and anything else is the task's own work. repository and role are present for work and
 * absent for the person's assistant; repositoryKey goes with repository and is also absent where
 * project.yml names no such repository; result is present only for a task whose role hands back a
 * result, and given only for it.
 *
 * @param offer The member offer.
 * @param repository The repository's name at the forge, as the board and its issues name it.
 * @param repositoryKey The key project.yml gives `repository`, the project's name for the project's
 *     own: the name Porelo knows it by, for everything the window asks Porelo about this start.
 *     Present whenever `repository` is, except where project.yml names no such repository; the
 *     window then asks Porelo nothing about this start and never takes `repository` in its place.
 * @param issues The member issues.
 * @param kind work for a task a work rule offers, which names its role; assistant for the person's
 *     assistant, which names none.
 * @param role The role bound to the offer, as the project's work rules define it, for the person to
 *     read; Start is handed no role. Present for work, absent for the person's assistant.
 * @param task The name of the existing Porelo task Start is to run again, handed to Start as its
 *     task as given: present exactly for an author sent back to its own work, at its task's gate
 *     push or at its task's own pull request, and absent for every new task. Never present where
 *     the place is another task's work.
 * @param ownTask Present only as true: Start is asked under a task name of the window's own
 *     choosing, one no task of the project holds, never the repository's own task. Set for a task
 *     that reads another task's work and for the building work of an issue the run's Start held
 *     back; absent for every other. Never present together with `task`.
 * @param opensTerminal Present only as true, on at most one task of an answer: the first task with
 *     mode AGENT whose role pushes work, or the person's assistant. The window opens its terminal
 *     on that task; when none qualifies, none is marked.
 * @param agent The member agent.
 * @param model The member model.
 * @param effort The effort Start is handed: the one the person's order sent back for a task started
 *     by hand, the rule's for the issues' risk for one that starts by itself; absent for none.
 * @param chosenBy Where the rule's choice of agent, model and effort came from; absent when not
 *     known.
 * @param mode The member mode.
 * @param prompt The complete starting prompt, at most 65536 UTF-8 bytes.
 * @param result The plain name of the file the task hands back, without a directory: readiness.json
 *     for a readiness check, the one stage that hands back its result; a story's analysis and
 *     estimate are analyses.
 * @param given The files the task is given to read, read only, in the order of its issues: each
 *     issue's text as the store holds it now, newer than any copy in the task's checkout. Absent or
 *     empty for work that pushes. At most 16 files, each text at most 65536 UTF-8 bytes, all
 *     together at most 1048576.
 * @param screenGiven Start's `screenGiven`, always named and never left to Porelo's default:
 *     whether the message filter screens each file of `given` before the task is made. The planner
 *     always sets it, with files or without, so a file the filter withholds stops the start.
 * @param readOnly Start's `readOnly`, present only as true, for a task that only reads one
 *     repository; never beside `allRepositories`, which Start refuses.
 * @param allRepositories Start's `allRepositories`, present only as true and without `readOnly`,
 *     for a task that reads every repository of the project.
 * @param noGate Start's `noGate`, present only as true, for a task without a workspace.
 * @param rights Start's `rights`, always named and never left to Porelo's default: the actions and
 *     judgments of the task's role in one list. An empty list is a task holding no right.
 * @param readLanded Start's `readLanded`, always named: the Porelo task names whose forwarded work
 *     the task also reads, so Porelo's gate gives it their branches read only; empty for none.
 * @param projectServices Start's `projectServices`, always named: whether the task has the
 *     project's services; always false for a task at another task's work.
 * @param parameters The values Start is handed for the parameters its project file declares, each
 *     name with a list of values, a one-value parameter a list of one; present only on a planned
 *     stage's task of a project a tracker keeps, never on that of the person's assistant, and
 *     absent, never null, otherwise.
 * @param place Where the run works, handed to Start as its `place` unchanged; absent only for a new
 *     task's own gate push, which Start takes as the default. A task at another task's work always
 *     names its place, the one push or pull request it reads, which alone tells Start whose work it
 *     is. The gate push of a task sent back to its own work is that task's own, and the order's
 *     `task` names it.
 */
public record PlanningStartTask(
        String offer,
        @Nullable String repository,
        @Nullable String repositoryKey,
        List<String> issues,
        String kind,
        @Nullable TaskRole role,
        @Nullable String task,
        @Nullable Boolean ownTask,
        @Nullable Boolean opensTerminal,
        String agent,
        String model,
        @Nullable String effort,
        @Nullable String chosenBy,
        String mode,
        String prompt,
        @Nullable String result,
        @Nullable List<GivenFile> given,
        boolean screenGiven,
        @Nullable Boolean readOnly,
        @Nullable Boolean allRepositories,
        @Nullable Boolean noGate,
        List<String> rights,
        List<String> readLanded,
        boolean projectServices,
        @Nullable PlanningStartParameters parameters,
        @Nullable RunPlace place)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanningStartTask> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String offer = members_.required("offer", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String repositoryKey =
                                members_.optional("repositoryKey", Shapes.TEXT);
                        final List<String> issues =
                                members_.required("issues", Shapes.list(Shapes.TEXT));
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final TaskRole role = members_.optional("role", TaskRole.SHAPE);
                        final String task = members_.optional("task", Shapes.TEXT);
                        final Boolean ownTask = members_.optional("ownTask", Shapes.TRUTH);
                        final Boolean opensTerminal =
                                members_.optional("opensTerminal", Shapes.TRUTH);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String model = members_.required("model", Shapes.TEXT);
                        final String effort = members_.optional("effort", Shapes.TEXT);
                        final String chosenBy = members_.optional("chosenBy", Shapes.TEXT);
                        final String mode = members_.required("mode", Shapes.TEXT);
                        final String prompt = members_.required("prompt", Shapes.TEXT);
                        final String result = members_.optional("result", Shapes.TEXT);
                        final List<GivenFile> given =
                                members_.optional("given", Shapes.list(GivenFile.SHAPE));
                        final Boolean screenGiven = members_.required("screenGiven", Shapes.TRUTH);
                        final Boolean readOnly = members_.optional("readOnly", Shapes.TRUTH);
                        final Boolean allRepositories =
                                members_.optional("allRepositories", Shapes.TRUTH);
                        final Boolean noGate = members_.optional("noGate", Shapes.TRUTH);
                        final List<String> rights =
                                members_.required("rights", Shapes.list(Shapes.TEXT));
                        final List<String> readLanded =
                                members_.required("readLanded", Shapes.list(Shapes.TEXT));
                        final Boolean projectServices =
                                members_.required("projectServices", Shapes.TRUTH);
                        final PlanningStartParameters parameters =
                                members_.optional("parameters", PlanningStartParameters.SHAPE);
                        final RunPlace place = members_.optional("place", RunPlace.SHAPE);
                        if (!members_.sound()
                                || offer == null
                                || issues == null
                                || kind == null
                                || agent == null
                                || model == null
                                || mode == null
                                || prompt == null
                                || screenGiven == null
                                || rights == null
                                || readLanded == null
                                || projectServices == null) {
                            return null;
                        }
                        return new PlanningStartTask(
                                offer,
                                repository,
                                repositoryKey,
                                issues,
                                kind,
                                role,
                                task,
                                ownTask,
                                opensTerminal,
                                agent,
                                model,
                                effort,
                                chosenBy,
                                mode,
                                prompt,
                                result,
                                given,
                                screenGiven,
                                readOnly,
                                allRepositories,
                                noGate,
                                rights,
                                readLanded,
                                projectServices,
                                parameters,
                                place);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanningStartTask {
        Objects.requireNonNull(offer, "offer");
        issues = List.copyOf(issues);
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(prompt, "prompt");
        given = given == null ? null : List.copyOf(given);
        rights = List.copyOf(rights);
        readLanded = List.copyOf(readLanded);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanningStartTask> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("offer", this.offer);
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        if (this.repositoryKey != null) {
            document.put("repositoryKey", this.repositoryKey);
        }
        document.put("issues", this.issues);
        document.put("kind", this.kind);
        if (this.role != null) {
            document.put("role", this.role.toDocument());
        }
        if (this.task != null) {
            document.put("task", this.task);
        }
        if (this.ownTask != null) {
            document.put("ownTask", this.ownTask);
        }
        if (this.opensTerminal != null) {
            document.put("opensTerminal", this.opensTerminal);
        }
        document.put("agent", this.agent);
        document.put("model", this.model);
        if (this.effort != null) {
            document.put("effort", this.effort);
        }
        if (this.chosenBy != null) {
            document.put("chosenBy", this.chosenBy);
        }
        document.put("mode", this.mode);
        document.put("prompt", this.prompt);
        if (this.result != null) {
            document.put("result", this.result);
        }
        if (this.given != null) {
            document.put("given", Shapes.each(this.given, each1 -> each1.toDocument()));
        }
        document.put("screenGiven", this.screenGiven);
        if (this.readOnly != null) {
            document.put("readOnly", this.readOnly);
        }
        if (this.allRepositories != null) {
            document.put("allRepositories", this.allRepositories);
        }
        if (this.noGate != null) {
            document.put("noGate", this.noGate);
        }
        document.put("rights", this.rights);
        document.put("readLanded", this.readLanded);
        document.put("projectServices", this.projectServices);
        if (this.parameters != null) {
            document.put("parameters", this.parameters.toDocument());
        }
        if (this.place != null) {
            document.put("place", this.place.toDocument());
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
                .offer(this.offer)
                .repository(this.repository)
                .repositoryKey(this.repositoryKey)
                .issues(this.issues)
                .kind(this.kind)
                .role(this.role)
                .task(this.task)
                .ownTask(this.ownTask)
                .opensTerminal(this.opensTerminal)
                .agent(this.agent)
                .model(this.model)
                .effort(this.effort)
                .chosenBy(this.chosenBy)
                .mode(this.mode)
                .prompt(this.prompt)
                .result(this.result)
                .given(this.given)
                .screenGiven(this.screenGiven)
                .readOnly(this.readOnly)
                .allRepositories(this.allRepositories)
                .noGate(this.noGate)
                .rights(this.rights)
                .readLanded(this.readLanded)
                .projectServices(this.projectServices)
                .parameters(this.parameters)
                .place(this.place);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanningStartTask[offer, repository, repositoryKey, issues, kind, role, task,"
                   + " ownTask, opensTerminal, agent, model, effort, chosenBy, mode, prompt,"
                   + " result, given, screenGiven, readOnly, allRepositories, noGate, rights,"
                   + " readLanded, projectServices, parameters, place]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** work. */
        public static final String WORK = "work";

        /** assistant. */
        public static final String ASSISTANT = "assistant";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String offer;
        private @Nullable String repository;
        private @Nullable String repositoryKey;
        private @Nullable List<String> issues;
        private @Nullable String kind;
        private @Nullable TaskRole role;
        private @Nullable String task;
        private @Nullable Boolean ownTask;
        private @Nullable Boolean opensTerminal;
        private @Nullable String agent;
        private @Nullable String model;
        private @Nullable String effort;
        private @Nullable String chosenBy;
        private @Nullable String mode;
        private @Nullable String prompt;
        private @Nullable String result;
        private @Nullable List<GivenFile> given;
        private @Nullable Boolean screenGiven;
        private @Nullable Boolean readOnly;
        private @Nullable Boolean allRepositories;
        private @Nullable Boolean noGate;
        private @Nullable List<String> rights;
        private @Nullable List<String> readLanded;
        private @Nullable Boolean projectServices;
        private @Nullable PlanningStartParameters parameters;
        private @Nullable RunPlace place;

        private Builder() {}

        /**
         * Sets offer.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder offer(final String value) {
            this.offer = value;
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
         * Sets repositoryKey.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repositoryKey(final @Nullable String value) {
            this.repositoryKey = value;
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
         * Sets role.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder role(final @Nullable TaskRole value) {
            this.role = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets ownTask.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ownTask(final @Nullable Boolean value) {
            this.ownTask = value;
            return this;
        }

        /**
         * Sets opensTerminal.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder opensTerminal(final @Nullable Boolean value) {
            this.opensTerminal = value;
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
         * Sets chosenBy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder chosenBy(final @Nullable String value) {
            this.chosenBy = value;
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
         * Sets prompt.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder prompt(final String value) {
            this.prompt = value;
            return this;
        }

        /**
         * Sets result.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder result(final @Nullable String value) {
            this.result = value;
            return this;
        }

        /**
         * Sets given.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder given(final @Nullable List<GivenFile> value) {
            this.given = value;
            return this;
        }

        /**
         * Sets screenGiven.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder screenGiven(final boolean value) {
            this.screenGiven = value;
            return this;
        }

        /**
         * Sets readOnly.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder readOnly(final @Nullable Boolean value) {
            this.readOnly = value;
            return this;
        }

        /**
         * Sets allRepositories.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder allRepositories(final @Nullable Boolean value) {
            this.allRepositories = value;
            return this;
        }

        /**
         * Sets noGate.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder noGate(final @Nullable Boolean value) {
            this.noGate = value;
            return this;
        }

        /**
         * Sets rights.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder rights(final List<String> value) {
            this.rights = value;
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
         * Sets projectServices.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder projectServices(final boolean value) {
            this.projectServices = value;
            return this;
        }

        /**
         * Sets parameters.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder parameters(final @Nullable PlanningStartParameters value) {
            this.parameters = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanningStartTask build() {
            return new PlanningStartTask(
                    Objects.requireNonNull(this.offer, "offer"),
                    this.repository,
                    this.repositoryKey,
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.kind, "kind"),
                    this.role,
                    this.task,
                    this.ownTask,
                    this.opensTerminal,
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.model, "model"),
                    this.effort,
                    this.chosenBy,
                    Objects.requireNonNull(this.mode, "mode"),
                    Objects.requireNonNull(this.prompt, "prompt"),
                    this.result,
                    this.given,
                    Objects.requireNonNull(this.screenGiven, "screenGiven"),
                    this.readOnly,
                    this.allRepositories,
                    this.noGate,
                    Objects.requireNonNull(this.rights, "rights"),
                    Objects.requireNonNull(this.readLanded, "readLanded"),
                    Objects.requireNonNull(this.projectServices, "projectServices"),
                    this.parameters,
                    this.place);
        }
    }
}
