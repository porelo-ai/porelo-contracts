import "@typespec/http";
import "@typespec/openapi";
import "@typespec/streams";
import "@typespec/events";
import "@typespec/sse";
import "../common/main.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;
using TypeSpec.Events;
using TypeSpec.SSE;
using Porelo.Common;

/** The review of what tasks pushed, and the way of approved work into its checkout or to its forge. */
@service(#{ title: "Gate" })
@info(#{ version: "1.9" })
@extension("x-porelo-contract", #{
    service: "gate",
    contract: "Gate",
    functions: #[
        #{ name: "Gate", mandatory: true, since: 0 },
    ],
})
namespace Porelo.Gate;

/** What every call of this contract may answer instead. */
alias Errors =
    | CommonErrors
    | CentralVaultShut
    | MissingCentralToken
    | CentralTokenRefused
    | NothingToPush
    | HostPushTokenUnavailable
    | CentralPushRefused
    | CentralPushUncertain
    | HostPushRefused
    | PullRequestsReadingGone
    | MissingHostForgeToken
    | HostPullRequestsRefused
    | ReviewTooLarge
    | PushTooLarge
    | SourcePushRefused
    | BundleTooLarge
    | AlreadyUpstream
    | MovedSinceReview
    | NewerPushWaits
    | CommitNotNamed
    | BranchRequired
    | BranchRefused
    | BranchExists
    | BranchCheckedOut
    | HeadNotInGate
    | NoSuchItem
    | DigestChanged
    | AlreadyDecided
    | Lapsed
    | NoSuchPush
    | AnchorOutsideBlob
    | NotARegularFile
    | FixOutsideAnchor
    | OldSideFix
    | TextRefused
    | TooLarge
    | NoSuchThread
    | CursorRefused
    | IdReused
    | PushRefused
    | CommitSignatureRefused
    | MergeConflict
    | MergeTooLarge
    | NotTheProjectsRepository
    | NoAuthor
    | MergeCredentialMissing
    | NoSigningKey
    | BranchMoved
    | SigningFailed
    | PreparationGone
    | MergePushRefused;

/** The request of PushToCentral. */
model PushToCentralRequest {
    project: string;
    repositories?: string[];
}

/** The answer of PushToCentral. */
model PushToCentralAnswer {
    repository?: string;
    stage?: string;
    pushed?: string[];
    upToDate?: string[];
}

/** The events of PushToCentral. */
@events
union PushToCentralEvents {
    more: PushToCentralAnswer,
    last: PushToCentralAnswer,
}

/**
 * The person's gathered release of approved host main, using the same flow as porelo host push.
 * Omitted or empty repositories select all from the person's checked push configuration, in order.
 * Finds the person's token for pushing at the central by need (git: push, holder person) in this
 * account's vault; refreshes the person's credential at the host's forge through the existing
 * checked sudo -n host issuer. Never prompts, reads a passphrase, opens askpass or adds a privilege.
 * On a stream, progress contains only repository and stage: reading, pushing, pushed, up-to-date.
 * Without one, only the final result is sent. The final reply lists confirmed pushed and unchanged
 * repositories separately. NothingToPush means every selected main was already up to date.
 * Stops on the first refusal. Error lists retain confirmed earlier completions; later repositories
 * were not attempted. CentralPushUncertain means a started write may have completed: inspect before retry.
 * A non-fast-forward brings central main to local central/main for a task merge and approval.
 * Each Git process has a ten-minute deadline; streaming disconnect stops Git and later repositories.
 * A one-shot caller may finish sending while still reading; its request is bounded by those deadlines.
 * Issuance and transfer hold the account's forge-token lock, including against the CLI token issuer.
 * No Git or issuer text, URL, credential or credential fragment is returned. Never offered through MCP:
 * releasing to central is a person's judgment. The window offers this action; its button is a client concern.
 */
@post
@route("/Gate/PushToCentral")
@extension("x-porelo-function", "Gate")
@extension("x-porelo-stream", "asked")
@extension("x-mcp", "false releases approved work with the person's central credential")
op PushToCentral(@body request: PushToCentralRequest): PushToCentralAnswer | SSEStream<PushToCentralEvents> | Errors;

/**
 * No process ran. unlock is init, passphrase, host or device; unlockCommand is an available command,
 * or empty for the enrolled device flow. A host command's <host> is filled in by the person's client.
 */
@error
@extension("x-porelo-kind", "unavailable")
model CentralVaultShut {
    @statusCode _: 503;
    error: "CentralVaultShut";
    parameters: {
        unlock: string;
        unlockCommand: string[];
    };
}

/**
 * No usable central credential answers the need of the push (the person's token for pushing at the central's
 * instance); no process ran. credential is the id of the credential that was found and whose value is missing,
 * absent when none answers the need.
 */
@error
@extension("x-porelo-kind", "conflict")
model MissingCentralToken {
    @statusCode _: 409;
    error: "MissingCentralToken";
    parameters: {
        need: Need;
        storeCommand: string[];
        credential?: string;
    };
}

/**
 * Central refused authentication; forge and status carry checked HTTP evidence when available.
 * Every selected receive endpoint is checked before any push, including public repositories.
 * storeCommand is empty: this refusal never asks for a replacement token. No Git prompt text.
 */
@error
@extension("x-porelo-kind", "refused")
model CentralTokenRefused {
    @statusCode _: 403;
    error: "CentralTokenRefused";
    parameters: {
        need: Need;
        credential?: string;
        storeCommand: string[];
        repository: string;
        pushed: string[];
        upToDate: string[];
        forge?: string;
        status?: int64;
    };
}

/** Every selected repository was confirmed unchanged, rather than newly pushed. */
@error
@extension("x-porelo-kind", "conflict")
model NothingToPush {
    @statusCode _: 409;
    error: "NothingToPush";
    parameters: {
        pushed: string[];
        upToDate: string[];
    };
}

/**
 * The existing noninteractive issuer could not supply a local token, or another transfer holds its lock.
 * reason is issuer or busy. Check the host's existing sudo rule; the daemon will not ask a password.
 */
@error
@extension("x-porelo-kind", "unavailable")
model HostPushTokenUnavailable {
    @statusCode _: 503;
    error: "HostPushTokenUnavailable";
    parameters: {
        reason: string;
        storeCommand: string[];
    };
}

/**
 * The central write was refused. reason is central-refused or reconcile; branch is central/main for
 * reconciliation, otherwise empty. Merge and approve central/main in a task before trying again.
 */
@error
@extension("x-porelo-kind", "refused")
model CentralPushRefused {
    @statusCode _: 403;
    error: "CentralPushRefused";
    parameters: {
        repository: string;
        reason: string;
        branch: string;
        pushed: string[];
        upToDate: string[];
    };
}

/** A started write timed out, was interrupted or lost its connection; its remote outcome is unknown. */
@error
@extension("x-porelo-kind", "failed")
model CentralPushUncertain {
    @statusCode _: 500;
    error: "CentralPushUncertain";
    parameters: {
        repository: string;
        pushed: string[];
        upToDate: string[];
    };
}

/**
 * Host trust/preflight or local transfer failed. reason is selection, account, settings, program,
 * configuration, authority, vault, transfer or unexpected. Repair the named category before retrying.
 * code is the corresponding host command exit code, never a process diagnostic.
 */
@error
@extension("x-porelo-kind", "refused")
model HostPushRefused {
    @statusCode _: 403;
    error: "HostPushRefused";
    parameters: {
        reason: string;
        code: int64;
        repository: string;
        pushed: string[];
        upToDate: string[];
    };
}

/** A host forge review, observed with this account's person token. */
model HostPullRequest {
    /** The repository key in project.yml, not the forge's display name. */
    repository: string;
    number: int64;
    /** Outside text for plain-text display: controls and line separators removed, at most 1000 code points. */
    title: string;
    /** A full 40- or 64-digit lowercase hexadecimal commit id. */
    head: string;
    /**
     * Makers of exactly head, read from the local mirror or the head fetched from the host's forge
     * into Porelo's own store, never from the forge's user fields.
     * Author, committer and each trailer are shown text cut to 1000 code points.
     */
    author: string;
    committer: string;
    /**
     * At most 50 Assisted-by, Co-Authored-By and Porelo-Gate trailers, unfolded by git.
     *
     * `Porelo-Gate: none` is on each commit made in a task without a gate, written by the commit hook of the program that
     * runs the task. It is a notice, not proof: whoever takes the work out can remove it.
     */
    trailers: string[];
    /** open, merged or closed. These are observations, not signature or approval judgments. */
    state: string;
}

/** A carried repository whose reviews could not be read this round while the others' were. */
model HostPullRequestRefusal {
    /** The repository key in project.yml. */
    repository: string;
    /**
     * forge-access (the forge says its copy is not there for the person: not made yet or the person is not
     * admitted), forge (the forge or its adapter did not answer), forge-answer (the answer cannot be taken, or a
     * review is found in neither ended list), or not-carried (an earlier row of a repository the host no longer
     * carries).
     */
    reason: string;
    /** The forge's HTTP status; always absent, since the forge is asked through its adapter, which gives none. */
    status?: int64;
    /** The path asked; always absent for the same reason. */
    path?: string;
    /** Porelo's words with what to do; never the forge's words, an address or the token. */
    message: string;
}

/** The request of PullRequests. */
model PullRequestsRequest {
    project: string;
}

/** The answer of PullRequests. */
model PullRequestsAnswer {
    pullRequests: HostPullRequest[];
    ended: HostPullRequest[];
    refused?: HostPullRequestRefusal[];
    paged?: PullRequestsPaged;
}

/**
 * Reads open reviews the daemon account's person token can see in this project's carried repositories.
 * Uses the person's credential at the host's forge (need review: read), whose instance comes from
 * git_port in the checked root-owned forge settings.
 * Takes an unplaced carried project once before reading, checking its signed project file as a start does.
 * Missing mirror heads are fetched from their loopback copies into the reader's own state store.
 * The person token reaches git only in its environment; redirects stay off and the gate mirror is never written.
 * Every page of every carried repository is read, each asked with the cursor the one before gave, until a page
 * gives none; a list past 100 pages is refused. The forge is asked through its adapter on the loopback.
 * A bound is a refusal, never a truncated successful list.
 * Each git maker query has a 10-second deadline and a 64 KiB output limit.
 * A review fetch is shallow, with 20 seconds per git command.
 * refused, present only when a repository was refused, names each; the other repositories still answer.
 * A reply fits one message: when the rows do not, pullRequests and ended hold their first rows, paged says how
 * many there are, and PullRequestsPage gives the rest of this same reading. Absent when every row is here.
 */
@post
@route("/Gate/PullRequests")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false spends the person's forge identity on reviews awaiting human judgement")
op PullRequests(@body request: PullRequestsRequest): PullRequestsAnswer | Errors;

/**
 * How much of a PullRequests reading or a WatchPullRequests snapshot there is when its reply holds only the
 * first rows.
 */
