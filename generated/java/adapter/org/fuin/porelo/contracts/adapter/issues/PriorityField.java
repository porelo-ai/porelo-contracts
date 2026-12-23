package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The field that holds an issue's priority, and what its options mean. The field's values pass as
 * they are, by the option's name.
 *
 * @param field The field's name. It need not stand in Schema.fields, since it may be the
 *     organization's and not the board's.
 * @param options The option of the priority's field that stands for each word. Each names an option
 *     the field has. A word left out has none and cannot be set; an option that stands for no word
 *     is read as no priority.
 */
public record PriorityField(String field, PriorityOptions options) implements WireRecord {

    /** How it is read. */
    public static final Shape<PriorityField> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String field = members_.required("field", Shapes.TEXT);
                        final PriorityOptions options =
                                members_.required("options", PriorityOptions.SHAPE);
                        if (!members_.sound() || field == null || options == null) {
                            return null;
                        }
                        return new PriorityField(field, options);
                    });

    /** Refuses a missing member and copies the lists. */
    public PriorityField {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(options, "options");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PriorityField> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("field", this.field);
        document.put("options", this.options.toDocument());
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
        return new Builder().field(this.field).options(this.options);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PriorityField[field, options]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String field;
        private @Nullable PriorityOptions options;

        private Builder() {}

        /**
         * Sets field.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder field(final String value) {
            this.field = value;
            return this;
        }

        /**
         * Sets options.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder options(final PriorityOptions value) {
            this.options = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PriorityField build() {
            return new PriorityField(
                    Objects.requireNonNull(this.field, "field"),
                    Objects.requireNonNull(this.options, "options"));
        }
    }
}
