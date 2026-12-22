package org.fuin.porelo.contracts.daemon.projects;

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
 * A key two adapters gave different values for.
 *
 * @param key The member key.
 * @param values Every value given for it, with its adapter.
 */
public record Disagreement(String key, List<ProposedValue> values) implements WireRecord {

    /** How it is read. */
    public static final Shape<Disagreement> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final List<ProposedValue> values =
                                members_.required("values", Shapes.list(ProposedValue.SHAPE));
                        if (!members_.sound() || key == null || values == null) {
                            return null;
                        }
                        return new Disagreement(key, values);
                    });

    /** Refuses a missing member and copies the lists. */
    public Disagreement {
        Objects.requireNonNull(key, "key");
        values = List.copyOf(values);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Disagreement> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        document.put("values", Shapes.each(this.values, each1 -> each1.toDocument()));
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
        return new Builder().key(this.key).values(this.values);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Disagreement[key, values]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable List<ProposedValue> values;

        private Builder() {}

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
            return this;
        }

        /**
         * Sets values.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder values(final List<ProposedValue> value) {
            this.values = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Disagreement build() {
            return new Disagreement(
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.values, "values"));
        }
    }
}
