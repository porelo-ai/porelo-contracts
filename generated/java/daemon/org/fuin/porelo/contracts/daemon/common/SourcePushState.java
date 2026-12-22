package org.fuin.porelo.contracts.daemon.common;

/**
 * What a release did with one source.
 *
 * <p>One of `pushed`, `unchanged`, `refused`, `uncertain`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class SourcePushState {
    /** pushed. */
    public static final String PUSHED = "pushed";

    /** unchanged. */
    public static final String UNCHANGED = "unchanged";

    /** refused. */
    public static final String REFUSED = "refused";

    /** uncertain. */
    public static final String UNCERTAIN = "uncertain";

    private SourcePushState() {
        throw new UnsupportedOperationException("Utility class");
    }
}
