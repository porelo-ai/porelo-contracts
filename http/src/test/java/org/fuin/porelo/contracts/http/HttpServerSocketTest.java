package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * What happens to the socket file, which is the part an interface trips over rather than the
 * protocol.
 */
class HttpServerSocketTest {

    private static final String MODES =
            "Windows has no modes; WindowsSocketTest asks the same of its lists";

    private static HttpServer.Settings settings(final Path socket) {
        return HttpServer.Settings.of(socket, List.of());
    }

    private static HttpServer bind(final Path socket) throws IOException {
        return HttpServer.bind(settings(socket));
    }

    @Test
    @DisabledOnOs(value = OS.WINDOWS, disabledReason = MODES)
    void anotherNumericOwnerIsRefusedBeforePermissionsChangeOrBind(@TempDir Path dir)
            throws Exception {
        final long uid = ((Number) Files.getAttribute(dir, "unix:uid")).longValue();
        onlyRootAbove(dir);
        final var permissions = PosixFilePermissions.fromString("rwxr-xr-x");
        Files.setPosixFilePermissions(dir, permissions);
        assertThatThrownBy(
                        () ->
                                HttpServer.bind(
                                        settings(dir.resolve("foreign.sock")),
                                        () -> uid + 1,
                                        SocketDirectory::ownerOf))
                .as("an untrusted parent must be refused before binding or changing its mode")
                .isInstanceOf(IOException.class)
                .hasRootCauseMessage("The socket directory must belong to this uid");
        assertThat(Files.getPosixFilePermissions(dir))
                .as("the foreign directory is untouched")
                .isEqualTo(permissions);
        assertThat(dir.resolve("foreign.sock")).doesNotExist();
    }

    @Test
    @DisabledOnOs(value = OS.WINDOWS, disabledReason = MODES)
    void aSocketDirectoryOthersCouldRenameIsRefused(@TempDir Path dir) throws Exception {
        // A runtime directory leading to a directory anybody may write to, with no sticky bit.
        final Path open = Files.createDirectory(dir.resolve("open"));
        Files.setPosixFilePermissions(open, PosixFilePermissions.fromString("rwxrwxrwx"));
        final Path runtime = Files.createSymbolicLink(dir.resolve("runtime"), open);
        assertThatThrownBy(() -> bind(runtime.resolve("porelo").resolve("d.sock")))
                .isInstanceOf(IOException.class)
                .hasRootCauseMessage(
                        "The directory above the socket's must not be writable by others");
        assertThat(open.resolve("porelo")).doesNotExist();

        Files.setPosixFilePermissions(open, PosixFilePermissions.fromString("rwx------"));
        final Path socket = open.resolve("porelo").resolve("d.sock");
        Files.createDirectories(socket.getParent());
        Files.createSymbolicLink(socket, dir.resolve("elsewhere.sock"));
        assertThatThrownBy(() -> bind(socket))
                .as("a link at the socket is refused, not followed")
                .isInstanceOf(IOException.class)
                .hasRootCauseMessage("The socket must not be a symbolic link");
    }

