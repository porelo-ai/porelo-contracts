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
 * The record TaskEnded.
 *
 * @param at The member at.
 * @param finished The member finished.
 * @param why The member why.
 * @param answer The agent's unmapped answer, at most 65536 UTF-8 bytes.
 * @param unpushed The member unpushed.
 * @param landed Where the task's work landed, copied unchanged from Porelo's task row; absent or
 *     empty while the work still waits at the gate.
 * @param outcome The outcome the task declared, copied unchanged from Porelo's end record; absent
 *     when it declared none. BLOCKED and FAILED leave the task's issues in their state under Needs
 *     you, whatever finished says, and why carries the task's reason; DONE and an absent outcome
 *     are judged by finished and unpushed, and the end of a task whose role reports findings by
 *     finished and its findings alone, since it delivers only its answer.
 * @param neverLands Why the task's work will never land, one line in the planner's words, such as
 *     "Its task ended failed, so its work never lands."; present once the planner has settled it,
 *     absent while the work may still land. The planner keeps it in the run's record, so it is
 *     settled once and no longer read from Porelo's records, a restart included; the screen shows
 *     it on the offer's row in place of waiting for its landing. The planner alone sets it: a task
 *     event whose ended names it is refused.
 */
public record TaskEnded(
        String at,
        boolean finished,
        String why,
        String answer,
        long unpushed,
        @Nullable List<Landing> landed,
        @Nullable TaskOutcome outcome,
        @Nullable String neverLands)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskEnded> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String at = members_.required("at", Shapes.TEXT);
                        final Boolean finished = members_.required("finished", Shapes.TRUTH);
                        final String why = members_.required("why", Shapes.TEXT);
                        final String answer = members_.required("answer", Shapes.TEXT);
                        final Long unpushed = members_.required("unpushed", Shapes.WHOLE);
                        final List<Landing> landed =
                                members_.optional("landed", Shapes.list(Landing.SHAPE));
                        final TaskOutcome outcome =
                                members_.optional("outcome", Shapes.word(TaskOutcome::of));
                        final String neverLands = members_.optional("neverLands", Shapes.TEXT);
                        if (!members_.sound()
                                || at == null
                                || finished == null
                                || why == null
                                || answer == null
                                || unpushed == null) {
                            return null;
                        }
                        return new TaskEnded(
                                at, finished, why, answer, unpushed, landed, outcome, neverLands);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskEnded {
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(why, "why");
        Objects.requireNonNull(answer, "answer");
        landed = landed == null ? null : List.copyOf(landed);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskEnded> read(final @Nullable Object document) {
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
        document.put("at", this.at);
        document.put("finished", this.finished);
        document.put("why", this.why);
        document.put("answer", this.answer);
        document.put("unpushed", this.unpushed);
        if (this.landed != null) {
            document.put("landed", Shapes.each(this.landed, each1 -> each1.toDocument()));
        }
        if (this.outcome != null) {
            document.put("outcome", this.outcome.text());
        }
        if (this.neverLands != null) {
            document.put("neverLands", this.neverLands);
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
                .at(this.at)
                .finished(this.finished)
                .why(this.why)
                .answer(this.answer)
                .unpushed(this.unpushed)
                .landed(this.landed)
                .outcome(this.outcome)
                .neverLands(this.neverLands);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskEnded[at, finished, why, answer, unpushed, landed, outcome, neverLands]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param at As {@link TaskEnded#at}.
     * @param finished As {@link TaskEnded#finished}.
     * @param why As {@link TaskEnded#why}.
     * @param answer As {@link TaskEnded#answer}.
     * @param unpushed As {@link TaskEnded#unpushed}.
     * @param landed As {@link TaskEnded#landed}.
     * @param outcome As {@link TaskEnded#outcome}.
     * @param neverLands As {@link TaskEnded#neverLands}.
     */
    public record Draft(
            @Nullable String at,
            @Nullable Boolean finished,
            @Nullable String why,
            @Nullable String answer,
            @Nullable Long unpushed,
            @Nullable List<Landing.@Nullable Draft> landed,
            @Nullable TaskOutcome outcome,
            @Nullable String neverLands) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("at", Shapes.TEXT),
                                        members_.required("finished", Shapes.TRUTH),
                                        members_.required("why", Shapes.TEXT),
                                        members_.required("answer", Shapes.TEXT),
                                        members_.required("unpushed", Shapes.WHOLE),
                                        members_.optional(
                                                "landed", Shapes.draftList(Landing.Draft.SHAPE)),
                                        members_.optional("outcome", Shapes.word(TaskOutcome::of)),
                                        members_.optional("neverLands", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "TaskEnded.Draft[at, finished, why, answer, unpushed, landed, outcome,"
                       + " neverLands]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String at;
        private @Nullable Boolean finished;
        private @Nullable String why;
        private @Nullable String answer;
        private @Nullable Long unpushed;
        private @Nullable List<Landing> landed;
        private @Nullable TaskOutcome outcome;
        private @Nullable String neverLands;

        private Builder() {}

        /**
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets finished.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder finished(final boolean value) {
            this.finished = value;
            return this;
        }

        /**
         * Sets why.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder why(final String value) {
            this.why = value;
            return this;
        }

        /**
         * Sets answer.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder answer(final String value) {
            this.answer = value;
            return this;
        }

        /**
         * Sets unpushed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unpushed(final long value) {
            this.unpushed = value;
            return this;
        }

        /**
         * Sets landed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder landed(final @Nullable List<Landing> value) {
            this.landed = value;
            return this;
        }

        /**
         * Sets outcome.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder outcome(final @Nullable TaskOutcome value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets neverLands.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder neverLands(final @Nullable String value) {
            this.neverLands = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskEnded build() {
            return new TaskEnded(
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.finished, "finished"),
                    Objects.requireNonNull(this.why, "why"),
                    Objects.requireNonNull(this.answer, "answer"),
                    Objects.requireNonNull(this.unpushed, "unpushed"),
                    this.landed,
                    this.outcome,
                    this.neverLands);
        }
    }
}
