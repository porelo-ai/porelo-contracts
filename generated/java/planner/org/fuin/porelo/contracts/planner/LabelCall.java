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
 * One call a repository's Labels correction makes on its forge: Delete a default label, which also
 * takes it off every issue of the repository that carries it, Create a missing topic label, or
 * Update a topic label's color and description to the topic labels'.
 *
 * @param action The member action.
 * @param label A label's name as the tracker holds it: 1 to 1,000 characters, of which the tracker
 *     may take fewer, without a control character, a character that hides or turns text - a format,
 *     zero-width or bidi character, a soft hyphen (U+00AD), a combining grapheme joiner (U+034F),
 *     the Mongolian vowel separator (U+180E) or a tag character (U+E0000 to U+E007F) -, or a line
 *     or paragraph separator. The pattern is read without the u flag, so a tag character stands in
 *     it as its UTF-16 surrogate pair.
 * @param color The color it is written with, six lower-case hexadecimal digits; null for a Delete.
 * @param description The description it is written with, at most 100 characters; null for a Delete.
 */
public record LabelCall(
        String action, String label, @Nullable String color, @Nullable String description)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<LabelCall> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String action = members_.required("action", Shapes.TEXT);
                        final String label = members_.required("label", Shapes.TEXT);
                        final String color = members_.nullable("color", Shapes.TEXT);
                        final String description = members_.nullable("description", Shapes.TEXT);
                        if (!members_.sound() || action == null || label == null) {
                            return null;
                        }
                        return new LabelCall(action, label, color, description);
                    });

    /** Refuses a missing member and copies the lists. */
    public LabelCall {
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(label, "label");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LabelCall> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("action", this.action);
        document.put("label", this.label);
        document.put("color", this.color);
        document.put("description", this.description);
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
                .action(this.action)
                .label(this.label)
                .color(this.color)
                .description(this.description);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LabelCall[action, label, color, description]";
    }

    /** The words {@code action} has today; a reader passes over one it does not know. */
    public static final class ActionWords {
        /** Delete. */
        public static final String DELETE = "Delete";

        /** Create. */
        public static final String CREATE = "Create";

        /** Update. */
        public static final String UPDATE = "Update";

        private ActionWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String action;
        private @Nullable String label;
        private @Nullable String color;
        private @Nullable String description;

        private Builder() {}

        /**
         * Sets action.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder action(final String value) {
            this.action = value;
            return this;
        }

        /**
         * Sets label.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder label(final String value) {
            this.label = value;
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
        public LabelCall build() {
            return new LabelCall(
                    Objects.requireNonNull(this.action, "action"),
                    Objects.requireNonNull(this.label, "label"),
                    this.color,
                    this.description);
        }
    }
}
