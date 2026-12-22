package org.fuin.porelo.contracts.adapter.issues;

import org.jspecify.annotations.Nullable;

/**
 * Where an issue is put; before and after name the other issue.
 *
 * <p>One of `first`, `last`, `before`, `after`.
 */
public enum PositionKind {
    /** first. */
    FIRST("first"),
    /** last. */
    LAST("last"),
    /** before. */
    BEFORE("before"),
    /** after. */
    AFTER("after");
    private final String text;

    PositionKind(final String text) {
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
    public static @Nullable PositionKind of(final String text) {
        for (final PositionKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
