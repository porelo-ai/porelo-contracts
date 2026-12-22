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
 * Ends the plan the person saw, while it runs.
 *
 * @param seen The plan's revision the person saw.
 */
public record PlanEndRequest(PlanSeen seen) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanEndRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final PlanSeen seen = members_.required("seen", PlanSeen.SHAPE);
                        if (!members_.sound() || seen == null) {
                            return null;
                        }
                        return new PlanEndRequest(seen);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanEndRequest {
        Objects.requireNonNull(seen, "seen");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanEndRequest> read(final @Nullable Object document) {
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
        return new Builder().seen(this.seen);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanEndRequest[seen]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param seen As {@link PlanEndRequest#seen}.
     */
    public record Draft(PlanSeen.@Nullable Draft seen) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ -> new Draft(members_.required("seen", PlanSeen.Draft.SHAPE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanEndRequest.Draft[seen]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable PlanSeen seen;

        private Builder() {}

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
        public PlanEndRequest build() {
            return new PlanEndRequest(Objects.requireNonNull(this.seen, "seen"));
        }
    }
}
