package org.fuin.porelo.contracts.adapter.issues;

import org.jspecify.annotations.Nullable;

/**
 * Which issues beside the ones named are answered too.
 *
 * <p>One of `parent`, `children`, `siblings`, `blockers`.
 */
public enum Related {
    /** parent. */
    PARENT("parent"),
    /** children. */
    CHILDREN("children"),
    /** siblings. */
    SIBLINGS("siblings"),
    /** blockers. */
    BLOCKERS("blockers");
    private final String text;

    Related(final String text) {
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
    public static @Nullable Related of(final String text) {
        for (final Related each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
