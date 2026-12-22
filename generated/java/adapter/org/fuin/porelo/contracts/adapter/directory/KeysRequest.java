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
 * The request of Keys.
 *
 * @param api The member api.
 * @param token The member token.
 * @param login The member login.
 * @param kind What a key is for. One of `authentication`, `signing`.
 */
public record KeysRequest(String api, @Nullable String token, String login, KeyKind kind)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<KeysRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.optional("token", Shapes.TEXT);
                        final String login = members_.required("login", Shapes.TEXT);
                        final KeyKind kind = members_.required("kind", Shapes.word(KeyKind::of));
                        if (!members_.sound() || api == null || login == null || kind == null) {
                            return null;
                        }
                        return new KeysRequest(api, token, login, kind);
                    });

    /** Refuses a missing member and copies the lists. */
    public KeysRequest {
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(login, "login");
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<KeysRequest> read(final @Nullable Object document) {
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
        document.put("kind", this.kind.text());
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
        return new Builder().api(this.api).token(this.token).login(this.login).kind(this.kind);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "KeysRequest[api, token, login, kind]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String login;
        private @Nullable KeyKind kind;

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
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final KeyKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public KeysRequest build() {
            return new KeysRequest(
                    Objects.requireNonNull(this.api, "api"),
                    this.token,
                    Objects.requireNonNull(this.login, "login"),
                    Objects.requireNonNull(this.kind, "kind"));
        }
    }
}
