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
 * The answer of Say.
 *
 * @param message The file written into the outbox.
 * @param outcome WRITTEN. Not 'sent': the next pass decides that.
 */
public record SayAnswer(String message, String outcome) implements WireRecord {

    /** How it is read. */
    public static final Shape<SayAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String message = members_.required("message", Shapes.TEXT);
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        if (!members_.sound() || message == null || outcome == null) {
                            return null;
                        }
                        return new SayAnswer(message, outcome);
                    });

    /** Refuses a missing member and copies the lists. */
    public SayAnswer {
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(outcome, "outcome");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SayAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("message", this.message);
        document.put("outcome", this.outcome);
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
        return new Builder().message(this.message).outcome(this.outcome);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SayAnswer[message, outcome]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String message;
        private @Nullable String outcome;

        private Builder() {}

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SayAnswer build() {
            return new SayAnswer(
                    Objects.requireNonNull(this.message, "message"),
                    Objects.requireNonNull(this.outcome, "outcome"));
        }
    }
}