model PullRequestsPaged {
    /** Names the reading, which the daemon keeps ten minutes for PullRequestsPage: 32 lowercase hexadecimal digits. */
    reading: string;
    /** How many rows the reading holds in pullRequests and in ended. */
    pullRequests: int64;
    ended: int64;
    /** Where the next page starts, as PullRequestsPage.from. */
    next: int64;
}

/** The request of PullRequestsPage. */
model PullRequestsPageRequest {
    project: string;
    /** PullRequests.paged.reading or WatchPullRequests.paged.reading. */
    reading: string;
    /**
     * paged.next, or a page's next. A position at or past the reading's last row, or below 0, answers
     * InvalidParameter naming from.
     */
    from: int64;
}

/** The answer of PullRequestsPage. */
model PullRequestsPageAnswer {
    pullRequests: HostPullRequest[];
    ended: HostPullRequest[];
    /** Where the next page starts; absent when this page ends the reading. */
    next?: int64;
}

/**
 * The rest of a PullRequests reading or a WatchPullRequests snapshot that did not fit its reply, page by page:
 * positions run through pullRequests and then ended, so putting the pages after the first reply gives each list
 * whole, in its order, every row once. Each page fits one message.
 */
@post
@route("/Gate/PullRequestsPage")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false spends the person's forge identity on reviews awaiting human judgement")
op PullRequestsPage(@body request: PullRequestsPageRequest): PullRequestsPageAnswer | Errors;

/**
 * The reading is not kept: ten minutes have passed since PullRequests or a watch answered it, later readings
 * took its place, the daemon started again, or it is no reading of this project. The client asks PullRequests
 * again, or takes the watch's newer snapshot.
 */
@error
@extension("x-porelo-kind", "unknown")
model PullRequestsReadingGone {
    @statusCode _: 404;
    error: "PullRequestsReadingGone";
    parameters: {
        project: string;
        reading: string;
    };
}

/** The request of WatchPullRequests. */
model WatchPullRequestsRequest {
    project: string;
}

/** The answer of WatchPullRequests. */
model WatchPullRequestsAnswer {
    pullRequests: HostPullRequest[];
    ended: HostPullRequest[];
    refused?: HostPullRequestRefusal[];
    paged?: PullRequestsPaged;
}

/** The events of WatchPullRequests. */
@events
union WatchPullRequestsEvents {
    more: WatchPullRequestsAnswer,
    last: WatchPullRequestsAnswer,
}

/**
 * Without a stream, one snapshot as PullRequests. On a stream, an initial snapshot (including empty), then
 * changed snapshots, polling five seconds after each completed round; rounds never overlap.
 * Takes the project once before the first round, never on subsequent rounds.
 * pullRequests is the whole current open list. ended contains each previously observed review that
 * was explicitly confirmed merged or closed, once per transition. Its terminal event ends that row,
 * not this watch. Reviews opened and ended entirely between polls need not be observed.
 * Absence alone, HTTP failure, lost access and missing maker objects never mean closed. A refused
 * repository's earlier rows are kept, neither open nor ended, until it answers again; a named error
 * ends the stream, and the client must treat its retained rows as stale and ask again. The stream ends only
 * on a named error of this method's own; PullRequestsReadingGone is only ever an answer to PullRequestsPage.
 * A snapshot that does not fit one message carries its first rows and paged, as PullRequests does: it is a
 * reading of its own, kept as PullRequests readings are, whose rest PullRequestsPage gives while the watch
 * goes on. A snapshot that fits carries no paged. A newer snapshot's reading may take an older one's place,
 * so a client still paging an older snapshot drops it for the newer.
 * None of PullRequests, PullRequestsPage and this method is offered to tasks through MCP: each spends or
 * hands out what the person's forge identity read.
 */
@post
@route("/Gate/WatchPullRequests")
@extension("x-porelo-function", "Gate")
@extension("x-porelo-stream", "asked")
@extension("x-mcp", "false spends the person's forge identity on reviews awaiting human judgement")
op WatchPullRequests(
    @body request: WatchPullRequestsRequest,
): WatchPullRequestsAnswer | SSEStream<WatchPullRequestsEvents> | Errors;

/**
 * No usable person token answers the need (the person's token at the host forge's instance); credential is the
 * id of the one found whose value is missing, absent when none answers. The command on this host makes it.
 * storeCommand carries --if-forge, so it does nothing on a host without a forge.
 */
@error
@extension("x-porelo-kind", "conflict")
model MissingHostForgeToken {
    @statusCode _: 409;
    error: "MissingHostForgeToken";
    parameters: {
        need: Need;
        credential?: string;
        storeCommand: string[];
    };
}

/**
 * Safe diagnostic with no forge or process output. Taking may refuse with its project reason.
 * Read reasons: settings, vault-unreadable, not-carried,
 * forge-token (the forge answered 401: renew the token), forge, forge-answer, makers, bounds. Unlock/repair an unreadable vault before retrying; missing is distinct.
 */
@error
@extension("x-porelo-kind", "refused")
model HostPullRequestsRefused {
    @statusCode _: 403;
    error: "HostPullRequestsRefused";
    parameters: {
        reason: string;
        message: string;
    };
}

/** A push waiting at the gate for a decision. */
model PendingPush {
    /**
     * What Review, Approve and Reject take: the task's name for its own push, "<task>-rescued" for work rescued from
     * it. The first lies in the mirror under refs/porelo/incoming/<task>, the second under refs/porelo/rescued/<task>.
     * Take the ref from fetch, never put together from the name.
     */
    name: string;
    commit: string;
    /** First line of the commit message. */
    subject: string;
    /** How long it has been waiting, as words: "4 minutes". */
    waiting: string;
    /** When it arrived, ISO-8601. */
    at: string;
    /**
     * The `git fetch` that brings this push into a person's own clone of the repository, over their
     * ssh, as "git fetch ssh://<user>\@<host><mirror> refs/porelo/incoming/<name>:refs/remotes/porelo/<name>"; for
     * rescued work, "<task>-rescued", from refs/porelo/rescued/<task>.
     * The host is this machine's own name; a client that reached it by another may put that one in.
     * Reading only: the work is the agent's and not reviewed - say to open it in the IDE's safe mode,
     * and never to build or test it outside a container.
     */
    fetch: string;
    /**
     * Whether the upstream already has this work: somebody pushed it there by hand, past the gate, as the last
     * measurement of the upstream found. Reject refuses it without 'force'. Absent from a daemon before this field.
     */
    alreadyUpstream?: boolean;
    /**
     * Who made the head commit, "name <email>" as git has them, and its message's trailer lines, unfolded, as git
     * reads them ("Assisted-by: ..."). Shown as they come, never judged here. Absent from a daemon before these
     * fields, for a ref that is not a commit, and when the ref has moved past `commit`. Each is cut at 1000 code
     * points, and at most 50 trailers are given.
     */
    author?: string;
    committer?: string;
    trailers?: string[];
    /**
     * The head commit's whole message, cut at 16384 code points: a Co-Authored-By outside git's trailer block is
     * in no trailer line, and is here. Absent where author is, and when git's answer could not be matched to
     * the commit.
     */
    message?: string;
    /**
     * What the gate decided when this commit arrived, as the account's event log records it: "accepted" when the
     * task's certificate judged it, "accepted, unsigned" when the task has none and nothing could judge it. A
     * checker's verdict, never the task's word. Absent when no arrival of this commit is recorded, and from a
     * daemon before this field.
     * Text for a person, shown and not parsed: today "accepted" or "accepted, unsigned", and an open set.
     */
    arrival?: string;
    /**
     * Where Approve brings this work when its request names neither an upstream nor a branch: the target recorded at the
     * task's start, or for work without a record the one its repository's entry gives. Absent in an offline project alone.
     */
    target?: WorkTarget;
    /** As Task.runtime of TaskControl, as it stood when this push arrived. Absent, it is not known. */
    runtime?: string;
    /**
     * As Task.lacks of TaskControl, as it stood when this push arrived. Empty, it lacked none; absent, nothing is
     * known.
     */
    lacks?: string[];
    /** As Task.weaker of TaskControl, as it stood when this push arrived. Absent, it reads as true. */
    @extension("x-porelo-absent", "default")
    weaker?: boolean = true;
}

/** One commit of a pending push, with who made it. */
model ReviewCommit {
    /** In full. */
    commit: string;
    /** First line of the message. */
    subject: string;
    /** "name <email>", as git has them. */
    author: string;
    committer: string;
    /**
     * The message's trailer lines, unfolded, as git reads them; empty when it has none. Subject, author, committer
     * and each trailer are cut at 1000 code points, and at most 50 trailers are given.
     */
    trailers: string[];
    /** The whole message, cut at 16384 code points; "" when git's answer could not be matched to each commit. */
    message: string;
}

/**
 * One file a pending push changes, as a person should meet it in a review.
 *
 * Ranked by consequence, not by suspicion: nothing here detects anything. DANGEROUS is a fixed list of
 * kinds Porelo ships - a CI definition, a build script, a dependency manifest or lockfile, something that
 * runs on checkout or when the repository is opened, a file made executable, a symbolic link - and is
 * named however small the change. GENERATED and REFORMATTING are what is almost never the finding; they
 * are moved to the end, never hidden, and a dangerous file is never either.
 */
model ReviewFile {
    /** Its path in the repository, after the change. A rename is a removal and an addition. */
    path: string;
    /** A, M, D or T, as git reports it. */
    status: string;
    /** Lines added and removed; -1 for a binary file. */
    added: int64;
    removed: int64;
    /**
     * Counts over the same range, with git's --ignore-space-at-eol; -1 for binary files.
     * Absent from older daemons. This also ignores trailing spaces, not only CRLF changes.
     */
    addedIgnoringLineEndings?: int64;
    removedIgnoringLineEndings?: int64;
    /** DANGEROUS, ORDINARY, GENERATED or REFORMATTING - the order to read them in. */
    rank: string;
    /** Why it has that rank, in words; "" for an ORDINARY file. */
    reason: string;
    /**
     * The delivery this file came in through: its content at the push is exactly a file Porelo
     * handed into the task, at any path. Absent for the agent's own work, and from older daemons.
     */
    origin?: DeliveredOrigin;
}

/** Where a pushed file came from, when Porelo delivered its content into the task. */
model DeliveredOrigin {
    /** HAND_IN: a file handed into /porelo/files. */
    kind: string;
    /** The delivered file's name. */
    name: string;
    /** Who delivered it: an account, or "porelo". */
    by: string;
    /** When, UTC. */
    at: string;
    /** The delivered content's sha256, hex. */
    sha256: string;
    /**
     * The https address a fetched file came from, as the task's porelo-mcp said it, never checked. Absent for a file a
     * person or Porelo handed in, never empty.
     */
    from?: string;
}

/** The request of Pending. */
model PendingRequest {
    /** Project NAME, as Projects.name gives it. */
    project: string;
    /** Upstream to gate against. Default: the project's own. */
    upstream?: string;
    /** Which repository of the project. Default: the project's own. */
    repository?: string;
}

