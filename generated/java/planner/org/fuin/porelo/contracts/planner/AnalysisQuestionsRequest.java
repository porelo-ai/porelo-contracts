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
 * The person's answers to one block of questions.
 *
 * @param answers The member answers.
 */
public record AnalysisQuestionsRequest(List<AnalysisQuestionAnswer> answers) implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisQuestionsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<AnalysisQuestionAnswer> answers =
                                members_.required(
                                        "answers", Shapes.list(AnalysisQuestionAnswer.SHAPE));
                        if (!members_.sound() || answers == null) {
                            return null;
                        }
                        return new AnalysisQuestionsRequest(answers);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisQuestionsRequest {
        answers = List.copyOf(answers);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisQuestionsRequest> read(final @Nullable Object document) {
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
        document.put("answers", Shapes.each(this.answers, each1 -> each1.toDocument()));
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
        return new Builder().answers(this.answers);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisQuestionsRequest[answers]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param answers As {@link AnalysisQuestionsRequest#answers}.
     */
    public record Draft(@Nullable List<AnalysisQuestionAnswer.@Nullable Draft> answers) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required(
                                                "answers",
                                                Shapes.draftList(
                                                        AnalysisQuestionAnswer.Draft.SHAPE))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "AnalysisQuestionsRequest.Draft[answers]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<AnalysisQuestionAnswer> answers;

        private Builder() {}

        /**
         * Sets answers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder answers(final List<AnalysisQuestionAnswer> value) {
            this.answers = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisQuestionsRequest build() {
            return new AnalysisQuestionsRequest(Objects.requireNonNull(this.answers, "answers"));
        }
    }
}
