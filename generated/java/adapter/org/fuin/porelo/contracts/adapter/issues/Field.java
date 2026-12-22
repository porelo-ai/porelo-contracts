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
 * One field of the board; options are a select's.
 *
 * @param name The member name.
 * @param kind The kind of a field. One of `text`, `number`, `select`, `date`, `iteration`.
 * @param options The member options.
 */
public record Field(String name, FieldKind kind, List<String> options) implements WireRecord {

    /** How it is read. */
    public static final Shape<Field> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final FieldKind kind =
                                members_.required("kind", Shapes.word(FieldKind::of));
                        final List<String> options =
                                members_.required("options", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || name == null || kind == null || options == null) {
                            return null;
                        }
                        return new Field(name, kind, options);
                    });

    /** Refuses a missing member and copies the lists. */
    public Field {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(kind, "kind");
        options = List.copyOf(options);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Field> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("kind", this.kind.text());
        document.put("options", this.options);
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
        return new Builder().name(this.name).kind(this.kind).options(this.options);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Field[name, kind, options]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable FieldKind kind;
        private @Nullable List<String> options;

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
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final FieldKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets options.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder options(final List<String> value) {
            this.options = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Field build() {
            return new Field(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.options, "options"));
        }
    }
}
