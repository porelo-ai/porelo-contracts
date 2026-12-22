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
 * One page of the plan's events.
 *
 * @param events The member events.
 * @param next The revision to pass as `since` for the following page; absent on the last page.
 */
public record PlanEvents(List<PlanEvent> events, @Nullable Long next) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanEvents> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<PlanEvent> events =
                                members_.required("events", Shapes.list(PlanEvent.SHAPE));
                        final Long next = members_.optional("next", Shapes.WHOLE);
                        if (!members_.sound() || events == null) {
                            return null;
                        }
                        return new PlanEvents(events, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanEvents {
        events = List.copyOf(events);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanEvents> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("events", Shapes.each(this.events, each1 -> each1.toDocument()));
        if (this.next != null) {
            document.put("next", this.next);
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
        return new Builder().events(this.events).next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanEvents[events, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<PlanEvent> events;
        private @Nullable Long next;

        private Builder() {}

        /**
         * Sets events.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder events(final List<PlanEvent> value) {
            this.events = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable Long value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanEvents build() {
            return new PlanEvents(Objects.requireNonNull(this.events, "events"), this.next);
        }
    }
}
