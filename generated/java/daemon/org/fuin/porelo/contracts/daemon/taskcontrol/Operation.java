package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of TaskControl. */
public enum Operation implements ContractOperation {
    /** Agent binaries installed on this machine. */
    AGENTS("Agents", "TaskControl", false, false),
    /** Whether work could start here, asked before anything is created. */
    CAN_START(
            "CanStart",
            "TaskControl",
            false,
            false,
            "project",
            "repository",
            "noGate",
            "allRepositories",
            "readOnly",
            "given",
            "effort",
            "task",
            "short",
            "noAgent",
            "agent",
            "provider",
            "credentialType",
            "credentials",
            "parameters",
            "branch",
            "online",
            "from",
            "fromLanded",
            "goesOnIn",
            "upstream",
            "rights",
            "toolGrants",
            "readLanded",
            "projectServices",
            "place",
            "sources",
            "checkout"),
    /** The pull requests open from a branch of a checkout's own repository, in pages. */
    CHECKOUT_PULL_REQUESTS(
            "CheckoutPullRequests", "TaskControl", false, false, "checkout", "branch", "cursor"),
    /** Closes the open view of a task's virtual screen, whoever opened it. */
    CLOSE_VIEW("CloseView", "TaskControl", false, false, "task"),
    /** What this daemon offers and what it protects a task with, in one answer. */
    DESCRIBE("Describe", "TaskControl", false, false),
    /** Who answers here, and which contracts it serves at which version. */
    INFO("Info", "TaskControl", false, false),
    /** Every task on this machine, running or stopped. */
    LIST("List", "TaskControl", false, false),
    /** Every project this machine knows, one row each. */
    PROJECTS("Projects", "TaskControl", false, false),
    /** Removes a task: its container, its state, and the workspace inside it. */
    REMOVE("Remove", "TaskControl", false, false, "task", "rescue", "force"),
    /**
     * The file a task hands back, as the host took it, read from this machine's files alone: also
     * after its container is gone and after the task was removed, until the next start of its name,
     * which forgets it.
     */
    RESULT("Result", "TaskControl", false, false, "task", "now"),
    /**
     * What a task's terminal session shows, read without attaching: for work in a terminal, which
     * has no log to follow.
     */
    SCREEN("Screen", "TaskControl", false, false, "task", "last", "escapes"),
    /** The task shows its person a picture: a file in its /workspace. */
    SHOW("Show", "TaskControl", false, false, "task", "path"),
    /** Starts a task: creates one that is not there, or brings back one that is stopped. */
    START(
            "Start",
            "TaskControl",
            true,
            false,
            "task",
            "short",
            "display",
            "project",
            "agent",
            "provider",
            "credentialType",
            "waitForSignIn",
            "stopOnExit",
            "endWithAgent",
            "tokenHours",
            "upstream",
            "repository",
            "credentials",
            "parameters",
            "branch",
            "online",
            "from",
            "fromLanded",
            "goesOnIn",
            "noGate",
            "allRepositories",
            "readOnly",
            "result",
            "given",
            "screenGiven",
            "dryRun",
            "clearance",
            "rm",
            "now",
            "mode",
            "noAgent",
            "prompt",
            "openSession",
            "model",
            "effort",
            "maxTurns",
            "subagents",
            "minutes",
            "callerKey",
            "certifiedAhead",
            "certificateMeantToEnd",
            "conversation",
            "certify",
            "steps",
            "rights",
            "toolGrants",
            "readLanded",
            "projectServices",
            "place",
            "sources",
            "checkout",
            "hostDirectory",
            "hostDirectoryAccepted",
            "runtimeNoticeShown"),
    /**
     * Has an agent review one open pull request of a checkout's repository, in a task of 'default'.
     */
    START_REVIEW(
            "StartReview",
            "TaskControl",
            true,
            false,
            "checkout",
            "url",
            "agent",
            "text",
            "certify",
            "online"),
    /** Stops a task and the helpers Porelo started beside it. */
    STOP("Stop", "TaskControl", false, false, "task"),
    /** Ends a start under way, whoever began it, before its container exists and after. */
    STOP_START("StopStart", "TaskControl", false, false, "id"),
    /** Reads one of a task's log files, and asked for a stream follows it as it is written. */
    TAIL("Tail", "TaskControl", true, false, "task", "log", "last", "formatted"),
    /** The same answer, again whenever it changes. */
    WATCH("Watch", "TaskControl", true, false);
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
        return "TaskControl";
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
