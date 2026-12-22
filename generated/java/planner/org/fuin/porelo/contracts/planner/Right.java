package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/**
 * One of Porelo's fixed words for what a task may do, as its Start takes them: the actions at its
 * place (push, reply, openThreads, resolveThreads), the rights of its own endpoint (start, stop,
 * done, report) and the one judgment, reject. What each allows is Porelo's to say.
 */
public enum Right {
    /** push. */
    PUSH("push"),
    /** reply. */
    REPLY("reply"),
    /** openThreads. */
    OPEN_THREADS("openThreads"),
    /** resolveThreads. */
    RESOLVE_THREADS("resolveThreads"),
    /** start. */
    START("start"),
    /** stop. */
    STOP("stop"),
    /** done. */
    DONE("done"),
    /** report. */
    REPORT("report"),
    /** reject. */
    REJECT("reject");
    private final String text;

    Right(final String text) {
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
    public static @Nullable Right of(final String text) {
        for (final Right each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
