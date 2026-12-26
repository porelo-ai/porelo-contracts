package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What became of one new issue: its id where it stands, or the refusal, never both; with neither it
 * is not known yet whether it stands, and the same call sent again tells.
 *
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param refusal A refusal of the board: what it names is an item, a save, a text or the tracker.
 */
public record PlanSplitResult(@Nullable String issue, @Nullable TrackerProblem refusal)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanSplitResult> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.optional("issue", Shapes.TEXT);
                        final TrackerProblem refusal =
                                members_.optional("refusal", TrackerProblem.SHAPE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PlanSplitResult(issue, refusal);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanSplitResult> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.issue != null) {
            document.put("issue", this.issue);
        }
        if (this.refusal != null) {
            document.put("refusal", this.refusal.toDocument());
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
        return new Builder().issue(this.issue).refusal(this.refusal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanSplitResult[issue, refusal]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable TrackerProblem refusal;

        private Builder() {}

        /**
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets refusal.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refusal(final @Nullable TrackerProblem value) {
            this.refusal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanSplitResult build() {
            return new PlanSplitResult(this.issue, this.refusal);
        }
    }
}
