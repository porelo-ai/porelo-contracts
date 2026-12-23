package org.fuin.porelo.contracts.planner;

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
 * One issue of the board, judged as a draft that holds it alone would be. It is judged with the
 * first story of the board that lists it; a sub-issue no story lists, with the first that lists the
 * issue it is directly a part of; else with none.
 *
 * @param issue The issue's id.
 * @param estimate The issue's estimate in minutes, which need not be whole; absent where it has
 *     none.
 * @param built Whether it stands in review or later, or is closed.
 * @param ready Whether a draft could release it together with the blockers its `reasons` name: true
 *     only where nothing else stands against it and for each blocker a DEPENDENCY_OUTSIDE names,
 *     the blocker or the issue it is a part of is itself ready, followed through that one's own
 *     blockers. A missing field Plan is left out of account; `planField` says it.
 * @param reasons What stands against it, in the order of the kinds; empty when nothing does.
 */
public record PlanCandidate(
        String issue,
        @Nullable Double estimate,
        boolean built,
        boolean ready,
        List<PlanCandidateReason> reasons)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanCandidate> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final Double estimate = members_.optional("estimate", Shapes.NUMBER);
                        final Boolean built = members_.required("built", Shapes.TRUTH);
                        final Boolean ready = members_.required("ready", Shapes.TRUTH);
                        final List<PlanCandidateReason> reasons =
                                members_.required(
                                        "reasons", Shapes.list(PlanCandidateReason.SHAPE));
                        if (!members_.sound()
                                || issue == null
                                || built == null
                                || ready == null
                                || reasons == null) {
                            return null;
                        }
                        return new PlanCandidate(issue, estimate, built, ready, reasons);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanCandidate {
        Objects.requireNonNull(issue, "issue");
        reasons = List.copyOf(reasons);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanCandidate> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("issue", this.issue);
        if (this.estimate != null) {
            document.put("estimate", this.estimate);
        }
        document.put("built", this.built);
        document.put("ready", this.ready);
        document.put("reasons", Shapes.each(this.reasons, each1 -> each1.toDocument()));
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
                .built(this.built)
                .ready(this.ready)
                .reasons(this.reasons);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanCandidate[issue, estimate, built, ready, reasons]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable Double estimate;
        private @Nullable Boolean built;
        private @Nullable Boolean ready;
        private @Nullable List<PlanCandidateReason> reasons;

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
        public Builder estimate(final @Nullable Double value) {
            this.estimate = value;
            return this;
        }

        /**
         * Sets built.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder built(final boolean value) {
            this.built = value;
            return this;
        }

        /**
         * Sets ready.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ready(final boolean value) {
            this.ready = value;
            return this;
        }

        /**
         * Sets reasons.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reasons(final List<PlanCandidateReason> value) {
            this.reasons = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanCandidate build() {
            return new PlanCandidate(
                    Objects.requireNonNull(this.issue, "issue"),
                    this.estimate,
                    Objects.requireNonNull(this.built, "built"),
                    Objects.requireNonNull(this.ready, "ready"),
                    Objects.requireNonNull(this.reasons, "reasons"));
        }
    }
}
