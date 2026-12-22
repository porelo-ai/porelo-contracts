package org.fuin.porelo.contracts.adapter.ecosystem;

import org.jspecify.annotations.Nullable;

/**
 * What a value belongs to.
 *
 * <p>One of `TOOLS`, `RULES`.
 */
public enum FindingPart {
    /** TOOLS. */
    TOOLS("TOOLS"),
    /** RULES. */
    RULES("RULES");
    private final String text;

    FindingPart(final String text) {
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
    public static @Nullable FindingPart of(final String text) {
        for (final FindingPart each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
