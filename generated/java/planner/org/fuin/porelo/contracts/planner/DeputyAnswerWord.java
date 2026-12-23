package org.fuin.porelo.contracts.planner;

/**
 * A DeputyAnswer as the planner's answers name it, or one a later planner adds.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class DeputyAnswerWord {
    /** RETRY_START. */
    public static final String RETRY_START = "RETRY_START";

    /** OFFER_REWORK. */
    public static final String OFFER_REWORK = "OFFER_REWORK";

    /** RETURN_TO_WORKING. */
    public static final String RETURN_TO_WORKING = "RETURN_TO_WORKING";

    /** LEAVE. */
    public static final String LEAVE = "LEAVE";

    private DeputyAnswerWord() {
        throw new UnsupportedOperationException("Utility class");
    }
}
