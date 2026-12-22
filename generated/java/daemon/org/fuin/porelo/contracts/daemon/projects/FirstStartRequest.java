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
 * The request of FirstStart.
 *
 * @param checkout The member checkout.
 * @param proxy The member proxy.
 */
public record FirstStartRequest(String checkout, @Nullable Map<String, String> proxy)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<FirstStartRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.required("checkout", Shapes.TEXT);
                        final Map<String, String> proxy =
                                members_.optional("proxy", Shapes.map(Shapes.TEXT));
                        if (!members_.sound() || checkout == null) {
                            return null;
                        }
                        return new FirstStartRequest(checkout, proxy);
                    });

    /** Refuses a missing member and copies the lists. */
    public FirstStartRequest {
        Objects.requireNonNull(checkout, "checkout");
        proxy = proxy == null ? null : Shapes.copy(proxy);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FirstStartRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("checkout", this.checkout);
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
        return new Builder().checkout(this.checkout).proxy(this.proxy);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FirstStartRequest[checkout, proxy]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String checkout;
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
        public FirstStartRequest build() {
            return new FirstStartRequest(
                    Objects.requireNonNull(this.checkout, "checkout"), this.proxy);
        }
    }
}
