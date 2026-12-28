package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Assumptions;

/** Another, ordinary account of this machine that calls a socket whose path it knows. */
final class SecondAccount {

    /** Names an account's password for a machine that has one; the Build makes both, for itself. */
    private static final String PASSWORD = "PORELO_SECOND_ACCOUNT_PASSWORD";

    private static final String CALL =
            "POST /Test/Echo HTTP/1.1\r\nHost: x\r\nContent-Length: 15"
                    + "\r\nContent-Type: application/json\r\nConnection: close\r\n\r\n{\"text\":\"ping\"}";

    private SecondAccount() {}

    /** Calls the socket as the account {@code nobody} and gives what came back. */
    static String callsOnMacOs(final Path socket) throws Exception {
        Assumptions.assumeTrue(
                new ProcessBuilder("sudo", "-n", "true").start().waitFor() == 0,
                "this account may run a program as another one");
        final ProcessBuilder call =
                new ProcessBuilder(
                        "sudo", "-n", "-u", "nobody", "nc", "-w", "5", "-U", "" + socket);
        call.directory(Path.of("/").toFile());
        return said(call, CALL);
    }

    /** Calls the socket as the account {@code second} and gives what came back, or why nothing. */
    static String callsOnWindows(final Path socket) throws Exception {
        Assumptions.assumeTrue(System.getenv(PASSWORD) != null, PASSWORD + " is set");
        final String inner =
                "try { $s = [Net.Sockets.Socket]::new([Net.Sockets.AddressFamily]::Unix,"
                        + " [Net.Sockets.SocketType]::Stream, [Net.Sockets.ProtocolType]::Unspecified);"
                        + " $s.ReceiveTimeout = 5000;"
                        + " $s.Connect([Net.Sockets.UnixDomainSocketEndPoint]::new('"
                        + socket
                        + "'));"
                        + " [void]$s.Send([Text.Encoding]::ASCII.GetBytes(\""
                        + CALL.replace("\"", "`\"").replace("\r", "`r").replace("\n", "`n")
                        + "\"));"
                        + " $b = [byte[]]::new(4096); $n = $s.Receive($b);"
                        + " 'RECEIVED ' + [Text.Encoding]::ASCII.GetString($b, 0, $n)"
                        + " } catch { 'FAILED ' + $_.Exception.GetBaseException().SocketErrorCode }";
        // In a file every account may read: a command line for another account holds 1024
        // characters.
        final Path script =
                Files.createTempFile(Path.of(System.getenv("PUBLIC")), "porelo-", ".ps1");
        try {
            Files.writeString(script, inner);
            final String outer =
                    "$ErrorActionPreference = 'Stop'; $ProgressPreference = 'SilentlyContinue';"
                            + " $p = ConvertTo-SecureString $env:"
                            + PASSWORD
                            + " -AsPlainText -Force;"
                            + " $c = [Management.Automation.PSCredential]::new("
                            + "\"$env:COMPUTERNAME\\second\", $p);"
                            + " $o = New-TemporaryFile;"
                            + " Start-Process pwsh -ArgumentList"
                            + " '-NoProfile','-ExecutionPolicy','Bypass','-File','"
                            + script
                            + "' -Credential $c -WorkingDirectory C:\\ -Wait"
                            + " -RedirectStandardOutput $o; Get-Content -Raw $o";
            return said(
                    new ProcessBuilder("pwsh", "-NoProfile", "-EncodedCommand", encoded(outer)),
                    "");
        } finally {
            Files.delete(script);
        }
    }

    /** The one form that needs no quoting on the way through two command lines. */
    private static String encoded(final String script) {
        return java.util.Base64.getEncoder()
                .encodeToString(script.getBytes(StandardCharsets.UTF_16LE));
    }

    private static String said(final ProcessBuilder program, final String input) throws Exception {
        final Process running = program.redirectErrorStream(true).start();
        try (var in = running.getOutputStream()) {
            in.write(input.getBytes(StandardCharsets.US_ASCII));
        } catch (final IOException ex) {
            // A refused program may have ended before it read its input: what it said counts.
        }
        final String said =
                new String(running.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        running.waitFor();
        return said;
    }
}
