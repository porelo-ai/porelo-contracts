package org.fuin.porelo.contracts.daemon.taskreports;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract TaskReports 1.1. */
public final class TaskReportsContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "task-reports",
                    "TaskReports",
                    1,
                    1,
                    List.of(
                            new Function(
                                    "TaskReports",
                                    true,
                                    0,
                                    List.of(
                                            "Done",
                                            "Report",
                                            "Reports",
                                            "Shown",
                                            "ShownContent"))));

    private TaskReportsContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
