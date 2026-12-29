package org.fuin.porelo.contracts.adapter.ecosystem;

import org.jspecify.annotations.Nullable;

/**
 * What a value belongs to.
 *
 * <p>One of `TOOLS`, `RULES`, `VIEW`.
 *
 * <p>VIEW proposes a view of the task's virtual screen for the repository. Its key is `browser` and
 * its value `true` where the view needs a browser, else `false`. An adapter answers at most one
 * such finding, never an unknown one; none means that it recognized nothing to view. file may be
 * any file of the checkout, a source file too, with line 0 where the file's presence is the sign.
 * Resolve answers it unchanged. Of several adapters' answers `true` wins.
 */
public enum FindingPart {
    /** TOOLS. */
    TOOLS("TOOLS"),
    /** RULES. */
    RULES("RULES"),
    /** VIEW. */
    VIEW("VIEW");
    private final String text;

    FindingPart(final String text) {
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
    public static @Nullable FindingPart of(final String text) {
        for (final FindingPart each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
