package org.fuin.porelo.contracts.http;

import java.time.Duration;
import org.jspecify.annotations.Nullable;

/**
 * How long and how much a caller takes; {@code null} is no limit.
 *
 * @param answer How long each answer may take; for a stream, the wait for each event.
 * @param whole How long the whole call may take.
 * @param mostAnswers The most answers of a stream.
 * @param largestAnswer The most bytes of one answer; for a stream, of each event and never of the
 *     whole.
 */
public record Limits(
        @Nullable Duration answer,
        @Nullable Duration whole,
        @Nullable Long mostAnswers,
        int largestAnswer) {

    /** The most bytes of one answer unless the caller says otherwise. */
    public static final int LARGEST_ANSWER = 8 * 1024 * 1024;

    /**
     * Gives the limits of a call answered once.
     *
     * @param whole How long it may take.
     * @return The limits.
     */
    public static Limits within(final Duration whole) {
        return new Limits(null, whole, null, LARGEST_ANSWER);
    }

    /**
     * Gives no limit but the size of one answer: for a stream that may rightly be quiet for hours.
     *
     * @return The limits.
     */
    public static Limits none() {
        return new Limits(null, null, null, LARGEST_ANSWER);
    }
}
