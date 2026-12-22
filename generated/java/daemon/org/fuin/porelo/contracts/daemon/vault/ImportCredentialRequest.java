package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of ImportCredential.
 *
 * @param agent Which agent to import from. Omit when only one is installed.
 * @param configDirectory Where it keeps its credentials. Omit for what the agent declares.
 * @param provider The provider whose sign-in to import, stored under that name. Omit for the one
 *     the agent answers, which is stored under the provider it names, or else under its default.
 */
public record ImportCredentialRequest(
        @Nullable String agent, @Nullable String configDirectory, @Nullable String provider)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ImportCredentialRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String agent = members_.optional("agent", Shapes.TEXT);
                        final String configDirectory =
                                members_.optional("configDirectory", Shapes.TEXT);
                        final String provider = members_.optional("provider", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new ImportCredentialRequest(agent, configDirectory, provider);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ImportCredentialRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.agent != null) {
            document.put("agent", this.agent);
        }
        if (this.configDirectory != null) {
            document.put("configDirectory", this.configDirectory);
        }
        if (this.provider != null) {
            document.put("provider", this.provider);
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
                .agent(this.agent)
                .configDirectory(this.configDirectory)
                .provider(this.provider);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ImportCredentialRequest[agent, configDirectory, provider]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String agent;
        private @Nullable String configDirectory;
        private @Nullable String provider;

        private Builder() {}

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ImportCredentialRequest build() {
            return new ImportCredentialRequest(this.agent, this.configDirectory, this.provider);
        }
    }
}
