package org.fuin.porelo.contracts.daemon.gate;

import org.jspecify.annotations.Nullable;

/**
 * What is decided about a held item.
 *
 * <p>One of `release`, `refuse`, `pass`, `dismiss`.
 */
public enum DecideItemDecision {
    /** release. */
    RELEASE("release"),
    /** refuse. */
    REFUSE("refuse"),
    /** pass. */
    PASS("pass"),
    /** dismiss. */
    DISMISS("dismiss");
    private final String text;

    DecideItemDecision(final String text) {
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
    public static @Nullable DecideItemDecision of(final String text) {
        for (final DecideItemDecision each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
