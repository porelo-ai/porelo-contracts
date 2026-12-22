package org.fuin.porelo.contracts.daemon.clearance;

/**
 * What became of a blocked connection.
 *
 * <p>- `allow`: Allow this destination from now on. - `deny`: Leave it blocked. - `timeout`: No
 * answer arrived in time. Treated as deny, but recorded differently. - `withdrawn`: A withdrawal of
 * the destination's name overtook its allow, which then applied nothing; the destination is asked
 * about again when it comes back.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class VerdictWord {
    /** allow. */
    public static final String ALLOW = "allow";

    /** deny. */
    public static final String DENY = "deny";

    /** timeout. */
    public static final String TIMEOUT = "timeout";

    /** withdrawn. */
    public static final String WITHDRAWN = "withdrawn";

    private VerdictWord() {
        throw new UnsupportedOperationException("Utility class");
    }
}
