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
 * The parameters of Start the planner orders; no other name is allowed.
 *
 * @param ISSUE Every issue the task owns, in the order of the task's issues, each once.
 * @param PHASE The name of the stage's phase the task works, as one value.
 */
public record PlanningStartParameters(List<String> ISSUE, List<String> PHASE)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanningStartParameters> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> ISSUE =
                                members_.required("ISSUE", Shapes.list(Shapes.TEXT));
                        final List<String> PHASE =
                                members_.required("PHASE", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || ISSUE == null || PHASE == null) {
                            return null;
                        }
                        return new PlanningStartParameters(ISSUE, PHASE);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanningStartParameters {
        ISSUE = List.copyOf(ISSUE);
        PHASE = List.copyOf(PHASE);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanningStartParameters> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("ISSUE", this.ISSUE);
        document.put("PHASE", this.PHASE);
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
        return new Builder().ISSUE(this.ISSUE).PHASE(this.PHASE);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanningStartParameters[ISSUE, PHASE]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> ISSUE;
        private @Nullable List<String> PHASE;

        private Builder() {}

        /**
         * Sets ISSUE.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ISSUE(final List<String> value) {
            this.ISSUE = value;
            return this;
        }

        /**
         * Sets PHASE.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder PHASE(final List<String> value) {
            this.PHASE = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanningStartParameters build() {
            return new PlanningStartParameters(
                    Objects.requireNonNull(this.ISSUE, "ISSUE"),
                    Objects.requireNonNull(this.PHASE, "PHASE"));
        }
    }
}