    @Test
    @DisabledOnOs(value = OS.WINDOWS, disabledReason = MODES)
    void everyDirectoryThePathPassesIsJudgedAsTheKernelFollowsIt(@TempDir Path dir)
            throws Exception {
        final Path open = Files.createDirectory(dir.resolve("open"));
        Files.setPosixFilePermissions(open, PosixFilePermissions.fromString("rwxrwxrwx"));
        final var own = PosixFilePermissions.fromString("rwx------");
        final Path sub = Files.createDirectories(open.resolve("porelo").resolve("sub"));
        Files.setPosixFilePermissions(sub, own);
        Files.setPosixFilePermissions(sub.getParent(), own);
        final Path safe = Files.createDirectory(dir.resolve("safe"));
        Files.setPosixFilePermissions(safe, own);
        // A link inside the open directory leads somewhere private: the open one is still passed.
        final Path runtime = Files.createSymbolicLink(open.resolve("runtime"), safe);
        // So it is when a private link leads through it to another link, or through its ".."s.
        final Path chained = Files.createSymbolicLink(dir.resolve("chained"), runtime);
        final Path climbing =
                Files.createSymbolicLink(
                        dir.resolve("climbing"),
                        Path.of("open", "porelo", "sub", "..", "..", "..", "safe"));
        // A target's slashes stay on its names as readlink gives them: "../" is still "..".
        final Path deep = Files.createDirectories(dir.resolve("a").resolve("b"));
        Files.setPosixFilePermissions(deep, own);
        Files.setPosixFilePermissions(deep.getParent(), own);
        // Made by ln: Path.of would drop the slash before the link is written.
        final Path up = deep.resolve("up");
        assertThat(new ProcessBuilder("ln", "-s", "../", up.toString()).start().waitFor()).isZero();
        assertThat(Files.readSymbolicLink(up).toString()).isEqualTo("../");
        for (final Path socket :
                List.of(
                        sub.resolve("..").resolve("again").resolve("d.sock"),
                        sub.resolve("deeper").resolve("d.sock"),
                        open.resolve("missing").resolve("porelo").resolve("d.sock"),
                        runtime.resolve("porelo").resolve("d.sock"),
                        chained.resolve("porelo").resolve("d.sock"),
                        climbing.resolve("porelo").resolve("d.sock"),
                        up.resolve("..").resolve("open").resolve("porelo").resolve("d.sock"))) {
            assertThatThrownBy(() -> bind(socket))
                    .as("a directory others may rename from, however far up: %s", socket)
                    .isInstanceOf(IOException.class)
                    .hasRootCauseMessage(
                            "The directory above the socket's must not be writable by others");
        }
        assertThat(open.resolve("missing")).doesNotExist();
        assertThat(sub.resolve("deeper")).doesNotExist();
        assertThat(safe.resolve("porelo")).doesNotExist();
    }

    @Test
    @DisabledOnOs(value = OS.WINDOWS, disabledReason = MODES)
    void aLinkLeadingNowhereOrDotDotBelowAMissingNameIsRefused(@TempDir Path dir) throws Exception {
        final Path dangling =
                Files.createSymbolicLink(dir.resolve("dangling"), dir.resolve("nowhere"));
        assertThatThrownBy(() -> bind(dangling.resolve("porelo").resolve("d.sock")))
                .isInstanceOf(IOException.class)
                .hasRootCauseMessage("A link on the way to the socket leads nowhere");
        // Made by createDirectories, ".." below a missing name could step out where nothing judged.
        assertThatThrownBy(
                        () ->
                                bind(
                                        dir.resolve("missing")
                                                .resolve("..")
                                                .resolve("x")
                                                .resolve("d.sock")))
                .isInstanceOf(IOException.class)
                .hasRootCauseMessage(
                        "The socket's directory must be made by names alone below one that does"
                                + " not exist");
        assertThat(dir.resolve("nowhere")).doesNotExist();
        assertThat(dir.resolve("missing")).doesNotExist();
    }

    @Test
    @DisabledOnOs(value = OS.WINDOWS, disabledReason = MODES)
    void aDirectoryAboveIsThisAccountsOrRootsAndOnlyItsOwnGroupMayWriteIt(@TempDir Path dir)
            throws Exception {
        final long uid = ((Number) Files.getAttribute(dir, "unix:uid")).longValue();
        final Path held = Files.createDirectory(dir.resolve("held"));
        Files.setPosixFilePermissions(held, PosixFilePermissions.fromString("rwxr-xr-x"));
        final Path parent = held.resolve("porelo");
        SocketDirectory.refuseForeignAbove(parent, uid);

        Files.setPosixFilePermissions(held, PosixFilePermissions.fromString("rwxrwxr-x"));
        final var attributes =
                Files.readAttributes(held, java.nio.file.attribute.PosixFileAttributes.class);
        org.junit.jupiter.api.Assumptions.assumeTrue(
                attributes.group().getName().equals(attributes.owner().getName()),
                "the account has a group of its own");
        SocketDirectory.refuseForeignAbove(parent, uid);

        // Under another group its members could rename the socket's directory away.
        final String[] groups =
                new String(
                                new ProcessBuilder("id", "-Gn")
                                        .start()
                                        .getInputStream()
                                        .readAllBytes(),
                                java.nio.charset.StandardCharsets.UTF_8)
                        .strip()
                        .split(" ");
        final String other = groups[groups.length - 1];
        org.junit.jupiter.api.Assumptions.assumeFalse(
                other.equals(attributes.owner().getName()), "the account is in another group");
        Files.getFileAttributeView(held, java.nio.file.attribute.PosixFileAttributeView.class)
                .setGroup(
                        held.getFileSystem()
                                .getUserPrincipalLookupService()
                                .lookupPrincipalByGroupName(other));
        assertThatThrownBy(() -> SocketDirectory.refuseForeignAbove(parent, uid))
                .isInstanceOf(IOException.class)
                .hasMessage("The directory above the socket's must not be writable by others");

        // Last, since it needs every directory above to be root's: another uid's directory, also
        // where a user namespace shows the owner as overflowuid, is anybody's.
        Files.setPosixFilePermissions(held, PosixFilePermissions.fromString("rwxr-xr-x"));
        onlyRootAbove(dir);
        assertThatThrownBy(() -> SocketDirectory.refuseForeignAbove(parent, uid + 1))
                .isInstanceOf(IOException.class)
                .hasMessage("The directory above the socket's must belong to this uid");
    }

