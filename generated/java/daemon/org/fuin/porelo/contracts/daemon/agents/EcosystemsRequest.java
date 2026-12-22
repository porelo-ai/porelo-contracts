package org.fuin.porelo.contracts.daemon.agents;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Ecosystems.
 *
 * @param checkout The checkout to ask about, by its absolute path. Without it only the adapters are
 *     listed.
 */
public record EcosystemsRequest(@Nullable String checkout) implements WireRecord {

    /** How it is read. */
    public static final Shape<EcosystemsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.optional("checkout", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new EcosystemsRequest(checkout);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EcosystemsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.checkout != null) {
            document.put("checkout", this.checkout);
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
        return new Builder().checkout(this.checkout);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EcosystemsRequest[checkout]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String checkout;

        private Builder() {}

        /**
         * Sets checkout.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder checkout(final @Nullable String value) {
            this.checkout = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EcosystemsRequest build() {
            return new EcosystemsRequest(this.checkout);
        }
    }
}
