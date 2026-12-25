package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One change of the inputs of a running plan by its assistant.
 *
 * @param change What changes: exactly one of the members; none or several are refused as
 *     InvalidSettings.
 * @param reason Why, one line of words, kept in the plan's events.
 * @param seen The plan's revision the person saw.
 */
public record PlanInputChangeRequest(PlanInputChange change, String reason, PlanSeen seen)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanInputChangeRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final PlanInputChange change =
                                members_.required("change", PlanInputChange.SHAPE);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final PlanSeen seen = members_.required("seen", PlanSeen.SHAPE);
                        if (!members_.sound() || change == null || reason == null || seen == null) {
                            return null;
                        }
                        return new PlanInputChangeRequest(change, reason, seen);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanInputChangeRequest {
        Objects.requireNonNull(change, "change");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(seen, "seen");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanInputChangeRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("change", this.change.toDocument());
        document.put("reason", this.reason);
        document.put("seen", this.seen.toDocument());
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
        return new Builder().change(this.change).reason(this.reason).seen(this.seen);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanInputChangeRequest[change, reason, seen]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param change As {@link PlanInputChangeRequest#change}.
     * @param reason As {@link PlanInputChangeRequest#reason}.
     * @param seen As {@link PlanInputChangeRequest#seen}.
     */
    public record Draft(
            PlanInputChange.@Nullable Draft change,
            @Nullable String reason,
            PlanSeen.@Nullable Draft seen) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("change", PlanInputChange.Draft.SHAPE),
                                        members_.required("reason", Shapes.TEXT),
                                        members_.required("seen", PlanSeen.Draft.SHAPE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanInputChangeRequest.Draft[change, reason, seen]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable PlanInputChange change;
        private @Nullable String reason;
        private @Nullable PlanSeen seen;

        private Builder() {}

        /**
         * Sets change.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder change(final PlanInputChange value) {
            this.change = value;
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
         * Sets seen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seen(final PlanSeen value) {
            this.seen = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanInputChangeRequest build() {
            return new PlanInputChangeRequest(
                    Objects.requireNonNull(this.change, "change"),
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.seen, "seen"));
        }
    }
}
