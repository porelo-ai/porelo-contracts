package org.fuin.porelo.contracts.daemon.common;

/**
 * A right a task holds, as an answer names it: one of Right's words, or one a later daemon adds.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class HeldRight {
    /** push. */
    public static final String PUSH = "push";

    /** reply. */
    public static final String REPLY = "reply";

    /** openThreads. */
    public static final String OPEN_THREADS = "openThreads";

    /** resolveThreads. */
    public static final String RESOLVE_THREADS = "resolveThreads";

    /** start. */
    public static final String START = "start";

    /** stop. */
    public static final String STOP = "stop";

    /** done. */
    public static final String DONE = "done";

    /** report. */
    public static final String REPORT = "report";

    /** reject. */
    public static final String REJECT = "reject";

    private HeldRight() {
        throw new UnsupportedOperationException("Utility class");
    }
}
