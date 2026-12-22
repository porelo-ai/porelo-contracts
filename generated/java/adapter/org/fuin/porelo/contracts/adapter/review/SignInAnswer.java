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
 * The answer of SignIn.
 *
 * @param kind How a sign-in reaches the forge: by a code shown on the person's machine, or through
 *     the browser. One of `device`, `browser`.
 * @param authorizationUrl The member authorizationUrl.
 * @param tokenUrl The member tokenUrl.
 * @param clientId The member clientId.
 * @param scopes The member scopes.
 */
public record SignInAnswer(
        SignInKind kind,
        String authorizationUrl,
        String tokenUrl,
        @Nullable String clientId,
        String scopes)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SignInAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final SignInKind kind =
                                members_.required("kind", Shapes.word(SignInKind::of));
                        final String authorizationUrl =
                                members_.required("authorizationUrl", Shapes.TEXT);
                        final String tokenUrl = members_.required("tokenUrl", Shapes.TEXT);
                        final String clientId = members_.optional("clientId", Shapes.TEXT);
                        final String scopes = members_.required("scopes", Shapes.TEXT);
                        if (!members_.sound()
                                || kind == null
                                || authorizationUrl == null
                                || tokenUrl == null
                                || scopes == null) {
                            return null;
                        }
                        return new SignInAnswer(kind, authorizationUrl, tokenUrl, clientId, scopes);
                    });

    /** Refuses a missing member and copies the lists. */
    public SignInAnswer {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(authorizationUrl, "authorizationUrl");
        Objects.requireNonNull(tokenUrl, "tokenUrl");
        Objects.requireNonNull(scopes, "scopes");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SignInAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind.text());
        document.put("authorizationUrl", this.authorizationUrl);
        document.put("tokenUrl", this.tokenUrl);
        if (this.clientId != null) {
            document.put("clientId", this.clientId);
        }
        document.put("scopes", this.scopes);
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
                .kind(this.kind)
                .authorizationUrl(this.authorizationUrl)
                .tokenUrl(this.tokenUrl)
                .clientId(this.clientId)
                .scopes(this.scopes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SignInAnswer[kind, authorizationUrl, tokenUrl, clientId, scopes]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable SignInKind kind;
        private @Nullable String authorizationUrl;
        private @Nullable String tokenUrl;
        private @Nullable String clientId;
        private @Nullable String scopes;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final SignInKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets authorizationUrl.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder authorizationUrl(final String value) {
            this.authorizationUrl = value;
            return this;
        }

        /**
         * Sets tokenUrl.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tokenUrl(final String value) {
            this.tokenUrl = value;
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
         * Sets scopes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder scopes(final String value) {
            this.scopes = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SignInAnswer build() {
            return new SignInAnswer(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.authorizationUrl, "authorizationUrl"),
                    Objects.requireNonNull(this.tokenUrl, "tokenUrl"),
                    this.clientId,
                    Objects.requireNonNull(this.scopes, "scopes"));
        }
    }
}
