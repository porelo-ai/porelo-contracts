package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/** The words of AnalysisAnswerKind. */
public enum AnalysisAnswerKind {
    /** ACCEPT. */
    ACCEPT("ACCEPT"),
    /** REJECT. */
    REJECT("REJECT"),
    /** DISCUSS. */
    DISCUSS("DISCUSS");
    private final String text;

    AnalysisAnswerKind(final String text) {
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
    public static @Nullable AnalysisAnswerKind of(final String text) {
        for (final AnalysisAnswerKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
