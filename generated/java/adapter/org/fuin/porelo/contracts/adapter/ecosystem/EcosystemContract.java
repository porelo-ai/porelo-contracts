package org.fuin.porelo.contracts.adapter.ecosystem;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Ecosystem 5.0. */
public final class EcosystemContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "build-tool",
                    "Ecosystem",
                    5,
                    0,
                    List.of(
                            new Function("detect", true, 0, List.of("Detect")),
                            new Function("configure", true, 0, List.of("Configure")),
                            new Function("resolve", false, 0, List.of("Resolve")),
                            new Function(
                                    "offered-credentials", false, 0, List.of("OfferedCredentials")),
                            new Function("offered-secret", false, 0, List.of("OfferedSecret"))));

    private EcosystemContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
