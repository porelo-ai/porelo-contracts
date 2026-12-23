package org.fuin.porelo.contracts.daemon.taskcare;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract TaskCare 1.1. */
public final class TaskCareContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "task-care",
                    "TaskCare",
                    1,
                    1,
                    List.of(
                            new Function(
                                    "TaskCare",
                                    true,
                                    0,
                                    List.of(
                                            "ImageSettings",
                                            "Label",
                                            "LiftStartsHold",
                                            "Panic",
                                            "Prepare",
                                            "RefreshTask",
                                            "WorkHeld"))));

    private TaskCareContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
