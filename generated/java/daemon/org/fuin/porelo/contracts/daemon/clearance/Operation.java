package org.fuin.porelo.contracts.daemon.clearance;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Clearance. */
public enum Operation implements ContractOperation {
    /**
     * Reports one connection the task's network block stopped, and answers when it is decided: when
     * a person answers or the question runs out.
     */
    REPORT("Report", "Clearance", false, false, "destination", "protocol", "port", "prefix"),
    /**
     * Every blocked connection of the task to a bare address, as it happens, for whatever wants to
     * watch - a desktop client, a terminal, the daemon.
     */
    SUBSCRIBE("Subscribe", "Clearance", true, true),
    /**
     * Answers a question, so a decision can come from somewhere other than the notification Porelo
     * itself raised.
     */
    VERDICT("Verdict", "Clearance", false, false, "key", "address", "allow", "by");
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
        return "Clearance";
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
