package org.fuin.porelo.contracts.adapter.adapter;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;

/** The contract Adapter 2.0. */
public final class AdapterContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT = new Contract("adapter", "Adapter", 2, 0, List.of());

    private AdapterContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
