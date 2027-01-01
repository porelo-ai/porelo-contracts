package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract TaskControl 1.18. */
public final class TaskControlContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "task-control",
                    "TaskControl",
                    1,
                    18,
                    List.of(
                            new Function(
                                    "TaskControl",
                                    true,
                                    0,
                                    List.of(
                                            "Agents",
                                            "CanStart",
                                            "CheckoutPullRequests",
                                            "CloseView",
                                            "Describe",
                                            "Info",
                                            "List",
                                            "Projects",
                                            "Remove",
                                            "Result",
                                            "Screen",
                                            "Show",
                                            "Start",
                                            "StartReview",
                                            "Stop",
                                            "StopStart",
                                            "Tail",
                                            "Watch")),
                            new Function("HostDirectory", false, 16, List.of())));

    private TaskControlContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
