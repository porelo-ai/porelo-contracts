package org.fuin.porelo.contracts.daemon.egress;

/**
 * What kind of guard a ReachRow is.
 *
 * <p>- `CONTROL`: Holds even against an agent that tries to get round it. - `ACCIDENT_CATCHER`:
 * Stops the ordinary mistake and nothing more. Never render it as containment. - `NOT_BOUNDED`: A
 * path left open on purpose or by nature, named so nobody counts it as closed.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class ReachKind {
    /** CONTROL. */
    public static final String CONTROL = "CONTROL";

    /** ACCIDENT_CATCHER. */
    public static final String ACCIDENT_CATCHER = "ACCIDENT_CATCHER";

    /** NOT_BOUNDED. */
    public static final String NOT_BOUNDED = "NOT_BOUNDED";

    private ReachKind() {
        throw new UnsupportedOperationException("Utility class");
    }
}
