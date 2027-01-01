package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.HostKey;
import org.fuin.porelo.contracts.daemon.common.MissingCredential;
import org.fuin.porelo.contracts.daemon.common.WorkTarget;
import org.jspecify.annotations.Nullable;

/**
 * The answer of CanStart.
 *
 * @param ready Whether work could start. True exactly when outcome is READY, so branch on whichever
 *     suits - but never infer the ACTION from this alone: three different things somebody has to do
 *     all arrive as false.
 * @param missing Credentials missing for optional services beside the agent; these do not hold the
 *     start back. Empty off a host, with no project, or before the check gets this far. A shut
 *     vault answers VAULT_LOCKED with missing empty. Each entry here has afterStore "ask-again".
 * @param outcome Why work could not start here, or that it could. New values may appear; render an
 *     unrecognised one rather than throwing, by the same rule as every other enumeration here. The
 *     three that mean different ACTIONS are NO_PROVIDER_CHOSEN (pick a provider),
 *     CREDENTIAL_MISSING (store a secret) and VAULT_LOCKED (unlock it) - showing any of those as
 *     another is telling somebody to do the wrong thing. - `READY`: Nothing is in the way. -
 *     `NO_PROJECT_FILE`: The project file is not there, or cannot be read. - `BAD_TASK_NAME`: The
 *     task name is one Start would refuse: lowercase letters, digits and inner hyphens, not only
 *     digits, and 'porelo-&lt;project&gt;-&lt;task&gt;' at most 64 characters, which no shorter
 *     form of a new task's container name exceeds. 'detail' says which. - `PARAMETER_REFUSED`: A
 *     value handed in is one project.yml's 'parameters:' does not allow, names no declaration, or a
 *     required one is missing. 'detail' names it and what is allowed. Answered in every mode: no
 *     value nothing allows reaches a task. - `BRANCH_REFUSED`: The task's branch at the forge -
 *     named with 'branch', or made by project.yml's branch.template from the task's name and values
 *     - is not one branch.pattern accepts or git can name, or the template names a value the start
 *     does not give. 'detail' names the branch and the pattern. - `NO_REPOSITORY_CHOSEN`: No
 *     repository was named and Start never picks one, not even for a project that has exactly one.
 *     Somebody chooses a REPOSITORY; Project.repositories lists them, its own first, and 'detail'
 *     names them too. This is the outcome a start dialog turns into its required choice. -
 *     `UNKNOWN_REPOSITORY`: A repository was named and the project has none of that name. 'detail'
 *     lists what it has. - `UNKNOWN_HOST_KEY`: The chosen repository is reached over ssh at a host
 *     this machine never met. 'host' names it and 'hostKeys' says what it offers now: a person
 *     confirms one with TrustHostKey against what its owner publishes, then asks again. Before, the
 *     start went ahead without a gate. - `UPSTREAM_KEY_REFUSED`: The chosen repository's upstream
 *     was read as the gate's clone would read it, and could not be, with no mirror yet for the task
 *     to start from. Asked last, once everything else is ready, because it reaches the network.
 *     'detail' says what was tried and ends with the command that fixes it. With a mirror there,
 *     the start goes on from it and Start prints why among its output lines: CanStart answers READY
 *     and does not ask the network. A successful read counts for 30 seconds, so a dialog that asks
 *     again while a person chooses does not reach the upstream each time; a refusal is never kept,
 *     so asking again after a fix sees it. The host refused what was offered: no key it accepts, or
 *     a token it does not. 'detail' names what was offered - nothing stored, or which vault entry.
 *     - `UPSTREAM_NOT_FOUND`: The host answered and has no such repository, or none the credential
 *     may read. - `UPSTREAM_UNREACHABLE`: Nothing answered: no route, no such name, a timeout of
 *     ten seconds. - `UPSTREAM_UNREADABLE`: Anything else; 'detail' carries git's own last line. -
 *     `NO_AGENT`: Nothing is installed to run. A task with no agent can still be started as a plain
 *     shell, so this is not "the machine is broken". - `UNKNOWN_AGENT`: A name was given and
 *     nothing is installed under it. - `SEVERAL_AGENTS`: Several are installed and none was named.
 *     Somebody chooses an agent. - `NO_PROVIDER_CHOSEN`: The agent names no default provider and
 *     none was chosen. Somebody chooses a PROVIDER - not a secret, which is why this is not folded
 *     into CREDENTIAL_MISSING. - `UNKNOWN_PROVIDER`: The provider asked for is not declared on this
 *     machine. - `WRONG_DIALECT`: The provider is declared but does not serve the dialect this
 *     agent speaks. - `UNKNOWN_TO_AGENT`: The agent speaks each provider's own wire format
 *     ('native') and lists the providers it knows, and the one asked for is not among them: it
 *     would be told only the name, and fail inside the task. 'detail' names the agent, the provider
 *     and the ones it knows. - `VAULT_LOCKED`: The vault cannot be read, so this question cannot be
 *     answered yet. NOT a missing credential: the one thing that helps is unlocking, and telling
 *     somebody to store a secret they already have is the instruction that cannot help them. -
 *     `CREDENTIAL_MISSING`: The vault is readable and holds nothing under the name this run would
 *     look for. 'credential' names it. - `CREDENTIAL_UNUSABLE`: Something is stored and cannot be
 *     brokered - the wrong kind for this provider. 'detail' says what. - `UNKNOWN_DESTINATION`: A
 *     credential the project or the run names is for a destination nobody declared here, or the run
 *     points one of the project's elsewhere. 'credential' names it; 'detail' says whether the
 *     project or the run named it. Start refuses the same case with NoSuchDestination, before
 *     anything is launched. - `AUTHORIZATION_NEEDED`: A credential the project or the run names is
 *     one a person grants (oauth-device, oauth-code), and nobody has granted it. 'credential' names
 *     the entry; 'detail' gives the command that grants it, and Authorize is how an interface
 *     grants it. Start refuses an unattended or agent run for it; a shell starts with a warning. A
 *     grant that ended at the service is not seen here: it is found when spent. -
 *     `HOST_SERVICES_NEED_A_GATE`: The start would have no gate (noGate), and the project declares
 *     host services, which a task reaches at the gate's address. 'detail' names them. Start refuses
 *     the same case before anything is created. - `ALL_REPOSITORIES_REFUSED`: allRepositories was
 *     asked beside an option that names one repository or its gate: repository, branch or noGate.
 *     'detail' names them, in the words Start refuses with (exitCode 64). - `READ_ONLY_REFUSED`:
 *     readOnly was asked beside an option it cannot go with: allRepositories, branch, from, noGate
 *     or upstream. 'detail' names them, in the words Start refuses with (exitCode 64). -
 *     `LANDED_REFUSED`: fromLanded names work the task cannot start on: none that landed in this
 *     repository, several branches with none named, another commit than the one pinned, or an
 *     option it cannot go with. 'detail' says which, in the words Start refuses with (exitCode 64,
 *     or 65 for a commit that moved). - `PULL_REQUEST_REFUSED`: goesOnIn names a pull request the
 *     task cannot go on in, or stands beside an option it cannot go with. 'detail' says why, in the
 *     words Start refuses with (exitCode 64, or 65 for one that ended or moved). - `GIVEN_REFUSED`:
 *     given holds a name that is no file's, more than 16 files, one over 1 MiB, or more than one
 *     message carries. 'detail' says which, in the words Start refuses with (exitCode 64). -
 *     `EFFORT_REFUSED`: effort names a value the agent does not list in its efforts, or the agent
 *     lists none. 'detail' names the agent and the values it takes, in the words Start refuses with
 *     (exitCode 64). - `SUBAGENTS_REFUSED`: project.yml's limits.subagents, or the repository's,
 *     asks the agent for more subagents at the same time than its definition says it can enforce.
 *     'detail' names the agent and where the number came from, in the words Start refuses with
 *     (exitCode 64). - `MODEL_REFUSED`: The model the start would settle - the repository's
 *     porelo.yml's or project.yml's for the provider - is one the agent cannot take: its definition
 *     declares no model flag. 'detail' names the model and the file. Start refuses the same case
 *     before anything is created (exitCode 2). - `SETTINGS_NOT_ALLOWED`: In 'default', the
 *     repository's porelo.yml, or the person's .porelo.yml beside it, sets something other than the
 *     project does, its image among it, and this machine has not allowed exactly that; or, in a
 *     project written on this machine, the repository's porelo.yml, which nobody signs, adds a base
 *     image, a line or a variable to the image that this machine has not allowed. settingsToAllow
 *     lists what is new, changed or removed since the last allowance (the first time, all of it);
 *     settingsHash names the whole state asked for now. AllowSettings with that hash allows it, and
 *     asking again answers READY until the files ask for something else. Start refuses the same
 *     case, and asks in a terminal. - `SETTINGS_UNSIGNED`: In an organization's project, a commit
 *     that changed the repository's porelo.yml is not signed by a project admin or a developer with
 *     access to that repository. 'file' and 'commit' name it, 'detail' says it in words; a history
 *     rewritten under the change this machine took last is refused the same way, with 'commit' "".
 *     Nothing here can allow it: a person signs with their own commit. - `HOST_UNREAD`:
 *     /etc/porelo-host holds a host.yml the installation's kind cannot be read from (not root's
 *     alone, not YAML, or no installation local or host), or the directory's owner and mode cannot
 *     be read, so whether this machine is a host cannot be said; the directory without host.yml is
 *     no host. 'detail' names the file and why. Answered whatever else would be; Start refuses
 *     every start the same way (exitCode 65). - `SOURCES_REFUSED`: A source - chosen, or a subtree
 *     of the repository's checkout - cannot take part. 'sources' says which and why. Start refuses
 *     the same case as SourcesRefused. - `CHECKOUT_REFUSED`: The new checkout cannot be made where
 *     'checkout' says. 'checkoutReason' says why. Start refuses the same case as CheckoutRefused. -
 *     `MEMORY_SHORT`: On a host where each person has a memory bound, too little of it is free for
 *     one more task. 'detail' says how much the person may use, how much is in use and how much is
 *     free. Stopping a task helps. Wherever Start would refuse with reason memory_short (exitCode
 *     75), this is answered before every other obstacle; what Start refuses before it looks at the
 *     memory, as with HOST_UNREAD, keeps its own answer. - `RUNTIME_UNAVAILABLE`: The runtime the
 *     project asks for cannot run a task here: it is missing, unreadable, older than this Porelo
 *     accepts, not to be trusted or being taken out, or a task's bounds cannot be set under it.
 *     'detail' says which, and the command that helps where one does. - `ONLINE_REFUSED`: online
 *     was asked and the task cannot be online: its repository is not one of 'default', there is
 *     neither a configured central forge nor an origin, the task is brought back, the machine is a
 *     host with its own forge, or online stands beside noGate, readOnly or allRepositories. Also,
 *     for a guarded start too, when the checkout's own files set security_class. 'detail' says
 *     which, in the words Start refuses with (exitCode 64). - `FORGE_CREDENTIAL_MISSING`: No
 *     credential of the person's answers what the task will need at its forge: PUSH for an online
 *     start, REVIEW for one at a pull request, both for one that is both, the first one missing
 *     named. A guarded start from a checkout at no pull request needs none, nor does a central
 *     repository that is a folder of this machine. missingForgeCredential says which and the
 *     command that helps. Read from this machine's records alone, so one missing for fetching alone
 *     does not hold a start back here. SIGNING_KEY_MISSING is answered before it. Start refuses the
 *     same case with reason credential_refused (exitCode 69). - `SIGNING_KEY_MISSING`: An online
 *     start, and the person's ssh agent holds no Ed25519 key; a key of another type does not count.
 *     addKeyCommand adds one. Start refuses the same case with reason certification_refused
 *     (exitCode 65).
 * @param agent The agent this was answered for. "" when none was settled.
 * @param provider The provider serving it. "" when the agent is not brokered, or none was settled.
 * @param credential The vault key this run would look for. "" when the question never got that far.
 *     The name ACTUALLY looked for, not the one that ought to apply: a vault written before
 *     credentials were keyed by provider still answers under the agent's own name, so this can be
 *     either. Render this, not a name of your own composing - otherwise the sentence on screen
 *     names a key that would be right in a vault the person does not have.
 * @param storeCommand What to run ON THAT MACHINE to store it, as arguments, with
 *     CREDENTIAL_MISSING. Empty otherwise. Answered here rather than joined together from
 *     Providers() by a client: it is a string this already builds, and a second place that builds
 *     it is a second place it can drift.
 * @param importCommand What to run ON THAT MACHINE to copy the API key the agent already holds into
 *     the vault, as arguments, with CREDENTIAL_MISSING. Empty otherwise, also for an agent found
 *     signed in with a subscription, whose sign-in is never copied: the person signs in for Porelo
 *     instead. Offer it before storeCommand, since nothing has to be retyped.
 * @param agentSource Where the agent was named: FLAG, PROJECT (the repository's own agent in the
 *     project file), SIGNED_IN (the one agent found signed in) or ONLY_ONE. "" when none was
 *     settled. Show an unknown one as it comes.
 * @param agentFoundIn Where its sign-in was found, an absolute path on that machine. "" when none
 *     was.
 * @param signedIn With SEVERAL_AGENTS: the agents found signed in, for a choice to put first. No
 *     client reads detail for them.
 * @param loginCommand What to run ON THAT MACHINE to sign the agent in, as arguments. Empty where
 *     there is nothing to run.
 * @param detail Prose for a person, always set. Never parsed.
 * @param host With UNKNOWN_HOST_KEY: the host, spelled exactly as TrustHostKey wants it - with its
 *     port off port 22. "" otherwise.
 * @param hostKeys With UNKNOWN_HOST_KEY: what that host offers right now. Empty otherwise.
 * @param settingsToAllow With SETTINGS_NOT_ALLOWED: what is to be allowed, in the order porelo.yml
 *     writes it. Empty otherwise.
 * @param settingsHash With SETTINGS_NOT_ALLOWED: the SHA-256, hex, over settingsToAllow exactly as
 *     answered; what AllowSettings takes. "" otherwise.
 * @param file With SETTINGS_UNSIGNED: the file, relative to the repository ("porelo.yml"). ""
 *     otherwise.
 * @param commit With SETTINGS_UNSIGNED: the commit that changed it unsigned, full hash. ""
 *     otherwise.
 * @param sources One check for each source: for a call with sources, one entry for each of them in
 *     the call's order, two that share a directory included; otherwise one for each subtree of the
 *     repository's checkout and, beside subtrees, for each submodule, by directory. Empty for a
 *     guarded start in a checkout, whose subtrees' repositories get nothing, for a start on one
 *     repository without subtrees, and where the question never got that far. Nothing is fetched or
 *     made, so a chosen repository's submodule is found by Start alone.
 * @param checkoutReason With CHECKOUT_REFUSED.
 * @param target Where the task's work would go. Set as soon as the repository is settled, whatever
 *     the outcome; absent before, for noGate, readOnly and allRepositories, and in an offline
 *     project.
 * @param missingForgeCredential With FORGE_CREDENTIAL_MISSING.
 * @param addKeyCommand With SIGNING_KEY_MISSING: what to run ON THAT MACHINE to add a key, as
 *     arguments. Empty otherwise.
 * @param runtimeNotice There only for a start whose task would count as weaker, while this account
 *     was not yet told what a task of this runtime lacks. The daemon that runs the tasks keeps what
 *     was said, for each runtime with the set of protections it lacks; another set is said again. A
 *     client shows it and passes its id with the start, and a start that goes ahead records it. A
 *     start without it goes ahead too and leaves the notice to be said. The command line gives the
 *     notice itself.
 */
