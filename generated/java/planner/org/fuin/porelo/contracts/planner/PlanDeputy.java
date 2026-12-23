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
 * What a plan's deputy did; both lists are empty before its first start.
 *
 * @param ran Each time it ran, in their order.
 * @param acts Each answer and each report, in their order; a report of a task with several issues
 *     is one act for each.
 */
public record PlanDeputy(List<PlanDeputyRun> ran, List<PlanDeputyAct> acts) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDeputy> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<PlanDeputyRun> ran =
                                members_.required("ran", Shapes.list(PlanDeputyRun.SHAPE));
                        final List<PlanDeputyAct> acts =
                                members_.required("acts", Shapes.list(PlanDeputyAct.SHAPE));
                        if (!members_.sound() || ran == null || acts == null) {
                            return null;
                        }
                        return new PlanDeputy(ran, acts);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDeputy {
        ran = List.copyOf(ran);
        acts = List.copyOf(acts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDeputy> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("ran", Shapes.each(this.ran, each1 -> each1.toDocument()));
        document.put("acts", Shapes.each(this.acts, each1 -> each1.toDocument()));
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
        return new Builder().ran(this.ran).acts(this.acts);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDeputy[ran, acts]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<PlanDeputyRun> ran;
        private @Nullable List<PlanDeputyAct> acts;

        private Builder() {}

        /**
         * Sets ran.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ran(final List<PlanDeputyRun> value) {
            this.ran = value;
            return this;
        }

        /**
         * Sets acts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder acts(final List<PlanDeputyAct> value) {
            this.acts = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDeputy build() {
            return new PlanDeputy(
                    Objects.requireNonNull(this.ran, "ran"),
                    Objects.requireNonNull(this.acts, "acts"));
        }
    }
}
