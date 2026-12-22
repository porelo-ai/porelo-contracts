package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/** The words of TaskEventKind. */
public enum TaskEventKind {
    /** STARTED. */
    STARTED("STARTED"),
    /** ENDED. */
    ENDED("ENDED"),
    /** STOPPED. */
    STOPPED("STOPPED"),
    /** LANDED. */
    LANDED("LANDED"),
    /** REFUSED. */
    REFUSED("REFUSED");
    private final String text;

    TaskEventKind(final String text) {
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
    public static @Nullable TaskEventKind of(final String text) {
        for (final TaskEventKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
