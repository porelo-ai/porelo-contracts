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
 * The steps of an acceptance under way, and the one it is at.
 *
 * @param steps Each step the acceptance has work for, in order; one without work is left out.
 * @param at The step it is at, one of `steps`: those before it are done.
 */
public record AnalysisAccepting(List<AnalysisAcceptStep> steps, String at) implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisAccepting> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<AnalysisAcceptStep> steps =
                                members_.required("steps", Shapes.list(AnalysisAcceptStep.SHAPE));
                        final String at = members_.required("at", Shapes.TEXT);
                        if (!members_.sound() || steps == null || at == null) {
                            return null;
                        }
                        return new AnalysisAccepting(steps, at);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisAccepting {
        steps = List.copyOf(steps);
        Objects.requireNonNull(at, "at");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisAccepting> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("steps", Shapes.each(this.steps, each1 -> each1.toDocument()));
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
        return new Builder().steps(this.steps).at(this.at);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisAccepting[steps, at]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<AnalysisAcceptStep> steps;
        private @Nullable String at;

        private Builder() {}

        /**
         * Sets steps.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder steps(final List<AnalysisAcceptStep> value) {
            this.steps = value;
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
        public AnalysisAccepting build() {
            return new AnalysisAccepting(
                    Objects.requireNonNull(this.steps, "steps"),
                    Objects.requireNonNull(this.at, "at"));
        }
    }
}
