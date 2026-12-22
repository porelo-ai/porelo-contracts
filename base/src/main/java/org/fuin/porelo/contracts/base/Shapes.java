package org.fuin.porelo.contracts.base;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/** The shapes generated code builds a contract's records from. */
public final class Shapes {

    /** A text. */
    public static final Shape<String> TEXT =
            (value, place, findings) ->
                    value instanceof final String text ? text : wrong(place, findings);

    /** Yes or no. */
    public static final Shape<Boolean> TRUTH =
            (value, place, findings) ->
                    value instanceof final Boolean truth ? truth : wrong(place, findings);

    /** A whole number; one written with a fraction of zero is whole. */
    public static final Shape<Long> WHOLE =
            (value, place, findings) -> {
                if (value instanceof final Number number) {
                    try {
                        return new BigDecimal(number.toString()).longValueExact();
                    } catch (final ArithmeticException | NumberFormatException ex) {
                        return wrong(place, findings);
                    }
                }
                return wrong(place, findings);
            };

    /** Any number. */
    public static final Shape<Double> NUMBER =
            (value, place, findings) ->
                    value instanceof final Number number
                            ? (Double) number.doubleValue()
                            : wrong(place, findings);

    /** A value that belongs to somebody else and is passed on as it is. */
    public static final Shape<Object> FREE = (value, place, findings) -> value;

    private Shapes() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * An object whose members are somebody else's.
     *
     * @return The shape.
     */
    public static Shape<Map<String, @Nullable Object>> freeObject() {
        return (value, place, findings) -> {
            final Map<String, @Nullable Object> members = members(value);
            return members == null ? wrong(place, findings) : members;
        };
    }

    /**
     * One of a closed set of texts.
     *
     * @param <E> The set.
     * @param byText Gives the constant of a text, {@code null} when there is none.
     * @return The shape.
     */
    public static <E> Shape<E> word(final Function<String, @Nullable E> byText) {
        return (value, place, findings) -> {
            if (!(value instanceof final String text)) {
                return wrong(place, findings);
            }
            final E word = byText.apply(text);
            if (word == null) {
                findings.fault(place, Fault.Kind.NO_SUCH_VALUE);
            }
            return word;
        };
    }

    /**
     * A list; a fault in one entry refuses the document.
     *
     * @param <T> The entries.
     * @param entry Reads one.
     * @return The shape.
     */
    public static <T> Shape<List<T>> list(final Shape<T> entry) {
        return (value, place, findings) -> {
            if (!(value instanceof final List<?> sent)) {
                return wrong(place, findings);
            }
            final List<T> read = new ArrayList<>(sent.size());
            for (int i = 0; i < sent.size(); i++) {
                final T one = entry(entry, sent.get(i), place + "[" + i + "]", findings);
                if (one != null) {
                    read.add(one);
                }
            }
            return Collections.unmodifiableList(read);
        };
    }

    /**
     * A list of a draft: an entry that cannot be read is {@code null} at its place.
     *
     * @param <T> The entries.
     * @param entry Reads one.
     * @return The shape.
     */
    public static <T> Shape<List<@Nullable T>> draftList(final Shape<T> entry) {
        return (value, place, findings) -> {
            if (!(value instanceof final List<?> sent)) {
                return wrong(place, findings);
            }
            final List<@Nullable T> read = new ArrayList<>(sent.size());
            for (int i = 0; i < sent.size(); i++) {
                read.add(entry(entry, sent.get(i), place + "[" + i + "]", findings));
            }
            return Collections.unmodifiableList(read);
        };
    }

    /**
     * A list whose entries are left out alone when they cannot be read.
     *
     * @param <T> The entries.
     * @param entry Reads one.
     * @return The shape.
     */
    public static <T> Shape<List<T>> listLeavingOut(final Shape<T> entry) {
        return (value, place, findings) -> {
            if (!(value instanceof final List<?> sent)) {
                return wrong(place, findings);
            }
            final List<T> read = new ArrayList<>(sent.size());
            for (int i = 0; i < sent.size(); i++) {
                final int[] mark = findings.mark();
                final T one = entry(entry, sent.get(i), place + "[" + i + "]", findings);
                if (findings.faultySince(mark)) {
                    findings.forgetSince(mark);
                } else if (one != null) {
                    read.add(one);
                }
            }
            return Collections.unmodifiableList(read);
        };
    }

    /**
     * A list whose entries may be {@code null}, which keeps its place.
     *
     * @param <T> The entries.
     * @param entry Reads one that is not {@code null}.
     * @return The shape.
     */
    public static <T> Shape<List<@Nullable T>> listWithNulls(final Shape<T> entry) {
        return (value, place, findings) -> {
            if (!(value instanceof final List<?> sent)) {
                return wrong(place, findings);
            }
            final List<@Nullable T> read = new ArrayList<>(sent.size());
            for (int i = 0; i < sent.size(); i++) {
                final Object one = sent.get(i);
                read.add(one == null ? null : entry.read(one, place + "[" + i + "]", findings));
            }
            return Collections.unmodifiableList(read);
        };
    }

    /**
     * Writes a list; generated code calls it.
     *
     * @param <T> The entries.
     * @param entries The list.
     * @param write Gives what Json writes for one.
     * @return What Json writes.
     */
    public static <T extends @Nullable Object> List<@Nullable Object> each(
            final List<T> entries, final Function<T, @Nullable Object> write) {
        final List<@Nullable Object> written = new ArrayList<>(entries.size());
        for (final T entry : entries) {
            written.add(write.apply(entry));
        }
        return written;
    }

