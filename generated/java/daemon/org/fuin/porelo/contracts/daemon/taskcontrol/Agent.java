package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.AdapterServiceDescribed;
import org.jspecify.annotations.Nullable;

/**
 * An agent binary installed on this machine.
 *
 * @param name Name the binary calls itself by, which is what Start takes.
 * @param label Human-readable name.
 * @param binary The command it runs inside the container.
 * @param version The build this agent pins, from its own manifest, or "" when it pins none. NOT
 *     what the binary answers if asked its version: nothing here executes it to find out, so two
 *     machines showing the same value are running the same declared build.
 * @param from Where the binary was found.
 * @param services The services its describe names, each with its contract, version and functions.
 * @param found What the agent finds of itself on this machine, and presence only: SIGNED_IN,
 *     NOT_SIGNED_IN or CANNOT_SAY, which an agent built before it can be asked answers and is never
 *     not signed in. It and the fields after it are as the reading before this call found them: the
 *     daemon reads them when the agent's program is new or changed and again in the background
 *     after an answer, at most once in 10 seconds (under the polling factor), so a sign-in shows
 *     within about 10 seconds and one call.
 * @param foundProvider The provider it was found signed in to, or "".
 * @param foundPaths The paths found, its command on this account's PATH included.
 * @param foundVia How it was found SIGNED_IN where not by sign-in files of its own: "vault" when
 *     the vault holds the credential a start of it takes, for foundProvider, as the start judges
 *     it. Absent when its own sign-in files were found. A shut vault is CANNOT_SAY, never
 *     NOT_SIGNED_IN. A client starting this agent passes foundProvider as the start's provider: it
 *     may not be the default.
 * @param efforts The reasoning efforts this agent takes, in its definition's order, as Start's
 *     effort takes them. Empty for an agent whose definition declares none: it takes no effort. An
 *     older daemon omits it, and a client takes that as empty.
 * @param modelFlag The flag its definition declares for a model, which Start's model is passed
 *     with. Absent for an agent that takes no model: Start refuses a model for it, so a client
 *     orders none.
 * @param canLogIn How this agent logs itself in, as arguments to its own binary, and where that is
 *     described. Declared by the agent, never guessed here: some agents open a browser and some
 *     print a link and a code, and only the second kind works on a machine somebody reaches over
 *     ssh. A client runs these in a TERMINAL on that machine - the login writes into the agent's
 *     own config directory, and 'porelo vault import &lt;agent&gt;' then takes what it wrote into
 *     the vault. canLogIn is false for most agents: one whose credential is an API key has nothing
 *     to log in to, and the manifest saying nothing is how it says so.
 * @param loginCommand What to run ON THAT MACHINE, in a terminal, to log this agent in. Empty when
 *     it cannot. Answered rather than composed by a client: a client that spells out 'porelo vault
 *     login &lt;agent&gt;' is right until the day that verb moves, and then every client is wrong
 *     at once.
 * @param loginArguments What that command will run inside its throwaway container - the agent's own
 *     binary and whatever it declared. Shown so a person can see what they are about to start;
 *     running it is loginCommand's business, not a client's.
 * @param loginDocumentation Where that login is described, or "". Worth reading BEFORE running one
 *     on a remote machine.
 * @param loginFlow How its sign-in works: "paste-code", "device-code" or "loopback". Absent when
 *     the definition names none. A loopback sign-in is refused over SSH, before its container
 *     starts.
 * @param allowedDomains Hosts this agent needs, added to a task's egress on top of the project's
 *     own.
 * @param refusedDomains Hosts this agent declares and is deliberately NOT given. Not the same as
 *     absent from allowedDomains: these were asked for and refused on purpose, which is worth
 *     showing beside what was granted rather than leaving as a silence.
 * @param artifacts What this agent fetches when its image is built, each with the digest that pins
 *     it. Empty is a real state and not a gap: an agent that writes its tool into the image fetches
 *     nothing, so it has a pinned version and no digest at all.
 * @param commitsAs The identity this agent's commits carry, from its own manifest. This is what
 *     tells a person looking at a commit whether an agent or a person wrote it, and it is what the
 *     pre-push guard on an operator's own checkout matches on.
 */
