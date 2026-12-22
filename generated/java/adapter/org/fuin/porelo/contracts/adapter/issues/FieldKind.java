package org.fuin.porelo.contracts.adapter.issues;

import org.jspecify.annotations.Nullable;

/**
 * The kind of a field.
 *
 * <p>One of `text`, `number`, `select`, `date`, `iteration`.
 */
public enum FieldKind {
    /** text. */
    TEXT("text"),
    /** number. */
    NUMBER("number"),
    /** select. */
    SELECT("select"),
    /** date. */
    DATE("date"),
    /** iteration. */
    ITERATION("iteration");
    private final String text;

    FieldKind(final String text) {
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
    public static @Nullable FieldKind of(final String text) {
        for (final FieldKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
