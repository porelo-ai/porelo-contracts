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
 * An analysis as it stands.
 *
 * @param analysis An analysis's id, drawn by the planner when the analysis is made: at most 39
 *     lower-case letters, digits and hyphens, so that its chat `analysis-&lt;id&gt;` is a
 *     conversation name Porelo takes.
 * @param stories The member stories.
 * @param chat The member chat.
 * @param revision The analysis's revision, 1 at its start and one more for each change the person
 *     accepted.
 * @param state MADE before its agents start, RUNNING while they run, STOPPED once a bound stopped
 *     them, ACCEPTED once the person accepted it, and ENDED once the person ended it (endAnalysis),
 *     or a change of its draft's stories, or the stop or the undone Start of the run that made it,
 *     its agents stopped; an ended analysis takes no more answers.
 * @param stoppedBy Which bound stopped the agents, while the state is STOPPED; absent else. USAGE
 *     is a usage read as at or over its bound, or one that could not be read at three polls in a
 *     row; fewer do not stop it for USAGE.
 * @param end When the analysis's time bound stops its agents; absent before its start.
 * @param hours The time bound in hours the analysis runs under: the hours its Start chose, else the
 *     work rules', at its start and at Analyze again, the hours entered at Extend; absent before
 *     its start.
 * @param bound The usage bound in tokens, the tokens per issue its Start chose, else the work
 *     rules', times its issues; 0 before its start.
 * @param usage The tokens its agents' tasks used, cache reads included, summed from Porelo's task
 *     records at the last poll that could read every agent's usage; a poll that cannot leaves it as
 *     it was.
 * @param release The values the person's key stock for the analysis, `planner/analysis/&lt;id&gt;`,
 *     is released with: the planner fills every one, so the person only confirms them.
 * @param agents The member agents.
 * @param points The points of each agent's newest result, with the person's answers.
 * @param questions The agents' questions to the person, with the person's answers.
 * @param between The open questions between agents.
 * @param changes The changes the person's accepted proposals made, each with the revision it
 *     formed.
 * @param waiting What still holds the acceptance, one line each, as NOT_ACCEPTABLE names it; empty
 *     where it can be accepted: an agent without a finished result to the current revision, an
 *     agent whose newest result was refused, an open issue without an analysis that an agent was
 *     given, a blocking finding, and an open question to the person or between agents. An agent
 *     whose task ended without a finished result is named as such. Neither points the person has
 *     not decided nor what `changed` holds are named here: the acceptance takes both by their keys.
 * @param standing How it stands for the person; absent once it is accepted or ended.
 * @param accepting How far its acceptance is, present only while it is being accepted; each step
 *     tells it anew by the event `analysis`.
 * @param movesTo The state its acceptance moves the issues of its stories to, and once it is
 *     accepted, the state it moved them to; an issue acceptAnalysis leaves where it is does not go
 *     there. Absent where the acceptance moves no issue, where its issues go to different states,
 *     and once it is ended.
 * @param endable Whether endAnalysis ends it: true while it is open and neither the run of a story
 *     nor the draft of a plan has it, before its start too; false while it is being accepted, and
 *     once it is accepted or ended.
 * @param changed What accepting it would write over: each part of an issue it writes, by the
 *     issue's analysis or by a proposal for its size or estimate, where the value on the board now
 *     is neither the one the analysis began with, nor the one its own last save wrote, nor the one
 *     it is about to write. A section it does not write is none. A person changed it, or a program
 *     did. Worked out over the board the planner holds; a move, a title or a label is never named.
 *     Empty where nothing differs, and once it is accepted or ended.
 * @param notAnalyzed The open issues of its stories, by the board the planner holds now, that
 *     nobody analyzes in it: those that are not part of it, such as one that joined a story later
 *     or was left out at the Start, and those in a repository no lane works, such as the project's
 *     own, with no analysis among the agents' newest results or the points the person decided. A
 *     story gone from the board is left out. They get no plan, hold no acceptance and keep their
 *     state at it, also in the analysis of a plan's draft. Empty once it is accepted or ended.
 */
