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
 * One API key an installed agent holds on this machine, by name only.
 *
 * @param agent The agent, as Agents names it.
 * @param provider The provider it is for, as Providers names it; "" for an agent that is not
 *     brokered.
 * @param kind Its kind: always api-key, as only an API key can be taken over.
 */
public record ImportableCredential(String agent, String provider, String kind)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ImportableCredential> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String provider = members_.required("provider", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        if (!members_.sound()
                                || agent == null
                                || provider == null
                                || kind == null) {
                            return null;
                        }
                        return new ImportableCredential(agent, provider, kind);
                    });

    /** Refuses a missing member and copies the lists. */
    public ImportableCredential {
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(provider, "provider");
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ImportableCredential> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("agent", this.agent);
        document.put("provider", this.provider);
        document.put("kind", this.kind);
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
        return new Builder().agent(this.agent).provider(this.provider).kind(this.kind);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ImportableCredential[agent, provider, kind]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String agent;
        private @Nullable String provider;
        private @Nullable String kind;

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
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ImportableCredential build() {
            return new ImportableCredential(
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.provider, "provider"),
                    Objects.requireNonNull(this.kind, "kind"));
        }
    }
}