/** The answer of Pending. */
model PendingAnswer {
    /** Path to the bare mirror the agent pushes into. */
    mirror: string;
    /** offline, gatekeeping or online. */
    mode: string;
    /** Where the mirror was seeded from, or "" when it was not. */
    seededFrom: string;
    pending: PendingPush[];
}

/**
 * What is waiting at a project's gate.
 *
 * The gate methods take a project NAME rather than a task, because a gate belongs to a project and
 * one daemon serves every project the operator has.
 *
 * A NAME and not a path: a client cannot see this machine's filesystem and has no path to invent,
 * and which project a call is about must not depend on a directory. The machine resolves it, and
 * prefers the file it verified - so a call and a task cannot end up reading two different files.
 *
 * Each of them also takes 'repository', because a gate belongs to ONE REPOSITORY of that project:
 * every repository has its own mirror, its own review branch and its own answer to "what is waiting
 * for review". Omitting it means the project's own repository - the one the project file belongs
 * to - which is the only default in this interface that is not Porelo picking between equals.
 * Project.repositories lists the names.
 */
@post
@route("/Gate/Pending")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", true)
op Pending(@body request: PendingRequest): PendingAnswer | Errors;

/** The request of Review. */
model ReviewRequest {
    project: string;
    upstream?: string;
    /** Which repository of the project. Default: the project's own. */
    repository?: string;
    /** Ref name, from PendingPush.name. */
    name: string;
    /**
     * What to diff against. Default: the task's recorded starting branch as the mirror holds it now, or for a start on
     * landed work, on a pull request or on another task's branch the commit kept for it in refs/porelo/base/<task>; the
     * mirror's HEAD for older tasks; with none in the mirror, the whole history to the commit. A named ref or commit
     * the mirror does not hold is refused as Failed, never taken as no base.
     */
    against?: string;
    /**
     * Ignore whitespace at line endings in the diff (git --ignore-space-at-eol). Default: false.
     * Counts, file ranking and log are unchanged by this switch.
     */
    ignoreLineEndings?: boolean;
}

/** The answer of Review. */
model ReviewAnswer {
    /** The full commit whose evidence is returned, for Approve.commit. Absent from older daemons. */
    commit?: string;
    /**
     * The full commit the review was read against, "" for the whole history to commit: what ReviewPage.against takes.
     * It is the commit that the request's against, or its default, stood for when the review was read, so it can lie
     * outside commit's history. diff and files start where the two last met, or at base itself where they never met; log
     * and commits hold what base lacks.
     *
     * A client that needs the files' old side fetches baseBranch from the mirror and looks for base in its history. It
     * need not be there: the branch can have been rewritten since, and a start on landed work, on a pull request or on
     * another task's branch has a base no branch need hold. For such a start alone the mirror has
     * refs/porelo/base/<task>, <task> being name, or for rescued work the task it was rescued from. It stays while the
     * push waits or its rescued work is kept, also after the task was removed; a new task of the same name takes it
     * over once the earlier one's work landed. It holds the commit the task started on, which need not be base: compare
     * the two, and where base is in neither place, say so rather than compare with another commit.
     */
    base: string;
    /**
     * The short name of the branch base was read from, "main" and not "refs/heads/main"; for a start on landed work, on
     * a pull request or on another task's branch, the branch its start recorded. It never says that the task started
     * there: a task without a recorded start is read against the branch the mirror's HEAD names.
     *
     * Absent where the request named against, where base is "", and for a task without a recorded start whose mirror's
     * HEAD names no branch or a task's own. Given in every other case.
     */
    baseBranch?: string;
    /** Unified diff, in the order of files: the dangerous first, reformatting and generated files last. */
    diff: string;
    /** Commit log over the same range: every commit it lists is in diff and files. */
    log: string;
    /** The same commits, newest first, each with who made it. Absent from a daemon before this field. */
    commits?: ReviewCommit[];
    /** What the push changes, ranked; the diff shows them in this order. */
    files: ReviewFile[];
    /**
     * What the task that pushed this was asked, to show before the files - never compared with them.
     * "" when it was started without an instruction; absent when the task is gone from this machine.
     */
    asked?: string;
    /**
     * What the gate decided when the waiting commit arrived, as PendingPush.arrival says it. Absent when no
     * arrival of it is recorded, and from a daemon before this field.
     * Text for a person, shown and not parsed: today "accepted" or "accepted, unsigned", and an open set.
     */
    arrival?: string;
    /**
     * Present when diff is not the whole patch: the reply would not fit one message. diff then ends at a file
     * boundary and never holds part of a file. files, their ranks and log stay whole; the ranking was made
     * from the whole change. Absent when diff is whole, and from a daemon before this field.
     */
    cut?: ReviewCut;
    /**
     * Present when files, commits, log or diff holds only its first page; ReviewPage gives the rest. Absent
     * when all of it is here.
     */
    paged?: ReviewPaged;
    /**
     * Lines of text for a person, one for each: an installed forge adapter gave no usable describe, so what it
     * declares (the CI files it names) did not take part in the ranking; or the task started on landed work nobody
     * accepted, which diff and log leave out, naming its commit. Absent when there is none to say.
     */
    warnings?: string[];
    /**
     * In a checkout Porelo made, the changed files that lie in no source's directory, which no repository gets. Absent
     * when there are none.
     */
    outsideSources?: string[];
    /** As Task.runtime of TaskControl, as it stood when this push arrived. Absent, it is not known. */
    runtime?: string;
    /**
     * As Task.lacks of TaskControl, as it stood when this push arrived. Empty, it lacked none; absent, nothing is
     * known.
     */
    lacks?: string[];
    /** As Task.weaker of TaskControl, as it stood when this push arrived. Absent, it reads as true. */
    @extension("x-porelo-absent", "default")
    weaker?: boolean = true;
}

/** What a pending push contains, so it can be judged before it is forwarded. */
@post
@route("/Gate/Review")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", true)
op Review(@body request: ReviewRequest): ReviewAnswer | Errors;

/** Where a Review's diff was cut to fit one message. */
model ReviewCut {
    /** Files whose patch is in diff, and files whose patch is not. */
    shownFiles: int64;
    omittedFiles: int64;
    /** The omitted files' paths, in the diff's order: each is in Review.files with its rank. */
    omitted: string[];
    /** The command that prints the whole review, patch included, on the daemon's machine. */
    command: string[];
}

/** How much of a Review there is when a part of it holds only its first page; ReviewPage gives the rest. */
model ReviewPaged {
    /** Each part's whole size: entries for files and commits, UTF-8 bytes for log and diff. */
    files: int64;
    commits: int64;
    logBytes: int64;
    diffBytes: int64;
    /** Each part's next page, as ReviewPage.from; absent where Review already holds all of that part. */
    filesNext?: int64;
    commitsNext?: int64;
    logNext?: int64;
    diffNext?: int64;
    /** Review.base, the same commit. */
    base: string;
}

/** The request of ReviewPage. */
model ReviewPageRequest {
    project: string;
    upstream?: string;
    repository?: string;
    name: string;
    /** Review.commit; refused as MovedSinceReview when the push has moved since, so every page is of one commit. */
    commit: string;
    /**
     * Review.base: log and commits are of <against>..<commit>, diff and files of <against>...<commit>, or of the two as
     * they stand where they never met; all of the whole history to commit when "". Never a default resolved again,
     * so a base that moved since Review cannot change the pages; anything but "" or a full commit is refused as
     * InvalidParameter naming against.
     */
    against: string;
    /** As Review was asked with it. */
    ignoreLineEndings: boolean;
    /** "files", "commits", "log" or "diff"; another is refused as InvalidParameter naming part. */
    part: string;
    /**
     * Where this page starts: Review.paged's next for the part, or a page's next. A position the daemon did not
     * give - past the part's end, or not at the start of an entry, a line, or for diff a file - is refused as
     * InvalidParameter naming from.
     */
    from: int64;
}

/** The answer of ReviewPage. */
model ReviewPageAnswer {
    /** The one that matches part; the others absent. */
    files?: ReviewFile[];
    commits?: ReviewCommit[];
    text?: string;
    /** Where this part's next page starts; absent when this page ends it. */
    next?: int64;
}

/**
 * The rest of a Review that did not fit its reply, page by page, for the commit that Review answered. Pages of
 * files and commits are in Review's own order, so putting them together gives the list Review would have given
 * whole. Each page fits one message.
 */
@post
@route("/Gate/ReviewPage")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", true)
op ReviewPage(@body request: ReviewPageRequest): ReviewPageAnswer | Errors;

/**
 * Review's file list, commits and log alone do not fit one message: nothing is sent rather than a list a
 * person would take for the whole. bytes is what that reply would take; command prints the whole review
 * on the daemon's machine.
 */
@error
@extension("x-porelo-kind", "refused")
model ReviewTooLarge {
    @statusCode _: 403;
    error: "ReviewTooLarge";
    parameters: {
        name: string;
        bytes: int64;
        limit: int64;
        command: string[];
    };
}

/**
 * What waits is larger than Porelo reads for a review, so no part of it is shown; ReviewTooLarge is a push that was
 * read, but whose file list, commits and log alone do not fit one message. Review, ReviewPage, Approve and PendingBundle
 * answer it, and the push still waits: Pending goes on listing it. name is the push, commit what waits under it, and
 * limit the most that is read, in bytes: for a person to read, never to compute with.
 */
@error
@extension("x-porelo-kind", "refused")
model PushTooLarge {
    @statusCode _: 403;
    error: "PushTooLarge";
    parameters: {
        name: string;
        commit: string;
        limit: int64;
    };
}

/** The request of Approve. */
model ApproveRequest {
    project: string;
    /** An address to bring the work to instead of its target (PendingPush.target). Absent: the target. */
    upstream?: string;
    /** Which repository of the project. Default: the project's own. */
    repository?: string;
    name: string;
    /**
     * The branch the work goes to. Omitted or empty means the target's (PendingPush.target); BranchRequired when it has
     * none because no branch is known. In a project with a branch
     * block the task's must be recorded, and a named one must match its branch.pattern, or the answer is
     * BranchRefused.
     */
    branch?: string;
    /**
     * Merge the work onto the branch as a commit signed with the signing key the daemon's user has configured
     * in git (user.signingkey; gpg.format ssh for an ssh key), and push that, rather than pushing the work as
     * it is. For what the project's configuration is made of - a machine's enrolment - which every machine
     * accepts only signed with the project's key. The machine never holds the key; git signs. Refused as
     * Failed when the merge cannot be made or comes out unsigned. From the daemon an ssh-agent is reached only
     * if its socket is in the daemon's environment; 'porelo gate approve --signed' in a terminal always is.
     * 'branch' and this are the checkout's own repository's alone: a source gets the branch its task's start
     * recorded, as unsigned commits.
     */
    signed?: boolean;
    /**
     * The full lowercase 40- or 64-digit commit the person reviewed, as Review.commit answers it.
     * Optional on the wire for compatibility; omitted or blank is refused as CommitNotNamed.
     * Refused as MovedSinceReview when the push has moved since, so what goes is what was read.
     * A branch that holds work the commit did not grow from is never written over: refused as BranchMoved for a
     * branch at the forge that existed before the task and for a pull request's, and as BranchExists for porelo/<task>
     * and for a branch in a checkout. A lease replaces a head only when it is the last commit this gate
     * forwarded for this task, and only on a branch Porelo made for it, the host's own forge included, or on the branch of
     * the pull request the task works at or goes on in; never on any other branch that existed before.
     */
    commit?: string;
}

