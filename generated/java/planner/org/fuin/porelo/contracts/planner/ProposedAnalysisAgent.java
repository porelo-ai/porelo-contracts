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
 * One agent of an analysis a Start would make.
 *
 * @param name Its name in the analysis, as AnalysisAgent has it once made; the order names it by
 *     this.
 * @param kind LANE, the agent of the repositories one owner works; REVIEWER, a whole-set reviewer.
 * @param repositories The member repositories.
 * @param wholeProject Whether its task reads all repositories of the project, read only.
 * @param agent The agent program proposed, by the name Porelo lists it.
 * @param model The member model.
 * @param effort The effort proposed; absent for none. An open name, since its values are Porelo's
 *     per agent.
 * @param offered Every agent program the rule offers it, each with the model it offers, in the
 *     rule's order, the proposed one first.
 */
public record ProposedAnalysisAgent(
        String name,
        String kind,
        List<String> repositories,
        boolean wholeProject,
        String agent,
        String model,
        @Nullable String effort,
        List<PlanOffer> offered)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProposedAnalysisAgent> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final List<String> repositories =
                                members_.required("repositories", Shapes.list(Shapes.TEXT));
                        final Boolean wholeProject =
                                members_.required("wholeProject", Shapes.TRUTH);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String model = members_.required("model", Shapes.TEXT);
                        final String effort = members_.optional("effort", Shapes.TEXT);
                        final List<PlanOffer> offered =
                                members_.required("offered", Shapes.list(PlanOffer.SHAPE));
                        if (!members_.sound()
                                || name == null
                                || kind == null
                                || repositories == null
                                || wholeProject == null
                                || agent == null
                                || model == null
                                || offered == null) {
                            return null;
                        }
                        return new ProposedAnalysisAgent(
                                name,
                                kind,
                                repositories,
                                wholeProject,
                                agent,
                                model,
                                effort,
                                offered);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProposedAnalysisAgent {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(kind, "kind");
        repositories = List.copyOf(repositories);
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(model, "model");
        offered = List.copyOf(offered);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProposedAnalysisAgent> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("kind", this.kind);
        document.put("repositories", this.repositories);
        document.put("wholeProject", this.wholeProject);
        document.put("agent", this.agent);
        document.put("model", this.model);
        if (this.effort != null) {
            document.put("effort", this.effort);
        }
        document.put("offered", Shapes.each(this.offered, each1 -> each1.toDocument()));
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
                .kind(this.kind)
                .repositories(this.repositories)
                .wholeProject(this.wholeProject)
                .agent(this.agent)
                .model(this.model)
                .effort(this.effort)
                .offered(this.offered);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProposedAnalysisAgent[name, kind, repositories, wholeProject, agent, model, effort,"
                   + " offered]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** LANE. */
        public static final String LANE = "LANE";

        /** REVIEWER. */
        public static final String REVIEWER = "REVIEWER";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String kind;
        private @Nullable List<String> repositories;
        private @Nullable Boolean wholeProject;
        private @Nullable String agent;
        private @Nullable String model;
        private @Nullable String effort;
        private @Nullable List<PlanOffer> offered;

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
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets repositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repositories(final List<String> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Sets wholeProject.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder wholeProject(final boolean value) {
            this.wholeProject = value;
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
         * Sets offered.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder offered(final List<PlanOffer> value) {
            this.offered = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProposedAnalysisAgent build() {
            return new ProposedAnalysisAgent(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.repositories, "repositories"),
                    Objects.requireNonNull(this.wholeProject, "wholeProject"),
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.model, "model"),
                    this.effort,
                    Objects.requireNonNull(this.offered, "offered"));
        }
    }
}
