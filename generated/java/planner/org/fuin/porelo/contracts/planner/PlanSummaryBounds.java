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
 * A plan's end and its usage bound in tokens; a draft's are those the work rules give now.
 *
 * @param end When the plan ends at the latest.
 * @param tokens The usage bound in tokens in total, cache reads included.
 */
public record PlanSummaryBounds(String end, long tokens) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanSummaryBounds> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String end = members_.required("end", Shapes.TEXT);
                        final Long tokens = members_.required("tokens", Shapes.WHOLE);
                        if (!members_.sound() || end == null || tokens == null) {
                            return null;
                        }
                        return new PlanSummaryBounds(end, tokens);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanSummaryBounds {
        Objects.requireNonNull(end, "end");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanSummaryBounds> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("end", this.end);
        document.put("tokens", this.tokens);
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
        return new Builder().end(this.end).tokens(this.tokens);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanSummaryBounds[end, tokens]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String end;
        private @Nullable Long tokens;

        private Builder() {}

        /**
         * Sets end.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder end(final String value) {
            this.end = value;
            return this;
        }

        /**
         * Sets tokens.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tokens(final long value) {
            this.tokens = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanSummaryBounds build() {
            return new PlanSummaryBounds(
                    Objects.requireNonNull(this.end, "end"),
                    Objects.requireNonNull(this.tokens, "tokens"));
        }
    }
}
