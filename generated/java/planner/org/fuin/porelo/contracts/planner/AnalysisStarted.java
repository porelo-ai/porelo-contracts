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
 * The agents started, each with its task.
 *
 * @param analysis An analysis's id, drawn by the planner when the analysis is made: at most 39
 *     lower-case letters, digits and hyphens, so that its chat `analysis-&lt;id&gt;` is a
 *     conversation name Porelo takes.
 * @param agents The member agents.
 */
public record AnalysisStarted(String analysis, List<AnalysisAgent> agents) implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisStarted> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String analysis = members_.required("analysis", Shapes.TEXT);
                        final List<AnalysisAgent> agents =
                                members_.required("agents", Shapes.list(AnalysisAgent.SHAPE));
                        if (!members_.sound() || analysis == null || agents == null) {
                            return null;
                        }
                        return new AnalysisStarted(analysis, agents);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisStarted {
        Objects.requireNonNull(analysis, "analysis");
        agents = List.copyOf(agents);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisStarted> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("analysis", this.analysis);
        document.put("agents", Shapes.each(this.agents, each1 -> each1.toDocument()));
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
        return new Builder().analysis(this.analysis).agents(this.agents);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisStarted[analysis, agents]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String analysis;
        private @Nullable List<AnalysisAgent> agents;

        private Builder() {}

        /**
         * Sets analysis.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder analysis(final String value) {
            this.analysis = value;
            return this;
        }

        /**
         * Sets agents.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agents(final List<AnalysisAgent> value) {
            this.agents = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisStarted build() {
            return new AnalysisStarted(
                    Objects.requireNonNull(this.analysis, "analysis"),
                    Objects.requireNonNull(this.agents, "agents"));
        }
    }
}
