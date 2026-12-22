package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/** A story's priority, the highest first. */
public enum Priority {
    /** Highest. */
    HIGHEST("Highest"),
    /** High. */
    HIGH("High"),
    /** Medium. */
    MEDIUM("Medium"),
    /** Low. */
    LOW("Low"),
    /** Lowest. */
    LOWEST("Lowest");
    private final String text;

    Priority(final String text) {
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
    public static @Nullable Priority of(final String text) {
        for (final Priority each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
