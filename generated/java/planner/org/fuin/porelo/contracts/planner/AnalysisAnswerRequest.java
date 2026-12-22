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
 * The person's answer to one point.
 *
 * @param point The point's or question's key, as getAnalysis answers it.
 * @param answer The member answer.
 * @param reason Why the person rejects it; required with REJECT.
 */
public record AnalysisAnswerRequest(
        String point, AnalysisAnswerKind answer, @Nullable String reason) implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisAnswerRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String point = members_.required("point", Shapes.TEXT);
                        final AnalysisAnswerKind answer =
                                members_.required("answer", Shapes.word(AnalysisAnswerKind::of));
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        if (!members_.sound() || point == null || answer == null) {
                            return null;
                        }
                        return new AnalysisAnswerRequest(point, answer, reason);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisAnswerRequest {
        Objects.requireNonNull(point, "point");
        Objects.requireNonNull(answer, "answer");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisAnswerRequest> read(final @Nullable Object document) {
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
        document.put("point", this.point);
        document.put("answer", this.answer.text());
        if (this.reason != null) {
            document.put("reason", this.reason);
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
        return new Builder().point(this.point).answer(this.answer).reason(this.reason);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisAnswerRequest[point, answer, reason]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param point As {@link AnalysisAnswerRequest#point}.
     * @param answer As {@link AnalysisAnswerRequest#answer}.
     * @param reason As {@link AnalysisAnswerRequest#reason}.
     */
    public record Draft(
            @Nullable String point, @Nullable AnalysisAnswerKind answer, @Nullable String reason) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("point", Shapes.TEXT),
                                        members_.required(
                                                "answer", Shapes.word(AnalysisAnswerKind::of)),
                                        members_.optional("reason", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "AnalysisAnswerRequest.Draft[point, answer, reason]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String point;
        private @Nullable AnalysisAnswerKind answer;
        private @Nullable String reason;

        private Builder() {}

        /**
         * Sets point.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder point(final String value) {
            this.point = value;
            return this;
        }

        /**
         * Sets answer.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder answer(final AnalysisAnswerKind value) {
            this.answer = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable String value) {
            this.reason = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisAnswerRequest build() {
            return new AnalysisAnswerRequest(
                    Objects.requireNonNull(this.point, "point"),
                    Objects.requireNonNull(this.answer, "answer"),
                    this.reason);
        }
    }
}
