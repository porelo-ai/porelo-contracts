package org.fuin.porelo.contracts.daemon.taskcertificates;

import org.jspecify.annotations.Nullable;

/**
 * What a task may ask a service for. Sampling is the server asking the task's model, and has no
 * name.
 */
public enum OperationKind {
    /** tool. */
    TOOL("tool"),
    /** resource. */
    RESOURCE("resource"),
    /** prompt. */
    PROMPT("prompt"),
    /** sampling. */
    SAMPLING("sampling");
    private final String text;

    OperationKind(final String text) {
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
    public static @Nullable OperationKind of(final String text) {
        for (final OperationKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