public record Analysis(
        String analysis,
        List<String> stories,
        String chat,
        long revision,
        String state,
        @Nullable String stoppedBy,
        @Nullable String end,
        @Nullable Long hours,
        long bound,
        long usage,
        AnalysisRelease release,
        List<AnalysisAgent> agents,
        List<AnalysisPoint> points,
        List<AnalysisQuestion> questions,
        List<AnalysisBetween> between,
        List<AnalysisChange> changes,
        List<String> waiting,
        @Nullable String standing,
        @Nullable AnalysisAccepting accepting,
        @Nullable String movesTo,
        boolean endable,
        List<AnalysisOverwrite> changed,
        List<String> notAnalyzed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Analysis> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String analysis = members_.required("analysis", Shapes.TEXT);
                        final List<String> stories =
                                members_.required("stories", Shapes.list(Shapes.TEXT));
                        final String chat = members_.required("chat", Shapes.TEXT);
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String stoppedBy = members_.optional("stoppedBy", Shapes.TEXT);
                        final String end = members_.optional("end", Shapes.TEXT);
                        final Long hours = members_.optional("hours", Shapes.WHOLE);
                        final Long bound = members_.required("bound", Shapes.WHOLE);
                        final Long usage = members_.required("usage", Shapes.WHOLE);
                        final AnalysisRelease release =
                                members_.required("release", AnalysisRelease.SHAPE);
                        final List<AnalysisAgent> agents =
                                members_.required("agents", Shapes.list(AnalysisAgent.SHAPE));
                        final List<AnalysisPoint> points =
                                members_.required("points", Shapes.list(AnalysisPoint.SHAPE));
                        final List<AnalysisQuestion> questions =
                                members_.required("questions", Shapes.list(AnalysisQuestion.SHAPE));
                        final List<AnalysisBetween> between =
                                members_.required("between", Shapes.list(AnalysisBetween.SHAPE));
                        final List<AnalysisChange> changes =
                                members_.required("changes", Shapes.list(AnalysisChange.SHAPE));
                        final List<String> waiting =
                                members_.required("waiting", Shapes.list(Shapes.TEXT));
                        final String standing = members_.optional("standing", Shapes.TEXT);
                        final AnalysisAccepting accepting =
                                members_.optional("accepting", AnalysisAccepting.SHAPE);
                        final String movesTo = members_.optional("movesTo", Shapes.TEXT);
                        final Boolean endable = members_.required("endable", Shapes.TRUTH);
                        final List<AnalysisOverwrite> changed =
                                members_.required("changed", Shapes.list(AnalysisOverwrite.SHAPE));
                        final List<String> notAnalyzed =
                                members_.required("notAnalyzed", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || analysis == null
                                || stories == null
                                || chat == null
                                || revision == null
                                || state == null
                                || bound == null
                                || usage == null
                                || release == null
                                || agents == null
                                || points == null
                                || questions == null
                                || between == null
                                || changes == null
                                || waiting == null
                                || endable == null
                                || changed == null
                                || notAnalyzed == null) {
                            return null;
                        }
                        return new Analysis(
                                analysis,
                                stories,
                                chat,
                                revision,
                                state,
                                stoppedBy,
                                end,
                                hours,
                                bound,
                                usage,
                                release,
                                agents,
                                points,
                                questions,
                                between,
                                changes,
                                waiting,
                                standing,
                                accepting,
                                movesTo,
                                endable,
                                changed,
                                notAnalyzed);
                    });

    /** Refuses a missing member and copies the lists. */
    public Analysis {
        Objects.requireNonNull(analysis, "analysis");
        stories = List.copyOf(stories);
        Objects.requireNonNull(chat, "chat");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(release, "release");
        agents = List.copyOf(agents);
        points = List.copyOf(points);
        questions = List.copyOf(questions);
        between = List.copyOf(between);
        changes = List.copyOf(changes);
        waiting = List.copyOf(waiting);
        changed = List.copyOf(changed);
        notAnalyzed = List.copyOf(notAnalyzed);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Analysis> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("analysis", this.analysis);
        document.put("stories", this.stories);
        document.put("chat", this.chat);
        document.put("revision", this.revision);
        document.put("state", this.state);
        if (this.stoppedBy != null) {
            document.put("stoppedBy", this.stoppedBy);
        }
        if (this.end != null) {
            document.put("end", this.end);
        }
        if (this.hours != null) {
            document.put("hours", this.hours);
        }
        document.put("bound", this.bound);
        document.put("usage", this.usage);
        document.put("release", this.release.toDocument());
        document.put("agents", Shapes.each(this.agents, each1 -> each1.toDocument()));
        document.put("points", Shapes.each(this.points, each1 -> each1.toDocument()));
        document.put("questions", Shapes.each(this.questions, each1 -> each1.toDocument()));
        document.put("between", Shapes.each(this.between, each1 -> each1.toDocument()));
        document.put("changes", Shapes.each(this.changes, each1 -> each1.toDocument()));
        document.put("waiting", this.waiting);
        if (this.standing != null) {
            document.put("standing", this.standing);
        }
        if (this.accepting != null) {
            document.put("accepting", this.accepting.toDocument());
        }
        if (this.movesTo != null) {
            document.put("movesTo", this.movesTo);
        }
        document.put("endable", this.endable);
        document.put("changed", Shapes.each(this.changed, each1 -> each1.toDocument()));
        document.put("notAnalyzed", this.notAnalyzed);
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
                .analysis(this.analysis)
                .stories(this.stories)
                .chat(this.chat)
                .revision(this.revision)
                .state(this.state)
                .stoppedBy(this.stoppedBy)
                .end(this.end)
                .hours(this.hours)
                .bound(this.bound)
                .usage(this.usage)
                .release(this.release)
                .agents(this.agents)
                .points(this.points)
                .questions(this.questions)
                .between(this.between)
                .changes(this.changes)
                .waiting(this.waiting)
                .standing(this.standing)
                .accepting(this.accepting)
                .movesTo(this.movesTo)
                .endable(this.endable)
                .changed(this.changed)
                .notAnalyzed(this.notAnalyzed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Analysis[analysis, stories, chat, revision, state, stoppedBy, end, hours, bound,"
                   + " usage, release, agents, points, questions, between, changes, waiting,"
                   + " standing, accepting, movesTo, endable, changed, notAnalyzed]";
    }

    /** The words {@code state} has today; a reader passes over one it does not know. */
    public static final class StateWords {
        /** MADE. */
        public static final String MADE = "MADE";

        /** RUNNING. */
        public static final String RUNNING = "RUNNING";

        /** STOPPED. */
        public static final String STOPPED = "STOPPED";

        /** ACCEPTED. */
        public static final String ACCEPTED = "ACCEPTED";

        /** ENDED. */
        public static final String ENDED = "ENDED";

        private StateWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code stoppedBy} has today; a reader passes over one it does not know. */
    public static final class StoppedByWords {
        /** TIME. */
        public static final String TIME = "TIME";

        /** USAGE. */
        public static final String USAGE = "USAGE";

        private StoppedByWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String analysis;
        private @Nullable List<String> stories;
        private @Nullable String chat;
        private @Nullable Long revision;
        private @Nullable String state;
        private @Nullable String stoppedBy;
        private @Nullable String end;
        private @Nullable Long hours;
        private @Nullable Long bound;
        private @Nullable Long usage;
        private @Nullable AnalysisRelease release;
        private @Nullable List<AnalysisAgent> agents;
        private @Nullable List<AnalysisPoint> points;
        private @Nullable List<AnalysisQuestion> questions;
        private @Nullable List<AnalysisBetween> between;
        private @Nullable List<AnalysisChange> changes;
        private @Nullable List<String> waiting;
        private @Nullable String standing;
        private @Nullable AnalysisAccepting accepting;
        private @Nullable String movesTo;
        private @Nullable Boolean endable;
        private @Nullable List<AnalysisOverwrite> changed;
        private @Nullable List<String> notAnalyzed;

        private Builder() {}

        /**
         * Sets analysis.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder analysis(final String value) {
            this.analysis = value;
            return this;
        }

        /**
         * Sets stories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stories(final List<String> value) {
            this.stories = value;
            return this;
        }

        /**
         * Sets chat.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder chat(final String value) {
            this.chat = value;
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
         * Sets stoppedBy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder stoppedBy(final @Nullable String value) {
            this.stoppedBy = value;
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
         * Sets hours.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hours(final @Nullable Long value) {
            this.hours = value;
            return this;
        }

        /**
         * Sets bound.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bound(final long value) {
            this.bound = value;
            return this;
        }

        /**
         * Sets usage.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder usage(final long value) {
            this.usage = value;
            return this;
        }

        /**
         * Sets release.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder release(final AnalysisRelease value) {
            this.release = value;
            return this;
        }

        /**
         * Sets agents.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agents(final List<AnalysisAgent> value) {
            this.agents = value;
            return this;
        }

        /**
         * Sets points.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder points(final List<AnalysisPoint> value) {
            this.points = value;
            return this;
        }

        /**
         * Sets questions.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder questions(final List<AnalysisQuestion> value) {
            this.questions = value;
            return this;
        }

        /**
         * Sets between.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder between(final List<AnalysisBetween> value) {
            this.between = value;
            return this;
        }

        /**
         * Sets changes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder changes(final List<AnalysisChange> value) {
            this.changes = value;
            return this;
        }

        /**
         * Sets waiting.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder waiting(final List<String> value) {
            this.waiting = value;
            return this;
        }

        /**
         * Sets standing.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder standing(final @Nullable String value) {
            this.standing = value;
            return this;
        }

        /**
         * Sets accepting.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder accepting(final @Nullable AnalysisAccepting value) {
            this.accepting = value;
            return this;
        }

        /**
         * Sets movesTo.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder movesTo(final @Nullable String value) {
            this.movesTo = value;
            return this;
        }

        /**
         * Sets endable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder endable(final boolean value) {
            this.endable = value;
            return this;
        }

        /**
         * Sets changed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder changed(final List<AnalysisOverwrite> value) {
            this.changed = value;
            return this;
        }

        /**
         * Sets notAnalyzed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder notAnalyzed(final List<String> value) {
            this.notAnalyzed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Analysis build() {
            return new Analysis(
                    Objects.requireNonNull(this.analysis, "analysis"),
                    Objects.requireNonNull(this.stories, "stories"),
                    Objects.requireNonNull(this.chat, "chat"),
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.state, "state"),
                    this.stoppedBy,
                    this.end,
                    this.hours,
                    Objects.requireNonNull(this.bound, "bound"),
                    Objects.requireNonNull(this.usage, "usage"),
                    Objects.requireNonNull(this.release, "release"),
                    Objects.requireNonNull(this.agents, "agents"),
                    Objects.requireNonNull(this.points, "points"),
                    Objects.requireNonNull(this.questions, "questions"),
                    Objects.requireNonNull(this.between, "between"),
                    Objects.requireNonNull(this.changes, "changes"),
                    Objects.requireNonNull(this.waiting, "waiting"),
                    this.standing,
                    this.accepting,
                    this.movesTo,
                    Objects.requireNonNull(this.endable, "endable"),
                    Objects.requireNonNull(this.changed, "changed"),
                    Objects.requireNonNull(this.notAnalyzed, "notAnalyzed"));
        }
    }
}