public record Agent(
        String name,
        String label,
        String binary,
        String version,
        String from,
        List<AdapterServiceDescribed> services,
        String found,
        String foundProvider,
        List<String> foundPaths,
        @Nullable String foundVia,
        @Nullable List<String> efforts,
        @Nullable String modelFlag,
        boolean canLogIn,
        List<String> loginCommand,
        List<String> loginArguments,
        String loginDocumentation,
        @Nullable String loginFlow,
        List<String> allowedDomains,
        List<String> refusedDomains,
        List<InstallArtifact> artifacts,
        GitIdentity commitsAs)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Agent> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String label = members_.required("label", Shapes.TEXT);
                        final String binary = members_.required("binary", Shapes.TEXT);
                        final String version = members_.required("version", Shapes.TEXT);
                        final String from = members_.required("from", Shapes.TEXT);
                        final List<AdapterServiceDescribed> services =
                                members_.required(
                                        "services", Shapes.list(AdapterServiceDescribed.SHAPE));
                        final String found = members_.required("found", Shapes.TEXT);
                        final String foundProvider =
                                members_.required("foundProvider", Shapes.TEXT);
                        final List<String> foundPaths =
                                members_.required("foundPaths", Shapes.list(Shapes.TEXT));
                        final String foundVia = members_.optional("foundVia", Shapes.TEXT);
                        final List<String> efforts =
                                members_.optional("efforts", Shapes.list(Shapes.TEXT));
                        final String modelFlag = members_.optional("modelFlag", Shapes.TEXT);
                        final Boolean canLogIn = members_.required("canLogIn", Shapes.TRUTH);
                        final List<String> loginCommand =
                                members_.required("loginCommand", Shapes.list(Shapes.TEXT));
                        final List<String> loginArguments =
                                members_.required("loginArguments", Shapes.list(Shapes.TEXT));
                        final String loginDocumentation =
                                members_.required("loginDocumentation", Shapes.TEXT);
                        final String loginFlow = members_.optional("loginFlow", Shapes.TEXT);
                        final List<String> allowedDomains =
                                members_.required("allowedDomains", Shapes.list(Shapes.TEXT));
                        final List<String> refusedDomains =
                                members_.required("refusedDomains", Shapes.list(Shapes.TEXT));
                        final List<InstallArtifact> artifacts =
                                members_.required("artifacts", Shapes.list(InstallArtifact.SHAPE));
                        final GitIdentity commitsAs =
                                members_.required("commitsAs", GitIdentity.SHAPE);
                        if (!members_.sound()
                                || name == null
                                || label == null
                                || binary == null
                                || version == null
                                || from == null
                                || services == null
                                || found == null
                                || foundProvider == null
                                || foundPaths == null
                                || canLogIn == null
                                || loginCommand == null
                                || loginArguments == null
                                || loginDocumentation == null
                                || allowedDomains == null
                                || refusedDomains == null
                                || artifacts == null
                                || commitsAs == null) {
                            return null;
                        }
                        return new Agent(
                                name,
                                label,
                                binary,
                                version,
                                from,
                                services,
                                found,
                                foundProvider,
                                foundPaths,
                                foundVia,
                                efforts,
                                modelFlag,
                                canLogIn,
                                loginCommand,
                                loginArguments,
                                loginDocumentation,
                                loginFlow,
                                allowedDomains,
                                refusedDomains,
                                artifacts,
                                commitsAs);
                    });

    /** Refuses a missing member and copies the lists. */
    public Agent {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(binary, "binary");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(from, "from");
        services = List.copyOf(services);
        Objects.requireNonNull(found, "found");
        Objects.requireNonNull(foundProvider, "foundProvider");
        foundPaths = List.copyOf(foundPaths);
        efforts = efforts == null ? null : List.copyOf(efforts);
        loginCommand = List.copyOf(loginCommand);
        loginArguments = List.copyOf(loginArguments);
        Objects.requireNonNull(loginDocumentation, "loginDocumentation");
        allowedDomains = List.copyOf(allowedDomains);
        refusedDomains = List.copyOf(refusedDomains);
        artifacts = List.copyOf(artifacts);
        Objects.requireNonNull(commitsAs, "commitsAs");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Agent> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("label", this.label);
        document.put("binary", this.binary);
        document.put("version", this.version);
        document.put("from", this.from);
        document.put("services", Shapes.each(this.services, each1 -> each1.toDocument()));
        document.put("found", this.found);
        document.put("foundProvider", this.foundProvider);
        document.put("foundPaths", this.foundPaths);
        if (this.foundVia != null) {
            document.put("foundVia", this.foundVia);
        }
        if (this.efforts != null) {
            document.put("efforts", this.efforts);
        }
        if (this.modelFlag != null) {
            document.put("modelFlag", this.modelFlag);
        }
        document.put("canLogIn", this.canLogIn);
        document.put("loginCommand", this.loginCommand);
        document.put("loginArguments", this.loginArguments);
        document.put("loginDocumentation", this.loginDocumentation);
        if (this.loginFlow != null) {
            document.put("loginFlow", this.loginFlow);
        }
        document.put("allowedDomains", this.allowedDomains);
        document.put("refusedDomains", this.refusedDomains);
        document.put("artifacts", Shapes.each(this.artifacts, each1 -> each1.toDocument()));
        document.put("commitsAs", this.commitsAs.toDocument());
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
                .version(this.version)
                .from(this.from)
                .services(this.services)
                .found(this.found)
                .foundProvider(this.foundProvider)
                .foundPaths(this.foundPaths)
                .foundVia(this.foundVia)
                .efforts(this.efforts)
                .modelFlag(this.modelFlag)
                .canLogIn(this.canLogIn)
                .loginCommand(this.loginCommand)
                .loginArguments(this.loginArguments)
                .loginDocumentation(this.loginDocumentation)
                .loginFlow(this.loginFlow)
                .allowedDomains(this.allowedDomains)
                .refusedDomains(this.refusedDomains)
                .artifacts(this.artifacts)
                .commitsAs(this.commitsAs);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Agent[name, label, binary, version, from, services, found, foundProvider,"
                   + " foundPaths, foundVia, efforts, modelFlag, canLogIn, loginCommand,"
                   + " loginArguments, loginDocumentation, loginFlow, allowedDomains,"
                   + " refusedDomains, artifacts, commitsAs]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String label;
        private @Nullable String binary;
        private @Nullable String version;
        private @Nullable String from;
        private @Nullable List<AdapterServiceDescribed> services;
        private @Nullable String found;
        private @Nullable String foundProvider;
        private @Nullable List<String> foundPaths;
        private @Nullable String foundVia;
        private @Nullable List<String> efforts;
        private @Nullable String modelFlag;
        private @Nullable Boolean canLogIn;
        private @Nullable List<String> loginCommand;
        private @Nullable List<String> loginArguments;
        private @Nullable String loginDocumentation;
        private @Nullable String loginFlow;
        private @Nullable List<String> allowedDomains;
        private @Nullable List<String> refusedDomains;
        private @Nullable List<InstallArtifact> artifacts;
        private @Nullable GitIdentity commitsAs;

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
         * Sets version.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder version(final String value) {
            this.version = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final String value) {
            this.from = value;
            return this;
        }

        /**
         * Sets services.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder services(final List<AdapterServiceDescribed> value) {
            this.services = value;
            return this;
        }

        /**
         * Sets found.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder found(final String value) {
            this.found = value;
            return this;
        }

        /**
         * Sets foundProvider.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder foundProvider(final String value) {
            this.foundProvider = value;
            return this;
        }

        /**
         * Sets foundPaths.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder foundPaths(final List<String> value) {
            this.foundPaths = value;
            return this;
        }

        /**
         * Sets foundVia.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder foundVia(final @Nullable String value) {
            this.foundVia = value;
            return this;
        }

        /**
         * Sets efforts.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder efforts(final @Nullable List<String> value) {
            this.efforts = value;
            return this;
        }

        /**
         * Sets modelFlag.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder modelFlag(final @Nullable String value) {
            this.modelFlag = value;
            return this;
        }

        /**
         * Sets canLogIn.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder canLogIn(final boolean value) {
            this.canLogIn = value;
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
         * Sets loginArguments.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder loginArguments(final List<String> value) {
            this.loginArguments = value;
            return this;
        }

        /**
         * Sets loginDocumentation.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder loginDocumentation(final String value) {
            this.loginDocumentation = value;
            return this;
        }

        /**
         * Sets loginFlow.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder loginFlow(final @Nullable String value) {
            this.loginFlow = value;
            return this;
        }

        /**
         * Sets allowedDomains.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder allowedDomains(final List<String> value) {
            this.allowedDomains = value;
            return this;
        }

        /**
         * Sets refusedDomains.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder refusedDomains(final List<String> value) {
            this.refusedDomains = value;
            return this;
        }

        /**
         * Sets artifacts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder artifacts(final List<InstallArtifact> value) {
            this.artifacts = value;
            return this;
        }

        /**
         * Sets commitsAs.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commitsAs(final GitIdentity value) {
            this.commitsAs = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Agent build() {
            return new Agent(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.label, "label"),
                    Objects.requireNonNull(this.binary, "binary"),
                    Objects.requireNonNull(this.version, "version"),
                    Objects.requireNonNull(this.from, "from"),
                    Objects.requireNonNull(this.services, "services"),
                    Objects.requireNonNull(this.found, "found"),
                    Objects.requireNonNull(this.foundProvider, "foundProvider"),
                    Objects.requireNonNull(this.foundPaths, "foundPaths"),
                    this.foundVia,
                    this.efforts,
                    this.modelFlag,
                    Objects.requireNonNull(this.canLogIn, "canLogIn"),
                    Objects.requireNonNull(this.loginCommand, "loginCommand"),
                    Objects.requireNonNull(this.loginArguments, "loginArguments"),
                    Objects.requireNonNull(this.loginDocumentation, "loginDocumentation"),
                    this.loginFlow,
                    Objects.requireNonNull(this.allowedDomains, "allowedDomains"),
                    Objects.requireNonNull(this.refusedDomains, "refusedDomains"),
                    Objects.requireNonNull(this.artifacts, "artifacts"),
                    Objects.requireNonNull(this.commitsAs, "commitsAs"));
        }
    }
}
