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
 * One page of a plan's variants, ordered by name. It holds whole variants, its JSON under 60,000
 * characters unless its one variant alone is longer.
 *
 * @param variants The member variants.
 * @param next The name to pass as `after` for the following page; absent on the last page.
 */
public record PlanVariants(List<PlanVariant> variants, @Nullable String next)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanVariants> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<PlanVariant> variants =
                                members_.required("variants", Shapes.list(PlanVariant.SHAPE));
                        final String next = members_.optional("next", Shapes.TEXT);
                        if (!members_.sound() || variants == null) {
                            return null;
                        }
                        return new PlanVariants(variants, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanVariants {
        variants = List.copyOf(variants);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanVariants> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("variants", Shapes.each(this.variants, each1 -> each1.toDocument()));
        if (this.next != null) {
            document.put("next", this.next);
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
        return new Builder().variants(this.variants).next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanVariants[variants, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<PlanVariant> variants;
        private @Nullable String next;

        private Builder() {}

        /**
         * Sets variants.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder variants(final List<PlanVariant> value) {
            this.variants = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable String value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanVariants build() {
            return new PlanVariants(Objects.requireNonNull(this.variants, "variants"), this.next);
        }
    }
}
