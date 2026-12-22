package org.fuin.porelo.contracts.daemon.egress;

/**
 * What became of a change to a project's egress.
 *
 * <p>- `CHANGED`: No longer sent: Porelo changes no project file. A change without dryRun is
 * refused with Failed. - `PREVIEWED`: What it would do, with dryRun set; entry is the egress
 * section to write. - `NO_CHANGE`: The file already says that. - `NO_SUCH_SET`: A named set is not
 * installed on this machine, so the file would name nothing real. Nothing was written; detail says
 * which. - `REFUSED_BY_CLASS`: The project's security class forbids declaring egress at all - an
 * offline project declares nothing. detail says so in the words the project reader uses. -
 * `UNREADABLE`: The project file could not be read. detail says why. - `NOT_WRITTEN`: No longer
 * sent: Porelo changes no project file.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class EgressOutcome {
    /** CHANGED. */
    public static final String CHANGED = "CHANGED";

    /** PREVIEWED. */
    public static final String PREVIEWED = "PREVIEWED";

    /** NO_CHANGE. */
    public static final String NO_CHANGE = "NO_CHANGE";

    /** NO_SUCH_SET. */
    public static final String NO_SUCH_SET = "NO_SUCH_SET";

    /** REFUSED_BY_CLASS. */
    public static final String REFUSED_BY_CLASS = "REFUSED_BY_CLASS";

    /** UNREADABLE. */
    public static final String UNREADABLE = "UNREADABLE";

    /** NOT_WRITTEN. */
    public static final String NOT_WRITTEN = "NOT_WRITTEN";

    private EgressOutcome() {
        throw new UnsupportedOperationException("Utility class");
    }
}
