package org.fuin.porelo.contracts.planner;

/**
 * What became of a report. STOPPED: the task is stopped and its issues ask the person.
 * PERSON_ASKED: this answer stops no task, either because the plan's stops of this hour are used up
 * and the task works on, or because its stop is still pending or held; its issues ask the person.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class ReportOutcome {
    /** STOPPED. */
    public static final String STOPPED = "STOPPED";

    /** PERSON_ASKED. */
    public static final String PERSON_ASKED = "PERSON_ASKED";

    private ReportOutcome() {
        throw new UnsupportedOperationException("Utility class");
    }
}
