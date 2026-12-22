package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * Why a new checkout cannot be made at a place: the folder is not there or is no directory, cannot
 * be written, already holds the name, or the name is not one a checkout takes.
 *
 * <p>One of `FOLDER_MISSING`, `NOT_WRITABLE`, `NAME_TAKEN`, `NAME_REFUSED`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class CheckoutReason {
    /** FOLDER_MISSING. */
    public static final String FOLDER_MISSING = "FOLDER_MISSING";

    /** NOT_WRITABLE. */
    public static final String NOT_WRITABLE = "NOT_WRITABLE";

    /** NAME_TAKEN. */
    public static final String NAME_TAKEN = "NAME_TAKEN";

    /** NAME_REFUSED. */
    public static final String NAME_REFUSED = "NAME_REFUSED";

    private CheckoutReason() {
        throw new UnsupportedOperationException("Utility class");
    }
}
