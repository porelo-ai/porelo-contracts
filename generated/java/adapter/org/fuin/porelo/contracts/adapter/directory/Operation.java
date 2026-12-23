package org.fuin.porelo.contracts.adapter.directory;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Directory. */
public enum Operation implements ContractOperation {
    /**
     * The SSH host keys the forge publishes for the host its repositories are reached at over ssh,
     * of every type, each as "&lt;type&gt; &lt;base64&gt;", such as "ssh-ed25519 &lt;base64&gt;".
     */
    HOST_KEYS("HostKeys", "host-keys", false, false, "api"),
    /**
     * Whether an installation token sees at least one repository; GitHub only (a forge without
     * installations leaves the function out).
     */
    INSTALLATION("Installation", "installation", false, false, "api", "token"),
    /**
     * A person's public SSH keys of one kind; only Ed25519 keys, each as "ssh-ed25519
     * &lt;base64&gt;".
     */
    KEYS("Keys", "keys", false, false, "api", "token", "login", "kind"),
    /** How a person stands in an organization. */
    MEMBERSHIP("Membership", "membership", false, false, "api", "token", "organization", "login"),
    /** A person's public profile. */
    PROFILE("Profile", "profile", false, false, "api", "token", "login"),
    /**
     * How far the token reaches for each thing a move asks of it in an organization, changing
     * nothing; one entry per need, in the order members, administration, contents, workflows.
     */
    REACH("Reach", "reach", false, false, "api", "token", "organization", "repository"),
    /**
     * One page of the repositories the token's account reaches, its own and those of others and of
     * organizations alike; cursor absent for the first page, absent in the answer after the last
     * one.
     */
    REACHABLE("Reachable", "reachable", false, false, "api", "token", "search", "cursor"),
    /**
     * One page of an organization's repositories; cursor absent for the first page, absent in the
     * answer after the last.
     */
    REPOSITORIES(
            "Repositories", "repositories", false, false, "api", "token", "organization", "cursor"),
    /**
     * The newest commit of a repository's default branch, a full commit id; absent for an empty
     * repository.
     */
    REVISION("Revision", "revision", false, false, "api", "token", "repository");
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
        return "Directory";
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
