package org.fuin.porelo.contracts.daemon.egress;

/**
 * Which of the four questions a ReachRow answers.
 *
 * <p>- `REACH`: What a task can connect to. - `HOLD`: What a task has in its hands. - `SPEND`: What
 * a task can use up. - `PRODUCE`: What a task can leave behind.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class ReachPart {
    /** REACH. */
    public static final String REACH = "REACH";

    /** HOLD. */
    public static final String HOLD = "HOLD";

    /** SPEND. */
    public static final String SPEND = "SPEND";

    /** PRODUCE. */
    public static final String PRODUCE = "PRODUCE";

    private ReachPart() {
        throw new UnsupportedOperationException("Utility class");
    }
}
