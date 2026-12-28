package org.fuin.porelo.contracts.daemon.gate;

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
 * The answer of ReviewOpen.
 *
 * @param pullRequest The address of the pull request the answer is about, as Place.pullRequest
 *     takes it: asked again by it, a pull request no longer open from the task's branch still
 *     answers MERGED or CLOSED. Absent at a gate push.
 * @param head The commit reviewed at the place: at the gate the push's waiting head, on a pull
 *     request its head, for a MERGED one the head that merged. Absent when nothing stands there any
 *     more.
 * @param decision At the gate: OPEN while the push waits, RETURNED after a Reject that carried open
 *     threads, REJECTED after one that carried none, APPROVED when Approve forwarded it, LANDED
 *     when Landed found it merged elsewhere. On a pull request: OPEN, APPROVED (an approving review
 *     stands), MERGED, CLOSED (unmerged).
 * @param rejectedBy The task that rejected the push, by its name: set exactly when decision is
 *     RETURNED or REJECTED and a task holding the right reject made it, with decisionSince the time
 *     it did. Absent when the owner account rejected, and for every other decision. The event log's
 *     rejected entry names the same task in its detail.
 * @param mergedCommit The forwarded commit at the gate, the merge commit on a pull request; absent
 *     until one exists.
 * @param mergedHead The branch that commit went onto, at both places, such as "main"; absent with
 *     mergedCommit.
 * @param decisionSince When the current decision began: at the gate when the push started waiting
 *     or when its Reject, Approve or Landed was recorded; on a pull request when it was merged or
 *     closed, and absent while it is OPEN or APPROVED, since the forge does not say when its head
 *     was pushed. Absent also when complete is false for a missing time.
 * @param points Open threads whose last item is not the asking task's: at a gate push not written
 *     by that task, on a pull request not by the forge instance's account. Resolved threads and
 *     held items are none.
 * @param findings Findings no one answered, counted apart from points.
 * @param held Review items held back from the run at this place, the released ones that did not
 *     arrive included.
 * @param complete False when part of the answer could not be read; reason then says which part.
 * @param reason Why complete is false; absent when complete. TimeMissing: a forge answered no time
 *     for an item. JournalUnreadable: the review journal could not be read, so findings is 0. On a
 *     pull request also RateLimited (the forge asked to wait before every page was read),
 *     PagePartial (a page was cut short) and PageRefused (a page broke the review profile and was
 *     not read).
 * @param version A digest of this answer; equal versions are equal answers.
 */
