package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.ParameterValue;
import org.fuin.porelo.contracts.daemon.common.Place;
import org.fuin.porelo.contracts.daemon.common.Right;
import org.fuin.porelo.contracts.daemon.common.ToolGrant;
import org.jspecify.annotations.Nullable;

/**
 * The request of CanStart.
 *
 * <p>Its members belong to the functions they belong to in StartRequest, and are refused alike;
 * with several, the first in the order here.
 *
 * @param project Project NAME, as Start takes it. Omitted, no project is checked - which is how an
 *     interface asks about the machine before a project has been chosen. A name this machine does
 *     not have is an ANSWER here (NO_PROJECT_FILE, naming what it does have), not an error.
 * @param repository Which of the project's repositories the task would be for, exactly as Start
 *     takes it. Omitted with a project given, the answer is NO_REPOSITORY_CHOSEN - because that is
 *     what Start would do. Pass noGate when the run would have no gate: such a run needs none, and
 *     one named is still refused as Start refuses it, before anything about its agent.
 * @param noGate Whether the run would have no workspace and no git gate, as Start takes it. On a
 *     daemon without Gate, a question without it is refused as Start is.
 * @param allRepositories Whether the run would read every repository of the project, as Start takes
 *     it. Answered from the options alone: beside repository, noGate or branch it is
 *     ALL_REPOSITORIES_REFUSED; otherwise no repository needs naming, and the rest is answered as
 *     for a run without a gate. Whether each repository can be read is not asked here, since that
 *     reaches every upstream: Start names each one it cannot read, and refuses when it can read
 *     none.
 * @param readOnly Whether the run would read its one repository, as Start takes it. Beside
 *     allRepositories, noGate or branch, from or upstream it is READ_ONLY_REFUSED; otherwise the
 *     repository is named as for any start (else NO_REPOSITORY_CHOSEN), and the rest is answered as
 *     for a run on it without a gate.
 * @param given The files Start would be given, as it takes them; checked by the same rule,
 *     GIVEN_REFUSED otherwise. Their text is not kept.
 * @param effort The effort Start would be given, as it takes it; one the agent does not list is
 *     EFFORT_REFUSED.
 * @param task The task name Start would be given. Omitted, no name is checked. The length rule
 *     needs the project, so without one only the characters are.
 * @param short_ Optional container spelling: [a-z][a-z0-9-]*, at most 16 characters, no underscore
 *     or porelo- prefix. Recorded at creation, alongside the project's short spelling; an existing
 *     task keeps its name. Container creation currently retains the legacy name.
 * @param noAgent Whether the run would have no agent, as Start takes it. No agent, provider,
 *     sign-in or model is then asked for, and agent and provider of the answer are "", as is
 *     credential but with UNKNOWN_DESTINATION, where it names the entry. A model the project file
 *     names for a provider this machine does not know is still UNKNOWN_PROVIDER, and everything
 *     else is checked as for any start. With it, agent, provider, credentialType, effort, a
 *     non-empty credentials and a non-empty rights are refused as InvalidParameter naming the
 *     member, where Start answers exitCode 64. A credential nobody has granted does not hold such a
 *     start back, since it is a shell. Omitted means false.
 * @param agent Agent to run. Omitted, the agent the project file names for the repository, else the
 *     only one installed.
 * @param provider Provider to route through. Omitted, the one Start would take.
 * @param credentialType Overrides the stored credential kind for this question, as Start takes it.
 * @param credentials The credentials the run would add, as Start takes them. Each the project or
 *     the run names must be for a destination declared here, or the answer is UNKNOWN_DESTINATION.
 * @param parameters The values Start would be handed, as it takes them. One the project's
 *     declaration does not allow is PARAMETER_REFUSED.
 * @param branch The task's branch at the forge, named outright, as Start takes it. Omitted, the one
 *     Start would settle. One its pattern refuses is BRANCH_REFUSED.
 * @param online Whether the task would be online, as Start takes it. One that cannot be is
 *     ONLINE_REFUSED, and beside goesOnIn it is PULL_REQUEST_REFUSED.
 * @param from The explicit starting branch, as Start takes it; only checked, nothing started.
 * @param fromLanded The landed work the run would start on, as Start takes it; only checked,
 *     nothing started. One Start would refuse is LANDED_REFUSED.
 * @param goesOnIn The open pull request the run would go on in, as Start takes it; read at its
 *     forge, nothing started. One Start would refuse is PULL_REQUEST_REFUSED; a forge that cannot
 *     be read is the same error as at Start.
 * @param upstream The upstream override, as Start takes it; only checked, nothing started.
 * @param rights The run's rights, as Start takes them, push at a pull request in 'default' among
 *     them; refused by the same errors.
 * @param toolGrants What the run may call of the project's services and outside MCP servers, as
 *     Start takes it; absent and empty mean what they mean there: absent takes everything the
 *     project file releases, or through a task's own endpoint the grant of the task that asks, at
 *     another task's unreviewed work nothing, and an empty list grants nothing. Refused by the same
 *     errors, serverNotListed and toolNotReleased before the repository, the agent or its
 *     credential is looked at. Without a project it is not judged.
 * @param readLanded The tasks whose landed work the run would read, as Start takes them.
 * @param projectServices Whether the run would get the project's services, as Start takes it;
 *     refused by the same errors.
 * @param place Where the run would work, as Start takes it; refused by the same errors.
 * @param sources The sources and the new checkout, as Start takes them; only checked, nothing made.
 * @param checkout Where a new checkout is made.
 */
