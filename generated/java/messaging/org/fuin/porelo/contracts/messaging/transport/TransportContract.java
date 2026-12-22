package org.fuin.porelo.contracts.messaging.transport;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Transport 1.0. */
public final class TransportContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "transport",
                    "Transport",
                    1,
                    0,
                    List.of(
                            new Function("send", true, 0, List.of()),
                            new Function("poll", false, 0, List.of()),
                            new Function("receipt", false, 0, List.of()),
                            new Function("read", false, 0, List.of()),
                            new Function("setup", false, 0, List.of()),
                            new Function("enroll", false, 0, List.of()),
                            new Function("retire", false, 0, List.of()),
                            new Function("close", false, 0, List.of()),
                            new Function("join", false, 0, List.of()),
                            new Function("part", false, 0, List.of()),
                            new Function("members", false, 0, List.of()),
                            new Function("clear", false, 0, List.of()),
                            new Function("settings", false, 0, List.of()),
                            new Function("admit", false, 0, List.of()),
                            new Function("dismiss", false, 0, List.of())));

    private TransportContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
