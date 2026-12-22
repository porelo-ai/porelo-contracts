package org.fuin.porelo.contracts.adapter.directory;

import org.jspecify.annotations.Nullable;

/**
 * How a person stands in an organization.
 *
 * <p>One of `owner`, `member`, `none`.
 */
public enum MembershipRole {
    /** owner. */
    OWNER("owner"),
    /** member. */
    MEMBER("member"),
    /** none. */
    NONE("none");
    private final String text;

    MembershipRole(final String text) {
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
    public static @Nullable MembershipRole of(final String text) {
        for (final MembershipRole each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
