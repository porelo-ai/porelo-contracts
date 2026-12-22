package org.fuin.porelo.contracts.daemon.common;

/**
 * The kind of workspace a task has.
 *
 * <p>One of `own`, `foreign`, `readOnly`, `allRepositories`, `none`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class TaskWorkspace {
    /** own. */
    public static final String OWN = "own";

    /** foreign. */
    public static final String FOREIGN = "foreign";

    /** readOnly. */
    public static final String READ_ONLY = "readOnly";

    /** allRepositories. */
    public static final String ALL_REPOSITORIES = "allRepositories";

    /** none. */
    public static final String NONE = "none";

    private TaskWorkspace() {
        throw new UnsupportedOperationException("Utility class");
    }
}
