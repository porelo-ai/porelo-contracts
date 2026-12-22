package org.fuin.porelo.contracts.http;

import java.io.IOException;
import org.jspecify.annotations.Nullable;

/**
 * A request as a server read it, whole.
 *
 * @param head Its first line and headers.
 * @param method The HTTP method.
 * @param target The target, exactly as sent.
 * @param body The body.
 */
record Request(Head head, String method, String target, byte[] body) {

    /**
     * Reads a request to its end, so that whatever it is answered, the next one starts behind it.
     *
     * @param connection The connection.
     * @param largest The most bytes of its body.
     * @return The request, or {@code null} when the caller ended its side between two requests.
     * @throws WireFault If it is no request the server takes; the connection is then not used
     *     again.
     * @throws IOException If it cannot be read.
     */
    static @Nullable Request read(final ServerConnection connection, final int largest)
            throws IOException {
        final Head head = Head.read(connection, line -> {});
        if (head == null) {
            return null;
        }
        final String[] parts = head.start().split(" ", -1);
        if (parts.length != 3
                || !Head.token(parts[0])
                || !Head.target(parts[1])
                || !parts[2].equals("HTTP/1.1")) {
            throw new WireFault(WireFault.Kind.MALFORMED);
        }
        final byte[] body = head.body(connection, false, false).whole(largest);
        return new Request(head, parts[0], parts[1], body);
    }

    boolean isFor(final String wanted, final String path) {
        return method.equals(wanted) && target.equals(path);
    }

    /** Tells whether it can be a contract's call. */
    boolean isCall() {
        return method.equals("POST") && target.startsWith("/");
    }

    /** The call as the path names it, {@code <Contract>/<Method>} when it is one. */
    String name() {
        return target.startsWith("/") ? target.substring(1) : target;
    }

    /** Names no target and no body. */
    @Override
    public String toString() {
        return "Request[" + method + "]";
    }
}
