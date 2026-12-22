package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * What Start would do to one task, answered before anybody presses it.
 *
 * <p>An interface names its action by this and shows a refusal as unavailable with its reason,
 * rather than letting somebody find out by pressing. Answered per task in List and Watch rather
 * than by a call per row: an interface drawing forty tiles would otherwise ask forty times for
 * something the listing already knew.
 *
 * <p>Distinct from StartOutcome, which answers "can work begin in this PROJECT at all" - agent,
 * provider, credential. This answers "what happens to THIS task". A client MUST render a value it
 * does not know rather than failing on it; this enumeration will gain entries.
 *
 * <p>- `CREATE`: Nothing exists under this name. Start creates the container and starts it. -
 * `RESUME`: It exists and is stopped. Start brings it back with the workspace, the branch and the
 * uncommitted changes it already has. - `RUNNING`: It is already running: its container is up and
 * its agent's run still goes on, or the run has ended in a task that is not UNATTENDED and the
 * start gave no prompt. Start refuses rather than starting a second one; Attach is what somebody
 * wants. - `NEEDS_VAULT`: It would be resumed, but the gate token it has to come back holding is in
 * a vault that is locked. The per-task face of StartOutcome's VAULT_LOCKED, and for the same
 * reason: the one thing that helps is unlocking, so an interface offers that instead of reporting a
 * failure. - `SUPERSEDED_NAME`: Its name carries a run id from before one container per task, so
 * nothing maps it to a task and nothing starts it. Remove is what applies. 'startDetail' names the
 * task it belonged to. - `PREDATES_RESTART`: It was started before this machine restarted. Its
 * sockets were under the runtime directory, which the system clears on restart, and the container
 * is bound to one of them, so Start refuses. The workspace is still inside the container:
 * 'startDetail' says how to copy it out before Remove. - `NOT_READY`: Something not specific to
 * this task is in the way - project file, agent, provider or credential. 'startDetail' carries the
 * StartOutcome value naming which. - `RERUN`: Its container was up and its agent's run had ended.
 * Start ran the agent again in it, continuing its session: with the prompt given or, for an
 * UNATTENDED task given none, with Porelo's line to read its inbox. Only on Start's reply, never as
 * a task's startAction.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class StartAction {
    /** CREATE. */
    public static final String CREATE = "CREATE";

    /** RESUME. */
    public static final String RESUME = "RESUME";

    /** RUNNING. */
    public static final String RUNNING = "RUNNING";

    /** NEEDS_VAULT. */
    public static final String NEEDS_VAULT = "NEEDS_VAULT";

    /** SUPERSEDED_NAME. */
    public static final String SUPERSEDED_NAME = "SUPERSEDED_NAME";

    /** PREDATES_RESTART. */
    public static final String PREDATES_RESTART = "PREDATES_RESTART";

    /** NOT_READY. */
    public static final String NOT_READY = "NOT_READY";

    /** RERUN. */
    public static final String RERUN = "RERUN";

    private StartAction() {
        throw new UnsupportedOperationException("Utility class");
    }
}
