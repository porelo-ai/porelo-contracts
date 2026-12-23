package org.fuin.porelo.contracts.http;

import java.util.List;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/**
 * The trace a call belongs to, as the two headers of the W3C Trace Context carry it. It says
 * nothing about who calls: the sender chooses both values.
 *
 * @param traceparent The trace and the span, in the form of the standard's version {@code 00}:
 *     lower-case hexadecimal, neither id of zeros alone.
 * @param tracestate What tracing systems add, or {@code null} for nothing: 1 to 512 printable ASCII
 *     characters, no space at either end, since HTTP would drop it.
 */
public record TraceContext(String traceparent, @Nullable String tracestate) {

    private static final Pattern PARENT =
            Pattern.compile("00-(?!0{32})[0-9a-f]{32}-(?!0{16})[0-9a-f]{16}-[0-9a-f]{2}");

    private static final Pattern STATE = Pattern.compile("[!-~](?:[ -~]{0,510}[!-~])?");

    /**
     * Checks both values.
     *
     * @throws IllegalArgumentException If one is not what the standard allows; its text is left
     *     out.
     */
    public TraceContext {
        if (!PARENT.matcher(traceparent).matches()) {
            throw new IllegalArgumentException("The traceparent is not in the standard's form");
        }
        if (tracestate != null && !STATE.matcher(tracestate).matches()) {
            throw new IllegalArgumentException(
                    "The tracestate is no printable text of 1 to 512 characters");
        }
    }

    /**
     * Reads the trace of a request. A malformed value counts as none, since a trace is no reason to
     * refuse a call.
     */
    static @Nullable TraceContext of(final Head head) {
        final List<String> parents = head.values("traceparent");
        if (parents.size() != 1 || !PARENT.matcher(parents.getFirst()).matches()) {
            return null;
        }
        // The standard lets a sender spread this one list over several headers.
        final String state = String.join(",", head.values("tracestate"));
        return new TraceContext(parents.getFirst(), STATE.matcher(state).matches() ? state : null);
    }

    /** Leaves the tracestate out: it is a text the sender chose. */
    @Override
    public String toString() {
        return "TraceContext[" + traceparent + "]";
    }
}
