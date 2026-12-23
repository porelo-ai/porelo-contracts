package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An outside MCP server the task may reach through Porelo's gateway. Every server may have the same
 * address: the token alone tells the gateway which one is meant.
 *
 * @param name The name the project file gives it, and the agent shows it by.
 * @param address The gateway's address, an http or https URL.
 * @param token The task's own token for this server, never the server's key. The agent sends it as
 *     Authorization: Bearer &lt;token&gt;.
 */
public record McpServer(String name, String address, String token) implements WireRecord {

    /** How it is read. */
    public static final Shape<McpServer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        if (!members_.sound() || name == null || address == null || token == null) {
                            return null;
                        }
                        return new McpServer(name, address, token);
                    });

    /** Refuses a missing member and copies the lists. */
    public McpServer {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(address, "address");
        Objects.requireNonNull(token, "token");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<McpServer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("address", this.address);
        document.put("token", this.token);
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
        return new Builder().name(this.name).address(this.address).token(this.token);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "McpServer[name, address, token]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String address;
        private @Nullable String token;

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
         * Sets address.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder address(final String value) {
            this.address = value;
            return this;
        }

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public McpServer build() {
            return new McpServer(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.address, "address"),
                    Objects.requireNonNull(this.token, "token"));
        }
    }
}
