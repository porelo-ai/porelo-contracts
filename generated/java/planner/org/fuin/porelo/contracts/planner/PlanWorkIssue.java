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
 * The record PlanWorkIssue.
 *
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param reason Why the issue needs attention, NONE if it does not; MANUAL says a person now works
 *     it by hand, so no further task of the run takes it, no role is bound to it and it needs
 *     nobody's attention; it is shown as the person's. BLOCKING_FINDINGS and ROUND_LIMIT both stop
 *     a reading with blocking findings, readingStopped true: below the readings granted and at
 *     them. In a run of a running plan a reading below them leads to its rework by itself and asks
 *     nobody, so BLOCKING_FINDINGS stands there only where no rework may follow, such as at an
 *     issue a person works by hand; a rework that cannot be offered leaves the reading stopped with
 *     NEXT_STEP_UNAVAILABLE. INVALID_FINDINGS stops a reading whose findings could not be read,
 *     readingStopped true, with a round counted, roundsMost raised by one without using up the
 *     limit, and no findings kept: the person has the same build read again or takes it to Review;
 *     an issue moved meanwhile gets NEXT_STEP_UNAVAILABLE without a stop, as at any end. FAILED
 *     says the task did not finish or declared its work failed, BLOCKED that it declared its work
 *     blocked; the issue stays in its state and the task's why says what went wrong. NOTHING_PUSHED
 *     says the task ended and Porelo's gate knows no push of it: its agent made no change, or
 *     handed none in; the issue stays in its state, and the task's answer says why. A reader's
 *     FAILED or BLOCKED stops its reading as INVALID_FINDINGS does, readingStopped true, with a
 *     round counted, roundsMost raised by one without using up the limit, and no findings kept.
 *     PLACE_CHANGED says what was read where the issue's work waits, or another author's end, named
 *     another task or place than the run keeps, or that Porelo refused to start the issue's rework
 *     at its kept place as NotTheTasksPush; the kept place stands and nothing moved. It also says
 *     that a rework waits, its offer still offered, as another task holds the branch of the open
 *     pull request of the issue's last build, or its task cannot go on there and the pull request's
 *     address is not known: no new task starts beside an open pull request, and the start is tried
 *     again. PLACE_UNREADABLE says the same of a rework while that pull request or its forge cannot
 *     be read. START_REFUSED says Porelo refused to start the issue's offered task, with
 *     `startRefusal` naming why; the offer stays offered, and each issue the planner moved to its
 *     working state for that Start goes back to the state it came from, in a write checked against
 *     the versions read just before, tried again while the tracker is busy; where one of them was
 *     moved since, nothing goes back and they ask with NEXT_STEP_UNAVAILABLE. The same give-back
 *     follows a stop, a halt, a new order, a story gone and a wait for a key run out of an offer
 *     whose task never started. STOP_HELD says Porelo would not stop the issue's started task
 *     because it holds work that never reached the gate: the task and the issue's lane stay, and
 *     `startRefusal` carries Porelo's words as its `detail` under the name HoldsWork.
 *     NO_CERTIFIED_KEY says the issue's offered task found no certified key in its plan's stock for
 *     one polling period (`planner.poll-interval`, three minutes unless set; counted from the
 *     planner's first pass that finds none, so it begins again after a restart): the offer stays
 *     offered with no refusal, and it starts once a start draws a key, which clears the reason; the
 *     run's stop replaces it, and so does START_REFUSED where Porelo refuses the offer for another
 *     reason. The person's Certify more for the plan is the way out, and a task the person pressed,
 *     which draws from the stock of its own press, asks nobody. NOT_RELEASED says the same of an
 *     offered task that found keys left in its stock for one polling period, but none whose release
 *     names the task's repository, or the whole project for a task that reads every repository: it
 *     ends as NO_CERTIFIED_KEY does, and the two replace each other when the cause changes. The
 *     person's release of the repository is the way out; an ended plan asks for neither.
 *     RESULT_WAITS says Porelo holds the result of the issue's stage task but the planner cannot
 *     take it for want of access to the forge; the planner takes it when the task hands it in again
 *     after access is given. A later hand-in refused or found missing replaces it with
 *     NEXT_STEP_UNAVAILABLE; a stop, a halt or the person's move ends it too. An issue that waits
 *     for its story's analysis or estimate says NONE, since the analysis itself asks the person;
 *     acceptAnalysis moves the issue on. REJECTED_WITHOUT_POINTS, REVIEW_ROUNDS_USED,
 *     PLACE_UNREADABLE, PLACE_CLOSED and MERGED_OTHER_HEAD stop an issue whose work waits at a
 *     place: rejected with nothing open, its reworks there used up, what is open there unreadable,
 *     closed unmerged, or merged, landed or approved at another head than the one reviewed; nothing
 *     moved. Points or findings open there, with nothing held and no task of the issue offered or
 *     at work, send the issue back to its rework instead, its author offered again in starts; a
 *     reviewer offered there and not started yet holds the rework back, and an end read there voids
 *     that reviewer. A move of the issue by hand clears its reason and its stop. STOPPED_ON_REPORT
 *     says the plan's deputy reported the issue's task, which was stopped, or works on where the
 *     plan's stops of the hour are used up; only the person answers it.
 * @param rounds The member rounds.
 * @param roundsMost The member roundsMost.
 * @param atWork The member atWork.
 * @param needsYou The member needsYou.
 * @param readingStopped The member readingStopped.
 * @param findings The member findings.
 * @param startRefusal What Porelo refused the Start of the issue's offered task with, present while
 *     that refusal stands, the reason being START_REFUSED, or PLACE_CHANGED for a rework refused as
 *     NotTheTasksPush; with STOP_HELD it is the stop Porelo refused, named HoldsWork, with no
 *     parameters; with NEXT_STEP_UNAVAILABLE it is, named NotStartedByPlanner, why the planner did
 *     not make the issue's last start, as its story, an issue or a blocker changed since it was
 *     pressed or an earlier try of it failed and used its key, and absent where that reason has
 *     another cause. Its parameter `pullRequest` says that the start was not made for what became
 *     of the pull request of the issue's last build: CLOSED for one closed unmerged, UNKNOWN where
 *     nobody can tell, OTHER_CHOICE where the rework asks for a mode, agent, model or effort the
 *     task of that build cannot change to. The person's next Start of the issue passes over it and
 *     begins as a new task from the default branch. A StartRuleBroken names its `rule` and `detail`
 *     in the refusal's parameters as Porelo gave them, and a RightsChanged names nothing.
 */
public record PlanWorkIssue(
        String issue,
        String reason,
        long rounds,
        long roundsMost,
        boolean atWork,
        boolean needsYou,
        boolean readingStopped,
        List<Finding> findings,
        @Nullable TaskRefusal startRefusal)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanWorkIssue> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final Long rounds = members_.required("rounds", Shapes.WHOLE);
                        final Long roundsMost = members_.required("roundsMost", Shapes.WHOLE);
                        final Boolean atWork = members_.required("atWork", Shapes.TRUTH);
                        final Boolean needsYou = members_.required("needsYou", Shapes.TRUTH);
                        final Boolean readingStopped =
                                members_.required("readingStopped", Shapes.TRUTH);
                        final List<Finding> findings =
                                members_.required("findings", Shapes.list(Finding.SHAPE));
                        final TaskRefusal startRefusal =
                                members_.optional("startRefusal", TaskRefusal.SHAPE);
                        if (!members_.sound()
                                || issue == null
                                || reason == null
                                || rounds == null
                                || roundsMost == null
                                || atWork == null
                                || needsYou == null
                                || readingStopped == null
                                || findings == null) {
                            return null;
                        }
                        return new PlanWorkIssue(
                                issue,
                                reason,
                                rounds,
                                roundsMost,
                                atWork,
                                needsYou,
                                readingStopped,
                                findings,
                                startRefusal);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanWorkIssue {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(reason, "reason");
        findings = List.copyOf(findings);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanWorkIssue> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("issue", this.issue);
        document.put("reason", this.reason);
        document.put("rounds", this.rounds);
        document.put("roundsMost", this.roundsMost);
        document.put("atWork", this.atWork);
        document.put("needsYou", this.needsYou);
        document.put("readingStopped", this.readingStopped);
        document.put("findings", Shapes.each(this.findings, each1 -> each1.toDocument()));
        if (this.startRefusal != null) {
            document.put("startRefusal", this.startRefusal.toDocument());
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
                .issue(this.issue)
                .reason(this.reason)
                .rounds(this.rounds)
                .roundsMost(this.roundsMost)
                .atWork(this.atWork)
                .needsYou(this.needsYou)
                .readingStopped(this.readingStopped)
                .findings(this.findings)
                .startRefusal(this.startRefusal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanWorkIssue[issue, reason, rounds, roundsMost, atWork, needsYou, readingStopped,"
                   + " findings, startRefusal]";
    }

    /** The words {@code reason} has today; a reader passes over one it does not know. */
    public static final class ReasonWords {
        /** NONE. */
        public static final String NONE = "NONE";

        /** BLOCKING_FINDINGS. */
        public static final String BLOCKING_FINDINGS = "BLOCKING_FINDINGS";

        /** ROUND_LIMIT. */
        public static final String ROUND_LIMIT = "ROUND_LIMIT";

        /** UNPUSHED. */
        public static final String UNPUSHED = "UNPUSHED";

        /** NOTHING_PUSHED. */
        public static final String NOTHING_PUSHED = "NOTHING_PUSHED";

        /** FAILED. */
        public static final String FAILED = "FAILED";

        /** BLOCKED. */
        public static final String BLOCKED = "BLOCKED";

        /** STOPPED. */
        public static final String STOPPED = "STOPPED";

        /** INVALID_FINDINGS. */
        public static final String INVALID_FINDINGS = "INVALID_FINDINGS";

        /** SAVE_REFUSED. */
        public static final String SAVE_REFUSED = "SAVE_REFUSED";

        /** NEXT_STEP_UNAVAILABLE. */
        public static final String NEXT_STEP_UNAVAILABLE = "NEXT_STEP_UNAVAILABLE";

        /** PLACE_CHANGED. */
        public static final String PLACE_CHANGED = "PLACE_CHANGED";

        /** REJECTED_WITHOUT_POINTS. */
        public static final String REJECTED_WITHOUT_POINTS = "REJECTED_WITHOUT_POINTS";

        /** REVIEW_ROUNDS_USED. */
        public static final String REVIEW_ROUNDS_USED = "REVIEW_ROUNDS_USED";

        /** PLACE_UNREADABLE. */
        public static final String PLACE_UNREADABLE = "PLACE_UNREADABLE";

        /** START_REFUSED. */
        public static final String START_REFUSED = "START_REFUSED";

        /** STOP_HELD. */
        public static final String STOP_HELD = "STOP_HELD";

        /** NO_CERTIFIED_KEY. */
        public static final String NO_CERTIFIED_KEY = "NO_CERTIFIED_KEY";

        /** NOT_RELEASED. */
        public static final String NOT_RELEASED = "NOT_RELEASED";

        /** RESULT_WAITS. */
        public static final String RESULT_WAITS = "RESULT_WAITS";

        /** PLACE_CLOSED. */
        public static final String PLACE_CLOSED = "PLACE_CLOSED";

        /** MERGED_OTHER_HEAD. */
        public static final String MERGED_OTHER_HEAD = "MERGED_OTHER_HEAD";

        /** STOPPED_ON_REPORT. */
        public static final String STOPPED_ON_REPORT = "STOPPED_ON_REPORT";

        /** MANUAL. */
        public static final String MANUAL = "MANUAL";

        private ReasonWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable String reason;
        private @Nullable Long rounds;
        private @Nullable Long roundsMost;
        private @Nullable Boolean atWork;
        private @Nullable Boolean needsYou;
        private @Nullable Boolean readingStopped;
        private @Nullable List<Finding> findings;
        private @Nullable TaskRefusal startRefusal;

        private Builder() {}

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
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets rounds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder rounds(final long value) {
            this.rounds = value;
            return this;
        }

        /**
         * Sets roundsMost.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder roundsMost(final long value) {
            this.roundsMost = value;
            return this;
        }

        /**
         * Sets atWork.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder atWork(final boolean value) {
            this.atWork = value;
            return this;
        }

        /**
         * Sets needsYou.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder needsYou(final boolean value) {
            this.needsYou = value;
            return this;
        }

        /**
         * Sets readingStopped.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readingStopped(final boolean value) {
            this.readingStopped = value;
            return this;
        }

        /**
         * Sets findings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder findings(final List<Finding> value) {
            this.findings = value;
            return this;
        }

        /**
         * Sets startRefusal.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder startRefusal(final @Nullable TaskRefusal value) {
            this.startRefusal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanWorkIssue build() {
            return new PlanWorkIssue(
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.rounds, "rounds"),
                    Objects.requireNonNull(this.roundsMost, "roundsMost"),
                    Objects.requireNonNull(this.atWork, "atWork"),
                    Objects.requireNonNull(this.needsYou, "needsYou"),
                    Objects.requireNonNull(this.readingStopped, "readingStopped"),
                    Objects.requireNonNull(this.findings, "findings"),
                    this.startRefusal);
        }
    }
}
