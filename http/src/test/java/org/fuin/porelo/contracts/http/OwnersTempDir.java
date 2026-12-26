package org.fuin.porelo.contracts.http;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.extension.AnnotatedElementContext;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.io.TempDirFactory;

/**
 * Gives a test a directory a socket may stand in; Windows' own temporary ones have a wider list.
 */
public final class OwnersTempDir implements TempDirFactory {

    @Override
    public Path createTempDirectory(
            final AnnotatedElementContext element, final ExtensionContext context)
            throws Exception {
        final Path made = Files.createTempDirectory("junit-");
        if (HostSystem.here() != HostSystem.WINDOWS) {
            return made;
        }
        final WindowsCalls windows = new WindowsCalls();
        final Path closed = made.resolve("d");
        windows.makeFolder(closed, alone(windows.ownSid()));
        return closed;
    }

    /** The list of a folder that is one account's alone. */
    static String alone(final String sid) {
        return "O:" + sid + "D:P(A;OICI;FA;;;" + sid + ")";
    }
}
