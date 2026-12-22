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
 * One model a provider or the selected agent offers.
 *
 * @param id The id Start's model takes.
 * @param label What a person is shown: the provider's name for it (the id where it names none), or
 *     the agent's declared name when from is "agent".
 * @param efforts The reasoning efforts the provider says the model takes, where it says; absent
 *     where it does not. Always absent for an agent list; a client then offers the agent's efforts.
 */
public record Model(String id, String label, @Nullable List<String> efforts) implements WireRecord {

    /** How it is read. */
    public static final Shape<Model> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String label = members_.required("label", Shapes.TEXT);
                        final List<String> efforts =
                                members_.optional("efforts", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || id == null || label == null) {
                            return null;
                        }
                        return new Model(id, label, efforts);
                    });

    /** Refuses a missing member and copies the lists. */
    public Model {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        efforts = efforts == null ? null : List.copyOf(efforts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Model> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("label", this.label);
        if (this.efforts != null) {
            document.put("efforts", this.efforts);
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
        return new Builder().id(this.id).label(this.label).efforts(this.efforts);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Model[id, label, efforts]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String label;
        private @Nullable List<String> efforts;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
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
         * Sets efforts.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder efforts(final @Nullable List<String> value) {
            this.efforts = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Model build() {
            return new Model(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.label, "label"),
                    this.efforts);
        }
    }
}
