package org.fuin.porelo.contracts.adapter.admin;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of RemoveDeployKey.
 *
 * @param api The member api.
 * @param token The member token.
 * @param repository The member repository.
 * @param id The member id.
 */
public record RemoveDeployKeyRequest(String api, String token, String repository, String id)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RemoveDeployKeyRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        if (!members_.sound()
                                || api == null
                                || token == null
                                || repository == null
                                || id == null) {
                            return null;
                        }
                        return new RemoveDeployKeyRequest(api, token, repository, id);
                    });

    /** Refuses a missing member and copies the lists. */
    public RemoveDeployKeyRequest {
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(id, "id");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RemoveDeployKeyRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("api", this.api);
        document.put("token", this.token);
        document.put("repository", this.repository);
        document.put("id", this.id);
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
                .api(this.api)
                .token(this.token)
                .repository(this.repository)
                .id(this.id);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RemoveDeployKeyRequest[api, token, repository, id]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String repository;
        private @Nullable String id;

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
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RemoveDeployKeyRequest build() {
            return new RemoveDeployKeyRequest(
                    Objects.requireNonNull(this.api, "api"),
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.id, "id"));
        }
    }
}
