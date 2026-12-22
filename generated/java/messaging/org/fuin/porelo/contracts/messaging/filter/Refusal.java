package org.fuin.porelo.contracts.messaging.filter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The refusal of a file that could not be judged, since it is no message.
 *
 * @param decision "rejected".
 * @param rejectionKind "unprocessable".
 * @param ruleId The member ruleId.
 * @param reason Why, in English.
 * @param sourceFileName The member sourceFileName.
 * @param sourceSha256 The file's SHA-256, in lower-case hexadecimal digits.
 * @param sourceSizeBytes The member sourceSizeBytes.
 * @param recoveredMessageId The message's id, only where one could be found in the file.
 * @param checkedAt When it was read, an instant in UTC.
 * @param tool The program that judged.
 * @param detectors The member detectors.
 */
public record Refusal(
        @Nullable String decision,
        String rejectionKind,
        @Nullable String ruleId,
        @Nullable String reason,
        @Nullable String sourceFileName,
        @Nullable String sourceSha256,
        @Nullable Long sourceSizeBytes,
        @Nullable String recoveredMessageId,
        @Nullable String checkedAt,
        @Nullable Tool tool,
        @Nullable List<String> detectors)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Refusal> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String decision = members_.optional("decision", Shapes.TEXT);
                        final String rejectionKind =
                                members_.required("rejectionKind", Shapes.TEXT);
                        final String ruleId = members_.optional("ruleId", Shapes.TEXT);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final String sourceFileName =
                                members_.optional("sourceFileName", Shapes.TEXT);
                        final String sourceSha256 = members_.optional("sourceSha256", Shapes.TEXT);
                        final Long sourceSizeBytes =
                                members_.optional("sourceSizeBytes", Shapes.WHOLE);
                        final String recoveredMessageId =
                                members_.optional("recoveredMessageId", Shapes.TEXT);
                        final String checkedAt = members_.optional("checkedAt", Shapes.TEXT);
                        final Tool tool = members_.optional("tool", Tool.SHAPE);
                        final List<String> detectors =
                                members_.optional("detectors", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || rejectionKind == null) {
                            return null;
                        }
                        return new Refusal(
                                decision,
                                rejectionKind,
                                ruleId,
                                reason,
                                sourceFileName,
                                sourceSha256,
                                sourceSizeBytes,
                                recoveredMessageId,
                                checkedAt,
                                tool,
                                detectors);
                    });

    /** Refuses a missing member and copies the lists. */
    public Refusal {
        Objects.requireNonNull(rejectionKind, "rejectionKind");
        detectors = detectors == null ? null : List.copyOf(detectors);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Refusal> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.decision != null) {
            document.put("decision", this.decision);
        }
        document.put("rejectionKind", this.rejectionKind);
        if (this.ruleId != null) {
            document.put("ruleId", this.ruleId);
        }
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.sourceFileName != null) {
            document.put("sourceFileName", this.sourceFileName);
        }
        if (this.sourceSha256 != null) {
            document.put("sourceSha256", this.sourceSha256);
        }
        if (this.sourceSizeBytes != null) {
            document.put("sourceSizeBytes", this.sourceSizeBytes);
        }
        if (this.recoveredMessageId != null) {
            document.put("recoveredMessageId", this.recoveredMessageId);
        }
        if (this.checkedAt != null) {
            document.put("checkedAt", this.checkedAt);
        }
        if (this.tool != null) {
            document.put("tool", this.tool.toDocument());
        }
        if (this.detectors != null) {
            document.put("detectors", this.detectors);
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
                .decision(this.decision)
                .rejectionKind(this.rejectionKind)
                .ruleId(this.ruleId)
                .reason(this.reason)
                .sourceFileName(this.sourceFileName)
                .sourceSha256(this.sourceSha256)
                .sourceSizeBytes(this.sourceSizeBytes)
                .recoveredMessageId(this.recoveredMessageId)
                .checkedAt(this.checkedAt)
                .tool(this.tool)
                .detectors(this.detectors);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Refusal[decision, rejectionKind, ruleId, reason, sourceFileName, sourceSha256,"
                   + " sourceSizeBytes, recoveredMessageId, checkedAt, tool, detectors]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String decision;
        private @Nullable String rejectionKind;
        private @Nullable String ruleId;
        private @Nullable String reason;
        private @Nullable String sourceFileName;
        private @Nullable String sourceSha256;
        private @Nullable Long sourceSizeBytes;
        private @Nullable String recoveredMessageId;
        private @Nullable String checkedAt;
        private @Nullable Tool tool;
        private @Nullable List<String> detectors;

        private Builder() {}

        /**
         * Sets decision.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder decision(final @Nullable String value) {
            this.decision = value;
            return this;
        }

        /**
         * Sets rejectionKind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder rejectionKind(final String value) {
            this.rejectionKind = value;
            return this;
        }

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
         * Sets sourceFileName.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sourceFileName(final @Nullable String value) {
            this.sourceFileName = value;
            return this;
        }

        /**
         * Sets sourceSha256.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sourceSha256(final @Nullable String value) {
            this.sourceSha256 = value;
            return this;
        }

        /**
         * Sets sourceSizeBytes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sourceSizeBytes(final @Nullable Long value) {
            this.sourceSizeBytes = value;
            return this;
        }

        /**
         * Sets recoveredMessageId.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder recoveredMessageId(final @Nullable String value) {
            this.recoveredMessageId = value;
            return this;
        }

        /**
         * Sets checkedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder checkedAt(final @Nullable String value) {
            this.checkedAt = value;
            return this;
        }

        /**
         * Sets tool.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tool(final @Nullable Tool value) {
            this.tool = value;
            return this;
        }

        /**
         * Sets detectors.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder detectors(final @Nullable List<String> value) {
            this.detectors = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Refusal build() {
            return new Refusal(
                    this.decision,
                    Objects.requireNonNull(this.rejectionKind, "rejectionKind"),
                    this.ruleId,
                    this.reason,
                    this.sourceFileName,
                    this.sourceSha256,
                    this.sourceSizeBytes,
                    this.recoveredMessageId,
                    this.checkedAt,
                    this.tool,
                    this.detectors);
        }
    }
}
