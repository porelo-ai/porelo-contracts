package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * What became of a Stop or a Remove.
 *
 * <p>One enumeration serves both because one enumeration implements both. A client should render
 * every value it can receive: a refusal is the interesting outcome, not an error case.
 *
 * <p>- `NOT_A_TASK`: Stop: the name is not one Porelo created. Nothing was touched. -
 * `NOTHING_TO_STOP`: Stop: no container and no helpers by that name. - `STOPPED`: Stop: the
 * container is down and the helpers are gone. - `HOLDS_WORK`: Stop: refused, because the task holds
 * commits that never reached the gate. work says what. Re-ask Remove with force to discard it, or
 * with rescue to push it into the mirror first. - `NOTHING_KNOWS`: Stop: nothing could say whether
 * there was work, so it was not removed. - `RESCUE_NEEDS_IT_RUNNING`: Stop: rescue was asked for,
 * but the container is already down and cannot be read. - `RESCUE_FAILED`: Stop: rescue was
 * attempted and failed. detail says why. Nothing was removed. - `REMOVED`: Remove: the container
 * was removed and its helpers were already gone. - `STILL_RUNNING`: Remove: refused because the
 * task is running. Stop it, or ask again with force.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class Outcome {
    /** NOT_A_TASK. */
    public static final String NOT_A_TASK = "NOT_A_TASK";

    /** NOTHING_TO_STOP. */
    public static final String NOTHING_TO_STOP = "NOTHING_TO_STOP";

    /** STOPPED. */
    public static final String STOPPED = "STOPPED";

    /** HOLDS_WORK. */
    public static final String HOLDS_WORK = "HOLDS_WORK";

    /** NOTHING_KNOWS. */
    public static final String NOTHING_KNOWS = "NOTHING_KNOWS";

    /** RESCUE_NEEDS_IT_RUNNING. */
    public static final String RESCUE_NEEDS_IT_RUNNING = "RESCUE_NEEDS_IT_RUNNING";

    /** RESCUE_FAILED. */
    public static final String RESCUE_FAILED = "RESCUE_FAILED";

    /** REMOVED. */
    public static final String REMOVED = "REMOVED";

    /** STILL_RUNNING. */
    public static final String STILL_RUNNING = "STILL_RUNNING";

    private Outcome() {
        throw new UnsupportedOperationException("Utility class");
    }
}
