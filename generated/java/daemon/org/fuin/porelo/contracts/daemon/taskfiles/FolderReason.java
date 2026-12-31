package org.fuin.porelo.contracts.daemon.taskfiles;

/**
 * Why a folder is not read: it is not there, is no folder, the account cannot open it, or, for
 * Checkout, git takes it for no repository of this account.
 *
 * <p>One of `NOT_THERE`, `NO_FOLDER`, `NO_ACCESS`, `NO_CHECKOUT`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class FolderReason {
    /** NOT_THERE. */
    public static final String NOT_THERE = "NOT_THERE";

    /** NO_FOLDER. */
    public static final String NO_FOLDER = "NO_FOLDER";

    /** NO_ACCESS. */
    public static final String NO_ACCESS = "NO_ACCESS";

    /** NO_CHECKOUT. */
    public static final String NO_CHECKOUT = "NO_CHECKOUT";

    private FolderReason() {
        throw new UnsupportedOperationException("Utility class");
    }
}
