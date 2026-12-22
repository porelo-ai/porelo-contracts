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
 * How work is done in the project's working states.
 *
 * @param rules The sound work rules, in the order of the project's file.
 * @param faults What was found wrong reading the work rules, in the planner's words; a rule at
 *     fault is left out of `rules`, and the board is shown and changed without it.
 */
public record WorkRules(List<WorkRule> rules, List<String> faults) implements WireRecord {

    /** How it is read. */
    public static final Shape<WorkRules> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<WorkRule> rules =
                                members_.required("rules", Shapes.list(WorkRule.SHAPE));
                        final List<String> faults =
                                members_.required("faults", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || rules == null || faults == null) {
                            return null;
                        }
                        return new WorkRules(rules, faults);
                    });

    /** Refuses a missing member and copies the lists. */
    public WorkRules {
        rules = List.copyOf(rules);
        faults = List.copyOf(faults);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WorkRules> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("rules", Shapes.each(this.rules, each1 -> each1.toDocument()));
        document.put("faults", this.faults);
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
        return new Builder().rules(this.rules).faults(this.faults);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WorkRules[rules, faults]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<WorkRule> rules;
        private @Nullable List<String> faults;

        private Builder() {}

        /**
         * Sets rules.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder rules(final List<WorkRule> value) {
            this.rules = value;
            return this;
        }

        /**
         * Sets faults.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder faults(final List<String> value) {
            this.faults = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WorkRules build() {
            return new WorkRules(
                    Objects.requireNonNull(this.rules, "rules"),
                    Objects.requireNonNull(this.faults, "faults"));
        }
    }
}
