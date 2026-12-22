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
 * The record PlanOffer.
 *
 * @param agent The member agent.
 * @param model The member model.
 */
public record PlanOffer(String agent, String model) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanOffer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String model = members_.required("model", Shapes.TEXT);
                        if (!members_.sound() || agent == null || model == null) {
                            return null;
                        }
                        return new PlanOffer(agent, model);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanOffer {
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(model, "model");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanOffer> read(final @Nullable Object document) {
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
        document.put("agent", this.agent);
        document.put("model", this.model);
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
        return new Builder().agent(this.agent).model(this.model);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanOffer[agent, model]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param agent As {@link PlanOffer#agent}.
     * @param model As {@link PlanOffer#model}.
     */
    public record Draft(@Nullable String agent, @Nullable String model) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("agent", Shapes.TEXT),
                                        members_.required("model", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanOffer.Draft[agent, model]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String agent;
        private @Nullable String model;

        private Builder() {}

        /**
         * Sets agent.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agent(final String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets model.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder model(final String value) {
            this.model = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanOffer build() {
            return new PlanOffer(
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.model, "model"));
        }
    }
}
