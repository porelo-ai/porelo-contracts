package org.fuin.porelo.contracts.planner;

/**
 * A step of an acceptance. CHECK judges every point against the board; SAVE writes them, as one
 * save; MOVE moves the issues of the run that asked for the analysis on to its rule's done state,
 * but for those acceptAnalysis leaves where they are; STOP stops the agents and ends the analysis's
 * key stock.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class AnalysisAcceptStepName {
    /** CHECK. */
    public static final String CHECK = "CHECK";

    /** SAVE. */
    public static final String SAVE = "SAVE";

    /** MOVE. */
    public static final String MOVE = "MOVE";

    /** STOP. */
    public static final String STOP = "STOP";

    private AnalysisAcceptStepName() {
        throw new UnsupportedOperationException("Utility class");
    }
}
