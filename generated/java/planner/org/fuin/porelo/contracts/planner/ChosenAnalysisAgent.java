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
 * The agent program, model and effort one agent of the analysis works with.
 *
 * @param name The agent's name, as the proposal gives it.
 * @param agent An agent program the proposal offers this agent; another is refused as
 *     WorkNotAllowed.
 * @param model Any model that is a plain name; the one offered is only the proposal.
 * @param effort The effort; left out for none.
 */
public record ChosenAnalysisAgent(String name, String agent, String model, @Nullable String effort)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ChosenAnalysisAgent> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String model = members_.required("model", Shapes.TEXT);
                        final String effort = members_.optional("effort", Shapes.TEXT);
                        if (!members_.sound() || name == null || agent == null || model == null) {
                            return null;
                        }
                        return new ChosenAnalysisAgent(name, agent, model, effort);
                    });

    /** Refuses a missing member and copies the lists. */
    public ChosenAnalysisAgent {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(model, "model");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ChosenAnalysisAgent> read(final @Nullable Object document) {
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
        document.put("name", this.name);
        document.put("agent", this.agent);
        document.put("model", this.model);
        if (this.effort != null) {
            document.put("effort", this.effort);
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
                .name(this.name)
                .agent(this.agent)
                .model(this.model)
                .effort(this.effort);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ChosenAnalysisAgent[name, agent, model, effort]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param name As {@link ChosenAnalysisAgent#name}.
     * @param agent As {@link ChosenAnalysisAgent#agent}.
     * @param model As {@link ChosenAnalysisAgent#model}.
     * @param effort As {@link ChosenAnalysisAgent#effort}.
     */
    public record Draft(
            @Nullable String name,
            @Nullable String agent,
            @Nullable String model,
            @Nullable String effort) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("name", Shapes.TEXT),
                                        members_.required("agent", Shapes.TEXT),
                                        members_.required("model", Shapes.TEXT),
                                        members_.optional("effort", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "ChosenAnalysisAgent.Draft[name, agent, model, effort]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String agent;
        private @Nullable String model;
        private @Nullable String effort;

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
         * Sets effort.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder effort(final @Nullable String value) {
            this.effort = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ChosenAnalysisAgent build() {
            return new ChosenAnalysisAgent(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.model, "model"),
                    this.effort);
        }
    }
}
