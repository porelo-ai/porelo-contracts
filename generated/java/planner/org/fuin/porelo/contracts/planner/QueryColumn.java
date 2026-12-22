package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One column of an answer.
 *
 * @param name The member name.
 * @param type A TIME cell is an ISO-8601 instant, a LIST cell an array of strings.
 * @param nullable The member nullable.
 */
public record QueryColumn(String name, String type, boolean nullable) implements WireRecord {

    /** How it is read. */
    public static final Shape<QueryColumn> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String type = members_.required("type", Shapes.TEXT);
                        final Boolean nullable = members_.required("nullable", Shapes.TRUTH);
                        if (!members_.sound() || name == null || type == null || nullable == null) {
                            return null;
                        }
                        return new QueryColumn(name, type, nullable);
                    });

    /** Refuses a missing member and copies the lists. */
    public QueryColumn {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<QueryColumn> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("type", this.type);
        document.put("nullable", this.nullable);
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
        return new Builder().name(this.name).type(this.type).nullable(this.nullable);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "QueryColumn[name, type, nullable]";
    }

    /** The words {@code type} has today; a reader passes over one it does not know. */
    public static final class TypeWords {
        /** STRING. */
        public static final String STRING = "STRING";

        /** INTEGER. */
        public static final String INTEGER = "INTEGER";

        /** DECIMAL. */
        public static final String DECIMAL = "DECIMAL";

        /** BOOLEAN. */
        public static final String BOOLEAN = "BOOLEAN";

        /** TIME. */
        public static final String TIME = "TIME";

        /** LIST. */
        public static final String LIST = "LIST";

        private TypeWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String type;
        private @Nullable Boolean nullable;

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
         * Sets type.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder type(final String value) {
            this.type = value;
            return this;
        }

        /**
         * Sets nullable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder nullable(final boolean value) {
            this.nullable = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public QueryColumn build() {
            return new QueryColumn(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.type, "type"),
                    Objects.requireNonNull(this.nullable, "nullable"));
        }
    }
}
