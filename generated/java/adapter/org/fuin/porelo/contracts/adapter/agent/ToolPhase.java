package org.fuin.porelo.contracts.adapter.agent;

import org.jspecify.annotations.Nullable;

/**
 * Whether a call starts or ends.
 *
 * <p>- `START`: The call starts, or its background job does. - `END`: The call ends, or, for one in
 * the background, its job does.
 */
public enum ToolPhase {
    /** START. */
    START("START"),
    /** END. */
    END("END");
    private final String text;

    ToolPhase(final String text) {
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
    public static @Nullable ToolPhase of(final String text) {
        for (final ToolPhase each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
