package org.fuin.porelo.contracts.daemon.common;

/**
 * How the work ended. FAILED is derived, never declared by a task.
 *
 * <p>One of `DONE`, `BLOCKED`, `FAILED`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class EndOutcome {
    /** DONE. */
    public static final String DONE = "DONE";

    /** BLOCKED. */
    public static final String BLOCKED = "BLOCKED";

    /** FAILED. */
    public static final String FAILED = "FAILED";

    private EndOutcome() {
        throw new UnsupportedOperationException("Utility class");
    }
}
