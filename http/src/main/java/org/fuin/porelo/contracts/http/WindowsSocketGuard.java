package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.UserPrincipal;
import org.jspecify.annotations.Nullable;

/**
 * Windows: access lists that name this account alone keep others out. The list of the socket's own
 * file decides, since Windows lets an account pass a closed folder whose path it knows. Windows
 * does not say who calls, so both lists are read again at each connection.
 *
 * @param windows What Windows is asked.
 */
record WindowsSocketGuard(WindowsFiles windows) implements SocketGuard {

    /** The kind of special file a Unix socket is. */
    static final int SOCKET = 0x80000023;

    /**
     * What tells a file from every other one.
     *
     * @param volume The volume it lies on.
     * @param number Its number there.
     */
    private record Mark(int volume, long number) {}

    @Override
    public UserPrincipal prepare(final Path socket) throws IOException {
        final String own = windows.ownSid();
        final Path folder = folderOf(socket);
        refuseForeignAbove(folder, own);
        makeMissing(folder, own);
        // Again, now that every folder exists: one put there meanwhile is judged too.
        refuseForeignAbove(folder, own);
        final WindowsFiles.Found found = there(folder, "The socket directory");
        if (!found.folder() || found.link() != 0) {
            throw new IOException("The socket directory must be a folder and no link");
        }
        if (!found.access().owner().equals(own)) {
            throw new IOException("The socket directory must belong to this account");
        }
        // Refused, not repaired: who opened it under another list keeps the rights it gave.
        if (!found.access().isOnlyOf(own, WindowsAccess.INHERITED_BELOW)) {
            throw new IOException(
                    "The socket directory's access list must name this account alone, with full"
                            + " control that files and folders below inherit");
        }
        // A drive letter can stand for a folder elsewhere or on another machine.
        final Path real = folder.toRealPath();
        refuseForeignAbove(real, own);
        clear(socket);
        return Files.getOwner(folder, LinkOption.NOFOLLOW_LINKS);
    }

    /** One text for the owner and the one entry, with nothing taken over from above. */
    private static String onlyOf(final String sid, final boolean folder) {
        return "O:" + sid + "D:P(A;" + (folder ? "OICI" : "") + ";FA;;;" + sid + ")";
    }

    /** Folds the dots as Windows does before it opens a path. */
    private static Path folderOf(final Path socket) throws IOException {
        return SocketDirectory.directoryOf(socket).normalize();
    }

    private void refuseForeignAbove(final Path folder, final String own) throws IOException {
        final Path root = folder.getRoot();
        if (root == null || !root.toString().matches("[A-Za-z]:\\\\")) {
            throw new IOException("The socket directory must lie on a drive of this computer");
        }
        for (Path each = folder.getParent(); each != null; each = each.getParent()) {
            final WindowsFiles.Found found = windows.look(each);
            if (found == null) {
                continue;
            }
            if (!found.folder() || found.link() != 0) {
                throw new IOException(
                        "A directory on the way to the socket must be a folder and no link");
            }
            if (!found.access().staysWith(own)) {
                throw new IOException(
                        "Others may delete, rename or take over a directory above the socket's");
            }
        }
    }

    private void makeMissing(final Path folder, final String own) throws IOException {
        if (windows.look(folder) != null) {
            return;
        }
        final Path above = folder.getParent();
        if (above == null) {
            throw new IOException("The drive of the socket directory does not exist");
        }
        makeMissing(above, own);
        windows.makeFolder(folder, onlyOf(own, true));
    }

    private void clear(final Path socket) throws IOException {
        final WindowsFiles.Found found = windows.look(socket.toAbsolutePath().normalize());
        if (found == null) {
            return;
        }
        if (found.folder() || found.link() != SOCKET) {
            throw new IOException("What stands at the socket's path is no socket");
        }
        SocketDirectory.refuseIfServed(socket);
        Files.deleteIfExists(socket);
    }

    @Override
    public void keepToTheOwner(final Path socket) throws IOException {
        final String own = windows.ownSid();
        final Path file = socket.toAbsolutePath().normalize();
        // The owner too: an administrator's new files can belong to the administrators.
        windows.set(file, onlyOf(own, false));
        if (!bothAreOnlyOf(own, file)) {
            throw new IOException("The socket is not this account's alone");
        }
    }

    @Override
    public Object fileAt(final Path socket) throws IOException {
        return mark(there(socket.toAbsolutePath().normalize(), "The socket"));
    }

    @Override
    public PeerReader peers(final Path socket, final UserPrincipal owner) throws IOException {
        final String own = windows.ownSid();
        final Path file = socket.toAbsolutePath().normalize();
        final Mark made = mark(there(file, "The socket"));
        return channel ->
                new Peer(
                        -1,
                        -1,
                        made.equals(mark(there(file, "The socket"))) && bothAreOnlyOf(own, file));
    }

    private boolean bothAreOnlyOf(final String own, final Path file) throws IOException {
        final WindowsFiles.Found socket = there(file, "The socket");
        final WindowsFiles.Found folder = there(folderOf(file), "The socket directory");
        return socket.link() == SOCKET
                && socket.access().isOnlyOf(own, 0)
                && folder.folder()
                && folder.link() == 0
                && folder.access().isOnlyOf(own, WindowsAccess.INHERITED_BELOW);
    }

    private WindowsFiles.Found there(final Path path, final String what) throws IOException {
        final WindowsFiles.@Nullable Found found = windows.look(path);
        if (found == null) {
            throw new IOException(what + " is gone");
        }
        return found;
    }

    private static Mark mark(final WindowsFiles.Found found) {
        return new Mark(found.volume(), found.number());
    }
}
