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
 * The request of Certify.
 *
 * @param start The member start.
 * @param certificate The member certificate.
 * @param refused The member refused.
 */
public record CertifyRequest(String start, @Nullable String certificate, @Nullable String refused)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CertifyRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String start = members_.required("start", Shapes.TEXT);
                        final String certificate = members_.optional("certificate", Shapes.TEXT);
                        final String refused = members_.optional("refused", Shapes.TEXT);
                        if (!members_.sound() || start == null) {
                            return null;
                        }
                        return new CertifyRequest(start, certificate, refused);
                    });

    /** Refuses a missing member and copies the lists. */
    public CertifyRequest {
        Objects.requireNonNull(start, "start");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CertifyRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("start", this.start);
        if (this.certificate != null) {
            document.put("certificate", this.certificate);
        }
        if (this.refused != null) {
            document.put("refused", this.refused);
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
        return new Builder().start(this.start).certificate(this.certificate).refused(this.refused);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CertifyRequest[start, certificate, refused]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String start;
        private @Nullable String certificate;
        private @Nullable String refused;

        private Builder() {}

        /**
         * Sets start.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder start(final String value) {
            this.start = value;
            return this;
        }

        /**
         * Sets certificate.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder certificate(final @Nullable String value) {
            this.certificate = value;
            return this;
        }

        /**
         * Sets refused.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refused(final @Nullable String value) {
            this.refused = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CertifyRequest build() {
            return new CertifyRequest(
                    Objects.requireNonNull(this.start, "start"), this.certificate, this.refused);
        }
    }
}
