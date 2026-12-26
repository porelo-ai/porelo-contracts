package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.ConnectException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.channels.SocketChannel;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.nio.file.attribute.UserPrincipal;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/** Judges and prepares the directory a server's socket stands in. */
final class SocketDirectory {

    private static final Set<PosixFilePermission> OWNER_ONLY =
            PosixFilePermissions.fromString("rwx------");

    /** The bits of a mode that say what kind of file it is. */
    private static final int KIND = 0170000;

    private static final int SOCKET = 0140000;

    /** Reads this process's uid. */
    @FunctionalInterface
    interface UidReader {
        long read() throws IOException;
    }

    /** Reads who owns the socket's directory. */
    @FunctionalInterface
    interface OwnerReader {
        UserPrincipal read(Path directory) throws IOException;
    }

    private SocketDirectory() {
        throw new UnsupportedOperationException("Utility class");
    }

    /** The kernel's owner of a directory, as the JDK names it, not following a link. */
    static UserPrincipal ownerOf(final Path directory) throws IOException {
        return Files.getOwner(directory, LinkOption.NOFOLLOW_LINKS);
    }

    /**
     * Makes the socket's directory where it is missing, judges it and every one above it, makes it
     * the owner's alone and clears the socket's place of a socket nobody listens on; anything else
     * there is refused.
     *
     * @param socket The socket about to be bound.
     * @param ownUid Gives this account.
     * @param owners Reads the directory's owner.
     * @return The directory's owner, which is this account.
     * @throws IOException If the directory is not fit, or the place is taken.
     */
    static UserPrincipal prepare(
            final Path socket, final UidReader ownUid, final OwnerReader owners)
            throws IOException {
        final Path parent = directoryOf(socket);
        final long uid = ownUid.read();
        refuseForeignAbove(parent, uid);
        Files.createDirectories(parent, PosixFilePermissions.asFileAttribute(OWNER_ONLY));
        // Again, now that every directory exists: one put there meanwhile is judged too.
        refuseForeignAbove(parent, uid);
        if (Files.isSymbolicLink(parent)) {
            throw new IOException("The socket directory must not be a symbolic link");
        }
        final Object found = Files.getAttribute(parent, "unix:uid", LinkOption.NOFOLLOW_LINKS);
        if (Integer.toUnsignedLong(((Number) found).intValue()) != uid) {
            throw new IOException("The socket directory must belong to this uid");
        }
        final UserPrincipal owner = owners.read(parent);
        Files.setPosixFilePermissions(parent, OWNER_ONLY);
        if (Files.isSymbolicLink(socket)) {
            throw new IOException("The socket must not be a symbolic link");
        }
        refuseToStealFrom(socket);
        Files.deleteIfExists(socket);
        return owner;
    }

    /** Makes a bound socket the owner's alone. */
    static void keepToTheOwner(final Path socket) throws IOException {
        Files.setPosixFilePermissions(socket, OWNER_ONLY);
    }

    /**
     * Gives this process's uid.
     *
     * @return The uid.
     * @throws IOException If the kernel does not say.
     */
    static long ownUser() throws IOException {
        // A nondumpable process's /proc entries can be owned by root instead of its uid.
        for (final String line : Files.readAllLines(Path.of("/proc/self/status"))) {
            if (line.startsWith("Uid:")) {
                return Long.parseLong(line.trim().split("\\s+")[1]);
            }
        }
        throw new IOException("Cannot establish this process's uid");
    }

    /**
     * Gives this process's uid on macOS, which has no {@code /proc}: the owner of a file just made.
     *
     * @return The uid.
     * @throws IOException If no file can be made.
     */
    static long ownUserByAFile() throws IOException {
        final Path made = Files.createTempFile("own", ".uid");
        try {
            return Integer.toUnsignedLong(
                    ((Number) Files.getAttribute(made, "unix:uid", LinkOption.NOFOLLOW_LINKS))
                            .intValue());
        } finally {
            Files.delete(made);
        }
    }

