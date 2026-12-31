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
 * One plan of a project, summed up for the list of every plan.
 *
 * @param id The member id.
 * @param name The plan's name as the person gave it; absent while it has none.
 * @param state The member state.
 * @param project The name of a project or a repository.
 * @param revision The revision of the plan's last event.
 * @param stories Each story of the plan's scope, then each issue of no story it holds, in the order
 *     they joined.
 * @param issues How many issues the plan's scope holds.
 * @param built How many of the scope's issues stand in review or later on the board the store
 *     holds; absent while it holds none.
 * @param bounds A plan's end and its usage bound in tokens; a draft's are those the work rules give
 *     now.
 * @param made When the draft was made, for a draft alone; a later change of it does not move it.
 * @param started When the plan started; absent for a draft.
 * @param ended When the plan ended, for an ended plan alone: the time of the event that ended it,
 *     else its end, which passed.
 * @param endedReason Why the plan ended, for an ended plan alone: ENDED_BY_PERSON, the person ended
 *     it; ENDED_REVIEWED, every issue of it stands in review or is closed; ENDED_TIME, its end time
 *     passed.
 * @param timeUsed The share of the plan's time used, from its start to now or to when it ended,
 *     over its start to its end; absent for a draft.
 * @param tokensUsed The tokens the plan's tasks used, cache reads included, from Porelo's task
 *     records; absent for a draft and wherever the figure is not known whole, never 0 in its place.
 * @param needsYou How many items of getProjectWork's needsYou name an issue the plan's scope holds,
 *     none of which is an analysis, one more while the running plan reached a usage bound of its
 *     own, and one more while its stock says `needsYou`.
 * @param lanes Each lane's answer from the plan's last analysis, as getPlan names it; empty before
 *     a first analysis.
 * @param checks For a draft, the checks that stand before its release over the board the store
 *     holds, empty when it may be released; absent for a plan that is no draft and while the store
 *     holds no board. The code is one of NO_PLAN_FIELD, NOT_ON_BOARD, NOT_IN_STORY, NOT_IN_BACKLOG,
 *     NO_ESTIMATE, DEPENDENCY_OUTSIDE, HELD_BY_PLAN, STORY_HELD, ANALYSIS_NOT_ACCEPTED and
 *     ANALYSIS_NOT_MADE; a reader shows the words of a code it does not know.
 */
