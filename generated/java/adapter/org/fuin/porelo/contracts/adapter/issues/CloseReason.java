package org.fuin.porelo.contracts.adapter.issues;

import org.jspecify.annotations.Nullable;

/**
 * Why an issue is closed.
 *
 * <p>One of `completed`, `notPlanned`.
 */
public enum CloseReason {
    /** completed. */
    COMPLETED("completed"),
    /** notPlanned. */
    NOT_PLANNED("notPlanned");
    private final String text;

    CloseReason(final String text) {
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
    public static @Nullable CloseReason of(final String text) {
        for (final CloseReason each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
