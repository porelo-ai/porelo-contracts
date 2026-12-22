package org.fuin.porelo.contracts.adapter.agent;

import org.jspecify.annotations.Nullable;

/**
 * How an agent's sign-in reaches the person authorizing it.
 *
 * <p>- `paste-code`: The person pastes the returned authorization code into the sign-in. -
 * `device-code`: The person authorizes a device code in a browser. - `loopback`: The browser
 * redirects to a listener on the same machine.
 */
public enum LoginFlow {
    /** paste-code. */
    PASTE_CODE("paste-code"),
    /** device-code. */
    DEVICE_CODE("device-code"),
    /** loopback. */
    LOOPBACK("loopback");
    private final String text;

    LoginFlow(final String text) {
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
    public static @Nullable LoginFlow of(final String text) {
        for (final LoginFlow each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
