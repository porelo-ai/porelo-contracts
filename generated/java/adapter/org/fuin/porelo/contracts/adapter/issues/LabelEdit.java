package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What of a label changes; a member left out keeps what stands.
 *
 * @param name The member name.
 * @param color The member color.
 * @param description The member description.
 */
public record LabelEdit(@Nullable String name, @Nullable String color, @Nullable String description)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<LabelEdit> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String color = members_.optional("color", Shapes.TEXT);
                        final String description = members_.optional("description", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new LabelEdit(name, color, description);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LabelEdit> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.name != null) {
            document.put("name", this.name);
        }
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
        return "LabelEdit[name, color, description]";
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
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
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
        public LabelEdit build() {
            return new LabelEdit(this.name, this.color, this.description);
        }
    }
}