/** The answer of Approve. */
model ApproveAnswer {
    /** The push's name. */
    forwarded: string;
    /** The branch that holds the work now, at the forge or in the checkout. */
    branch: string;
    /** Address of the new or reused pull request on the host's forge; absent elsewhere. */
    pullRequest?: string;
    /**
     * The push went, but its end could not be kept for the task that pushed it: a sentence for a
     * person, saying so. Absent when the end was kept or there was none to keep.
     */
    endUnkept?: string;
    /**
     * For a task with sources: what each got, by directory. They get theirs before the checkout's own repository, and
     * only once it would take the work: after MovedSinceReview no source got anything, and after BranchExists only
     * where the branch was made while the sources got theirs. The checkout's own repository gets the work as forwarded
     * and branch say; the checkout Porelo made at this task's start goes nowhere itself, and both are "". Absent in an offline project, where no
     * source gets anything, and for work whose target is a checkout: its subtrees' directories go into it with the rest,
     * and none of their repositories gets anything.
     */
    sources?: SourcePush[];
    /**
     * In the checkout Porelo made at this task's start, the changed files that lie in no source's directory, which no
     * repository gets. Absent when there are none, and for work whose target is a checkout, which gets every file.
     */
    outsideSources?: string[];
}

/**
 * Brings a pending push to its target, PendingPush.target: into the checkout of 'default' its task was started in, to the central
 * forge, or to each source. An upstream the request names wins over the target, and a branch it names over the target's;
 * the starting branch gets the work only when it is named. Into a checkout nothing leaves the machine: the answer holds
 * forwarded and branch, no pull request is opened, and the person pushes on. A branch checked out there is refused as
 * BranchCheckedOut. On the host's own forge approval opens or reuses a pull request with
 * the task's token, targeting the repository's default branch. If the API refuses, Failed says
 * the push happened and why the forge refused; the approval stays pending for a retry.
 */
@post
@route("/Gate/Approve")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false the person's own judgement")
op Approve(@body request: ApproveRequest): ApproveAnswer | Errors;

/**
 * Some sources did not get the approved work - refused or uncertain - so the checkout's own repository got nothing;
 * those that did keep it, and the approval stays pending. Approve again
 * with the same commit: a source that already holds the work answers pushed.
 */
@error
@extension("x-porelo-kind", "refused")
model SourcePushRefused {
    @statusCode _: 403;
    error: "SourcePushRefused";
    parameters: {
        name: string;
        sources: SourcePush[];
    };
}

/** The request of PendingBundle. */
model PendingBundleRequest {
    project: string;
    upstream?: string;
    /** Which repository of the project. Default: the project's own. */
    repository?: string;
    name: string;
    /** No longer used: the bundle leaves out what any branch in the mirror holds, whatever branch it is merged onto. */
    branch?: string;
}

/** The answer of PendingBundle. */
model PendingBundleAnswer {
    /** The bundle, base64. */
    bundle: string;
    bytes: int64;
}

/**
 * Pending work as a git bundle, for a person who merges it on their own computer - signed with their own key -
 * and pushes it: what is on the pending ref and on no branch in the mirror (the whole history when the mirror
 * has no branch; the commit alone when a branch already holds it). Fetch it with
 * 'git fetch <file> <ref>', <ref> being the one PendingPush.fetch names. Refused as BundleTooLarge above the limit,
 * rather than sent: a reply is one message. The limit is that of SignedMergePrepare: 6242304 bytes, whose base64 fits
 * one message of 8 MiB.
 */
@post
@route("/Gate/PendingBundle")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false the gate's work is the person's to move")
op PendingBundle(@body request: PendingBundleRequest): PendingBundleAnswer | Errors;

/** The request of SignedMergePrepare. */
model SignedMergePrepareRequest {
    /** The project the work belongs to, by the name the person's computer knows it by. */
    project: string;
    /** The push's name, as PendingBundle took it. */
    name: string;
    /**
     * The full commit the person reviewed, as Review.commit answers it. The bundle must hold exactly it as its head,
     * otherwise MovedSinceReview.
     */
    commit: string;
    /**
     * The bundle, base64, as PendingBundle of the machine that holds the work answered it. One that cannot be read, or
     * that rests on a commit the repository does not hold, is refused as InvalidParameter naming bundle.
     */
    bundle: string;
    /**
     * The https address of the repository the merge goes to, without a user, query or fragment; any other form is
     * refused as InvalidParameter before anything is asked.
     */
    address: string;
    /**
     * The branch to merge onto, by its name as git takes one, never a refspec, otherwise InvalidParameter. Absent: the
     * repository's default branch. One the repository does not have is refused as UpstreamUnreadable NOT_FOUND.
     */
    branch?: string;
}

/** A key the person's ssh-agent serves that can sign the merge. */
model SigningKey {
    /** The algorithm, as ssh names it. */
    type: string;
    /** SHA256:... - the form ssh itself prints. */
    fingerprint: string;
    /** The key's comment, as the agent gives it; "" for none. Text for a person, never what a key is chosen by. */
    comment: string;
    /** True for the one the person's git is configured to sign with. */
    configured: boolean;
}

/** The answer of SignedMergePrepare: everything the person signs, before it is made. */
model SignedMergePrepareAnswer {
    /** The preparation, for SignedMergeMake: for one use, and 30 minutes at most. */
    preparation: string;
    /** The repository the merge goes to, to be shown to the person always. */
    address: string;
    /** The branch it goes onto, the default branch by its name. */
    branch: string;
    /** The full commit the branch stands at: the merge's first parent. */
    branchCommit: string;
    /** The full commit that is merged: the merge's second parent. */
    commit: string;
    /** Every commit the merge brings onto the branch: those of commit that branchCommit does not hold. */
    commits: ReviewCommit[];
    /** Every file the merge changes against branchCommit, in the order of diff. */
    files: ReviewFile[];
    /**
     * The whole unified diff from branchCommit to the merge as it will be made; never a part of it. What the work's own
     * attributes say of a file hides nothing of it, and no difference in white space is left out. A file whose content
     * is binary is named as binary without its content, as Review.diff names one.
     */
    diff: string;
    /** The merge's message, as it will be signed. */
    message: string;
    /** The keys the merge can be signed with, at least one. */
    keys: SigningKey[];
}

/**
 * Prepares, on the person's own computer, the merge of work another machine holds, to be signed with a key that
 * never leaves this one: fetches the branch with the person's own credential for the repository, checks that the
 * bundle holds exactly the commit named, tries the merge and answers what it would be. Nothing is signed, pushed or
 * written outside the daemon's own state. Nothing the bundle brings is run: no hook, no filter and no driver its
 * attributes name. Where the person's organization names the project's repository, address must be it. A repository
 * that cannot be reached or read is refused as UpstreamUnreadable, and work the branch already holds as
 * AlreadyUpstream. A bundle or an answer that is too large is refused whole as MergeTooLarge; a bundle may have
 * 6242304 bytes, the limit of PendingBundle.
 */
@post
@route("/Gate/SignedMergePrepare")
@extension("x-porelo-function", "Gate")
@extension("x-porelo-since", 1)
@extension("x-mcp", "false the person signs with their own key and sees what they sign")
op SignedMergePrepare(@body request: SignedMergePrepareRequest): SignedMergePrepareAnswer | Errors;

/** The request of SignedMergeMake: what the person was shown, and the key they chose. */
model SignedMergeMakeRequest {
    /** As SignedMergePrepare answered it. */
    preparation: string;
    /** SignedMergePrepareAnswer.commit, as shown to the person. */
    commit: string;
    /** SignedMergePrepareAnswer.branchCommit, as shown to the person. */
    branchCommit: string;
    /** The chosen key's fingerprint, one of those the preparation answered. */
    fingerprint: string;
}

/** The answer of SignedMergeMake: the merge stands on the branch. */
model SignedMergeMakeAnswer {
    /** The full commit of the merge. */
    merge: string;
    branch: string;
}

/**
 * Makes the prepared merge of exactly the two commits shown, signs it with the key chosen through the person's
 * ssh-agent, checks the signature against that key alone and pushes it. It never forces: a branch that is no longer at
 * branchCommit is refused as BranchMoved, before the merge is made or by the push. A commit, a branchCommit or a
 * fingerprint that is not the preparation's is refused as InvalidParameter. A key that waits for a touch is waited for
 * within a time limit of its own. The first call that names the preparation's own values uses it up, whatever it
 * answers, so of two at the same time one is answered PreparationGone.
 */
@post
@route("/Gate/SignedMergeMake")
@extension("x-porelo-function", "Gate")
@extension("x-porelo-since", 1)
@extension("x-mcp", "false signs and pushes with the person's own key and credential")
op SignedMergeMake(@body request: SignedMergeMakeRequest): SignedMergeMakeAnswer | Errors;

/** The work does not merge onto the branch without a person's hand: nothing was made. files are those in conflict. */
@error
@extension("x-porelo-kind", "conflict")
model MergeConflict {
    @statusCode _: 409;
    error: "MergeConflict";
    parameters: {
        files: string[];
    };
}

/**
 * The bundle, what it unpacks to, or what the person would have to see is larger than is taken, or preparing or
 * making the merge took more memory or time than Porelo gives it: bytes is what was counted when the work was ended,
 * and limit the most it may have; when time ended it, bytes can be below limit. A part of a diff is never answered,
 * since nobody signs what they did not see. The way that is left is git: fetch the pending ref from the machine that
 * holds the work, merge it by hand with a signature and push it.
 */
@error
@extension("x-porelo-kind", "conflict")
model MergeTooLarge {
    @statusCode _: 409;
    error: "MergeTooLarge";
    parameters: {
        bytes: int64;
        limit: int64;
    };
}

/** The person's organization names another repository for the project: expected. No credential was used. */
@error
@extension("x-porelo-kind", "refused")
model NotTheProjectsRepository {
    @statusCode _: 403;
    error: "NotTheProjectsRepository";
    parameters: {
        address: string;
        expected: string;
    };
}

/** Neither git on this computer nor the person's card gives a name and an address for the merge's author. */
@error
@extension("x-porelo-kind", "conflict")
model NoAuthor {
    @statusCode _: 409;
    error: "NoAuthor";
    parameters: {};
}

/**
 * No credential of the person answers the need of fetching from or pushing to the repository. outcome is as
 * CredentialCheck answers it, any but READY and NOT_NEEDED; detail says what to do.
 */
