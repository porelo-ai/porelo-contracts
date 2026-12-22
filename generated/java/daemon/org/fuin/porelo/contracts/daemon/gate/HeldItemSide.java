package org.fuin.porelo.contracts.daemon.gate;

/**
 * The side of a file a comment is on.
 *
 * <p>One of `old`, `new`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class HeldItemSide {
    /** old. */
    public static final String OLD = "old";

    /** new. */
    public static final String NEW = "new";

    private HeldItemSide() {
        throw new UnsupportedOperationException("Utility class");
    }
}
