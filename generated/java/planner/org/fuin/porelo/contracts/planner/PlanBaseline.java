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
 * What the plan promised a story when it joined the running plan, frozen then.
 *
 * @param at When the story joined and its baseline was frozen.
 * @param end The end the story was planned for when it joined.
 */
public record PlanBaseline(String at, String end) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanBaseline> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String at = members_.required("at", Shapes.TEXT);
                        final String end = members_.required("end", Shapes.TEXT);
                        if (!members_.sound() || at == null || end == null) {
                            return null;
                        }
                        return new PlanBaseline(at, end);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanBaseline {
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(end, "end");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanBaseline> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("at", this.at);
        document.put("end", this.end);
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
        return new Builder().at(this.at).end(this.end);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanBaseline[at, end]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String at;
        private @Nullable String end;

        private Builder() {}

        /**
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanBaseline build() {
            return new PlanBaseline(
                    Objects.requireNonNull(this.at, "at"), Objects.requireNonNull(this.end, "end"));
        }
    }
}
