package org.fuin.porelo.contracts.http;

import org.jspecify.annotations.Nullable;

/** One call as a {@link ClientTracer} follows it. Both methods run on the caller's thread. */
public interface ClientCall {

    /**
     * Gives the trace to send with the call; asked once. What it throws reaches the caller, and the
     * call is not made but still told to {@link #ended}.
     *
     * @return The trace, or {@code null} to send none.
     */
    @Nullable TraceContext trace();

    /**
     * Learns that the call ended, exactly once and after the call gave up its turn at the client or
     * failed to get it.
     *
     * <p>It should throw nothing. What it throws after a call that failed is added to that
     * failure's suppressed exceptions; after a call that was answered it reaches the caller in the
     * answer's place.
     *
     * @param error {@code null} for an answer and for a stream its consumer ended; otherwise the
     *     name of the contract's error, the {@link CallFailedException.Why} of a call without a
     *     whole answer, or the class name of any other exception, as one the consumer threw.
     */
    void ended(@Nullable String error);
}
