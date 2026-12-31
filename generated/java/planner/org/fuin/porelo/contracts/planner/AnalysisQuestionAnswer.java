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
 * The person's answer to one question, a choice it offers, the person's own words, or both.
 *
 * @param question The question's key.
 * @param choice The id of a choice the question offers; absent for a question that offers none.
 * @param words The person's own words; needed for a question that offers no choice.
 */
public record AnalysisQuestionAnswer(
        String question, @Nullable String choice, @Nullable String words) implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisQuestionAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String question = members_.required("question", Shapes.TEXT);
                        final String choice = members_.optional("choice", Shapes.TEXT);
                        final String words = members_.optional("words", Shapes.TEXT);
                        if (!members_.sound() || question == null) {
                            return null;
                        }
                        return new AnalysisQuestionAnswer(question, choice, words);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisQuestionAnswer {
        Objects.requireNonNull(question, "question");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisQuestionAnswer> read(final @Nullable Object document) {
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
        document.put("question", this.question);
        if (this.choice != null) {
            document.put("choice", this.choice);
        }
        if (this.words != null) {
            document.put("words", this.words);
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
        return new Builder().question(this.question).choice(this.choice).words(this.words);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisQuestionAnswer[question, choice, words]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param question As {@link AnalysisQuestionAnswer#question}.
     * @param choice As {@link AnalysisQuestionAnswer#choice}.
     * @param words As {@link AnalysisQuestionAnswer#words}.
     */
    public record Draft(
            @Nullable String question, @Nullable String choice, @Nullable String words) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("question", Shapes.TEXT),
                                        members_.optional("choice", Shapes.TEXT),
                                        members_.optional("words", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "AnalysisQuestionAnswer.Draft[question, choice, words]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String question;
        private @Nullable String choice;
        private @Nullable String words;

        private Builder() {}

        /**
         * Sets question.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder question(final String value) {
            this.question = value;
            return this;
        }

        /**
         * Sets choice.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder choice(final @Nullable String value) {
            this.choice = value;
            return this;
        }

        /**
         * Sets words.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder words(final @Nullable String value) {
            this.words = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisQuestionAnswer build() {
            return new AnalysisQuestionAnswer(
                    Objects.requireNonNull(this.question, "question"), this.choice, this.words);
        }
    }
}
