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
 * The OAuth app an agent signs in to a provider with, as the agent itself does without Porelo.
 *
 * @param provider The provider the grant is for, by its name.
 * @param hosts The client id by host of the provider's device authorization URL, "*" for any other;
 *     at least one.
 * @param owner Whose app it is, as the agent's source says; shown to the person.
 */
public record Grant(String provider, Map<String, String> hosts, @Nullable String owner)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Grant> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String provider = members_.required("provider", Shapes.TEXT);
                        final Map<String, String> hosts =
                                members_.required("hosts", Shapes.map(Shapes.TEXT));
                        final String owner = members_.optional("owner", Shapes.TEXT);
                        if (!members_.sound() || provider == null || hosts == null) {
                            return null;
                        }
                        return new Grant(provider, hosts, owner);
                    });

    /** Refuses a missing member and copies the lists. */
    public Grant {
        Objects.requireNonNull(provider, "provider");
        hosts = Shapes.copy(hosts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Grant> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("provider", this.provider);
        document.put("hosts", this.hosts);
        if (this.owner != null) {
            document.put("owner", this.owner);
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
        return new Builder().provider(this.provider).hosts(this.hosts).owner(this.owner);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Grant[provider, hosts, owner]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String provider;
        private @Nullable Map<String, String> hosts;
        private @Nullable String owner;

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
         * Sets hosts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hosts(final Map<String, String> value) {
            this.hosts = value;
            return this;
        }

        /**
         * Sets owner.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder owner(final @Nullable String value) {
            this.owner = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Grant build() {
            return new Grant(
                    Objects.requireNonNull(this.provider, "provider"),
                    Objects.requireNonNull(this.hosts, "hosts"),
                    this.owner);
        }
    }
}
