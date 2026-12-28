package org.fuin.porelo.contracts.daemon.setup;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Setup 1.0. */
public final class SetupContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "setup",
                    "Setup",
                    1,
                    0,
                    List.of(
                            new Function("set-up", true, 0, List.of()),
                            new Function("inspect", true, 0, List.of()),
                            new Function("take-off", true, 0, List.of()),
                            new Function("record", true, 0, List.of())));

    private SetupContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
