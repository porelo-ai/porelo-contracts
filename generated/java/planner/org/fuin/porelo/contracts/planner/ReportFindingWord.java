package org.fuin.porelo.contracts.planner;

/**
 * A ReportFinding as the planner's answers name it, or one a later planner adds.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class ReportFindingWord {
    /** STALLED. */
    public static final String STALLED = "STALLED";

    /** ROUNDS_EXCEEDED. */
    public static final String ROUNDS_EXCEEDED = "ROUNDS_EXCEEDED";

    /** RULE_BROKEN. */
    public static final String RULE_BROKEN = "RULE_BROKEN";

    private ReportFindingWord() {
        throw new UnsupportedOperationException("Utility class");
    }
}
