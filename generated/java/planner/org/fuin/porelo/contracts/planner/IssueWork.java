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
 * What the planner's runs know of one issue. An issue without work is at work in no run, asks
 * nobody, has no reading rounds and no findings, and stands in no working state without a run:
 * every flag false, attention NONE and no other member.
 *
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param rounds Absent when no reading record is known.
 * @param roundsMost The member roundsMost.
 * @param atWork The member atWork.
 * @param needsYou Whether the person must act on it: a run of this planner raised it, with the
 *     reason in attention. An issue a person works, or one with no run here, is never raised.
 * @param readingStopped The member readingStopped.
 * @param noRunHere Whether an issue an agent works stands in a working state while no run of this
 *     planner works it or a story holding it now, with a task offered or started, and no run raised
 *     it, such as work started elsewhere, set by a commit or moved by hand beside a run that ended;
 *     it is shown, not raised.
 * @param attention Why the person must act, the reason the run reported; NONE when needsYou is
 *     false. BLOCKING_FINDINGS says a reading found what blocks the issue in a run of no running
 *     plan, or where no rework may follow; in a running plan the rework follows by itself while
 *     readings are left. ROUND_LIMIT says the last reading granted found it. NOTHING_PUSHED says
 *     the task ended and Porelo's gate knows no push of it: its agent made no change, or handed
 *     none in; the issue stays in its state, and the task's answer says why. INVALID_FINDINGS says
 *     a reader's findings could not be read: its reading stops, readingStopped true, for Read again
 *     or Review anyway. FAILED and BLOCKED of a reader stop its reading the same way. PLACE_CHANGED
 *     says what was read where the issue's work waits, or another author's end, named another task
 *     or place than the one the run keeps: the kept place stands and nothing moved.
 *     REJECTED_WITHOUT_POINTS says the push where the issue's work waits was rejected with nothing
 *     open, so no rework can say what to change. REVIEW_ROUNDS_USED says points stand open there
 *     after as many reworks at that place as the issue's readings allowed. PLACE_UNREADABLE says
 *     what is open there could not be read, wholly or in part; nothing moved, and it is read again.
 *     START_REFUSED says Porelo refused to start the issue's offered task, which stays offered: the
 *     refusal stands under Needs you until a Start of it goes through. NO_CERTIFIED_KEY says the
 *     issue's offered task found no certified key in its plan's stock for one polling period
 *     (`planner.poll-interval`, three minutes unless set; the planner counts it from its first pass
 *     that finds none, so it begins again after a restart): the offer stays offered with no refusal
 *     and is asked for again, and the reason is recorded again at a later pass if a person's move
 *     cleared it while no key is drawn. It ends once a start draws a key, Porelo refuses the offer
 *     for another reason, which then stands, or the run stops. A task the person pressed draws from
 *     the stock of its own press, which Certify more for the plan does not fill, so it asks nobody.
 *     NOT_RELEASED says the same of an offered task that found keys left in its stock for one
 *     polling period, but none whose release names the task's repository, or the whole project for
 *     a task that reads every repository: it ends as NO_CERTIFIED_KEY does, and the two replace
 *     each other when the cause changes. The person's release of the repository is the way out; an
 *     ended plan asks for neither. RESULT_WAITS says Porelo holds the result of the issue's stage
 *     task but the planner cannot take it for want of access to the forge; the planner takes it
 *     when the task hands it in again after access is given, which clears the reason. A later
 *     hand-in refused or found missing replaces it with NEXT_STEP_UNAVAILABLE, and a stop, a halt
 *     or the person's move ends it too. An issue whose working state asks for the story's analysis
 *     or estimate says NONE while it waits for that analysis: the analysis itself asks the person,
 *     as `needsYou` of getProjectWork names it. PLACE_CLOSED says the pull request there was closed
 *     unmerged; MERGED_OTHER_HEAD says it merged, landed or was approved at another head than the
 *     one a reviewer reviewed there, or with none reviewed. Under a reviewer's rule, work merged or
 *     landed at the head reviewed, or approved there with nothing open and nothing held, moves the
 *     issue on to its rule's done state, Review; completing it is the person's, and rejecting it
 *     the person's or their assistant's. STOPPED_ON_REPORT says the plan's deputy reported the
 *     issue's task, which was stopped, or works on where the plan's stops of the hour are used up;
 *     only the person answers it.
 * @param findings The member findings.
 * @param answered The last answer a plan's deputy gave for the issue, kept until the next answer or
 *     until the issue asks anew; absent where no deputy answered.
 * @param reported The report of the plan's deputy the issue's task was stopped or named by, while
 *     the issue asks the person for it; absent otherwise.
 */
