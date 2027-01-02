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
 * A project's plan as last computed.
 *
 * @param id The member id.
 * @param name The plan's name as the person gave it with renamePlan; absent while it has none,
 *     where the window shows `Plan &lt;id&gt;`.
 * @param state The member state.
 * @param revision The revision of the plan's last event; endPlan and setPlanInputs send it back as
 *     `seen`.
 * @param bounds The plan's end and its usage bound in tokens.
 * @param held Why the plan is held, empty while it is not.
 * @param ended Why the plan ended, for an ended plan alone: ENDED_BY_PERSON, the person ended it;
 *     ENDED_REVIEWED, every issue of it stands in review or is closed; ENDED_TIME, its end time
 *     passed.
 * @param stories Each story of the plan's scope and each issue of no story it holds, in the plan's
 *     order: as the person's last order has them, those it does not name last; while the person set
 *     none, the stories first, then the issues of no story, each in the order they joined.
 * @param placements The groups' placements in order, only when asked for with `placements=true`.
 * @param done The work of a running plan that is done, each as it was built, ordered by start; only
 *     when asked for with `placements=true`, absent for a draft and an ended plan.
 * @param agents The agents the plan's work rules made responsible for repositories when it started,
 *     for a draft when it was drafted, each name once, in the order the rules name them. A
 *     placement's lane has one of these names, or that of a repository the rules name no agent for.
 *     The list does not change while the plan runs, whether or not an agent has work in it now, so
 *     the window gives each agent a color that stays. Only when asked for with `placements=true`,
 *     for a draft and an ended plan too; absent where the work rules name no agent.
 * @param lanes Each lane's agent's answer from the plan's last analysis: the most sub-agents that
 *     make sense for its work. Absent before a first analysis.
 * @param tokensUsed The tokens the plan's tasks used, cache reads included, from Porelo's task
 *     records, beside the bound in `bounds.tokens`; absent for a draft and wherever the figure is
 *     not known whole, never 0 in its place, and in the answers of the plan's writes.
 * @param calibration Throughput frozen at start, or the calibration a draft would use now.
 * @param conversation The name of the plan's chat within its project, `plan-&lt;plan id&gt;`, which
 *     the window opens in the person's own client; in every answer of a plan but a draft's, which
 *     has no chat, and that of a plan whose id is too long to name one. The plan's new tasks are in
 *     it, the readers of landed work among them; a reader of work nobody has reviewed is not, nor
 *     is a rework that goes on in an open pull request as a new task.
 * @param deputy The plan's deputy: whether the person has it switched on, whether it runs, when it
 *     ran and what it did. A plan never waits for it. Absent where the work rules name no role of a
 *     deputy, and where several plans are listed.
 * @param inputs What the plan is placed by now beside the board, whoever set it; absent for a draft
 *     and an ended plan, and where several plans are listed.
 */
