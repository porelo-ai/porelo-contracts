package org.fuin.porelo.contracts.daemon.taskhistory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The totals of one group: a model, an agent, a day or an hour.
 *
 * @param name The member name.
 * @param totals output includes reasoning in every format; reasoning is the part of it a format
 *     names, and absent for a format that names none. A total of tokens is input + cacheRead +
 *     cacheWrite + output, never output plus reasoning.
 */
public record UsageGroup(String name, UsageTotals totals) implements WireRecord {

    /** How it is read. */
    public static final Shape<UsageGroup> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final UsageTotals totals = members_.required("totals", UsageTotals.SHAPE);
                        if (!members_.sound() || name == null || totals == null) {
                            return null;
                        }
                        return new UsageGroup(name, totals);
                    });

    /** Refuses a missing member and copies the lists. */
    public UsageGroup {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(totals, "totals");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<UsageGroup> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("totals", this.totals.toDocument());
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
        return new Builder().name(this.name).totals(this.totals);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "UsageGroup[name, totals]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable UsageTotals totals;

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
         * Sets totals.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder totals(final UsageTotals value) {
            this.totals = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public UsageGroup build() {
            return new UsageGroup(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.totals, "totals"));
        }
    }
}
