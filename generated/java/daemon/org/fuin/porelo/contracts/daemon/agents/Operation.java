package org.fuin.porelo.contracts.daemon.agents;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Agents. */
public enum Operation implements ContractOperation {
    /**
     * Starts an agent's own login on this machine, at most one per agent: one already running -
     * started here or by 'porelo vault login' in a terminal - is answered instead, with started
     * false.
     */
    AGENT_SIGN_IN_START("AgentSignInStart", "Agents", false, false, "agent", "force", "remote"),
    /**
     * Waits until an agent's sign-in ends, at most 30 minutes, and answers whether the vault holds
     * its credential then - read from the vault, never from how the login exited.
     */
    AGENT_SIGN_IN_WAIT("AgentSignInWait", "Agents", false, false, "agent"),
    /** Each installed agent's sign-in state, read from the vault once. */
    AGENT_SIGN_INS("AgentSignIns", "Agents", false, false),
    /**
     * The ecosystem adapters installed on this machine and, for a checkout, what each would place
     * there at a first start, found as FirstStart finds them: the account's own directory first,
     * then the packaged one, each asked Detect with the checkout's directory and the person's home.
     */
    ECOSYSTEMS("Ecosystems", "Agents", false, false, "checkout"),
    /** What this machine could install, from its own package source. */
    INSTALLABLE("Installable", "Agents", false, false),
    /** The models a provider offers this machine, for a person to pick a start's model from. */
    MODELS("Models", "Agents", false, false, "provider", "agent", "fresh"),
    /** Which model providers this machine has, and which of them work could start against. */
    PROVIDERS("Providers", "Agents", false, false);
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
        return "Agents";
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
