package org.fuin.porelo.contracts.daemon.machine;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Machine 1.1. */
public final class MachineContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "machine",
                    "Machine",
                    1,
                    1,
                    List.of(
                            new Function(
                                    "Machine",
                                    true,
                                    0,
                                    List.of(
                                            "AccountSettings",
                                            "Checkout",
                                            "Doctor",
                                            "Folder",
                                            "Installation",
                                            "Limits",
                                            "McpMethods",
                                            "Node",
                                            "Process",
                                            "Tighten"))));

    private MachineContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
