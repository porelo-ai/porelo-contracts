package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of WriteDestination.
 *
 * @param name The member name.
 * @param label The member label.
 * @param upstream The member upstream.
 * @param authHeader Default: "Authorization".
 * @param authPrefix The member authPrefix.
 * @param authQuery The member authQuery.
 * @param dryRun The member dryRun.
 */
public record WriteDestinationRequest(
        String name,
        @Nullable String label,
        String upstream,
        @Nullable String authHeader,
        @Nullable String authPrefix,
        @Nullable String authQuery,
        @Nullable Boolean dryRun)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WriteDestinationRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String label = members_.optional("label", Shapes.TEXT);
                        final String upstream = members_.required("upstream", Shapes.TEXT);
                        final String authHeader = members_.optional("authHeader", Shapes.TEXT);
                        final String authPrefix = members_.optional("authPrefix", Shapes.TEXT);
                        final String authQuery = members_.optional("authQuery", Shapes.TEXT);
                        final Boolean dryRun = members_.optional("dryRun", Shapes.TRUTH);
                        if (!members_.sound() || name == null || upstream == null) {
                            return null;
                        }
                        return new WriteDestinationRequest(
                                name, label, upstream, authHeader, authPrefix, authQuery, dryRun);
                    });

    /** Refuses a missing member and copies the lists. */
    public WriteDestinationRequest {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(upstream, "upstream");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WriteDestinationRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        if (this.label != null) {
            document.put("label", this.label);
        }
        document.put("upstream", this.upstream);
        if (this.authHeader != null) {
            document.put("authHeader", this.authHeader);
        }
        if (this.authPrefix != null) {
            document.put("authPrefix", this.authPrefix);
        }
        if (this.authQuery != null) {
            document.put("authQuery", this.authQuery);
        }
        if (this.dryRun != null) {
            document.put("dryRun", this.dryRun);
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
                .name(this.name)
                .label(this.label)
                .upstream(this.upstream)
                .authHeader(this.authHeader)
                .authPrefix(this.authPrefix)
                .authQuery(this.authQuery)
                .dryRun(this.dryRun);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WriteDestinationRequest[name, label, upstream, authHeader, authPrefix, authQuery,"
                   + " dryRun]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String label;
        private @Nullable String upstream;
        private @Nullable String authHeader;
        private @Nullable String authPrefix;
        private @Nullable String authQuery;
        private @Nullable Boolean dryRun;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets label.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder label(final @Nullable String value) {
            this.label = value;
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
         * Sets authHeader.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder authHeader(final @Nullable String value) {
            this.authHeader = value;
            return this;
        }

        /**
         * Sets authPrefix.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder authPrefix(final @Nullable String value) {
            this.authPrefix = value;
            return this;
        }

        /**
         * Sets authQuery.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder authQuery(final @Nullable String value) {
            this.authQuery = value;
            return this;
        }

        /**
         * Sets dryRun.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder dryRun(final @Nullable Boolean value) {
            this.dryRun = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WriteDestinationRequest build() {
            return new WriteDestinationRequest(
                    Objects.requireNonNull(this.name, "name"),
                    this.label,
                    Objects.requireNonNull(this.upstream, "upstream"),
                    this.authHeader,
                    this.authPrefix,
                    this.authQuery,
                    this.dryRun);
        }
    }
}
