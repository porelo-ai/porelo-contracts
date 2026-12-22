package org.fuin.porelo.contracts.adapter.agent;

import org.jspecify.annotations.Nullable;

/**
 * What an agent can be pointed at: a unix socket path in an environment variable, or an http
 * address.
 *
 * <p>One of `socket`, `url`.
 */
public enum ProviderEndpoint {
    /** socket. */
    SOCKET("socket"),
    /** url. */
    URL("url");
    private final String text;

    ProviderEndpoint(final String text) {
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
    public static @Nullable ProviderEndpoint of(final String text) {
        for (final ProviderEndpoint each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
