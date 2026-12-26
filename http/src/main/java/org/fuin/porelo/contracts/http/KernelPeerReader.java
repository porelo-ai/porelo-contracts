package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.channels.SocketChannel;
import java.nio.file.attribute.UserPrincipal;
import jdk.net.ExtendedSocketOptions;

/**
 * Reads a peer from the kernel, by {@code SO_PEERCRED}. The one class that needs the module {@code
 * jdk.net}: a client never touches it, so it loads on a runtime without that module.
 *
 * @param owner The account a peer must be of.
 */
record KernelPeerReader(UserPrincipal owner) implements PeerReader {

    @Override
    public Peer read(final SocketChannel channel) throws IOException {
        if (TrialWindows.HERE) {
            return new Peer(-1, -1, true);
        }
        final var named = channel.getOption(ExtendedSocketOptions.SO_PEERCRED);
        System.out.println("PEER the kernel names the caller: " + named.user() + ", owner " + owner);
        // The JDK gives the user by name and no number, so neither uid nor pid is known here.
        return new Peer(
                -1, -1, channel.getOption(ExtendedSocketOptions.SO_PEERCRED).user().equals(owner));
    }
}
