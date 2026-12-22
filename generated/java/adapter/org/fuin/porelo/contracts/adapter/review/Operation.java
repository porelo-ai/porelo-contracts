package org.fuin.porelo.contracts.adapter.review;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Review. */
public enum Operation implements ContractOperation {
    /** The account the lent token stands for at the instance. */
    ACCOUNT("Account", "account", false, false, "api", "token"),
    /**
     * Approves the pull request at head, as the account the token stands for; head is the full
     * commit id approved, and a pull request whose head has moved is HeadMoved, approving nothing.
     */
    APPROVE("Approve", "approve", false, false, "api", "token", "url", "head"),
    /** Closes a pull request without merging it; optional function close. */
    CLOSE("Close", "close", false, false, "api", "token", "url", "comment"),
    /**
     * One page of a pull request's whole conversation: document is one profile 2 document of
     * porelo/documentKind page, which states its own completeness, at most 100 results and 1 MiB.
     */
    COMMENTS("Comments", "read", false, false, "api", "token", "url", "cursor"),
    /**
     * Forks the repository upstream names into the account the token stands for, or answers the
     * fork already there; optional function fork.
     */
    FORK("Fork", "fork", false, false, "api", "token", "upstream"),
    /**
     * Merges the pull request at head into its base, as the forge's default merge does, as the
     * account the token stands for; a pull request whose head has moved is HeadMoved, merging
     * nothing.
     */
    MERGE("Merge", "merge", false, false, "api", "token", "url", "head"),
    /**
     * Opens a pull request into the default branch of the repository upstream names, from a branch
     * of the repository the account from owns (its fork of upstream; absent, upstream itself), or
     * answers the one already open from that owner's branch, matched by owner and branch together,
     * never by the branch alone: url is its https address, opened whether this call opened it.
     */
    OPEN_PULL_REQUEST(
            "OpenPullRequest",
            "open",
            false,
            false,
            "api",
            "token",
            "upstream",
            "branch",
            "title",
            "from",
            "body"),
    /** Writes one released result: document is one profile 2 submission of exactly one result. */
    POST("Post", "comment", false, false, "api", "token", "url", "document", "opens"),
    /** A pull request's facts, by its review address. */
    PULL_REQUEST("PullRequest", "read", false, false, "api", "token", "url"),
    /**
     * The open pull request into the repository upstream names, as the project file names it, from
     * a branch of the repository the account from owns; from absent, a branch of upstream itself.
     */
    PULL_REQUEST_OF(
            "PullRequestOf", "read", false, false, "api", "token", "upstream", "branch", "from"),
    /**
     * One page of a repository's pull requests in one state, newest first; author absent lists
     * every author's.
     */
    PULL_REQUESTS(
            "PullRequests",
            "list",
            false,
            false,
            "api",
            "token",
            "upstream",
            "state",
            "author",
            "cursor"),
    /** Marks one thread of the pull request resolved, as the account the token stands for. */
    RESOLVE("Resolve", "thread-resolve", false, false, "api", "token", "url", "thread"),
    /** How the instance grants a token to a person's sign-in; optional function sign-in. */
    SIGN_IN("SignIn", "sign-in", false, false, "api", "clientId");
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
        return "Review";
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
