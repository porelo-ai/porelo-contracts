package org.fuin.porelo.contracts.adapter.agent;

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
 * Everything about an agent that is data rather than behavior. A member that is absent declares
 * nothing.
 *
 * @param name Short name, and the key an operator types.
 * @param label Human-readable label.
 * @param binary Executable the agent is invoked as inside the container.
 * @param gitIdentity Author its commits are attributed to.
 * @param headless How its command line is assembled for a non-interactive run.
 * @param supportsResume Whether a previous session can be continued; absent, it cannot.
 * @param resumeFlag Flag that continues a session.
 * @param openingFlag How its attended session takes an opening text: "" as its last argument, any
 *     other value a flag the text follows. Absent, only an agent whose headless prompt is
 *     positional takes one, positionally.
 * @param tokenEnvironment Credential type to environment variable, with "_default" as the fallback
 *     key.
 * @param packaged Directories shipped in the agent's own package, copied into the image.
 * @param provider Which providers the agent can drive and how it must be pointed at one; absent
 *     when it cannot be redirected and must be given its credential directly.
 * @param allowedDomains Domains the agent needs to resolve and reach.
 * @param refusedDomains Domains the agent is known to ask for and is deliberately not given:
 *     telemetry and crash reporting. Each is refused even under an allowed parent.
 * @param configDirectory Where the agent keeps its credentials.
 * @param loginArguments What runs the agent's own login.
 * @param loginDocumentation Where that login is described, so a person can read what it does before
 *     it does it.
 * @param loginFlow How its sign-in reaches the person authorizing it.
 * @param subagents What its adapter can enforce of the subagents a task allows it; absent means
 *     "off".
 * @param sandboxedArguments Arguments that turn off the agent's own permission prompts.
 * @param instructionArguments How the agent takes standing instructions from a file, with "{file}"
 *     where the file goes; empty when it declares no way.
 * @param commitTrailerArguments The command that prints the trailer lines its commits carry. It is
 *     run as given, with the commit message file's path appended; the first element is an absolute
 *     path inside the task container, and no argument holds a control character.
 * @param models Its model menu, by provider, used when the provider gives no list for the stored
 *     credential. Never empty, and no list in it is; a provider's name is a lower-case letter or
 *     digit and at most 30 more of them or hyphens.
 * @param effort How it takes a reasoning effort, and which values.
 * @param atRest What its screen shows at rest at its prompt; absent, it is never woken by typing.
 * @param wakeCommand The command that hands the agent a line of Porelo's directly, so that nothing
 *     is typed into its console: program and arguments, exactly one element being "{line}", where
 *     the line goes. The first is an absolute path inside the task container, and no element holds
 *     a control character. It is run in the task's container as the agent's user. Exit code 0 says
 *     that the line was handed over, not that the agent read it; any other says that it was not,
 *     and then the line is tried again later and never typed instead. A line may be handed over
 *     twice, when a try ended without an answer. Absent when the agent has no such way, and then
 *     the line is typed into its console where atRest allows it.
 * @param grants The OAuth apps it signs in to providers with; empty when it signs in to none.
 * @param readyMarker Text on the screen that means the agent is at work and asks nothing: one line,
 *     as the agent prints it. Absent when it has no stable text for that.
 * @param readyWithinSeconds How many seconds reaching it may take; absent for the checker's
 *     default. Read only beside readyMarker.
 * @param waiting What waiting for a person looks like in its own output; absent when it does not
 *     say, and then nobody claims it does not wait.
 * @param sessionIds Where it names the session it runs; absent when it does not, and then a task
 *     that comes back starts a fresh session.
 * @param version Version of the agent's program this definition installs; absent when it installs
 *     nothing.
 * @param artifacts Files the image build fetches, each pinned and verified.
 * @param installAsRoot Container build fragments run as root.
 * @param installAsAgent Container build fragments run as the agent user.
 * @param usage Which requests are observed for usage and the rewrites that ask a stream for it;
 *     absent, no request is observed and every usage is unknown.
 */
