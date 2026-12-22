package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/** The words of TaskOutcome. */
public enum TaskOutcome {
    /** DONE. */
    DONE("DONE"),
    /** BLOCKED. */
    BLOCKED("BLOCKED"),
    /** FAILED. */
    FAILED("FAILED");
    private final String text;

    TaskOutcome(final String text) {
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
    public static @Nullable TaskOutcome of(final String text) {
        for (final TaskOutcome each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
