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
 * The answer of VerifyCommitSignature.
 *
 * @param fingerprint The signing key's fingerprint, "SHA256:" and unpadded base64, as ssh-keygen
 *     prints it.
 * @param principal The principal of the allowed-signers line whose key signed it.
 */
public record VerifyCommitSignatureAnswer(String fingerprint, String principal)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<VerifyCommitSignatureAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        final String principal = members_.required("principal", Shapes.TEXT);
                        if (!members_.sound() || fingerprint == null || principal == null) {
                            return null;
                        }
                        return new VerifyCommitSignatureAnswer(fingerprint, principal);
                    });

    /** Refuses a missing member and copies the lists. */
    public VerifyCommitSignatureAnswer {
        Objects.requireNonNull(fingerprint, "fingerprint");
        Objects.requireNonNull(principal, "principal");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<VerifyCommitSignatureAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("fingerprint", this.fingerprint);
        document.put("principal", this.principal);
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
        return new Builder().fingerprint(this.fingerprint).principal(this.principal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "VerifyCommitSignatureAnswer[fingerprint, principal]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String fingerprint;
        private @Nullable String principal;

        private Builder() {}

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
         * @param value The value.
         * @return This builder.
         */
        public Builder principal(final String value) {
            this.principal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public VerifyCommitSignatureAnswer build() {
            return new VerifyCommitSignatureAnswer(
                    Objects.requireNonNull(this.fingerprint, "fingerprint"),
                    Objects.requireNonNull(this.principal, "principal"));
        }
    }
}
