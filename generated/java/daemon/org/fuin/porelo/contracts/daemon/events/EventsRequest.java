package org.fuin.porelo.contracts.daemon.events;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Events.
 *
 * @param since Only events at or after this instant, as 2026-10-28T03:00:00Z. Omitted, all.
 */
public record EventsRequest(@Nullable String since) implements WireRecord {

    /** How it is read. */
    public static final Shape<EventsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String since = members_.optional("since", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new EventsRequest(since);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EventsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.since != null) {
            document.put("since", this.since);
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
        return new Builder().since(this.since);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EventsRequest[since]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String since;

        private Builder() {}

        /**
         * Sets since.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder since(final @Nullable String value) {
            this.since = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EventsRequest build() {
            return new EventsRequest(this.since);
        }
    }
}
