package org.fuin.porelo.contracts.adapter.issues;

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
 * What the board holds: its columns, fields, issue types and scopes, what the tracker can do and
 * how long a text may be.
 *
 * @param columns The member columns.
 * @param fields The member fields.
 * @param types The member types.
 * @param scopes The member scopes.
 * @param capabilities The member capabilities.
 * @param limits The most the tracker takes: characters of each text, and how many of the rest. For
 *     an optional number left out the adapter names no limit, and the tracker's own refusal counts;
 *     attachment left out says that the board takes none.
 * @param defaultLabels The names of all labels the forge gives a new repository; empty where it
 *     gives none, absent where the adapter does not say.
 * @param priority Absent where the board has no such field; the tracker then keeps no priority.
 */
public record Schema(
        List<String> columns,
        List<Field> fields,
        List<String> types,
        List<String> scopes,
        List<Capability> capabilities,
        TextLimits limits,
        @Nullable List<String> defaultLabels,
        @Nullable PriorityField priority)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Schema> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> columns =
                                members_.required("columns", Shapes.list(Shapes.TEXT));
                        final List<Field> fields =
                                members_.required("fields", Shapes.list(Field.SHAPE));
                        final List<String> types =
                                members_.required("types", Shapes.list(Shapes.TEXT));
                        final List<String> scopes =
                                members_.required("scopes", Shapes.list(Shapes.TEXT));
                        final List<Capability> capabilities =
                                members_.required(
                                        "capabilities", Shapes.list(Shapes.word(Capability::of)));
                        final TextLimits limits = members_.required("limits", TextLimits.SHAPE);
                        final List<String> defaultLabels =
                                members_.optional("defaultLabels", Shapes.list(Shapes.TEXT));
                        final PriorityField priority =
                                members_.optional("priority", PriorityField.SHAPE);
                        if (!members_.sound()
                                || columns == null
                                || fields == null
                                || types == null
                                || scopes == null
                                || capabilities == null
                                || limits == null) {
                            return null;
                        }
                        return new Schema(
                                columns,
                                fields,
                                types,
                                scopes,
                                capabilities,
                                limits,
                                defaultLabels,
                                priority);
                    });

    /** Refuses a missing member and copies the lists. */
    public Schema {
        columns = List.copyOf(columns);
        fields = List.copyOf(fields);
        types = List.copyOf(types);
        scopes = List.copyOf(scopes);
        capabilities = List.copyOf(capabilities);
        Objects.requireNonNull(limits, "limits");
        defaultLabels = defaultLabels == null ? null : List.copyOf(defaultLabels);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Schema> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("columns", this.columns);
        document.put("fields", Shapes.each(this.fields, each1 -> each1.toDocument()));
        document.put("types", this.types);
        document.put("scopes", this.scopes);
        document.put("capabilities", Shapes.each(this.capabilities, each1 -> each1.text()));
        document.put("limits", this.limits.toDocument());
        if (this.defaultLabels != null) {
            document.put("defaultLabels", this.defaultLabels);
        }
        if (this.priority != null) {
            document.put("priority", this.priority.toDocument());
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
        return new Builder()
                .columns(this.columns)
                .fields(this.fields)
                .types(this.types)
                .scopes(this.scopes)
                .capabilities(this.capabilities)
                .limits(this.limits)
                .defaultLabels(this.defaultLabels)
                .priority(this.priority);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Schema[columns, fields, types, scopes, capabilities, limits, defaultLabels,"
                   + " priority]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> columns;
        private @Nullable List<Field> fields;
        private @Nullable List<String> types;
        private @Nullable List<String> scopes;
        private @Nullable List<Capability> capabilities;
        private @Nullable TextLimits limits;
        private @Nullable List<String> defaultLabels;
        private @Nullable PriorityField priority;

        private Builder() {}

        /**
         * Sets columns.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder columns(final List<String> value) {
            this.columns = value;
            return this;
        }

        /**
         * Sets fields.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fields(final List<Field> value) {
            this.fields = value;
            return this;
        }

        /**
         * Sets types.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder types(final List<String> value) {
            this.types = value;
            return this;
        }

        /**
         * Sets scopes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder scopes(final List<String> value) {
            this.scopes = value;
            return this;
        }

        /**
         * Sets capabilities.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder capabilities(final List<Capability> value) {
            this.capabilities = value;
            return this;
        }

        /**
         * Sets limits.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder limits(final TextLimits value) {
            this.limits = value;
            return this;
        }

        /**
         * Sets defaultLabels.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder defaultLabels(final @Nullable List<String> value) {
            this.defaultLabels = value;
            return this;
        }

        /**
         * Sets priority.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder priority(final @Nullable PriorityField value) {
            this.priority = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Schema build() {
            return new Schema(
                    Objects.requireNonNull(this.columns, "columns"),
                    Objects.requireNonNull(this.fields, "fields"),
                    Objects.requireNonNull(this.types, "types"),
                    Objects.requireNonNull(this.scopes, "scopes"),
                    Objects.requireNonNull(this.capabilities, "capabilities"),
                    Objects.requireNonNull(this.limits, "limits"),
                    this.defaultLabels,
                    this.priority);
        }
    }
}
