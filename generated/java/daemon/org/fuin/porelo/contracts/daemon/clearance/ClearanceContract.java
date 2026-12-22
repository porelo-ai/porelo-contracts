package org.fuin.porelo.contracts.daemon.clearance;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Clearance 1.0. */
public final class ClearanceContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "clearance",
                    "Clearance",
                    1,
                    0,
                    List.of(
                            new Function(
                                    "Clearance",
                                    true,
                                    0,
                                    List.of("Report", "Subscribe", "Verdict"))));

    private ClearanceContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
