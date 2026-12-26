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
 * What a variant was computed with for one issue, in minutes.
 *
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param estimate The issue's estimate; absent where it had none.
 * @param remaining What was left of it; absent where nothing said so.
 * @param source Where the figures came from. TRACKER: the issue's estimate on the tracker.
 */
public record PlanVariantEstimate(
        String issue, @Nullable Long estimate, @Nullable Long remaining, String source)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanVariantEstimate> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final Long estimate = members_.optional("estimate", Shapes.WHOLE);
                        final Long remaining = members_.optional("remaining", Shapes.WHOLE);
                        final String source = members_.required("source", Shapes.TEXT);
                        if (!members_.sound() || issue == null || source == null) {
                            return null;
                        }
                        return new PlanVariantEstimate(issue, estimate, remaining, source);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanVariantEstimate {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(source, "source");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanVariantEstimate> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("issue", this.issue);
        if (this.estimate != null) {
            document.put("estimate", this.estimate);
        }
        if (this.remaining != null) {
            document.put("remaining", this.remaining);
        }
        document.put("source", this.source);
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
                .estimate(this.estimate)
                .remaining(this.remaining)
                .source(this.source);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanVariantEstimate[issue, estimate, remaining, source]";
    }

    /** The words {@code source} has today; a reader passes over one it does not know. */
    public static final class SourceWords {
        /** TRACKER. */
        public static final String TRACKER = "TRACKER";

        private SourceWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable Long estimate;
        private @Nullable Long remaining;
        private @Nullable String source;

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
         * Sets estimate.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder estimate(final @Nullable Long value) {
            this.estimate = value;
            return this;
        }

        /**
         * Sets remaining.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder remaining(final @Nullable Long value) {
            this.remaining = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanVariantEstimate build() {
            return new PlanVariantEstimate(
                    Objects.requireNonNull(this.issue, "issue"),
                    this.estimate,
                    this.remaining,
                    Objects.requireNonNull(this.source, "source"));
        }
    }
}
