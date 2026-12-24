package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import org.fuin.porelo.contracts.http.HttpClient.PlainRequest;
import org.fuin.porelo.contracts.http.HttpClient.Upload;

/** Sends a file up and takes it down again, in a JVM of its own whose heap could not hold it. */
final class TransferProgram {

    static final int LENGTH = 25_000_000;

    private TransferProgram() {}

    public static void main(final String[] arguments) throws Exception {
        final Limits limits = Limits.within(Duration.ofSeconds(20));
        final MessageDigest up = MessageDigest.getInstance("SHA-256");
        final MessageDigest down = MessageDigest.getInstance("SHA-256");
        try (HttpClient client = Served.client(Path.of(arguments[0]))) {
            final int sent =
                    client.upload(
                                    new PlainRequest("POST", "/up", List.of(), null),
                                    new Upload(LENGTH, new DigestInputStream(new Made(LENGTH), up)),
                                    limits)
                            .status();
            final int taken =
                    client.download(
                                    new PlainRequest("GET", "/down", List.of(), null),
                                    LENGTH,
                                    (status, headers) ->
                                            new DigestOutputStream(
                                                    OutputStream.nullOutputStream(), down),
                                    limits)
                            .status();
            System.out.println(sent + " " + hex(up) + " " + taken + " " + hex(down));
        }
    }

    static String hex(final MessageDigest digest) {
        return HexFormat.of().formatHex(digest.digest());
    }

    /** A file made as it is read, whose bytes repeat at no power of two. */
    static final class Made extends InputStream {

        private final long length;

        long at;

        Made(final long length) {
            this.length = length;
        }

        @Override
        public int read() {
            return at < length ? (int) (at++ % 251) : -1;
        }

        @Override
        public int read(final byte[] into, final int from, final int most) throws IOException {
            if (at == length) {
                return -1;
            }
            final int size = (int) Math.min(most, length - at);
            for (int i = 0; i < size; i++) {
                into[from + i] = (byte) (at++ % 251);
            }
            return size;
        }
    }
}