public record IssueWork(
        String issue,
        @Nullable Long rounds,
        @Nullable Long roundsMost,
        boolean atWork,
        boolean needsYou,
        boolean readingStopped,
        boolean noRunHere,
        String attention,
        @Nullable List<Finding> findings,
        @Nullable IssueAnswered answered,
        @Nullable IssueReported reported)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<IssueWork> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final Long rounds = members_.optional("rounds", Shapes.WHOLE);
                        final Long roundsMost = members_.optional("roundsMost", Shapes.WHOLE);
                        final Boolean atWork = members_.required("atWork", Shapes.TRUTH);
                        final Boolean needsYou = members_.required("needsYou", Shapes.TRUTH);
                        final Boolean readingStopped =
                                members_.required("readingStopped", Shapes.TRUTH);
                        final Boolean noRunHere = members_.required("noRunHere", Shapes.TRUTH);
                        final String attention = members_.required("attention", Shapes.TEXT);
                        final List<Finding> findings =
                                members_.optional("findings", Shapes.list(Finding.SHAPE));
                        final IssueAnswered answered =
                                members_.optional("answered", IssueAnswered.SHAPE);
                        final IssueReported reported =
                                members_.optional("reported", IssueReported.SHAPE);
                        if (!members_.sound()
                                || issue == null
                                || atWork == null
                                || needsYou == null
                                || readingStopped == null
                                || noRunHere == null
                                || attention == null) {
                            return null;
                        }
                        return new IssueWork(
                                issue,
                                rounds,
                                roundsMost,
                                atWork,
                                needsYou,
                                readingStopped,
                                noRunHere,
                                attention,
                                findings,
                                answered,
                                reported);
                    });

    /** Refuses a missing member and copies the lists. */
    public IssueWork {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(attention, "attention");
        findings = findings == null ? null : List.copyOf(findings);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssueWork> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("issue", this.issue);
        if (this.rounds != null) {
            document.put("rounds", this.rounds);
        }
        if (this.roundsMost != null) {
            document.put("roundsMost", this.roundsMost);
        }
        document.put("atWork", this.atWork);
        document.put("needsYou", this.needsYou);
        document.put("readingStopped", this.readingStopped);
        document.put("noRunHere", this.noRunHere);
        document.put("attention", this.attention);
        if (this.findings != null) {
            document.put("findings", Shapes.each(this.findings, each1 -> each1.toDocument()));
        }
        if (this.answered != null) {
            document.put("answered", this.answered.toDocument());
        }
        if (this.reported != null) {
            document.put("reported", this.reported.toDocument());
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
                .rounds(this.rounds)
                .roundsMost(this.roundsMost)
                .atWork(this.atWork)
                .needsYou(this.needsYou)
                .readingStopped(this.readingStopped)
                .noRunHere(this.noRunHere)
                .attention(this.attention)
                .findings(this.findings)
                .answered(this.answered)
                .reported(this.reported);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssueWork[issue, rounds, roundsMost, atWork, needsYou, readingStopped, noRunHere,"
                   + " attention, findings, answered, reported]";
    }

    /** The words {@code attention} has today; a reader passes over one it does not know. */
    public static final class AttentionWords {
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

        private AttentionWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable Long rounds;
        private @Nullable Long roundsMost;
        private @Nullable Boolean atWork;
        private @Nullable Boolean needsYou;
        private @Nullable Boolean readingStopped;
        private @Nullable Boolean noRunHere;
        private @Nullable String attention;
        private @Nullable List<Finding> findings;
        private @Nullable IssueAnswered answered;
        private @Nullable IssueReported reported;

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
         * Sets rounds.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rounds(final @Nullable Long value) {
            this.rounds = value;
            return this;
        }

        /**
         * Sets roundsMost.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder roundsMost(final @Nullable Long value) {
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
         * Sets noRunHere.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder noRunHere(final boolean value) {
            this.noRunHere = value;
            return this;
        }

        /**
         * Sets attention.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder attention(final String value) {
            this.attention = value;
            return this;
        }

        /**
         * Sets findings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder findings(final @Nullable List<Finding> value) {
            this.findings = value;
            return this;
        }

        /**
         * Sets answered.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder answered(final @Nullable IssueAnswered value) {
            this.answered = value;
            return this;
        }

        /**
         * Sets reported.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reported(final @Nullable IssueReported value) {
            this.reported = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public IssueWork build() {
            return new IssueWork(
                    Objects.requireNonNull(this.issue, "issue"),
                    this.rounds,
                    this.roundsMost,
                    Objects.requireNonNull(this.atWork, "atWork"),
                    Objects.requireNonNull(this.needsYou, "needsYou"),
                    Objects.requireNonNull(this.readingStopped, "readingStopped"),
                    Objects.requireNonNull(this.noRunHere, "noRunHere"),
                    Objects.requireNonNull(this.attention, "attention"),
                    this.findings,
                    this.answered,
                    this.reported);
        }
    }
}
