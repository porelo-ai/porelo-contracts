package org.fuin.porelo.contracts.daemon.common;

import org.jspecify.annotations.Nullable;

/**
 * What an operation of a service does, as the service itself says: read changes nothing, write may.
 */
public enum ToolAccess {
    /** read. */
    READ("read"),
    /** write. */
    WRITE("write");
    private final String text;

    ToolAccess(final String text) {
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
    public static @Nullable ToolAccess of(final String text) {
        for (final ToolAccess each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
