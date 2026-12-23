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
 * The request of ContainerSetup.
 *
 * @param token The member token.
 * @param credentialType The member credentialType.
 * @param workspace The member workspace.
 * @param endpoint The member endpoint.
 * @param provider The member provider.
 * @param subagents The member subagents.
 * @param mcpServers The outside MCP servers the agent's settings name; absent when there is none. A
 *     file that holds a token is ownerOnly.
 */
public record ContainerSetupRequest(
        String token,
        String credentialType,
        String workspace,
        @Nullable String endpoint,
        @Nullable String provider,
        @Nullable Long subagents,
        @Nullable List<McpServer> mcpServers)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ContainerSetupRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String token = members_.required("token", Shapes.TEXT);
                        final String credentialType =
                                members_.required("credentialType", Shapes.TEXT);
                        final String workspace = members_.required("workspace", Shapes.TEXT);
                        final String endpoint = members_.optional("endpoint", Shapes.TEXT);
                        final String provider = members_.optional("provider", Shapes.TEXT);
                        final Long subagents = members_.optional("subagents", Shapes.WHOLE);
                        final List<McpServer> mcpServers =
                                members_.optional("mcpServers", Shapes.list(McpServer.SHAPE));
                        if (!members_.sound()
                                || token == null
                                || credentialType == null
                                || workspace == null) {
                            return null;
                        }
                        return new ContainerSetupRequest(
                                token,
                                credentialType,
                                workspace,
                                endpoint,
                                provider,
                                subagents,
                                mcpServers);
                    });

    /** Refuses a missing member and copies the lists. */
    public ContainerSetupRequest {
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(credentialType, "credentialType");
        Objects.requireNonNull(workspace, "workspace");
        mcpServers = mcpServers == null ? null : List.copyOf(mcpServers);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ContainerSetupRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("token", this.token);
        document.put("credentialType", this.credentialType);
        document.put("workspace", this.workspace);
        if (this.endpoint != null) {
            document.put("endpoint", this.endpoint);
        }
        if (this.provider != null) {
            document.put("provider", this.provider);
        }
        if (this.subagents != null) {
            document.put("subagents", this.subagents);
        }
        if (this.mcpServers != null) {
            document.put("mcpServers", Shapes.each(this.mcpServers, each1 -> each1.toDocument()));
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
                .token(this.token)
                .credentialType(this.credentialType)
                .workspace(this.workspace)
                .endpoint(this.endpoint)
                .provider(this.provider)
                .subagents(this.subagents)
                .mcpServers(this.mcpServers);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ContainerSetupRequest[token, credentialType, workspace, endpoint, provider,"
                   + " subagents, mcpServers]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String token;
        private @Nullable String credentialType;
        private @Nullable String workspace;
        private @Nullable String endpoint;
        private @Nullable String provider;
        private @Nullable Long subagents;
        private @Nullable List<McpServer> mcpServers;

        private Builder() {}

        /**
         * Sets token.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder token(final String value) {
            this.token = value;
            return this;
        }

        /**
         * Sets credentialType.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder credentialType(final String value) {
            this.credentialType = value;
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
         * Sets endpoint.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endpoint(final @Nullable String value) {
            this.endpoint = value;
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
         * Sets subagents.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder subagents(final @Nullable Long value) {
            this.subagents = value;
            return this;
        }

        /**
         * Sets mcpServers.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder mcpServers(final @Nullable List<McpServer> value) {
            this.mcpServers = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ContainerSetupRequest build() {
            return new ContainerSetupRequest(
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.credentialType, "credentialType"),
                    Objects.requireNonNull(this.workspace, "workspace"),
                    this.endpoint,
                    this.provider,
                    this.subagents,
                    this.mcpServers);
        }
    }
}
