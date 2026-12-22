package org.fuin.porelo.contracts.adapter.directory;

import org.jspecify.annotations.Nullable;

/**
 * A thing a move asks of the token.
 *
 * <p>One of `members`, `administration`, `contents`, `workflows`.
 */
public enum ReachNeed {
    /** members. */
    MEMBERS("members"),
    /** administration. */
    ADMINISTRATION("administration"),
    /** contents. */
    CONTENTS("contents"),
    /** workflows. */
    WORKFLOWS("workflows");
    private final String text;

    ReachNeed(final String text) {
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
    public static @Nullable ReachNeed of(final String text) {
        for (final ReachNeed each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
