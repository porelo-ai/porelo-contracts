package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What a start asks a person's computer to certify: the key of the one principal, until the end.
 *
 * @param start The id of this one wait, for Certify.
 * @param key The task's public key, ssh-ed25519 AAAA...
 * @param principal The one principal the certificate names, task:&lt;project&gt;:&lt;task&gt;.
 * @param key_id The certificate's key id.
 * @param valid_before When it ends, ISO-8601 in UTC.
 * @param certifiers The keys that may certify, as TaskCertificates says whose they are; empty for a
 *     task with no project, which its starter's key certifies.
 */
public record CertificateAsk(
        String start,
        String key,
        String principal,
        String key_id,
        String valid_before,
        List<String> certifiers)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CertificateAsk> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String start = members_.required("start", Shapes.TEXT);
                        final String key = members_.required("key", Shapes.TEXT);
                        final String principal = members_.required("principal", Shapes.TEXT);
                        final String key_id = members_.required("key_id", Shapes.TEXT);
                        final String valid_before = members_.required("valid_before", Shapes.TEXT);
                        final List<String> certifiers =
                                members_.required("certifiers", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || start == null
                                || key == null
                                || principal == null
                                || key_id == null
                                || valid_before == null
                                || certifiers == null) {
                            return null;
                        }
                        return new CertificateAsk(
                                start, key, principal, key_id, valid_before, certifiers);
                    });

    /** Refuses a missing member and copies the lists. */
    public CertificateAsk {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(principal, "principal");
        Objects.requireNonNull(key_id, "key_id");
        Objects.requireNonNull(valid_before, "valid_before");
        certifiers = List.copyOf(certifiers);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CertificateAsk> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("start", this.start);
        document.put("key", this.key);
        document.put("principal", this.principal);
        document.put("key_id", this.key_id);
        document.put("valid_before", this.valid_before);
        document.put("certifiers", this.certifiers);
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
                .start(this.start)
                .key(this.key)
                .principal(this.principal)
                .key_id(this.key_id)
                .valid_before(this.valid_before)
                .certifiers(this.certifiers);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CertificateAsk[start, key, principal, key_id, valid_before, certifiers]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String start;
        private @Nullable String key;
        private @Nullable String principal;
        private @Nullable String key_id;
        private @Nullable String valid_before;
        private @Nullable List<String> certifiers;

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
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
            return this;
        }

        /**
         * Sets principal.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder principal(final String value) {
            this.principal = value;
            return this;
        }

        /**
         * Sets key_id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key_id(final String value) {
            this.key_id = value;
            return this;
        }

        /**
         * Sets valid_before.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder valid_before(final String value) {
            this.valid_before = value;
            return this;
        }

        /**
         * Sets certifiers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder certifiers(final List<String> value) {
            this.certifiers = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CertificateAsk build() {
            return new CertificateAsk(
                    Objects.requireNonNull(this.start, "start"),
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.principal, "principal"),
                    Objects.requireNonNull(this.key_id, "key_id"),
                    Objects.requireNonNull(this.valid_before, "valid_before"),
                    Objects.requireNonNull(this.certifiers, "certifiers"));
        }
    }
}
