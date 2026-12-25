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
 * How many sub-agents one lane has, at most as many as the person set for it, and none where the
 * person set none.
 *
 * @param lane The lane, as the placements name it.
 * @param count The member count.
 */
public record PlanSubAgentsChange(String lane, long count) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanSubAgentsChange> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String lane = members_.required("lane", Shapes.TEXT);
                        final Long count = members_.required("count", Shapes.WHOLE);
                        if (!members_.sound() || lane == null || count == null) {
                            return null;
                        }
                        return new PlanSubAgentsChange(lane, count);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanSubAgentsChange {
        Objects.requireNonNull(lane, "lane");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanSubAgentsChange> read(final @Nullable Object document) {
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
        document.put("lane", this.lane);
        document.put("count", this.count);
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
        return new Builder().lane(this.lane).count(this.count);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanSubAgentsChange[lane, count]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param lane As {@link PlanSubAgentsChange#lane}.
     * @param count As {@link PlanSubAgentsChange#count}.
     */
    public record Draft(@Nullable String lane, @Nullable Long count) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("lane", Shapes.TEXT),
                                        members_.required("count", Shapes.WHOLE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanSubAgentsChange.Draft[lane, count]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String lane;
        private @Nullable Long count;

        private Builder() {}

        /**
         * Sets lane.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lane(final String value) {
            this.lane = value;
            return this;
        }

        /**
         * Sets count.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder count(final long value) {
            this.count = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanSubAgentsChange build() {
            return new PlanSubAgentsChange(
                    Objects.requireNonNull(this.lane, "lane"),
                    Objects.requireNonNull(this.count, "count"));
        }
    }
}
