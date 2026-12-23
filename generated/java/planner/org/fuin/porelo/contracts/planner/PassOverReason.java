package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/** The words of PassOverReason. */
public enum PassOverReason {
    /** NEXT_STEP_UNAVAILABLE. */
    NEXT_STEP_UNAVAILABLE("NEXT_STEP_UNAVAILABLE"),
    /** SAVE_REFUSED. */
    SAVE_REFUSED("SAVE_REFUSED"),
    /** STOPPED. */
    STOPPED("STOPPED"),
    /** FAILED. */
    FAILED("FAILED"),
    /** STOPPED_ON_REPORT. */
    STOPPED_ON_REPORT("STOPPED_ON_REPORT");
    private final String text;

    PassOverReason(final String text) {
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
    public static @Nullable PassOverReason of(final String text) {
        for (final PassOverReason each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
