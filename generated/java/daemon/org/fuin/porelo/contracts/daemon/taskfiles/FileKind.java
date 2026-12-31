package org.fuin.porelo.contracts.daemon.taskfiles;

/**
 * What stands at a path that is no plain file.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class FileKind {
    /** FOLDER. */
    public static final String FOLDER = "FOLDER";

    /** PIPE. */
    public static final String PIPE = "PIPE";

    /** SOCKET. */
    public static final String SOCKET = "SOCKET";

    /** DEVICE. */
    public static final String DEVICE = "DEVICE";

    /** OTHER. */
    public static final String OTHER = "OTHER";

    private FileKind() {
        throw new UnsupportedOperationException("Utility class");
    }
}
