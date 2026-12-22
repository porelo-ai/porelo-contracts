package org.fuin.porelo.contracts.adapter.agent;

import org.jspecify.annotations.Nullable;

/**
 * The state of a sign-in.
 *
 * <p>- `SIGNED_IN`: Signed in. - `NOT_SIGNED_IN`: Not signed in, or a file that cannot be used. -
 * `CANNOT_SAY`: The agent cannot tell, which is never the same as not signed in.
 */
public enum SignedIn {
    /** SIGNED_IN. */
    SIGNED_IN("SIGNED_IN"),
    /** NOT_SIGNED_IN. */
    NOT_SIGNED_IN("NOT_SIGNED_IN"),
    /** CANNOT_SAY. */
    CANNOT_SAY("CANNOT_SAY");
    private final String text;

    SignedIn(final String text) {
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
    public static @Nullable SignedIn of(final String text) {
        for (final SignedIn each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
