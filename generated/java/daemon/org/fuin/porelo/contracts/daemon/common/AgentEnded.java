package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * How a task's agent ended its run, as the agent read its own last event.
 *
 * @param at When the task's log was last written, ISO-8601.
 * @param finished Whether the prompt was answered to its end.
 * @param error "" when finished; else the text as the agent or its provider gave it.
 * @param source Whose the error is: "provider" or "agent". A provider's is named as the provider's,
 *     so a person looks there - credits, key, limits - and not at Porelo. "porelo" when Porelo
 *     ended the run at its time limit, or when a memory bound ended it.
 * @param status The provider's HTTP status, when the provider refused: 402, 401, 429, 403.
 * @param unpushed Changed files and commits in the workspace that never reached the gate: work an
 *     agent wrote before it ended and did not push.
 * @param answer What the agent answered: its last message, as the record its definition declares as
 *     the last message gives it, "" when it declares none or wrote none. A long answer keeps its
 *     end, at most 16 KiB of its UTF-8 and starting at a whole character, since a work order asks
 *     for its last line.
 * @param answerCut Whether the answer was longer and only its end is kept.
 * @param limit Whether Porelo ended the run because its time limit passed (Start's minutes): its
 *     container was stopped as a stop does, its log, workspace and result kept. finished is false
 *     and error names the minutes.
 * @param result What was taken of the file the task hands back, once its end took it. Absent for a
 *     task started without Start's result, and while nothing was taken.
 */
public record AgentEnded(
        String at,
        boolean finished,
        String error,
        String source,
        @Nullable Long status,
        long unpushed,
        String answer,
        boolean answerCut,
        boolean limit,
        @Nullable TaskResult result)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AgentEnded> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String at = members_.required("at", Shapes.TEXT);
                        final Boolean finished = members_.required("finished", Shapes.TRUTH);
                        final String error = members_.required("error", Shapes.TEXT);
                        final String source = members_.required("source", Shapes.TEXT);
                        final Long status = members_.optional("status", Shapes.WHOLE);
                        final Long unpushed = members_.required("unpushed", Shapes.WHOLE);
                        final String answer = members_.required("answer", Shapes.TEXT);
                        final Boolean answerCut = members_.required("answerCut", Shapes.TRUTH);
                        final Boolean limit = members_.required("limit", Shapes.TRUTH);
                        final TaskResult result = members_.optional("result", TaskResult.SHAPE);
                        if (!members_.sound()
                                || at == null
                                || finished == null
                                || error == null
                                || source == null
                                || unpushed == null
                                || answer == null
                                || answerCut == null
                                || limit == null) {
                            return null;
                        }
                        return new AgentEnded(
                                at, finished, error, source, status, unpushed, answer, answerCut,
                                limit, result);
                    });

    /** Refuses a missing member and copies the lists. */
    public AgentEnded {
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(error, "error");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(answer, "answer");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AgentEnded> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("at", this.at);
        document.put("finished", this.finished);
        document.put("error", this.error);
        document.put("source", this.source);
        if (this.status != null) {
            document.put("status", this.status);
        }
        document.put("unpushed", this.unpushed);
        document.put("answer", this.answer);
        document.put("answerCut", this.answerCut);
        document.put("limit", this.limit);
        if (this.result != null) {
            document.put("result", this.result.toDocument());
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
                .error(this.error)
                .source(this.source)
                .status(this.status)
                .unpushed(this.unpushed)
                .answer(this.answer)
                .answerCut(this.answerCut)
                .limit(this.limit)
                .result(this.result);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AgentEnded[at, finished, error, source, status, unpushed, answer, answerCut, limit,"
                   + " result]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String at;
        private @Nullable Boolean finished;
        private @Nullable String error;
        private @Nullable String source;
        private @Nullable Long status;
        private @Nullable Long unpushed;
        private @Nullable String answer;
        private @Nullable Boolean answerCut;
        private @Nullable Boolean limit;
        private @Nullable TaskResult result;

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
         * Sets error.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder error(final String value) {
            this.error = value;
            return this;
        }

        /**
         * Sets source.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder source(final String value) {
            this.source = value;
            return this;
        }

        /**
         * Sets status.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder status(final @Nullable Long value) {
            this.status = value;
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
         * Sets answerCut.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder answerCut(final boolean value) {
            this.answerCut = value;
            return this;
        }

        /**
         * Sets limit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder limit(final boolean value) {
            this.limit = value;
            return this;
        }

        /**
         * Sets result.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder result(final @Nullable TaskResult value) {
            this.result = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AgentEnded build() {
            return new AgentEnded(
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.finished, "finished"),
                    Objects.requireNonNull(this.error, "error"),
                    Objects.requireNonNull(this.source, "source"),
                    this.status,
                    Objects.requireNonNull(this.unpushed, "unpushed"),
                    Objects.requireNonNull(this.answer, "answer"),
                    Objects.requireNonNull(this.answerCut, "answerCut"),
                    Objects.requireNonNull(this.limit, "limit"),
                    this.result);
        }
    }
}
