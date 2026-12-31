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
 * The analysis a Start would make, with the work rules' values, which hold unless the order's
 * `analysis` chooses others. Computing it makes nothing.
 *
 * @param agents Each agent, the lanes before the whole-set reviewers, each name once.
 * @param hours How many hours the analysis runs at most, from the start of its agents.
 * @param tokensPerIssue Its usage bound in tokens for each issue of its stories, cache reads
 *     included.
 */
public record ProposedAnalysis(List<ProposedAnalysisAgent> agents, long hours, long tokensPerIssue)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProposedAnalysis> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ProposedAnalysisAgent> agents =
                                members_.required(
                                        "agents", Shapes.list(ProposedAnalysisAgent.SHAPE));
                        final Long hours = members_.required("hours", Shapes.WHOLE);
                        final Long tokensPerIssue =
                                members_.required("tokensPerIssue", Shapes.WHOLE);
                        if (!members_.sound()
                                || agents == null
                                || hours == null
                                || tokensPerIssue == null) {
                            return null;
                        }
                        return new ProposedAnalysis(agents, hours, tokensPerIssue);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProposedAnalysis {
        agents = List.copyOf(agents);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProposedAnalysis> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("agents", Shapes.each(this.agents, each1 -> each1.toDocument()));
        document.put("hours", this.hours);
        document.put("tokensPerIssue", this.tokensPerIssue);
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
                .agents(this.agents)
                .hours(this.hours)
                .tokensPerIssue(this.tokensPerIssue);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProposedAnalysis[agents, hours, tokensPerIssue]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ProposedAnalysisAgent> agents;
        private @Nullable Long hours;
        private @Nullable Long tokensPerIssue;

        private Builder() {}

        /**
         * Sets agents.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agents(final List<ProposedAnalysisAgent> value) {
            this.agents = value;
            return this;
        }

        /**
         * Sets hours.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hours(final long value) {
            this.hours = value;
            return this;
        }

        /**
         * Sets tokensPerIssue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tokensPerIssue(final long value) {
            this.tokensPerIssue = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProposedAnalysis build() {
            return new ProposedAnalysis(
                    Objects.requireNonNull(this.agents, "agents"),
                    Objects.requireNonNull(this.hours, "hours"),
                    Objects.requireNonNull(this.tokensPerIssue, "tokensPerIssue"));
        }
    }
}
