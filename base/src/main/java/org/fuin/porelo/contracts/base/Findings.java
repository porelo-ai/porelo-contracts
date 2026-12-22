package org.fuin.porelo.contracts.base;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Collects what a reading finds, while generated code reads a document. */
public final class Findings {

    private final List<Fault> faults = new ArrayList<>();

    private final List<String> unknown = new ArrayList<>();

    private final List<String> nulls = new ArrayList<>();

    /** Set below a map, whose keys the sender chose: every place in it is the map's own. */
    private @Nullable String map;

    void fault(final String place, final Fault.Kind kind) {
        faults.add(new Fault(here(place), kind));
    }

    void unknown(final String place) {
        unknown.add(here(place));
    }

    void sentNull(final String place) {
        nulls.add(here(place));
    }

    private String here(final String place) {
        final String above = map;
        return above == null ? place : above;
    }

    /** Runs a reading of a map's values with every place inside it named as the map. */
    void below(final String place, final Runnable reading) {
        final String before = map;
        map = here(place);
        try {
            reading.run();
        } finally {
            map = before;
        }
    }

    /** Remembers how much was found, for a value that is left out when it cannot be read. */
    int[] mark() {
        return new int[] {faults.size(), unknown.size(), nulls.size()};
    }

    boolean faultySince(final int[] mark) {
        return faults.size() > mark[0];
    }

    void forgetSince(final int[] mark) {
        faults.subList(mark[0], faults.size()).clear();
        unknown.subList(mark[1], unknown.size()).clear();
        nulls.subList(mark[2], nulls.size()).clear();
    }

    /**
     * Ends the reading.
     *
     * @param <T> The record.
     * @param read What was read; ignored when there is a fault.
     * @return The reading.
     */
    <T> Reading<T> reading(final @Nullable T read) {
        return new Reading<>(faults.isEmpty() ? read : null, faults, unknown, nulls);
    }

    <D> DraftReading<D> draft(final D draft) {
        return new DraftReading<>(draft, faults, unknown, nulls);
    }
}
