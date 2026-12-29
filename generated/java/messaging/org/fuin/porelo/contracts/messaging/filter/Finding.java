package org.fuin.porelo.contracts.messaging.filter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One thing a rule found. A filter always writes every member but location, redactedExcerpt,
 * summary and relatedMessageIds.
 *
 * @param ruleId The rule, as "ENVELOPE/RAW_PART_NOT_ALLOWED".
 * @param stage Where in the check it was found, in upper case, as "ENVELOPE" or "FRAME".
 * @param severity "INFO", "SUSPICIOUS" or "BLOCKING".
 * @param category The member category.
 * @param location The place in the message, when there is one.
 * @param partIndex The part's index, -1 for none.
 * @param start Where the match starts in the text, -1 for none.
 * @param end Where the match ends in the text, -1 for none.
 * @param redactedExcerpt What was matched, masked: never in clear text. Given when text was
 *     matched.
 * @param summary What it means for a person, in one short sentence in English, as "It looks like
 *     encoded data, which could hide a secret." On one line, without markup, and never with a part
 *     of the message, not even masked. Findings of the same kind have the same sentence, so a
 *     reader can show it once. Given when the message was refused or wouldReject is true: for each
 *     finding of severity SUSPICIOUS or BLOCKING, and for those of severity INFO only where there
 *     are no others. Absent otherwise. Where such a message has none at all, a reader says that the
 *     filter gave no short reason.
 * @param reason Why, in English.
 * @param detector The member detector.
 * @param relatedMessageIds The messages it was found across, given only when there are any.
 */
public record Finding(
        @Nullable String ruleId,
        @Nullable String stage,
        @Nullable String severity,
        @Nullable String category,
        @Nullable String location,
        @Nullable Long partIndex,
        @Nullable Long start,
        @Nullable Long end,
        @Nullable String redactedExcerpt,
        @Nullable String summary,
        @Nullable String reason,
        @Nullable String detector,
        @Nullable List<String> relatedMessageIds)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Finding> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String ruleId = members_.optional("ruleId", Shapes.TEXT);
                        final String stage = members_.optional("stage", Shapes.TEXT);
                        final String severity = members_.optional("severity", Shapes.TEXT);
                        final String category = members_.optional("category", Shapes.TEXT);
                        final String location = members_.optional("location", Shapes.TEXT);
                        final Long partIndex = members_.optional("partIndex", Shapes.WHOLE);
                        final Long start = members_.optional("start", Shapes.WHOLE);
                        final Long end = members_.optional("end", Shapes.WHOLE);
                        final String redactedExcerpt =
                                members_.optional("redactedExcerpt", Shapes.TEXT);
                        final String summary = members_.optional("summary", Shapes.TEXT);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final String detector = members_.optional("detector", Shapes.TEXT);
                        final List<String> relatedMessageIds =
                                members_.optional("relatedMessageIds", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new Finding(
                                ruleId,
                                stage,
                                severity,
                                category,
                                location,
                                partIndex,
                                start,
                                end,
                                redactedExcerpt,
                                summary,
                                reason,
                                detector,
                                relatedMessageIds);
                    });

    /** Refuses a missing member and copies the lists. */
    public Finding {
        relatedMessageIds = relatedMessageIds == null ? null : List.copyOf(relatedMessageIds);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Finding> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.ruleId != null) {
            document.put("ruleId", this.ruleId);
        }
        if (this.stage != null) {
            document.put("stage", this.stage);
        }
        if (this.severity != null) {
            document.put("severity", this.severity);
        }
        if (this.category != null) {
            document.put("category", this.category);
        }
        if (this.location != null) {
            document.put("location", this.location);
        }
        if (this.partIndex != null) {
            document.put("partIndex", this.partIndex);
        }
        if (this.start != null) {
            document.put("start", this.start);
        }
        if (this.end != null) {
            document.put("end", this.end);
        }
        if (this.redactedExcerpt != null) {
            document.put("redactedExcerpt", this.redactedExcerpt);
        }
        if (this.summary != null) {
            document.put("summary", this.summary);
        }
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.detector != null) {
            document.put("detector", this.detector);
        }
        if (this.relatedMessageIds != null) {
            document.put("relatedMessageIds", this.relatedMessageIds);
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
                .ruleId(this.ruleId)
                .stage(this.stage)
                .severity(this.severity)
                .category(this.category)
                .location(this.location)
                .partIndex(this.partIndex)
                .start(this.start)
                .end(this.end)
                .redactedExcerpt(this.redactedExcerpt)
                .summary(this.summary)
                .reason(this.reason)
                .detector(this.detector)
                .relatedMessageIds(this.relatedMessageIds);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Finding[ruleId, stage, severity, category, location, partIndex, start, end,"
                   + " redactedExcerpt, summary, reason, detector, relatedMessageIds]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String ruleId;
        private @Nullable String stage;
        private @Nullable String severity;
        private @Nullable String category;
        private @Nullable String location;
        private @Nullable Long partIndex;
        private @Nullable Long start;
        private @Nullable Long end;
        private @Nullable String redactedExcerpt;
        private @Nullable String summary;
        private @Nullable String reason;
        private @Nullable String detector;
        private @Nullable List<String> relatedMessageIds;

        private Builder() {}

        /**
         * Sets ruleId.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ruleId(final @Nullable String value) {
            this.ruleId = value;
            return this;
        }

        /**
         * Sets stage.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder stage(final @Nullable String value) {
            this.stage = value;
            return this;
        }

        /**
         * Sets severity.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder severity(final @Nullable String value) {
            this.severity = value;
            return this;
        }

        /**
         * Sets category.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder category(final @Nullable String value) {
            this.category = value;
            return this;
        }

        /**
         * Sets location.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder location(final @Nullable String value) {
            this.location = value;
            return this;
        }

        /**
         * Sets partIndex.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder partIndex(final @Nullable Long value) {
            this.partIndex = value;
            return this;
        }

        /**
         * Sets start.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder start(final @Nullable Long value) {
            this.start = value;
            return this;
        }

        /**
         * Sets end.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder end(final @Nullable Long value) {
            this.end = value;
            return this;
        }

        /**
         * Sets redactedExcerpt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder redactedExcerpt(final @Nullable String value) {
            this.redactedExcerpt = value;
            return this;
        }

        /**
         * Sets summary.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder summary(final @Nullable String value) {
            this.summary = value;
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
         * Sets detector.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder detector(final @Nullable String value) {
            this.detector = value;
            return this;
        }

        /**
         * Sets relatedMessageIds.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder relatedMessageIds(final @Nullable List<String> value) {
            this.relatedMessageIds = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Finding build() {
            return new Finding(
                    this.ruleId,
                    this.stage,
                    this.severity,
                    this.category,
                    this.location,
                    this.partIndex,
                    this.start,
                    this.end,
                    this.redactedExcerpt,
                    this.summary,
                    this.reason,
                    this.detector,
                    this.relatedMessageIds);
        }
    }
}
