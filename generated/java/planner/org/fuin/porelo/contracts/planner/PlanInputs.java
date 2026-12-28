package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Inputs of a running plan. In a request a member left out stands as it is; in a variant as
 * answered it is one the plan had none of.
 *
 * @param issueOrder The plan's issues in the order the person set, each named once.
 * @param subAgents The sub-agents per lane, by the lane's repository, at most 4 each.
 * @param wip The most groups at work at once.
 * @param end When the plan ends at the latest. One other than the plan's is at most 168 hours after
 *     now, else InvalidSettings.
 * @param usage A usage bound in tokens, cache reads included, in total and optionally per model.
 * @param storyBounds Per story, by its id, how many issues and minutes the assistant may add.
 */
public record PlanInputs(
        @Nullable List<String> issueOrder,
        @Nullable Map<String, Long> subAgents,
        @Nullable Long wip,
        @Nullable String end,
        @Nullable PlanTokens usage,
        @Nullable Map<String, PlanStoryBound> storyBounds)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanInputs> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> issueOrder =
                                members_.optional("issueOrder", Shapes.list(Shapes.TEXT));
                        final Map<String, Long> subAgents =
                                members_.optional("subAgents", Shapes.map(Shapes.WHOLE));
                        final Long wip = members_.optional("wip", Shapes.WHOLE);
                        final String end = members_.optional("end", Shapes.TEXT);
                        final PlanTokens usage = members_.optional("usage", PlanTokens.SHAPE);
                        final Map<String, PlanStoryBound> storyBounds =
                                members_.optional("storyBounds", Shapes.map(PlanStoryBound.SHAPE));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PlanInputs(issueOrder, subAgents, wip, end, usage, storyBounds);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanInputs {
        issueOrder = issueOrder == null ? null : List.copyOf(issueOrder);
        subAgents = subAgents == null ? null : Shapes.copy(subAgents);
        storyBounds = storyBounds == null ? null : Shapes.copy(storyBounds);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanInputs> read(final @Nullable Object document) {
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
        if (this.issueOrder != null) {
            document.put("issueOrder", this.issueOrder);
        }
        if (this.subAgents != null) {
            document.put("subAgents", this.subAgents);
        }
        if (this.wip != null) {
            document.put("wip", this.wip);
        }
        if (this.end != null) {
            document.put("end", this.end);
        }
        if (this.usage != null) {
            document.put("usage", this.usage.toDocument());
        }
        if (this.storyBounds != null) {
            document.put(
                    "storyBounds", Shapes.eachValue(this.storyBounds, each1 -> each1.toDocument()));
        }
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
                .issueOrder(this.issueOrder)
                .subAgents(this.subAgents)
                .wip(this.wip)
                .end(this.end)
                .usage(this.usage)
                .storyBounds(this.storyBounds);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanInputs[issueOrder, subAgents, wip, end, usage, storyBounds]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param issueOrder As {@link PlanInputs#issueOrder}.
     * @param subAgents As {@link PlanInputs#subAgents}.
     * @param wip As {@link PlanInputs#wip}.
     * @param end As {@link PlanInputs#end}.
     * @param usage As {@link PlanInputs#usage}.
     * @param storyBounds As {@link PlanInputs#storyBounds}.
     */
    public record Draft(
            @Nullable List<@Nullable String> issueOrder,
            @Nullable Map<String, @Nullable Long> subAgents,
            @Nullable Long wip,
            @Nullable String end,
            PlanTokens.@Nullable Draft usage,
            @Nullable Map<String, PlanStoryBound.@Nullable Draft> storyBounds) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional(
                                                "issueOrder", Shapes.draftList(Shapes.TEXT)),
                                        members_.optional(
                                                "subAgents", Shapes.draftMap(Shapes.WHOLE)),
                                        members_.optional("wip", Shapes.WHOLE),
                                        members_.optional("end", Shapes.TEXT),
                                        members_.optional("usage", PlanTokens.Draft.SHAPE),
                                        members_.optional(
                                                "storyBounds",
                                                Shapes.draftMap(PlanStoryBound.Draft.SHAPE))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanInputs.Draft[issueOrder, subAgents, wip, end, usage, storyBounds]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> issueOrder;
        private @Nullable Map<String, Long> subAgents;
        private @Nullable Long wip;
        private @Nullable String end;
        private @Nullable PlanTokens usage;
        private @Nullable Map<String, PlanStoryBound> storyBounds;

        private Builder() {}

        /**
         * Sets issueOrder.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issueOrder(final @Nullable List<String> value) {
            this.issueOrder = value;
            return this;
        }

        /**
         * Sets subAgents.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder subAgents(final @Nullable Map<String, Long> value) {
            this.subAgents = value;
            return this;
        }

        /**
         * Sets wip.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder wip(final @Nullable Long value) {
            this.wip = value;
            return this;
        }

        /**
         * Sets end.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder end(final @Nullable String value) {
            this.end = value;
            return this;
        }

        /**
         * Sets usage.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder usage(final @Nullable PlanTokens value) {
            this.usage = value;
            return this;
        }

        /**
         * Sets storyBounds.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder storyBounds(final @Nullable Map<String, PlanStoryBound> value) {
            this.storyBounds = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanInputs build() {
            return new PlanInputs(
                    this.issueOrder,
                    this.subAgents,
                    this.wip,
                    this.end,
                    this.usage,
                    this.storyBounds);
        }
    }
}
