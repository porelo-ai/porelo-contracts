package org.fuin.porelo.contracts.daemon.taskhistory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.AgentEnded;
import org.fuin.porelo.contracts.daemon.common.Landed;
import org.fuin.porelo.contracts.daemon.common.MadeCheckout;
import org.fuin.porelo.contracts.daemon.common.ParameterValue;
import org.fuin.porelo.contracts.daemon.common.Place;
import org.fuin.porelo.contracts.daemon.common.TaskEnded;
import org.fuin.porelo.contracts.daemon.common.TaskSource;
import org.fuin.porelo.contracts.daemon.common.ToolGrant;
import org.jspecify.annotations.Nullable;

/**
 * What one task worked on, from when to when, and with what: written when the task is made,
 * completed at each run's end, at a stop and at its removal, and kept past the removal as its usage
 * record is.
 *
 * @param task The task's container name.
 * @param name The task's own name, read from its identity: the name its branch porelo/&lt;name&gt;
 *     and a start's readLanded name it by. "" only for a record older than this field whose task's
 *     identity is gone.
 * @param project The member project.
 * @param repository The member repository.
 * @param noAgent Whether it was started without an agent, as Task.noAgent; absent in older records.
 * @param parameters The values it was started with, as Task.parameters; absent in older records.
 * @param agent The member agent.
 * @param model Absent for the agent's default; modelFrom as Task.modelFrom.
 * @param modelFrom The member modelFrom.
 * @param effort The reasoning effort, as Task.effort; absent when the start named none.
 * @param startedAt ISO-8601. endedAt and end are absent while it works. A run whose waiting process
 *     is gone, a restarted porelod's too, gets them within a minute of its end; one a restart of
 *     the machine interrupted keeps them absent.
 * @param updatedAt ISO-8601 time of the record's last write, preserved by keep and restore; absent
 *     in older records.
 * @param callerKey As Task.callerKey; absent when its start was given none.
 * @param afterRestart As Task.afterRestart and afterRestartWhy; absent for a task no restart took.
 * @param afterRestartWhy The member afterRestartWhy.
 * @param resumedAt When Go on last brought the task back after a restart of the host, ISO-8601 UTC;
 *     the record stays the same one, not ended, with its name and caller key. Absent when it was
 *     never brought back.
 * @param agentEnded As Task.agentEnded, ended and landed, kept with the record at a run's end and
 *     at the task's removal, so a reader that comes after the task left the list still reads how
 *     its run ended, what its task declared and where its work landed. Absent where the record kept
 *     none, and in older records.
 * @param ended How the work of a task ended, and why.
 * @param landed The member landed.
 * @param endedAt The member endedAt.
 * @param end done or failed for a run's exit code, else stopped or removed, whichever came first
 *     since its last run.
 * @param totals The usage record's totals, as Usage answers them: live while the task is there, as
 *     kept at its removal after.
 * @param toolCallsAsked ASKED when its agent read its runs' tool calls, CANNOT_SAY when it could
 *     not (never read as no tool having run), DID_NOT_ASK when no unattended run was read: an
 *     attended session is not measured. A run that ended after the process waiting for it is
 *     CANNOT_SAY.
 * @param toolCalls Every call of all its runs, in their order; only the first of them when
 *     toolCallsNext is present.
 * @param toolCallsNext Present when the record with all its calls would not fit one message:
 *     toolCalls holds its first calls, and RecordCalls from this position gives the rest. Absent
 *     when toolCalls is whole.
 * @param runs The unattended runs whose calls the record holds; absent in older records.
 * @param workspace As Task.workspace, rights, readLanded and projectServices, for the record's
 *     start.
 * @param rights The member rights.
 * @param toolGrants As Task.toolGrants, for the record's start; [] in older records.
 * @param readLanded The member readLanded.
 * @param projectServices The member projectServices.
 * @param place As Task.place, for the record's last run; absent in older records.
 * @param pullRequestNumber As Task.pullRequestNumber; absent in older records.
 * @param held As Task.held; absent in older records.
 * @param sources As Task.sources, built and checkoutMade; absent in older records.
 * @param built Whether a task's work counts as built. One of `pending`, `success`, `failure`.
 * @param checkoutMade A checkout Porelo made: its path on the machine, and the project and
 *     repository a start names to run there again.
 * @param runtime As Task.runtime of TaskControl, for the record's last start, kept after the task's
 *     removal. Absent, it is not known.
 * @param lacks As Task.lacks of TaskControl, for the record's last start, kept after the task's
 *     removal. Empty, it lacked none; absent, nothing is known.
 * @param weaker As Task.weaker of TaskControl, for the record's last start, kept after the task's
 *     removal. Absent, it reads as true.
 */
