package org.fuin.porelo.contracts.adapter.build;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Head.
 *
 * @param upstream The member upstream.
 * @param api The member api.
 * @param token The member token.
 * @param branch The member branch.
 */
public record HeadRequest(String upstream, String api, String token, String branch)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeadRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String upstream = members_.required("upstream", Shapes.TEXT);
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        if (!members_.sound()
                                || upstream == null
                                || api == null
                                || token == null
                                || branch == null) {
                            return null;
                        }
                        return new HeadRequest(upstream, api, token, branch);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeadRequest {
        Objects.requireNonNull(upstream, "upstream");
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(branch, "branch");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeadRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("upstream", this.upstream);
        document.put("api", this.api);
        document.put("token", this.token);
        document.put("branch", this.branch);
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
                .upstream(this.upstream)
                .api(this.api)
                .token(this.token)
                .branch(this.branch);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeadRequest[upstream, api, token, branch]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String upstream;
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String branch;

        private Builder() {}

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeadRequest build() {
            return new HeadRequest(
                    Objects.requireNonNull(this.upstream, "upstream"),
                    Objects.requireNonNull(this.api, "api"),
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.branch, "branch"));
        }
    }
}
