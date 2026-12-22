package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The instance and the token a call is made with, lent for that call alone; api is the instance's
 * address.
 *
 * @param api The member api.
 * @param token The member token.
 */
public record Access(@Nullable String api, String token) implements WireRecord {

    /** How it is read. */
    public static final Shape<Access> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.optional("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        if (!members_.sound() || token == null) {
                            return null;
                        }
                        return new Access(api, token);
                    });

    /** Refuses a missing member and copies the lists. */
    public Access {
        Objects.requireNonNull(token, "token");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Access> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.api != null) {
            document.put("api", this.api);
        }
        document.put("token", this.token);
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
        return new Builder().api(this.api).token(this.token);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Access[api, token]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;

        private Builder() {}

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
         * Sets token.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder token(final String value) {
            this.token = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Access build() {
            return new Access(this.api, Objects.requireNonNull(this.token, "token"));
        }
    }
}