public record Definition(
        String name,
        String label,
        String binary,
        GitIdentity gitIdentity,
        HeadlessFlags headless,
        @Nullable Boolean supportsResume,
        @Nullable String resumeFlag,
        @Nullable String openingFlag,
        @Nullable Map<String, String> tokenEnvironment,
        @Nullable List<PackagedTree> packaged,
        @Nullable Provider provider,
        @Nullable List<String> allowedDomains,
        @Nullable List<String> refusedDomains,
        @Nullable String configDirectory,
        @Nullable List<String> loginArguments,
        @Nullable String loginDocumentation,
        @Nullable LoginFlow loginFlow,
        @Nullable SubagentLimit subagents,
        @Nullable List<String> sandboxedArguments,
        @Nullable List<String> instructionArguments,
        @Nullable List<String> commitTrailerArguments,
        @Nullable Map<String, List<Model>> models,
        @Nullable Effort effort,
        @Nullable AtRest atRest,
        @Nullable List<String> wakeCommand,
        @Nullable List<Grant> grants,
        @Nullable String readyMarker,
        @Nullable Long readyWithinSeconds,
        @Nullable Waiting waiting,
        @Nullable SessionIds sessionIds,
        @Nullable String version,
        @Nullable List<InstallArtifact> artifacts,
        @Nullable List<String> installAsRoot,
        @Nullable List<String> installAsAgent,
        @Nullable UsageDeclaration usage)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Definition> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String label = members_.required("label", Shapes.TEXT);
                        final String binary = members_.required("binary", Shapes.TEXT);
                        final GitIdentity gitIdentity =
                                members_.required("gitIdentity", GitIdentity.SHAPE);
                        final HeadlessFlags headless =
                                members_.required("headless", HeadlessFlags.SHAPE);
                        final Boolean supportsResume =
                                members_.optional("supportsResume", Shapes.TRUTH);
                        final String resumeFlag = members_.optional("resumeFlag", Shapes.TEXT);
                        final String openingFlag = members_.optional("openingFlag", Shapes.TEXT);
                        final Map<String, String> tokenEnvironment =
                                members_.optional("tokenEnvironment", Shapes.map(Shapes.TEXT));
                        final List<PackagedTree> packaged =
                                members_.optional("packaged", Shapes.list(PackagedTree.SHAPE));
                        final Provider provider = members_.optional("provider", Provider.SHAPE);
                        final List<String> allowedDomains =
                                members_.optional("allowedDomains", Shapes.list(Shapes.TEXT));
                        final List<String> refusedDomains =
                                members_.optional("refusedDomains", Shapes.list(Shapes.TEXT));
                        final String configDirectory =
                                members_.optional("configDirectory", Shapes.TEXT);
                        final List<String> loginArguments =
                                members_.optional("loginArguments", Shapes.list(Shapes.TEXT));
                        final String loginDocumentation =
                                members_.optional("loginDocumentation", Shapes.TEXT);
                        final LoginFlow loginFlow =
                                members_.optional("loginFlow", Shapes.word(LoginFlow::of));
                        final SubagentLimit subagents =
                                members_.optional("subagents", Shapes.word(SubagentLimit::of));
                        final List<String> sandboxedArguments =
                                members_.optional("sandboxedArguments", Shapes.list(Shapes.TEXT));
                        final List<String> instructionArguments =
                                members_.optional("instructionArguments", Shapes.list(Shapes.TEXT));
                        final List<String> commitTrailerArguments =
                                members_.optional(
                                        "commitTrailerArguments", Shapes.list(Shapes.TEXT));
                        final Map<String, List<Model>> models =
                                members_.optional("models", Shapes.map(Shapes.list(Model.SHAPE)));
                        final Effort effort = members_.optional("effort", Effort.SHAPE);
                        final AtRest atRest = members_.optional("atRest", AtRest.SHAPE);
                        final List<String> wakeCommand =
                                members_.optional("wakeCommand", Shapes.list(Shapes.TEXT));
                        final List<Grant> grants =
                                members_.optional("grants", Shapes.list(Grant.SHAPE));
                        final String readyMarker = members_.optional("readyMarker", Shapes.TEXT);
                        final Long readyWithinSeconds =
                                members_.optional("readyWithinSeconds", Shapes.WHOLE);
                        final Waiting waiting = members_.optional("waiting", Waiting.SHAPE);
                        final SessionIds sessionIds =
                                members_.optional("sessionIds", SessionIds.SHAPE);
                        final String version = members_.optional("version", Shapes.TEXT);
                        final List<InstallArtifact> artifacts =
                                members_.optional("artifacts", Shapes.list(InstallArtifact.SHAPE));
                        final List<String> installAsRoot =
                                members_.optional("installAsRoot", Shapes.list(Shapes.TEXT));
                        final List<String> installAsAgent =
                                members_.optional("installAsAgent", Shapes.list(Shapes.TEXT));
                        final UsageDeclaration usage =
                                members_.optional("usage", UsageDeclaration.SHAPE);
                        if (!members_.sound()
                                || name == null
                                || label == null
                                || binary == null
                                || gitIdentity == null
                                || headless == null) {
                            return null;
                        }
                        return new Definition(
                                name,
                                label,
                                binary,
                                gitIdentity,
                                headless,
                                supportsResume,
                                resumeFlag,
                                openingFlag,
                                tokenEnvironment,
                                packaged,
                                provider,
                                allowedDomains,
                                refusedDomains,
                                configDirectory,
                                loginArguments,
                                loginDocumentation,
                                loginFlow,
                                subagents,
                                sandboxedArguments,
                                instructionArguments,
                                commitTrailerArguments,
                                models,
                                effort,
                                atRest,
                                wakeCommand,
                                grants,
                                readyMarker,
                                readyWithinSeconds,
                                waiting,
                                sessionIds,
                                version,
                                artifacts,
                                installAsRoot,
                                installAsAgent,
                                usage);
                    });

    /** Refuses a missing member and copies the lists. */
    public Definition {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(binary, "binary");
        Objects.requireNonNull(gitIdentity, "gitIdentity");
        Objects.requireNonNull(headless, "headless");
        tokenEnvironment = tokenEnvironment == null ? null : Shapes.copy(tokenEnvironment);
        packaged = packaged == null ? null : List.copyOf(packaged);
        allowedDomains = allowedDomains == null ? null : List.copyOf(allowedDomains);
        refusedDomains = refusedDomains == null ? null : List.copyOf(refusedDomains);
        loginArguments = loginArguments == null ? null : List.copyOf(loginArguments);
        sandboxedArguments = sandboxedArguments == null ? null : List.copyOf(sandboxedArguments);
        instructionArguments =
                instructionArguments == null ? null : List.copyOf(instructionArguments);
        commitTrailerArguments =
                commitTrailerArguments == null ? null : List.copyOf(commitTrailerArguments);
        models = models == null ? null : Shapes.copy(models);
        wakeCommand = wakeCommand == null ? null : List.copyOf(wakeCommand);
        grants = grants == null ? null : List.copyOf(grants);
        artifacts = artifacts == null ? null : List.copyOf(artifacts);
        installAsRoot = installAsRoot == null ? null : List.copyOf(installAsRoot);
        installAsAgent = installAsAgent == null ? null : List.copyOf(installAsAgent);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Definition> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("label", this.label);
        document.put("binary", this.binary);
        document.put("gitIdentity", this.gitIdentity.toDocument());
        document.put("headless", this.headless.toDocument());
        if (this.supportsResume != null) {
            document.put("supportsResume", this.supportsResume);
        }
        if (this.resumeFlag != null) {
            document.put("resumeFlag", this.resumeFlag);
        }
        if (this.openingFlag != null) {
            document.put("openingFlag", this.openingFlag);
        }
        if (this.tokenEnvironment != null) {
            document.put("tokenEnvironment", this.tokenEnvironment);
        }
        if (this.packaged != null) {
            document.put("packaged", Shapes.each(this.packaged, each1 -> each1.toDocument()));
        }
        if (this.provider != null) {
            document.put("provider", this.provider.toDocument());
        }
        if (this.allowedDomains != null) {
            document.put("allowedDomains", this.allowedDomains);
        }
        if (this.refusedDomains != null) {
            document.put("refusedDomains", this.refusedDomains);
        }
        if (this.configDirectory != null) {
            document.put("configDirectory", this.configDirectory);
        }
        if (this.loginArguments != null) {
            document.put("loginArguments", this.loginArguments);
        }
        if (this.loginDocumentation != null) {
            document.put("loginDocumentation", this.loginDocumentation);
        }
        if (this.loginFlow != null) {
            document.put("loginFlow", this.loginFlow.text());
        }
        if (this.subagents != null) {
            document.put("subagents", this.subagents.text());
        }
        if (this.sandboxedArguments != null) {
            document.put("sandboxedArguments", this.sandboxedArguments);
        }
        if (this.instructionArguments != null) {
            document.put("instructionArguments", this.instructionArguments);
        }
        if (this.commitTrailerArguments != null) {
            document.put("commitTrailerArguments", this.commitTrailerArguments);
        }
        if (this.models != null) {
            document.put(
                    "models",
                    Shapes.eachValue(
                            this.models, each1 -> Shapes.each(each1, each2 -> each2.toDocument())));
        }
        if (this.effort != null) {
            document.put("effort", this.effort.toDocument());
        }
        if (this.atRest != null) {
            document.put("atRest", this.atRest.toDocument());
        }
        if (this.wakeCommand != null) {
            document.put("wakeCommand", this.wakeCommand);
        }
        if (this.grants != null) {
            document.put("grants", Shapes.each(this.grants, each1 -> each1.toDocument()));
        }
        if (this.readyMarker != null) {
            document.put("readyMarker", this.readyMarker);
        }
        if (this.readyWithinSeconds != null) {
            document.put("readyWithinSeconds", this.readyWithinSeconds);
        }
        if (this.waiting != null) {
            document.put("waiting", this.waiting.toDocument());
        }
        if (this.sessionIds != null) {
            document.put("sessionIds", this.sessionIds.toDocument());
        }
        if (this.version != null) {
            document.put("version", this.version);
        }
        if (this.artifacts != null) {
            document.put("artifacts", Shapes.each(this.artifacts, each1 -> each1.toDocument()));
        }
        if (this.installAsRoot != null) {
            document.put("installAsRoot", this.installAsRoot);
        }
        if (this.installAsAgent != null) {
            document.put("installAsAgent", this.installAsAgent);
        }
        if (this.usage != null) {
            document.put("usage", this.usage.toDocument());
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
                .label(this.label)
                .binary(this.binary)
                .gitIdentity(this.gitIdentity)
                .headless(this.headless)
                .supportsResume(this.supportsResume)
                .resumeFlag(this.resumeFlag)
                .openingFlag(this.openingFlag)
                .tokenEnvironment(this.tokenEnvironment)
                .packaged(this.packaged)
                .provider(this.provider)
                .allowedDomains(this.allowedDomains)
                .refusedDomains(this.refusedDomains)
                .configDirectory(this.configDirectory)
                .loginArguments(this.loginArguments)
                .loginDocumentation(this.loginDocumentation)
                .loginFlow(this.loginFlow)
                .subagents(this.subagents)
                .sandboxedArguments(this.sandboxedArguments)
                .instructionArguments(this.instructionArguments)
                .commitTrailerArguments(this.commitTrailerArguments)
                .models(this.models)
                .effort(this.effort)
                .atRest(this.atRest)
                .wakeCommand(this.wakeCommand)
                .grants(this.grants)
                .readyMarker(this.readyMarker)
                .readyWithinSeconds(this.readyWithinSeconds)
                .waiting(this.waiting)
                .sessionIds(this.sessionIds)
                .version(this.version)
                .artifacts(this.artifacts)
                .installAsRoot(this.installAsRoot)
                .installAsAgent(this.installAsAgent)
                .usage(this.usage);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Definition[name, label, binary, gitIdentity, headless, supportsResume, resumeFlag,"
                   + " openingFlag, tokenEnvironment, packaged, provider, allowedDomains,"
                   + " refusedDomains, configDirectory, loginArguments, loginDocumentation,"
                   + " loginFlow, subagents, sandboxedArguments, instructionArguments,"
                   + " commitTrailerArguments, models, effort, atRest, wakeCommand, grants,"
                   + " readyMarker, readyWithinSeconds, waiting, sessionIds, version, artifacts,"
                   + " installAsRoot, installAsAgent, usage]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String label;
        private @Nullable String binary;
        private @Nullable GitIdentity gitIdentity;
        private @Nullable HeadlessFlags headless;
        private @Nullable Boolean supportsResume;
        private @Nullable String resumeFlag;
        private @Nullable String openingFlag;
        private @Nullable Map<String, String> tokenEnvironment;
        private @Nullable List<PackagedTree> packaged;
        private @Nullable Provider provider;
        private @Nullable List<String> allowedDomains;
        private @Nullable List<String> refusedDomains;
        private @Nullable String configDirectory;
        private @Nullable List<String> loginArguments;
        private @Nullable String loginDocumentation;
        private @Nullable LoginFlow loginFlow;
        private @Nullable SubagentLimit subagents;
        private @Nullable List<String> sandboxedArguments;
        private @Nullable List<String> instructionArguments;
        private @Nullable List<String> commitTrailerArguments;
        private @Nullable Map<String, List<Model>> models;
        private @Nullable Effort effort;
        private @Nullable AtRest atRest;
        private @Nullable List<String> wakeCommand;
        private @Nullable List<Grant> grants;
        private @Nullable String readyMarker;
        private @Nullable Long readyWithinSeconds;
        private @Nullable Waiting waiting;
        private @Nullable SessionIds sessionIds;
        private @Nullable String version;
        private @Nullable List<InstallArtifact> artifacts;
        private @Nullable List<String> installAsRoot;
        private @Nullable List<String> installAsAgent;
        private @Nullable UsageDeclaration usage;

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
         * Sets label.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder label(final String value) {
            this.label = value;
            return this;
        }

        /**
         * Sets binary.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder binary(final String value) {
            this.binary = value;
            return this;
        }

        /**
         * Sets gitIdentity.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder gitIdentity(final GitIdentity value) {
            this.gitIdentity = value;
            return this;
        }

        /**
         * Sets headless.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder headless(final HeadlessFlags value) {
            this.headless = value;
            return this;
        }

        /**
         * Sets supportsResume.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder supportsResume(final @Nullable Boolean value) {
            this.supportsResume = value;
            return this;
        }

        /**
         * Sets resumeFlag.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder resumeFlag(final @Nullable String value) {
            this.resumeFlag = value;
            return this;
        }

        /**
         * Sets openingFlag.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder openingFlag(final @Nullable String value) {
            this.openingFlag = value;
            return this;
        }

        /**
         * Sets tokenEnvironment.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tokenEnvironment(final @Nullable Map<String, String> value) {
            this.tokenEnvironment = value;
            return this;
        }

        /**
         * Sets packaged.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder packaged(final @Nullable List<PackagedTree> value) {
            this.packaged = value;
            return this;
        }

        /**
         * Sets provider.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder provider(final @Nullable Provider value) {
            this.provider = value;
            return this;
        }

        /**
         * Sets allowedDomains.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder allowedDomains(final @Nullable List<String> value) {
            this.allowedDomains = value;
            return this;
        }

        /**
         * Sets refusedDomains.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refusedDomains(final @Nullable List<String> value) {
            this.refusedDomains = value;
            return this;
        }

        /**
         * Sets configDirectory.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder configDirectory(final @Nullable String value) {
            this.configDirectory = value;
            return this;
        }

        /**
         * Sets loginArguments.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder loginArguments(final @Nullable List<String> value) {
            this.loginArguments = value;
            return this;
        }

        /**
         * Sets loginDocumentation.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder loginDocumentation(final @Nullable String value) {
            this.loginDocumentation = value;
            return this;
        }

        /**
         * Sets loginFlow.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder loginFlow(final @Nullable LoginFlow value) {
            this.loginFlow = value;
            return this;
        }

        /**
         * Sets subagents.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder subagents(final @Nullable SubagentLimit value) {
            this.subagents = value;
            return this;
        }

        /**
         * Sets sandboxedArguments.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sandboxedArguments(final @Nullable List<String> value) {
            this.sandboxedArguments = value;
            return this;
        }

        /**
         * Sets instructionArguments.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder instructionArguments(final @Nullable List<String> value) {
            this.instructionArguments = value;
            return this;
        }

        /**
         * Sets commitTrailerArguments.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder commitTrailerArguments(final @Nullable List<String> value) {
            this.commitTrailerArguments = value;
            return this;
        }

        /**
         * Sets models.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder models(final @Nullable Map<String, List<Model>> value) {
            this.models = value;
            return this;
        }

        /**
         * Sets effort.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder effort(final @Nullable Effort value) {
            this.effort = value;
            return this;
        }

        /**
         * Sets atRest.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder atRest(final @Nullable AtRest value) {
            this.atRest = value;
            return this;
        }

        /**
         * Sets wakeCommand.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder wakeCommand(final @Nullable List<String> value) {
            this.wakeCommand = value;
            return this;
        }

        /**
         * Sets grants.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder grants(final @Nullable List<Grant> value) {
            this.grants = value;
            return this;
        }

        /**
         * Sets readyMarker.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder readyMarker(final @Nullable String value) {
            this.readyMarker = value;
            return this;
        }

        /**
         * Sets readyWithinSeconds.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder readyWithinSeconds(final @Nullable Long value) {
            this.readyWithinSeconds = value;
            return this;
        }

        /**
         * Sets waiting.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder waiting(final @Nullable Waiting value) {
            this.waiting = value;
            return this;
        }

        /**
         * Sets sessionIds.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sessionIds(final @Nullable SessionIds value) {
            this.sessionIds = value;
            return this;
        }

        /**
         * Sets version.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder version(final @Nullable String value) {
            this.version = value;
            return this;
        }

        /**
         * Sets artifacts.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder artifacts(final @Nullable List<InstallArtifact> value) {
            this.artifacts = value;
            return this;
        }

        /**
         * Sets installAsRoot.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder installAsRoot(final @Nullable List<String> value) {
            this.installAsRoot = value;
            return this;
        }

        /**
         * Sets installAsAgent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder installAsAgent(final @Nullable List<String> value) {
            this.installAsAgent = value;
            return this;
        }

        /**
         * Sets usage.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder usage(final @Nullable UsageDeclaration value) {
            this.usage = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Definition build() {
            return new Definition(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.label, "label"),
                    Objects.requireNonNull(this.binary, "binary"),
                    Objects.requireNonNull(this.gitIdentity, "gitIdentity"),
                    Objects.requireNonNull(this.headless, "headless"),
                    this.supportsResume,
                    this.resumeFlag,
                    this.openingFlag,
                    this.tokenEnvironment,
                    this.packaged,
                    this.provider,
                    this.allowedDomains,
                    this.refusedDomains,
                    this.configDirectory,
                    this.loginArguments,
                    this.loginDocumentation,
                    this.loginFlow,
                    this.subagents,
                    this.sandboxedArguments,
                    this.instructionArguments,
                    this.commitTrailerArguments,
                    this.models,
                    this.effort,
                    this.atRest,
                    this.wakeCommand,
                    this.grants,
                    this.readyMarker,
                    this.readyWithinSeconds,
                    this.waiting,
                    this.sessionIds,
                    this.version,
                    this.artifacts,
                    this.installAsRoot,
                    this.installAsAgent,
                    this.usage);
        }
    }
}
