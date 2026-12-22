package org.fuin.porelo.contracts.adapter.issues;

import org.jspecify.annotations.Nullable;

/**
 * What became of a command.
 *
 * <p>One of `done`, `unchanged`, `partly`, `failed`, `unknown`, `notSent`.
 */
public enum CommandResultKind {
    /** done. */
    DONE("done"),
    /** unchanged. */
    UNCHANGED("unchanged"),
    /** partly. */
    PARTLY("partly"),
    /** failed. */
    FAILED("failed"),
    /** unknown. */
    UNKNOWN("unknown"),
    /** notSent. */
    NOT_SENT("notSent");
    private final String text;

    CommandResultKind(final String text) {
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
    public static @Nullable CommandResultKind of(final String text) {
        for (final CommandResultKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
