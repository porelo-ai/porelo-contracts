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
 * How far the person has read a plan's report.
 *
 * @param readTo The revision read last.
 */
public record PlanReadMark(long readTo) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanReadMark> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long readTo = members_.required("readTo", Shapes.WHOLE);
                        if (!members_.sound() || readTo == null) {
                            return null;
                        }
                        return new PlanReadMark(readTo);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanReadMark> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("readTo", this.readTo);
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
        return new Builder().readTo(this.readTo);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanReadMark[readTo]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long readTo;

        private Builder() {}

        /**
         * Sets readTo.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readTo(final long value) {
            this.readTo = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanReadMark build() {
            return new PlanReadMark(Objects.requireNonNull(this.readTo, "readTo"));
        }
    }
}
