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
 * The request of CreateRepository.
 *
 * @param api The member api.
 * @param token The member token.
 * @param organization The member organization.
 * @param name The member name.
 * @param private_ The member private.
 */
public record CreateRepositoryRequest(
        String api, String token, String organization, String name, boolean private_)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CreateRepositoryRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        final String organization = members_.required("organization", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final Boolean private_ = members_.required("private", Shapes.TRUTH);
                        if (!members_.sound()
                                || api == null
                                || token == null
                                || organization == null
                                || name == null
                                || private_ == null) {
                            return null;
                        }
                        return new CreateRepositoryRequest(
                                api, token, organization, name, private_);
                    });

    /** Refuses a missing member and copies the lists. */
    public CreateRepositoryRequest {
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(organization, "organization");
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CreateRepositoryRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("api", this.api);
        document.put("token", this.token);
        document.put("organization", this.organization);
        document.put("name", this.name);
        document.put("private", this.private_);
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
                .name(this.name)
                .private_(this.private_);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CreateRepositoryRequest[api, token, organization, name, private_]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String organization;
        private @Nullable String name;
        private @Nullable Boolean private_;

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
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets private_.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder private_(final boolean value) {
            this.private_ = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CreateRepositoryRequest build() {
            return new CreateRepositoryRequest(
                    Objects.requireNonNull(this.api, "api"),
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.organization, "organization"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.private_, "private"));
        }
    }
}
