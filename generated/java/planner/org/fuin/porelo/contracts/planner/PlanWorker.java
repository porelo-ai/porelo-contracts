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
 * The record PlanWorker.
 *
 * @param name The member name.
 * @param role The role the work rule offers this task, as the project's work rules define it: one
 *     that pushes work for work that builds; one that reports findings for a reading started by
 *     hand, which starts one task per issue reading the issue's last landed build, with no helpers.
 *     The planner's words: of a role sent back only the name is read, and it must be the offered
 *     one.
 * @param agent The member agent.
 * @param model The member model.
 * @param brief The rule's order, expanded after the operator's final choices.
 * @param effort The effort chosen: the rule's for the issues' risk as proposed, or the person's as
 *     sent back; left out for none, and null is read as left out. An open name, not an enum, since
 *     its values are Porelo's per agent.
 * @param chosenBy Where the rule's choice of agent, model and effort came from, for example
 *     "Reading, risk harm"; the planner's words, which it never takes back from a caller. Empty
 *     when not known.
 * @param offered Every agent the rule offers this task, each with the model it offers, in the
 *     rule's order, the proposed agent first, so a window can preselect the first one ready on the
 *     machine the task goes to. The planner's words, which it never takes back from a caller;
 *     absent where it names none, as in a run's record or from an older planner.
 */
public record PlanWorker(
        String name,
        TaskRole role,
        String agent,
        String model,
        String brief,
        @Nullable String effort,
        @Nullable String chosenBy,
        @Nullable List<PlanOffer> offered)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanWorker> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final TaskRole role = members_.required("role", TaskRole.SHAPE);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String model = members_.required("model", Shapes.TEXT);
                        final String brief = members_.required("brief", Shapes.TEXT);
                        final String effort = members_.optional("effort", Shapes.TEXT);
                        final String chosenBy = members_.optional("chosenBy", Shapes.TEXT);
                        final List<PlanOffer> offered =
                                members_.optional("offered", Shapes.list(PlanOffer.SHAPE));
                        if (!members_.sound()
                                || name == null
                                || role == null
                                || agent == null
                                || model == null
                                || brief == null) {
                            return null;
                        }
                        return new PlanWorker(
                                name, role, agent, model, brief, effort, chosenBy, offered);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanWorker {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(brief, "brief");
        offered = offered == null ? null : List.copyOf(offered);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanWorker> read(final @Nullable Object document) {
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
        document.put("role", this.role.toDocument());
        document.put("agent", this.agent);
        document.put("model", this.model);
        document.put("brief", this.brief);
        if (this.effort != null) {
            document.put("effort", this.effort);
        }
        if (this.chosenBy != null) {
            document.put("chosenBy", this.chosenBy);
        }
        if (this.offered != null) {
            document.put("offered", Shapes.each(this.offered, each1 -> each1.toDocument()));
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
                .role(this.role)
                .agent(this.agent)
                .model(this.model)
                .brief(this.brief)
                .effort(this.effort)
                .chosenBy(this.chosenBy)
                .offered(this.offered);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanWorker[name, role, agent, model, brief, effort, chosenBy, offered]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param name As {@link PlanWorker#name}.
     * @param role As {@link PlanWorker#role}.
     * @param agent As {@link PlanWorker#agent}.
     * @param model As {@link PlanWorker#model}.
     * @param brief As {@link PlanWorker#brief}.
     * @param effort As {@link PlanWorker#effort}.
     * @param chosenBy As {@link PlanWorker#chosenBy}.
     * @param offered As {@link PlanWorker#offered}.
     */
    public record Draft(
            @Nullable String name,
            TaskRole.@Nullable Draft role,
            @Nullable String agent,
            @Nullable String model,
            @Nullable String brief,
            @Nullable String effort,
            @Nullable String chosenBy,
            @Nullable List<PlanOffer.@Nullable Draft> offered) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("name", Shapes.TEXT),
                                        members_.required("role", TaskRole.Draft.SHAPE),
                                        members_.required("agent", Shapes.TEXT),
                                        members_.required("model", Shapes.TEXT),
                                        members_.required("brief", Shapes.TEXT),
                                        members_.optional("effort", Shapes.TEXT),
                                        members_.optional("chosenBy", Shapes.TEXT),
                                        members_.optional(
                                                "offered",
                                                Shapes.draftList(PlanOffer.Draft.SHAPE))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanWorker.Draft[name, role, agent, model, brief, effort, chosenBy, offered]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable TaskRole role;
        private @Nullable String agent;
        private @Nullable String model;
        private @Nullable String brief;
        private @Nullable String effort;
        private @Nullable String chosenBy;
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
         * Sets role.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder role(final TaskRole value) {
            this.role = value;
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
         * Sets brief.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder brief(final String value) {
            this.brief = value;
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
         * Sets chosenBy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder chosenBy(final @Nullable String value) {
            this.chosenBy = value;
            return this;
        }

        /**
         * Sets offered.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder offered(final @Nullable List<PlanOffer> value) {
            this.offered = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanWorker build() {
            return new PlanWorker(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.role, "role"),
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.model, "model"),
                    Objects.requireNonNull(this.brief, "brief"),
                    this.effort,
                    this.chosenBy,
                    this.offered);
        }
    }
}
