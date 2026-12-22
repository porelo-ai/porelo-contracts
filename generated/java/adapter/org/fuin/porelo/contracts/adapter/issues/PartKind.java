package org.fuin.porelo.contracts.adapter.issues;

import org.jspecify.annotations.Nullable;

/**
 * A part of an issue.
 *
 * <p>One of `title`, `body`, `type`, `open`, `assignees`, `labels`, `parent`, `children`,
 * `blockedBy`, `onBoard`, `column`, `rank`, `boardField`.
 */
public enum PartKind {
    /** title. */
    TITLE("title"),
    /** body. */
    BODY("body"),
    /** type. */
    TYPE("type"),
    /** open. */
    OPEN("open"),
    /** assignees. */
    ASSIGNEES("assignees"),
    /** labels. */
    LABELS("labels"),
    /** parent. */
    PARENT("parent"),
    /** children. */
    CHILDREN("children"),
    /** blockedBy. */
    BLOCKED_BY("blockedBy"),
    /** onBoard. */
    ON_BOARD("onBoard"),
    /** column. */
    COLUMN("column"),
    /** rank. */
    RANK("rank"),
    /** boardField. */
    BOARD_FIELD("boardField");
    private final String text;

    PartKind(final String text) {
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
    public static @Nullable PartKind of(final String text) {
        for (final PartKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
