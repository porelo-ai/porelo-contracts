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
 * The answer of ReceiveCredential.
 *
 * @param outcome STORED, EXISTS (kept, as replace was false), RESERVED (a name Porelo keeps for
 *     itself, never stored by a carry), VAULT_LOCKED, NO_RECEIVER (no live key: used or past five
 *     minutes) or REFUSED (sealed to another key, or for another name or kind).
 * @param detail Why it was not stored. "" when stored. Never the value.
 */
public record ReceiveCredentialAnswer(String outcome, String detail) implements WireRecord {

    /** How it is read. */
    public static final Shape<ReceiveCredentialAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || outcome == null || detail == null) {
                            return null;
                        }
                        return new ReceiveCredentialAnswer(outcome, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReceiveCredentialAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReceiveCredentialAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("detail", this.detail);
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
        return new Builder().outcome(this.outcome).detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReceiveCredentialAnswer[outcome, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String detail;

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
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReceiveCredentialAnswer build() {
            return new ReceiveCredentialAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
