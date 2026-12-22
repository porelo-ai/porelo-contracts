package org.fuin.porelo.contracts.messaging.filter;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Filter 1.0. */
public final class FilterContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "filter",
                    "Filter",
                    1,
                    0,
                    List.of(
                            new Function("mailbox", true, 0, List.of()),
                            new Function("inbound", true, 0, List.of()),
                            new Function("screen", true, 0, List.of())));

    private FilterContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
