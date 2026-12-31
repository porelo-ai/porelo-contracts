package org.fuin.porelo.contracts.planner;

/**
 * How an analysis stands for the person, worked out by the planner alone, so that every page says
 * the same. The first that holds: RUNNING while its agents are being started or it is being
 * accepted; NOT_STARTED where it is made and no start of it is under way; READY where nothing holds
 * its acceptance (`waiting` is empty), also after a bound stopped it; STOPPED once a bound stopped
 * it, or once the task of one of its agents ended without a finished result, also while other
 * agents still work: `waiting` names that agent, `state` stays RUNNING, `stoppedBy` stays absent,
 * and extendAnalysis answers NOT_STOPPED, so analyzeAgain is the way on; QUESTION where a question
 * to the person is open, or where no agent works any more and a blocking finding waits for the
 * person; RUNNING otherwise. Points the person has not decided change nothing of it.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class AnalysisStanding {
    /** RUNNING. */
    public static final String RUNNING = "RUNNING";

    /** QUESTION. */
    public static final String QUESTION = "QUESTION";

    /** READY. */
    public static final String READY = "READY";

    /** STOPPED. */
    public static final String STOPPED = "STOPPED";

    /** NOT_STARTED. */
    public static final String NOT_STARTED = "NOT_STARTED";

    private AnalysisStanding() {
        throw new UnsupportedOperationException("Utility class");
    }
}
