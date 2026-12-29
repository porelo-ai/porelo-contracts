package org.fuin.porelo.contracts.adapter.ecosystem;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Ecosystem. */
public enum Operation implements ContractOperation {
    /** The files the tool's settings need so that it reaches these repositories. */
    CONFIGURE("Configure", "configure", false, false, "repositories", "extension"),
    /**
     * What the adapter recognizes of its tool in a directory, and in the files of the home the
     * person's own settings are in.
     */
    DETECT("Detect", "detect", false, false, "directory", "home"),
    /**
     * The credentials the tool's own settings hold for repositories and mirrors, asked when a
     * project file is made.
     */
    OFFERED_CREDENTIALS(
            "OfferedCredentials", "offered-credentials", false, false, "directory", "home"),
    /**
     * The plain secret of one server id, asked only after the person confirmed an offer of that id,
     * once for the id however many offers share it, and answered by it for every one: a basic
     * credential's password alone, a header credential's value.
     */
    OFFERED_SECRET("OfferedSecret", "offered-secret", false, false, "directory", "home", "id"),
    /**
     * Looks up, once, what Detect read: called only when a project file is made, never for a start
     * with a file.
     */
    RESOLVE("Resolve", "resolve", false, false, "directory", "home", "findings", "tools");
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
        return "Ecosystem";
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
