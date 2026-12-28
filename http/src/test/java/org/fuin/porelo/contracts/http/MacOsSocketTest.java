package org.fuin.porelo.contracts.http;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

/** Harm: another account of a Mac calls the server. */
@EnabledOnOs(OS.MAC)
class MacOsSocketTest {

    @Test
    void anotherAccountIsRefusedByTheKernelsWordThoughFolderAndSocketAreOpen() throws Exception {
        // Not the test's own directory, which another account cannot pass.
        final Path dir = Files.createTempDirectory(Path.of("/tmp"), "porelo-");
        final Path folder = dir.resolve("s");
        try (Served served = Served.by(folder, (call, answers) -> answers.last(new Text("pong")))) {
            Files.setPosixFilePermissions(dir, PosixFilePermissions.fromString("rwxr-xr-x"));
            for (final Path each : new Path[] {folder, served.socket()}) {
                Files.setPosixFilePermissions(each, PosixFilePermissions.fromString("rwxrwxrwx"));
            }
            assertThat(SecondAccount.callsOnMacOs(served.socket())).doesNotContain("HTTP/1.1");
            assertThat(served.said)
                    .as("the server refused it, so the call did reach it")
                    .containsExactly(
                            "a caller was refused: The connection is not of the server's own user");
        }
        // The counter-proof: the same call and socket, and no rule on who calls.
        try (Served served =
                Served.by(
                        folder,
                        TestOperation.routes((call, answers) -> answers.last(new Text("pong"))),
                        (channel, call) -> new Caller.Owner("anybody"),
                        null)) {
            for (final Path each : new Path[] {folder, served.socket()}) {
                Files.setPosixFilePermissions(each, PosixFilePermissions.fromString("rwxrwxrwx"));
            }
            assertThat(SecondAccount.callsOnMacOs(served.socket())).contains("pong");
        } finally {
            Files.deleteIfExists(folder);
            Files.deleteIfExists(dir);
        }
    }

    @Test
    void theOwnUserIsTheOneTheSystemNames() throws Exception {
        final Process id = new ProcessBuilder("id", "-u").start();
        final String named = new String(id.getInputStream().readAllBytes(), US_ASCII).strip();
        assertThat(SocketDirectory.ownUserByAFile()).isEqualTo(Long.parseLong(named));
    }
}
