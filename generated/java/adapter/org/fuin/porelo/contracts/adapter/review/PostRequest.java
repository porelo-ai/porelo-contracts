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
 * The request of Post.
 *
 * @param api The member api.
 * @param token The member token.
 * @param url The member url.
 * @param document The member document.
 * @param opens The member opens.
 */
public record PostRequest(String api, String token, String url, String document, boolean opens)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PostRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        final String url = members_.required("url", Shapes.TEXT);
                        final String document = members_.required("document", Shapes.TEXT);
                        final Boolean opens = members_.required("opens", Shapes.TRUTH);
                        if (!members_.sound()
                                || api == null
                                || token == null
                                || url == null
                                || document == null
                                || opens == null) {
                            return null;
                        }
                        return new PostRequest(api, token, url, document, opens);
                    });

    /** Refuses a missing member and copies the lists. */
    public PostRequest {
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(document, "document");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PostRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("api", this.api);
        document.put("token", this.token);
        document.put("url", this.url);
        document.put("document", this.document);
        document.put("opens", this.opens);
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
                .url(this.url)
                .document(this.document)
                .opens(this.opens);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PostRequest[api, token, url, document, opens]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String url;
        private @Nullable String document;
        private @Nullable Boolean opens;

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
         * Sets url.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder url(final String value) {
            this.url = value;
            return this;
        }

        /**
         * Sets document.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder document(final String value) {
            this.document = value;
            return this;
        }

        /**
         * Sets opens.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder opens(final boolean value) {
            this.opens = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PostRequest build() {
            return new PostRequest(
                    Objects.requireNonNull(this.api, "api"),
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.url, "url"),
                    Objects.requireNonNull(this.document, "document"),
                    Objects.requireNonNull(this.opens, "opens"));
        }
    }
}