public record CanStartRequest(
        @Nullable String project,
        @Nullable String repository,
        @Nullable Boolean noGate,
        @Nullable Boolean allRepositories,
        @Nullable Boolean readOnly,
        @Nullable Map<String, String> given,
        @Nullable String effort,
        @Nullable String task,
        @Nullable String short_,
        @Nullable Boolean noAgent,
        @Nullable String agent,
        @Nullable String provider,
        @Nullable String credentialType,
        @Nullable Map<String, String> credentials,
        @Nullable Map<String, ParameterValue> parameters,
        @Nullable String branch,
        @Nullable Boolean online,
        @Nullable String from,
        @Nullable LandedBase fromLanded,
        @Nullable String goesOnIn,
        @Nullable String upstream,
        @Nullable List<Right> rights,
        @Nullable List<ToolGrant> toolGrants,
        @Nullable List<String> readLanded,
        @Nullable Boolean projectServices,
        @Nullable Place place,
        @Nullable List<ChosenSource> sources,
        @Nullable NewCheckout checkout)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CanStartRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.optional("project", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final Boolean noGate = members_.optional("noGate", Shapes.TRUTH);
                        final Boolean allRepositories =
                                members_.optional("allRepositories", Shapes.TRUTH);
                        final Boolean readOnly = members_.optional("readOnly", Shapes.TRUTH);
                        final Map<String, String> given =
                                members_.optional("given", Shapes.map(Shapes.TEXT));
                        final String effort = members_.optional("effort", Shapes.TEXT);
                        final String task = members_.optional("task", Shapes.TEXT);
                        final String short_ = members_.optional("short", Shapes.TEXT);
                        final Boolean noAgent = members_.optional("noAgent", Shapes.TRUTH);
                        final String agent = members_.optional("agent", Shapes.TEXT);
                        final String provider = members_.optional("provider", Shapes.TEXT);
                        final String credentialType =
                                members_.optional("credentialType", Shapes.TEXT);
                        final Map<String, String> credentials =
                                members_.optional("credentials", Shapes.map(Shapes.TEXT));
                        final Map<String, ParameterValue> parameters =
                                members_.optional("parameters", Shapes.map(ParameterValue.SHAPE));
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        final Boolean online = members_.optional("online", Shapes.TRUTH);
                        final String from = members_.optional("from", Shapes.TEXT);
                        final LandedBase fromLanded =
                                members_.optional("fromLanded", LandedBase.SHAPE);
                        final String goesOnIn = members_.optional("goesOnIn", Shapes.TEXT);
                        final String upstream = members_.optional("upstream", Shapes.TEXT);
                        final List<Right> rights =
                                members_.optional("rights", Shapes.list(Shapes.word(Right::of)));
                        final List<ToolGrant> toolGrants =
                                members_.optional("toolGrants", Shapes.list(ToolGrant.SHAPE));
                        final List<String> readLanded =
                                members_.optional("readLanded", Shapes.list(Shapes.TEXT));
                        final Boolean projectServices =
                                members_.optional("projectServices", Shapes.TRUTH);
                        final Place place = members_.optional("place", Place.SHAPE);
                        final List<ChosenSource> sources =
                                members_.optional("sources", Shapes.list(ChosenSource.SHAPE));
                        final NewCheckout checkout =
                                members_.optional("checkout", NewCheckout.SHAPE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new CanStartRequest(
                                project,
                                repository,
                                noGate,
                                allRepositories,
                                readOnly,
                                given,
                                effort,
                                task,
                                short_,
                                noAgent,
                                agent,
                                provider,
                                credentialType,
                                credentials,
                                parameters,
                                branch,
                                online,
                                from,
                                fromLanded,
                                goesOnIn,
                                upstream,
                                rights,
                                toolGrants,
                                readLanded,
                                projectServices,
                                place,
                                sources,
                                checkout);
                    });

    /** Refuses a missing member and copies the lists. */
    public CanStartRequest {
        given = given == null ? null : Shapes.copy(given);
        credentials = credentials == null ? null : Shapes.copy(credentials);
        parameters = parameters == null ? null : Shapes.copy(parameters);
        rights = rights == null ? null : List.copyOf(rights);
        toolGrants = toolGrants == null ? null : List.copyOf(toolGrants);
        readLanded = readLanded == null ? null : List.copyOf(readLanded);
        sources = sources == null ? null : List.copyOf(sources);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CanStartRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.project != null) {
            document.put("project", this.project);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        if (this.noGate != null) {
            document.put("noGate", this.noGate);
        }
        if (this.allRepositories != null) {
            document.put("allRepositories", this.allRepositories);
        }
        if (this.readOnly != null) {
            document.put("readOnly", this.readOnly);
        }
        if (this.given != null) {
            document.put("given", this.given);
        }
        if (this.effort != null) {
            document.put("effort", this.effort);
        }
        if (this.task != null) {
            document.put("task", this.task);
        }
        if (this.short_ != null) {
            document.put("short", this.short_);
        }
        if (this.noAgent != null) {
            document.put("noAgent", this.noAgent);
        }
        if (this.agent != null) {
            document.put("agent", this.agent);
        }
        if (this.provider != null) {
            document.put("provider", this.provider);
        }
        if (this.credentialType != null) {
            document.put("credentialType", this.credentialType);
        }
        if (this.credentials != null) {
            document.put("credentials", this.credentials);
        }
        if (this.parameters != null) {
            document.put(
                    "parameters", Shapes.eachValue(this.parameters, each1 -> each1.toDocument()));
        }
        if (this.branch != null) {
            document.put("branch", this.branch);
        }
        if (this.online != null) {
            document.put("online", this.online);
        }
        if (this.from != null) {
            document.put("from", this.from);
        }
        if (this.fromLanded != null) {
            document.put("fromLanded", this.fromLanded.toDocument());
        }
        if (this.goesOnIn != null) {
            document.put("goesOnIn", this.goesOnIn);
        }
        if (this.upstream != null) {
            document.put("upstream", this.upstream);
        }
        if (this.rights != null) {
            document.put("rights", Shapes.each(this.rights, each1 -> each1.text()));
        }
        if (this.toolGrants != null) {
            document.put("toolGrants", Shapes.each(this.toolGrants, each1 -> each1.toDocument()));
        }
        if (this.readLanded != null) {
            document.put("readLanded", this.readLanded);
        }
        if (this.projectServices != null) {
            document.put("projectServices", this.projectServices);
        }
        if (this.place != null) {
            document.put("place", this.place.toDocument());
        }
        if (this.sources != null) {
            document.put("sources", Shapes.each(this.sources, each1 -> each1.toDocument()));
        }
        if (this.checkout != null) {
            document.put("checkout", this.checkout.toDocument());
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
                .project(this.project)
                .repository(this.repository)
                .noGate(this.noGate)
                .allRepositories(this.allRepositories)
                .readOnly(this.readOnly)
                .given(this.given)
                .effort(this.effort)
                .task(this.task)
                .short_(this.short_)
                .noAgent(this.noAgent)
                .agent(this.agent)
                .provider(this.provider)
                .credentialType(this.credentialType)
                .credentials(this.credentials)
                .parameters(this.parameters)
                .branch(this.branch)
                .online(this.online)
                .from(this.from)
                .fromLanded(this.fromLanded)
                .goesOnIn(this.goesOnIn)
                .upstream(this.upstream)
                .rights(this.rights)
                .toolGrants(this.toolGrants)
                .readLanded(this.readLanded)
                .projectServices(this.projectServices)
                .place(this.place)
                .sources(this.sources)
                .checkout(this.checkout);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CanStartRequest[project, repository, noGate, allRepositories, readOnly, given,"
                   + " effort, task, short_, noAgent, agent, provider, credentialType, credentials,"
                   + " parameters, branch, online, from, fromLanded, goesOnIn, upstream, rights,"
                   + " toolGrants, readLanded, projectServices, place, sources, checkout]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable Boolean noGate;
        private @Nullable Boolean allRepositories;
        private @Nullable Boolean readOnly;
        private @Nullable Map<String, String> given;
        private @Nullable String effort;
        private @Nullable String task;
        private @Nullable String short_;
        private @Nullable Boolean noAgent;
        private @Nullable String agent;
        private @Nullable String provider;
        private @Nullable String credentialType;
        private @Nullable Map<String, String> credentials;
        private @Nullable Map<String, ParameterValue> parameters;
        private @Nullable String branch;
        private @Nullable Boolean online;
        private @Nullable String from;
        private @Nullable LandedBase fromLanded;
        private @Nullable String goesOnIn;
        private @Nullable String upstream;
        private @Nullable List<Right> rights;
        private @Nullable List<ToolGrant> toolGrants;
        private @Nullable List<String> readLanded;
        private @Nullable Boolean projectServices;
        private @Nullable Place place;
        private @Nullable List<ChosenSource> sources;
        private @Nullable NewCheckout checkout;

        private Builder() {}

        /**
         * Sets project.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder project(final @Nullable String value) {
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
         * Sets given.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder given(final @Nullable Map<String, String> value) {
            this.given = value;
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
         * Sets short_.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder short_(final @Nullable String value) {
            this.short_ = value;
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
         * Sets provider.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder provider(final @Nullable String value) {
            this.provider = value;
            return this;
        }

        /**
         * Sets credentialType.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder credentialType(final @Nullable String value) {
            this.credentialType = value;
            return this;
        }

        /**
         * Sets credentials.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder credentials(final @Nullable Map<String, String> value) {
            this.credentials = value;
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
         * Sets branch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder branch(final @Nullable String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets online.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder online(final @Nullable Boolean value) {
            this.online = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder from(final @Nullable String value) {
            this.from = value;
            return this;
        }

        /**
         * Sets fromLanded.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder fromLanded(final @Nullable LandedBase value) {
            this.fromLanded = value;
            return this;
        }

        /**
         * Sets goesOnIn.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder goesOnIn(final @Nullable String value) {
            this.goesOnIn = value;
            return this;
        }

        /**
         * Sets upstream.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder upstream(final @Nullable String value) {
            this.upstream = value;
            return this;
        }

        /**
         * Sets rights.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rights(final @Nullable List<Right> value) {
            this.rights = value;
            return this;
        }

        /**
         * Sets toolGrants.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder toolGrants(final @Nullable List<ToolGrant> value) {
            this.toolGrants = value;
            return this;
        }

        /**
         * Sets readLanded.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder readLanded(final @Nullable List<String> value) {
            this.readLanded = value;
            return this;
        }

        /**
         * Sets projectServices.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder projectServices(final @Nullable Boolean value) {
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
         * Sets sources.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sources(final @Nullable List<ChosenSource> value) {
            this.sources = value;
            return this;
        }

        /**
         * Sets checkout.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder checkout(final @Nullable NewCheckout value) {
            this.checkout = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CanStartRequest build() {
            return new CanStartRequest(
                    this.project,
                    this.repository,
                    this.noGate,
                    this.allRepositories,
                    this.readOnly,
                    this.given,
                    this.effort,
                    this.task,
                    this.short_,
                    this.noAgent,
                    this.agent,
                    this.provider,
                    this.credentialType,
                    this.credentials,
                    this.parameters,
                    this.branch,
                    this.online,
                    this.from,
                    this.fromLanded,
                    this.goesOnIn,
                    this.upstream,
                    this.rights,
                    this.toolGrants,
                    this.readLanded,
                    this.projectServices,
                    this.place,
                    this.sources,
                    this.checkout);
        }
    }
}
