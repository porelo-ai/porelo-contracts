package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A deputy's answer to an issue that asked.
 *
 * @param answer A DeputyAnswer as the planner's answers name it, or one a later planner adds.
 * @param plan The plan whose deputy answered.
 * @param at The member at.
 * @param reason The deputy's own words for why.
 * @param askedFor The reason the issue had asked for, one of the values of `attention`.
 */
public record IssueAnswered(String answer, String plan, String at, String reason, String askedFor)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<IssueAnswered> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String answer = members_.required("answer", Shapes.TEXT);
                        final String plan = members_.required("plan", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String askedFor = members_.required("askedFor", Shapes.TEXT);
                        if (!members_.sound()
                                || answer == null
                                || plan == null
                                || at == null
                                || reason == null
                                || askedFor == null) {
                            return null;
                        }
                        return new IssueAnswered(answer, plan, at, reason, askedFor);
                    });

    /** Refuses a missing member and copies the lists. */
    public IssueAnswered {
        Objects.requireNonNull(answer, "answer");
        Objects.requireNonNull(plan, "plan");
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(askedFor, "askedFor");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssueAnswered> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("answer", this.answer);
        document.put("plan", this.plan);
        document.put("at", this.at);
        document.put("reason", this.reason);
        document.put("askedFor", this.askedFor);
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
                .answer(this.answer)
                .plan(this.plan)
                .at(this.at)
                .reason(this.reason)
                .askedFor(this.askedFor);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssueAnswered[answer, plan, at, reason, askedFor]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String answer;
        private @Nullable String plan;
        private @Nullable String at;
        private @Nullable String reason;
        private @Nullable String askedFor;

        private Builder() {}

        /**
         * Sets answer.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder answer(final String value) {
            this.answer = value;
            return this;
        }

        /**
         * Sets plan.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder plan(final String value) {
            this.plan = value;
            return this;
        }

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
         * Sets askedFor.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder askedFor(final String value) {
            this.askedFor = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public IssueAnswered build() {
            return new IssueAnswered(
                    Objects.requireNonNull(this.answer, "answer"),
                    Objects.requireNonNull(this.plan, "plan"),
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.askedFor, "askedFor"));
        }
    }
}
