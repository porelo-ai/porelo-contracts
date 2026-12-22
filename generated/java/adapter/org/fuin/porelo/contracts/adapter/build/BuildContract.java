package org.fuin.porelo.contracts.adapter.build;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Build 4.0. */
public final class BuildContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "build",
                    "Build",
                    4,
                    0,
                    List.of(
                            new Function("read-status", true, 0, List.of("Build", "Head")),
                            new Function("read-log", false, 0, List.of("Build"))));

    private BuildContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
