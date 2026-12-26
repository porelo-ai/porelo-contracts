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
 * What became of an answer.
 *
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param answer A DeputyAnswer as the planner's answers name it, or one a later planner adds.
 * @param revision The plan's revision that holds it; the same one for the same answer sent again.
 */
public record NeedAnswered(String issue, String answer, long revision) implements WireRecord {

    /** How it is read. */
    public static final Shape<NeedAnswered> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String answer = members_.required("answer", Shapes.TEXT);
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        if (!members_.sound()
                                || issue == null
                                || answer == null
                                || revision == null) {
                            return null;
                        }
                        return new NeedAnswered(issue, answer, revision);
                    });

    /** Refuses a missing member and copies the lists. */
    public NeedAnswered {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(answer, "answer");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NeedAnswered> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("issue", this.issue);
        document.put("answer", this.answer);
        document.put("revision", this.revision);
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
        return new Builder().issue(this.issue).answer(this.answer).revision(this.revision);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NeedAnswered[issue, answer, revision]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable String answer;
        private @Nullable Long revision;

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
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final long value) {
            this.revision = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NeedAnswered build() {
            return new NeedAnswered(
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.answer, "answer"),
                    Objects.requireNonNull(this.revision, "revision"));
        }
    }
}
