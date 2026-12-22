package org.fuin.porelo.contracts.daemon.gate;

/**
 * How a project instance reads review comments.
 *
 * <p>One of `EXTENDED`, `TRUSTED`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class AdapterInstanceComments {
    /** EXTENDED. */
    public static final String EXTENDED = "EXTENDED";

    /** TRUSTED. */
    public static final String TRUSTED = "TRUSTED";

    private AdapterInstanceComments() {
        throw new UnsupportedOperationException("Utility class");
    }
}
