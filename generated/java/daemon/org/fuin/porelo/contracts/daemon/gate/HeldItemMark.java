package org.fuin.porelo.contracts.daemon.gate;

/**
 * What Porelo says of who sent a held item.
 *
 * <p>One of `unsigned`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class HeldItemMark {
    /** unsigned. */
    public static final String UNSIGNED = "unsigned";

    private HeldItemMark() {
        throw new UnsupportedOperationException("Utility class");
    }
}
