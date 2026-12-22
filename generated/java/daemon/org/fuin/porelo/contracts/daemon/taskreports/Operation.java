package org.fuin.porelo.contracts.daemon.taskreports;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of TaskReports. */
public enum Operation implements ContractOperation {
    /**
     * The task's own declaration of how its work ended, carried only by a task socket whose
     * project's mcp.methods includes Done.
     */
    DONE("Done", "TaskReports", false, false, "task", "outcome", "why"),
    /**
     * The task reports back to whoever started it: plain text and a one-line kind, kept with the
     * task's records and numbered in the task's own sequence.
     */
    REPORT("Report", "TaskReports", false, false, "task", "kind", "text"),
    /**
     * The reports after `after` (all when absent), oldest first, at most 1 MiB; `more` when some
     * were left out.
     */
    REPORTS("Reports", "TaskReports", false, false, "task", "after"),
    /**
     * The task's kept drafts, oldest first, then, asked for a stream, one answer per change: a new
     * draft, or one it was sent pushed out, again with dropped: true; each change is sent once.
     */
    SHOWN("Shown", "TaskReports", true, false, "task"),
    /**
     * The kept bytes of one draft from offset (0 when absent), standard base64, at most 262,144
     * bytes decoded per answer; more when bytes follow.
     */
    SHOWN_CONTENT("ShownContent", "TaskReports", false, false, "task", "number", "offset");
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
        return "TaskReports";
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
