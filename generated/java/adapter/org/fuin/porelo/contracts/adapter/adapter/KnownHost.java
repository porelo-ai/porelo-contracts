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
 * A host of the forge beyond its git addresses (raw content, API) and the label Porelo shows for
 * it.
 *
 * @param host The member host.
 * @param label The member label.
 */
public record KnownHost(String host, String label) implements WireRecord {

    /** How it is read. */
    public static final Shape<KnownHost> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String host = members_.required("host", Shapes.TEXT);
                        final String label = members_.required("label", Shapes.TEXT);
                        if (!members_.sound() || host == null || label == null) {
                            return null;
                        }
                        return new KnownHost(host, label);
                    });

    /** Refuses a missing member and copies the lists. */
    public KnownHost {
        Objects.requireNonNull(host, "host");
        Objects.requireNonNull(label, "label");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<KnownHost> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("host", this.host);
        document.put("label", this.label);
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
        return new Builder().host(this.host).label(this.label);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "KnownHost[host, label]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String host;
        private @Nullable String label;

        private Builder() {}

        /**
         * Sets host.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder host(final String value) {
            this.host = value;
            return this;
        }

        /**
         * Sets label.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder label(final String value) {
            this.label = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public KnownHost build() {
            return new KnownHost(
                    Objects.requireNonNull(this.host, "host"),
                    Objects.requireNonNull(this.label, "label"));
        }
    }
}
