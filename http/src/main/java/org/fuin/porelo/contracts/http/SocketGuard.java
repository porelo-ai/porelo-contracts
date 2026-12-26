package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.attribute.UserPrincipal;
import org.jspecify.annotations.Nullable;

/** Keeps a server's socket to the account the server runs as, in the way of one system. */
interface SocketGuard {

    /**
     * Makes and judges the socket's directory and clears the socket's place.
     *
     * @param socket The socket about to be bound.
     * @return The directory's owner, which is this account.
     * @throws IOException If the directory is not fit, or the place is taken.
     */
    UserPrincipal prepare(Path socket) throws IOException;

    /**
     * Makes a bound socket the owner's alone, before a connection is taken.
     *
     * @param socket The socket.
     * @throws IOException If it cannot be.
     */
    void keepToTheOwner(Path socket) throws IOException;

    /**
     * Tells one file at the socket's path from another that comes to stand there.
     *
     * @param socket The socket.
     * @return The file's mark, or {@code null} where the system gives none.
     * @throws IOException If nothing stands there.
     */
    @Nullable Object fileAt(Path socket) throws IOException;

    /**
     * Gives what says whether a connection is of the owner.
     *
     * @param socket The bound socket, already the owner's alone.
     * @param owner The owner, as {@link #prepare} gave it.
     * @return The reader.
     * @throws IOException If the socket cannot be read.
     */
    PeerReader peers(Path socket, UserPrincipal owner) throws IOException;
}
