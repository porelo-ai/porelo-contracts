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
 * The record PlanAssignment.
 *
 * @param id Stable within this repository.
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param name The member name.
 * @param kind The helper's kind inside its main task, the planner's own word; a helper is no task
 *     and has no role.
 * @param agent The member agent.
 * @param model The member model.
 * @param workingState The member workingState.
 * @param brief The member brief.
 * @param choice KEEP starts the helper as proposed, with the proposed effort whether it is sent
 *     back or not, and refuses another; CHANGE takes the agent, model and effort sent back.
 * @param effort The effort chosen: the rule's for the issues' risk as proposed, or the person's as
 *     sent back; left out for none, and null is read as left out. An open name, not an enum, since
 *     its values are Porelo's per agent.
 * @param chosenBy Where the rule's choice of agent, model and effort came from, for example
 *     "Reading, risk harm"; the planner's words, which it never takes back from a caller. Empty
 *     when not known.
 */
public record PlanAssignment(
        String id,
        String issue,
        String name,
        String kind,
        String agent,
        String model,
        String workingState,
        String brief,
        PlanAssignmentChoice choice,
        @Nullable String effort,
        @Nullable String chosenBy)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanAssignment> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String model = members_.required("model", Shapes.TEXT);
                        final String workingState = members_.required("workingState", Shapes.TEXT);
                        final String brief = members_.required("brief", Shapes.TEXT);
                        final PlanAssignmentChoice choice =
                                members_.required("choice", Shapes.word(PlanAssignmentChoice::of));
                        final String effort = members_.optional("effort", Shapes.TEXT);
                        final String chosenBy = members_.optional("chosenBy", Shapes.TEXT);
                        if (!members_.sound()
                                || id == null
                                || issue == null
                                || name == null
                                || kind == null
                                || agent == null
                                || model == null
                                || workingState == null
                                || brief == null
                                || choice == null) {
                            return null;
                        }
                        return new PlanAssignment(
                                id,
                                issue,
                                name,
                                kind,
                                agent,
                                model,
                                workingState,
                                brief,
                                choice,
                                effort,
                                chosenBy);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanAssignment {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(workingState, "workingState");
        Objects.requireNonNull(brief, "brief");
        Objects.requireNonNull(choice, "choice");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanAssignment> read(final @Nullable Object document) {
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
        document.put("id", this.id);
        document.put("issue", this.issue);
        document.put("name", this.name);
        document.put("kind", this.kind);
        document.put("agent", this.agent);
        document.put("model", this.model);
        document.put("workingState", this.workingState);
        document.put("brief", this.brief);
        document.put("choice", this.choice.text());
        if (this.effort != null) {
            document.put("effort", this.effort);
        }
        if (this.chosenBy != null) {
            document.put("chosenBy", this.chosenBy);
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
                .id(this.id)
                .issue(this.issue)
                .name(this.name)
                .kind(this.kind)
                .agent(this.agent)
                .model(this.model)
                .workingState(this.workingState)
                .brief(this.brief)
                .choice(this.choice)
                .effort(this.effort)
                .chosenBy(this.chosenBy);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanAssignment[id, issue, name, kind, agent, model, workingState, brief, choice,"
                   + " effort, chosenBy]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param id As {@link PlanAssignment#id}.
     * @param issue As {@link PlanAssignment#issue}.
     * @param name As {@link PlanAssignment#name}.
     * @param kind As {@link PlanAssignment#kind}.
     * @param agent As {@link PlanAssignment#agent}.
     * @param model As {@link PlanAssignment#model}.
     * @param workingState As {@link PlanAssignment#workingState}.
     * @param brief As {@link PlanAssignment#brief}.
     * @param choice As {@link PlanAssignment#choice}.
     * @param effort As {@link PlanAssignment#effort}.
     * @param chosenBy As {@link PlanAssignment#chosenBy}.
     */
    public record Draft(
            @Nullable String id,
            @Nullable String issue,
            @Nullable String name,
            @Nullable String kind,
            @Nullable String agent,
            @Nullable String model,
            @Nullable String workingState,
            @Nullable String brief,
            @Nullable PlanAssignmentChoice choice,
            @Nullable String effort,
            @Nullable String chosenBy) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("id", Shapes.TEXT),
                                        members_.required("issue", Shapes.TEXT),
                                        members_.required("name", Shapes.TEXT),
                                        members_.required("kind", Shapes.TEXT),
                                        members_.required("agent", Shapes.TEXT),
                                        members_.required("model", Shapes.TEXT),
                                        members_.required("workingState", Shapes.TEXT),
                                        members_.required("brief", Shapes.TEXT),
                                        members_.required(
                                                "choice", Shapes.word(PlanAssignmentChoice::of)),
                                        members_.optional("effort", Shapes.TEXT),
                                        members_.optional("chosenBy", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY =
                new Draft(null, null, null, null, null, null, null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanAssignment.Draft[id, issue, name, kind, agent, model, workingState, brief,"
                       + " choice, effort, chosenBy]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String issue;
        private @Nullable String name;
        private @Nullable String kind;
        private @Nullable String agent;
        private @Nullable String model;
        private @Nullable String workingState;
        private @Nullable String brief;
        private @Nullable PlanAssignmentChoice choice;
        private @Nullable String effort;
        private @Nullable String chosenBy;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issue(final String value) {
            this.issue = value;
            return this;
        }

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
         * Sets workingState.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder workingState(final String value) {
            this.workingState = value;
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
         * Sets choice.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder choice(final PlanAssignmentChoice value) {
            this.choice = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanAssignment build() {
            return new PlanAssignment(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.model, "model"),
                    Objects.requireNonNull(this.workingState, "workingState"),
                    Objects.requireNonNull(this.brief, "brief"),
                    Objects.requireNonNull(this.choice, "choice"),
                    this.effort,
                    this.chosenBy);
        }
    }
}
