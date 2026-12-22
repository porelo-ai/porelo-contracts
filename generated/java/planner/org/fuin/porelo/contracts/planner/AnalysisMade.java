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
 * An analysis made, before its agents start.
 *
 * @param analysis An analysis's id, drawn by the planner when the analysis is made: at most 39
 *     lower-case letters, digits and hyphens, so that its chat `analysis-&lt;id&gt;` is a
 *     conversation name Porelo takes.
 * @param chat The analysis's chat, `analysis-&lt;id&gt;`, which its agents' tasks start in.
 * @param agents The member agents.
 * @param release The values the person's key stock for the analysis, `planner/analysis/&lt;id&gt;`,
 *     is released with: the planner fills every one, so the person only confirms them.
 */
public record AnalysisMade(
        String analysis, String chat, List<AnalysisAgent> agents, AnalysisRelease release)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisMade> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String analysis = members_.required("analysis", Shapes.TEXT);
                        final String chat = members_.required("chat", Shapes.TEXT);
                        final List<AnalysisAgent> agents =
                                members_.required("agents", Shapes.list(AnalysisAgent.SHAPE));
                        final AnalysisRelease release =
                                members_.required("release", AnalysisRelease.SHAPE);
                        if (!members_.sound()
                                || analysis == null
                                || chat == null
                                || agents == null
                                || release == null) {
                            return null;
                        }
                        return new AnalysisMade(analysis, chat, agents, release);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisMade {
        Objects.requireNonNull(analysis, "analysis");
        Objects.requireNonNull(chat, "chat");
        agents = List.copyOf(agents);
        Objects.requireNonNull(release, "release");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisMade> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("analysis", this.analysis);
        document.put("chat", this.chat);
        document.put("agents", Shapes.each(this.agents, each1 -> each1.toDocument()));
        document.put("release", this.release.toDocument());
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
                .analysis(this.analysis)
                .chat(this.chat)
                .agents(this.agents)
                .release(this.release);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisMade[analysis, chat, agents, release]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String analysis;
        private @Nullable String chat;
        private @Nullable List<AnalysisAgent> agents;
        private @Nullable AnalysisRelease release;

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
         * Sets chat.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder chat(final String value) {
            this.chat = value;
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
         * Sets release.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder release(final AnalysisRelease value) {
            this.release = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisMade build() {
            return new AnalysisMade(
                    Objects.requireNonNull(this.analysis, "analysis"),
                    Objects.requireNonNull(this.chat, "chat"),
                    Objects.requireNonNull(this.agents, "agents"),
                    Objects.requireNonNull(this.release, "release"));
        }
    }
}
