package org.fuin.porelo.contracts.planner;

/**
 * What the person may do to settle a check: take the issue it names into the draft, or leave the
 * checked issue out.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class PlanDraftSettle {
    /** TAKE_IN. */
    public static final String TAKE_IN = "TAKE_IN";

    /** LEAVE_OUT. */
    public static final String LEAVE_OUT = "LEAVE_OUT";

    private PlanDraftSettle() {
        throw new UnsupportedOperationException("Utility class");
    }
}
