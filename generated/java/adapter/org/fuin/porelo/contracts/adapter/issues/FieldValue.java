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
 * A field's value: number as its decimal text, date as yyyy-mm-dd, option and iteration by name or
 * title.
 *
 * @param kind The kind of a field's value. One of `text`, `number`, `option`, `date`, `iteration`.
 * @param value The member value.
 */
public record FieldValue(FieldValueKind kind, String value) implements WireRecord {

    /** How it is read. */
    public static final Shape<FieldValue> SHAPE =
            Shapes.object(
                    members_ -> {
                        final FieldValueKind kind =
                                members_.required("kind", Shapes.word(FieldValueKind::of));
                        final String value = members_.required("value", Shapes.TEXT);
                        if (!members_.sound() || kind == null || value == null) {
                            return null;
                        }
                        return new FieldValue(kind, value);
                    });

    /** Refuses a missing member and copies the lists. */
    public FieldValue {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(value, "value");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FieldValue> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind.text());
        document.put("value", this.value);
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
        return new Builder().kind(this.kind).value(this.value);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FieldValue[kind, value]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable FieldValueKind kind;
        private @Nullable String value;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final FieldValueKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets value.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder value(final String value) {
            this.value = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FieldValue build() {
            return new FieldValue(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.value, "value"));
        }
    }
}
