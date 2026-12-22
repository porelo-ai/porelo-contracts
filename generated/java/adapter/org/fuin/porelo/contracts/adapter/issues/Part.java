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
 * One part of an issue; field names the field for the kind boardField alone.
 *
 * @param kind A part of an issue. One of `title`, `body`, `type`, `open`, `assignees`, `labels`,
 *     `parent`, `children`, `blockedBy`, `onBoard`, `column`, `rank`, `boardField`.
 * @param field The member field.
 */
public record Part(PartKind kind, @Nullable String field) implements WireRecord {

    /** How it is read. */
    public static final Shape<Part> SHAPE =
            Shapes.object(
                    members_ -> {
                        final PartKind kind = members_.required("kind", Shapes.word(PartKind::of));
                        final String field = members_.optional("field", Shapes.TEXT);
                        if (!members_.sound() || kind == null) {
                            return null;
                        }
                        return new Part(kind, field);
                    });

    /** Refuses a missing member and copies the lists. */
    public Part {
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Part> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind.text());
        if (this.field != null) {
            document.put("field", this.field);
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
        return new Builder().kind(this.kind).field(this.field);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Part[kind, field]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable PartKind kind;
        private @Nullable String field;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final PartKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets field.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder field(final @Nullable String value) {
            this.field = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Part build() {
            return new Part(Objects.requireNonNull(this.kind, "kind"), this.field);
        }
    }
}