    /**
     * Writes a map; generated code calls it.
     *
     * @param <T> The values.
     * @param entries The map.
     * @param write Gives what Json writes for one value.
     * @return What Json writes, in the map's order.
     */
    public static <T> Map<String, @Nullable Object> eachValue(
            final Map<String, T> entries, final Function<T, @Nullable Object> write) {
        final Map<String, @Nullable Object> written = new LinkedHashMap<>();
        entries.forEach((key, value) -> written.put(key, write.apply(value)));
        return written;
    }

    /**
     * Writes a member where leaving it out and {@code null} differ; generated code calls it.
     *
     * @param <T> The member.
     * @param given What was given.
     * @param write Gives what Json writes for a value.
     * @return What Json writes, {@code null} included.
     */
    public static <T> @Nullable Object given(
            final Given<T> given, final Function<T, @Nullable Object> write) {
        final T value = given.value();
        return value == null ? null : write.apply(value);
    }

    /** Copies what a free value holds, all the way down, so no one changes it later. */
    private static @Nullable Object kept(final @Nullable Object value) {
        return switch (value) {
            case final Map<?, ?> map -> {
                final Map<Object, @Nullable Object> copy = new LinkedHashMap<>();
                map.forEach((key, one) -> copy.put(key, kept(one)));
                yield Collections.unmodifiableMap(copy);
            }
            case final List<?> list -> {
                final List<@Nullable Object> copy = new ArrayList<>(list.size());
                list.forEach(one -> copy.add(kept(one)));
                yield Collections.unmodifiableList(copy);
            }
            case null, default -> value;
        };
    }

    /**
     * Copies a map and all it holds and keeps its order; generated code calls it.
     *
     * @param <T> The values.
     * @param entries The map.
     * @return The copy, unmodifiable.
     */
    public static <T extends @Nullable Object> Map<String, T> copy(final Map<String, T> entries) {
        @SuppressWarnings("unchecked") // A copy of what was given holds what was given.
        final Map<String, T> copy = (Map<String, T>) Objects.requireNonNull(kept(entries));
        return copy;
    }

    /**
     * Copies a list whose entries may be {@code null}; generated code calls it.
     *
     * @param <T> The entries.
     * @param entries The list.
     * @return The copy, unmodifiable.
     */
    public static <T extends @Nullable Object> List<T> copyWithNulls(final List<T> entries) {
        return Collections.unmodifiableList(new ArrayList<>(entries));
    }

    /**
     * A map with keys of the sender's; its order is kept, and every place in it is the map's.
     *
     * @param <T> The values.
     * @param entry Reads one.
     * @return The shape.
     */
    public static <T> Shape<Map<String, T>> map(final Shape<T> entry) {
        return (value, place, findings) -> {
            final Map<String, @Nullable Object> sent = members(value);
            if (sent == null) {
                return wrong(place, findings);
            }
            final Map<String, T> read = new LinkedHashMap<>();
            findings.below(
                    place,
                    () ->
                            sent.forEach(
                                    (key, one) -> {
                                        final T got = entry(entry, one, place, findings);
                                        if (got != null) {
                                            read.put(key, got);
                                        }
                                    }));
            return Collections.unmodifiableMap(read);
        };
    }

    /**
     * A map of a draft: a value that cannot be read is {@code null} at its key.
     *
     * @param <T> The values.
     * @param entry Reads one.
     * @return The shape.
     */
    public static <T> Shape<Map<String, @Nullable T>> draftMap(final Shape<T> entry) {
        return (value, place, findings) -> {
            final Map<String, @Nullable Object> sent = members(value);
            if (sent == null) {
                return wrong(place, findings);
            }
            final Map<String, @Nullable T> read = new LinkedHashMap<>();
            findings.below(
                    place,
                    () ->
                            sent.forEach(
                                    (key, one) ->
                                            read.put(key, entry(entry, one, place, findings))));
            return Collections.unmodifiableMap(read);
        };
    }

    /**
     * A record.
     *
     * @param <T> The record.
     * @param members Builds it from its members; what it gives counts only without a fault.
     * @return The shape.
     */
    public static <T> Shape<T> object(final Function<Members, @Nullable T> members) {
        return (value, place, findings) -> {
            final Map<String, @Nullable Object> sent = members(value);
            if (sent == null) {
                return wrong(place, findings);
            }
            final Members reading = new Members(sent, place, findings);
            final T read = members.apply(reading);
            reading.end();
            return read;
        };
    }

    /**
     * Reads a whole document as a record.
     *
     * @param <T> The record.
     * @param shape Its shape.
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static <T> Reading<T> read(final Shape<T> shape, final @Nullable Object document) {
        final Findings findings = new Findings();
        final T read = entry(shape, document, "", findings);
        return findings.reading(read);
    }

    /**
     * Reads a whole document as a draft.
     *
     * @param <D> The draft.
     * @param shape Its shape.
     * @param empty The draft without a member, for a document that is no object.
     * @param document What Json parsed.
     * @return The draft and every fault.
     */
    public static <D> DraftReading<D> readDraft(
            final Shape<D> shape, final D empty, final @Nullable Object document) {
        final Findings findings = new Findings();
        final D read = entry(shape, document, "", findings);
        return findings.draft(read == null ? empty : read);
    }

    static <T> @Nullable T entry(
            final Shape<T> shape,
            final @Nullable Object value,
            final String place,
            final Findings findings) {
        return value == null ? wrong(place, findings) : shape.read(value, place, findings);
    }

    private static <T> @Nullable T wrong(final String place, final Findings findings) {
        findings.fault(place, Fault.Kind.WRONG_TYPE);
        return null;
    }

    @SuppressWarnings("unchecked") // Json gives every object as a map with texts as its keys.
    private static @Nullable Map<String, @Nullable Object> members(final Object value) {
        return value instanceof Map<?, ?> ? (Map<String, @Nullable Object>) value : null;
    }
}
