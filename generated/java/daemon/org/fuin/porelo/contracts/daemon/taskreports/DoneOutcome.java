package org.fuin.porelo.contracts.daemon.taskreports;

import org.jspecify.annotations.Nullable;

/**
 * How a task says its work ended.
 *
 * <p>One of `DONE`, `BLOCKED`.
 */
public enum DoneOutcome {
    /** DONE. */
    DONE("DONE"),
    /** BLOCKED. */
    BLOCKED("BLOCKED");
    private final String text;

    DoneOutcome(final String text) {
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
    public static @Nullable DoneOutcome of(final String text) {
        for (final DoneOutcome each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