public record Plan(
        String id,
        @Nullable String name,
        String state,
        long revision,
        PlanBounds bounds,
        List<PlanReason> held,
        @Nullable PlanReason ended,
        List<PlanStory> stories,
        @Nullable List<PlanPlacement> placements,
        @Nullable List<PlanDone> done,
        @Nullable List<String> agents,
        @Nullable List<PlanLane> lanes,
        @Nullable Long tokensUsed,
        PlanCalibration calibration,
        @Nullable String conversation,
        @Nullable PlanDeputy deputy,
        @Nullable PlanInputsInForce inputs)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Plan> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        final PlanBounds bounds = members_.required("bounds", PlanBounds.SHAPE);
                        final List<PlanReason> held =
                                members_.required("held", Shapes.list(PlanReason.SHAPE));
                        final PlanReason ended = members_.optional("ended", PlanReason.SHAPE);
                        final List<PlanStory> stories =
                                members_.required("stories", Shapes.list(PlanStory.SHAPE));
                        final List<PlanPlacement> placements =
                                members_.optional("placements", Shapes.list(PlanPlacement.SHAPE));
                        final List<PlanDone> done =
                                members_.optional("done", Shapes.list(PlanDone.SHAPE));
                        final List<String> agents =
                                members_.optional("agents", Shapes.list(Shapes.TEXT));
                        final List<PlanLane> lanes =
                                members_.optional("lanes", Shapes.list(PlanLane.SHAPE));
                        final Long tokensUsed = members_.optional("tokensUsed", Shapes.WHOLE);
                        final PlanCalibration calibration =
                                members_.required("calibration", PlanCalibration.SHAPE);
                        final String conversation = members_.optional("conversation", Shapes.TEXT);
                        final PlanDeputy deputy = members_.optional("deputy", PlanDeputy.SHAPE);
                        final PlanInputsInForce inputs =
                                members_.optional("inputs", PlanInputsInForce.SHAPE);
                        if (!members_.sound()
                                || id == null
                                || state == null
                                || revision == null
                                || bounds == null
                                || held == null
                                || stories == null
                                || calibration == null) {
                            return null;
                        }
                        return new Plan(
                                id,
                                name,
                                state,
                                revision,
                                bounds,
                                held,
                                ended,
                                stories,
                                placements,
                                done,
                                agents,
                                lanes,
                                tokensUsed,
                                calibration,
                                conversation,
                                deputy,
                                inputs);
                    });

    /** Refuses a missing member and copies the lists. */
    public Plan {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(bounds, "bounds");
        held = List.copyOf(held);
        stories = List.copyOf(stories);
        placements = placements == null ? null : List.copyOf(placements);
        done = done == null ? null : List.copyOf(done);
        agents = agents == null ? null : List.copyOf(agents);
        lanes = lanes == null ? null : List.copyOf(lanes);
        Objects.requireNonNull(calibration, "calibration");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Plan> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        if (this.name != null) {
            document.put("name", this.name);
        }
        document.put("state", this.state);
        document.put("revision", this.revision);
        document.put("bounds", this.bounds.toDocument());
        document.put("held", Shapes.each(this.held, each1 -> each1.toDocument()));
        if (this.ended != null) {
            document.put("ended", this.ended.toDocument());
        }
        document.put("stories", Shapes.each(this.stories, each1 -> each1.toDocument()));
        if (this.placements != null) {
            document.put("placements", Shapes.each(this.placements, each1 -> each1.toDocument()));
        }
        if (this.done != null) {
            document.put("done", Shapes.each(this.done, each1 -> each1.toDocument()));
        }
        if (this.agents != null) {
            document.put("agents", this.agents);
        }
        if (this.lanes != null) {
            document.put("lanes", Shapes.each(this.lanes, each1 -> each1.toDocument()));
        }
        if (this.tokensUsed != null) {
            document.put("tokensUsed", this.tokensUsed);
        }
        document.put("calibration", this.calibration.toDocument());
        if (this.conversation != null) {
            document.put("conversation", this.conversation);
        }
        if (this.deputy != null) {
            document.put("deputy", this.deputy.toDocument());
        }
        if (this.inputs != null) {
            document.put("inputs", this.inputs.toDocument());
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
                .name(this.name)
                .state(this.state)
                .revision(this.revision)
                .bounds(this.bounds)
                .held(this.held)
                .ended(this.ended)
                .stories(this.stories)
                .placements(this.placements)
                .done(this.done)
                .agents(this.agents)
                .lanes(this.lanes)
                .tokensUsed(this.tokensUsed)
                .calibration(this.calibration)
                .conversation(this.conversation)
                .deputy(this.deputy)
                .inputs(this.inputs);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Plan[id, name, state, revision, bounds, held, ended, stories, placements, done,"
                   + " agents, lanes, tokensUsed, calibration, conversation, deputy, inputs]";
    }

    /** The words {@code state} has today; a reader passes over one it does not know. */
    public static final class StateWords {
        /** DRAFT. */
        public static final String DRAFT = "DRAFT";

        /** RUNNING. */
        public static final String RUNNING = "RUNNING";

        /** ENDED. */
        public static final String ENDED = "ENDED";

        private StateWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String name;
        private @Nullable String state;
        private @Nullable Long revision;
        private @Nullable PlanBounds bounds;
        private @Nullable List<PlanReason> held;
        private @Nullable PlanReason ended;
        private @Nullable List<PlanStory> stories;
        private @Nullable List<PlanPlacement> placements;
        private @Nullable List<PlanDone> done;
        private @Nullable List<String> agents;
        private @Nullable List<PlanLane> lanes;
        private @Nullable Long tokensUsed;
        private @Nullable PlanCalibration calibration;
        private @Nullable String conversation;
        private @Nullable PlanDeputy deputy;
        private @Nullable PlanInputsInForce inputs;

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
         * Sets name.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final long value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets bounds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bounds(final PlanBounds value) {
            this.bounds = value;
            return this;
        }

        /**
         * Sets held.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder held(final List<PlanReason> value) {
            this.held = value;
            return this;
        }

        /**
         * Sets ended.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ended(final @Nullable PlanReason value) {
            this.ended = value;
            return this;
        }

        /**
         * Sets stories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stories(final List<PlanStory> value) {
            this.stories = value;
            return this;
        }

        /**
         * Sets placements.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder placements(final @Nullable List<PlanPlacement> value) {
            this.placements = value;
            return this;
        }

        /**
         * Sets done.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder done(final @Nullable List<PlanDone> value) {
            this.done = value;
            return this;
        }

        /**
         * Sets agents.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder agents(final @Nullable List<String> value) {
            this.agents = value;
            return this;
        }

        /**
         * Sets lanes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lanes(final @Nullable List<PlanLane> value) {
            this.lanes = value;
            return this;
        }

        /**
         * Sets tokensUsed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tokensUsed(final @Nullable Long value) {
            this.tokensUsed = value;
            return this;
        }

        /**
         * Sets calibration.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder calibration(final PlanCalibration value) {
            this.calibration = value;
            return this;
        }

        /**
         * Sets conversation.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder conversation(final @Nullable String value) {
            this.conversation = value;
            return this;
        }

        /**
         * Sets deputy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder deputy(final @Nullable PlanDeputy value) {
            this.deputy = value;
            return this;
        }

        /**
         * Sets inputs.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder inputs(final @Nullable PlanInputsInForce value) {
            this.inputs = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Plan build() {
            return new Plan(
                    Objects.requireNonNull(this.id, "id"),
                    this.name,
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.bounds, "bounds"),
                    Objects.requireNonNull(this.held, "held"),
                    this.ended,
                    Objects.requireNonNull(this.stories, "stories"),
                    this.placements,
                    this.done,
                    this.agents,
                    this.lanes,
                    this.tokensUsed,
                    Objects.requireNonNull(this.calibration, "calibration"),
                    this.conversation,
                    this.deputy,
                    this.inputs);
        }
    }
}