    @Test
    @DisabledOnOs(value = OS.WINDOWS, disabledReason = MODES)
    void aSocketsDirectoryIsNamedByItsOwnName(@TempDir Path dir) throws Exception {
        final Path real = Files.createDirectory(dir.resolve("real"));
        final Path link = Files.createSymbolicLink(dir.resolve("linked"), real);
        assertThatThrownBy(() -> bind(link.resolve(".").resolve("daemon.sock")))
                .as("a trailing dot does not hide the link")
                .isInstanceOf(IOException.class)
                .hasRootCauseMessage("The socket directory must not be a symbolic link");
        assertThatThrownBy(() -> bind(real.resolve("..").resolve("daemon.sock")))
                .isInstanceOf(IOException.class)
                .hasRootCauseMessage("The socket's directory must be named, not reached by ..");
        assertThat(real.resolve("daemon.sock")).doesNotExist();
    }

    @Test
    void aRelativeSocketPathIsBoundAsGiven(@TempDir Path dir) throws Exception {
        // Short relative paths are how a long checkout stays under the kernel's 108 bytes.
        org.junit.jupiter.api.Assumptions.assumeTrue(
                dir.getRoot().equals(Path.of("").toAbsolutePath().getRoot()),
                "the test's directory lies on the drive this program runs on");
        final Path socket =
                Path.of("").toAbsolutePath().relativize(dir.resolve("runtime").resolve("d.sock"));
        try (HttpServer server = bind(socket)) {
            assertThat(server.socket()).isEqualTo(socket);
            assertThat(socket.isAbsolute()).isFalse();
            assertThat(socket).exists();
        }
    }

    /** A test that names another uid as its own needs every directory above it to be root's. */
    @Test
    @DisabledOnOs(value = OS.WINDOWS, disabledReason = MODES)
    void aStickyDirectoryPassesForRootAndThisAccountAloneSinceItsOwnerCanRename(@TempDir Path dir)
            throws Exception {
        final long uid = ((Number) Files.getAttribute(dir, "unix:uid")).longValue();
        final Path held = Files.createDirectory(dir.resolve("held"));
        final Path parent = held.resolve("porelo");
        // Both, so that only the owner is left to refuse either.
        Files.setAttribute(dir, "unix:mode", 01777);
        Files.setAttribute(held, "unix:mode", 01777);
        SocketDirectory.refuseForeignAbove(parent, uid);

        onlyRootAbove(dir);
        assertThatThrownBy(() -> SocketDirectory.refuseForeignAbove(parent, uid + 1))
                .as("the sticky bit does not hold back the directory's own owner")
                .isInstanceOf(IOException.class)
                .hasMessage("The directory above the socket's must belong to this uid");
    }

    private static void onlyRootAbove(Path dir) throws Exception {
        for (Path each = dir.toRealPath().getParent(); each != null; each = each.getParent()) {
            org.junit.jupiter.api.Assumptions.assumeTrue(
                    ((Number) Files.getAttribute(each, "unix:uid")).longValue() == 0,
                    each + " is not root's, so another uid cannot pass it");
        }
    }

