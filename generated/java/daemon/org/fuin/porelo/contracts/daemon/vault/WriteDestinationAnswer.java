package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of WriteDestination.
 *
 * @param destination A service a credential is for that is not a model provider: where it is, and
 *     where its key goes.
 * @param written The member written.
 */
public record WriteDestinationAnswer(Destination destination, boolean written)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WriteDestinationAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Destination destination =
                                members_.required("destination", Destination.SHAPE);
                        final Boolean written = members_.required("written", Shapes.TRUTH);
                        if (!members_.sound() || destination == null || written == null) {
                            return null;
                        }
                        return new WriteDestinationAnswer(destination, written);
                    });

    /** Refuses a missing member and copies the lists. */
    public WriteDestinationAnswer {
        Objects.requireNonNull(destination, "destination");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WriteDestinationAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("destination", this.destination.toDocument());
        document.put("written", this.written);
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
        return new Builder().destination(this.destination).written(this.written);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WriteDestinationAnswer[destination, written]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Destination destination;
        private @Nullable Boolean written;

        private Builder() {}

        /**
         * Sets destination.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder destination(final Destination value) {
            this.destination = value;
            return this;
        }

        /**
         * Sets written.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder written(final boolean value) {
            this.written = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WriteDestinationAnswer build() {
            return new WriteDestinationAnswer(
                    Objects.requireNonNull(this.destination, "destination"),
                    Objects.requireNonNull(this.written, "written"));
        }
    }
}
