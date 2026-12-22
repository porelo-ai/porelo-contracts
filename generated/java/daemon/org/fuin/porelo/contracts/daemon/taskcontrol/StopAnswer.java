package org.fuin.porelo.contracts.daemon.taskcontrol;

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
 * The answer of Stop.
 *
 * @param outcome What became of a Stop or a Remove. One enumeration serves both because one
 *     enumeration implements both. A client should render every value it can receive: a refusal is
 *     the interesting outcome, not an error case. - `NOT_A_TASK`: Stop: the name is not one Porelo
 *     created. Nothing was touched. - `NOTHING_TO_STOP`: Stop: no container and no helpers by that
 *     name. - `STOPPED`: Stop: the container is down and the helpers are gone. - `HOLDS_WORK`:
 *     Stop: refused, because the task holds commits that never reached the gate. work says what.
 *     Re-ask Remove with force to discard it, or with rescue to push it into the mirror first. -
 *     `NOTHING_KNOWS`: Stop: nothing could say whether there was work, so it was not removed. -
 *     `RESCUE_NEEDS_IT_RUNNING`: Stop: rescue was asked for, but the container is already down and
 *     cannot be read. - `RESCUE_FAILED`: Stop: rescue was attempted and failed. detail says why.
 *     Nothing was removed. - `REMOVED`: Remove: the container was removed and its helpers were
 *     already gone. - `STILL_RUNNING`: Remove: refused because the task is running. Stop it, or ask
 *     again with force.
 * @param helpers How many helper processes were stopped.
 * @param surviving The names of what is still alive afterwards: helpers and the container. Worth
 *     showing when it is not empty.
 * @param detail Why, in words, for an outcome that needs one. "" otherwise.
 */
public record StopAnswer(String outcome, long helpers, List<String> surviving, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StopAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final Long helpers = members_.required("helpers", Shapes.WHOLE);
                        final List<String> surviving =
                                members_.required("surviving", Shapes.list(Shapes.TEXT));
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || helpers == null
                                || surviving == null
                                || detail == null) {
                            return null;
                        }
                        return new StopAnswer(outcome, helpers, surviving, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public StopAnswer {
        Objects.requireNonNull(outcome, "outcome");
        surviving = List.copyOf(surviving);
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StopAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("helpers", this.helpers);
        document.put("surviving", this.surviving);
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
                .helpers(this.helpers)
                .surviving(this.surviving)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StopAnswer[outcome, helpers, surviving, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable Long helpers;
        private @Nullable List<String> surviving;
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
         * Sets helpers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder helpers(final long value) {
            this.helpers = value;
            return this;
        }

        /**
         * Sets surviving.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder surviving(final List<String> value) {
            this.surviving = value;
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
        public StopAnswer build() {
            return new StopAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.helpers, "helpers"),
                    Objects.requireNonNull(this.surviving, "surviving"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
