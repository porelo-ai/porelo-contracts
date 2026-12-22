package org.fuin.porelo.contracts.daemon.taskcontrol;

import org.jspecify.annotations.Nullable;

/**
 * How a person is meant to be involved in a task.
 *
 * <p>- `SHELL`: A terminal in the container, driven by hand. - `AGENT`: The agent's own session,
 * attached, with a person working through it. - `UNATTENDED`: Started with a prompt and left to
 * run. Nobody is expected to be watching.
 */
public enum Mode {
    /** SHELL. */
    SHELL("SHELL"),
    /** AGENT. */
    AGENT("AGENT"),
    /** UNATTENDED. */
    UNATTENDED("UNATTENDED");
    private final String text;

    Mode(final String text) {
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
    public static @Nullable Mode of(final String text) {
        for (final Mode each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
