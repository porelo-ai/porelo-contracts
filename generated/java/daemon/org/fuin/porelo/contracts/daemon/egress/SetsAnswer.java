package org.fuin.porelo.contracts.daemon.egress;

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
 * The answer of Sets.
 *
 * @param sets The member sets.
 * @param locations Directories searched, most specific first. Empty means none is installed.
 */
public record SetsAnswer(List<EgressSet> sets, List<String> locations) implements WireRecord {

    /** How it is read. */
    public static final Shape<SetsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<EgressSet> sets =
                                members_.required("sets", Shapes.list(EgressSet.SHAPE));
                        final List<String> locations =
                                members_.required("locations", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || sets == null || locations == null) {
                            return null;
                        }
                        return new SetsAnswer(sets, locations);
                    });

    /** Refuses a missing member and copies the lists. */
    public SetsAnswer {
        sets = List.copyOf(sets);
        locations = List.copyOf(locations);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SetsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("sets", Shapes.each(this.sets, each1 -> each1.toDocument()));
        document.put("locations", this.locations);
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
        return new Builder().sets(this.sets).locations(this.locations);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SetsAnswer[sets, locations]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<EgressSet> sets;
        private @Nullable List<String> locations;

        private Builder() {}

        /**
         * Sets sets.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sets(final List<EgressSet> value) {
            this.sets = value;
            return this;
        }

        /**
         * Sets locations.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder locations(final List<String> value) {
            this.locations = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SetsAnswer build() {
            return new SetsAnswer(
                    Objects.requireNonNull(this.sets, "sets"),
                    Objects.requireNonNull(this.locations, "locations"));
        }
    }
}
