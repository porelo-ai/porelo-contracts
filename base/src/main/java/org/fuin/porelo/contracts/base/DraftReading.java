package org.fuin.porelo.contracts.base;

import java.util.List;

/**
 * What could be read of a document, beside every fault in it.
 *
 * @param <D> The draft, whose members may all be absent.
 * @param draft What could be read.
 * @param faults Every fault, in the order the contract names the members.
 * @param unknown For each member the contract does not have, the place of the object it stands in,
 *     empty for the document itself; its name is the sender's text and is not given.
 * @param nulls The place of each {@code null} sent for a plain optional member.
 */
public record DraftReading<D>(
        D draft, List<Fault> faults, List<String> unknown, List<String> nulls) {

    /** Copies the lists. */
    public DraftReading {
        faults = List.copyOf(faults);
        unknown = List.copyOf(unknown);
        nulls = List.copyOf(nulls);
    }

    /** Names no value. */
    @Override
    public String toString() {
        return "DraftReading[faults=" + faults + ", unknown=" + unknown.size() + "]";
    }
}
