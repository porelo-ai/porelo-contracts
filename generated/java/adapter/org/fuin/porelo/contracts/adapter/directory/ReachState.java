package org.fuin.porelo.contracts.adapter.directory;

import org.jspecify.annotations.Nullable;

/**
 * Whether the token has the permission.
 *
 * <p>One of `ready`, `missing`, `unknown`.
 */
public enum ReachState {
    /** ready. */
    READY("ready"),
    /** missing. */
    MISSING("missing"),
    /** unknown. */
    UNKNOWN("unknown");
    private final String text;

    ReachState(final String text) {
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
    public static @Nullable ReachState of(final String text) {
        for (final ReachState each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
