package org.fuin.porelo.contracts.planner;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;

/** The contract Planner 2.0. */
public final class PlannerContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT = new Contract("planner", "Planner", 2, 0, List.of());

    private PlannerContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
