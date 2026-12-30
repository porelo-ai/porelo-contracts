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
 * What became of the start of one offer. `key` is the callerKey the planner gave Start, always the
 * offer's id, by which the task is found again in Porelo's task list and records. The task is named
 * by its container and its machine, which together open its terminal.
 *
 * @param offer The member offer.
 * @param key The callerKey Start was given; equal to `offer`.
 * @param state starting: Start was called and has not answered yet. started: Porelo started the
 *     task, `container` and `machine` are present. waiting: Porelo cannot start now and the planner
 *     asks again by itself, nothing was made and nothing is lost; `waitsOn` says for what. refused:
 *     Porelo refused, or the planner starts no task of the offer (NotStartedByPlanner); `refusal`
 *     has its name, parameters and words, and the planner does not ask again. A waiting start that
 *     was pressed for, or that of the person's assistant, ends with the planner's restart and is
 *     pressed for again; the planner gives back the keys of such a press when it ends.
 * @param container The started task's container name, present with started.
 * @param machine The machine the task runs on, present with started.
 * @param waitsOn Present with waiting. vaultLocked: the Porelo-Vault is locked, so unlock it.
 *     startsHeld: the account's unattended starts are held and the person lifts the hold in Porelo.
 *     noCertifiedKey: the stock of keys for the run (or for this pressed start) is used up, so the
 *     person certifies more in Porelo. notReleased: keys are left in that stock, but the release of
 *     none names the task's repository, or the whole project for a task that reads every
 *     repository, so the person releases it in Porelo; the run's or the plan's stock
 *     `releaseRepositories` says what the release has to name. conversationUnreachable: the plan's
 *     chat cannot be reached now, which passes by itself; the project's `planHeld` says why in
 *     Porelo's words. functionNotOffered: this machine's Porelo no longer offers a function the
 *     work needs, `functions` names each; nothing was taken, and the planner goes on by itself once
 *     they are offered. memoryShort: Porelo refused the start because too little of the person's
 *     memory on the host is free; nothing was made, the planner asks again by itself, and the
 *     project's `planHeld` says why in Porelo's words. Stopping a task helps. signInNeeded: Porelo
 *     answered SignInNeeded, since the agent `signInAgent` names has no sign-in on this machine for
 *     the provider of its model, one for another provider not counting; the person signs it in,
 *     nothing was made, and the planner asks again by itself.
 * @param signInAgent Present exactly with signInNeeded: the agent that needs the sign-in, by the
 *     name Porelo's Start names it.
 * @param functions Present exactly with functionNotOffered: each function the work needs and this
 *     machine's Porelo does not offer, once, by the name Porelo's contract gives it, such as Gate;
 *     at least one. A reader shows a name it does not know.
 * @param refusal What a Start was refused with, kept as given; the planner judges no name of
 *     Porelo's. The planner's own refusal of an offer it does not start is named
 *     NotStartedByPlanner, with the right or the reason in `detail`.
 */
public record StartedTask(
        String offer,
        String key,
        String state,
        @Nullable String container,
        @Nullable String machine,
        @Nullable String waitsOn,
        @Nullable String signInAgent,
        @Nullable List<String> functions,
        @Nullable TaskRefusal refusal)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StartedTask> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String offer = members_.required("offer", Shapes.TEXT);
                        final String key = members_.required("key", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String container = members_.optional("container", Shapes.TEXT);
                        final String machine = members_.optional("machine", Shapes.TEXT);
                        final String waitsOn = members_.optional("waitsOn", Shapes.TEXT);
                        final String signInAgent = members_.optional("signInAgent", Shapes.TEXT);
                        final List<String> functions =
                                members_.optional("functions", Shapes.list(Shapes.TEXT));
                        final TaskRefusal refusal = members_.optional("refusal", TaskRefusal.SHAPE);
                        if (!members_.sound() || offer == null || key == null || state == null) {
                            return null;
                        }
                        return new StartedTask(
                                offer,
                                key,
                                state,
                                container,
                                machine,
                                waitsOn,
                                signInAgent,
                                functions,
                                refusal);
                    });

    /** Refuses a missing member and copies the lists. */
    public StartedTask {
        Objects.requireNonNull(offer, "offer");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(state, "state");
        functions = functions == null ? null : List.copyOf(functions);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StartedTask> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("offer", this.offer);
        document.put("key", this.key);
        document.put("state", this.state);
        if (this.container != null) {
            document.put("container", this.container);
        }
        if (this.machine != null) {
            document.put("machine", this.machine);
        }
        if (this.waitsOn != null) {
            document.put("waitsOn", this.waitsOn);
        }
        if (this.signInAgent != null) {
            document.put("signInAgent", this.signInAgent);
        }
        if (this.functions != null) {
            document.put("functions", this.functions);
        }
        if (this.refusal != null) {
            document.put("refusal", this.refusal.toDocument());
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
                .key(this.key)
                .state(this.state)
                .container(this.container)
                .machine(this.machine)
                .waitsOn(this.waitsOn)
                .signInAgent(this.signInAgent)
                .functions(this.functions)
                .refusal(this.refusal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StartedTask[offer, key, state, container, machine, waitsOn, signInAgent, functions,"
                   + " refusal]";
    }

    /** The words {@code state} has today; a reader passes over one it does not know. */
    public static final class StateWords {
        /** starting. */
        public static final String STARTING = "starting";

        /** started. */
        public static final String STARTED = "started";

        /** waiting. */
        public static final String WAITING = "waiting";

        /** refused. */
        public static final String REFUSED = "refused";

        private StateWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code waitsOn} has today; a reader passes over one it does not know. */
    public static final class WaitsOnWords {
        /** vaultLocked. */
        public static final String VAULT_LOCKED = "vaultLocked";

        /** startsHeld. */
        public static final String STARTS_HELD = "startsHeld";

        /** noCertifiedKey. */
        public static final String NO_CERTIFIED_KEY = "noCertifiedKey";

        /** notReleased. */
        public static final String NOT_RELEASED = "notReleased";

        /** conversationUnreachable. */
        public static final String CONVERSATION_UNREACHABLE = "conversationUnreachable";

        /** functionNotOffered. */
        public static final String FUNCTION_NOT_OFFERED = "functionNotOffered";

        /** memoryShort. */
        public static final String MEMORY_SHORT = "memoryShort";

        /** signInNeeded. */
        public static final String SIGN_IN_NEEDED = "signInNeeded";

        private WaitsOnWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String offer;
        private @Nullable String key;
        private @Nullable String state;
        private @Nullable String container;
        private @Nullable String machine;
        private @Nullable String waitsOn;
        private @Nullable String signInAgent;
        private @Nullable List<String> functions;
        private @Nullable TaskRefusal refusal;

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
         * Sets container.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder container(final @Nullable String value) {
            this.container = value;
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
         * Sets waitsOn.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder waitsOn(final @Nullable String value) {
            this.waitsOn = value;
            return this;
        }

        /**
         * Sets signInAgent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder signInAgent(final @Nullable String value) {
            this.signInAgent = value;
            return this;
        }

        /**
         * Sets functions.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder functions(final @Nullable List<String> value) {
            this.functions = value;
            return this;
        }

        /**
         * Sets refusal.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refusal(final @Nullable TaskRefusal value) {
            this.refusal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StartedTask build() {
            return new StartedTask(
                    Objects.requireNonNull(this.offer, "offer"),
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.state, "state"),
                    this.container,
                    this.machine,
                    this.waitsOn,
                    this.signInAgent,
                    this.functions,
                    this.refusal);
        }
    }
}
