package org.fuin.porelo.contracts.adapter.review;

import org.jspecify.annotations.Nullable;

/**
 * How a pull request stands.
 *
 * <p>One of `open`, `merged`, `closed`.
 */
public enum PullRequestState {
    /** open. */
    OPEN("open"),
    /** merged. */
    MERGED("merged"),
    /** closed. */
    CLOSED("closed");
    private final String text;

    PullRequestState(final String text) {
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
    public static @Nullable PullRequestState of(final String text) {
        for (final PullRequestState each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