    /**
     * Refuses to bind over a socket something else is still answering on. The file is only a name:
     * unlinking it does not stop the process that holds the bound socket, it makes that process
     * unreachable and leaves it running, serving nobody, with nothing saying so.
     *
     * <p>The test is a connection, because nothing else tells the two cases apart: a socket whose
     * process is gone refuses it, and that one is stale and the caller's to remove.
     *
     * <p>It covers the case that happens by accident and gives no ownership: another process of the
     * same account may bind the path between this check and the unlinking. The risk left is a
     * process nobody reaches, never a disclosure.
     */
    private static void refuseToStealFrom(final Path socket) throws IOException {
        if (!Files.exists(socket)) {
            return;
        }
        final int mode =
                ((Number) Files.getAttribute(socket, "unix:mode", LinkOption.NOFOLLOW_LINKS))
                        .intValue();
        if ((mode & KIND) != SOCKET) {
            throw new IOException("What stands at the socket's path is no socket");
        }
        refuseIfServed(socket);
    }

    /**
     * Refuses a socket something answers on, or may answer on. Only Linux tells a server whose
     * queue is full from one that is gone; elsewhere both refuse, so a refusal counts there only
     * once it lasts.
     */
    static void refuseIfServed(final Path socket) throws IOException {
        final int tries = HostSystem.here() == HostSystem.LINUX ? 1 : 10;
        for (int i = 0; i < tries; i++) {
            if (i > 0) {
                pause();
            }
            if (!refuses(socket)) {
                throw new IOException("Another server is already listening on " + socket);
            }
        }
    }

    private static void pause() throws IOException {
        try {
            Thread.sleep(100);
        } catch (final InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("Interrupted while asking who serves the socket");
        }
    }

    /** Whether a connection is refused, as by a socket whose process is gone. */
    private static boolean refuses(final Path socket) throws IOException {
        try (SocketChannel probe = SocketChannel.open(StandardProtocolFamily.UNIX)) {
            // Never waits: a server whose queue is full is one that listens.
            probe.configureBlocking(false);
            probe.connect(UnixDomainSocketAddress.of(socket));
            return false;
        } catch (final ConnectException ex) {
            return true;
        } catch (final IOException ex) {
            throw new IOException(
                    "Another server may be listening on "
                            + socket
                            + " and takes no connection: "
                            + ex.getMessage(),
                    ex);
        }
    }

    /**
     * Returns the directory holding a socket as a path whose last name is that directory's own: a
     * trailing {@code .} is dropped, so a check without following links looks at the directory
     * itself and not through it.
     *
     * @param given The socket, as given.
     * @return Its directory, absolute but not normalized: a link's {@code ..} stays the kernel's.
     * @throws IOException If the path ends its directory in {@code ..}, which names another one.
     */
    static Path directoryOf(final Path given) throws IOException {
        // Read again from its text: a path made from a link's target keeps that target's slashes.
        final Path socket = given.getFileSystem().getPath(given.toString());
        final Path name = socket.getFileName();
        if (name == null
                || name.toString().isEmpty()
                || name.toString().equals(".")
                || name.toString().equals("..")) {
            throw new IOException("The socket must be named");
        }
        Path parent = socket.toAbsolutePath().getParent();
        while (parent != null
                && parent.getFileName() != null
                && parent.getFileName().toString().equals(".")) {
            parent = parent.getParent();
        }
        if (parent == null
                || parent.getFileName() != null && parent.getFileName().toString().equals("..")) {
            throw new IOException("The socket's directory must be named, not reached by ..");
        }
        return parent;
    }

    /**
     * Refuses a socket directory another account could rename out of the way: every directory the
     * kernel passes on the way to it, and every one above those, must be this account's or root's,
     * and none may be written by others without the sticky bit. The path is followed as the kernel
     * follows it - {@code ..} from where a link led, each link by its own target, name by name, at
     * most 40 links - so every directory passed is judged, those a link's target passes too. A link
     * must be this account's or root's, and lead somewhere; below a name that does not exist yet
     * only names follow, no {@code ..}. Group write is allowed on this account's own directory
     * under a group of its own, as a umask of 002 makes it, and on root's under root's group.
     *
     * <p>An owner neither this account nor root is refused, also where a user namespace shows an
     * unmapped owner as overflowuid: that is every other account of the host too.
     *
     * @param parent The socket's directory, which need not exist yet.
     * @param ownUid This account.
     */
    static void refuseForeignAbove(@Nullable Path parent, long ownUid) throws IOException {
        final Path above = parent == null ? null : parent.toAbsolutePath().getParent();
        if (above == null) {
            return;
        }
        final Set<Path> judged = new LinkedHashSet<>();
        final Path root = Objects.requireNonNull(above.getRoot());
        judged.add(root);
        try {
            walk(root, above, judged, ownUid, new int[] {0}, false);
            for (final Path each : judged) {
                judge(each, ownUid);
            }
        } catch (FileSystemException ex) {
            // Its message names where a link led, which may be another account's.
            throw new IOException("A directory on the way to the socket cannot be read");
        }
    }

