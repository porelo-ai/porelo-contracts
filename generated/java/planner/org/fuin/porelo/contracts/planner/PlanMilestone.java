package org.fuin.porelo.contracts.planner;

/**
 * The words of PlanMilestone.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class PlanMilestone {
    /** JOINED. */
    public static final String JOINED = "JOINED";

    /** TASK_STARTED. */
    public static final String TASK_STARTED = "TASK_STARTED";

    /** WORK_AT_GATE. */
    public static final String WORK_AT_GATE = "WORK_AT_GATE";

    /** WORK_LANDED. */
    public static final String WORK_LANDED = "WORK_LANDED";

    /** BUILT. */
    public static final String BUILT = "BUILT";

    private PlanMilestone() {
        throw new UnsupportedOperationException("Utility class");
    }
}
