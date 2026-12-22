package org.fuin.porelo.contracts.daemon.common;

/**
 * How a subtree's address was found.
 *
 * <p>One of `remote`, `kept`, `project`, `made`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class SubtreeAddressFrom {
    /** remote. */
    public static final String REMOTE = "remote";

    /** kept. */
    public static final String KEPT = "kept";

    /** project. */
    public static final String PROJECT = "project";

    /** made. */
    public static final String MADE = "made";

    private SubtreeAddressFrom() {
        throw new UnsupportedOperationException("Utility class");
    }
}