    @Test
    @EnabledOnOs(OS.LINUX)
    void theOwnUserIsANumericUidRatherThanANameLookup() throws Exception {
        final String status = Files.readString(Path.of("/proc/self/status"));
        final long uid =
                Long.parseLong(
                        status.lines()
                                .filter(line -> line.startsWith("Uid:"))
                                .findFirst()
                                .orElseThrow()
                                .trim()
                                .split("\\s+")[1]);
        assertThat(SocketDirectory.ownUser()).isEqualTo(uid);
    }

    @Test
    @DisabledOnOs(value = OS.WINDOWS, disabledReason = MODES)
    void aSymlinkedSocketParentIsRefusedWithoutChangingItsTarget(@TempDir Path dir)
            throws Exception {
        final Path real = Files.createDirectory(dir.resolve("real"));
        final var permissions = PosixFilePermissions.fromString("rwxr-xr-x");
        Files.setPosixFilePermissions(real, permissions);
        final Path link = Files.createSymbolicLink(dir.resolve("linked"), real);
        assertThatThrownBy(() -> bind(link.resolve("daemon.sock")))
                .isInstanceOf(IOException.class)
                .hasRootCauseMessage("The socket directory must not be a symbolic link");
        assertThat(Files.getPosixFilePermissions(real)).isEqualTo(permissions);
        assertThat(real.resolve("daemon.sock")).doesNotExist();
    }

    @Test
    @DisabledOnOs(value = OS.WINDOWS, disabledReason = MODES)
    void theSocketDirectoryIsPrivateBeforeItCanAcceptConnections(@TempDir Path dir)
            throws Exception {
        final Path parent = dir.resolve("runtime");
        Files.createDirectories(parent);
        Files.setPosixFilePermissions(parent, PosixFilePermissions.fromString("rwxr-xr-x"));
        try (HttpServer server = bind(parent.resolve("daemon.sock"))) {
            assertThat(Files.getPosixFilePermissions(server.socket()))
                    .as("the socket too")
                    .isEqualTo(PosixFilePermissions.fromString("rwx------"));
            assertThat(Files.getPosixFilePermissions(parent))
                    .as("private while the server is up")
                    .isEqualTo(PosixFilePermissions.fromString("rwx------"));
        }
    }

    @Test
    void aSocketNobodyIsListeningOnIsTakenOver(@TempDir Path dir) throws Exception {

        // The ordinary case after a machine was rebooted or a daemon was killed with SIGKILL: a
        // name with nothing behind it. Refusing to start over it would need somebody to delete a
        // file by hand before their daemon would run.
        final Path socket = dir.resolve("porelod.sock");
        try (HttpServer first = bind(socket)) {
            assertThat(socket).exists();
        }
        assertThat(socket).as("close unlinks it").doesNotExist();

        // A process that was killed leaves its socket's file: Java's own close does not remove it.
        ServerSocketChannel.open(StandardProtocolFamily.UNIX)
                .bind(UnixDomainSocketAddress.of(socket))
                .close();
        assertThat(socket).as("the killed one's file stands").exists();
        try (HttpServer second = bind(socket)) {
            assertThat(socket).exists();
        }
    }

    @Test
    void aFileAtTheSocketsPathIsRefusedAndKept(@TempDir Path dir) throws Exception {
        // A path mistyped in a setting names somebody's file.
        final Path socket = Files.writeString(dir.resolve("notes.txt"), "kept");

        assertThatThrownBy(() -> bind(socket))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("no socket");

        assertThat(socket).hasContent("kept");
    }

