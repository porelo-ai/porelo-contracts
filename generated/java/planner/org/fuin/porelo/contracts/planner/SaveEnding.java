package org.fuin.porelo.contracts.planner;

/**
 * How a save or a command of it ended, by one name everywhere. SAVED stands at the tracker. REFUSED
 * was refused before it wrote anything. NOT_SENT was not sent: it waits for the commands before it,
 * or for the tracker, and is sent by the planner, or with the save it waits in. UNKNOWN may have
 * been written: the tracker did not say, and the planner reads the board again to tell, so it is
 * never told as not saved. NEEDLESS wrote nothing, since the board shows it already or a later
 * change replaced it. HELD waits for a person to decide. A reader treats a name it does not know as
 * none.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class SaveEnding {
    /** SAVED. */
    public static final String SAVED = "SAVED";

    /** REFUSED. */
    public static final String REFUSED = "REFUSED";

    /** NOT_SENT. */
    public static final String NOT_SENT = "NOT_SENT";

    /** UNKNOWN. */
    public static final String UNKNOWN = "UNKNOWN";

    /** NEEDLESS. */
    public static final String NEEDLESS = "NEEDLESS";

    /** HELD. */
    public static final String HELD = "HELD";

    private SaveEnding() {
        throw new UnsupportedOperationException("Utility class");
    }
}
