package org.fuin.porelo.contracts.daemon.agents;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of AgentSignInWait.
 *
 * @param stored Whether the vault holds the agent's credential now.
 * @param reason Why not: the sign-in's outcome (NOTHING_TO_COLLECT, FAILED, NO_PROVIDER, ...),
 *     VAULT_LOCKED, NOT_SIGNED_IN, CANNOT_SAY, NONE_RUNNING or TIMED_OUT; "" when stored.
 */
public record AgentSignInWaitAnswer(boolean stored, String reason) implements WireRecord {

    /** How it is read. */
    public static final Shape<AgentSignInWaitAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean stored = members_.required("stored", Shapes.TRUTH);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        if (!members_.sound() || stored == null || reason == null) {
                            return null;
                        }
                        return new AgentSignInWaitAnswer(stored, reason);
                    });

    /** Refuses a missing member and copies the lists. */
    public AgentSignInWaitAnswer {
        Objects.requireNonNull(reason, "reason");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AgentSignInWaitAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("stored", this.stored);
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
        return new Builder().stored(this.stored).reason(this.reason);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AgentSignInWaitAnswer[stored, reason]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean stored;
        private @Nullable String reason;

        private Builder() {}

        /**
         * Sets stored.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stored(final boolean value) {
            this.stored = value;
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
        public AgentSignInWaitAnswer build() {
            return new AgentSignInWaitAnswer(
                    Objects.requireNonNull(this.stored, "stored"),
                    Objects.requireNonNull(this.reason, "reason"));
        }
    }
}
