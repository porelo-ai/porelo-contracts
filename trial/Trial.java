package org.fuin.porelo.contracts.http;

import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Duration;
import java.util.concurrent.Callable;

/** The trial's program: serves one socket, calls one, or says what the system tells of a socket. */
public final class Trial {

    private static final Limits SOON = Limits.within(Duration.ofSeconds(10));

    private Trial() {}

    public static void main(final String[] args) throws Exception {
        switch (args[0]) {
            case "serve" -> serve(args[1], Path.of(args[2]));
            case "probe" -> probe(Path.of(args[1]));
            case "facts" -> facts(Path.of(args[1]));
            default -> throw new IllegalArgumentException(args[0]);
        }
        System.out.flush();
        System.exit(0);
    }

    private static void serve(final String kind, final Path dir) throws Exception {
        TrialWindows.kind = kind;
        final Path control = Path.of(dir + "-control");
        Files.createDirectories(control);
        final Served served =
                Served.by(
                        dir,
                        (call, answers) ->
                                answers.last(
                                        new Text(call.as(Text.class).request().text() + "!")));
        final Path socket = served.socket();
        if (!TrialWindows.HERE && !kind.equals("closed")) {
            if (!kind.equals("folder-closed")) {
                Files.setPosixFilePermissions(dir, PosixFilePermissions.fromString("rwxr-xr-x"));
            }
            if (!kind.equals("file-closed")) {
                Files.setPosixFilePermissions(socket, PosixFilePermissions.fromString("rwxrwxrwx"));
            }
        }
        say("SERVE " + kind + " " + socket);
        try (HttpClient client = served.client()) {
            say("OWN CALL answered " + call(client));
        }
        lists("folder", dir);
        lists("socket", socket);
        Files.createFile(control.resolve("ready"));
        for (int i = 0; i < 600 && !Files.exists(control.resolve("stop")); i++) {
            Thread.sleep(200);
        }
        served.close();
        say("CLOSED, the socket's file is there: " + there(socket) + "; said " + served.said);
    }

    private static String call(final HttpClient client) throws Exception {
        return client.call(TestOperation.ECHO, new Text("hello"), Text::read, SOON).value().text();
    }

    private static void probe(final Path socket) {
        final String who = System.getProperty("user.name");
        try (SocketChannel channel = SocketChannel.open(StandardProtocolFamily.UNIX)) {
            channel.connect(UnixDomainSocketAddress.of(socket));
            say("PROBE as " + who + ": CONNECTED");
        } catch (final Exception ex) {
            say("PROBE as " + who + ": NOT CONNECTED " + ex);
            return;
        }
        try (HttpClient client = Served.client(socket)) {
            say("PROBE as " + who + ": ANSWERED " + call(client));
        } catch (final Exception ex) {
            say("PROBE as " + who + ": NOT ANSWERED " + ex);
        }
    }

    private static void facts(final Path dir) throws Exception {
        say(
                "SYSTEM "
                        + System.getProperty("os.name")
                        + " "
                        + System.getProperty("os.version")
                        + " "
                        + System.getProperty("os.arch")
                        + ", vm "
                        + System.getProperty("java.vm.name"));
        Files.createDirectories(dir);
        final Path plain = Files.createFile(dir.resolve("plain"));
        ask("user.name", () -> System.getProperty("user.name"));
        ask("owner of a new file", () -> Files.getOwner(plain));
        if (TrialWindows.HERE) {
            ask("account by its name", TrialWindows::self);
            ask(
                    "a new file's owner is this account",
                    () -> Files.getOwner(plain).equals(TrialWindows.self()));
            ask(
                    "own SID by NTSystem",
                    () -> new com.sun.security.auth.module.NTSystem().getUserSID());
            ask(
                    "administrators by the SID as a name",
                    () ->
                            dir.getFileSystem()
                                    .getUserPrincipalLookupService()
                                    .lookupPrincipalByName("S-1-5-32-544"));
        } else {
            ask("own uid as the library reads it", SocketDirectory::ownUser);
        }
        final Path socket = dir.resolve("stale.sock");
        try (ServerSocketChannel server = ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
            server.bind(UnixDomainSocketAddress.of(socket));
            describe("a socket that is served", socket);
            ask(
                    "peer of a connection",
                    () -> {
                        try (SocketChannel near = SocketChannel.open(StandardProtocolFamily.UNIX)) {
                            near.connect(UnixDomainSocketAddress.of(socket));
                            try (SocketChannel far = server.accept()) {
                                return far.getOption(jdk.net.ExtendedSocketOptions.SO_PEERCRED);
                            }
                        }
                    });
            ask(
                    "a second bind on a served socket",
                    () -> {
                        try (ServerSocketChannel other =
                                ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
                            return other.bind(UnixDomainSocketAddress.of(socket));
                        }
                    });
        }
        describe("a socket nobody serves", socket);
        ask("connect to it", () -> connect(socket));
        describe("a plain file", plain);
        ask("connect to a plain file", () -> connect(plain));
        ask("connect to nothing", () -> connect(dir.resolve("nothing")));
        ask("remove the socket nobody serves", () -> Files.deleteIfExists(socket));
        for (final int length : new int[] {90, 100, 103, 104, 107, 108, 109}) {
            final Path longer = dir.resolve("x".repeat(length - dir.toString().length() - 1));
            ask(
                    "bind a path of " + longer.toString().length(),
                    () -> {
                        try (ServerSocketChannel server =
                                ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
                            server.bind(UnixDomainSocketAddress.of(longer));
                            return "bound";
                        } finally {
                            Files.deleteIfExists(longer);
                        }
                    });
        }
    }

    private static Object connect(final Path socket) throws Exception {
        try (SocketChannel channel = SocketChannel.open(StandardProtocolFamily.UNIX)) {
            return channel.connect(UnixDomainSocketAddress.of(socket));
        }
    }

    private static void describe(final String what, final Path file) {
        ask(what + ", exists", () -> there(file));
        ask(
                what + ", attributes",
                () -> {
                    final BasicFileAttributes found =
                            Files.readAttributes(
                                    file, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                    return "regular "
                            + found.isRegularFile()
                            + ", other "
                            + found.isOther()
                            + ", link "
                            + found.isSymbolicLink()
                            + ", key "
                            + found.fileKey()
                            + ", made "
                            + found.creationTime();
                });
        ask(what + ", owner", () -> Files.getOwner(file, LinkOption.NOFOLLOW_LINKS));
    }

    private static String there(final Path file) {
        return Files.exists(file) + ", not followed " + Files.exists(file, LinkOption.NOFOLLOW_LINKS);
    }

    private static void lists(final String what, final Path file) {
        if (TrialWindows.HERE) {
            ask(
                    "access list of the " + what,
                    () ->
                            Files.getFileAttributeView(
                                            file,
                                            AclFileAttributeView.class,
                                            LinkOption.NOFOLLOW_LINKS)
                                    .getAcl()
                                    .stream()
                                    .map(e -> e.type() + " " + e.principal() + " " + e.flags())
                                    .toList());
        } else {
            ask("mode of the " + what, () -> Files.getPosixFilePermissions(file));
        }
    }

    private static void ask(final String what, final Callable<?> asked) {
        try {
            say("FACT " + what + ": " + asked.call());
        } catch (final Throwable ex) {
            say("FACT " + what + ": FAILS " + ex);
        }
    }

    private static void say(final String line) {
        System.out.println(line);
        System.out.flush();
    }
}
