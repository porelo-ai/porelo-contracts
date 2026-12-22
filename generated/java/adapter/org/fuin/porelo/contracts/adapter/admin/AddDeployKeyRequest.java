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
 * The request of AddDeployKey.
 *
 * @param api The member api.
 * @param token The member token.
 * @param repository The member repository.
 * @param title The member title.
 * @param key The member key.
 * @param readOnly The member readOnly.
 */
public record AddDeployKeyRequest(
        String api, String token, String repository, String title, String key, boolean readOnly)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AddDeployKeyRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String key = members_.required("key", Shapes.TEXT);
                        final Boolean readOnly = members_.required("readOnly", Shapes.TRUTH);
                        if (!members_.sound()
                                || api == null
                                || token == null
                                || repository == null
                                || title == null
                                || key == null
                                || readOnly == null) {
                            return null;
                        }
                        return new AddDeployKeyRequest(
                                api, token, repository, title, key, readOnly);
                    });

    /** Refuses a missing member and copies the lists. */
    public AddDeployKeyRequest {
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(key, "key");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AddDeployKeyRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("api", this.api);
        document.put("token", this.token);
        document.put("repository", this.repository);
        document.put("title", this.title);
        document.put("key", this.key);
        document.put("readOnly", this.readOnly);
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
                .title(this.title)
                .key(this.key)
                .readOnly(this.readOnly);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AddDeployKeyRequest[api, token, repository, title, key, readOnly]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String repository;
        private @Nullable String title;
        private @Nullable String key;
        private @Nullable Boolean readOnly;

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
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
            return this;
        }

        /**
         * Sets readOnly.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readOnly(final boolean value) {
            this.readOnly = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AddDeployKeyRequest build() {
            return new AddDeployKeyRequest(
                    Objects.requireNonNull(this.api, "api"),
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.readOnly, "readOnly"));
        }
    }
}