@error
@extension("x-porelo-kind", "conflict")
model MergeCredentialMissing {
    @statusCode _: 409;
    error: "MergeCredentialMissing";
    parameters: {
        outcome: string;
        detail: string;
    };
}

/** No ssh-agent was reached, or it serves no key that can sign. detail says which, and what to do. */
@error
@extension("x-porelo-kind", "conflict")
model NoSigningKey {
    @statusCode _: 409;
    error: "NoSigningKey";
    parameters: {
        detail: string;
    };
}

/**
 * The branch at the forge no longer stands where it did: nothing was pushed. now is the commit it stands at.
 * SignedMergeMake answers it when branch is no longer at the commit shown: prepare anew. Approve answers it for a branch
 * that existed before the task, or a pull request's, that no longer stands where the work grew from: the work has to be
 * brought up to date first, and no other name is offered for it.
 */
@error
@extension("x-porelo-kind", "conflict")
model BranchMoved {
    @statusCode _: 409;
    error: "BranchMoved";
    parameters: {
        branch: string;
        now: string;
    };
}

/**
 * The merge was not signed, or not by the key chosen, or the key's touch or confirmation did not come in time: nothing
 * was pushed. detail says which.
 */
@error
@extension("x-porelo-kind", "failed")
model SigningFailed {
    @statusCode _: 500;
    error: "SigningFailed";
    parameters: {
        detail: string;
    };
}

/** The preparation is not known: it was used, its 30 minutes are over, or the daemon started anew. Prepare anew. */
@error
@extension("x-porelo-kind", "unknown")
model PreparationGone {
    @statusCode _: 404;
    error: "PreparationGone";
    parameters: {};
}

/**
 * The repository did not take the merge, for another reason than a moved branch, such as a protected branch or a right
 * the credential lacks, or whether it took it could not be read: detail then says so and names the merge's commit, and
 * Landed tells whether it arrived. detail is in Porelo's own words, never the remote's output.
 */
@error
@extension("x-porelo-kind", "refused")
model MergePushRefused {
    @statusCode _: 403;
    error: "MergePushRefused";
    parameters: {
        detail: string;
    };
}

/** The request of Landed. */
model LandedRequest {
    project: string;
    upstream?: string;
    /** Which repository of the project. Default: the project's own. */
    repository?: string;
    name: string;
    /** The upstream branch it was merged onto. Required. */
    branch: string;
}

/** The answer of Landed. */
model LandedAnswer {
    landed: boolean;
    commit: string;
    detail: string;
    /**
     * It landed, but the push's end could not be kept for the task that pushed it: a sentence for a
     * person, saying so. Absent when the end was kept, there was none to keep, or it did not land.
     */
    endUnkept?: string;
}

/**
 * Clears pending work that was merged elsewhere and pushed, once the upstream's 'branch' holds its commit -
 * fetched with this machine's own credential. Not rejected, which it was not: it went, just not through here.
 * landed false changes nothing, and 'detail' says why: not on the branch yet, the upstream not reachable, no
 * upstream configured.
 */
@post
@route("/Gate/Landed")
@operationId("Landed")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false the gate's work is the person's to move")
op landed(@body request: LandedRequest): LandedAnswer | Errors;

/** The bundle is larger than a reply may be. */
@error
@extension("x-porelo-kind", "refused")
model BundleTooLarge {
    @statusCode _: 403;
    error: "BundleTooLarge";
    parameters: {
        bytes: int64;
        limit: int64;
    };
}

/** The request of Reject. */
model RejectRequest {
    project: string;
    upstream?: string;
    repository?: string;
    name: string;
    /**
     * The full lowercase 40- or 64-digit commit the person reviewed, as Review.commit answers it.
     * Only it is discarded: refused as NewerPushWaits when the push is no longer that commit, so what
     * goes is what was read.
     */
    reviewed: string;
    reason?: string;
    force?: boolean;
}

/** The answer of Reject. */
model RejectAnswer {
    rejected: string;
    told: boolean;
    endUnkept?: string;
}

/**
 * Drops a pending push. The work stays in the mirror; only the request is gone.
 *
 * The task the work came from is told in its inbox, with the person's words when 'reason' gives them - an
 * agent whose work silently vanished hands it over again. 'told' is false when no task of that name has a
 * mailbox here any more.
 * 'force' discards a push the upstream already has (PendingPush.alreadyUpstream); without it such a push is
 * refused with AlreadyUpstream and nothing is discarded.
 * 'endUnkept' says, as a sentence for a person, that the push was discarded but its end could not be kept
 * for the task that pushed it; absent when the end was kept or there was none to keep.
 */
@post
@route("/Gate/Reject")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false the person's own judgement")
op Reject(@body request: RejectRequest): RejectAnswer | Errors;

/**
 * Reject was asked to discard a push the upstream already has, and was not given 'force': nothing was discarded. Or
 * SignedMergePrepare was given work the branch already holds: there is nothing to merge.
 */
@error
@extension("x-porelo-kind", "conflict")
model AlreadyUpstream {
    @statusCode _: 409;
    error: "AlreadyUpstream";
    parameters: {
        name: string;
    };
}

/**
 * Approve was given the commit the person reviewed, and the push has moved since - before the call, or
 * while a signed approval fetched the upstream: nothing was forwarded. Review it again (now is what it
 * holds) and approve that. Comment and Reply are refused the same way, and keep nothing; ReviewSummary
 * too, and counts nothing. SignedMergePrepare answers it where the bundle's head is not the commit reviewed; now is
 * the bundle's.
 */
@error
@extension("x-porelo-kind", "conflict")
model MovedSinceReview {
    @statusCode _: 409;
    error: "MovedSinceReview";
    parameters: {
        name: string;
        reviewed: string;
        now: string;
    };
}

/**
 * Reject was given the commit the person reviewed, and the push under name is no longer that commit:
 * nothing was discarded, recorded or told. now is what waits, for its own review; absent when nothing
 * waits.
 */
@error
@extension("x-porelo-kind", "conflict")
model NewerPushWaits {
    @statusCode _: 409;
    error: "NewerPushWaits";
    parameters: {
        name: string;
        reviewed: string;
        now?: string;
    };
}

/**
 * No approval was attempted. waiting is the full commit that waits now and could be forwarded; a name
 * nothing waits under, or a gate that forwards nothing, is refused as Failed instead, with what does wait.
 * Review that revision before making a new authenticated Approve call with its commit.
 * SARIF verdicts, suppressions, baselines and empty findings never authorize forwarding.
 */
@error
@extension("x-porelo-kind", "invalid")
model CommitNotNamed {
    @statusCode _: 422;
    error: "CommitNotNamed";
    parameters: {
        name: string;
        waiting: string;
    };
}

/**
 * Approve was called without a branch to push to, and the task's own is not known: in a project with a
 * branch block, not recorded; without one, not recorded and the pending push's name is no task's.
 */
@error
@extension("x-porelo-kind", "invalid")
model BranchRequired {
    @statusCode _: 422;
    error: "BranchRequired";
    parameters: {
        name: string;
    };
}

/**
 * Approve named a branch the project's branch.pattern does not accept, so the forge's
 * rules would not cover it: nothing was pushed. Name one the pattern accepts, or none for the task's own.
 */
@error
@extension("x-porelo-kind", "invalid")
model BranchRefused {
    @statusCode _: 422;
    error: "BranchRefused";
    parameters: {
        branch: string;
        pattern: string;
    };
}

/**
 * Approve's branch, porelo/<task> or one in a checkout, holds work the reviewed commit did not grow from - such as earlier
 * work of a task whose name came back: nothing was pushed. 'at' is the commit the branch holds. Approve onto another branch, such as the next free
 * '<branch>-2'; never a force over it, since it can be somebody's reviewed work.
 */
@error
@extension("x-porelo-kind", "conflict")
model BranchExists {
    @statusCode _: 409;
    error: "BranchExists";
    parameters: {
        branch: string;
        at: string;
    };
}

/**
 * The branch Approve would write, named in the request or not, is checked out in the checkout or in one of its worktrees;
 * checkout is the folder that has it. Nothing was written. Approve onto another branch, or switch that folder to another
 * one first.
 */
@error
@extension("x-porelo-kind", "conflict")
model BranchCheckedOut {
    @statusCode _: 409;
    error: "BranchCheckedOut";
    parameters: {
        branch: string;
        checkout: string;
    };
}

/** The request of Comment. */
model CommentRequest {
    project: string;
    /** Which repository of the project. */
    repository: string;
    /** Ref name, from PendingPush.name. */
    name: string;
    /**
     * The full commit the caller reviewed, from Review.commit; a push that moved past it is refused as
     * MovedSinceReview, since the lines would point into another change.
     */
    commit: string;
    /** The file's path in the repository, as Review.files names it. */
    path: string;
    /** old (the review's base) or new (the reviewed commit). */
    side: string;
    /** The lines on that side, counted from 1, both ends included; endLine is never before startLine. */
    startLine: int64;
    endLine: int64;
    /** What the comment says, as plain text. */
    text: string;
    /** Lines proposed in place of startLine to endLine, on the new side only; "" proposes taking them out. */
    replacement?: string;
    /** A retry id: the same id with the same comment answers the comment kept first, never a second one. */
    id?: string;
}

/** The answer of Comment. */
model CommentAnswer {
    /** The comment's own id, and the thread it opened. */
    guid: string;
    thread: string;
}

/**
 * Opens a comment thread on lines of a waiting push, as the owner account. Kept with the push and bound to
 * the task container that pushed it, so a later task of the same name inherits no thread. Never offered
 * through MCP: a task answers in a thread through its mailbox.
 */
@post
@route("/Gate/Comment")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false writes a review as the owner account; a task answers a thread through its mailbox")
op Comment(@body request: CommentRequest): CommentAnswer | Errors;

/** The request of Reply. */
model ReplyRequest {
    project: string;
    repository: string;
    name: string;
    /** The full commit the caller reviewed; refused as MovedSinceReview when the push moved past it. */
    commit: string;
    /** The thread's id, as Comment or Comments gave it. */
    thread: string;
    text: string;
    /** A retry id, as for Comment. */
    id?: string;
}

/** The answer of Reply. */
model ReplyAnswer {
    guid: string;
    thread: string;
}

/** Answers a thread of a waiting push, as the owner account; open or resolved, the thread keeps its state. */
@post
@route("/Gate/Reply")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false writes a review as the owner account; a task answers a thread through its mailbox")
op Reply(@body request: ReplyRequest): ReplyAnswer | Errors;

/** The request of Comments. */
model CommentsRequest {
    project: string;
    repository: string;
    name: string;
    /** Where the page starts, from the last page's cursor; absent for the first. */
    cursor?: string;
}

/** The answer of Comments. */
model CommentsAnswer {
    /** The SARIF document of this page. */
    sarif: string;
    /** Where the next page starts; absent after the last. */
    cursor?: string;
}

