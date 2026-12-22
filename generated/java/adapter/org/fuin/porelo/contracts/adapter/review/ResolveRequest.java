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
 * The request of Resolve.
 *
 * @param api The member api.
 * @param token The member token.
 * @param url The member url.
 * @param thread The member thread.
 */
public record ResolveRequest(String api, String token, String url, String thread)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ResolveRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        final String url = members_.required("url", Shapes.TEXT);
                        final String thread = members_.required("thread", Shapes.TEXT);
                        if (!members_.sound()
                                || api == null
                                || token == null
                                || url == null
                                || thread == null) {
                            return null;
                        }
                        return new ResolveRequest(api, token, url, thread);
                    });

    /** Refuses a missing member and copies the lists. */
    public ResolveRequest {
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(thread, "thread");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ResolveRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("api", this.api);
        document.put("token", this.token);
        document.put("url", this.url);
        document.put("thread", this.thread);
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
        return new Builder().api(this.api).token(this.token).url(this.url).thread(this.thread);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ResolveRequest[api, token, url, thread]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String url;
        private @Nullable String thread;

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
         * Sets thread.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder thread(final String value) {
            this.thread = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ResolveRequest build() {
            return new ResolveRequest(
                    Objects.requireNonNull(this.api, "api"),
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.url, "url"),
                    Objects.requireNonNull(this.thread, "thread"));
        }
    }
}
