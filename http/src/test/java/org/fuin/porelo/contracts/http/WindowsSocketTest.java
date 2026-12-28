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
import java.nio.file.attribute.AclEntry;
import java.nio.file.attribute.AclEntryPermission;
import java.nio.file.attribute.AclEntryType;
import java.nio.file.attribute.AclFileAttributeView;
import java.time.Duration;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

/** Harm: another account of a Windows machine calls the server, or puts its own in the place. */
// Alone: signing the second account in slows the machine beyond the time limits other classes test.
@Isolated
@EnabledOnOs(OS.WINDOWS)
class WindowsSocketTest {

    private static final String EVERYBODY = "(A;OICI;FA;;;WD)";

    private final WindowsCalls windows = new WindowsCalls();

    private static HttpServer bind(final Path socket) throws IOException {
        return HttpServer.bind(HttpServer.Settings.of(socket, List.of()));
    }

    private String alone() throws IOException {
        return OwnersTempDir.alone(windows.ownSid());
    }

    private static Served served(final Path folder) throws IOException {
        return Served.by(folder, (call, answers) -> answers.last(new Text("pong")));
    }

    private static String ping(final Served served) throws Exception {
        try (HttpClient client = served.client()) {
            return client.call(
                            TestOperation.ECHO,
                            new Text("ping"),
                            Text::read,
                            Limits.within(Duration.ofSeconds(10)))
                    .value()
                    .text();
        }
    }

    @Test
    void foldersThatAreMissingAreMadeForThisAccountAlone(@TempDir Path dir) throws Exception {
        final Path folder = dir.resolve("a").resolve("b");
        try (Served served = served(folder)) {
            assertThat(ping(served)).isEqualTo("pong");
            final String own = windows.ownSid();
            assertThat(windows.look(folder.getParent()).access().isOnlyOf(own, 3)).isTrue();
            assertThat(windows.look(folder).access().isOnlyOf(own, 3)).isTrue();
            assertThat(windows.look(served.socket()).access().isOnlyOf(own, 0)).isTrue();
        }
    }

    /**
     * What stands there, or what Windows says instead: a list that names nobody keeps an ordinary
     * account from looking at its own folder, and an administrator not.
     */
    private Object seen(final Path folder) {
        try {
            return Objects.requireNonNull(windows.look(folder));
        } catch (final IOException ex) {
            return Objects.requireNonNull(ex.getMessage());
        }
    }

    private static AclFileAttributeView list(final Path folder) {
        return Files.getFileAttributeView(folder, AclFileAttributeView.class);
    }

    /**
     * Lets the test's folder be deleted: the list alone, which an owner may always change, where
     * {@link WindowsCalls#set} asks to change the owner as well.
     */
    private static void openAgain(final Path folder) throws IOException {
        final var view = list(folder);
        view.setAcl(
                List.of(
                        AclEntry.newBuilder()
                                .setType(AclEntryType.ALLOW)
                                .setPrincipal(view.getOwner())
                                .setPermissions(EnumSet.allOf(AclEntryPermission.class))
                                .build()));
    }

    @Test
    void aFolderWhoseListIsNotThisAccountsAloneIsRefusedAndLeftAsItIs(@TempDir Path dir)
            throws Exception {
        for (final String list : List.of(alone() + EVERYBODY, "D:P", "D:NO_ACCESS_CONTROL")) {
            final Path folder = dir.resolve("f" + list.length());
            windows.makeFolder(folder, alone());
            windows.set(folder, list.startsWith("O:") ? list : "O:" + windows.ownSid() + list);
            final Object before = seen(folder);
            // An owner may read this in any case.
            final List<AclEntry> entries = list(folder).getAcl();
            assertThatThrownBy(() -> bind(folder.resolve("d.sock")))
                    .as(list)
                    .hasRootCauseMessage(
                            before instanceof final String unseen
                                    ? unseen
                                    : "The socket directory's access list must name this account"
                                            + " alone, with full control that files and folders"
                                            + " below inherit");
            assertThat(seen(folder)).isEqualTo(before);
            assertThat(list(folder).getAcl()).isEqualTo(entries);
            openAgain(folder);
        }
    }