    // Elsewhere a full queue refuses, as a socket nobody serves does.
    @Test
    @EnabledOnOs(OS.LINUX)
    @Timeout(value = 10, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void aServerWithAFullQueueIsNeitherWaitedForNorReplaced(@TempDir Path dir) throws Exception {
        final Path socket = dir.resolve("full.sock");
        final var address = UnixDomainSocketAddress.of(socket);
        try (ServerSocketChannel server = ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
            server.bind(address, 1);
            try (SocketChannel first = SocketChannel.open(address);
                    SocketChannel second = SocketChannel.open(address)) {
                assertThatThrownBy(() -> bind(socket))
                        .as("it listens, however busy it is")
                        .isInstanceOf(IOException.class)
                        .hasMessageContaining("Another server may be listening");
                assertThat(first.isConnected() && second.isConnected()).isTrue();
            }
        }
        assertThat(socket).exists();
    }

    @Test
    @Timeout(value = 10, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void aServerWhoseQueueIsFullForAMomentIsNotReplaced(@TempDir Path dir) throws Exception {
        final Path socket = dir.resolve("busy.sock");
        final var address = UnixDomainSocketAddress.of(socket);
        try (ServerSocketChannel server = ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
            server.bind(address, 1);
            try (SocketChannel held = SocketChannel.open(address)) {
                final Thread accepting =
                        Thread.ofPlatform()
                                .start(
                                        () -> {
                                            try {
                                                Thread.sleep(300);
                                                server.accept().close();
                                            } catch (final IOException | InterruptedException ex) {
                                                // The assertion below says what came of it.
                                            }
                                        });
                assertThatThrownBy(() -> bind(socket))
                        .as("it listens, however busy it is")
                        .isInstanceOf(IOException.class)
                        .hasMessageContaining("Another server");
                accepting.join();
                assertThat(held.isOpen()).isTrue();
            }
        }
        assertThat(socket).exists();
    }

    @Test
    void closingLeavesAnotherServersSocketAtTheSamePath(@TempDir Path dir) throws Exception {
        final Path socket = dir.resolve("porelod.sock");
        final HttpServer first = bind(socket);
        Files.delete(socket);
        try (HttpServer second = bind(socket)) {
            first.close();

            assertThat(socket).as("only its own file goes with a server").exists();
            SocketChannel.open(UnixDomainSocketAddress.of(second.socket())).close();
        }
    }

    @Test
    @Timeout(value = 10, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void aCallerCannotTakeMoreThanItsShareOfConnections(@TempDir Path dir) throws Exception {
        try (Served served = Served.by(dir, (call, answers) -> answers.last(new Text("pong")))) {
            final List<SocketChannel> held = new ArrayList<>();
            try {
                for (int i = 0; i < HttpServer.MOST_CONNECTIONS; i++) {
                    held.add(connected(served.socket()));
                }
                try (RawCaller further = new RawCaller(connected(served.socket()))) {
                    assertThat(further.bytesUntilTheEnd()).as("closed, unanswered").isZero();
                }
                held.removeFirst().close();
                String answered = "";
                for (int i = 0; answered.isEmpty() && i < 100; i++) {
                    try (RawCaller next = new RawCaller(served.socket())) {
                        next.post("/Test/Echo", "{\"text\":\"ping\"}");
                        answered = next.answer().body();
                    } catch (final IOException ex) {
                        // The place is free once the server saw the other one go.
                        Thread.sleep(20);
                    }
                }
                assertThat(answered).as("a place set free is given on").contains("pong");
                assertThat(served.said).as("said once, not for each").hasSize(1);
            } finally {
                for (final SocketChannel each : held) {
                    each.close();
                }
            }
        }
    }

    /** Connects; outside Linux a queue or buffer that is full for a moment refuses. */
    private static SocketChannel connected(final Path socket) throws Exception {
        for (int i = 0; ; i++) {
            try {
                return SocketChannel.open(UnixDomainSocketAddress.of(socket));
            } catch (final java.net.SocketException ex) {
                if (i == 100) {
                    throw ex;
                }
                Thread.sleep(20);
            }
        }
    }

    @Test
    void aSocketSomebodyIsListeningOnIsNotTakenAway(@TempDir Path dir) throws Exception {

        // The defect: binding unlinked whatever was there. The file is only a name, so unlinking it
        // does not stop the process holding the bound socket - it makes that process unreachable.
        // The first daemon went on running, serving nobody, and nothing said so.
        final Path socket = dir.resolve("porelod.sock");
        try (HttpServer first = bind(socket)) {
            assertThatThrownBy(() -> bind(socket))
                    .isInstanceOf(IOException.class)
                    .hasMessageContaining("Another server is already listening");
            assertThat(socket).as("the first one still has it").exists();
        }
    }

    @Test
    void closingUnlinksTheSocketSoNothingIsLeftAnswering(@TempDir Path dir) throws Exception {

        // An interface cannot tell a socket file with nothing behind it from a daemon that is still
        // starting: both refuse the connection. Leaving one behind is leaving a question nobody can
        // answer.
        final Path socket = dir.resolve("porelod.sock");
        final HttpServer server = bind(socket);
        assertThat(socket).exists();
        server.close();
        assertThat(socket).doesNotExist();
    }
}
