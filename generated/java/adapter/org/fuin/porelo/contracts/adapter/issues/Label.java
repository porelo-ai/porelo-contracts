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
 * One label of a scope.
 *
 * @param name The member name.
 * @param color The member color.
 * @param description The member description.
 */
public record Label(String name, @Nullable String color, @Nullable String description)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Label> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String color = members_.optional("color", Shapes.TEXT);
                        final String description = members_.optional("description", Shapes.TEXT);
                        if (!members_.sound() || name == null) {
                            return null;
                        }
                        return new Label(name, color, description);
                    });

    /** Refuses a missing member and copies the lists. */
    public Label {
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Label> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        if (this.color != null) {
            document.put("color", this.color);
        }
        if (this.description != null) {
            document.put("description", this.description);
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
        return new Builder().name(this.name).color(this.color).description(this.description);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Label[name, color, description]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String color;
        private @Nullable String description;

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
         * Sets color.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder color(final @Nullable String value) {
            this.color = value;
            return this;
        }

        /**
         * Sets description.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder description(final @Nullable String value) {
            this.description = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Label build() {
            return new Label(
                    Objects.requireNonNull(this.name, "name"), this.color, this.description);
        }
    }
}
