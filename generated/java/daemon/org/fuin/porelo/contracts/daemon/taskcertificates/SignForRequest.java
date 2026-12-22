package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of SignFor.
 *
 * @param service The member service.
 * @param bytes The member bytes.
 */
public record SignForRequest(String service, String bytes) implements WireRecord {

    /** How it is read. */
    public static final Shape<SignForRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String service = members_.required("service", Shapes.TEXT);
                        final String bytes = members_.required("bytes", Shapes.TEXT);
                        if (!members_.sound() || service == null || bytes == null) {
                            return null;
                        }
                        return new SignForRequest(service, bytes);
                    });

    /** Refuses a missing member and copies the lists. */
    public SignForRequest {
        Objects.requireNonNull(service, "service");
        Objects.requireNonNull(bytes, "bytes");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SignForRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("service", this.service);
        document.put("bytes", this.bytes);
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
        return new Builder().service(this.service).bytes(this.bytes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SignForRequest[service, bytes]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String service;
        private @Nullable String bytes;

        private Builder() {}

        /**
         * Sets service.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder service(final String value) {
            this.service = value;
            return this;
        }

        /**
         * Sets bytes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bytes(final String value) {
            this.bytes = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SignForRequest build() {
            return new SignForRequest(
                    Objects.requireNonNull(this.service, "service"),
                    Objects.requireNonNull(this.bytes, "bytes"));
        }
    }
}
