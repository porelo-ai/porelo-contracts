package org.fuin.porelo.contracts.adapter.agent;

import org.jspecify.annotations.Nullable;

/**
 * What a finding says.
 *
 * <p>- `configuration`: The tool's configuration is there. - `sign-in`: One way of being signed in,
 * or its absence.
 */
public enum FindingWhat {
    /** configuration. */
    CONFIGURATION("configuration"),
    /** sign-in. */
    SIGN_IN("sign-in");
    private final String text;

    FindingWhat(final String text) {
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
    public static @Nullable FindingWhat of(final String text) {
        for (final FindingWhat each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
