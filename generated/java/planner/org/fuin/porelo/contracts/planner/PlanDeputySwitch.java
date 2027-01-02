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
 * One time the person switched a plan's deputy.
 *
 * @param at The member at.
 * @param on True for on, false for off.
 */
public record PlanDeputySwitch(String at, boolean on) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDeputySwitch> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String at = members_.required("at", Shapes.TEXT);
                        final Boolean on = members_.required("on", Shapes.TRUTH);
                        if (!members_.sound() || at == null || on == null) {
                            return null;
                        }
                        return new PlanDeputySwitch(at, on);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDeputySwitch {
        Objects.requireNonNull(at, "at");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDeputySwitch> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("at", this.at);
        document.put("on", this.on);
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
        return new Builder().at(this.at).on(this.on);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDeputySwitch[at, on]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String at;
        private @Nullable Boolean on;

        private Builder() {}

        /**
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets on.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder on(final boolean value) {
            this.on = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDeputySwitch build() {
            return new PlanDeputySwitch(
                    Objects.requireNonNull(this.at, "at"), Objects.requireNonNull(this.on, "on"));
        }
    }
}
