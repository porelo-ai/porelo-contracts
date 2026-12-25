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
 * What was said to be left of an issue.
 *
 * @param minutes The minutes left at that time; while the issue is worked they run down from then.
 * @param at When it was set.
 */
public record PlanRemaining(long minutes, String at) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanRemaining> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long minutes = members_.required("minutes", Shapes.WHOLE);
                        final String at = members_.required("at", Shapes.TEXT);
                        if (!members_.sound() || minutes == null || at == null) {
                            return null;
                        }
                        return new PlanRemaining(minutes, at);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanRemaining {
        Objects.requireNonNull(at, "at");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanRemaining> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("minutes", this.minutes);
        document.put("at", this.at);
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
        return new Builder().minutes(this.minutes).at(this.at);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanRemaining[minutes, at]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long minutes;
        private @Nullable String at;

        private Builder() {}

        /**
         * Sets minutes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder minutes(final long value) {
            this.minutes = value;
            return this;
        }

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanRemaining build() {
            return new PlanRemaining(
                    Objects.requireNonNull(this.minutes, "minutes"),
                    Objects.requireNonNull(this.at, "at"));
        }
    }
}