public record TaskRecord(
        String task,
        String name,
        String project,
        @Nullable String repository,
        @Nullable Boolean noAgent,
        @Nullable Map<String, ParameterValue> parameters,
        @Nullable String agent,
        @Nullable String model,
        String modelFrom,
        @Nullable String effort,
        String startedAt,
        @Nullable String updatedAt,
        @Nullable String callerKey,
        @Nullable String afterRestart,
        @Nullable String afterRestartWhy,
        @Nullable String resumedAt,
        @Nullable AgentEnded agentEnded,
        @Nullable TaskEnded ended,
        @Nullable List<Landed> landed,
        @Nullable String endedAt,
        @Nullable String end,
        UsageTotals totals,
        String toolCallsAsked,
        List<ToolCall> toolCalls,
        @Nullable Long toolCallsNext,
        @Nullable Long runs,
        String workspace,
        List<String> rights,
        List<ToolGrant> toolGrants,
        List<String> readLanded,
        boolean projectServices,
        @Nullable Place place,
        @Nullable Long pullRequestNumber,
        @Nullable Long held,
        @Nullable List<TaskSource> sources,
        @Nullable String built,
        @Nullable MadeCheckout checkoutMade,
        @Nullable String runtime,
        @Nullable List<String> lacks,
        boolean weaker)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskRecord> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final Boolean noAgent = members_.optional("noAgent", Shapes.TRUTH);
                        final Map<String, ParameterValue> parameters =
                                members_.optional("parameters", Shapes.map(ParameterValue.SHAPE));
                        final String agent = members_.optional("agent", Shapes.TEXT);
                        final String model = members_.optional("model", Shapes.TEXT);
                        final String modelFrom = members_.required("modelFrom", Shapes.TEXT);
                        final String effort = members_.optional("effort", Shapes.TEXT);
                        final String startedAt = members_.required("startedAt", Shapes.TEXT);
                        final String updatedAt = members_.optional("updatedAt", Shapes.TEXT);
                        final String callerKey = members_.optional("callerKey", Shapes.TEXT);
                        final String afterRestart = members_.optional("afterRestart", Shapes.TEXT);
                        final String afterRestartWhy =
                                members_.optional("afterRestartWhy", Shapes.TEXT);
                        final String resumedAt = members_.optional("resumedAt", Shapes.TEXT);
                        final AgentEnded agentEnded =
                                members_.optional("agentEnded", AgentEnded.SHAPE);
                        final TaskEnded ended = members_.optional("ended", TaskEnded.SHAPE);
                        final List<Landed> landed =
                                members_.optional("landed", Shapes.list(Landed.SHAPE));
                        final String endedAt = members_.optional("endedAt", Shapes.TEXT);
                        final String end = members_.optional("end", Shapes.TEXT);
                        final UsageTotals totals = members_.required("totals", UsageTotals.SHAPE);
                        final String toolCallsAsked =
                                members_.required("toolCallsAsked", Shapes.TEXT);
                        final List<ToolCall> toolCalls =
                                members_.required("toolCalls", Shapes.list(ToolCall.SHAPE));
                        final Long toolCallsNext = members_.optional("toolCallsNext", Shapes.WHOLE);
                        final Long runs = members_.optional("runs", Shapes.WHOLE);
                        final String workspace = members_.required("workspace", Shapes.TEXT);
                        final List<String> rights =
                                members_.required("rights", Shapes.list(Shapes.TEXT));
                        final List<ToolGrant> toolGrants =
                                members_.required("toolGrants", Shapes.list(ToolGrant.SHAPE));
                        final List<String> readLanded =
                                members_.required("readLanded", Shapes.list(Shapes.TEXT));
                        final Boolean projectServices =
                                members_.required("projectServices", Shapes.TRUTH);
                        final Place place = members_.optional("place", Place.SHAPE);
                        final Long pullRequestNumber =
                                members_.optional("pullRequestNumber", Shapes.WHOLE);
                        final Long held = members_.optional("held", Shapes.WHOLE);
                        final List<TaskSource> sources =
                                members_.optional("sources", Shapes.list(TaskSource.SHAPE));
                        final String built = members_.optional("built", Shapes.TEXT);
                        final MadeCheckout checkoutMade =
                                members_.optional("checkoutMade", MadeCheckout.SHAPE);
                        final String runtime = members_.optional("runtime", Shapes.TEXT);
                        final List<String> lacks =
                                members_.optional("lacks", Shapes.list(Shapes.TEXT));
                        final Boolean weaker =
                                Objects.requireNonNullElse(
                                        members_.optional("weaker", Shapes.TRUTH), true);
                        if (!members_.sound()
                                || task == null
                                || name == null
                                || project == null
                                || modelFrom == null
                                || startedAt == null
                                || totals == null
                                || toolCallsAsked == null
                                || toolCalls == null
                                || workspace == null
                                || rights == null
                                || toolGrants == null
                                || readLanded == null
                                || projectServices == null) {
                            return null;
                        }
                        return new TaskRecord(
                                task,
                                name,
                                project,
                                repository,
                                noAgent,
                                parameters,
                                agent,
                                model,
                                modelFrom,
                                effort,
                                startedAt,
                                updatedAt,
                                callerKey,
                                afterRestart,
                                afterRestartWhy,
                                resumedAt,
                                agentEnded,
                                ended,
                                landed,
                                endedAt,
                                end,
                                totals,
                                toolCallsAsked,
                                toolCalls,
                                toolCallsNext,
                                runs,
                                workspace,
                                rights,
                                toolGrants,
                                readLanded,
                                projectServices,
                                place,
                                pullRequestNumber,
                                held,
                                sources,
                                built,
                                checkoutMade,
                                runtime,
                                lacks,
                                weaker);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskRecord {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(project, "project");
        parameters = parameters == null ? null : Shapes.copy(parameters);
        Objects.requireNonNull(modelFrom, "modelFrom");
        Objects.requireNonNull(startedAt, "startedAt");
        landed = landed == null ? null : List.copyOf(landed);
        Objects.requireNonNull(totals, "totals");
        Objects.requireNonNull(toolCallsAsked, "toolCallsAsked");
        toolCalls = List.copyOf(toolCalls);
        Objects.requireNonNull(workspace, "workspace");
        rights = List.copyOf(rights);
        toolGrants = List.copyOf(toolGrants);
        readLanded = List.copyOf(readLanded);
        sources = sources == null ? null : List.copyOf(sources);
        lacks = lacks == null ? null : List.copyOf(lacks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskRecord> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("name", this.name);
        document.put("project", this.project);
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        if (this.noAgent != null) {
            document.put("noAgent", this.noAgent);
        }
        if (this.parameters != null) {
            document.put(
                    "parameters", Shapes.eachValue(this.parameters, each1 -> each1.toDocument()));
        }
        if (this.agent != null) {
            document.put("agent", this.agent);
        }
        if (this.model != null) {
            document.put("model", this.model);
        }
        document.put("modelFrom", this.modelFrom);
        if (this.effort != null) {
            document.put("effort", this.effort);
        }
        document.put("startedAt", this.startedAt);
        if (this.updatedAt != null) {
            document.put("updatedAt", this.updatedAt);
        }
        if (this.callerKey != null) {
            document.put("callerKey", this.callerKey);
        }
        if (this.afterRestart != null) {
            document.put("afterRestart", this.afterRestart);
        }
        if (this.afterRestartWhy != null) {
            document.put("afterRestartWhy", this.afterRestartWhy);
        }
        if (this.resumedAt != null) {
            document.put("resumedAt", this.resumedAt);
        }
        if (this.agentEnded != null) {
            document.put("agentEnded", this.agentEnded.toDocument());
        }
        if (this.ended != null) {
            document.put("ended", this.ended.toDocument());
        }
        if (this.landed != null) {
            document.put("landed", Shapes.each(this.landed, each1 -> each1.toDocument()));
        }
        if (this.endedAt != null) {
            document.put("endedAt", this.endedAt);
        }
        if (this.end != null) {
            document.put("end", this.end);
        }
        document.put("totals", this.totals.toDocument());
        document.put("toolCallsAsked", this.toolCallsAsked);
        document.put("toolCalls", Shapes.each(this.toolCalls, each1 -> each1.toDocument()));
        if (this.toolCallsNext != null) {
            document.put("toolCallsNext", this.toolCallsNext);
        }
        if (this.runs != null) {
            document.put("runs", this.runs);
        }
        document.put("workspace", this.workspace);
        document.put("rights", this.rights);
        document.put("toolGrants", Shapes.each(this.toolGrants, each1 -> each1.toDocument()));
        document.put("readLanded", this.readLanded);
        document.put("projectServices", this.projectServices);
        if (this.place != null) {
            document.put("place", this.place.toDocument());
        }
        if (this.pullRequestNumber != null) {
            document.put("pullRequestNumber", this.pullRequestNumber);
        }
        if (this.held != null) {
            document.put("held", this.held);
        }
        if (this.sources != null) {
            document.put("sources", Shapes.each(this.sources, each1 -> each1.toDocument()));
        }
        if (this.built != null) {
            document.put("built", this.built);
        }
        if (this.checkoutMade != null) {
            document.put("checkoutMade", this.checkoutMade.toDocument());
        }
        if (this.runtime != null) {
            document.put("runtime", this.runtime);
        }
        if (this.lacks != null) {
            document.put("lacks", this.lacks);
        }
        document.put("weaker", this.weaker);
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
                .name(this.name)
                .project(this.project)
                .repository(this.repository)
                .noAgent(this.noAgent)
                .parameters(this.parameters)
                .agent(this.agent)
                .model(this.model)
                .modelFrom(this.modelFrom)
                .effort(this.effort)
                .startedAt(this.startedAt)
                .updatedAt(this.updatedAt)
                .callerKey(this.callerKey)
                .afterRestart(this.afterRestart)
                .afterRestartWhy(this.afterRestartWhy)
                .resumedAt(this.resumedAt)
                .agentEnded(this.agentEnded)
                .ended(this.ended)
                .landed(this.landed)
                .endedAt(this.endedAt)
                .end(this.end)
                .totals(this.totals)
                .toolCallsAsked(this.toolCallsAsked)
                .toolCalls(this.toolCalls)
                .toolCallsNext(this.toolCallsNext)
                .runs(this.runs)
                .workspace(this.workspace)
                .rights(this.rights)
                .toolGrants(this.toolGrants)
                .readLanded(this.readLanded)
                .projectServices(this.projectServices)
                .place(this.place)
                .pullRequestNumber(this.pullRequestNumber)
                .held(this.held)
                .sources(this.sources)
                .built(this.built)
                .checkoutMade(this.checkoutMade)
                .runtime(this.runtime)
                .lacks(this.lacks)
                .weaker(this.weaker);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskRecord[task, name, project, repository, noAgent, parameters, agent, model,"
                   + " modelFrom, effort, startedAt, updatedAt, callerKey, afterRestart,"
                   + " afterRestartWhy, resumedAt, agentEnded, ended, landed, endedAt, end, totals,"
                   + " toolCallsAsked, toolCalls, toolCallsNext, runs, workspace, rights,"
                   + " toolGrants, readLanded, projectServices, place, pullRequestNumber, held,"
                   + " sources, built, checkoutMade, runtime, lacks, weaker]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String name;
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable Boolean noAgent;
        private @Nullable Map<String, ParameterValue> parameters;
        private @Nullable String agent;
        private @Nullable String model;
        private @Nullable String modelFrom;
        private @Nullable String effort;
        private @Nullable String startedAt;
        private @Nullable String updatedAt;
        private @Nullable String callerKey;
        private @Nullable String afterRestart;
        private @Nullable String afterRestartWhy;
        private @Nullable String resumedAt;
        private @Nullable AgentEnded agentEnded;
        private @Nullable TaskEnded ended;
        private @Nullable List<Landed> landed;
        private @Nullable String endedAt;
        private @Nullable String end;
        private @Nullable UsageTotals totals;
        private @Nullable String toolCallsAsked;
        private @Nullable List<ToolCall> toolCalls;
        private @Nullable Long toolCallsNext;
        private @Nullable Long runs;
        private @Nullable String workspace;
        private @Nullable List<String> rights;
        private @Nullable List<ToolGrant> toolGrants;
        private @Nullable List<String> readLanded;
        private @Nullable Boolean projectServices;
        private @Nullable Place place;
        private @Nullable Long pullRequestNumber;
        private @Nullable Long held;
        private @Nullable List<TaskSource> sources;
        private @Nullable String built;
        private @Nullable MadeCheckout checkoutMade;
        private @Nullable String runtime;
        private @Nullable List<String> lacks;
        private boolean weaker = true;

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
         * Sets noAgent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder noAgent(final @Nullable Boolean value) {
            this.noAgent = value;
            return this;
        }

        /**
         * Sets parameters.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder parameters(final @Nullable Map<String, ParameterValue> value) {
            this.parameters = value;
            return this;
        }

        /**
         * Sets agent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder agent(final @Nullable String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets model.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder model(final @Nullable String value) {
            this.model = value;
            return this;
        }

        /**
         * Sets modelFrom.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder modelFrom(final String value) {
            this.modelFrom = value;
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
         * Sets updatedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder updatedAt(final @Nullable String value) {
            this.updatedAt = value;
            return this;
        }

        /**
         * Sets callerKey.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder callerKey(final @Nullable String value) {
            this.callerKey = value;
            return this;
        }

        /**
         * Sets afterRestart.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder afterRestart(final @Nullable String value) {
            this.afterRestart = value;
            return this;
        }

        /**
         * Sets afterRestartWhy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder afterRestartWhy(final @Nullable String value) {
            this.afterRestartWhy = value;
            return this;
        }

        /**
         * Sets resumedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder resumedAt(final @Nullable String value) {
            this.resumedAt = value;
            return this;
        }

        /**
         * Sets agentEnded.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder agentEnded(final @Nullable AgentEnded value) {
            this.agentEnded = value;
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
         * Sets landed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder landed(final @Nullable List<Landed> value) {
            this.landed = value;
            return this;
        }

        /**
         * Sets endedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endedAt(final @Nullable String value) {
            this.endedAt = value;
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
         * Sets totals.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder totals(final UsageTotals value) {
            this.totals = value;
            return this;
        }

        /**
         * Sets toolCallsAsked.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder toolCallsAsked(final String value) {
            this.toolCallsAsked = value;
            return this;
        }

        /**
         * Sets toolCalls.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder toolCalls(final List<ToolCall> value) {
            this.toolCalls = value;
            return this;
        }

        /**
         * Sets toolCallsNext.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder toolCallsNext(final @Nullable Long value) {
            this.toolCallsNext = value;
            return this;
        }

        /**
         * Sets runs.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder runs(final @Nullable Long value) {
            this.runs = value;
            return this;
        }

        /**
         * Sets workspace.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder workspace(final String value) {
            this.workspace = value;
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
         * Sets toolGrants.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder toolGrants(final List<ToolGrant> value) {
            this.toolGrants = value;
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
         * Sets place.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder place(final @Nullable Place value) {
            this.place = value;
            return this;
        }

        /**
         * Sets pullRequestNumber.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder pullRequestNumber(final @Nullable Long value) {
            this.pullRequestNumber = value;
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
         * Sets sources.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sources(final @Nullable List<TaskSource> value) {
            this.sources = value;
            return this;
        }

        /**
         * Sets built.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder built(final @Nullable String value) {
            this.built = value;
            return this;
        }

        /**
         * Sets checkoutMade.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder checkoutMade(final @Nullable MadeCheckout value) {
            this.checkoutMade = value;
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
         * Sets weaker.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder weaker(final boolean value) {
            this.weaker = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskRecord build() {
            return new TaskRecord(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.project, "project"),
                    this.repository,
                    this.noAgent,
                    this.parameters,
                    this.agent,
                    this.model,
                    Objects.requireNonNull(this.modelFrom, "modelFrom"),
                    this.effort,
                    Objects.requireNonNull(this.startedAt, "startedAt"),
                    this.updatedAt,
                    this.callerKey,
                    this.afterRestart,
                    this.afterRestartWhy,
                    this.resumedAt,
                    this.agentEnded,
                    this.ended,
                    this.landed,
                    this.endedAt,
                    this.end,
                    Objects.requireNonNull(this.totals, "totals"),
                    Objects.requireNonNull(this.toolCallsAsked, "toolCallsAsked"),
                    Objects.requireNonNull(this.toolCalls, "toolCalls"),
                    this.toolCallsNext,
                    this.runs,
                    Objects.requireNonNull(this.workspace, "workspace"),
                    Objects.requireNonNull(this.rights, "rights"),
                    Objects.requireNonNull(this.toolGrants, "toolGrants"),
                    Objects.requireNonNull(this.readLanded, "readLanded"),
                    Objects.requireNonNull(this.projectServices, "projectServices"),
                    this.place,
                    this.pullRequestNumber,
                    this.held,
                    this.sources,
                    this.built,
                    this.checkoutMade,
                    this.runtime,
                    this.lacks,
                    this.weaker);
        }
    }
}
