package org.fuin.porelo.contracts.daemon.taskcertificates;

import org.jspecify.annotations.Nullable;

/**
 * What a signed request is: one of the kinds of operation, or none for a request that is no
 * operation.
 */
public enum RequestKind {
    /** tool. */
    TOOL("tool"),
    /** resource. */
    RESOURCE("resource"),
    /** prompt. */
    PROMPT("prompt"),
    /** sampling. */
    SAMPLING("sampling"),
    /** none. */
    NONE("none");
    private final String text;

    RequestKind(final String text) {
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
    public static @Nullable RequestKind of(final String text) {
        for (final RequestKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
