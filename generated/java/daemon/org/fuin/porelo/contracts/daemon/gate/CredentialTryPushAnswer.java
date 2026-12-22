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
 * The answer of CredentialTryPush.
 *
 * @param accepted The member accepted.
 * @param fingerprint The member fingerprint.
 * @param message The member message.
 */
public record CredentialTryPushAnswer(boolean accepted, String fingerprint, String message)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialTryPushAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean accepted = members_.required("accepted", Shapes.TRUTH);
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        final String message = members_.required("message", Shapes.TEXT);
                        if (!members_.sound()
                                || accepted == null
                                || fingerprint == null
                                || message == null) {
                            return null;
                        }
                        return new CredentialTryPushAnswer(accepted, fingerprint, message);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialTryPushAnswer {
        Objects.requireNonNull(fingerprint, "fingerprint");
        Objects.requireNonNull(message, "message");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialTryPushAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("accepted", this.accepted);
        document.put("fingerprint", this.fingerprint);
        document.put("message", this.message);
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
                .accepted(this.accepted)
                .fingerprint(this.fingerprint)
                .message(this.message);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialTryPushAnswer[accepted, fingerprint, message]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean accepted;
        private @Nullable String fingerprint;
        private @Nullable String message;

        private Builder() {}

        /**
         * Sets accepted.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder accepted(final boolean value) {
            this.accepted = value;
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
         * Sets message.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder message(final String value) {
            this.message = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialTryPushAnswer build() {
            return new CredentialTryPushAnswer(
                    Objects.requireNonNull(this.accepted, "accepted"),
                    Objects.requireNonNull(this.fingerprint, "fingerprint"),
                    Objects.requireNonNull(this.message, "message"));
        }
    }
}
