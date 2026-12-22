package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Where a credential is used: one instance of an adapter, and optionally a part of it.
 *
 * @param adapter The adapter serving the instance, as Adapters names it: "forge-a", "git" for
 *     Porelo's own.
 * @param address Scheme, host and port, ending in "/": "https://forge.example/".
 * @param path A part below the address, without a leading "/": "acme/" for one organization. Absent
 *     for the whole instance. A record for a part is chosen over one for the whole.
 */
public record CredentialInstance(String adapter, String address, @Nullable String path)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialInstance> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String adapter = members_.required("adapter", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final String path = members_.optional("path", Shapes.TEXT);
                        if (!members_.sound() || adapter == null || address == null) {
                            return null;
                        }
                        return new CredentialInstance(adapter, address, path);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialInstance {
        Objects.requireNonNull(adapter, "adapter");
        Objects.requireNonNull(address, "address");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialInstance> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("adapter", this.adapter);
        document.put("address", this.address);
        if (this.path != null) {
            document.put("path", this.path);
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
        return new Builder().adapter(this.adapter).address(this.address).path(this.path);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialInstance[adapter, address, path]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String adapter;
        private @Nullable String address;
        private @Nullable String path;

        private Builder() {}

        /**
         * Sets adapter.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder adapter(final String value) {
            this.adapter = value;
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
         * Sets path.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder path(final @Nullable String value) {
            this.path = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialInstance build() {
            return new CredentialInstance(
                    Objects.requireNonNull(this.adapter, "adapter"),
                    Objects.requireNonNull(this.address, "address"),
                    this.path);
        }
    }
}
