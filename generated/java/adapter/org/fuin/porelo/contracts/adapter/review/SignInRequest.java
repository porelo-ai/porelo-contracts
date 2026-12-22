package org.fuin.porelo.contracts.adapter.review;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of SignIn.
 *
 * @param api The member api.
 * @param clientId The member clientId.
 */
public record SignInRequest(String api, @Nullable String clientId) implements WireRecord {

    /** How it is read. */
    public static final Shape<SignInRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String clientId = members_.optional("clientId", Shapes.TEXT);
                        if (!members_.sound() || api == null) {
                            return null;
                        }
                        return new SignInRequest(api, clientId);
                    });

    /** Refuses a missing member and copies the lists. */
    public SignInRequest {
        Objects.requireNonNull(api, "api");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SignInRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("api", this.api);
        if (this.clientId != null) {
            document.put("clientId", this.clientId);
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
        return new Builder().api(this.api).clientId(this.clientId);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SignInRequest[api, clientId]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String clientId;

        private Builder() {}

        /**
         * Sets api.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder api(final String value) {
            this.api = value;
            return this;
        }

        /**
         * Sets clientId.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder clientId(final @Nullable String value) {
            this.clientId = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SignInRequest build() {
            return new SignInRequest(Objects.requireNonNull(this.api, "api"), this.clientId);
        }
    }
}
