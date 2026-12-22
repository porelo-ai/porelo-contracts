package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/** The words of Size. */
public enum Size {
    /** XS. */
    XS("XS"),
    /** S. */
    S("S"),
    /** M. */
    M("M"),
    /** L. */
    L("L"),
    /** XL. */
    XL("XL");
    private final String text;

    Size(final String text) {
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
    public static @Nullable Size of(final String text) {
        for (final Size each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
