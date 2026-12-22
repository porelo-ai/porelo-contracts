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
 * The request of Approve.
 *
 * @param api The member api.
 * @param token The member token.
 * @param url The member url.
 * @param head The member head.
 */
public record ApproveRequest(String api, String token, String url, String head)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ApproveRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        final String url = members_.required("url", Shapes.TEXT);
                        final String head = members_.required("head", Shapes.TEXT);
                        if (!members_.sound()
                                || api == null
                                || token == null
                                || url == null
                                || head == null) {
                            return null;
                        }
                        return new ApproveRequest(api, token, url, head);
                    });

    /** Refuses a missing member and copies the lists. */
    public ApproveRequest {
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(head, "head");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ApproveRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("api", this.api);
        document.put("token", this.token);
        document.put("url", this.url);
        document.put("head", this.head);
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
        return new Builder().api(this.api).token(this.token).url(this.url).head(this.head);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ApproveRequest[api, token, url, head]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String url;
        private @Nullable String head;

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
         * Sets head.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder head(final String value) {
            this.head = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ApproveRequest build() {
            return new ApproveRequest(
                    Objects.requireNonNull(this.api, "api"),
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.url, "url"),
                    Objects.requireNonNull(this.head, "head"));
        }
    }
}
