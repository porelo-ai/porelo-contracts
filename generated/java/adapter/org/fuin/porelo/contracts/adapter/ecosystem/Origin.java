package org.fuin.porelo.contracts.adapter.ecosystem;

import org.jspecify.annotations.Nullable;

/**
 * Who wrote a value.
 *
 * <p>One of `YOURS`, `CHECKOUT`, `MACHINE`.
 */
public enum Origin {
    /** YOURS. */
    YOURS("YOURS"),
    /** CHECKOUT. */
    CHECKOUT("CHECKOUT"),
    /** MACHINE. */
    MACHINE("MACHINE");
    private final String text;

    Origin(final String text) {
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
    public static @Nullable Origin of(final String text) {
        for (final Origin each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
