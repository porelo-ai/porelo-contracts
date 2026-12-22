package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An issue's text by its parts, each by the name setIssueText writes it under; a part the text does
 * not hold is absent.
 *
 * @param covers The member covers.
 * @param whyThisSize The member whyThisSize.
 * @param whatMustBeTrue The member whatMustBeTrue.
 * @param plan The member plan.
 * @param acceptance The member acceptance.
 * @param openQuestions The member openQuestions.
 * @param toBeChecked The member toBeChecked.
 * @param findings The member findings.
 */
public record TextParts(
        @Nullable String covers,
        @Nullable String whyThisSize,
        @Nullable String whatMustBeTrue,
        @Nullable String plan,
        @Nullable String acceptance,
        @Nullable String openQuestions,
        @Nullable String toBeChecked,
        @Nullable String findings)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TextParts> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String covers = members_.optional("covers", Shapes.TEXT);
                        final String whyThisSize = members_.optional("whyThisSize", Shapes.TEXT);
                        final String whatMustBeTrue =
                                members_.optional("whatMustBeTrue", Shapes.TEXT);
                        final String plan = members_.optional("plan", Shapes.TEXT);
                        final String acceptance = members_.optional("acceptance", Shapes.TEXT);
                        final String openQuestions =
                                members_.optional("openQuestions", Shapes.TEXT);
                        final String toBeChecked = members_.optional("toBeChecked", Shapes.TEXT);
                        final String findings = members_.optional("findings", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new TextParts(
                                covers,
                                whyThisSize,
                                whatMustBeTrue,
                                plan,
                                acceptance,
                                openQuestions,
                                toBeChecked,
                                findings);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TextParts> read(final @Nullable Object document) {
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
        if (this.covers != null) {
            document.put("covers", this.covers);
        }
        if (this.whyThisSize != null) {
            document.put("whyThisSize", this.whyThisSize);
        }
        if (this.whatMustBeTrue != null) {
            document.put("whatMustBeTrue", this.whatMustBeTrue);
        }
        if (this.plan != null) {
            document.put("plan", this.plan);
        }
        if (this.acceptance != null) {
            document.put("acceptance", this.acceptance);
        }
        if (this.openQuestions != null) {
            document.put("openQuestions", this.openQuestions);
        }
        if (this.toBeChecked != null) {
            document.put("toBeChecked", this.toBeChecked);
        }
        if (this.findings != null) {
            document.put("findings", this.findings);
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
                .covers(this.covers)
                .whyThisSize(this.whyThisSize)
                .whatMustBeTrue(this.whatMustBeTrue)
                .plan(this.plan)
                .acceptance(this.acceptance)
                .openQuestions(this.openQuestions)
                .toBeChecked(this.toBeChecked)
                .findings(this.findings);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TextParts[covers, whyThisSize, whatMustBeTrue, plan, acceptance, openQuestions,"
                   + " toBeChecked, findings]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param covers As {@link TextParts#covers}.
     * @param whyThisSize As {@link TextParts#whyThisSize}.
     * @param whatMustBeTrue As {@link TextParts#whatMustBeTrue}.
     * @param plan As {@link TextParts#plan}.
     * @param acceptance As {@link TextParts#acceptance}.
     * @param openQuestions As {@link TextParts#openQuestions}.
     * @param toBeChecked As {@link TextParts#toBeChecked}.
     * @param findings As {@link TextParts#findings}.
     */
    public record Draft(
            @Nullable String covers,
            @Nullable String whyThisSize,
            @Nullable String whatMustBeTrue,
            @Nullable String plan,
            @Nullable String acceptance,
            @Nullable String openQuestions,
            @Nullable String toBeChecked,
            @Nullable String findings) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("covers", Shapes.TEXT),
                                        members_.optional("whyThisSize", Shapes.TEXT),
                                        members_.optional("whatMustBeTrue", Shapes.TEXT),
                                        members_.optional("plan", Shapes.TEXT),
                                        members_.optional("acceptance", Shapes.TEXT),
                                        members_.optional("openQuestions", Shapes.TEXT),
                                        members_.optional("toBeChecked", Shapes.TEXT),
                                        members_.optional("findings", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "TextParts.Draft[covers, whyThisSize, whatMustBeTrue, plan, acceptance,"
                       + " openQuestions, toBeChecked, findings]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String covers;
        private @Nullable String whyThisSize;
        private @Nullable String whatMustBeTrue;
        private @Nullable String plan;
        private @Nullable String acceptance;
        private @Nullable String openQuestions;
        private @Nullable String toBeChecked;
        private @Nullable String findings;

        private Builder() {}

        /**
         * Sets covers.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder covers(final @Nullable String value) {
            this.covers = value;
            return this;
        }

        /**
         * Sets whyThisSize.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder whyThisSize(final @Nullable String value) {
            this.whyThisSize = value;
            return this;
        }

        /**
         * Sets whatMustBeTrue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder whatMustBeTrue(final @Nullable String value) {
            this.whatMustBeTrue = value;
            return this;
        }

        /**
         * Sets plan.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder plan(final @Nullable String value) {
            this.plan = value;
            return this;
        }

        /**
         * Sets acceptance.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder acceptance(final @Nullable String value) {
            this.acceptance = value;
            return this;
        }

        /**
         * Sets openQuestions.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder openQuestions(final @Nullable String value) {
            this.openQuestions = value;
            return this;
        }

        /**
         * Sets toBeChecked.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder toBeChecked(final @Nullable String value) {
            this.toBeChecked = value;
            return this;
        }

        /**
         * Sets findings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder findings(final @Nullable String value) {
            this.findings = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TextParts build() {
            return new TextParts(
                    this.covers,
                    this.whyThisSize,
                    this.whatMustBeTrue,
                    this.plan,
                    this.acceptance,
                    this.openQuestions,
                    this.toBeChecked,
                    this.findings);
        }
    }
}
