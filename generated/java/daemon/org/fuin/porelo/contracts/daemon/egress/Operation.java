package org.fuin.porelo.contracts.daemon.egress;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Egress. */
public enum Operation implements ContractOperation {
    /** Answers one prompt. */
    DECIDE("Decide", "Egress", false, false, "task", "key", "address", "allow"),
    /** What a project may reach, and who granted each host. */
    EGRESS("Egress", "Egress", false, false, "project", "repository", "agent"),
    /**
     * Takes names back from a running task, and optionally says what to write into its project
     * file.
     */
    NARROW_TASK("NarrowTask", "Egress", false, false, "task", "domains", "scope", "dryRun"),
    /** Blocked connections to bare addresses, from every running task, as they happen. */
    PROMPTS("Prompts", "Egress", true, true),
    /** What a task on this machine can reach, hold, spend and produce, and what bounds each. */
    REACH("Reach", "Egress", false, false, "task"),
    /** Turns enforcement on or off on a task that is already running. */
    SET_CLEARANCE("SetClearance", "Egress", false, false, "task", "mode", "dryRun"),
    /**
     * Says what a change to what a project may reach would do, and the egress section a person
     * writes for it.
     */
    SET_EGRESS(
            "SetEgress",
            "Egress",
            false,
            false,
            "project",
            "repository",
            "addSets",
            "removeSets",
            "addDomains",
            "removeDomains",
            "dryRun"),
    /** The curated egress sets installed on this machine. */
    SETS("Sets", "Egress", false, false),
    /** Gives a task that is already running somewhere new to reach. */
    WIDEN_TASK("WidenTask", "Egress", false, false, "task", "domains", "scope", "dryRun");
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
        return "Egress";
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
