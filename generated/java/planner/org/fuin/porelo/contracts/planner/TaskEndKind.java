package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/** The words of TaskEndKind. */
public enum TaskEndKind {
    /** PUSHES_WORK. */
    PUSHES_WORK("PUSHES_WORK"),
    /** REPORTS_FINDINGS. */
    REPORTS_FINDINGS("REPORTS_FINDINGS"),
    /** GIVES_POINTS. */
    GIVES_POINTS("GIVES_POINTS"),
    /** HANDS_BACK_RESULT. */
    HANDS_BACK_RESULT("HANDS_BACK_RESULT");
    private final String text;

    TaskEndKind(final String text) {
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
    public static @Nullable TaskEndKind of(final String text) {
        for (final TaskEndKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
