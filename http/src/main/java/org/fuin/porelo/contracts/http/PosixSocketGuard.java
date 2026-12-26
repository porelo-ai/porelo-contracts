package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.UserPrincipal;
import org.jspecify.annotations.Nullable;

/**
 * Linux and macOS: modes and owners keep others out, and the kernel names who calls.
 *
 * @param ownUid Gives this account.
 * @param owners Reads the directory's owner.
 */
record PosixSocketGuard(SocketDirectory.UidReader ownUid, SocketDirectory.OwnerReader owners)
        implements SocketGuard {

    @Override
    public UserPrincipal prepare(final Path socket) throws IOException {
        return SocketDirectory.prepare(socket, ownUid, owners);
    }

    @Override
    public void keepToTheOwner(final Path socket) throws IOException {
        SocketDirectory.keepToTheOwner(socket);
    }

    @Override
    public @Nullable Object fileAt(final Path socket) throws IOException {
        return Files.readAttributes(socket, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS)
                .fileKey();
    }

    @Override
    public PeerReader peers(final Path socket, final UserPrincipal owner) {
        return new KernelPeerReader(owner);
    }
}
