package org.fuin.porelo.contracts.daemon.common;

import org.jspecify.annotations.Nullable;

/**
 * What a task may do at its place and through its own endpoint: the actions push, reply,
 * openThreads and resolveThreads, the endpoint rights start, stop, done and report, and the one
 * judgment, reject.
 *
 * <p>No method answers a missing right: no caller of this interface can lack one. A task meets it
 * as the rule "RightMissing: &lt;right&gt; (&lt;act&gt;)", &lt;right&gt; a value of Right, in the
 * refusal of what it handed to its mailbox and in its gate's log for a push; a method of its own
 * endpoint that its rights lack answers MethodNotFound.
 *
 * <p>A request holds it too, so it is a closed list here.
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
