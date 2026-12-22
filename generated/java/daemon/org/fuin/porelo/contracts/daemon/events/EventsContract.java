package org.fuin.porelo.contracts.daemon.events;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Events 1.0. */
public final class EventsContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "events",
                    "Events",
                    1,
                    0,
                    List.of(new Function("Events", true, 0, List.of("Events", "VerifyEvents"))));

    private EventsContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
