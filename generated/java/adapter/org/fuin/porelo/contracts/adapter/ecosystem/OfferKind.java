package org.fuin.porelo.contracts.adapter.ecosystem;

import org.jspecify.annotations.Nullable;

/**
 * How a credential is given to the server.
 *
 * <p>One of `basic`, `header`.
 */
public enum OfferKind {
    /** basic. */
    BASIC("basic"),
    /** header. */
    HEADER("header");
    private final String text;

    OfferKind(final String text) {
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
    public static @Nullable OfferKind of(final String text) {
        for (final OfferKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
