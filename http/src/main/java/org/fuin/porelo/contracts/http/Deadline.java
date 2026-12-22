package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.io.Serial;
import java.time.Duration;
import org.fuin.porelo.contracts.http.CallFailedException.Why;
import org.jspecify.annotations.Nullable;

/** The two time limits of one call, counted from its start: the wait for its turn is in them. */
final class Deadline {

    /** A limit was reached. */
    static final class Passed extends IOException {

        @Serial private static final long serialVersionUID = 1L;

        private final Why why;

        Passed(final Why why) {
            super(
                    why == Why.WHOLE_DEADLINE
                            ? "The whole call took longer than its limit"
                            : "The answer took longer than its limit");
            this.why = why;
        }

        Why why() {
            return why;
        }
    }

    /** Half of what the clock can tell apart, some 146 years: as good as no limit. */
    static final long LONGEST = Long.MAX_VALUE / 2;

    private final @Nullable Duration answer;

    private final @Nullable Long wholeAt;

    private @Nullable Long answerAt;

    Deadline(final Limits limits) {
        this.answer = limits.answer();
        this.wholeAt = at(limits.whole());
        this.answerAt = at(limits.answer());
    }

    private static @Nullable Long at(final @Nullable Duration within) {
        return within == null ? null : System.nanoTime() + nanos(within);
    }

    /** A duration in nanoseconds, a longer one than the clock can hold cut to what it can. */
    static long nanos(final Duration duration) {
        try {
            return Math.min(duration.toNanos(), LONGEST);
        } catch (final ArithmeticException ex) {
            return duration.isNegative() ? 0 : LONGEST;
        }
    }

    /** Starts the wait for a stream's next answer. */
    void nextAnswer() {
        answerAt = at(answer);
    }

    /** What is left of a limit, none of it being the longest. */
    private static long left(final @Nullable Long at) {
        return at == null ? LONGEST : at - System.nanoTime();
    }

    /**
     * Gives what is left until the first of the limits.
     *
     * @return The nanoseconds, more than none.
     * @throws Passed If one was reached.
     */
    long left() throws Passed {
        final long ofWhole = left(wholeAt);
        final long ofAnswer = left(answerAt);
        if (ofWhole <= 0) {
            throw new Passed(Why.WHOLE_DEADLINE);
        }
        if (ofAnswer <= 0) {
            throw new Passed(Why.ANSWER_DEADLINE);
        }
        return Math.min(ofWhole, ofAnswer);
    }
}
