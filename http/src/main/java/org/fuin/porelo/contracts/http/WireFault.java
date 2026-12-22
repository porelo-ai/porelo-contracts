package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.io.Serial;

/** What a peer sent is no HTTP this library takes; it never says what was sent. */
final class WireFault extends IOException {

    @Serial private static final long serialVersionUID = 1L;

    /** What is wrong. */
    enum Kind {
        /** The peer's side ended in the middle. */
        ENDED(400, "The connection ended in the middle of a message"),
        /** It is not what HTTP/1.1 says, or leaves open where the message ends. */
        MALFORMED(400, "The message is not well-formed HTTP/1.1"),
        /** The first line, the headers, a chunk's line or the trailer is over its fixed bound. */
        HEAD_TOO_LARGE(431, "A line or the headers of the message are larger than their bound"),
        /** The body is over the bound given. */
        BODY_TOO_LARGE(413, "The body or an event of the message is larger than its bound");

        private final int status;

        private final String words;

        Kind(final int status, final String words) {
            this.status = status;
            this.words = words;
        }

        /** The status a server refuses it with. */
        int status() {
            return status;
        }
    }

    private final Kind kind;

    WireFault(final Kind kind) {
        super(kind.words);
        this.kind = kind;
    }

    Kind kind() {
        return kind;
    }
}
