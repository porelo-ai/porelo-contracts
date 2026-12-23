package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/**
 * What a deputy may answer an item with. RETRY_START: the refused start is tried again.
 * OFFER_REWORK: the rework is offered again; after ROUND_LIMIT it grants exactly one more reading.
 * RETURN_TO_WORKING: the issue stands in its last working state still, and its work there is
 * offered again; after UNPUSHED the same task goes on with the work it left, with every issue it
 * worked, and after FAILED too the same task goes on where it left commits. LEAVE: the item is left
 * to the person. A request holds it, so it is a closed list here.
 */
public enum DeputyAnswer {
    /** RETRY_START. */
    RETRY_START("RETRY_START"),
    /** OFFER_REWORK. */
    OFFER_REWORK("OFFER_REWORK"),
    /** RETURN_TO_WORKING. */
    RETURN_TO_WORKING("RETURN_TO_WORKING"),
    /** LEAVE. */
    LEAVE("LEAVE");
    private final String text;

    DeputyAnswer(final String text) {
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
    public static @Nullable DeputyAnswer of(final String text) {
        for (final DeputyAnswer each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
