package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * What the work in a task is doing, as against what its container is doing.
 *
 * <p>"running" answers the container's question. This answers the one an operator has, and they are
 * not the same: a task blocked on a question nobody saw and a task grinding through a build are
 * both running: true, and that difference is the one that costs an afternoon.
 *
 * <p>- `DONE`: The agent declared completion through its own task socket. Its container is stopped,
 * or its observed activity is IDLE. No waiting reason is added. A later start clears the
 * declaration. - `DEAD`: Its container is not up. Stopped, finished or dead - all three are gone. -
 * `WAITING`: Waiting for a person to answer something, said by the thing that asked rather than
 * guessed from how long it has been quiet. waitingFor says what about. - `WORKING`: Producing
 * output; for an attached agent that declares its rest, its screen shows it not at rest. - `IDLE`:
 * Up and quiet, with no recorded question for a person. This does not mean "waiting for a message";
 * silence cannot say that. inboxWaiting counts what is waiting, for a client to interpret. -
 * `AT_REST`: Up and attached, and its agent's screen shows it at rest at its prompt, by the agent's
 * own declaration of what rest looks like, on two looks at least 1.5 s apart. Not IDLE, which is
 * inferred from a quiet log. An agent that declares no rest stays UNKNOWN; a question to a person
 * on its screen is never read as rest. - `ENDED`: Up, and its agent's run has ended - finished, or
 * stopped by an error its agent read from its own output. agentEnded says how. Neither working nor
 * idle: nothing will happen any more on its own. - `UNKNOWN`: Up, and nothing on this side can see
 * what it is doing - a task somebody attached a terminal to writes its work to that terminal. Its
 * own value rather than "idle", because a state that is silently wrong is worse than one that says
 * it does not know.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class Activity {
    /** DONE. */
    public static final String DONE = "DONE";

    /** DEAD. */
    public static final String DEAD = "DEAD";

    /** WAITING. */
    public static final String WAITING = "WAITING";

    /** WORKING. */
    public static final String WORKING = "WORKING";

    /** IDLE. */
    public static final String IDLE = "IDLE";

    /** AT_REST. */
    public static final String AT_REST = "AT_REST";

    /** ENDED. */
    public static final String ENDED = "ENDED";

    /** UNKNOWN. */
    public static final String UNKNOWN = "UNKNOWN";

    private Activity() {
        throw new UnsupportedOperationException("Utility class");
    }
}
