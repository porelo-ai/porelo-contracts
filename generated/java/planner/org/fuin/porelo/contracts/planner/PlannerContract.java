package org.fuin.porelo.contracts.planner;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;

/** The contract Planner 3.4. */
public final class PlannerContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT = new Contract("planner", "Planner", 3, 4, List.of());

    private PlannerContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
