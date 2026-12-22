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
 * The request of Repositories.
 *
 * @param api The member api.
 * @param token The member token.
 * @param organization The member organization.
 * @param cursor The member cursor.
 */
public record RepositoriesRequest(
        String api, String token, String organization, @Nullable String cursor)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RepositoriesRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        final String organization = members_.required("organization", Shapes.TEXT);
                        final String cursor = members_.optional("cursor", Shapes.TEXT);
                        if (!members_.sound()
                                || api == null
                                || token == null
                                || organization == null) {
                            return null;
                        }
                        return new RepositoriesRequest(api, token, organization, cursor);
                    });

    /** Refuses a missing member and copies the lists. */
    public RepositoriesRequest {
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(organization, "organization");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RepositoriesRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("api", this.api);
        document.put("token", this.token);
        document.put("organization", this.organization);
        if (this.cursor != null) {
            document.put("cursor", this.cursor);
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
        return new Builder()
                .api(this.api)
                .token(this.token)
                .organization(this.organization)
                .cursor(this.cursor);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RepositoriesRequest[api, token, organization, cursor]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String organization;
        private @Nullable String cursor;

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
         * Sets cursor.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder cursor(final @Nullable String value) {
            this.cursor = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RepositoriesRequest build() {
            return new RepositoriesRequest(
                    Objects.requireNonNull(this.api, "api"),
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.organization, "organization"),
                    this.cursor);
        }
    }
}
