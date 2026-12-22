package org.fuin.porelo.contracts.planner;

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
 * A named variant of one plan: inputs the person kept, and what they gave when they were kept. It
 * is no plan: nothing of it runs, is placed or reaches the board.
 *
 * @param name The member name.
 * @param at When it was kept.
 * @param revision The plan's revision it was computed at.
 * @param inputs Every input the variant stands for; one is absent only where the plan had none.
 * @param estimates The estimates it was computed with, one for each issue.
 * @param ends The ends it gave, in the plan's order.
 * @param calibration The calibration it was computed under.
 */
public record PlanVariant(
        String name,
        String at,
        long revision,
        PlanInputs inputs,
        List<PlanVariantEstimate> estimates,
        List<PlanVariantEnd> ends,
        PlanCalibration calibration)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanVariant> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        final PlanInputs inputs = members_.required("inputs", PlanInputs.SHAPE);
                        final List<PlanVariantEstimate> estimates =
                                members_.required(
                                        "estimates", Shapes.list(PlanVariantEstimate.SHAPE));
                        final List<PlanVariantEnd> ends =
                                members_.required("ends", Shapes.list(PlanVariantEnd.SHAPE));
                        final PlanCalibration calibration =
                                members_.required("calibration", PlanCalibration.SHAPE);
                        if (!members_.sound()
                                || name == null
                                || at == null
                                || revision == null
                                || inputs == null
                                || estimates == null
                                || ends == null
                                || calibration == null) {
                            return null;
                        }
                        return new PlanVariant(
                                name, at, revision, inputs, estimates, ends, calibration);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanVariant {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(inputs, "inputs");
        estimates = List.copyOf(estimates);
        ends = List.copyOf(ends);
        Objects.requireNonNull(calibration, "calibration");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanVariant> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("at", this.at);
        document.put("revision", this.revision);
        document.put("inputs", this.inputs.toDocument());
        document.put("estimates", Shapes.each(this.estimates, each1 -> each1.toDocument()));
        document.put("ends", Shapes.each(this.ends, each1 -> each1.toDocument()));
        document.put("calibration", this.calibration.toDocument());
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
                .name(this.name)
                .at(this.at)
                .revision(this.revision)
                .inputs(this.inputs)
                .estimates(this.estimates)
                .ends(this.ends)
                .calibration(this.calibration);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanVariant[name, at, revision, inputs, estimates, ends, calibration]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String at;
        private @Nullable Long revision;
        private @Nullable PlanInputs inputs;
        private @Nullable List<PlanVariantEstimate> estimates;
        private @Nullable List<PlanVariantEnd> ends;
        private @Nullable PlanCalibration calibration;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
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
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final long value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets inputs.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder inputs(final PlanInputs value) {
            this.inputs = value;
            return this;
        }

        /**
         * Sets estimates.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder estimates(final List<PlanVariantEstimate> value) {
            this.estimates = value;
            return this;
        }

        /**
         * Sets ends.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ends(final List<PlanVariantEnd> value) {
            this.ends = value;
            return this;
        }

        /**
         * Sets calibration.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder calibration(final PlanCalibration value) {
            this.calibration = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanVariant build() {
            return new PlanVariant(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.inputs, "inputs"),
                    Objects.requireNonNull(this.estimates, "estimates"),
                    Objects.requireNonNull(this.ends, "ends"),
                    Objects.requireNonNull(this.calibration, "calibration"));
        }
    }
}
