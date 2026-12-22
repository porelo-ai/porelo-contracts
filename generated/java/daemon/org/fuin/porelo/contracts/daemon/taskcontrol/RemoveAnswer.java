package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Remove.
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
 * @param work What it held, when that is why it was refused. "" otherwise.
 * @param rescuedRef Where rescued work was put. "" when none was.
 * @param removed Whether the container was removed.
 * @param detail Why, in words, for an outcome that needs one. "" otherwise.
 * @param discarded How many paths the container had that its image did not - what the agent
 *     installed inside it, which is destroyed with the container and has nowhere to arrive, unlike
 *     the workspace. Counted only when it was removed, and zero otherwise. Show it beside the
 *     removal: nothing else records that any of it existed. Absent when it was removed but the
 *     runtime could not count them: the number is unknown, never zero.
 */
public record RemoveAnswer(
        String outcome,
        String work,
        String rescuedRef,
        boolean removed,
        String detail,
        @Nullable Long discarded)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RemoveAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String work = members_.required("work", Shapes.TEXT);
                        final String rescuedRef = members_.required("rescuedRef", Shapes.TEXT);
                        final Boolean removed = members_.required("removed", Shapes.TRUTH);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final Long discarded = members_.optional("discarded", Shapes.WHOLE);
                        if (!members_.sound()
                                || outcome == null
                                || work == null
                                || rescuedRef == null
                                || removed == null
                                || detail == null) {
                            return null;
                        }
                        return new RemoveAnswer(
                                outcome, work, rescuedRef, removed, detail, discarded);
                    });

    /** Refuses a missing member and copies the lists. */
    public RemoveAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(work, "work");
        Objects.requireNonNull(rescuedRef, "rescuedRef");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RemoveAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("work", this.work);
        document.put("rescuedRef", this.rescuedRef);
        document.put("removed", this.removed);
        document.put("detail", this.detail);
        if (this.discarded != null) {
            document.put("discarded", this.discarded);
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
                .work(this.work)
                .rescuedRef(this.rescuedRef)
                .removed(this.removed)
                .detail(this.detail)
                .discarded(this.discarded);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RemoveAnswer[outcome, work, rescuedRef, removed, detail, discarded]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String work;
        private @Nullable String rescuedRef;
        private @Nullable Boolean removed;
        private @Nullable String detail;
        private @Nullable Long discarded;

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
         * Sets work.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder work(final String value) {
            this.work = value;
            return this;
        }

        /**
         * Sets rescuedRef.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder rescuedRef(final String value) {
            this.rescuedRef = value;
            return this;
        }

        /**
         * Sets removed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder removed(final boolean value) {
            this.removed = value;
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
         * Sets discarded.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder discarded(final @Nullable Long value) {
            this.discarded = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RemoveAnswer build() {
            return new RemoveAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.work, "work"),
                    Objects.requireNonNull(this.rescuedRef, "rescuedRef"),
                    Objects.requireNonNull(this.removed, "removed"),
                    Objects.requireNonNull(this.detail, "detail"),
                    this.discarded);
        }
    }
}
