package org.fuin.porelo.contracts.daemon.gate;

/**
 * Which way a held item goes.
 *
 * <p>One of `outgoing`, `incoming`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class HeldItemDirection {
    /** outgoing. */
    public static final String OUTGOING = "outgoing";

    /** incoming. */
    public static final String INCOMING = "incoming";

    private HeldItemDirection() {
        throw new UnsupportedOperationException("Utility class");
    }
}