    @Test
    void aListChangedWhileTheServerRunsRefusesTheCaller(@TempDir Path dir) throws Exception {
        final Path folder = dir.resolve("s");
        try (Served served = served(folder)) {
            assertThat(ping(served)).isEqualTo("pong");
            final String socketsOwn = alone().replace("OICI", "");

            windows.set(served.socket(), socketsOwn + "(A;;FA;;;WD)");
            assertThatThrownBy(() -> ping(served)).as("the socket's").isInstanceOf(Exception.class);
            windows.set(served.socket(), socketsOwn);
            assertThat(ping(served)).as("put back").isEqualTo("pong");

            windows.set(folder, alone() + "(XA;;FA;;;WD;(Member_of {SID(WD)}))");
            assertThatThrownBy(() -> ping(served)).as("the folder's").isInstanceOf(Exception.class);
            windows.set(folder, alone());
            assertThat(ping(served)).as("put back").isEqualTo("pong");
        }
    }

    @Test
    void aFolderAboveThatOthersMayRenameIsRefused(@TempDir Path dir) throws Exception {
        final Path open = dir.resolve("open");
        windows.makeFolder(open, alone());
        windows.set(open, alone() + "(A;;SD;;;WD)");
        assertThatThrownBy(() -> bind(open.resolve("s").resolve("d.sock")))
                .hasRootCauseMessage(
                        "Others may delete, rename or take over a directory above the socket's");
        assertThat(open.resolve("s")).doesNotExist();
    }

    @Test
    void aJunctionOnTheWayOrAsTheFolderIsRefused(@TempDir Path dir) throws Exception {
        final Path real = dir.resolve("real");
        windows.makeFolder(real, alone());
        final Path junction = dir.resolve("junction");
        assertThat(
                        new ProcessBuilder("cmd", "/c", "mklink", "/J", "" + junction, "" + real)
                                .start()
                                .waitFor())
                .isZero();
        assertThatThrownBy(() -> bind(junction.resolve("s").resolve("d.sock")))
                .hasRootCauseMessage(
                        "A directory on the way to the socket must be a folder and no link");
        assertThatThrownBy(() -> bind(junction.resolve("d.sock")))
                .hasRootCauseMessage("The socket directory must be a folder and no link");
        assertThatThrownBy(
                        () ->
                                bind(
                                        real.resolve("d.sock")
                                                .resolveSibling("junk\\..\\..\\junction\\d.sock")))
                .as("also by way of dots")
                .hasRootCauseMessage("The socket directory must be a folder and no link");
        assertThat(real).isEmptyDirectory();
    }

    @Test
    void whatIsNoSocketInTheSocketsPlaceIsKept(@TempDir Path dir) throws Exception {
        final Path folder = Files.createDirectory(dir.resolve("folder.sock"));
        final Path file = Files.writeString(dir.resolve("file.sock"), "kept");
        for (final Path each : List.of(folder, file)) {
            assertThatThrownBy(() -> bind(each)).hasMessageContaining("no socket");
            assertThat(each).exists();
        }
    }

    @Test
    void anotherAccountGetsNoAnswerThoughItKnowsThePath(@TempDir Path dir) throws Exception {
        try (Served served = served(dir.resolve("s"))) {
            assertThat(SecondAccount.callsOnWindows(served.socket()))
                    .contains("FAILED AccessDenied");
        }
        // The counter-proof: the same account and call, and a socket open to everybody.
        final Path open = dir.resolve("open.sock");
        try (ServerSocketChannel server = ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
            server.bind(UnixDomainSocketAddress.of(open));
            windows.set(open, "O:" + windows.ownSid() + "D:P(A;;FA;;;WD)");
            Thread.ofPlatform()
                    .daemon()
                    .start(
                            () -> {
                                try (SocketChannel caller = server.accept()) {
                                    // Closed with the call unread, Windows drops the answer.
                                    caller.read(java.nio.ByteBuffer.allocate(4096));
                                    caller.write(java.nio.ByteBuffer.wrap("open".getBytes()));
                                } catch (final IOException ex) {
                                    // The assertion below says that nothing came.
                                }
                            });
            assertThat(SecondAccount.callsOnWindows(open)).contains("RECEIVED open");
        }
    }
}
