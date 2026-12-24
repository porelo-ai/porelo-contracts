package org.fuin.porelo.contracts.daemon.taskfiles;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract TaskFiles 1.2. */
public final class TaskFilesContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "task-files",
                    "TaskFiles",
                    1,
                    2,
                    List.of(
                            new Function(
                                    "TaskFiles",
                                    true,
                                    0,
                                    List.of("HandIn", "HandInFetched", "HandIns", "TakeBack"))));

    private TaskFilesContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
