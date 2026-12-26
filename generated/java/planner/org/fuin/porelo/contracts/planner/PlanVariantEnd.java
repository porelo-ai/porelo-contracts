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
 * The ends a variant gave one story, or one issue of no story; exactly one of `story` and `issue`
 * is present, as in PlanStory.
 *
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param endByEstimates The end its estimates gave.
 * @param endWithEveryIssueAtP80 The end with every issue at its 80th percentile; absent where that
 *     was not measured.
 */
public record PlanVariantEnd(
        @Nullable String story,
        @Nullable String issue,
        String endByEstimates,
        @Nullable String endWithEveryIssueAtP80)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanVariantEnd> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String story = members_.optional("story", Shapes.TEXT);
                        final String issue = members_.optional("issue", Shapes.TEXT);
                        final String endByEstimates =
                                members_.required("endByEstimates", Shapes.TEXT);
                        final String endWithEveryIssueAtP80 =
                                members_.optional("endWithEveryIssueAtP80", Shapes.TEXT);
                        if (!members_.sound() || endByEstimates == null) {
                            return null;
                        }
                        return new PlanVariantEnd(
                                story, issue, endByEstimates, endWithEveryIssueAtP80);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanVariantEnd {
        Objects.requireNonNull(endByEstimates, "endByEstimates");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanVariantEnd> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.issue != null) {
            document.put("issue", this.issue);
        }
        document.put("endByEstimates", this.endByEstimates);
        if (this.endWithEveryIssueAtP80 != null) {
            document.put("endWithEveryIssueAtP80", this.endWithEveryIssueAtP80);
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
                .story(this.story)
                .issue(this.issue)
                .endByEstimates(this.endByEstimates)
                .endWithEveryIssueAtP80(this.endWithEveryIssueAtP80);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanVariantEnd[story, issue, endByEstimates, endWithEveryIssueAtP80]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String story;
        private @Nullable String issue;
        private @Nullable String endByEstimates;
        private @Nullable String endWithEveryIssueAtP80;

        private Builder() {}

        /**
         * Sets story.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder story(final @Nullable String value) {
            this.story = value;
            return this;
        }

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
         * Sets endByEstimates.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder endByEstimates(final String value) {
            this.endByEstimates = value;
            return this;
        }

        /**
         * Sets endWithEveryIssueAtP80.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endWithEveryIssueAtP80(final @Nullable String value) {
            this.endWithEveryIssueAtP80 = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanVariantEnd build() {
            return new PlanVariantEnd(
                    this.story,
                    this.issue,
                    Objects.requireNonNull(this.endByEstimates, "endByEstimates"),
                    this.endWithEveryIssueAtP80);
        }
    }
}
