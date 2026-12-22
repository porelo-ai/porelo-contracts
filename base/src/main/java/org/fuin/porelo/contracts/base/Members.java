package org.fuin.porelo.contracts.base;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/** The members of one object while generated code reads them. */
public final class Members {

    private final Map<String, @Nullable Object> sent;

    private final String place;

    private final Findings findings;

    /** What was found before this object, so that its own faults are told apart. */
    private final int[] start;

    private final Set<String> asked = new HashSet<>();

    Members(final Map<String, @Nullable Object> sent, final String place, final Findings findings) {
        this.sent = sent;
        this.place = place;
        this.findings = findings;
        this.start = findings.mark();
    }

    /**
     * Reads a member that must be there.
     *
     * @param <T> Its type.
     * @param name Its name.
     * @param shape Reads it.
     * @return The value, or {@code null} when it is missing or has a fault, which is noted.
     */
    public <T> @Nullable T required(final String name, final Shape<T> shape) {
        if (!has(name)) {
            findings.fault(at(name), Fault.Kind.MISSING);
            return null;
        }
        return Shapes.entry(shape, sent.get(name), at(name), findings);
    }

    /**
     * Reads a member that must be there and may be {@code null}.
     *
     * @param <T> Its type.
     * @param name Its name.
     * @param shape Reads it.
     * @return The value, or {@code null}.
     */
    public <T> @Nullable T nullable(final String name, final Shape<T> shape) {
        if (!has(name)) {
            findings.fault(at(name), Fault.Kind.MISSING);
            return null;
        }
        final Object value = sent.get(name);
        return value == null ? null : shape.read(value, at(name), findings);
    }

    /**
     * Reads a member that may be left out; {@code null} is read as left out and noted.
     *
     * @param <T> Its type.
     * @param name Its name.
     * @param shape Reads it.
     * @return The value, or {@code null} when it is absent.
     */
    public <T> @Nullable T optional(final String name, final Shape<T> shape) {
        if (!has(name)) {
            return null;
        }
        final Object value = sent.get(name);
        if (value == null) {
            findings.sentNull(at(name));
            return null;
        }
        return shape.read(value, at(name), findings);
    }

    /**
     * Reads a member that may be left out and counts as absent when it cannot be read.
     *
     * @param <T> Its type.
     * @param name Its name.
     * @param shape Reads it.
     * @return The value, or {@code null} when it is absent or unreadable.
     */
    public <T> @Nullable T readable(final String name, final Shape<T> shape) {
        final int[] mark = findings.mark();
        final T value = optional(name, shape);
        if (findings.faultySince(mark)) {
            findings.forgetSince(mark);
            return null;
        }
        return value;
    }

    /**
     * Reads a member where leaving it out and {@code null} differ.
     *
     * @param <T> Its type.
     * @param name Its name.
     * @param shape Reads it.
     * @return What was given, or {@code null} when it was left out or has a fault.
     */
    public <T> @Nullable Given<T> given(final String name, final Shape<T> shape) {
        if (!has(name)) {
            return null;
        }
        final Object value = sent.get(name);
        if (value == null) {
            return Given.cleared();
        }
        final T read = shape.read(value, at(name), findings);
        return read == null ? null : Given.of(read);
    }

    /**
     * Tells whether the object has had no fault so far, so that the record can be built.
     *
     * @return Whether it has none.
     */
    public boolean sound() {
        return !findings.faultySince(start);
    }

    void end() {
        for (final String name : sent.keySet()) {
            if (!asked.contains(name)) {
                // The object's place, not the name: the name is the sender's own text.
                findings.unknown(place);
            }
        }
    }

    private boolean has(final String name) {
        asked.add(name);
        return sent.containsKey(name);
    }

    private String at(final String name) {
        return place.isEmpty() ? name : place + "." + name;
    }
}
