package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * Where a listed start stands.
 *
 * <p>- `STARTING`: It is under way. - `FAILED`: It ended without success. reason and detail say
 * why; its task may be there all the same.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class RunningStartState {
    /** STARTING. */
    public static final String STARTING = "STARTING";

    /** FAILED. */
    public static final String FAILED = "FAILED";

    private RunningStartState() {
        throw new UnsupportedOperationException("Utility class");
    }
}
