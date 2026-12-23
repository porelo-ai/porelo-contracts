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
 * What a draft could hold of the board, as planCandidates answers it.
 *
 * @param revision The board's revision the answer was judged on.
 * @param planField Whether the project's board has the text field Plan, which a released plan marks
 *     its issues in. Without it no draft of the project can be released, whatever `ready` says of
 *     an issue; a project kept in a local directory keeps no plans.
 * @param candidates The issues of the board, those of no story among them, in the board's order;
 *     with `text` only those it finds.
 */
public record PlanCandidates(String revision, boolean planField, List<PlanCandidate> candidates)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanCandidates> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final Boolean planField = members_.required("planField", Shapes.TRUTH);
                        final List<PlanCandidate> candidates =
                                members_.required("candidates", Shapes.list(PlanCandidate.SHAPE));
                        if (!members_.sound()
                                || revision == null
                                || planField == null
                                || candidates == null) {
                            return null;
                        }
                        return new PlanCandidates(revision, planField, candidates);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanCandidates {
        Objects.requireNonNull(revision, "revision");
        candidates = List.copyOf(candidates);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanCandidates> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("planField", this.planField);
        document.put("candidates", Shapes.each(this.candidates, each1 -> each1.toDocument()));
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
                .revision(this.revision)
                .planField(this.planField)
                .candidates(this.candidates);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanCandidates[revision, planField, candidates]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable Boolean planField;
        private @Nullable List<PlanCandidate> candidates;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final String value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets planField.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder planField(final boolean value) {
            this.planField = value;
            return this;
        }

        /**
         * Sets candidates.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder candidates(final List<PlanCandidate> value) {
            this.candidates = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanCandidates build() {
            return new PlanCandidates(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.planField, "planField"),
                    Objects.requireNonNull(this.candidates, "candidates"));
        }
    }
}
