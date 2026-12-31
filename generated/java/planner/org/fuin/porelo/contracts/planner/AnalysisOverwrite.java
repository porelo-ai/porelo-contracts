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
 * One part of an issue that changed on the board since the analysis began, and that accepting it
 * would write over.
 *
 * @param key Its key, which an acceptance names. It stands for the issue, the part, and both values
 *     as they read, for a section its whole text: where one of them changes, the key is another, so
 *     a yes never counts for a change the person was not shown.
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param part Which part: the section Plan, Acceptance or To be checked, the size or the estimate.
 * @param now The value on the board now, for SIZE its word and for ESTIMATE its minutes in digits;
 *     absent where the issue has none. For a section always absent: its text stands in the issue.
 * @param writes The value the analysis writes, in the same form; for a section always absent: its
 *     text stands in the analysis's point.
 */
public record AnalysisOverwrite(
        String key, String issue, String part, @Nullable String now, @Nullable String writes)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisOverwrite> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String part = members_.required("part", Shapes.TEXT);
                        final String now = members_.optional("now", Shapes.TEXT);
                        final String writes = members_.optional("writes", Shapes.TEXT);
                        if (!members_.sound() || key == null || issue == null || part == null) {
                            return null;
                        }
                        return new AnalysisOverwrite(key, issue, part, now, writes);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisOverwrite {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(part, "part");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisOverwrite> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        document.put("issue", this.issue);
        document.put("part", this.part);
        if (this.now != null) {
            document.put("now", this.now);
        }
        if (this.writes != null) {
            document.put("writes", this.writes);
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
                .key(this.key)
                .issue(this.issue)
                .part(this.part)
                .now(this.now)
                .writes(this.writes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisOverwrite[key, issue, part, now, writes]";
    }

    /** The words {@code part} has today; a reader passes over one it does not know. */
    public static final class PartWords {
        /** PLAN. */
        public static final String PLAN = "PLAN";

        /** ACCEPTANCE. */
        public static final String ACCEPTANCE = "ACCEPTANCE";

        /** TO_BE_CHECKED. */
        public static final String TO_BE_CHECKED = "TO_BE_CHECKED";

        /** SIZE. */
        public static final String SIZE = "SIZE";

        /** ESTIMATE. */
        public static final String ESTIMATE = "ESTIMATE";

        private PartWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable String issue;
        private @Nullable String part;
        private @Nullable String now;
        private @Nullable String writes;

        private Builder() {}

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
            return this;
        }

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
         * Sets part.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder part(final String value) {
            this.part = value;
            return this;
        }

        /**
         * Sets now.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder now(final @Nullable String value) {
            this.now = value;
            return this;
        }

        /**
         * Sets writes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder writes(final @Nullable String value) {
            this.writes = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisOverwrite build() {
            return new AnalysisOverwrite(
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.part, "part"),
                    this.now,
                    this.writes);
        }
    }
}
