package org.fuin.porelo.contracts.adapter.issues;

import org.jspecify.annotations.Nullable;

/**
 * What the tracker can do.
 *
 * <p>One of `issueTypes`, `severalAssignees`, `closeReasons`, `parents`, `childOrder`, `blockers`,
 * `rank`, `unlisted`, `labelList`, `labelEdit`.
 */
public enum Capability {
    /** issueTypes. */
    ISSUE_TYPES("issueTypes"),
    /** severalAssignees. */
    SEVERAL_ASSIGNEES("severalAssignees"),
    /** closeReasons. */
    CLOSE_REASONS("closeReasons"),
    /** parents. */
    PARENTS("parents"),
    /** childOrder. */
    CHILD_ORDER("childOrder"),
    /** blockers. */
    BLOCKERS("blockers"),
    /** rank. */
    RANK("rank"),
    /** unlisted. */
    UNLISTED("unlisted"),
    /** labelList. */
    LABEL_LIST("labelList"),
    /** labelEdit. */
    LABEL_EDIT("labelEdit");
    private final String text;

    Capability(final String text) {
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
    public static @Nullable Capability of(final String text) {
        for (final Capability each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
