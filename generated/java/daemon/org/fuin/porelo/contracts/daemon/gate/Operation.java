package org.fuin.porelo.contracts.daemon.gate;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Gate. */
public enum Operation implements ContractOperation {
    /**
     * Every adapter on this machine with its describe, Porelo's built-in git first, and the
     * instances the readable project files name per service, so an interface can offer them when a
     * credential is stored.
     */
    ADAPTERS("Adapters", "Gate", false, false),
    /**
     * Brings a pending push to its target, PendingPush.target: into the checkout of 'default' its
     * task was started in, to the central forge, or to each source.
     */
    APPROVE(
            "Approve",
            "Gate",
            false,
            false,
            "project",
            "upstream",
            "repository",
            "name",
            "branch",
            "signed",
            "commit"),
    /**
     * Reads the host's complete published arrival ledger directly, without sudo or a network
     * request.
     */
    ARRIVALS("Arrivals", "Gate", false, false, "project", "repository"),
    /**
     * Begins a task's run at the pull request its start recorded as its place, in this daemon,
     * which keeps every task's current run: its head pinned, its whole conversation read and
     * checked, and what passed handed to the task's mailbox.
     */
    BEGIN_RUN("BeginRun", "Gate", false, false, "task"),
    /** Opens a comment thread on lines of a waiting push, as the owner account. */
    COMMENT(
            "Comment",
            "Gate",
            false,
            false,
            "project",
            "repository",
            "name",
            "commit",
            "path",
            "side",
            "startLine",
            "endLine",
            "text",
            "replacement",
            "id"),
    /**
     * Every comment and reply of a waiting push, as SARIF in Porelo's profile, one page at a time,
     * the oldest thread first.
     */
    COMMENTS("Comments", "Gate", false, false, "project", "repository", "name", "cursor"),
    /** Tries one SSH identity without saving a credential or publishing work. */
    CREDENTIAL_TRY_PUSH(
            "CredentialTryPush",
            "Gate",
            false,
            false,
            "project",
            "repository",
            "refspec",
            "source",
            "id"),
    /** Decides one held item, if its content is still the one shown. */
    DECIDE_ITEM("DecideItem", "Gate", false, false, "task", "id", "digest", "decision"),
    /**
     * Changes the text of one held outgoing comment or reply, if its content is still the one
     * shown.
     */
    EDIT_ITEM("EditItem", "Gate", false, false, "task", "id", "digest", "text"),
    /** The file a held comment is on, whole on both sides, each read at the comment's path. */
    HELD_ITEM_FILE("HeldItemFile", "Gate", false, false, "task", "id"),
    /**
     * The undecided held items and the released ones that did not arrive, oldest first, in pages.
     */
    HELD_ITEMS("HeldItems", "Gate", false, false, "task", "cursor"),
    /**
     * Clears pending work that was merged elsewhere and pushed, once the upstream's 'branch' holds
     * its commit - fetched with this machine's own credential.
     */
    LANDED("Landed", "Gate", false, false, "project", "upstream", "repository", "name", "branch"),
    /** What is waiting at a project's gate. */
    PENDING("Pending", "Gate", false, false, "project", "upstream", "repository"),
    /**
     * Pending work as a git bundle, for a person who merges it on their own computer - signed with
     * their own key - and pushes it: what is on the pending ref and on no branch in the mirror (the
     * whole history when the mirror has no branch; the commit alone when a branch already holds
     * it).
     */
    PENDING_BUNDLE(
            "PendingBundle",
            "Gate",
            false,
            false,
            "project",
            "upstream",
            "repository",
            "name",
            "branch"),
    /**
     * Reads open reviews the daemon account's person token can see in this project's carried
     * repositories.
     */
    PULL_REQUESTS("PullRequests", "Gate", false, false, "project"),
    /**
     * The rest of a PullRequests reading or a WatchPullRequests snapshot that did not fit its
     * reply, page by page: positions run through pullRequests and then ended, so putting the pages
     * after the first reply gives each list whole, in its order, every row once.
     */
    PULL_REQUESTS_PAGE("PullRequestsPage", "Gate", false, false, "project", "reading", "from"),
    /**
     * The person's gathered release of approved host main, using the same flow as porelo host push.
     */
    PUSH_TO_CENTRAL("PushToCentral", "Gate", true, false, "project", "repositories"),
    /** Drops a pending push. */
    REJECT(
            "Reject",
            "Gate",
            false,
            false,
            "project",
            "upstream",
            "repository",
            "name",
            "reviewed",
            "reason",
            "force"),
    /**
     * Answers a thread of a waiting push, as the owner account; open or resolved, the thread keeps
     * its state.
     */
    REPLY(
            "Reply",
            "Gate",
            false,
            false,
            "project",
            "repository",
            "name",
            "commit",
            "thread",
            "text",
            "id"),
    /** Sets a thread of a waiting push resolved, or open again with reopen. */
    RESOLVE_THREAD(
            "ResolveThread",
            "Gate",
            false,
            false,
            "project",
            "repository",
            "name",
            "thread",
            "reopen"),
    /** What a pending push contains, so it can be judged before it is forwarded. */
    REVIEW(
            "Review",
            "Gate",
            false,
            false,
            "project",
            "upstream",
            "repository",
            "name",
            "against",
            "ignoreLineEndings"),
    /**
     * What is open at a place for one task, and the place's decision, read anew from the gate's
     * records and the forge's answer at each call; Porelo stores nothing for it and starts nothing.
     */
    REVIEW_OPEN("ReviewOpen", "Gate", false, false, "project", "place", "task"),
    /**
     * The rest of a Review that did not fit its reply, page by page, for the commit that Review
     * answered.
     */
    REVIEW_PAGE(
            "ReviewPage",
            "Gate",
            false,
            false,
            "project",
            "upstream",
            "repository",
            "name",
            "commit",
            "against",
            "ignoreLineEndings",
            "part",
            "from"),
    /**
     * How much of a waiting push's review is still open, as the daemon counts it, for whoever
     * decides the push.
     */
    REVIEW_SUMMARY(
            "ReviewSummary", "Gate", false, false, "project", "repository", "name", "commit"),
    /**
     * Makes the prepared merge of exactly the two commits shown, signs it with the key chosen
     * through the person's ssh-agent, checks the signature against that key alone and pushes it.
     */
    SIGNED_MERGE_MAKE(
            "SignedMergeMake",
            "Gate",
            false,
            false,
            "preparation",
            "commit",
            "branchCommit",
            "fingerprint"),
    /**
     * Prepares, on the person's own computer, the merge of work another machine holds, to be signed
     * with a key that never leaves this one: fetches the branch with the person's own credential
     * for the repository, checks that the bundle holds exactly the commit named, tries the merge
     * and answers what it would be.
     */
    SIGNED_MERGE_PREPARE(
            "SignedMergePrepare",
            "Gate",
            false,
            false,
            "project",
            "name",
            "commit",
            "bundle",
            "address",
            "branch"),
    /**
     * Whether a git commit carries a valid SSH signature by a signer its caller allows, for the
     * window to judge a commit before it pushes it.
     */
    VERIFY_COMMIT_SIGNATURE(
            "VerifyCommitSignature", "Gate", false, false, "commit", "allowedSigners"),
    /** Without a stream, one snapshot as PullRequests. */
    WATCH_PULL_REQUESTS("WatchPullRequests", "Gate", true, false, "project");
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
        return "Gate";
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
