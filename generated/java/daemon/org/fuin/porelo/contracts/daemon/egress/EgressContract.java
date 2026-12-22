package org.fuin.porelo.contracts.daemon.egress;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Egress 1.0. */
public final class EgressContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "egress",
                    "Egress",
                    1,
                    0,
                    List.of(
                            new Function(
                                    "Egress",
                                    true,
                                    0,
                                    List.of(
                                            "Decide",
                                            "Egress",
                                            "NarrowTask",
                                            "Prompts",
                                            "Reach",
                                            "SetClearance",
                                            "SetEgress",
                                            "Sets",
                                            "WidenTask"))));

    private EgressContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
