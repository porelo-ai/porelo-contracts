package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * What became of a StopStart.
 *
 * <p>- `STOPPED`: The start is ended, and it is in List no more. - `ALREADY_OVER`: Nothing was
 * under way by that id: the start succeeded, failed or was stopped before, or the id is unknown. A
 * failed one stays in List. - `NOT_STOPPED`: It could not be ended. detail says why, and the start
 * is still in List.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class StopStartOutcome {
    /** STOPPED. */
    public static final String STOPPED = "STOPPED";

    /** ALREADY_OVER. */
    public static final String ALREADY_OVER = "ALREADY_OVER";

    /** NOT_STOPPED. */
    public static final String NOT_STOPPED = "NOT_STOPPED";

    private StopStartOutcome() {
        throw new UnsupportedOperationException("Utility class");
    }
}
