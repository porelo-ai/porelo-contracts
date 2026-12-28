package org.fuin.porelo.contracts.daemon.setup;

/**
 * What --undo names.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class Undoable {
    /** firewall. */
    public static final String FIREWALL = "firewall";

    /** ssh. */
    public static final String SSH = "ssh";

    private Undoable() {
        throw new UnsupportedOperationException("Utility class");
    }
}
