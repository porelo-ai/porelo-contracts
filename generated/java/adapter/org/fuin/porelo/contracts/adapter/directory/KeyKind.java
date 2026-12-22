package org.fuin.porelo.contracts.adapter.directory;

import org.jspecify.annotations.Nullable;

/**
 * What a key is for.
 *
 * <p>One of `authentication`, `signing`.
 */
public enum KeyKind {
    /** authentication. */
    AUTHENTICATION("authentication"),
    /** signing. */
    SIGNING("signing");
    private final String text;

    KeyKind(final String text) {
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
    public static @Nullable KeyKind of(final String text) {
        for (final KeyKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
