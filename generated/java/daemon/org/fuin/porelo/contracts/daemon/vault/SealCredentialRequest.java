package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of SealCredential.
 *
 * @param key The receiving key, as CredentialReceiver answered it.
 * @param name The vault entry to seal, by name. Omit to seal an API key an agent holds.
 * @param agent The agent whose API key to seal, as ImportCredential takes it. Omit when only one is
 *     installed and a provider is given.
 * @param provider The provider whose API key to seal, as ImportCredential takes it. Omit for the
 *     one the agent answers.
 * @param configDirectory Where the agent keeps its credentials. Omit for what the agent declares.
 */
public record SealCredentialRequest(
        String key,
        @Nullable String name,
        @Nullable String agent,
        @Nullable String provider,
        @Nullable String configDirectory)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SealCredentialRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String agent = members_.optional("agent", Shapes.TEXT);
                        final String provider = members_.optional("provider", Shapes.TEXT);
                        final String configDirectory =
                                members_.optional("configDirectory", Shapes.TEXT);
                        if (!members_.sound() || key == null) {
                            return null;
                        }
                        return new SealCredentialRequest(
                                key, name, agent, provider, configDirectory);
                    });

    /** Refuses a missing member and copies the lists. */
    public SealCredentialRequest {
        Objects.requireNonNull(key, "key");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SealCredentialRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        if (this.name != null) {
            document.put("name", this.name);
        }
        if (this.agent != null) {
            document.put("agent", this.agent);
        }
        if (this.provider != null) {
            document.put("provider", this.provider);
        }
        if (this.configDirectory != null) {
            document.put("configDirectory", this.configDirectory);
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
                .key(this.key)
                .name(this.name)
                .agent(this.agent)
                .provider(this.provider)
                .configDirectory(this.configDirectory);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SealCredentialRequest[key, name, agent, provider, configDirectory]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable String name;
        private @Nullable String agent;
        private @Nullable String provider;
        private @Nullable String configDirectory;

        private Builder() {}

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
         * Sets name.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
            this.name = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SealCredentialRequest build() {
            return new SealCredentialRequest(
                    Objects.requireNonNull(this.key, "key"),
                    this.name,
                    this.agent,
                    this.provider,
                    this.configDirectory);
        }
    }
}
