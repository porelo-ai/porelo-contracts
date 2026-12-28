package org.fuin.porelo.contracts.daemon.setup;

import org.jspecify.annotations.Nullable;

/** Who wrote a line of the record, and undoes what it names. */
public enum Writer {
    /** porelo-setup. */
    PORELO_SETUP("porelo-setup"),
    /** porelo-host. */
    PORELO_HOST("porelo-host");
    private final String text;

    Writer(final String text) {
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
    public static @Nullable Writer of(final String text) {
        for (final Writer each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
