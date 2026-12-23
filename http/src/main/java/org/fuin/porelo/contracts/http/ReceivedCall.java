package org.fuin.porelo.contracts.http;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A call as a server received it. Every view of it, by {@link #with} or {@link #as}, stands on what
 * was received once.
 *
 * @param <R> The request.
 */
final class ReceivedCall<R extends WireRecord> implements Call<R> {

    /** What was received, and what was read of it until now. */
    private static final class Received {

        private final Caller caller;

        private final @Nullable TraceContext trace;

        /** The document's members, or {@code null} when it is no object or no JSON. */
        private final @Nullable Map<?, ?> document;

        private final RecordReader<? extends WireRecord> reader;

        private final List<Runnable> afterAnswer = new ArrayList<>();

        private @Nullable Reading<? extends WireRecord> reading;

        Received(
                final Caller caller,
                final @Nullable TraceContext trace,
                final @Nullable Map<?, ?> document,
                final RecordReader<? extends WireRecord> reader) {
            this.caller = caller;
            this.trace = trace;
            this.document = document;
            this.reader = reader;
        }

        Reading<? extends WireRecord> reading() {
            Reading<? extends WireRecord> read = reading;
            if (read == null) {
                read = reader.read(object());
                reading = read;
            }
            return read;
        }

        Map<?, ?> object() {
            final Map<?, ?> members = document;
            if (members == null) {
                // The place of the document itself.
                throw new InvalidParameter("");
            }
            return members;
        }
    }

    private final Received received;

    /** The request a guard passed on, or {@code null} for the one sent. */
    private final @Nullable WireRecord passedOn;

    /** What the request must be, or {@code null} as long as nobody said. */
    private final @Nullable Class<?> type;

    private ReceivedCall(
            final Received received,
            final @Nullable WireRecord passedOn,
            final @Nullable Class<?> type) {
        this.received = received;
        this.passedOn = passedOn;
        this.type = type;
    }

    /**
     * Makes the call.
     *
     * @param caller Who calls.
     * @param trace The trace the request belongs to, or {@code null} for none.
     * @param document What the body held, or {@code null} when that was no JSON.
     * @param reader Reads the request.
     * @return The call.
     */
    static ReceivedCall<WireRecord> of(
            final Caller caller,
            final @Nullable TraceContext trace,
            final @Nullable Object document,
            final RecordReader<? extends WireRecord> reader) {
        return new ReceivedCall<>(
                new Received(
                        caller,
                        trace,
                        document instanceof final Map<?, ?> map ? map : null,
                        reader),
                null,
                null);
    }

    /** Refuses a body that is no JSON object, also for a handler that never reads its request. */
    void requireObject() {
        received.object();
    }

    /** Gives what is to run after the answer. */
    List<Runnable> afterAnswer() {
        return received.afterAnswer;
    }

    @Override
    public Caller caller() {
        return received.caller;
    }

    @Override
    public @Nullable TraceContext trace() {
        return received.trace;
    }

    @Override
    @SuppressWarnings("unchecked")
    public R request() {
        WireRecord request = passedOn;
        if (request == null) {
            final Reading<? extends WireRecord> reading = received.reading();
            request = reading.value();
            if (request == null) {
                throw new InvalidParameter(reading.faults().getFirst().place());
            }
        }
        if (type != null) {
            type.cast(request);
        }
        return (R) request;
    }

    @Override
    public Set<String> sent() {
        final Set<String> names = new LinkedHashSet<>();
        if (received.document != null) {
            for (final Object name : received.document.keySet()) {
                names.add(String.valueOf(name));
            }
        }
        return Collections.unmodifiableSet(names);
    }

    @Override
    public @Nullable String text(final String member) {
        return received.document != null
                        && received.document.get(member) instanceof final String text
                ? text
                : null;
    }

    @Override
    public List<String> unknown() {
        return received.document == null ? List.of() : received.reading().unknown();
    }

    @Override
    public Call<R> with(final R request) {
        return new ReceivedCall<>(received, request, type);
    }

    @Override
    public <Q extends WireRecord> Call<Q> as(final Class<Q> wanted) {
        final Reading<? extends WireRecord> read = received.reading;
        final WireRecord known = passedOn != null ? passedOn : read == null ? null : read.value();
        if (known != null) {
            wanted.cast(known);
        }
        return new ReceivedCall<>(received, passedOn, wanted);
    }

    @Override
    public void afterAnswer(final Runnable action) {
        received.afterAnswer.add(action);
    }

    /** Names no value: the request may hold a secret. */
    @Override
    public String toString() {
        return "Call[" + received.caller.getClass().getSimpleName() + "]";
    }
}