/**
 * Every comment and reply of a waiting push, as SARIF in Porelo's profile, one page at a time, the oldest
 * thread first. Each item names its producer by channel: the owner account, or a task. The property `porelo/weaker`
 * is there only with a task's item and only as `true`: that task counts as weaker, as Task.weaker of TaskControl says.
 * Absent, it says nothing.
 */
@post
@route("/Gate/Comments")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false reads a review as the owner account; a task answers a thread through its mailbox")
op Comments(@body request: CommentsRequest): CommentsAnswer | Errors;

/** The request of ResolveThread. */
model ResolveThreadRequest {
    project: string;
    repository: string;
    name: string;
    thread: string;
    /** Opens the thread again instead. Default: false. */
    reopen?: boolean;
}

/** The answer of ResolveThread. */
model ResolveThreadAnswer {
    thread: string;
    /** open or resolved. */
    state: string;
}

/**
 * Sets a thread of a waiting push resolved, or open again with reopen. Only the thread's state changes: it
 * clears no finding, changes no approval and approves nothing.
 */
@post
@route("/Gate/ResolveThread")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false resolves a review's thread as the owner account")
op ResolveThread(@body request: ResolveThreadRequest): ResolveThreadAnswer | Errors;

/** The request of ReviewSummary. */
model ReviewSummaryRequest {
    project: string;
    repository: string;
    /** Ref name, from PendingPush.name. */
    name: string;
    /**
     * The full commit the caller reviewed; refused as MovedSinceReview when the push moved past it, so the
     * counts are of the commit that was read.
     */
    commit: string;
}

/** The answer of ReviewSummary. */
model ReviewSummaryAnswer {
    /** Findings not yet answered. */
    openFindings: int64;
    /** Threads still open; a resolved thread is not counted. */
    openThreads: int64;
    /** Each run that reviewed the push; empty when none did, never a run made up. */
    runs: ReviewRun[];
}

/**
 * How much of a waiting push's review is still open, as the daemon counts it, for whoever decides the push.
 * Never offered through MCP. Refused only as NoSuchPush or MovedSinceReview.
 */
@post
@route("/Gate/ReviewSummary")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false counts a review as the owner account")
op ReviewSummary(@body request: ReviewSummaryRequest): ReviewSummaryAnswer | Errors;

/** One run that reviewed a push. */
model ReviewRun {
    name: string;
    /** How completely it reviewed: complete, partial, failed or unknown. */
    completeness: string;
    /** How many findings it gave. */
    findings: int64;
}

/**
 * What was decided about what stands at a place.
 *
 * One of `OPEN`, `RETURNED`, `REJECTED`, `LANDED`, `APPROVED`, `MERGED`, `CLOSED`.
 */
