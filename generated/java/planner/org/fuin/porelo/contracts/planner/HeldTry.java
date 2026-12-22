package org.fuin.porelo.contracts.planner;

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
 * One try of a held save that ended refused or held.
 *
 * @param at When the try ended, in UTC.
 * @param result REFUSED when the store refused it before it wrote anything; HELD when it may stand
 *     in part.
 * @param reason Why the try ended so, in one plain sentence of the planner's fixed words, as a
 *     save's `reason` is.
 * @param answer The forge's answer to the try; absent when it gave none.
 * @param outcomes How each command of the try ended, for one call over several commands that failed
 *     whole; absent for a try of one command.
 */
public record HeldTry(
        String at,
        String result,
        String reason,
        @Nullable HeldAnswer answer,
        @Nullable List<HeldOutcome> outcomes)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldTry> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String at = members_.required("at", Shapes.TEXT);
                        final String result = members_.required("result", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final HeldAnswer answer = members_.optional("answer", HeldAnswer.SHAPE);
                        final List<HeldOutcome> outcomes =
                                members_.optional("outcomes", Shapes.list(HeldOutcome.SHAPE));
                        if (!members_.sound() || at == null || result == null || reason == null) {
                            return null;
                        }
                        return new HeldTry(at, result, reason, answer, outcomes);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldTry {
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(result, "result");
        Objects.requireNonNull(reason, "reason");
        outcomes = outcomes == null ? null : List.copyOf(outcomes);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldTry> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("at", this.at);
        document.put("result", this.result);
        document.put("reason", this.reason);
        if (this.answer != null) {
            document.put("answer", this.answer.toDocument());
        }
        if (this.outcomes != null) {
            document.put("outcomes", Shapes.each(this.outcomes, each1 -> each1.toDocument()));
        }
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
                .at(this.at)
                .result(this.result)
                .reason(this.reason)
                .answer(this.answer)
                .outcomes(this.outcomes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldTry[at, result, reason, answer, outcomes]";
    }

    /** The words {@code result} has today; a reader passes over one it does not know. */
    public static final class ResultWords {
        /** REFUSED. */
        public static final String REFUSED = "REFUSED";

        /** HELD. */
        public static final String HELD = "HELD";

        private ResultWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String at;
        private @Nullable String result;
        private @Nullable String reason;
        private @Nullable HeldAnswer answer;
        private @Nullable List<HeldOutcome> outcomes;

        private Builder() {}

        /**
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets result.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder result(final String value) {
            this.result = value;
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
         * Sets answer.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder answer(final @Nullable HeldAnswer value) {
            this.answer = value;
            return this;
        }

        /**
         * Sets outcomes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder outcomes(final @Nullable List<HeldOutcome> value) {
            this.outcomes = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldTry build() {
            return new HeldTry(
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.result, "result"),
                    Objects.requireNonNull(this.reason, "reason"),
                    this.answer,
                    this.outcomes);
        }
    }
}
