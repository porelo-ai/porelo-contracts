package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/** The words of ReadingChoice. */
public enum ReadingChoice {
    /** REVIEW_ANYWAY. */
    REVIEW_ANYWAY("REVIEW_ANYWAY"),
    /** ONE_MORE_ROUND. */
    ONE_MORE_ROUND("ONE_MORE_ROUND"),
    /** REWORK. */
    REWORK("REWORK");
    private final String text;

    ReadingChoice(final String text) {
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
    public static @Nullable ReadingChoice of(final String text) {
        for (final ReadingChoice each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
