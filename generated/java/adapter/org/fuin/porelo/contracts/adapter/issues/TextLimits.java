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
 * The most characters each text may have.
 *
 * @param title The member title.
 * @param body The member body.
 * @param comment The member comment.
 */
public record TextLimits(long title, long body, long comment) implements WireRecord {

    /** How it is read. */
    public static final Shape<TextLimits> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long title = members_.required("title", Shapes.WHOLE);
                        final Long body = members_.required("body", Shapes.WHOLE);
                        final Long comment = members_.required("comment", Shapes.WHOLE);
                        if (!members_.sound() || title == null || body == null || comment == null) {
                            return null;
                        }
                        return new TextLimits(title, body, comment);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TextLimits> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("title", this.title);
        document.put("body", this.body);
        document.put("comment", this.comment);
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
        return new Builder().title(this.title).body(this.body).comment(this.comment);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TextLimits[title, body, comment]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long title;
        private @Nullable Long body;
        private @Nullable Long comment;

        private Builder() {}

        /**
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final long value) {
            this.title = value;
            return this;
        }

        /**
         * Sets body.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder body(final long value) {
            this.body = value;
            return this;
        }

        /**
         * Sets comment.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder comment(final long value) {
            this.comment = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TextLimits build() {
            return new TextLimits(
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.body, "body"),
                    Objects.requireNonNull(this.comment, "comment"));
        }
    }
}
