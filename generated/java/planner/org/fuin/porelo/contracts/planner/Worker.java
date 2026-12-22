package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/** Who works an issue, an agent through the tasks the planner starts or a person by hand. */
public enum Worker {
    /** AGENT. */
    AGENT("AGENT"),
    /** MANUAL. */
    MANUAL("MANUAL");
    private final String text;

    Worker(final String text) {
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
    public static @Nullable Worker of(final String text) {
        for (final Worker each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
