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
 * The request of Profile.
 *
 * @param api The member api.
 * @param token The member token.
 * @param login The member login.
 */
public record ProfileRequest(String api, @Nullable String token, String login)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProfileRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.optional("token", Shapes.TEXT);
                        final String login = members_.required("login", Shapes.TEXT);
                        if (!members_.sound() || api == null || login == null) {
                            return null;
                        }
                        return new ProfileRequest(api, token, login);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProfileRequest {
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(login, "login");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProfileRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("api", this.api);
        if (this.token != null) {
            document.put("token", this.token);
        }
        document.put("login", this.login);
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
        return new Builder().api(this.api).token(this.token).login(this.login);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProfileRequest[api, token, login]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String login;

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
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder token(final @Nullable String value) {
            this.token = value;
            return this;
        }

        /**
         * Sets login.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder login(final String value) {
            this.login = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProfileRequest build() {
            return new ProfileRequest(
                    Objects.requireNonNull(this.api, "api"),
                    this.token,
                    Objects.requireNonNull(this.login, "login"));
        }
    }
}
