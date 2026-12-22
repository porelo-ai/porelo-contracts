package org.fuin.porelo.contracts.daemon.taskhistory;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of TaskHistory. */
public enum Operation implements ContractOperation {
    /** Keeps a task's logs, and what Porelo says about it, in one archive on this machine. */
    LOG_ARCHIVE("LogArchive", "TaskHistory", false, false, "task", "withAgentOutput"),
    /** A task log's lines before a position, for a client scrolling up past what Tail sent. */
    LOG_BEFORE(
            "LogBefore",
            "TaskHistory",
            false,
            false,
            "task",
            "log",
            "of",
            "before",
            "lines",
            "formatted"),
    /** Which logs a task has. */
    LOGS("Logs", "TaskHistory", false, false, "task"),
    /**
     * The rest of one record's tool calls, page by page, in the record's order, for the record as
     * Records answered it.
     */
    RECORD_CALLS(
            "RecordCalls",
            "TaskHistory",
            false,
            false,
            "project",
            "task",
            "startedAt",
            "updatedAt",
            "from"),
    /**
     * Answers a project's task records whose task ended at since or later, or works still, removed
     * tasks' among them, oldest start first.
     */
    RECORDS("Records", "TaskHistory", false, false, "project", "since", "from"),
    /**
     * A terminal session's earlier output, from the recording porelod keeps of it, for scrolling
     * past the lines Screen gives.
     */
    SCREEN_BEFORE(
            "ScreenBefore",
            "TaskHistory",
            false,
            false,
            "task",
            "of",
            "before",
            "lines",
            "escapes"),
    /**
     * Reads current usage or the last retained record of a removed task, without network access.
     */
    USAGE("Usage", "TaskHistory", false, false, "task");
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
        return "TaskHistory";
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
