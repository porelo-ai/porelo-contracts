package org.fuin.porelo.contracts.daemon.agents;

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
 * The answer of Ecosystems.
 *
 * @param ecosystems Every installed adapter by name, one refused included, which is never asked
 *     about a checkout.
 * @param placing With a checkout: one entry per adapter that is not refused, in the order a first
 *     start asks them. Absent without.
 */
public record EcosystemsAnswer(List<Ecosystem> ecosystems, @Nullable List<EcosystemPlacing> placing)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<EcosystemsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Ecosystem> ecosystems =
                                members_.required("ecosystems", Shapes.list(Ecosystem.SHAPE));
                        final List<EcosystemPlacing> placing =
                                members_.optional("placing", Shapes.list(EcosystemPlacing.SHAPE));
                        if (!members_.sound() || ecosystems == null) {
                            return null;
                        }
                        return new EcosystemsAnswer(ecosystems, placing);
                    });

    /** Refuses a missing member and copies the lists. */
    public EcosystemsAnswer {
        ecosystems = List.copyOf(ecosystems);
        placing = placing == null ? null : List.copyOf(placing);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EcosystemsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("ecosystems", Shapes.each(this.ecosystems, each1 -> each1.toDocument()));
        if (this.placing != null) {
            document.put("placing", Shapes.each(this.placing, each1 -> each1.toDocument()));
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
        return new Builder().ecosystems(this.ecosystems).placing(this.placing);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EcosystemsAnswer[ecosystems, placing]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Ecosystem> ecosystems;
        private @Nullable List<EcosystemPlacing> placing;

        private Builder() {}

        /**
         * Sets ecosystems.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ecosystems(final List<Ecosystem> value) {
            this.ecosystems = value;
            return this;
        }

        /**
         * Sets placing.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder placing(final @Nullable List<EcosystemPlacing> value) {
            this.placing = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EcosystemsAnswer build() {
            return new EcosystemsAnswer(
                    Objects.requireNonNull(this.ecosystems, "ecosystems"), this.placing);
        }
    }
}
