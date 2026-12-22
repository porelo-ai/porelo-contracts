package org.fuin.porelo.contracts.daemon.projects;

/**
 * What became of pulling one directory.
 *
 * <p>One of `pulling`, `pulled`, `unchanged`, `failed`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class PullSubtreesState {
    /** pulling. */
    public static final String PULLING = "pulling";

    /** pulled. */
    public static final String PULLED = "pulled";

    /** unchanged. */
    public static final String UNCHANGED = "unchanged";

    /** failed. */
    public static final String FAILED = "failed";

    private PullSubtreesState() {
        throw new UnsupportedOperationException("Utility class");
    }
}
