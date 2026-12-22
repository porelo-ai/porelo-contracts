package org.fuin.porelo.contracts.daemon.common;

/**
 * What became of a task after a restart of the host.
 *
 * <p>One of `HELD`, `WAITING`, `BACK`, `NOT_BACK`, `PERSON`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class TaskAfterRestart {
    /** HELD. */
    public static final String HELD = "HELD";

    /** WAITING. */
    public static final String WAITING = "WAITING";

    /** BACK. */
    public static final String BACK = "BACK";

    /** NOT_BACK. */
    public static final String NOT_BACK = "NOT_BACK";

    /** PERSON. */
    public static final String PERSON = "PERSON";

    private TaskAfterRestart() {
        throw new UnsupportedOperationException("Utility class");
    }
}
