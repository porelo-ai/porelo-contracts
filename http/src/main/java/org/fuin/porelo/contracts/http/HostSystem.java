package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/** The systems a server can hold its socket for one account on. */
enum HostSystem {
    LINUX(106),
    // The JDK keeps two bytes of the kernel's 104 back, as it does of the 108 elsewhere.
    MACOS(102),
    WINDOWS(106);

    /** The most bytes of a socket's path. */
    final int longestPath;

    HostSystem(final int longestPath) {
        this.longestPath = longestPath;
    }

    /**
     * Gives the system this program runs on.
     *
     * @return The system.
     * @throws IOException If a socket cannot be held for one account on it.
     */
    static HostSystem here() throws IOException {
        return of(System.getProperty("os.name", ""));
    }

    static HostSystem of(final String name) throws IOException {
        if (name.equals("Linux")) {
            return LINUX;
        }
        if (name.startsWith("Mac OS X")) {
            return MACOS;
        }
        if (name.startsWith("Windows")) {
            return WINDOWS;
        }
        throw new IOException("A socket cannot be kept to its owner on the system '" + name + "'");
    }

    /** Refuses a path the kernel would not take, before anything is made for it. */
    void refuseTooLong(final Path socket) throws IOException {
        final int length = socket.toString().getBytes(StandardCharsets.UTF_8).length;
        if (length > longestPath) {
            throw new IOException(
                    "The socket's path has "
                            + length
                            + " bytes, and this system takes at most "
                            + longestPath);
        }
    }

    /** Gives what keeps a socket to its owner here. */
    SocketGuard guard() {
        return switch (this) {
            case LINUX -> new PosixSocketGuard(SocketDirectory::ownUser, SocketDirectory::ownerOf);
            case MACOS ->
                    new PosixSocketGuard(SocketDirectory::ownUserByAFile, SocketDirectory::ownerOf);
            case WINDOWS -> new WindowsSocketGuard(new WindowsCalls());
        };
    }
}