public record ReviewOpenAnswer(
        @Nullable String pullRequest,
        @Nullable String head,
        String decision,
        @Nullable String rejectedBy,
        @Nullable String mergedCommit,
        @Nullable String mergedHead,
        @Nullable String decisionSince,
        List<OpenPoint> points,
        long findings,
        long held,
        boolean complete,
        @Nullable String reason,
        String version)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewOpenAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String pullRequest = members_.optional("pullRequest", Shapes.TEXT);
                        final String head = members_.optional("head", Shapes.TEXT);
                        final String decision = members_.required("decision", Shapes.TEXT);
                        final String rejectedBy = members_.optional("rejectedBy", Shapes.TEXT);
                        final String mergedCommit = members_.optional("mergedCommit", Shapes.TEXT);
                        final String mergedHead = members_.optional("mergedHead", Shapes.TEXT);
                        final String decisionSince =
                                members_.optional("decisionSince", Shapes.TEXT);
                        final List<OpenPoint> points =
                                members_.required("points", Shapes.list(OpenPoint.SHAPE));
                        final Long findings = members_.required("findings", Shapes.WHOLE);
                        final Long held = members_.required("held", Shapes.WHOLE);
                        final Boolean complete = members_.required("complete", Shapes.TRUTH);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final String version = members_.required("version", Shapes.TEXT);
                        if (!members_.sound()
                                || decision == null
                                || points == null
                                || findings == null
                                || held == null
                                || complete == null
                                || version == null) {
                            return null;
                        }
                        return new ReviewOpenAnswer(
                                pullRequest,
                                head,
                                decision,
                                rejectedBy,
                                mergedCommit,
                                mergedHead,
                                decisionSince,
                                points,
                                findings,
                                held,
                                complete,
                                reason,
                                version);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewOpenAnswer {
        Objects.requireNonNull(decision, "decision");
        points = List.copyOf(points);
        Objects.requireNonNull(version, "version");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewOpenAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.pullRequest != null) {
            document.put("pullRequest", this.pullRequest);
        }
        if (this.head != null) {
            document.put("head", this.head);
        }
        document.put("decision", this.decision);
        if (this.rejectedBy != null) {
            document.put("rejectedBy", this.rejectedBy);
        }
        if (this.mergedCommit != null) {
            document.put("mergedCommit", this.mergedCommit);
        }
        if (this.mergedHead != null) {
            document.put("mergedHead", this.mergedHead);
        }
        if (this.decisionSince != null) {
            document.put("decisionSince", this.decisionSince);
        }
        document.put("points", Shapes.each(this.points, each1 -> each1.toDocument()));
        document.put("findings", this.findings);
        document.put("held", this.held);
        document.put("complete", this.complete);
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        document.put("version", this.version);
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
                .pullRequest(this.pullRequest)
                .head(this.head)
                .decision(this.decision)
                .rejectedBy(this.rejectedBy)
                .mergedCommit(this.mergedCommit)
                .mergedHead(this.mergedHead)
                .decisionSince(this.decisionSince)
                .points(this.points)
                .findings(this.findings)
                .held(this.held)
                .complete(this.complete)
                .reason(this.reason)
                .version(this.version);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewOpenAnswer[pullRequest, head, decision, rejectedBy, mergedCommit, mergedHead,"
                   + " decisionSince, points, findings, held, complete, reason, version]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String pullRequest;
        private @Nullable String head;
        private @Nullable String decision;
        private @Nullable String rejectedBy;
        private @Nullable String mergedCommit;
        private @Nullable String mergedHead;
        private @Nullable String decisionSince;
        private @Nullable List<OpenPoint> points;
        private @Nullable Long findings;
        private @Nullable Long held;
        private @Nullable Boolean complete;
        private @Nullable String reason;
        private @Nullable String version;

        private Builder() {}

        /**
         * Sets pullRequest.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder pullRequest(final @Nullable String value) {
            this.pullRequest = value;
            return this;
        }

        /**
         * Sets head.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder head(final @Nullable String value) {
            this.head = value;
            return this;
        }

        /**
         * Sets decision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder decision(final String value) {
            this.decision = value;
            return this;
        }

        /**
         * Sets rejectedBy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rejectedBy(final @Nullable String value) {
            this.rejectedBy = value;
            return this;
        }

        /**
         * Sets mergedCommit.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder mergedCommit(final @Nullable String value) {
            this.mergedCommit = value;
            return this;
        }

        /**
         * Sets mergedHead.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder mergedHead(final @Nullable String value) {
            this.mergedHead = value;
            return this;
        }

        /**
         * Sets decisionSince.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder decisionSince(final @Nullable String value) {
            this.decisionSince = value;
            return this;
        }

        /**
         * Sets points.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder points(final List<OpenPoint> value) {
            this.points = value;
            return this;
        }

        /**
         * Sets findings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder findings(final long value) {
            this.findings = value;
            return this;
        }

        /**
         * Sets held.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder held(final long value) {
            this.held = value;
            return this;
        }

        /**
         * Sets complete.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder complete(final boolean value) {
            this.complete = value;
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
         * Sets version.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder version(final String value) {
            this.version = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReviewOpenAnswer build() {
            return new ReviewOpenAnswer(
                    this.pullRequest,
                    this.head,
                    Objects.requireNonNull(this.decision, "decision"),
                    this.rejectedBy,
                    this.mergedCommit,
                    this.mergedHead,
                    this.decisionSince,
                    Objects.requireNonNull(this.points, "points"),
                    Objects.requireNonNull(this.findings, "findings"),
                    Objects.requireNonNull(this.held, "held"),
                    Objects.requireNonNull(this.complete, "complete"),
                    this.reason,
                    Objects.requireNonNull(this.version, "version"));
        }
    }
}
