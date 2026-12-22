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
 * The answer of UnlockWithShare.
 *
 * @param outcome UNLOCKED, SHARE_REJECTED, BAD_SHARE, VAULT_WITHOUT_KEYSLOTS or FAILED.
 *     SHARE_REJECTED means no slot takes the share; a malformed file or content authentication
 *     failure is FAILED. Rejection never authorizes clearing the vault.
 * @param until When the unlock runs out, RFC 3339, or "".
 * @param slot One way to open the vault.
 * @param detail The member detail.
 */
public record UnlockWithShareAnswer(
        String outcome, String until, @Nullable Keyslot slot, String detail) implements WireRecord {

    /** How it is read. */
    public static final Shape<UnlockWithShareAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String until = members_.required("until", Shapes.TEXT);
                        final Keyslot slot = members_.optional("slot", Keyslot.SHAPE);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || until == null
                                || detail == null) {
                            return null;
                        }
                        return new UnlockWithShareAnswer(outcome, until, slot, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public UnlockWithShareAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(until, "until");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<UnlockWithShareAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("until", this.until);
        if (this.slot != null) {
            document.put("slot", this.slot.toDocument());
        }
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
        return new Builder()
                .outcome(this.outcome)
                .until(this.until)
                .slot(this.slot)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "UnlockWithShareAnswer[outcome, until, slot, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String until;
        private @Nullable Keyslot slot;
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
         * Sets slot.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder slot(final @Nullable Keyslot value) {
            this.slot = value;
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
        public UnlockWithShareAnswer build() {
            return new UnlockWithShareAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.until, "until"),
                    this.slot,
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
