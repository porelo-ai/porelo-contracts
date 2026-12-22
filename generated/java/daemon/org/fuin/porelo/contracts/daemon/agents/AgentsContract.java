package org.fuin.porelo.contracts.daemon.agents;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Agents 1.0. */
public final class AgentsContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "agents",
                    "Agents",
                    1,
                    0,
                    List.of(
                            new Function(
                                    "Agents",
                                    true,
                                    0,
                                    List.of(
                                            "AgentSignInStart",
                                            "AgentSignInWait",
                                            "AgentSignIns",
                                            "Ecosystems",
                                            "Installable",
                                            "Models",
                                            "Providers"))));

    private AgentsContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
