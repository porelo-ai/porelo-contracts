package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One step of an acceptance, with what it does.
 *
 * @param step A step of an acceptance. CHECK judges every point against the board; SAVE writes
 *     them, as one save; MOVE moves the issues of the run that asked for the analysis on to its
 *     rule's done state, but for those acceptAnalysis leaves where they are; STOP stops the agents
 *     and ends the analysis's key stock.
 * @param points With SAVE, how many points it writes.
 * @param issues With SAVE, how many issues that stand on the board it writes; with MOVE, how many
 *     it moves.
 * @param newIssues With SAVE, how many new issues it makes.
 * @param to With MOVE, the state the issues go to.
 */
public record AnalysisAcceptStep(
        String step,
        @Nullable Long points,
        @Nullable Long issues,
        @Nullable Long newIssues,
        @Nullable String to)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisAcceptStep> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String step = members_.required("step", Shapes.TEXT);
                        final Long points = members_.optional("points", Shapes.WHOLE);
                        final Long issues = members_.optional("issues", Shapes.WHOLE);
                        final Long newIssues = members_.optional("newIssues", Shapes.WHOLE);
                        final String to = members_.optional("to", Shapes.TEXT);
                        if (!members_.sound() || step == null) {
                            return null;
                        }
                        return new AnalysisAcceptStep(step, points, issues, newIssues, to);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisAcceptStep {
        Objects.requireNonNull(step, "step");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisAcceptStep> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("step", this.step);
        if (this.points != null) {
            document.put("points", this.points);
        }
        if (this.issues != null) {
            document.put("issues", this.issues);
        }
        if (this.newIssues != null) {
            document.put("newIssues", this.newIssues);
        }
        if (this.to != null) {
            document.put("to", this.to);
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
                .step(this.step)
                .points(this.points)
                .issues(this.issues)
                .newIssues(this.newIssues)
                .to(this.to);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisAcceptStep[step, points, issues, newIssues, to]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String step;
        private @Nullable Long points;
        private @Nullable Long issues;
        private @Nullable Long newIssues;
        private @Nullable String to;

        private Builder() {}

        /**
         * Sets step.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder step(final String value) {
            this.step = value;
            return this;
        }

        /**
         * Sets points.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder points(final @Nullable Long value) {
            this.points = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issues(final @Nullable Long value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets newIssues.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder newIssues(final @Nullable Long value) {
            this.newIssues = value;
            return this;
        }

        /**
         * Sets to.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder to(final @Nullable String value) {
            this.to = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisAcceptStep build() {
            return new AnalysisAcceptStep(
                    Objects.requireNonNull(this.step, "step"),
                    this.points,
                    this.issues,
                    this.newIssues,
                    this.to);
        }
    }
}
