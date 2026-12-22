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
 * The decision on one message. A filter always writes decision, mode, wouldReject, checkedAt, tool,
 * detectors and findings.
 *
 * @param decision "approved" or "rejected".
 * @param mode "blocking" or "reporting".
 * @param wouldReject Whether blocking would have refused the message; absent means false.
 * @param decidingRule The rule that decided, when one did.
 * @param messageId The message's id, when it was accepted and has a usable one.
 * @param rejectedMessageId The message's id, when it was refused and has a usable one.
 * @param checkedAt When it was judged, an instant in UTC.
 * @param tool The program that judged.
 * @param detectors The detectors that ran; may be empty.
 * @param findings Everything found; may be empty.
 */
public record Verdict(
        @Nullable String decision,
        @Nullable String mode,
        @Nullable Boolean wouldReject,
        @Nullable String decidingRule,
        @Nullable String messageId,
        @Nullable String rejectedMessageId,
        @Nullable String checkedAt,
        @Nullable Tool tool,
        @Nullable List<String> detectors,
        @Nullable List<Finding> findings)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Verdict> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String decision = members_.optional("decision", Shapes.TEXT);
                        final String mode = members_.optional("mode", Shapes.TEXT);
                        final Boolean wouldReject = members_.optional("wouldReject", Shapes.TRUTH);
                        final String decidingRule = members_.optional("decidingRule", Shapes.TEXT);
                        final String messageId = members_.optional("messageId", Shapes.TEXT);
                        final String rejectedMessageId =
                                members_.optional("rejectedMessageId", Shapes.TEXT);
                        final String checkedAt = members_.optional("checkedAt", Shapes.TEXT);
                        final Tool tool = members_.optional("tool", Tool.SHAPE);
                        final List<String> detectors =
                                members_.optional("detectors", Shapes.list(Shapes.TEXT));
                        final List<Finding> findings =
                                members_.optional("findings", Shapes.list(Finding.SHAPE));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new Verdict(
                                decision,
                                mode,
                                wouldReject,
                                decidingRule,
                                messageId,
                                rejectedMessageId,
                                checkedAt,
                                tool,
                                detectors,
                                findings);
                    });

    /** Refuses a missing member and copies the lists. */
    public Verdict {
        detectors = detectors == null ? null : List.copyOf(detectors);
        findings = findings == null ? null : List.copyOf(findings);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Verdict> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.decision != null) {
            document.put("decision", this.decision);
        }
        if (this.mode != null) {
            document.put("mode", this.mode);
        }
        if (this.wouldReject != null) {
            document.put("wouldReject", this.wouldReject);
        }
        if (this.decidingRule != null) {
            document.put("decidingRule", this.decidingRule);
        }
        if (this.messageId != null) {
            document.put("messageId", this.messageId);
        }
        if (this.rejectedMessageId != null) {
            document.put("rejectedMessageId", this.rejectedMessageId);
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
        if (this.findings != null) {
            document.put("findings", Shapes.each(this.findings, each1 -> each1.toDocument()));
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
                .mode(this.mode)
                .wouldReject(this.wouldReject)
                .decidingRule(this.decidingRule)
                .messageId(this.messageId)
                .rejectedMessageId(this.rejectedMessageId)
                .checkedAt(this.checkedAt)
                .tool(this.tool)
                .detectors(this.detectors)
                .findings(this.findings);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Verdict[decision, mode, wouldReject, decidingRule, messageId, rejectedMessageId,"
                   + " checkedAt, tool, detectors, findings]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String decision;
        private @Nullable String mode;
        private @Nullable Boolean wouldReject;
        private @Nullable String decidingRule;
        private @Nullable String messageId;
        private @Nullable String rejectedMessageId;
        private @Nullable String checkedAt;
        private @Nullable Tool tool;
        private @Nullable List<String> detectors;
        private @Nullable List<Finding> findings;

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
         * Sets mode.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder mode(final @Nullable String value) {
            this.mode = value;
            return this;
        }

        /**
         * Sets wouldReject.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder wouldReject(final @Nullable Boolean value) {
            this.wouldReject = value;
            return this;
        }

        /**
         * Sets decidingRule.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder decidingRule(final @Nullable String value) {
            this.decidingRule = value;
            return this;
        }

        /**
         * Sets messageId.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder messageId(final @Nullable String value) {
            this.messageId = value;
            return this;
        }

        /**
         * Sets rejectedMessageId.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rejectedMessageId(final @Nullable String value) {
            this.rejectedMessageId = value;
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
         * Sets findings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder findings(final @Nullable List<Finding> value) {
            this.findings = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Verdict build() {
            return new Verdict(
                    this.decision,
                    this.mode,
                    this.wouldReject,
                    this.decidingRule,
                    this.messageId,
                    this.rejectedMessageId,
                    this.checkedAt,
                    this.tool,
                    this.detectors,
                    this.findings);
        }
    }
}
