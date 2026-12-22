package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * What an agent's screen says about waiting for a person. See Task.screen.
 *
 * <p>One of `WAITING`, `NOT_WAITING`, `UNDECLARED`, `UNSEEN`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class ScreenState {
    /** WAITING. */
    public static final String WAITING = "WAITING";

    /** NOT_WAITING. */
    public static final String NOT_WAITING = "NOT_WAITING";

    /** UNDECLARED. */
    public static final String UNDECLARED = "UNDECLARED";

    /** UNSEEN. */
    public static final String UNSEEN = "UNSEEN";

    private ScreenState() {
        throw new UnsupportedOperationException("Utility class");
    }
}
