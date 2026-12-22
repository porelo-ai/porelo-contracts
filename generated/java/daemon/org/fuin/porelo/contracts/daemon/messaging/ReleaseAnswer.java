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
 * The answer of Release.
 *
 * @param outcome RELEASED, REFUSED, DELIVERED_DESPITE_FILTER, NOT_DELIVERABLE, NO_SUCH_MESSAGE or
 *     AMBIGUOUS.
 * @param message The file it acted on, or "".
 * @param id The message id, or "".
 * @param detail Why, in a sentence a person reads: for NOT_DELIVERABLE, and for a message held on
 *     its way in that RELEASED gave to this task. "" otherwise. Not a contract; code is.
 * @param code Which case, for NOT_DELIVERABLE only; absent for every other outcome.
 */
public record ReleaseAnswer(
        String outcome, String message, String id, String detail, @Nullable String code)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReleaseAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String message = members_.required("message", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final String code = members_.optional("code", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || message == null
                                || id == null
                                || detail == null) {
                            return null;
                        }
                        return new ReleaseAnswer(outcome, message, id, detail, code);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReleaseAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReleaseAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("message", this.message);
        document.put("id", this.id);
        document.put("detail", this.detail);
        if (this.code != null) {
            document.put("code", this.code);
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
                .outcome(this.outcome)
                .message(this.message)
                .id(this.id)
                .detail(this.detail)
                .code(this.code);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReleaseAnswer[outcome, message, id, detail, code]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String message;
        private @Nullable String id;
        private @Nullable String detail;
        private @Nullable String code;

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
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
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
         * Sets code.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder code(final @Nullable String value) {
            this.code = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReleaseAnswer build() {
            return new ReleaseAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.message, "message"),
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.detail, "detail"),
                    this.code);
        }
    }
}
