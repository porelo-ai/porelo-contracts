package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of SyncUpstream.
 *
 * @param outcome MEASURED, NO_SUCH_PROJECT, NO_MIRROR, UNREADABLE or FAILED. NO_SUCH_PROJECT also
 *     answers a repository the project does not have; 'detail' says which. NO_MIRROR is ordinary: a
 *     project that has never used the gate has nothing to measure against.
 * @param behind Commits the upstream has that this repository's mirror does not. MEANINGLESS unless
 *     'measured'.
 * @param measured Whether the number above means anything. False for a repository with no upstream,
 *     and for one this machine could not reach.
 * @param reason What the measurement itself reported: MEASURED, NEVER_CHECKED, NO_UPSTREAM, OFFLINE
 *     or FAILED.
 * @param detail The member detail.
 */
public record SyncUpstreamAnswer(
        String outcome, long behind, boolean measured, String reason, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SyncUpstreamAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final Long behind = members_.required("behind", Shapes.WHOLE);
                        final Boolean measured = members_.required("measured", Shapes.TRUTH);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || behind == null
                                || measured == null
                                || reason == null
                                || detail == null) {
                            return null;
                        }
                        return new SyncUpstreamAnswer(outcome, behind, measured, reason, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public SyncUpstreamAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SyncUpstreamAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("behind", this.behind);
        document.put("measured", this.measured);
        document.put("reason", this.reason);
        document.put("detail", this.detail);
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
                .outcome(this.outcome)
                .behind(this.behind)
                .measured(this.measured)
                .reason(this.reason)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SyncUpstreamAnswer[outcome, behind, measured, reason, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable Long behind;
        private @Nullable Boolean measured;
        private @Nullable String reason;
        private @Nullable String detail;

        private Builder() {}

        /**
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets behind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder behind(final long value) {
            this.behind = value;
            return this;
        }

        /**
         * Sets measured.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder measured(final boolean value) {
            this.measured = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SyncUpstreamAnswer build() {
            return new SyncUpstreamAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.behind, "behind"),
                    Objects.requireNonNull(this.measured, "measured"),
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
