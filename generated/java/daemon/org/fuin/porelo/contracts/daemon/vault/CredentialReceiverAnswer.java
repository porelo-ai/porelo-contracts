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
 * The answer of CredentialReceiver.
 *
 * @param outcome READY, or VAULT_LOCKED: no key is made for a vault that could not store what it
 *     receives.
 * @param key The public half, 32 bytes base64. "" unless READY.
 * @param until When the key ends, an instant. "" unless READY.
 */
public record CredentialReceiverAnswer(String outcome, String key, String until)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialReceiverAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String key = members_.required("key", Shapes.TEXT);
                        final String until = members_.required("until", Shapes.TEXT);
                        if (!members_.sound() || outcome == null || key == null || until == null) {
                            return null;
                        }
                        return new CredentialReceiverAnswer(outcome, key, until);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialReceiverAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(until, "until");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialReceiverAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("key", this.key);
        document.put("until", this.until);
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
        return new Builder().outcome(this.outcome).key(this.key).until(this.until);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialReceiverAnswer[outcome, key, until]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String key;
        private @Nullable String until;

        private Builder() {}

        /**
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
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
         * Sets until.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder until(final String value) {
            this.until = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialReceiverAnswer build() {
            return new CredentialReceiverAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.until, "until"));
        }
    }
}
