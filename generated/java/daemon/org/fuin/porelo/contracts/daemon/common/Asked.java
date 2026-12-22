package org.fuin.porelo.contracts.daemon.common;

/**
 * Whether a finished run's last message was a question. See Task.asked.
 *
 * <p>One of `ASKED`, `DID_NOT_ASK`, `CANNOT_SAY`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class Asked {
    /** ASKED. */
    public static final String ASKED = "ASKED";

    /** DID_NOT_ASK. */
    public static final String DID_NOT_ASK = "DID_NOT_ASK";

    /** CANNOT_SAY. */
    public static final String CANNOT_SAY = "CANNOT_SAY";

    private Asked() {
        throw new UnsupportedOperationException("Utility class");
    }
}
