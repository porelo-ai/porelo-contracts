package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of TrustHostKey.
 *
 * @param host As HostKeys takes it: with its port off port 22.
 * @param fingerprint SHA256:..., exactly as HostKeys gave it.
 */
public record TrustHostKeyRequest(String host, String fingerprint) implements WireRecord {

    /** How it is read. */
    public static final Shape<TrustHostKeyRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String host = members_.required("host", Shapes.TEXT);
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        if (!members_.sound() || host == null || fingerprint == null) {
                            return null;
                        }
                        return new TrustHostKeyRequest(host, fingerprint);
                    });

    /** Refuses a missing member and copies the lists. */
    public TrustHostKeyRequest {
        Objects.requireNonNull(host, "host");
        Objects.requireNonNull(fingerprint, "fingerprint");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TrustHostKeyRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("host", this.host);
        document.put("fingerprint", this.fingerprint);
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
        return new Builder().host(this.host).fingerprint(this.fingerprint);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TrustHostKeyRequest[host, fingerprint]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String host;
        private @Nullable String fingerprint;

        private Builder() {}

        /**
         * Sets host.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder host(final String value) {
            this.host = value;
            return this;
        }

        /**
         * Sets fingerprint.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fingerprint(final String value) {
            this.fingerprint = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TrustHostKeyRequest build() {
            return new TrustHostKeyRequest(
                    Objects.requireNonNull(this.host, "host"),
                    Objects.requireNonNull(this.fingerprint, "fingerprint"));
        }
    }
}
