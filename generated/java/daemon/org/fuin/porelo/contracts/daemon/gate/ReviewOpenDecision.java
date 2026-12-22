package org.fuin.porelo.contracts.daemon.gate;

/**
 * What was decided about what stands at a place.
 *
 * <p>One of `OPEN`, `RETURNED`, `REJECTED`, `LANDED`, `APPROVED`, `MERGED`, `CLOSED`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class ReviewOpenDecision {
    /** OPEN. */
    public static final String OPEN = "OPEN";

    /** RETURNED. */
    public static final String RETURNED = "RETURNED";

    /** REJECTED. */
    public static final String REJECTED = "REJECTED";

    /** LANDED. */
    public static final String LANDED = "LANDED";

    /** APPROVED. */
    public static final String APPROVED = "APPROVED";

    /** MERGED. */
    public static final String MERGED = "MERGED";

    /** CLOSED. */
    public static final String CLOSED = "CLOSED";

    private ReviewOpenDecision() {
        throw new UnsupportedOperationException("Utility class");
    }
}
