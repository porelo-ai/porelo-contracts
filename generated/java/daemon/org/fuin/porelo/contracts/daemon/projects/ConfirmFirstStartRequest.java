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
 * The request of ConfirmFirstStart.
 *
 * @param checkout The member checkout.
 * @param hash The member hash.
 * @param proxy The member proxy.
 */
public record ConfirmFirstStartRequest(
        String checkout, String hash, @Nullable Map<String, String> proxy) implements WireRecord {

    /** How it is read. */
    public static final Shape<ConfirmFirstStartRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.required("checkout", Shapes.TEXT);
                        final String hash = members_.required("hash", Shapes.TEXT);
                        final Map<String, String> proxy =
                                members_.optional("proxy", Shapes.map(Shapes.TEXT));
                        if (!members_.sound() || checkout == null || hash == null) {
                            return null;
                        }
                        return new ConfirmFirstStartRequest(checkout, hash, proxy);
                    });

    /** Refuses a missing member and copies the lists. */
    public ConfirmFirstStartRequest {
        Objects.requireNonNull(checkout, "checkout");
        Objects.requireNonNull(hash, "hash");
        proxy = proxy == null ? null : Shapes.copy(proxy);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ConfirmFirstStartRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("checkout", this.checkout);
        document.put("hash", this.hash);
        if (this.proxy != null) {
            document.put("proxy", this.proxy);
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
        return new Builder().checkout(this.checkout).hash(this.hash).proxy(this.proxy);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ConfirmFirstStartRequest[checkout, hash, proxy]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String checkout;
        private @Nullable String hash;
        private @Nullable Map<String, String> proxy;

        private Builder() {}

        /**
         * Sets checkout.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder checkout(final String value) {
            this.checkout = value;
            return this;
        }

        /**
         * Sets hash.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hash(final String value) {
            this.hash = value;
            return this;
        }

        /**
         * Sets proxy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder proxy(final @Nullable Map<String, String> value) {
            this.proxy = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ConfirmFirstStartRequest build() {
            return new ConfirmFirstStartRequest(
                    Objects.requireNonNull(this.checkout, "checkout"),
                    Objects.requireNonNull(this.hash, "hash"),
                    this.proxy);
        }
    }
}
