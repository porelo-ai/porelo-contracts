package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/** The words of StoryFilter. */
public enum StoryFilter {
    /** none. */
    NONE("none");
    private final String text;

    StoryFilter(final String text) {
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
    public static @Nullable StoryFilter of(final String text) {
        for (final StoryFilter each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