@extension("x-porelo-words", #["OPEN", "RETURNED", "REJECTED", "LANDED", "APPROVED", "MERGED", "CLOSED"])
scalar ReviewOpenDecision extends string;

/** The request of ReviewOpen. */
model ReviewOpenRequest {
    project: string;
    place: Place;
    /**
     * The task whose run asks; required for pullRequest and ownPullRequest, whose side and held items are its.
     * Absent at a gate push it is the task that pushed. The answer follows that task's recorded parts.
     */
    task?: string;
}

/** The answer of ReviewOpen. */
model ReviewOpenAnswer {
    /**
     * The address of the pull request the answer is about, as Place.pullRequest takes it: asked again by it,
     * a pull request no longer open from the task's branch still answers MERGED or CLOSED. Absent at a gate push.
     */
    pullRequest?: string;
    /**
     * The commit reviewed at the place: at the gate the push's waiting head, on a pull request its head, for a
     * MERGED one the head that merged. Absent when nothing stands there any more.
     */
    head?: string;
    /**
     * At the gate: OPEN while the push waits, RETURNED after a Reject that carried open threads, REJECTED
     * after one that carried none, APPROVED when Approve forwarded it, LANDED when Landed found it merged
     * elsewhere. On a pull request: OPEN, APPROVED (an approving review stands), MERGED, CLOSED (unmerged).
     */
    decision: ReviewOpenDecision;
    /**
     * The task that rejected the push, by its name: set exactly when decision is RETURNED or REJECTED and a
     * task holding the right reject made it, with decisionSince the time it did. Absent when the owner
     * account rejected, and for every other decision. The event log's rejected entry names the same task
     * in its detail.
     */
    rejectedBy?: string;
    /** The forwarded commit at the gate, the merge commit on a pull request; absent until one exists. */
    mergedCommit?: string;
    /** The branch that commit went onto, at both places, such as "main"; absent with mergedCommit. */
    mergedHead?: string;
    /**
     * When the current decision began: at the gate when the push started waiting or when its Reject,
     * Approve or Landed was recorded; on a pull request when it was merged or closed, and absent while
     * it is OPEN or APPROVED, since the forge does not say when its head was pushed. Absent also when
     * complete is false for a missing time.
     */
    decisionSince?: string;
    /**
     * Open threads whose last item is not the asking task's: at a gate push not written by that task, on a
     * pull request not by the forge instance's account. Resolved threads and held items are none.
     */
    points: OpenPoint[];
    /** Findings no one answered, counted apart from points. */
    findings: int64;
    /** Review items held back from the run at this place, the released ones that did not arrive included. */
    held: int64;
    /** False when part of the answer could not be read; reason then says which part. */
    complete: boolean;
    /**
     * Why complete is false; absent when complete. TimeMissing: a forge answered no time for an item.
     * JournalUnreadable: the review journal could not be read, so findings is 0. On a pull request also
     * RateLimited (the forge asked to wait before every page was read), PagePartial (a page was cut short) and
     * PageRefused (a page broke the review profile and was not read).
     */
    reason?: string;
    /** A digest of this answer; equal versions are equal answers. */
    version: string;
}

/**
 * What is open at a place for one task, and the place's decision, read anew from the gate's records and
 * the forge's answer at each call; Porelo stores nothing for it and starts nothing. Every time is UTC,
 * RFC 3339, in whole seconds. Never offered through MCP. 'porelo review open --json' answers the same.
 * Refused as PlaceUnreadable, UnknownForge, NoPullRequest, for a pull request address the forge does not
 * know as NoSuchPullRequest, and as HeadNotInGate for a pull request whose head the asking task's gate never
 * forwarded; pullRequest or ownPullRequest without task is InvalidParameter.
 */
@post
@route("/Gate/ReviewOpen")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false what is open at a place, read for the person's service")
op ReviewOpen(@body request: ReviewOpenRequest): ReviewOpenAnswer | Errors;

/** An open thread, as ReviewOpen counts it. */
model OpenPoint {
    thread: string;
    /** The file the thread is on; absent for a thread on the whole push. */
    path?: string;
    /** The thread's first line on that file; absent with path. */
    line?: int64;
    /**
     * Who wrote the thread's last item: "owner account", "task <id>", or the forge's login; a task's
     * item no certified key signed reads "task <id>, unsigned".
     */
    lastBy: string;
    /**
     * When the thread's last item was written. An item written before items carried a time reads as
     * the time its push started waiting.
     */
    lastAt: string;
}

/**
 * A pull request's head the asking task's gate never forwarded, so no comment on it can be judged; 'head' is
 * the commit looked for.
 */
@error
@extension("x-porelo-kind", "conflict")
model HeadNotInGate {
    @statusCode _: 409;
    error: "HeadNotInGate";
    parameters: {
        head: string;
    };
}

/**
 * Which way a held item goes.
 *
 * One of `outgoing`, `incoming`.
 */
@extension("x-porelo-words", #["outgoing", "incoming"])
scalar HeldItemDirection extends string;

/**
 * What a held item does where it goes.
 *
 * One of `comment`, `reply`, `resolve`.
 */
@extension("x-porelo-words", #["comment", "reply", "resolve"])
scalar HeldItemOperation extends string;

/**
 * The side of a file a comment is on.
 *
 * One of `old`, `new`.
 */
@extension("x-porelo-words", #["old", "new"])
scalar HeldItemSide extends string;

/**
 * What Porelo says of who sent a held item.
 *
 * One of `unsigned`.
 */
@extension("x-porelo-words", #["unsigned"])
scalar HeldItemMark extends string;

/**
 * What became of a released item that did not arrive.
 *
 * One of `refused`, `unknown`.
 */
@extension("x-porelo-words", #["refused", "unknown"])
scalar HeldItemUndeliveredOutcome extends string;

/**
 * How the release of an outgoing item ended when it did not arrive at its place. Such an item does not lapse: it stays
 * in HeldItems over later runs until a person decides it, or until its task is removed.
 */
model HeldItemUndelivered {
    /**
     * refused: it was not written, and may be released, edited or refused again. unknown: it was sent and no answer
     * came, so it may stand at its place; release and EditItem are refused as AlreadyDecided, and refuse takes it off
     * the list, while what may stand at the place stays there.
     */
    outcome: HeldItemUndeliveredOutcome;
    /**
     * Why, by rule; never the forge's own text. Always there for refused, absent for unknown. A text and no list of words:
     * it begins with a rule's name, or is a whole sentence, and a client shows what it does not know as it stands. The
     * names: NotInProfile, NoSuchPullRequest, NoSuchThread, CredentialRefused,
     * Unreachable and any other refusal of the forge's adapter; MovedSinceReview, NoSuchPush, PlaceUnreachable,
     * ResolveUnsupported, MissingForgeToken, ForgeAdapterMissing and any other reason why a place cannot be read; at a
     * waiting push also TextRefused, TooLarge, AnchorOutsideBlob, NotARegularFile, FixOutsideAnchor, OldSideFix and
     * IdReused. A name may be followed by ": " and a detail. Where the task lost a right, or its project no longer lets
     * the item go at once, it is a whole sentence instead.
     */
    reason?: string;
}

/**
 * One review item held for the owner account's decision. Outgoing items come from a task's run and go to its
 * place once released; incoming items come from the place and reach the run once passed. Only undecided items
 * are listed, and released ones that did not arrive.
 */
model HeldItem {
    /** The hold's id, which DecideItem and EditItem name. */
    id: string;
    /** The task whose run it belongs to. */
    task: string;
    /** The place's name: a pull request's https address, or a gate push's "<repository>/<name>". */
    place: string;
    direction: HeldItemDirection;
    /** Where it goes: for an outgoing item the place, for an incoming one the task's run. */
    destination: string;
    /**
     * What it does there: comment (opens a thread at a file's lines), reply (answers a thread) or resolve (marks a
     * thread resolved; only a task's run sends one).
     */
    operation: HeldItemOperation;
    /** A comment's file, repository-relative; absent for a reply. */
    path?: string;
    /** A comment's side: old (the base's file) or new (the reviewed commit's); absent for a reply. */
    side?: HeldItemSide;
    /** A comment's first and last line, inclusive, counted from 1; absent for a reply. */
    startLine?: int64;
    endLine?: int64;
    /** The thread a reply answers or a resolve marks, by its id at the place; absent for a comment. */
    thread?: string;
    /** A comment's proposed replacement of its lines, exact and unescaped; absent when it has none. */
    suggestion?: string;
    /** The commit the run pinned, in full; the item is written against it, but where originalCommit names another. */
    commit: string;
    /**
     * The commit an incoming comment's path and lines are of, in full, when its thread is outdated: at commit, those lines
     * may hold other code. Absent otherwise. HeldItemFile answers it as its commit.
     */
    originalCommit?: string;
    /** The item's exact text, unescaped: what is released is exactly this; absent for a resolve, which says nothing. */
    text?: string;
    /**
     * SHA-256 of the item's content (operation, path, side, lines, thread, text, suggestion; for a resolve the place,
     * the pinned commit and the thread) in lowercase hex, as Porelo computes it; DecideItem and EditItem name the digest
     * they were shown, and a client never computes it.
     */
    digest: string;
    /**
     * The name of the forge account that wrote an incoming item, such as "octocat", which a client shows as
     * "forge account octocat"; absent for an outgoing one.
     */
    from?: string;
    /**
     * Absent: the item came through a message its task signed with its certified key. unsigned: no certified key
     * of the task signed it, as for a reviewer task off a host. Only an outgoing item carries it.
     */
    mark?: HeldItemMark;
    /**
     * Present only as true: a person changed the text, so it is not the task's own wording. No part of the digest, as mark
     * is not, and mark stays as it was.
     */
    edited?: boolean;
    /** When it was held, UTC, RFC 3339, whole seconds. */
    at: string;
    /** The run's number at its place for its task, from 1. */
    run: int64;
    /** Absent: the item waits for its first decision. Otherwise it was released and did not arrive. */
    undelivered?: HeldItemUndelivered;
    /**
     * As Task.runtime of TaskControl, as it stood when this item arrived. Absent on an incoming item; on an outgoing
     * one, it is not known.
     */
    runtime?: string;
    /**
     * As Task.lacks of TaskControl, as it stood when this item arrived. Empty, it lacked none. Absent on an incoming
     * item; on an outgoing one, nothing is known.
     */
    lacks?: string[];
    /**
     * As Task.weaker of TaskControl, as it stood when this item arrived. Absent on an incoming item, where it says
     * nothing; absent on an outgoing one, it reads as true.
     */
    weaker?: boolean;
}

/** The request of HeldItems. */
model HeldItemsRequest {
    /** A task's name; absent lists every task's items on this machine. */
    task?: string;
    /** From a previous answer's cursor; absent for the first page. */
    cursor?: string;
}

/** The answer of HeldItems. */
model HeldItemsAnswer {
    items: HeldItem[];
    /** The next page's cursor; absent on the last page. */
    cursor?: string;
    /**
     * Without a task: each entry of the hold store whose journal cannot be read, or that is no task's, by
     * name; its items are left out and every other task's listed. Absent when every journal was read.
     */
    unreadable?: string[];
}

/**
 * The undecided held items and the released ones that did not arrive, oldest first, in pages. Never offered through
 * MCP: the decision is the owner account's. A cursor is refused as CursorRefused.
 */
@post
@route("/Gate/HeldItems")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false held review items are the owner account's to decide")
op HeldItems(@body request: HeldItemsRequest): HeldItemsAnswer | Errors;

/**
 * What is decided about a held item.
 *
 * One of `release`, `refuse`, `pass`, `dismiss`.
 */
enum DecideItemDecision {
    release,
    refuse,
    pass,
    dismiss,
}

/** The request of DecideItem. */
model DecideItemRequest {
    task: string;
    id: string;
    /** The digest the decider was shown. */
    digest: string;
    decision: DecideItemDecision;
}

/** The answer of DecideItem. */
model DecideItemAnswer {}

/**
 * Decides one held item, if its content is still the one shown. release and refuse are for an outgoing item,
 * pass and dismiss for an incoming one; another is InvalidParameter. A refusal carries no
 * words for the task. The reply is empty; the item leaves HeldItems and Task.held. A released item returns to HeldItems
 * with undelivered when it did not arrive. The task's next run is told nothing of a refuse of an item whose outcome is
 * unknown: it reads at the place whether the item stands there. Never offered through MCP.
 */
@post
@route("/Gate/DecideItem")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false held review items are the owner account's to decide")
op DecideItem(@body request: DecideItemRequest): { @body answer: DecideItemAnswer } | Errors;

/** The request of EditItem. */
model EditItemRequest {
    task: string;
    id: string;
    /** The digest the person was shown. */
    digest: string;
    /** The new text, whole and unescaped. */
    text: string;
}

/** The answer of EditItem. */
model EditItemAnswer {
    /** The whole changed item, with its new digest. */
    item: HeldItem;
}

/**
 * Changes the text of one held outgoing comment or reply, if its content is still the one shown. Only the text changes:
 * path, side, lines, thread and suggestion stay. The item stays held, and its new digest makes a release with the earlier
 * one fail as DigestChanged; undelivered stays until the item is released again or refused. The text is judged as the
 * task's own was: TextRefused names the rule and never the text, TooLarge the limit. An incoming item, and a resolve, which has no text, is InvalidParameter. Refused as NoSuchItem,
 * DigestChanged, AlreadyDecided or Lapsed as DecideItem is; whatever refuses it, nothing is changed. Never offered through
 * MCP: the words that go out are the person's.
 */
@post
@route("/Gate/EditItem")
@extension("x-porelo-function", "Gate")
@extension("x-porelo-since", 5)
@extension("x-mcp", "false held review items are the owner account's to decide")
op EditItem(@body request: EditItemRequest): EditItemAnswer | Errors;

/** The request of HeldItemFile. */
model HeldItemFileRequest {
    task: string;
    id: string;
}

/**
 * Why a side's file comes without its content.
 *
 * One of `tooLarge`, `notARegularFile`, `commitGone`.
 */
@extension("x-porelo-words", #["tooLarge", "notARegularFile", "commitGone"])
scalar HeldItemFileWithheld extends string;

/** A held comment's file on one side: exactly one of content and withheld is there. */
model HeldItemFileSide {
    /** The whole file's bytes, standard base64, "" for an empty file. Nothing says their encoding, or that they are text. */
    content?: string;
    /**
     * tooLarge: above 1048576 bytes, or git's own limit of memory or time ended the reading, so it promises no size.
     * notARegularFile: a link, a submodule or a directory, or a path whose parent is a link; none is followed.
     * commitGone: the mirror no longer holds that side's commit, or, for old, the base is not known.
     */
    withheld?: HeldItemFileWithheld;
}

/** The answer of HeldItemFile. */
model HeldItemFileAnswer {
    /**
     * The commit new is read at, in full: HeldItem.originalCommit where the item has one, whose base is not
     * known, else HeldItem.commit.
     */
    commit: string;
    /**
     * The commit old is read at, in full, as Porelo kept it when the item was held; named also when the mirror no
     * longer holds it. Absent when there is none to compare with, and old is absent then too, or when it is not known, and
     * old is withheld as commitGone.
     */
    base?: string;
    /** The file at base. Absent only when it has none at the item's path, as for a file added or renamed, or without a base. */
    old?: HeldItemFileSide;
    /** The file at commit. Absent only when it has none at the item's path, as for a file removed or renamed. */
    new?: HeldItemFileSide;
}

/**
 * The file a held comment is on, whole on both sides, each read at the comment's path. A side that cannot be shown says
 * why, and the other is answered all the same. It answers for what HeldItems lists, the released items that did not
 * arrive included; a lapsed item is refused as Lapsed, any other as AlreadyDecided, and an id the task never had as
 * NoSuchItem. A reply and a resolve have no file and are InvalidParameter naming id. A mirror that is missing or cannot be
 * read at all is PlaceUnreadable. Never offered through MCP.
 */
@post
@route("/Gate/HeldItemFile")
@extension("x-porelo-function", "Gate")
@extension("x-porelo-since", 7)
@extension("x-mcp", "false held review items are the owner account's to decide")
op HeldItemFile(@body request: HeldItemFileRequest): HeldItemFileAnswer | Errors;

/** No held item of that id for that task. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchItem {
    @statusCode _: 404;
    error: "NoSuchItem";
    parameters: {
        id: string;
    };
}

/** The item's content is not the one its digest names; nothing was decided or changed. */
@error
@extension("x-porelo-kind", "conflict")
model DigestChanged {
    @statusCode _: 409;
    error: "DigestChanged";
    parameters: {
        id: string;
    };
}

/**
 * The item was decided before. A released item that came back as refused can be decided and changed again; one that came
 * back as unknown can only be refused.
 */
@error
@extension("x-porelo-kind", "conflict")
model AlreadyDecided {
    @statusCode _: 409;
    error: "AlreadyDecided";
    parameters: {
        id: string;
    };
}

/**
 * A later run of its task began at its place before it was ever decided, so it can no longer be decided or changed. A
 * released item that did not arrive never lapses.
 */
@error
@extension("x-porelo-kind", "conflict")
model Lapsed {
    @statusCode _: 409;
    error: "Lapsed";
    parameters: {
        id: string;
    };
}

/** One service an adapter describes: it serves the contract of that name at that major version. */
model AdapterService {
    /** Lower case: "review", "build", "git". */
    name: string;
    /** The contract's name: "Review", "Build", "Git". */
    contract: string;
    /** The contract's major. */
    version: int64;
    /** The contract's minor the adapter describes; absent for 0 and from a daemon before this field. */
    minor?: int64;
    /**
     * The functions it serves, as the contract names them: review's read, open, comment, thread-open,
     * thread-resolve, approve, merge, account; build's read-status, read-log; git's fetch, push, admin.
     */
    functions: string[];
    /** The credential kinds it takes, lower case: token, ssh-key, basic, header, ... */
    credentialKinds: string[];
}

/**
 * How a project instance reads review comments.
 *
 * One of `EXTENDED`, `TRUSTED`.
 */
@extension("x-porelo-words", #["EXTENDED", "TRUSTED"])
scalar AdapterInstanceComments extends string;

/** One instance of an adapter's service that a readable project file names. */
model AdapterInstance {
    /** The service, as AdapterService names it. */
    service: string;
    /** Scheme, host and port, ending in "/". */
    address: string;
    /** The projects whose files name it, by name. */
    projects: string[];
    /** How this project instance reads review comments; absent for another service. */
    comments?: AdapterInstanceComments;
    /** Only where the review service serves sign-in: READY or NO_CLIENT_ID. Absent otherwise. */
    signIn?: string;
    /**
     * The name of the forge's product to show, as the adapter's describe gives it (displayName), and only where a git
     * address of the adapter names the instance's host itself: an address form for any host says nothing about which
     * product runs there. Absent otherwise; the host's name is then what can be shown.
     */
    forgeName?: string;
}

/** One adapter as it describes itself, or why it was refused. */
model AdapterInfo {
    adapter: string;
    /** True only for Porelo's own adapter "git", which has no executable. */
    builtIn: boolean;
    /** Empty for a refused adapter. */
    services: AdapterService[];
    /**
     * The address forms under which its instances host git, each ending in "/"; "https://<host>/"
     * stands for an instance's own host.
     */
    gitAddresses: string[];
    instances: AdapterInstance[];
    /** The refusal's words, naming the adapter, where its describe was refused; absent otherwise. */
    refused?: string;
}

/** The request of Adapters. */
model AdaptersRequest {}

/** The answer of Adapters. */
model AdaptersAnswer {
    adapters: AdapterInfo[];
}

/**
 * Every adapter on this machine with its describe, Porelo's built-in git first, and the instances the
 * readable project files name per service, so an interface can offer them when a credential is stored.
 * Reads no vault and asks no forge: a describe is the adapter's own answer.
 */
@post
@route("/Gate/Adapters")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false which credentials reach which forge is the person's choice")
op Adapters(@body request: AdaptersRequest): AdaptersAnswer | Errors;

/**
 * Comment, Reply, Comments, ResolveThread or ReviewSummary named no push that waits, or one whose task
 * container is not recorded; nothing was kept.
 */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchPush {
    @statusCode _: 404;
    error: "NoSuchPush";
    parameters: {};
}

/**
 * The comment's lines are not in that side's file, or are none: a side other than old or new, a startLine
 * before 1, an endLine before startLine.
 */
@error
@extension("x-porelo-kind", "invalid")
model AnchorOutsideBlob {
    @statusCode _: 422;
    error: "AnchorOutsideBlob";
    parameters: {};
}

/** The comment's path is no regular file on that side; a link or a submodule is never followed. */
@error
@extension("x-porelo-kind", "invalid")
model NotARegularFile {
    @statusCode _: 422;
    error: "NotARegularFile";
    parameters: {};
}

/** The replacement reaches past the comment's lines. */
@error
@extension("x-porelo-kind", "invalid")
model FixOutsideAnchor {
    @statusCode _: 422;
    error: "FixOutsideAnchor";
    parameters: {};
}

/** A replacement on the old side, which no commit could take. */
@error
@extension("x-porelo-kind", "invalid")
model OldSideFix {
    @statusCode _: 422;
    error: "OldSideFix";
    parameters: {};
}

/**
 * A text broke a rule; rule names it, never the text itself: "empty" for a blank text, and a rule of the
 * path begins with "path: ", such as "path: empty".
 */
@error
@extension("x-porelo-kind", "invalid")
model TextRefused {
    @statusCode _: 422;
    error: "TextRefused";
    parameters: {
        rule: string;
    };
}

/** A text or a range is over a limit; limit names it. */
@error
@extension("x-porelo-kind", "invalid")
model TooLarge {
    @statusCode _: 422;
    error: "TooLarge";
    parameters: {
        limit: string;
    };
}

/** No thread of that id in this push, or none the caller may write in. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchThread {
    @statusCode _: 404;
    error: "NoSuchThread";
    parameters: {};
}

/** A cursor no page of this push gave. */
@error
@extension("x-porelo-kind", "invalid")
model CursorRefused {
    @statusCode _: 422;
    error: "CursorRefused";
    parameters: {};
}

/** A retry id given before with another comment or reply; nothing was kept. */
@error
@extension("x-porelo-kind", "conflict")
model IdReused {
    @statusCode _: 409;
    error: "IdReused";
    parameters: {};
}

/** The request of CredentialTryPush. */
model CredentialTryPushRequest {
    project: string;
    repository?: string;
    refspec: string;
    source: string;
    id: string;
}

/** The answer of CredentialTryPush. */
model CredentialTryPushAnswer {
    accepted: boolean;
    fingerprint: string;
    message: string;
}

/**
 * Tries one SSH identity without saving a credential or publishing work. Uses the existing mirror;
 * it never initializes or fetches one. source is AGENT (fingerprint or public key id) or FILE (path).
 */
@post
@route("/Gate/CredentialTryPush")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false reaches a forge with the person's SSH key")
op CredentialTryPush(@body request: CredentialTryPushRequest): CredentialTryPushAnswer | Errors;

/**
 * Forwarding could not use the chosen SSH identity, or the forge refused an https credential. No raw remote
 * output is returned.
 */
@error
@extension("x-porelo-kind", "refused")
model PushRefused {
    @statusCode _: 403;
    error: "PushRefused";
    parameters: {
        /**
         * NO_CREDENTIAL, KEY_UNAVAILABLE, or PUSH_REFUSED. Over https only PUSH_REFUSED: the forge refused the token or
         * sign-in offered (source and id name it, "" when none was declared; fingerprint is ""), and message says what
         * to do without repeating git or the server. Any other failed push is not this error.
         */
        outcome: string;
        address: string;
        source: string;
        id: string;
        fingerprint: string;
        /** DEPLOY_KEY when the forge said so, otherwise UNKNOWN. */
        forge: string;
        /** A complete command for a person to start in a terminal, as arguments. */
        command: string[];
        message: string;
    };
}

/** The request of Arrivals. */
model ArrivalsRequest {
    project: string;
    repository: string;
}

/** The answer of Arrivals. */
model ArrivalsAnswer {
    /** read or cannot-say. An armed repository without commits still has an armed row. */
    state: string;
    /** host-file-unavailable for a missing/unreadable/unsafe file, host-answer-refused for malformed data or names. */
    why?: string;
    /**
     * Ledger order. Each row has verdict (accepted, migrated or armed) and arrived (UTC).
     * accepted adds commit, ref and signer (kind, fingerprint, principal, certificate, signed_by);
     * migrated adds commit; armed marks installation of the hook.
     * Empty on cannot-say. An empty file is unavailable, never a successful empty history.
     */
    entries: Arrival[];
}

/**
 * Reads the host's complete published arrival ledger directly, without sudo or a network request.
 * project and repository name the host forge's copies; repository casing is folded to lowercase.
 * A task's MCP endpoint holds project to the task's own project. Reads
 * /etc/porelo-host/organization/arrivals/<project>/<repository>.jsonl, at most 16 MiB,
 * only as a regular root-owned file with root-owned directory ancestors, no symlinks,
 * and no group/other write permission on any component, as for published central state.
 * Missing, unreadable, unsafe, oversized or malformed data is cannot-say, never an empty history.
 * Historical judgements are returned unchanged; signatures are not verified again.
 * These are pre-receive judgements, not proof that the forge updated its refs.
 */
@post
@route("/Gate/Arrivals")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", true)
op Arrivals(@body request: ArrivalsRequest): ArrivalsAnswer | Errors;

/** The request of VerifyCommitSignature. */
model VerifyCommitSignatureRequest {
    commit: string;
    allowedSigners: string[];
}

/** The answer of VerifyCommitSignature. */
model VerifyCommitSignatureAnswer {
    /** The signing key's fingerprint, "SHA256:" and unpadded base64, as ssh-keygen prints it. */
    fingerprint: string;
    /** The principal of the allowed-signers line whose key signed it. */
    principal: string;
}

/**
 * Whether a git commit carries a valid SSH signature by a signer its caller allows, for the window to judge a
 * commit before it pushes it. commit is the raw commit object, as `git cat-file commit` prints it, base64 (base64url
 * taken too), at most 1 MiB decoded; its gpgsig header holds the signature, and the signature is checked over the
 * object without that header, in SSH namespace "git", the only one a commit is signed in. allowedSigners are the
 * lines of an allowed-signers file (`<principal> ssh-ed25519 <key>` and the forms ssh-keygen reads), at most 1000.
 * The daemon reads no repository and no file of the person's: what it judges is what the caller sent. A commit
 * that is no base64 or too large, or allowed signers beyond the bound, answer InvalidParameter. A verifier that does
 * not run or answer in time is CheckImpossible(verifierFailed): nothing is known then, never a refusal. A window whose
 * daemon answers MethodNotFound refuses the push rather than push unchecked.
 */
@post
@route("/Gate/VerifyCommitSignature")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false the person's window judges a commit's signature before its push, never an agent's tool")
op VerifyCommitSignature(@body request: VerifyCommitSignatureRequest): VerifyCommitSignatureAnswer | Errors;

/**
 * Why a commit's signature was refused.
 *
 * One of `unsigned`, `notASignature`, `badSignature`, `signerNotAllowed`.
 */
@extension("x-porelo-words", #["unsigned", "notASignature", "badSignature", "signerNotAllowed"])
scalar CommitSignatureRefusedReason extends string;

/**
 * VerifyCommitSignature judged and refused the commit. 'detail' is for a person, one sentence.
 * unsigned: the commit has no gpgsig header. notASignature: its gpgsig holds no SSH signature (an OpenPGP or X.509
 * one included). badSignature: the signature does not verify over the commit. signerNotAllowed: it verifies, but its
 * key is on no allowed-signers line.
 */
@error
@extension("x-porelo-kind", "refused")
model CommitSignatureRefused {
    @statusCode _: 403;
    error: "CommitSignatureRefused";
    parameters: {
        reason: CommitSignatureRefusedReason;
        detail: string;
    };
}

/** The request of BeginRun. */
model BeginRunRequest {
    /** Container name. */
    task: string;
}

/** The answer of BeginRun. */
model BeginRunAnswer {
    run: int64;
    head: string;
}

/**
 * Begins a task's run at the pull request its start recorded as its place, in this daemon, which keeps
 * every task's current run: its head pinned, its whole conversation read and checked, and what passed
 * handed to the task's mailbox. A start that is not the daemon's own asks this once the task's gate,
 * recorded place and mailbox exist and before its agent runs, so its agent's first look finds the
 * conversation. run is the run's number at that place, head the commit it is pinned to. A task whose
 * recorded place is no pull request is InvalidParameter("task"); the refusals are Start's:
 * NoSuchPullRequest, UnknownForge, NotTheTasksPush, PlaceUnreadable. Never offered on a task's socket.
 */
@post
@route("/Gate/BeginRun")
@extension("x-porelo-function", "Gate")
@extension("x-mcp", "false a run begins for a task its start placed, never at a task's own asking")
op BeginRun(@body request: BeginRunRequest): BeginRunAnswer | Errors;

/** One row of a repository's arrival ledger, as the host wrote it. */
model Arrival {
    /** accepted, migrated or armed; armed marks the installation of the hook. */
    verdict: string;
    /** When it arrived, UTC. */
    arrived: string;
    /** The commit, 40 or 64 lower-case hex digits; absent for armed. */
    commit?: string;
    /** The ref it arrived at; of an accepted row alone, and absent there for a reader who may not see it. */
    ref?: string;
    /** Who signed it; of an accepted row alone, and absent there for a reader who may not see it. */
    signer?: ArrivalSigner;
}

/** Who signed an accepted arrival. */
model ArrivalSigner {
    /** person or task. */
    kind: string;
    /** The signing key's fingerprint, SHA256:... */
    fingerprint: string;
    /** The principal it was judged as; null when it has none. */
    principal: string | null;
    /** certificate or recorded; null when it has none. */
    certificate: string | null;
    /** The fingerprint of the key that certified it, SHA256:...; null when it has none. */
    signed_by: string | null;
}
