package org.fuin.porelo.contracts.planner;

/**
 * What stands against an issue of a draft.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class PlanDraftCheckKind {
    /** NO_PLAN_FIELD. */
    public static final String NO_PLAN_FIELD = "NO_PLAN_FIELD";

    /** NOT_ON_BOARD. */
    public static final String NOT_ON_BOARD = "NOT_ON_BOARD";

    /** NOT_IN_STORY. */
    public static final String NOT_IN_STORY = "NOT_IN_STORY";

    /** NOT_IN_BACKLOG. */
    public static final String NOT_IN_BACKLOG = "NOT_IN_BACKLOG";

    /** NO_ESTIMATE. */
    public static final String NO_ESTIMATE = "NO_ESTIMATE";

    /** DEPENDENCY_OUTSIDE. */
    public static final String DEPENDENCY_OUTSIDE = "DEPENDENCY_OUTSIDE";

    /** HELD_BY_PLAN. */
    public static final String HELD_BY_PLAN = "HELD_BY_PLAN";

    /** STORY_HELD. */
    public static final String STORY_HELD = "STORY_HELD";

    /** ANALYSIS_NOT_ACCEPTED. */
    public static final String ANALYSIS_NOT_ACCEPTED = "ANALYSIS_NOT_ACCEPTED";

    /** ANALYSIS_NOT_MADE. */
    public static final String ANALYSIS_NOT_MADE = "ANALYSIS_NOT_MADE";

    private PlanDraftCheckKind() {
        throw new UnsupportedOperationException("Utility class");
    }
}
