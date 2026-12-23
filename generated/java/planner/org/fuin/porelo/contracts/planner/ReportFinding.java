package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/**
 * What a deputy reports a task for. STALLED and ROUNDS_EXCEEDED are checked against the plan's
 * watch. RULE_BROKEN is a work rule no measure tells and stands on the deputy's word. A request
 * holds it, so it is a closed list here.
 */
public enum ReportFinding {
    /** STALLED. */
    STALLED("STALLED"),
    /** ROUNDS_EXCEEDED. */
    ROUNDS_EXCEEDED("ROUNDS_EXCEEDED"),
    /** RULE_BROKEN. */
    RULE_BROKEN("RULE_BROKEN");
    private final String text;

    ReportFinding(final String text) {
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
    public static @Nullable ReportFinding of(final String text) {
        for (final ReportFinding each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
