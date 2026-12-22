package org.fuin.porelo.contracts.adapter.issues;

import org.jspecify.annotations.Nullable;

/**
 * The kind of a field's value.
 *
 * <p>One of `text`, `number`, `option`, `date`, `iteration`.
 */
public enum FieldValueKind {
    /** text. */
    TEXT("text"),
    /** number. */
    NUMBER("number"),
    /** option. */
    OPTION("option"),
    /** date. */
    DATE("date"),
    /** iteration. */
    ITERATION("iteration");
    private final String text;

    FieldValueKind(final String text) {
        this.text = text;
    }

    /**
     * Gives the text on the wire.
     *
     * @return The text.
     */
    public String text() {
        return text;
    }

    /**
     * Gives the constant of a text.
     *
     * @param text The text on the wire.
     * @return The constant, or {@code null} when there is none.
     */
    public static @Nullable FieldValueKind of(final String text) {
        for (final FieldValueKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
