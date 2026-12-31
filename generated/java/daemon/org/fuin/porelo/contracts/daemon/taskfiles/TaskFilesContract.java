package org.fuin.porelo.contracts.daemon.taskfiles;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract TaskFiles 1.3. */
public final class TaskFilesContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "task-files",
                    "TaskFiles",
                    1,
                    3,
                    List.of(
                            new Function(
                                    "TaskFiles",
                                    true,
                                    0,
                                    List.of("HandIn", "HandInFetched", "HandIns", "TakeBack")),
                            new Function("TakeOut", false, 3, List.of("FilesOf", "TakeOut"))));

    private TaskFilesContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
