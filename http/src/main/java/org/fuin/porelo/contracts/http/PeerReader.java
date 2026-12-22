package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.channels.SocketChannel;

/** Reads a connected socket's credentials, refusing if they cannot be established. */
@FunctionalInterface
public interface PeerReader {

    /**
     * Reads this connection's peer.
     *
     * @param channel The connection.
     * @return The peer.
     * @throws IOException If the kernel does not say who it is.
     */
    Peer read(SocketChannel channel) throws IOException;
}
