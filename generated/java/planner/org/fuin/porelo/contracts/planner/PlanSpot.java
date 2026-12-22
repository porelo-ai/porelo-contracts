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
 * Where a group stands.
 *
 * @param lane The lane, as the group's placement names it.
 * @param subLane The sub-lane, as the group's placement names it; absent when the agent works it
 *     itself.
 * @param start When the forecast starts the group; absent where it has no start.
 * @param end When the forecast ends the group; absent where it has no end.
 */
public record PlanSpot(
        String lane, @Nullable String subLane, @Nullable String start, @Nullable String end)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanSpot> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String lane = members_.required("lane", Shapes.TEXT);
                        final String subLane = members_.optional("subLane", Shapes.TEXT);
                        final String start = members_.optional("start", Shapes.TEXT);
                        final String end = members_.optional("end", Shapes.TEXT);
                        if (!members_.sound() || lane == null) {
                            return null;
                        }
                        return new PlanSpot(lane, subLane, start, end);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanSpot {
        Objects.requireNonNull(lane, "lane");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanSpot> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("lane", this.lane);
        if (this.subLane != null) {
            document.put("subLane", this.subLane);
        }
        if (this.start != null) {
            document.put("start", this.start);
        }
        if (this.end != null) {
            document.put("end", this.end);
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
        return new Builder().lane(this.lane).subLane(this.subLane).start(this.start).end(this.end);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanSpot[lane, subLane, start, end]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String lane;
        private @Nullable String subLane;
        private @Nullable String start;
        private @Nullable String end;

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
         * Sets subLane.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder subLane(final @Nullable String value) {
            this.subLane = value;
            return this;
        }

        /**
         * Sets start.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder start(final @Nullable String value) {
            this.start = value;
            return this;
        }

        /**
         * Sets end.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder end(final @Nullable String value) {
            this.end = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanSpot build() {
            return new PlanSpot(
                    Objects.requireNonNull(this.lane, "lane"), this.subLane, this.start, this.end);
        }
    }
}
