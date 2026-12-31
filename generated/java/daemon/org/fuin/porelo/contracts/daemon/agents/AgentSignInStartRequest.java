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
 * The request of AgentSignInStart.
 *
 * @param agent The agent, as Agents names it.
 * @param force Signs in although this machine's own agent directory holds an API key. Without it
 *     that is SignInRefused with ALREADY_SIGNED_IN, so the window offers ImportCredential first. A
 *     subscription sign-in there does not stop the login, since it is never copied.
 * @param remote Whether the person reaches this machine from another one. A LOOPBACK sign-in is
 *     then refused with LOOPBACK_OVER_SSH: its redirect to this machine cannot reach their browser.
 */
public record AgentSignInStartRequest(
        String agent, @Nullable Boolean force, @Nullable Boolean remote) implements WireRecord {

    /** How it is read. */
    public static final Shape<AgentSignInStartRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final Boolean force = members_.optional("force", Shapes.TRUTH);
                        final Boolean remote = members_.optional("remote", Shapes.TRUTH);
                        if (!members_.sound() || agent == null) {
                            return null;
                        }
                        return new AgentSignInStartRequest(agent, force, remote);
                    });

    /** Refuses a missing member and copies the lists. */
    public AgentSignInStartRequest {
        Objects.requireNonNull(agent, "agent");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AgentSignInStartRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("agent", this.agent);
        if (this.force != null) {
            document.put("force", this.force);
        }
        if (this.remote != null) {
            document.put("remote", this.remote);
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
        return new Builder().agent(this.agent).force(this.force).remote(this.remote);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AgentSignInStartRequest[agent, force, remote]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String agent;
        private @Nullable Boolean force;
        private @Nullable Boolean remote;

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
         * Sets force.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder force(final @Nullable Boolean value) {
            this.force = value;
            return this;
        }

        /**
         * Sets remote.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder remote(final @Nullable Boolean value) {
            this.remote = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AgentSignInStartRequest build() {
            return new AgentSignInStartRequest(
                    Objects.requireNonNull(this.agent, "agent"), this.force, this.remote);
        }
    }
}
