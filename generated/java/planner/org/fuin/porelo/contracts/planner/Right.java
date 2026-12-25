package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/**
 * What a task may do. All but decide and plan are Porelo's fixed words, as its Start takes them:
 * the actions at its place (push, reply, openThreads, resolveThreads), the rights of its own
 * endpoint (start, stop, done, report) and the one judgment, reject. What each of these allows is
 * Porelo's to say. decide is the planner's own, the right of a plan's deputy: a task that holds it
 * reads, answers and reports in its plan, as `x-needs-right` names it at an operation. plan is the
 * planner's own too, the right of a plan's assistant: a task that holds it changes the inputs of
 * its own running plan and splits its stories, and is refused every other operation that writes.
 * Porelo is never sent either.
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
    REJECT("reject"),
    /** decide. */
    DECIDE("decide"),
    /** plan. */
    PLAN("plan");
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
