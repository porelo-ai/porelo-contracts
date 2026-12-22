package org.fuin.porelo.contracts.adapter.agent;

import org.jspecify.annotations.Nullable;

/**
 * The kind of a sign-in.
 *
 * <p>- `SUBSCRIPTION`: A subscription. - `API_KEY`: An API key.
 */
public enum SignInKind {
    /** SUBSCRIPTION. */
    SUBSCRIPTION("SUBSCRIPTION"),
    /** API_KEY. */
    API_KEY("API_KEY");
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
