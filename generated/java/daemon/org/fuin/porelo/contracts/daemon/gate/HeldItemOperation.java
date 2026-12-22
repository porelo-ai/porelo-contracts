package org.fuin.porelo.contracts.daemon.gate;

/**
 * What a held item does where it goes.
 *
 * <p>One of `comment`, `reply`, `resolve`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class HeldItemOperation {
    /** comment. */
    public static final String COMMENT = "comment";

    /** reply. */
    public static final String REPLY = "reply";

    /** resolve. */
    public static final String RESOLVE = "resolve";

    private HeldItemOperation() {
        throw new UnsupportedOperationException("Utility class");
    }
}