    /**
     * Follows names from a directory reached without a link, as the kernel does: {@code ..} from
     * there, each link by its own target, name by name. Every directory reached is put into {@code
     * judged}, so the walk never needs a resolved path and its jumps.
     *
     * @return Where the names lead, or {@code null} when one of them does not exist yet.
     */
    private static @Nullable Path walk(
            Path from, Path names, Set<Path> judged, long ownUid, int[] links, boolean fromLink)
            throws IOException {
        Path current = from;
        boolean missing = false;
        for (final Path name : names) {
            // A link's target keeps its slashes in each name ("../"), as readlink gave them.
            final String step = name.toString().replaceAll("/+$", "");
            // A target is read as bytes; one that does not read back as text is not followed blind.
            if (fromLink && step.indexOf('\uFFFD') >= 0) {
                throw new IOException("A name on the way to the socket is not readable as text");
            }
            if (missing) {
                if (step.equals("..")) {
                    throw new IOException(
                            "The socket's directory must be made by names alone below one that"
                                    + " does not exist");
                }
                continue;
            }
            if (step.equals(".")) {
                continue;
            }
            if (step.equals("..")) {
                current = current.getParent() == null ? current : current.getParent();
                continue;
            }
            final Path next = current.resolve(step);
            if (Files.isSymbolicLink(next)) {
                if (++links[0] > 40) {
                    throw new IOException("Too many links on the way to the socket");
                }
                final long owner =
                        Integer.toUnsignedLong(
                                ((Number)
                                                Files.getAttribute(
                                                        next,
                                                        "unix:uid",
                                                        LinkOption.NOFOLLOW_LINKS))
                                        .intValue());
                if (owner != ownUid && owner != 0) {
                    throw new IOException(
                            "A link on the way to the socket must belong to this uid");
                }
                final Path target = Files.readSymbolicLink(next);
                final Path start =
                        target.isAbsolute() ? Objects.requireNonNull(target.getRoot()) : current;
                judged.add(start);
                final Path reached = walk(start, target, judged, ownUid, links, true);
                if (reached == null) {
                    throw new IOException("A link on the way to the socket leads nowhere");
                }
                current = reached;
                continue;
            }
            if (!Files.isDirectory(next, LinkOption.NOFOLLOW_LINKS)) {
                // The rest is made here, private; the check after making it judges it.
                missing = true;
                continue;
            }
            current = next;
            judged.add(current);
        }
        return missing ? null : current;
    }

    private static void judge(Path directory, long ownUid) throws IOException {
        // Not followed: a directory the walk reached that is a link now was swapped meanwhile.
        final LinkOption here = LinkOption.NOFOLLOW_LINKS;
        if (Files.isSymbolicLink(directory)) {
            throw new IOException("A directory on the way to the socket became a link");
        }
        final PosixFileAttributes attributes =
                Files.readAttributes(directory, PosixFileAttributes.class, here);
        final long owner =
                Integer.toUnsignedLong(
                        ((Number) Files.getAttribute(directory, "unix:uid", here)).intValue());
        final long group =
                Integer.toUnsignedLong(
                        ((Number) Files.getAttribute(directory, "unix:gid", here)).intValue());
        final int mode = ((Number) Files.getAttribute(directory, "unix:mode", here)).intValue();
        if (owner != ownUid && owner != 0) {
            throw new IOException("The directory above the socket's must belong to this uid");
        }
        final boolean sticky = (mode & 01000) != 0;
        final boolean groupOfItsOwn =
                owner == 0
                        ? group == 0
                        : attributes.group().getName().equals(attributes.owner().getName());
        if (!sticky && ((mode & 0002) != 0 || (mode & 0020) != 0 && !groupOfItsOwn)) {
            throw new IOException(
                    "The directory above the socket's must not be writable by others");
        }
    }
}
