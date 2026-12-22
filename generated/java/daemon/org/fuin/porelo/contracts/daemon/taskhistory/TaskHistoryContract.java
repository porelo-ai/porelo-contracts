package org.fuin.porelo.contracts.daemon.taskhistory;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract TaskHistory 1.0. */
public final class TaskHistoryContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "task-history",
                    "TaskHistory",
                    1,
                    0,
                    List.of(
                            new Function(
                                    "TaskHistory",
                                    true,
                                    0,
                                    List.of(
                                            "LogArchive",
                                            "LogBefore",
                                            "Logs",
                                            "RecordCalls",
                                            "Records",
                                            "ScreenBefore",
                                            "Usage"))));

    private TaskHistoryContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