public record CanStartAnswer(
        boolean ready,
        List<MissingCredential> missing,
        String outcome,
        String agent,
        String provider,
        String credential,
        List<String> storeCommand,
        List<String> importCommand,
        String agentSource,
        String agentFoundIn,
        List<String> signedIn,
        List<String> loginCommand,
        String detail,
        String host,
        List<HostKey> hostKeys,
        List<SettingToAllow> settingsToAllow,
        String settingsHash,
        String file,
        String commit,
        List<SourceCheck> sources,
        @Nullable String checkoutReason,
        @Nullable WorkTarget target,
        @Nullable MissingForgeCredential missingForgeCredential,
        List<String> addKeyCommand,
        @Nullable RuntimeNotice runtimeNotice)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CanStartAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean ready = members_.required("ready", Shapes.TRUTH);
                        final List<MissingCredential> missing =
                                members_.required("missing", Shapes.list(MissingCredential.SHAPE));
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String provider = members_.required("provider", Shapes.TEXT);
                        final String credential = members_.required("credential", Shapes.TEXT);
                        final List<String> storeCommand =
                                members_.required("storeCommand", Shapes.list(Shapes.TEXT));
                        final List<String> importCommand =
                                members_.required("importCommand", Shapes.list(Shapes.TEXT));
                        final String agentSource = members_.required("agentSource", Shapes.TEXT);
                        final String agentFoundIn = members_.required("agentFoundIn", Shapes.TEXT);
                        final List<String> signedIn =
                                members_.required("signedIn", Shapes.list(Shapes.TEXT));
                        final List<String> loginCommand =
                                members_.required("loginCommand", Shapes.list(Shapes.TEXT));
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final String host = members_.required("host", Shapes.TEXT);
                        final List<HostKey> hostKeys =
                                members_.required("hostKeys", Shapes.list(HostKey.SHAPE));
                        final List<SettingToAllow> settingsToAllow =
                                members_.required(
                                        "settingsToAllow", Shapes.list(SettingToAllow.SHAPE));
                        final String settingsHash = members_.required("settingsHash", Shapes.TEXT);
                        final String file = members_.required("file", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final List<SourceCheck> sources =
                                members_.required("sources", Shapes.list(SourceCheck.SHAPE));
                        final String checkoutReason =
                                members_.optional("checkoutReason", Shapes.TEXT);
                        final WorkTarget target = members_.optional("target", WorkTarget.SHAPE);
                        final MissingForgeCredential missingForgeCredential =
                                members_.optional(
                                        "missingForgeCredential", MissingForgeCredential.SHAPE);
                        final List<String> addKeyCommand =
                                members_.required("addKeyCommand", Shapes.list(Shapes.TEXT));
                        final RuntimeNotice runtimeNotice =
                                members_.optional("runtimeNotice", RuntimeNotice.SHAPE);
                        if (!members_.sound()
                                || ready == null
                                || missing == null
                                || outcome == null
                                || agent == null
                                || provider == null
                                || credential == null
                                || storeCommand == null
                                || importCommand == null
                                || agentSource == null
                                || agentFoundIn == null
                                || signedIn == null
                                || loginCommand == null
                                || detail == null
                                || host == null
                                || hostKeys == null
                                || settingsToAllow == null
                                || settingsHash == null
                                || file == null
                                || commit == null
                                || sources == null
                                || addKeyCommand == null) {
                            return null;
                        }
                        return new CanStartAnswer(
                                ready,
                                missing,
                                outcome,
                                agent,
                                provider,
                                credential,
                                storeCommand,
                                importCommand,
                                agentSource,
                                agentFoundIn,
                                signedIn,
                                loginCommand,
                                detail,
                                host,
                                hostKeys,
                                settingsToAllow,
                                settingsHash,
                                file,
                                commit,
                                sources,
                                checkoutReason,
                                target,
                                missingForgeCredential,
                                addKeyCommand,
                                runtimeNotice);
                    });

    /** Refuses a missing member and copies the lists. */
    public CanStartAnswer {
        missing = List.copyOf(missing);
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(provider, "provider");
        Objects.requireNonNull(credential, "credential");
        storeCommand = List.copyOf(storeCommand);
        importCommand = List.copyOf(importCommand);
        Objects.requireNonNull(agentSource, "agentSource");
        Objects.requireNonNull(agentFoundIn, "agentFoundIn");
        signedIn = List.copyOf(signedIn);
        loginCommand = List.copyOf(loginCommand);
        Objects.requireNonNull(detail, "detail");
        Objects.requireNonNull(host, "host");
        hostKeys = List.copyOf(hostKeys);
        settingsToAllow = List.copyOf(settingsToAllow);
        Objects.requireNonNull(settingsHash, "settingsHash");
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(commit, "commit");
        sources = List.copyOf(sources);
        addKeyCommand = List.copyOf(addKeyCommand);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CanStartAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("ready", this.ready);
        document.put("missing", Shapes.each(this.missing, each1 -> each1.toDocument()));
        document.put("outcome", this.outcome);
        document.put("agent", this.agent);
        document.put("provider", this.provider);
        document.put("credential", this.credential);
        document.put("storeCommand", this.storeCommand);
        document.put("importCommand", this.importCommand);
        document.put("agentSource", this.agentSource);
        document.put("agentFoundIn", this.agentFoundIn);
        document.put("signedIn", this.signedIn);
        document.put("loginCommand", this.loginCommand);
        document.put("detail", this.detail);
        document.put("host", this.host);
        document.put("hostKeys", Shapes.each(this.hostKeys, each1 -> each1.toDocument()));
        document.put(
                "settingsToAllow", Shapes.each(this.settingsToAllow, each1 -> each1.toDocument()));
        document.put("settingsHash", this.settingsHash);
        document.put("file", this.file);
        document.put("commit", this.commit);
        document.put("sources", Shapes.each(this.sources, each1 -> each1.toDocument()));
        if (this.checkoutReason != null) {
            document.put("checkoutReason", this.checkoutReason);
        }
        if (this.target != null) {
            document.put("target", this.target.toDocument());
        }
        if (this.missingForgeCredential != null) {
            document.put("missingForgeCredential", this.missingForgeCredential.toDocument());
        }
        document.put("addKeyCommand", this.addKeyCommand);
        if (this.runtimeNotice != null) {
            document.put("runtimeNotice", this.runtimeNotice.toDocument());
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
                .ready(this.ready)
                .missing(this.missing)
                .outcome(this.outcome)
                .agent(this.agent)
                .provider(this.provider)
                .credential(this.credential)
                .storeCommand(this.storeCommand)
                .importCommand(this.importCommand)
                .agentSource(this.agentSource)
                .agentFoundIn(this.agentFoundIn)
                .signedIn(this.signedIn)
                .loginCommand(this.loginCommand)
                .detail(this.detail)
                .host(this.host)
                .hostKeys(this.hostKeys)
                .settingsToAllow(this.settingsToAllow)
                .settingsHash(this.settingsHash)
                .file(this.file)
                .commit(this.commit)
                .sources(this.sources)
                .checkoutReason(this.checkoutReason)
                .target(this.target)
                .missingForgeCredential(this.missingForgeCredential)
                .addKeyCommand(this.addKeyCommand)
                .runtimeNotice(this.runtimeNotice);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CanStartAnswer[ready, missing, outcome, agent, provider, credential, storeCommand,"
                   + " importCommand, agentSource, agentFoundIn, signedIn, loginCommand, detail,"
                   + " host, hostKeys, settingsToAllow, settingsHash, file, commit, sources,"
                   + " checkoutReason, target, missingForgeCredential, addKeyCommand,"
                   + " runtimeNotice]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean ready;
        private @Nullable List<MissingCredential> missing;
        private @Nullable String outcome;
        private @Nullable String agent;
        private @Nullable String provider;
        private @Nullable String credential;
        private @Nullable List<String> storeCommand;
        private @Nullable List<String> importCommand;
        private @Nullable String agentSource;
        private @Nullable String agentFoundIn;
        private @Nullable List<String> signedIn;
        private @Nullable List<String> loginCommand;
        private @Nullable String detail;
        private @Nullable String host;
        private @Nullable List<HostKey> hostKeys;
        private @Nullable List<SettingToAllow> settingsToAllow;
        private @Nullable String settingsHash;
        private @Nullable String file;
        private @Nullable String commit;
        private @Nullable List<SourceCheck> sources;
        private @Nullable String checkoutReason;
        private @Nullable WorkTarget target;
        private @Nullable MissingForgeCredential missingForgeCredential;
        private @Nullable List<String> addKeyCommand;
        private @Nullable RuntimeNotice runtimeNotice;

        private Builder() {}

        /**
         * Sets ready.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ready(final boolean value) {
            this.ready = value;
            return this;
        }

        /**
         * Sets missing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder missing(final List<MissingCredential> value) {
            this.missing = value;
            return this;
        }

        /**
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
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
         * Sets provider.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder provider(final String value) {
            this.provider = value;
            return this;
        }

        /**
         * Sets credential.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder credential(final String value) {
            this.credential = value;
            return this;
        }

        /**
         * Sets storeCommand.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder storeCommand(final List<String> value) {
            this.storeCommand = value;
            return this;
        }

        /**
         * Sets importCommand.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder importCommand(final List<String> value) {
            this.importCommand = value;
            return this;
        }

        /**
         * Sets agentSource.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agentSource(final String value) {
            this.agentSource = value;
            return this;
        }

        /**
         * Sets agentFoundIn.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agentFoundIn(final String value) {
            this.agentFoundIn = value;
            return this;
        }

        /**
         * Sets signedIn.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder signedIn(final List<String> value) {
            this.signedIn = value;
            return this;
        }

        /**
         * Sets loginCommand.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder loginCommand(final List<String> value) {
            this.loginCommand = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets host.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder host(final String value) {
            this.host = value;
            return this;
        }

        /**
         * Sets hostKeys.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hostKeys(final List<HostKey> value) {
            this.hostKeys = value;
            return this;
        }

        /**
         * Sets settingsToAllow.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder settingsToAllow(final List<SettingToAllow> value) {
            this.settingsToAllow = value;
            return this;
        }

        /**
         * Sets settingsHash.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder settingsHash(final String value) {
            this.settingsHash = value;
            return this;
        }

        /**
         * Sets file.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder file(final String value) {
            this.file = value;
            return this;
        }

        /**
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
            return this;
        }

        /**
         * Sets sources.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sources(final List<SourceCheck> value) {
            this.sources = value;
            return this;
        }

        /**
         * Sets checkoutReason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder checkoutReason(final @Nullable String value) {
            this.checkoutReason = value;
            return this;
        }

        /**
         * Sets target.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder target(final @Nullable WorkTarget value) {
            this.target = value;
            return this;
        }

        /**
         * Sets missingForgeCredential.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder missingForgeCredential(final @Nullable MissingForgeCredential value) {
            this.missingForgeCredential = value;
            return this;
        }

        /**
         * Sets addKeyCommand.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder addKeyCommand(final List<String> value) {
            this.addKeyCommand = value;
            return this;
        }

        /**
         * Sets runtimeNotice.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder runtimeNotice(final @Nullable RuntimeNotice value) {
            this.runtimeNotice = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CanStartAnswer build() {
            return new CanStartAnswer(
                    Objects.requireNonNull(this.ready, "ready"),
                    Objects.requireNonNull(this.missing, "missing"),
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.provider, "provider"),
                    Objects.requireNonNull(this.credential, "credential"),
                    Objects.requireNonNull(this.storeCommand, "storeCommand"),
                    Objects.requireNonNull(this.importCommand, "importCommand"),
                    Objects.requireNonNull(this.agentSource, "agentSource"),
                    Objects.requireNonNull(this.agentFoundIn, "agentFoundIn"),
                    Objects.requireNonNull(this.signedIn, "signedIn"),
                    Objects.requireNonNull(this.loginCommand, "loginCommand"),
                    Objects.requireNonNull(this.detail, "detail"),
                    Objects.requireNonNull(this.host, "host"),
                    Objects.requireNonNull(this.hostKeys, "hostKeys"),
                    Objects.requireNonNull(this.settingsToAllow, "settingsToAllow"),
                    Objects.requireNonNull(this.settingsHash, "settingsHash"),
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.sources, "sources"),
                    this.checkoutReason,
                    this.target,
                    this.missingForgeCredential,
                    Objects.requireNonNull(this.addKeyCommand, "addKeyCommand"),
                    this.runtimeNotice);
        }
    }
}
