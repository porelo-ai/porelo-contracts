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
 * One thing that stands against an issue: a draft's check, without how it is settled in a draft.
 * NO_PLAN_FIELD, NOT_IN_STORY, ANALYSIS_NOT_ACCEPTED and ANALYSIS_NOT_MADE never come here, since
 * they are said of a draft. NOT_ON_BOARD comes for an id that two issues of the board share: it
 * stands once among the candidates, without an estimate, neither built nor ready.
 *
 * @param kind DEPENDENCY_OUTSIDE comes once for each blocker a draft would be refused for. Picking
 *     the blocker, or the issue it is a part of, settles it, so it leaves the issue ready where one
 *     of the two is itself ready. Where neither is, the issue is not ready, and its
 *     DEPENDENCY_OUTSIDE stays among the reasons.
 * @param names What the reason names besides, as `names` of PlanDraftCheck does for its kind;
 *     absent where that names nothing.
 */
public record PlanCandidateReason(String kind, @Nullable String names) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanCandidateReason> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String names = members_.optional("names", Shapes.TEXT);
                        if (!members_.sound() || kind == null) {
                            return null;
                        }
                        return new PlanCandidateReason(kind, names);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanCandidateReason {
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanCandidateReason> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        if (this.names != null) {
            document.put("names", this.names);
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
        return new Builder().kind(this.kind).names(this.names);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanCandidateReason[kind, names]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String names;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets names.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder names(final @Nullable String value) {
            this.names = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanCandidateReason build() {
            return new PlanCandidateReason(Objects.requireNonNull(this.kind, "kind"), this.names);
        }
    }
}
