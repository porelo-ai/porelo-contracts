package org.fuin.porelo.contracts.adapter.adapter;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A web host and the API host that answers for it, both lower-case DNS names.
 *
 * @param web The member web.
 * @param api The member api.
 */
public record ApiAlias(String web, String api) implements WireRecord {

    /** How it is read. */
    public static final Shape<ApiAlias> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String web = members_.required("web", Shapes.TEXT);
                        final String api = members_.required("api", Shapes.TEXT);
                        if (!members_.sound() || web == null || api == null) {
                            return null;
                        }
                        return new ApiAlias(web, api);
                    });

    /** Refuses a missing member and copies the lists. */
    public ApiAlias {
        Objects.requireNonNull(web, "web");
        Objects.requireNonNull(api, "api");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ApiAlias> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("web", this.web);
        document.put("api", this.api);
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
        return new Builder().web(this.web).api(this.api);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ApiAlias[web, api]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String web;
        private @Nullable String api;

        private Builder() {}

        /**
         * Sets web.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder web(final String value) {
            this.web = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ApiAlias build() {
            return new ApiAlias(
                    Objects.requireNonNull(this.web, "web"),
                    Objects.requireNonNull(this.api, "api"));
        }
    }
}
