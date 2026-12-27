package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * What a task needs a forge credential for.
 *
 * <p>One of `FETCH`, `PUSH`, `REVIEW`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class ForgeNeed {
    /** FETCH. */
    public static final String FETCH = "FETCH";

    /** PUSH. */
    public static final String PUSH = "PUSH";

    /** REVIEW. */
    public static final String REVIEW = "REVIEW";

    private ForgeNeed() {
        throw new UnsupportedOperationException("Utility class");
    }
}
