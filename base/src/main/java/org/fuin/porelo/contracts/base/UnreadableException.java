package org.fuin.porelo.contracts.base;

import java.io.Serial;
import java.util.List;

/**
 * A document that is not what its contract says; it names places and kinds, never what was sent.
 */
public final class UnreadableException extends RuntimeException {

    @Serial private static final long serialVersionUID = 1L;

    private final transient List<Fault> faults;

    /**
     * Makes the exception.
     *
     * @param faults Every fault, at least one.
     */
    public UnreadableException(final List<Fault> faults) {
        super("Not what the contract says: " + faults);
        if (faults.isEmpty()) {
            throw new IllegalArgumentException("No fault");
        }
        this.faults = List.copyOf(faults);
    }

    /**
     * Gives every fault.
     *
     * @return The faults, in the contract's order.
     */
    public List<Fault> faults() {
        return faults;
    }
}
