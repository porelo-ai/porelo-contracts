package org.fuin.porelo.contracts.daemon.egress;

/**
 * What became of widening a running task.
 *
 * <p>- `WIDENED`: Applied to the running task. With RUN_AND_PROJECT, detail names the project file
 * and holds the egress section a person writes into it; persisted is always false. - `NARROWED`:
 * NarrowTask: taken back from the running task. - `PREVIEWED`: What it would do, having changed
 * nothing. - `NO_CHANGE`: Every name was already granted to this run. - `NOT_RUNNING`: No such
 * task, or it is not up. Nothing can be changed in a container that is gone. - `REFUSED_BY_CLASS`:
 * The project is offline, so its tasks reach nothing and this is not a way around that. -
 * `REFUSED_NAME`: A name asked for is refused for this task - by its agent, its project or its
 * repository - and a widening does not take a refusal back. Nothing was changed; detail names it
 * and who refused. - `NO_PROJECT_FILE`: The run WAS changed, and no section for the project file
 * can be said: nothing knows where it is, or the change would not read there. Not a failure: the
 * task can now reach the host, and detail says why. - `FAILED`: The run could not be widened at
 * all. detail says why.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class WidenOutcome {
    /** WIDENED. */
    public static final String WIDENED = "WIDENED";

    /** NARROWED. */
    public static final String NARROWED = "NARROWED";

    /** PREVIEWED. */
    public static final String PREVIEWED = "PREVIEWED";

    /** NO_CHANGE. */
    public static final String NO_CHANGE = "NO_CHANGE";

    /** NOT_RUNNING. */
    public static final String NOT_RUNNING = "NOT_RUNNING";

    /** REFUSED_BY_CLASS. */
    public static final String REFUSED_BY_CLASS = "REFUSED_BY_CLASS";

    /** REFUSED_NAME. */
    public static final String REFUSED_NAME = "REFUSED_NAME";

    /** NO_PROJECT_FILE. */
    public static final String NO_PROJECT_FILE = "NO_PROJECT_FILE";

    /** FAILED. */
    public static final String FAILED = "FAILED";

    private WidenOutcome() {
        throw new UnsupportedOperationException("Utility class");
    }
}
