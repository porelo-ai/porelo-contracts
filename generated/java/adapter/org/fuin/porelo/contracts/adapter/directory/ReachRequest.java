package org.fuin.porelo.contracts.adapter.directory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Reach.
 *
 * @param api The member api.
 * @param token The member token.
 * @param organization The member organization.
 * @param repository The member repository.
 */
public record ReachRequest(String api, String token, String organization, String repository)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReachRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        final String organization = members_.required("organization", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        if (!members_.sound()
                                || api == null
                                || token == null
                                || organization == null
                                || repository == null) {
                            return null;
                        }
                        return new ReachRequest(api, token, organization, repository);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReachRequest {
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(organization, "organization");
        Objects.requireNonNull(repository, "repository");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReachRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("api", this.api);
        document.put("token", this.token);
        document.put("organization", this.organization);
        document.put("repository", this.repository);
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
                .organization(this.organization)
                .repository(this.repository);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReachRequest[api, token, organization, repository]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String organization;
        private @Nullable String repository;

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
         * Sets organization.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder organization(final String value) {
            this.organization = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReachRequest build() {
            return new ReachRequest(
                    Objects.requireNonNull(this.api, "api"),
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.organization, "organization"),
                    Objects.requireNonNull(this.repository, "repository"));
        }
    }
}
