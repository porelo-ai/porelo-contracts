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
 * The request of Build.
 *
 * @param upstream The member upstream.
 * @param api The member api.
 * @param token The member token.
 * @param commit The member commit.
 * @param logs The member logs.
 */
public record BuildRequest(
        String upstream, String api, String token, String commit, @Nullable String logs)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<BuildRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String upstream = members_.required("upstream", Shapes.TEXT);
                        final String api = members_.required("api", Shapes.TEXT);
                        final String token = members_.required("token", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String logs = members_.optional("logs", Shapes.TEXT);
                        if (!members_.sound()
                                || upstream == null
                                || api == null
                                || token == null
                                || commit == null) {
                            return null;
                        }
                        return new BuildRequest(upstream, api, token, commit, logs);
                    });

    /** Refuses a missing member and copies the lists. */
    public BuildRequest {
        Objects.requireNonNull(upstream, "upstream");
        Objects.requireNonNull(api, "api");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(commit, "commit");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<BuildRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("upstream", this.upstream);
        document.put("api", this.api);
        document.put("token", this.token);
        document.put("commit", this.commit);
        if (this.logs != null) {
            document.put("logs", this.logs);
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
                .upstream(this.upstream)
                .api(this.api)
                .token(this.token)
                .commit(this.commit)
                .logs(this.logs);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "BuildRequest[upstream, api, token, commit, logs]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String upstream;
        private @Nullable String api;
        private @Nullable String token;
        private @Nullable String commit;
        private @Nullable String logs;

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
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
            return this;
        }

        /**
         * Sets logs.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder logs(final @Nullable String value) {
            this.logs = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public BuildRequest build() {
            return new BuildRequest(
                    Objects.requireNonNull(this.upstream, "upstream"),
                    Objects.requireNonNull(this.api, "api"),
                    Objects.requireNonNull(this.token, "token"),
                    Objects.requireNonNull(this.commit, "commit"),
                    this.logs);
        }
    }
}
