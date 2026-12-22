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
 * Throughput frozen at start, or the calibration a draft would use now.
 *
 * @param factor The whole-estimate multiplier; 1 before enough measurements exist.
 * @param source The member source.
 * @param stories Finished stories and issues of no story with usable spans.
 * @param plans Distinct ordinary plans supplying the usable spans.
 */
public record PlanCalibration(double factor, String source, long stories, long plans)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanCalibration> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Double factor = members_.required("factor", Shapes.NUMBER);
                        final String source = members_.required("source", Shapes.TEXT);
                        final Long stories = members_.required("stories", Shapes.WHOLE);
                        final Long plans = members_.required("plans", Shapes.WHOLE);
                        if (!members_.sound()
                                || factor == null
                                || source == null
                                || stories == null
                                || plans == null) {
                            return null;
                        }
                        return new PlanCalibration(factor, source, stories, plans);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanCalibration {
        Objects.requireNonNull(source, "source");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanCalibration> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("factor", this.factor);
        document.put("source", this.source);
        document.put("stories", this.stories);
        document.put("plans", this.plans);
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
        return new Builder()
                .factor(this.factor)
                .source(this.source)
                .stories(this.stories)
                .plans(this.plans);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanCalibration[factor, source, stories, plans]";
    }

    /** The words {@code source} has today; a reader passes over one it does not know. */
    public static final class SourceWords {
        /** MEASURED. */
        public static final String MEASURED = "MEASURED";

        /** NONE. */
        public static final String NONE = "NONE";

        private SourceWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Double factor;
        private @Nullable String source;
        private @Nullable Long stories;
        private @Nullable Long plans;

        private Builder() {}

        /**
         * Sets factor.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder factor(final double value) {
            this.factor = value;
            return this;
        }

        /**
         * Sets source.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder source(final String value) {
            this.source = value;
            return this;
        }

        /**
         * Sets stories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stories(final long value) {
            this.stories = value;
            return this;
        }

        /**
         * Sets plans.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder plans(final long value) {
            this.plans = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanCalibration build() {
            return new PlanCalibration(
                    Objects.requireNonNull(this.factor, "factor"),
                    Objects.requireNonNull(this.source, "source"),
                    Objects.requireNonNull(this.stories, "stories"),
                    Objects.requireNonNull(this.plans, "plans"));
        }
    }
}
