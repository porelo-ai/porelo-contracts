package org.fuin.porelo.contracts.daemon.egress;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of SetClearance.
 *
 * @param outcome CHANGED, UNCHANGED, PREVIEWED, NO_SUCH_TASK, NOT_RUNNING, UNKNOWN_MODE,
 *     NOT_RECORDED or FAILED. UNCHANGED is not a failure: it was already in that mode and nothing
 *     was restarted, which is worth saying rather than reporting a change that did not happen.
 * @param was The mode before. "" for a task started before this was recorded.
 * @param now The mode after. "" when nothing changed.
 * @param detail The member detail.
 */
public record SetClearanceAnswer(String outcome, String was, String now, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SetClearanceAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String was = members_.required("was", Shapes.TEXT);
                        final String now = members_.required("now", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || was == null
                                || now == null
                                || detail == null) {
                            return null;
                        }
                        return new SetClearanceAnswer(outcome, was, now, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public SetClearanceAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(was, "was");
        Objects.requireNonNull(now, "now");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SetClearanceAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("was", this.was);
        document.put("now", this.now);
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
        return new Builder().outcome(this.outcome).was(this.was).now(this.now).detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SetClearanceAnswer[outcome, was, now, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String was;
        private @Nullable String now;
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
         * Sets was.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder was(final String value) {
            this.was = value;
            return this;
        }

        /**
         * Sets now.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder now(final String value) {
            this.now = value;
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
        public SetClearanceAnswer build() {
            return new SetClearanceAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.was, "was"),
                    Objects.requireNonNull(this.now, "now"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
