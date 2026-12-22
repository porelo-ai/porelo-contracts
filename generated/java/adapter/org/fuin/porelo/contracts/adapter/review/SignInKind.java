package org.fuin.porelo.contracts.adapter.review;

import org.jspecify.annotations.Nullable;

/**
 * How a sign-in reaches the forge: by a code shown on the person's machine, or through the browser.
 *
 * <p>One of `device`, `browser`.
 */
public enum SignInKind {
    /** device. */
    DEVICE("device"),
    /** browser. */
    BROWSER("browser");
    private final String text;

    SignInKind(final String text) {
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
    public static @Nullable SignInKind of(final String text) {
        for (final SignInKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
