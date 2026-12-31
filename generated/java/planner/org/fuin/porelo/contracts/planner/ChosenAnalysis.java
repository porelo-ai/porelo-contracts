package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The person's choices for the analysis a Start makes, whole.
 *
 * @param agents Each agent the proposal names, once, in any order. A name the proposal does not
 *     hold, one missing or one named twice is refused as InvalidSettings.
 * @param hours How many hours the analysis runs at most, from the start of its agents, 1 to 168;
 *     another value is refused as InvalidSettings.
 * @param tokensPerIssue The usage bound in tokens for each issue, above 0; another value is refused
 *     as InvalidSettings.
 */
public record ChosenAnalysis(List<ChosenAnalysisAgent> agents, long hours, long tokensPerIssue)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ChosenAnalysis> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ChosenAnalysisAgent> agents =
                                members_.required("agents", Shapes.list(ChosenAnalysisAgent.SHAPE));
                        final Long hours = members_.required("hours", Shapes.WHOLE);
                        final Long tokensPerIssue =
                                members_.required("tokensPerIssue", Shapes.WHOLE);
                        if (!members_.sound()
                                || agents == null
                                || hours == null
                                || tokensPerIssue == null) {
                            return null;
                        }
                        return new ChosenAnalysis(agents, hours, tokensPerIssue);
                    });

    /** Refuses a missing member and copies the lists. */
    public ChosenAnalysis {
        agents = List.copyOf(agents);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ChosenAnalysis> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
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
        return "ChosenAnalysis[agents, hours, tokensPerIssue]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param agents As {@link ChosenAnalysis#agents}.
     * @param hours As {@link ChosenAnalysis#hours}.
     * @param tokensPerIssue As {@link ChosenAnalysis#tokensPerIssue}.
     */
    public record Draft(
            @Nullable List<ChosenAnalysisAgent.@Nullable Draft> agents,
            @Nullable Long hours,
            @Nullable Long tokensPerIssue) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required(
                                                "agents",
                                                Shapes.draftList(ChosenAnalysisAgent.Draft.SHAPE)),
                                        members_.required("hours", Shapes.WHOLE),
                                        members_.required("tokensPerIssue", Shapes.WHOLE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "ChosenAnalysis.Draft[agents, hours, tokensPerIssue]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ChosenAnalysisAgent> agents;
        private @Nullable Long hours;
        private @Nullable Long tokensPerIssue;

        private Builder() {}

        /**
         * Sets agents.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agents(final List<ChosenAnalysisAgent> value) {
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
        public ChosenAnalysis build() {
            return new ChosenAnalysis(
                    Objects.requireNonNull(this.agents, "agents"),
                    Objects.requireNonNull(this.hours, "hours"),
                    Objects.requireNonNull(this.tokensPerIssue, "tokensPerIssue"));
        }
    }
}
