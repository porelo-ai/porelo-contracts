package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Harm: a socket nobody keeps to its owner, or a path cut short to another one. */
class HostSystemTest {

    @Test
    void aSystemNobodyTriedIsRefused() throws Exception {
        assertThat(HostSystem.of("Windows Server 2025")).isEqualTo(HostSystem.WINDOWS);
        assertThat(HostSystem.of("Mac OS X")).isEqualTo(HostSystem.MACOS);
        assertThatThrownBy(() -> HostSystem.of("FreeBSD")).hasMessageContaining("'FreeBSD'");
    }

    @Test
    void theLongestPathIsServedAndOneByteMoreIsRefusedBeforeAnythingIsMade(@TempDir Path dir)
            throws Exception {
        final int longest = HostSystem.here().longestPath;
        final Path folder = dir.resolve("s");
        final int left = longest - folder.toString().length() - 1;
        assertThat(left).as("the test's own directory leaves room for a name").isPositive();
        assertThatThrownBy(
                        () ->
                                HttpServer.bind(
                                        HttpServer.Settings.of(
                                                folder.resolve("x".repeat(left + 1)), List.of())))
                .hasMessageContaining((longest + 1) + " bytes")
                .hasMessageContaining("at most " + longest);
        assertThat(folder).doesNotExist();

        final Path socket = folder.resolve("x".repeat(left));
        try (HttpServer server = HttpServer.bind(HttpServer.Settings.of(socket, List.of()))) {
            assertThat(Files.exists(server.socket())).isTrue();
        }
    }
}
