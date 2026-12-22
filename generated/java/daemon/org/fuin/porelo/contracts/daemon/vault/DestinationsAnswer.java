package org.fuin.porelo.contracts.daemon.vault;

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
 * The answer of Destinations.
 *
 * @param destinations The member destinations.
 */
public record DestinationsAnswer(List<Destination> destinations) implements WireRecord {

    /** How it is read. */
    public static final Shape<DestinationsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Destination> destinations =
                                members_.required("destinations", Shapes.list(Destination.SHAPE));
                        if (!members_.sound() || destinations == null) {
                            return null;
                        }
                        return new DestinationsAnswer(destinations);
                    });

    /** Refuses a missing member and copies the lists. */
    public DestinationsAnswer {
        destinations = List.copyOf(destinations);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DestinationsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("destinations", Shapes.each(this.destinations, each1 -> each1.toDocument()));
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
        return new Builder().destinations(this.destinations);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DestinationsAnswer[destinations]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Destination> destinations;

        private Builder() {}

        /**
         * Sets destinations.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder destinations(final List<Destination> value) {
            this.destinations = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DestinationsAnswer build() {
            return new DestinationsAnswer(
                    Objects.requireNonNull(this.destinations, "destinations"));
        }
    }
}
