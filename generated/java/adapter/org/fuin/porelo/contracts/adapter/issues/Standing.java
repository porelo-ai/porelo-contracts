package org.fuin.porelo.contracts.adapter.issues;

import org.jspecify.annotations.Nullable;

/**
 * How an author stands to the repository.
 *
 * <p>One of `owner`, `member`, `collaborator`, `contributor`, `none`.
 */
public enum Standing {
    /** owner. */
    OWNER("owner"),
    /** member. */
    MEMBER("member"),
    /** collaborator. */
    COLLABORATOR("collaborator"),
    /** contributor. */
    CONTRIBUTOR("contributor"),
    /** none. */
    NONE("none");
    private final String text;

    Standing(final String text) {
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
    public static @Nullable Standing of(final String text) {
        for (final Standing each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
