package org.fuin.porelo.contracts.daemon.gate;

/**
 * Why a side's file comes without its content.
 *
 * <p>One of `tooLarge`, `notARegularFile`, `commitGone`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class HeldItemFileWithheld {
    /** tooLarge. */
    public static final String TOO_LARGE = "tooLarge";

    /** notARegularFile. */
    public static final String NOT_AREGULAR_FILE = "notARegularFile";

    /** commitGone. */
    public static final String COMMIT_GONE = "commitGone";

    private HeldItemFileWithheld() {
        throw new UnsupportedOperationException("Utility class");
    }
}
