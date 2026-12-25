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
 * The plan's end and its usage bound in tokens.
 *
 * @param end When the plan ends at the latest.
 * @param tokens The usage bound in tokens in total, cache reads included.
 * @param perModel The usage bound per model, by the model's name, where one is set.
 * @param storyBounds Per story, by its id, how many issues and minutes the assistant may add, where
 *     one is set.
 * @param storyUsed Per story, by its id, what the assistant added of its bound in this plan; a
 *     story of storyBounds that is absent here has nothing added. Absent for a draft, and where
 *     nothing was added yet.
 */
public record PlanBounds(
        String end,
        long tokens,
        @Nullable Map<String, Long> perModel,
        @Nullable Map<String, PlanStoryBound> storyBounds,
        @Nullable Map<String, PlanStoryUsed> storyUsed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanBounds> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String end = members_.required("end", Shapes.TEXT);
                        final Long tokens = members_.required("tokens", Shapes.WHOLE);
                        final Map<String, Long> perModel =
                                members_.optional("perModel", Shapes.map(Shapes.WHOLE));
                        final Map<String, PlanStoryBound> storyBounds =
                                members_.optional("storyBounds", Shapes.map(PlanStoryBound.SHAPE));
                        final Map<String, PlanStoryUsed> storyUsed =
                                members_.optional("storyUsed", Shapes.map(PlanStoryUsed.SHAPE));
                        if (!members_.sound() || end == null || tokens == null) {
                            return null;
                        }
                        return new PlanBounds(end, tokens, perModel, storyBounds, storyUsed);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanBounds {
        Objects.requireNonNull(end, "end");
        perModel = perModel == null ? null : Shapes.copy(perModel);
        storyBounds = storyBounds == null ? null : Shapes.copy(storyBounds);
        storyUsed = storyUsed == null ? null : Shapes.copy(storyUsed);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanBounds> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("end", this.end);
        document.put("tokens", this.tokens);
        if (this.perModel != null) {
            document.put("perModel", this.perModel);
        }
        if (this.storyBounds != null) {
            document.put(
                    "storyBounds", Shapes.eachValue(this.storyBounds, each1 -> each1.toDocument()));
        }
        if (this.storyUsed != null) {
            document.put(
                    "storyUsed", Shapes.eachValue(this.storyUsed, each1 -> each1.toDocument()));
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
                .end(this.end)
                .tokens(this.tokens)
                .perModel(this.perModel)
                .storyBounds(this.storyBounds)
                .storyUsed(this.storyUsed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanBounds[end, tokens, perModel, storyBounds, storyUsed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String end;
        private @Nullable Long tokens;
        private @Nullable Map<String, Long> perModel;
        private @Nullable Map<String, PlanStoryBound> storyBounds;
        private @Nullable Map<String, PlanStoryUsed> storyUsed;

        private Builder() {}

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
         * Sets tokens.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tokens(final long value) {
            this.tokens = value;
            return this;
        }

        /**
         * Sets perModel.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder perModel(final @Nullable Map<String, Long> value) {
            this.perModel = value;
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
         * Sets storyUsed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder storyUsed(final @Nullable Map<String, PlanStoryUsed> value) {
            this.storyUsed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanBounds build() {
            return new PlanBounds(
                    Objects.requireNonNull(this.end, "end"),
                    Objects.requireNonNull(this.tokens, "tokens"),
                    this.perModel,
                    this.storyBounds,
                    this.storyUsed);
        }
    }
}
