package org.fuin.porelo.contracts.daemon.taskcare;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of TaskCare. */
public enum Operation implements ContractOperation {
    /**
     * What a task's image was built with, as the image recorded it at its build, whatever the
     * settings say now.
     */
    IMAGE_SETTINGS("ImageSettings", "TaskCare", false, false, "task"),
    /** Gives a task a changeable caption, or removes one. */
    LABEL("Label", "TaskCare", false, false, "task", "label"),
    /**
     * The person's Go on: lifts the hold kind/id for this account alone; no other account on the
     * host is released.
     */
    LIFT_STARTS_HOLD("LiftStartsHold", "TaskCare", false, false, "kind", "id"),
    /**
     * Stops every running task and every helper any of them started, and holds the account's
     * unattended starts until the person lifts the hold (see hold below); a stop with nothing
     * running holds them too.
     */
    PANIC("Panic", "TaskCare", false, false, "dryRun"),
    /** Builds a project's task image without starting anything. */
    PREPARE("Prepare", "TaskCare", true, false, "project", "agent", "rebuild", "dryRun"),
    /**
     * Brings a task's repository at the gate up to its source - the checkout it was started in, or
     * its remote - and, when a branch moved, tells its agent through its mailbox, so 'git fetch
     * porelo' in the task brings it.
     */
    REFRESH_TASK("RefreshTask", "TaskCare", false, false, "task"),
    /** What a task holds that never reached the gate. */
    WORK_HELD("WorkHeld", "TaskCare", false, false, "task");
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
        return "TaskCare";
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
