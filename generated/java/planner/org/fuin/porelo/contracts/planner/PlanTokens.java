package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A usage bound in tokens, cache reads included, in total and optionally per model.
 *
 * @param tokens The member tokens.
 * @param perModel The bound per model, by the model's name.
 */
public record PlanTokens(long tokens, @Nullable Map<String, Long> perModel) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanTokens> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long tokens = members_.required("tokens", Shapes.WHOLE);
                        final Map<String, Long> perModel =
                                members_.optional("perModel", Shapes.map(Shapes.WHOLE));
                        if (!members_.sound() || tokens == null) {
                            return null;
                        }
                        return new PlanTokens(tokens, perModel);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanTokens {
        perModel = perModel == null ? null : Shapes.copy(perModel);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanTokens> read(final @Nullable Object document) {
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
        document.put("tokens", this.tokens);
        if (this.perModel != null) {
            document.put("perModel", this.perModel);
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
        return new Builder().tokens(this.tokens).perModel(this.perModel);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanTokens[tokens, perModel]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param tokens As {@link PlanTokens#tokens}.
     * @param perModel As {@link PlanTokens#perModel}.
     */
    public record Draft(@Nullable Long tokens, @Nullable Map<String, @Nullable Long> perModel) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("tokens", Shapes.WHOLE),
                                        members_.optional(
                                                "perModel", Shapes.draftMap(Shapes.WHOLE))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanTokens.Draft[tokens, perModel]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long tokens;
        private @Nullable Map<String, Long> perModel;

        private Builder() {}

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanTokens build() {
            return new PlanTokens(Objects.requireNonNull(this.tokens, "tokens"), this.perModel);
        }
    }
}
