package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/** The words of TaskWorkspace. */
public enum TaskWorkspace {
    /** own. */
    OWN("own"),
    /** foreign. */
    FOREIGN("foreign"),
    /** readOnly. */
    READ_ONLY("readOnly"),
    /** allRepositories. */
    ALL_REPOSITORIES("allRepositories"),
    /** none. */
    NONE("none");
    private final String text;

    TaskWorkspace(final String text) {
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
    public static @Nullable TaskWorkspace of(final String text) {
        for (final TaskWorkspace each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
