package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.io.Serial;
import org.jspecify.annotations.Nullable;

/**
 * A call that got no whole answer. {@link #written()} says whether it may have run; the client
 * never sends it again by itself.
 */
public final class CallFailedException extends IOException {

    @Serial private static final long serialVersionUID = 1L;

    /** Why there is no whole answer. */
    public enum Why {
        /** Nothing answers at the socket, or not in time. */
        NOT_CONNECTED,
        /** The server's socket is not the owner's the caller named. */
        WRONG_OWNER,
        /** The connection ended before the whole answer, or a stream without last or error. */
        BROKEN_OFF,
        /** One answer took longer than its limit. */
        ANSWER_DEADLINE,
        /** The whole call or stream took longer than its limit. */
        WHOLE_DEADLINE,
        /** A stream had more answers than its limit. */
        TOO_MANY_ANSWERS,
        /** One answer was larger than its bound. */
        TOO_LARGE,
        /** The answer is not what the contract says. */
        UNREADABLE,
        /** This side closed the client or the stream. */
        CLOSED
    }

    private final Why why;

    private final boolean written;

    private final @Nullable Integer status;

    /**
     * Makes the exception.
     *
     * @param why Why there is no whole answer.
     * @param written Whether anything of the call was written.
     * @param status The answer's HTTP status, or {@code null} when none came.
     * @param message What went wrong, in words.
     * @param cause The cause, or {@code null}.
     */
    public CallFailedException(
            final Why why,
            final boolean written,
            final @Nullable Integer status,
            final String message,
            final @Nullable Throwable cause) {
        super(message, cause);
        this.why = why;
        this.written = written;
        this.status = status;
    }

    /**
     * Gives the status that came, so that an unreadable answer of success is told from one of
     * error.
     *
     * @return The status, or {@code null} when the answer never began.
     */
    public @Nullable Integer status() {
        return status;
    }

    /**
     * Gives why.
     *
     * @return The reason.
     */
    public Why why() {
        return why;
    }

    /**
     * Tells whether the call may have run.
     *
     * @return {@code false} only when nothing of it was written.
     */
    public boolean written() {
        return written;
    }
}
