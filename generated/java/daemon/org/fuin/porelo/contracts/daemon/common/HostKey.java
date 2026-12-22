package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One key a host offers, as this machine saw it.
 *
 * @param type The algorithm, as ssh names it.
 * @param fingerprint SHA256:... - the form ssh itself prints, and the form a person is told out of
 *     band.
 */
public record HostKey(String type, String fingerprint) implements WireRecord {

    /** How it is read. */
    public static final Shape<HostKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String type = members_.required("type", Shapes.TEXT);
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        if (!members_.sound() || type == null || fingerprint == null) {
                            return null;
                        }
                        return new HostKey(type, fingerprint);
                    });

    /** Refuses a missing member and copies the lists. */
    public HostKey {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(fingerprint, "fingerprint");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostKey> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("type", this.type);
        document.put("fingerprint", this.fingerprint);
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
        return new Builder().type(this.type).fingerprint(this.fingerprint);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostKey[type, fingerprint]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String type;
        private @Nullable String fingerprint;

        private Builder() {}

        /**
         * Sets type.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder type(final String value) {
            this.type = value;
            return this;
        }

        /**
         * Sets fingerprint.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fingerprint(final String value) {
            this.fingerprint = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostKey build() {
            return new HostKey(
                    Objects.requireNonNull(this.type, "type"),
                    Objects.requireNonNull(this.fingerprint, "fingerprint"));
        }
    }
}
