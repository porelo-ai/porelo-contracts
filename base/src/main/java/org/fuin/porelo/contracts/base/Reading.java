package org.fuin.porelo.contracts.base;

import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * What reading a document gave: every fault in the order the contract names the members, and the
 * record when there is none.
 *
 * @param <T> The record.
 * @param value The record, {@code null} when the document has a fault.
 * @param faults Every fault, in the order the contract names the members.
 * @param unknown For each member the contract does not have, the place of the object it stands in,
 *     empty for the document itself; its name is the sender's text and is not given.
 * @param nulls The place of each {@code null} sent for a plain optional member, read as left out.
 */
public record Reading<T>(
        @Nullable T value, List<Fault> faults, List<String> unknown, List<String> nulls) {

    /** Copies the lists. */
    public Reading {
        faults = List.copyOf(faults);
        unknown = List.copyOf(unknown);
        nulls = List.copyOf(nulls);
        if ((value == null) == faults.isEmpty()) {
            throw new IllegalArgumentException("A reading gives either a record or a fault");
        }
    }

    /**
     * Gives the record.
     *
     * @return The record.
     * @throws UnreadableException If the document has a fault.
     */
    public T orThrow() {
        final T read = value;
        if (read == null) {
            throw new UnreadableException(faults);
        }
        return read;
    }

    /** Names no value: the record may hold a secret. */
    @Override
    public String toString() {
        return "Reading[faults=" + faults + ", unknown=" + unknown.size() + "]";
    }
}
