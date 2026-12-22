package org.fuin.porelo.contracts.daemon.agents;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One installed agent's sign-in on this machine.
 *
 * @param agent The agent, as Agents names it.
 * @param state Whether the vault holds the credential its sign-in makes, as a start reads it:
 *     SIGNED_IN, NOT_SIGNED_IN, VAULT_LOCKED (shut: unknown until it is opened, never missing) or
 *     CANNOT_SAY (its default provider cannot be used, so which credential a start needs is the
 *     start's choice).
 * @param running The container of its sign-in that runs now, from a window or a terminal; "" while
 *     one is being prepared and has no container yet. Absent when none runs.
 */
public record AgentSignIn(String agent, String state, @Nullable String running)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AgentSignIn> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String running = members_.optional("running", Shapes.TEXT);
                        if (!members_.sound() || agent == null || state == null) {
                            return null;
                        }
                        return new AgentSignIn(agent, state, running);
                    });

    /** Refuses a missing member and copies the lists. */
    public AgentSignIn {
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AgentSignIn> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("agent", this.agent);
        document.put("state", this.state);
        if (this.running != null) {
            document.put("running", this.running);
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
        return new Builder().agent(this.agent).state(this.state).running(this.running);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AgentSignIn[agent, state, running]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String agent;
        private @Nullable String state;
        private @Nullable String running;

        private Builder() {}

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
         * Sets running.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder running(final @Nullable String value) {
            this.running = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AgentSignIn build() {
            return new AgentSignIn(
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.state, "state"),
                    this.running);
        }
    }
}
