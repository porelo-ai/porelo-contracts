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
 * A curated group of hosts a project can opt into by name.
 *
 * @param name What a project writes in its egress.sets list, and what SetEgress takes.
 * @param label Human-readable name, for a listing.
 * @param domains The hosts it grants, in the order the file declares them.
 */
public record EgressSet(String name, String label, List<String> domains) implements WireRecord {

    /** How it is read. */
    public static final Shape<EgressSet> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String label = members_.required("label", Shapes.TEXT);
                        final List<String> domains =
                                members_.required("domains", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || name == null || label == null || domains == null) {
                            return null;
                        }
                        return new EgressSet(name, label, domains);
                    });

    /** Refuses a missing member and copies the lists. */
    public EgressSet {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(label, "label");
        domains = List.copyOf(domains);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EgressSet> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("label", this.label);
        document.put("domains", this.domains);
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
        return new Builder().name(this.name).label(this.label).domains(this.domains);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EgressSet[name, label, domains]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String label;
        private @Nullable List<String> domains;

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
         * Sets label.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder label(final String value) {
            this.label = value;
            return this;
        }

        /**
         * Sets domains.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder domains(final List<String> value) {
            this.domains = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EgressSet build() {
            return new EgressSet(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.label, "label"),
                    Objects.requireNonNull(this.domains, "domains"));
        }
    }
}
