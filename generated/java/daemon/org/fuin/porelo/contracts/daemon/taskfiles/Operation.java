package org.fuin.porelo.contracts.daemon.taskfiles;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of TaskFiles. */
public enum Operation implements ContractOperation {
    /** The files and folders in one folder of a task, one level, for the person alone. */
    FILES_OF("FilesOf", "TakeOut", false, false, "task", "path", "hidden", "from"),
    /** Hands a file to a running task. */
    HAND_IN(
            "HandIn",
            "TaskFiles",
            false,
            false,
            "task",
            "name",
            "bytes",
            "sha256",
            "offset",
            "part"),
    /** Hands a file a task's porelo-mcp fetched into that task, and says from which address. */
    HAND_IN_FETCHED(
            "HandInFetched",
            "TaskFiles",
            false,
            false,
            "name",
            "bytes",
            "sha256",
            "offset",
            "part",
            "from"),
    /**
     * Every hand-in, replacement and removal under a task's name, oldest first: of every run that
     * carried the name, told apart by 'run' - and also after the task is gone, since the record is
     * kept in the state directory.
     */
    HAND_INS("HandIns", "TaskFiles", false, false, "task"),
    /** Takes a handed-in file out of /porelo/files again. */
    TAKE_BACK("TakeBack", "TaskFiles", false, false, "task", "name"),
    /** Takes one file out of a task, in parts, for the person alone. */
    TAKE_OUT("TakeOut", "TakeOut", false, false, "task", "path", "accepted", "offset", "copy");
    private final String call;

    private final String function;

    private final boolean streams;

    private final boolean streamsOnly;

    private final Set<String> members;

    Operation(
            final String call,
            final String function,
            final boolean streams,
            final boolean streamsOnly,
            final String... members) {
        this.call = call;
        this.function = function;
        this.streams = streams;
        this.streamsOnly = streamsOnly;
        this.members = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(members)));
    }

    @Override
    public String contract() {
        return "TaskFiles";
    }

    @Override
    public String call() {
        return call;
    }

    @Override
    public String function() {
        return function;
    }

    @Override
    public boolean streams() {
        return streams;
    }

    @Override
    public boolean streamsOnly() {
        return streamsOnly;
    }

    @Override
    public Set<String> members() {
        return members;
    }
}
