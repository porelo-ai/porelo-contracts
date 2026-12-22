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
 * The request of PullRequests.
 *
 * @param api The member api.
 * @param token The member token.
 * @param upstream The member upstream.
 * @param state How a pull request stands. One of `open`, `merged`, `closed`.
 * @param author The member author.
 * @param cursor The member cursor.
 */
public record PullRequestsRequest(
        String api,
        String token,
        String upstream,
        PullRequestState state,
        @Nullable String author,
        @Nullable String cursor)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PullRequestsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        final String upstream = members_.required("upstream", Shapes.TEXT);
                        final PullRequestState state =
                                members_.required("state", Shapes.word(PullRequestState::of));
                        final String author = members_.optional("author", Shapes.TEXT);
                        final String cursor = members_.optional("cursor", Shapes.TEXT);
                        if (!members_.sound()
                                || api == null
                                || token == null
                                || upstream == null
                                || state == null) {
                            return null;
                        }
                        return new PullRequestsRequest(api, token, upstream, state, author, cursor);
                    });

    /** Refuses a missing member and copies the lists. */
    public PullRequestsRequest {
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(upstream, "upstream");
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PullRequestsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("api", this.api);
        document.put("token", this.token);
        document.put("upstream", this.upstream);
        document.put("state", this.state.text());
        if (this.author != null) {
            document.put("author", this.author);
        }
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
                .upstream(this.upstream)
                .state(this.state)
                .author(this.author)
                .cursor(this.cursor);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PullRequestsRequest[api, token, upstream, state, author, cursor]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String upstream;
        private @Nullable PullRequestState state;
        private @Nullable String author;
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
         * Sets upstream.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder upstream(final String value) {
            this.upstream = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final PullRequestState value) {
            this.state = value;
            return this;
        }

        /**
         * Sets author.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder author(final @Nullable String value) {
            this.author = value;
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
        public PullRequestsRequest build() {
            return new PullRequestsRequest(
                    Objects.requireNonNull(this.api, "api"),
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.upstream, "upstream"),
                    Objects.requireNonNull(this.state, "state"),
                    this.author,
                    this.cursor);
        }
    }
}
