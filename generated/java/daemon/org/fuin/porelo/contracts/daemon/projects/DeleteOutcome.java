package org.fuin.porelo.contracts.daemon.projects;

/**
 * What became of removing a project.
 *
 * <p>- `DELETED`: Everything Porelo built for it is gone. - `PREVIEWED`: What would go, having
 * removed nothing. - `HOLDS_WORK`: Refused: work reached the gate and nobody reviewed it. The same
 * name Stop uses, for the same situation, so it can read the same on a screen. - `TASKS_RUNNING`:
 * Refused: tasks are still up. - `NO_SUCH_PROJECT`: Nothing here knows that project. - `FAILED`:
 * Something could not be removed. detail says what.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class DeleteOutcome {
    /** DELETED. */
    public static final String DELETED = "DELETED";

    /** PREVIEWED. */
    public static final String PREVIEWED = "PREVIEWED";

    /** HOLDS_WORK. */
    public static final String HOLDS_WORK = "HOLDS_WORK";

    /** TASKS_RUNNING. */
    public static final String TASKS_RUNNING = "TASKS_RUNNING";

    /** NO_SUCH_PROJECT. */
    public static final String NO_SUCH_PROJECT = "NO_SUCH_PROJECT";

    /** FAILED. */
    public static final String FAILED = "FAILED";

    private DeleteOutcome() {
        throw new UnsupportedOperationException("Utility class");
    }
}
