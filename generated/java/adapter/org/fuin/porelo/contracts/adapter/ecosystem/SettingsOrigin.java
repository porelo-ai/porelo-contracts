package org.fuin.porelo.contracts.adapter.ecosystem;

import org.jspecify.annotations.Nullable;

/**
 * Whose settings hold a credential.
 *
 * <p>One of `YOURS`, `MACHINE`.
 */
public enum SettingsOrigin {
    /** YOURS. */
    YOURS("YOURS"),
    /** MACHINE. */
    MACHINE("MACHINE");
    private final String text;

    SettingsOrigin(final String text) {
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
    public static @Nullable SettingsOrigin of(final String text) {
        for (final SettingsOrigin each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
