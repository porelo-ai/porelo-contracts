package org.fuin.porelo.contracts.adapter.issues;

import org.jspecify.annotations.Nullable;

/**
 * What a command does.
 *
 * <p>One of `createIssue`, `setTitle`, `setBody`, `setType`, `close`, `reopen`, `setAssignees`,
 * `setLabels`, `setParent`, `setChildren`, `setBlockers`, `putOnBoard`, `moveTo`, `rank`,
 * `setField`, `addComment`, `createLabel`, `updateLabel`, `deleteLabel`.
 */
public enum CommandKind {
    /** createIssue. */
    CREATE_ISSUE("createIssue"),
    /** setTitle. */
    SET_TITLE("setTitle"),
    /** setBody. */
    SET_BODY("setBody"),
    /** setType. */
    SET_TYPE("setType"),
    /** close. */
    CLOSE("close"),
    /** reopen. */
    REOPEN("reopen"),
    /** setAssignees. */
    SET_ASSIGNEES("setAssignees"),
    /** setLabels. */
    SET_LABELS("setLabels"),
    /** setParent. */
    SET_PARENT("setParent"),
    /** setChildren. */
    SET_CHILDREN("setChildren"),
    /** setBlockers. */
    SET_BLOCKERS("setBlockers"),
    /** putOnBoard. */
    PUT_ON_BOARD("putOnBoard"),
    /** moveTo. */
    MOVE_TO("moveTo"),
    /** rank. */
    RANK("rank"),
    /** setField. */
    SET_FIELD("setField"),
    /** addComment. */
    ADD_COMMENT("addComment"),
    /** createLabel. */
    CREATE_LABEL("createLabel"),
    /** updateLabel. */
    UPDATE_LABEL("updateLabel"),
    /** deleteLabel. */
    DELETE_LABEL("deleteLabel");
    private final String text;

    CommandKind(final String text) {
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
    public static @Nullable CommandKind of(final String text) {
        for (final CommandKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
