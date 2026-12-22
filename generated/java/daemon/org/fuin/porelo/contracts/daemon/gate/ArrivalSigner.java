package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Who signed an accepted arrival.
 *
 * @param kind person or task.
 * @param fingerprint The signing key's fingerprint, SHA256:...
 * @param principal The principal it was judged as; null when it has none.
 * @param certificate certificate or recorded; null when it has none.
 * @param signed_by The fingerprint of the key that certified it, SHA256:...; null when it has none.
 */
public record ArrivalSigner(
        String kind,
        String fingerprint,
        @Nullable String principal,
        @Nullable String certificate,
        @Nullable String signed_by)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ArrivalSigner> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        final String principal = members_.nullable("principal", Shapes.TEXT);
                        final String certificate = members_.nullable("certificate", Shapes.TEXT);
                        final String signed_by = members_.nullable("signed_by", Shapes.TEXT);
                        if (!members_.sound() || kind == null || fingerprint == null) {
                            return null;
                        }
                        return new ArrivalSigner(
                                kind, fingerprint, principal, certificate, signed_by);
                    });

    /** Refuses a missing member and copies the lists. */
    public ArrivalSigner {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(fingerprint, "fingerprint");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ArrivalSigner> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("fingerprint", this.fingerprint);
        document.put("principal", this.principal);
        document.put("certificate", this.certificate);
        document.put("signed_by", this.signed_by);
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
                .kind(this.kind)
                .fingerprint(this.fingerprint)
                .principal(this.principal)
                .certificate(this.certificate)
                .signed_by(this.signed_by);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ArrivalSigner[kind, fingerprint, principal, certificate, signed_by]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String fingerprint;
        private @Nullable String principal;
        private @Nullable String certificate;
        private @Nullable String signed_by;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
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
         * Sets principal.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder principal(final @Nullable String value) {
            this.principal = value;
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
         * Sets signed_by.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder signed_by(final @Nullable String value) {
            this.signed_by = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ArrivalSigner build() {
            return new ArrivalSigner(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.fingerprint, "fingerprint"),
                    this.principal,
                    this.certificate,
                    this.signed_by);
        }
    }
}
