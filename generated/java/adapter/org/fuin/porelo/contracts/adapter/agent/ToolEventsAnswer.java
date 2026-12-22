package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of ToolEvents.
 *
 * @param events The member events.
 */
public record ToolEventsAnswer(@Nullable List<ToolEvent> events) implements WireRecord {

    /** How it is read. */
    public static final Shape<ToolEventsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ToolEvent> events =
                                members_.readable("events", Shapes.listLeavingOut(ToolEvent.SHAPE));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new ToolEventsAnswer(events);
                    });

    /** Refuses a missing member and copies the lists. */
    public ToolEventsAnswer {
        events = events == null ? null : List.copyOf(events);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ToolEventsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.events != null) {
            document.put("events", Shapes.each(this.events, each1 -> each1.toDocument()));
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
        return new Builder().events(this.events);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ToolEventsAnswer[events]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ToolEvent> events;

        private Builder() {}

        /**
         * Sets events.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder events(final @Nullable List<ToolEvent> value) {
            this.events = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ToolEventsAnswer build() {
            return new ToolEventsAnswer(this.events);
        }
    }
}
