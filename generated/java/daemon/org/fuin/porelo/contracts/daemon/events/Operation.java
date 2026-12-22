package org.fuin.porelo.contracts.daemon.events;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Events. */
public enum Operation implements ContractOperation {
    /**
     * The account's event log: every security-relevant event of this node - an approval or
     * rejection, a clearance at run time, a hand-in, a credential a start gave, a project file
     * applied, every task stopped at once - one line each, hash-chained, and each line's hash
     * anchored in the user's systemd journal, which the account can append to but not rewrite.
     */
    EVENTS("Events", "Events", false, false, "since"),
    /** Checks the log's chain, and every line against the hashes the user's journal holds. */
    VERIFY_EVENTS("VerifyEvents", "Events", false, false);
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
        return "Events";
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
