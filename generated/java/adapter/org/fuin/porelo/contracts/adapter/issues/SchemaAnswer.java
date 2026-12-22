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
 * The answer of Schema.
 *
 * @param schema What the board holds: its columns, fields, issue types and scopes, what the tracker
 *     can do and how long a text may be.
 */
public record SchemaAnswer(Schema schema) implements WireRecord {

    /** How it is read. */
    public static final Shape<SchemaAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Schema schema = members_.required("schema", Schema.SHAPE);
                        if (!members_.sound() || schema == null) {
                            return null;
                        }
                        return new SchemaAnswer(schema);
                    });

    /** Refuses a missing member and copies the lists. */
    public SchemaAnswer {
        Objects.requireNonNull(schema, "schema");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SchemaAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("schema", this.schema.toDocument());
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
        return new Builder().schema(this.schema);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SchemaAnswer[schema]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Schema schema;

        private Builder() {}

        /**
         * Sets schema.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder schema(final Schema value) {
            this.schema = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SchemaAnswer build() {
            return new SchemaAnswer(Objects.requireNonNull(this.schema, "schema"));
        }
    }
}
