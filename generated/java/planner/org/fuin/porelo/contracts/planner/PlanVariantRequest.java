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
 * Keeps inputs of a plan as a variant.
 *
 * @param name The variant's name, by the rules of PlanRenameRequest's `name`.
 * @param inputs The inputs to keep; left out, or a member of it left out, the plan's present one.
 * @param seen The plan's revision the person saw.
 */
public record PlanVariantRequest(String name, @Nullable PlanInputs inputs, PlanSeen seen)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanVariantRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final PlanInputs inputs = members_.optional("inputs", PlanInputs.SHAPE);
                        final PlanSeen seen = members_.required("seen", PlanSeen.SHAPE);
                        if (!members_.sound() || name == null || seen == null) {
                            return null;
                        }
                        return new PlanVariantRequest(name, inputs, seen);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanVariantRequest {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(seen, "seen");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanVariantRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        if (this.inputs != null) {
            document.put("inputs", this.inputs.toDocument());
        }
        document.put("seen", this.seen.toDocument());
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
        return new Builder().name(this.name).inputs(this.inputs).seen(this.seen);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanVariantRequest[name, inputs, seen]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable PlanInputs inputs;
        private @Nullable PlanSeen seen;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets inputs.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder inputs(final @Nullable PlanInputs value) {
            this.inputs = value;
            return this;
        }

        /**
         * Sets seen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seen(final PlanSeen value) {
            this.seen = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanVariantRequest build() {
            return new PlanVariantRequest(
                    Objects.requireNonNull(this.name, "name"),
                    this.inputs,
                    Objects.requireNonNull(this.seen, "seen"));
        }
    }
}
