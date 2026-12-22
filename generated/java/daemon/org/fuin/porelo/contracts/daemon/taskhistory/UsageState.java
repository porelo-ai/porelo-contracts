package org.fuin.porelo.contracts.daemon.taskhistory;

/**
 * Whether there is a usage record, and whether it reads.
 *
 * <p>One of `available`, `absent`, `unreadable`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class UsageState {
    /** available. */
    public static final String AVAILABLE = "available";

    /** absent. */
    public static final String ABSENT = "absent";

    /** unreadable. */
    public static final String UNREADABLE = "unreadable";

    private UsageState() {
        throw new UnsupportedOperationException("Utility class");
    }
}
