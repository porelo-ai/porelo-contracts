package org.fuin.porelo.contracts.daemon.gate;

/**
 * What became of a released item that did not arrive.
 *
 * <p>One of `refused`, `unknown`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class HeldItemUndeliveredOutcome {
    /** refused. */
    public static final String REFUSED = "refused";

    /** unknown. */
    public static final String UNKNOWN = "unknown";

    private HeldItemUndeliveredOutcome() {
        throw new UnsupportedOperationException("Utility class");
    }
}
