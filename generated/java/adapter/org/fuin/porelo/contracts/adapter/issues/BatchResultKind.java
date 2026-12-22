package org.fuin.porelo.contracts.adapter.issues;

import org.jspecify.annotations.Nullable;

/**
 * What became of a batch.
 *
 * <p>One of `written`, `conflict`, `notWritten`.
 */
public enum BatchResultKind {
    /** written. */
    WRITTEN("written"),
    /** conflict. */
    CONFLICT("conflict"),
    /** notWritten. */
    NOT_WRITTEN("notWritten");
    private final String text;

    BatchResultKind(final String text) {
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
    public static @Nullable BatchResultKind of(final String text) {
        for (final BatchResultKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
