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
 * The request of Models.
 *
 * @param provider The provider, by the name Providers reports.
 * @param agent The agent the task would run, by Agents' name. Its declared models for this provider
 *     are used where the provider gives no list or the ask fails. Unknown is InvalidParameter;
 *     absent asks only the provider. An undeclared provider is ModelsFailed even if the agent names
 *     models for it.
 * @param fresh Asks the provider now rather than answering what was kept, unless it was asked
 *     within the last minute. Not honored from a task's MCP socket, which is answered what was
 *     kept.
 */
public record ModelsRequest(String provider, @Nullable String agent, @Nullable Boolean fresh)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ModelsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String provider = members_.required("provider", Shapes.TEXT);
                        final String agent = members_.optional("agent", Shapes.TEXT);
                        final Boolean fresh = members_.optional("fresh", Shapes.TRUTH);
                        if (!members_.sound() || provider == null) {
                            return null;
                        }
                        return new ModelsRequest(provider, agent, fresh);
                    });

    /** Refuses a missing member and copies the lists. */
    public ModelsRequest {
        Objects.requireNonNull(provider, "provider");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ModelsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("provider", this.provider);
        if (this.agent != null) {
            document.put("agent", this.agent);
        }
        if (this.fresh != null) {
            document.put("fresh", this.fresh);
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
        return new Builder().provider(this.provider).agent(this.agent).fresh(this.fresh);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ModelsRequest[provider, agent, fresh]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String provider;
        private @Nullable String agent;
        private @Nullable Boolean fresh;

        private Builder() {}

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
         * Sets fresh.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder fresh(final @Nullable Boolean value) {
            this.fresh = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ModelsRequest build() {
            return new ModelsRequest(
                    Objects.requireNonNull(this.provider, "provider"), this.agent, this.fresh);
        }
    }
}
