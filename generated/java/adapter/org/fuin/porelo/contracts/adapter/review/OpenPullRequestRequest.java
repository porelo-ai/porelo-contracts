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
 * The request of OpenPullRequest.
 *
 * @param api The member api.
 * @param token The member token.
 * @param upstream The member upstream.
 * @param branch The member branch.
 * @param title The member title.
 * @param from The member from.
 * @param body The member body.
 */
public record OpenPullRequestRequest(
        String api,
        String token,
        String upstream,
        String branch,
        @Nullable String title,
        @Nullable String from,
        @Nullable String body)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<OpenPullRequestRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        final String upstream = members_.required("upstream", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String title = members_.optional("title", Shapes.TEXT);
                        final String from = members_.optional("from", Shapes.TEXT);
                        final String body = members_.optional("body", Shapes.TEXT);
                        if (!members_.sound()
                                || api == null
                                || token == null
                                || upstream == null
                                || branch == null) {
                            return null;
                        }
                        return new OpenPullRequestRequest(
                                api, token, upstream, branch, title, from, body);
                    });

    /** Refuses a missing member and copies the lists. */
    public OpenPullRequestRequest {
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(upstream, "upstream");
        Objects.requireNonNull(branch, "branch");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<OpenPullRequestRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("api", this.api);
        document.put("token", this.token);
        document.put("upstream", this.upstream);
        document.put("branch", this.branch);
        if (this.title != null) {
            document.put("title", this.title);
        }
        if (this.from != null) {
            document.put("from", this.from);
        }
        if (this.body != null) {
            document.put("body", this.body);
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
                .branch(this.branch)
                .title(this.title)
                .from(this.from)
                .body(this.body);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "OpenPullRequestRequest[api, token, upstream, branch, title, from, body]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String upstream;
        private @Nullable String branch;
        private @Nullable String title;
        private @Nullable String from;
        private @Nullable String body;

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
         * Sets branch.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder branch(final String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets title.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder title(final @Nullable String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder from(final @Nullable String value) {
            this.from = value;
            return this;
        }

        /**
         * Sets body.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder body(final @Nullable String value) {
            this.body = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public OpenPullRequestRequest build() {
            return new OpenPullRequestRequest(
                    Objects.requireNonNull(this.api, "api"),
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.upstream, "upstream"),
                    Objects.requireNonNull(this.branch, "branch"),
                    this.title,
                    this.from,
                    this.body);
        }
    }
}
