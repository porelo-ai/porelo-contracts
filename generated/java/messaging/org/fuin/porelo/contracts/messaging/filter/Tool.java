package org.fuin.porelo.contracts.messaging.filter;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The program that judged.
 *
 * @param name The member name.
 * @param version The member version.
 */
public record Tool(@Nullable String name, @Nullable String version) implements WireRecord {

    /** How it is read. */
    public static final Shape<Tool> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String version = members_.optional("version", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new Tool(name, version);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Tool> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.name != null) {
            document.put("name", this.name);
        }
        if (this.version != null) {
            document.put("version", this.version);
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
        return new Builder().name(this.name).version(this.version);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Tool[name, version]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String version;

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
         * Sets version.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder version(final @Nullable String value) {
            this.version = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Tool build() {
            return new Tool(this.name, this.version);
        }
    }
}
