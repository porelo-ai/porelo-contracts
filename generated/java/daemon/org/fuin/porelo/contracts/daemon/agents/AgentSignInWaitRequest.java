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
 * The request of AgentSignInWait.
 *
 * @param agent The member agent.
 */
public record AgentSignInWaitRequest(String agent) implements WireRecord {

    /** How it is read. */
    public static final Shape<AgentSignInWaitRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String agent = members_.required("agent", Shapes.TEXT);
                        if (!members_.sound() || agent == null) {
                            return null;
                        }
                        return new AgentSignInWaitRequest(agent);
                    });

    /** Refuses a missing member and copies the lists. */
    public AgentSignInWaitRequest {
        Objects.requireNonNull(agent, "agent");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AgentSignInWaitRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("agent", this.agent);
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
        return new Builder().agent(this.agent);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AgentSignInWaitRequest[agent]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String agent;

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AgentSignInWaitRequest build() {
            return new AgentSignInWaitRequest(Objects.requireNonNull(this.agent, "agent"));
        }
    }
}