public record PlanSummary(
        String id,
        @Nullable String name,
        String state,
        String project,
        long revision,
        List<PlanSummaryStory> stories,
        long issues,
        @Nullable Long built,
        PlanSummaryBounds bounds,
        @Nullable String made,
        @Nullable String started,
        @Nullable String ended,
        @Nullable PlanReason endedReason,
        @Nullable Double timeUsed,
        @Nullable Long tokensUsed,
        long needsYou,
        List<PlanLane> lanes,
        @Nullable List<PlanReason> checks)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanSummary> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        final List<PlanSummaryStory> stories =
                                members_.required("stories", Shapes.list(PlanSummaryStory.SHAPE));
                        final Long issues = members_.required("issues", Shapes.WHOLE);
                        final Long built = members_.optional("built", Shapes.WHOLE);
                        final PlanSummaryBounds bounds =
                                members_.required("bounds", PlanSummaryBounds.SHAPE);
                        final String made = members_.optional("made", Shapes.TEXT);
                        final String started = members_.optional("started", Shapes.TEXT);
                        final String ended = members_.optional("ended", Shapes.TEXT);
                        final PlanReason endedReason =
                                members_.optional("endedReason", PlanReason.SHAPE);
                        final Double timeUsed = members_.optional("timeUsed", Shapes.NUMBER);
                        final Long tokensUsed = members_.optional("tokensUsed", Shapes.WHOLE);
                        final Long needsYou = members_.required("needsYou", Shapes.WHOLE);
                        final List<PlanLane> lanes =
                                members_.required("lanes", Shapes.list(PlanLane.SHAPE));
                        final List<PlanReason> checks =
                                members_.optional("checks", Shapes.list(PlanReason.SHAPE));
                        if (!members_.sound()
                                || id == null
                                || state == null
                                || project == null
                                || revision == null
                                || stories == null
                                || issues == null
                                || bounds == null
                                || needsYou == null
                                || lanes == null) {
                            return null;
                        }
                        return new PlanSummary(
                                id,
                                name,
                                state,
                                project,
                                revision,
                                stories,
                                issues,
                                built,
                                bounds,
                                made,
                                started,
                                ended,
                                endedReason,
                                timeUsed,
                                tokensUsed,
                                needsYou,
                                lanes,
                                checks);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanSummary {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(project, "project");
        stories = List.copyOf(stories);
        Objects.requireNonNull(bounds, "bounds");
        lanes = List.copyOf(lanes);
        checks = checks == null ? null : List.copyOf(checks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanSummary> read(final @Nullable Object document) {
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
        document.put("project", this.project);
        document.put("revision", this.revision);
        document.put("stories", Shapes.each(this.stories, each1 -> each1.toDocument()));
        document.put("issues", this.issues);
        if (this.built != null) {
            document.put("built", this.built);
        }
        document.put("bounds", this.bounds.toDocument());
        if (this.made != null) {
            document.put("made", this.made);
        }
        if (this.started != null) {
            document.put("started", this.started);
        }
        if (this.ended != null) {
            document.put("ended", this.ended);
        }
        if (this.endedReason != null) {
            document.put("endedReason", this.endedReason.toDocument());
        }
        if (this.timeUsed != null) {
            document.put("timeUsed", this.timeUsed);
        }
        if (this.tokensUsed != null) {
            document.put("tokensUsed", this.tokensUsed);
        }
        document.put("needsYou", this.needsYou);
        document.put("lanes", Shapes.each(this.lanes, each1 -> each1.toDocument()));
        if (this.checks != null) {
            document.put("checks", Shapes.each(this.checks, each1 -> each1.toDocument()));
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
                .project(this.project)
                .revision(this.revision)
                .stories(this.stories)
                .issues(this.issues)
                .built(this.built)
                .bounds(this.bounds)
                .made(this.made)
                .started(this.started)
                .ended(this.ended)
                .endedReason(this.endedReason)
                .timeUsed(this.timeUsed)
                .tokensUsed(this.tokensUsed)
                .needsYou(this.needsYou)
                .lanes(this.lanes)
                .checks(this.checks);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanSummary[id, name, state, project, revision, stories, issues, built, bounds,"
                   + " made, started, ended, endedReason, timeUsed, tokensUsed, needsYou, lanes,"
                   + " checks]";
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
        private @Nullable String project;
        private @Nullable Long revision;
        private @Nullable List<PlanSummaryStory> stories;
        private @Nullable Long issues;
        private @Nullable Long built;
        private @Nullable PlanSummaryBounds bounds;
        private @Nullable String made;
        private @Nullable String started;
        private @Nullable String ended;
        private @Nullable PlanReason endedReason;
        private @Nullable Double timeUsed;
        private @Nullable Long tokensUsed;
        private @Nullable Long needsYou;
        private @Nullable List<PlanLane> lanes;
        private @Nullable List<PlanReason> checks;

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
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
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
         * Sets stories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stories(final List<PlanSummaryStory> value) {
            this.stories = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final long value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets built.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder built(final @Nullable Long value) {
            this.built = value;
            return this;
        }

        /**
         * Sets bounds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bounds(final PlanSummaryBounds value) {
            this.bounds = value;
            return this;
        }

        /**
         * Sets made.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder made(final @Nullable String value) {
            this.made = value;
            return this;
        }

        /**
         * Sets started.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder started(final @Nullable String value) {
            this.started = value;
            return this;
        }

        /**
         * Sets ended.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ended(final @Nullable String value) {
            this.ended = value;
            return this;
        }

        /**
         * Sets endedReason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endedReason(final @Nullable PlanReason value) {
            this.endedReason = value;
            return this;
        }

        /**
         * Sets timeUsed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder timeUsed(final @Nullable Double value) {
            this.timeUsed = value;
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
         * Sets needsYou.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder needsYou(final long value) {
            this.needsYou = value;
            return this;
        }

        /**
         * Sets lanes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lanes(final List<PlanLane> value) {
            this.lanes = value;
            return this;
        }

        /**
         * Sets checks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder checks(final @Nullable List<PlanReason> value) {
            this.checks = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanSummary build() {
            return new PlanSummary(
                    Objects.requireNonNull(this.id, "id"),
                    this.name,
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.stories, "stories"),
                    Objects.requireNonNull(this.issues, "issues"),
                    this.built,
                    Objects.requireNonNull(this.bounds, "bounds"),
                    this.made,
                    this.started,
                    this.ended,
                    this.endedReason,
                    this.timeUsed,
                    this.tokensUsed,
                    Objects.requireNonNull(this.needsYou, "needsYou"),
                    Objects.requireNonNull(this.lanes, "lanes"),
                    this.checks);
        }
    }
}
