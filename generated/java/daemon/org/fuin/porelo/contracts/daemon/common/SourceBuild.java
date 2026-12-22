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
 * Where one source's builds are read, as project.yml's builds keys spell them; kept on this machine
 * alone. credential is the vault entry's name, never its value.
 *
 * @param adapter The member adapter.
 * @param address The member address.
 * @param api The member api.
 * @param credential The member credential.
 * @param logs The member logs.
 */
public record SourceBuild(
        String adapter,
        String address,
        @Nullable String api,
        @Nullable String credential,
        @Nullable String logs)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SourceBuild> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String adapter = members_.required("adapter", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final String api = members_.optional("api", Shapes.TEXT);
                        final String credential = members_.optional("credential", Shapes.TEXT);
                        final String logs = members_.optional("logs", Shapes.TEXT);
                        if (!members_.sound() || adapter == null || address == null) {
                            return null;
                        }
                        return new SourceBuild(adapter, address, api, credential, logs);
                    });

    /** Refuses a missing member and copies the lists. */
    public SourceBuild {
        Objects.requireNonNull(adapter, "adapter");
        Objects.requireNonNull(address, "address");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SourceBuild> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("adapter", this.adapter);
        document.put("address", this.address);
        if (this.api != null) {
            document.put("api", this.api);
        }
        if (this.credential != null) {
            document.put("credential", this.credential);
        }
        if (this.logs != null) {
            document.put("logs", this.logs);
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
                .adapter(this.adapter)
                .address(this.address)
                .api(this.api)
                .credential(this.credential)
                .logs(this.logs);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SourceBuild[adapter, address, api, credential, logs]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String adapter;
        private @Nullable String address;
        private @Nullable String api;
        private @Nullable String credential;
        private @Nullable String logs;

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
         * Sets api.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder api(final @Nullable String value) {
            this.api = value;
            return this;
        }

        /**
         * Sets credential.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder credential(final @Nullable String value) {
            this.credential = value;
            return this;
        }

        /**
         * Sets logs.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder logs(final @Nullable String value) {
            this.logs = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SourceBuild build() {
            return new SourceBuild(
                    Objects.requireNonNull(this.adapter, "adapter"),
                    Objects.requireNonNull(this.address, "address"),
                    this.api,
                    this.credential,
                    this.logs);
        }
    }
}
