package org.fuin.porelo.contracts.daemon.common;

/**
 * Whether a task's work counts as built.
 *
 * <p>One of `pending`, `success`, `failure`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class TaskBuilt {
    /** pending. */
    public static final String PENDING = "pending";

    /** success. */
    public static final String SUCCESS = "success";

    /** failure. */
    public static final String FAILURE = "failure";

    private TaskBuilt() {
        throw new UnsupportedOperationException("Utility class");
    }
}
