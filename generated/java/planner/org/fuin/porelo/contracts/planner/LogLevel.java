package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/** The words of LogLevel. */
public enum LogLevel {
    /** ERROR. */
    ERROR("ERROR"),
    /** WARN. */
    WARN("WARN"),
    /** INFO. */
    INFO("INFO"),
    /** DEBUG. */
    DEBUG("DEBUG");
    private final String text;

    LogLevel(final String text) {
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
    public static @Nullable LogLevel of(final String text) {
        for (final LogLevel each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
