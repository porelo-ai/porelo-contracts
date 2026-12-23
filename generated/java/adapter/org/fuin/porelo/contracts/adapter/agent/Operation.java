package org.fuin.porelo.contracts.adapter.agent;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Agent. */
public enum Operation implements ContractOperation {
    /** build-command assembles a sandboxed command for the requested run. */
    BUILD_COMMAND(
            "BuildCommand",
            "build-command",
            false,
            false,
            "prompt",
            "model",
            "maxTurns",
            "resumeSession",
            "verbose",
            "machineReadable",
            "subagents"),
    /** container-setup returns files to place before the agent runs; it writes nothing itself. */
    CONTAINER_SETUP(
            "ContainerSetup",
            "container-setup",
            false,
            false,
            "token",
            "credentialType",
            "workspace",
            "endpoint",
            "provider",
            "subagents",
            "mcpServers"),
    /** The definition's data, including resume support and session id locations. */
    DEFINITION("Definition", "definition", false, false),
    /** ended reads one line; an absent ended member means this line is not the end of a run. */
    ENDED("Ended", "ended", false, false, "line"),
    /**
     * extract-credential reads a sign-in from the supplied directory; no credential is found when
     * found is false.
     */
    EXTRACT_CREDENTIAL(
            "ExtractCredential", "extract-credential", false, false, "configDirectory", "provider"),
    /** find reports what the agent recognizes on this machine, never a credential's value. */
    FIND("Find", "find", false, false, "configDirectory"),
    /** format-log covers both batch formatting and streaming a file. */
    FORMAT("Format", "format-log", false, false, "lines"),
    /** Answers as a stream alone. */
    FORMAT_LOG("FormatLog", "format-log", true, true, "source"),
    /** headless returns the command-line flags for a non-interactive run. */
    HEADLESS("Headless", "headless", false, false),
    /** image-layer returns the container-build fragments the agent contributes. */
    IMAGE_LAYER("ImageLayer", "image-layer", false, false),
    /** read-usage reads one answer's usage. */
    READ_USAGE(
            "ReadUsage",
            "read-usage",
            false,
            false,
            "target",
            "request",
            "stream",
            "events",
            "status",
            "headers"),
    /** tool-events returns each event with the index of its line in the supplied batch. */
    TOOL_EVENTS("ToolEvents", "tool-events", false, false, "lines");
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
        return "Agent";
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
