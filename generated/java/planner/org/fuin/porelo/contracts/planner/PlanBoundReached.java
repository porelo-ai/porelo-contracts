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
 * One usage bound of a plan that is reached, and the tokens used against it.
 *
 * @param model The model the bound is for; absent for the plan's total.
 * @param bound The bound in tokens, cache reads included.
 * @param used The tokens the plan's tasks used, as Porelo's task records gave them at the planner's
 *     last look at what to start; absent where they do not give every token, which counts as
 *     reached.
 */
public record PlanBoundReached(@Nullable String model, long bound, @Nullable Long used)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanBoundReached> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String model = members_.optional("model", Shapes.TEXT);
                        final Long bound = members_.required("bound", Shapes.WHOLE);
                        final Long used = members_.optional("used", Shapes.WHOLE);
                        if (!members_.sound() || bound == null) {
                            return null;
                        }
                        return new PlanBoundReached(model, bound, used);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanBoundReached> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.model != null) {
            document.put("model", this.model);
        }
        document.put("bound", this.bound);
        if (this.used != null) {
            document.put("used", this.used);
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
        return new Builder().model(this.model).bound(this.bound).used(this.used);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanBoundReached[model, bound, used]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String model;
        private @Nullable Long bound;
        private @Nullable Long used;

        private Builder() {}

        /**
         * Sets model.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder model(final @Nullable String value) {
            this.model = value;
            return this;
        }

        /**
         * Sets bound.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bound(final long value) {
            this.bound = value;
            return this;
        }

        /**
         * Sets used.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder used(final @Nullable Long value) {
            this.used = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanBoundReached build() {
            return new PlanBoundReached(
                    this.model, Objects.requireNonNull(this.bound, "bound"), this.used);
        }
    }
}
