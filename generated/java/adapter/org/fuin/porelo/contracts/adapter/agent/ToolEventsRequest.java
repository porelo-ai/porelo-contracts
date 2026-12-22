package org.fuin.porelo.contracts.adapter.agent;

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
 * The request of ToolEvents.
 *
 * @param lines The member lines.
 */
public record ToolEventsRequest(List<String> lines) implements WireRecord {

    /** How it is read. */
    public static final Shape<ToolEventsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> lines =
                                members_.required("lines", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || lines == null) {
                            return null;
                        }
                        return new ToolEventsRequest(lines);
                    });

    /** Refuses a missing member and copies the lists. */
    public ToolEventsRequest {
        lines = List.copyOf(lines);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ToolEventsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("lines", this.lines);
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
        return new Builder().lines(this.lines);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ToolEventsRequest[lines]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> lines;

        private Builder() {}

        /**
         * Sets lines.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lines(final List<String> value) {
            this.lines = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ToolEventsRequest build() {
            return new ToolEventsRequest(Objects.requireNonNull(this.lines, "lines"));
        }
    }
}
