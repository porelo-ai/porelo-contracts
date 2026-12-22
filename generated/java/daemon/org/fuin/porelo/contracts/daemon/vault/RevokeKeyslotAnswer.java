package org.fuin.porelo.contracts.daemon.vault;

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
 * The answer of RevokeKeyslot.
 *
 * @param outcome REVOKED, NO_SUCH_SLOT, LAST_WAY_IN, VAULT_LOCKED, VAULT_WITHOUT_KEYSLOTS or
 *     FAILED.
 * @param remaining What can still open the vault afterwards, so a screen can say it without asking
 *     again.
 * @param detail The member detail.
 */
public record RevokeKeyslotAnswer(String outcome, List<Keyslot> remaining, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RevokeKeyslotAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final List<Keyslot> remaining =
                                members_.required("remaining", Shapes.list(Keyslot.SHAPE));
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || remaining == null
                                || detail == null) {
                            return null;
                        }
                        return new RevokeKeyslotAnswer(outcome, remaining, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public RevokeKeyslotAnswer {
        Objects.requireNonNull(outcome, "outcome");
        remaining = List.copyOf(remaining);
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RevokeKeyslotAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("remaining", Shapes.each(this.remaining, each1 -> each1.toDocument()));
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
        return new Builder().outcome(this.outcome).remaining(this.remaining).detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RevokeKeyslotAnswer[outcome, remaining, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable List<Keyslot> remaining;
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
         * Sets remaining.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder remaining(final List<Keyslot> value) {
            this.remaining = value;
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
        public RevokeKeyslotAnswer build() {
            return new RevokeKeyslotAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.remaining, "remaining"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
