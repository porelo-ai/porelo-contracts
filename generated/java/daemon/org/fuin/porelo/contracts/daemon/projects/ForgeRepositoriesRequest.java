package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of ForgeRepositories.
 *
 * @param instance One instance alone, as AdapterInstance.address spells it. Ignored with reading.
 * @param search Keeps the repositories whose full name holds it, case ignored.
 * @param reading The member reading.
 */
public record ForgeRepositoriesRequest(
        @Nullable String instance, @Nullable String search, @Nullable String reading)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ForgeRepositoriesRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String instance = members_.optional("instance", Shapes.TEXT);
                        final String search = members_.optional("search", Shapes.TEXT);
                        final String reading = members_.optional("reading", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new ForgeRepositoriesRequest(instance, search, reading);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ForgeRepositoriesRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.instance != null) {
            document.put("instance", this.instance);
        }
        if (this.search != null) {
            document.put("search", this.search);
        }
        if (this.reading != null) {
            document.put("reading", this.reading);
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
        return new Builder().instance(this.instance).search(this.search).reading(this.reading);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ForgeRepositoriesRequest[instance, search, reading]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String instance;
        private @Nullable String search;
        private @Nullable String reading;

        private Builder() {}

        /**
         * Sets instance.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder instance(final @Nullable String value) {
            this.instance = value;
            return this;
        }

        /**
         * Sets search.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder search(final @Nullable String value) {
            this.search = value;
            return this;
        }

        /**
         * Sets reading.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reading(final @Nullable String value) {
            this.reading = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ForgeRepositoriesRequest build() {
            return new ForgeRepositoriesRequest(this.instance, this.search, this.reading);
        }
    }
}
