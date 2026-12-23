package org.fuin.porelo.contracts.daemon.taskcertificates;

/**
 * An OperationKind as an answer names it, or one a later daemon adds.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class OperationKindWord {
    /** tool. */
    public static final String TOOL = "tool";

    /** resource. */
    public static final String RESOURCE = "resource";

    /** prompt. */
    public static final String PROMPT = "prompt";

    /** sampling. */
    public static final String SAMPLING = "sampling";

    private OperationKindWord() {
        throw new UnsupportedOperationException("Utility class");
    }
}
