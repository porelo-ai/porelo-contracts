package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.channels.ServerSocketChannel;

/** Opens the server's Unix socket, for a program that labels it as it is created. */
@FunctionalInterface
public interface ChannelOpener {

    /**
     * Opens the channel, not bound yet.
     *
     * @return The channel.
     * @throws IOException If it cannot be opened.
     */
    ServerSocketChannel open() throws IOException;
}
