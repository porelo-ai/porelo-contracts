package org.fuin.porelo.contracts.daemon.setup;

import org.jspecify.annotations.Nullable;

/** Which file a range of subordinate ids stands in. */
public enum IdFile {
    /** uid. */
    UID("uid"),
    /** gid. */
    GID("gid");
    private final String text;

    IdFile(final String text) {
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
    public static @Nullable IdFile of(final String text) {
        for (final IdFile each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
