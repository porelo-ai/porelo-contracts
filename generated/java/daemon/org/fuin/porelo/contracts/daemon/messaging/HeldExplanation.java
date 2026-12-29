package org.fuin.porelo.contracts.daemon.messaging;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One explanation why a message waits. A reader shows the texts as they stand and words none of its
 * own; a summary that several of them share it shows once.
 *
 * @param ruleId The filter's rule, as Finding.ruleId of the contract Filter; "" for an explanation
 *     of Porelo's.
 * @param summary One short sentence, never with a part of the message: the finding's own summary,
 *     unchanged, or Porelo's.
 * @param reason The explanation in full: the finding's own reason, unchanged, or Porelo's.
 */
public record HeldExplanation(String ruleId, String summary, String reason) implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldExplanation> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String ruleId = members_.required("ruleId", Shapes.TEXT);
                        final String summary = members_.required("summary", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        if (!members_.sound()
                                || ruleId == null
                                || summary == null
                                || reason == null) {
                            return null;
                        }
                        return new HeldExplanation(ruleId, summary, reason);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldExplanation {
        Objects.requireNonNull(ruleId, "ruleId");
        Objects.requireNonNull(summary, "summary");
        Objects.requireNonNull(reason, "reason");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldExplanation> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("ruleId", this.ruleId);
        document.put("summary", this.summary);
        document.put("reason", this.reason);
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
        return new Builder().ruleId(this.ruleId).summary(this.summary).reason(this.reason);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldExplanation[ruleId, summary, reason]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String ruleId;
        private @Nullable String summary;
        private @Nullable String reason;

        private Builder() {}

        /**
         * Sets ruleId.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ruleId(final String value) {
            this.ruleId = value;
            return this;
        }

        /**
         * Sets summary.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder summary(final String value) {
            this.summary = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final String value) {
            this.reason = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldExplanation build() {
            return new HeldExplanation(
                    Objects.requireNonNull(this.ruleId, "ruleId"),
                    Objects.requireNonNull(this.summary, "summary"),
                    Objects.requireNonNull(this.reason, "reason"));
        }
    }
}
