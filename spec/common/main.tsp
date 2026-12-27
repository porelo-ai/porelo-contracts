import "@typespec/http";
import "@typespec/openapi";
import "./errors.tsp";
import "./git.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

/** What the contracts of the daemon share: models two of them use, and the errors every call may answer. */
namespace Porelo.Common;

/** Who granted an authorization, and when. Not a secret: the audit fact that a task acts as this person. */
@friendlyName("Authorization")
@extension("x-porelo-common", true)
model Authorization {
    /** The account that ran the grant. */
    grantedBy: string;
    /** When, ISO 8601. */
    grantedAt: string;
}

/** One key a host offers, as this machine saw it. */
@friendlyName("HostKey")
@extension("x-porelo-common", true)
model HostKey {
    /** The algorithm, as ssh names it. */
    type: string;
    /** SHA256:... - the form ssh itself prints, and the form a person is told out of band. */
    fingerprint: string;
    /**
     * Whether the forge at this very host publishes this key, asked over checked https through its adapter: true where
     * it is among the keys the forge publishes, false where the forge publishes others, which may be another machine
     * answering in its place. Absent where the adapter was not or could not be asked over https, the forge publishes
     * none, or what it publishes is not for this port: nothing is known, and it is never read as true. True says that
     * host and key belong together, never that the host is the one the person means. It trusts nothing by itself:
     * trusting the key stays the person's act.
     */
    published?: boolean;
}

/** The project has no conversation: no peer is reached through a transport's own ('<scheme>:'). */
@friendlyName("NoConversation")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unknown")
model NoConversation {
    @statusCode _: 404;
    error: "NoConversation";
    parameters: {
        project: string;
    };
}

/**
 * The name is not a destination declared on this machine. From Destination, 'name' is the destination asked
 * for. From Start, it is the CREDENTIAL whose destination is not declared - the entry the project or the run
 * named, which is what the person corrects - and never the destination's name.
 */
@friendlyName("NoSuchDestination")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unknown")
model NoSuchDestination {
    @statusCode _: 404;
    error: "NoSuchDestination";
    parameters: {
        name: string;
    };
}

/** One thing a clearing handled: of a project, the account or the vault. */
@friendlyName("ClearedItem")
@extension("x-porelo-common", true)
model ClearedItem {
    /**
     * task, mirror, image, conversation, transport, deploy key, signer, vault, keyring, grant and the
     * like.
     */
    kind: string;
    /** Which one, for a person. */
    what: string;
    /** REMOVED, WOULD_REMOVE, NOT_REMOVED, or FOR_A_PERSON: only a person's credentials can remove it. */
    status: string;
    /** Why, where it was not removed or is left for a person; "" otherwise. */
    why: string;
    /** The transport whose account of a project it is, for a reader that acts on it; "" for anything else. */
    transport: string;
    /** The project whose account it is; "" for anything not a project's account. */
    project: string;
}

/**
 * A deploy key this machine made for one repository: the public half, for a person or an interface to
 * register at the forge. The secret half never leaves this machine's vault.
 */
@friendlyName("MachineDeployKey")
@extension("x-porelo-common", true)
model MachineDeployKey {
    /** The id of the credential that holds its secret half. */
    credential: string;
    repository: string;
    /** The repository's upstream it is declared for. */
    upstream: string;
    /** 'ssh-ed25519 AAAA... porelo\@<host>'. */
    publicKey: string;
    /** 'SHA256:...'. */
    fingerprint: string;
    /** What the forge should call it: 'porelo <machine> <project>/<repository>'. */
    title: string;
    /**
     * Whether to register it with write access. False for the project's own repository, which a machine
     * reads and never writes; true for a work repository, where approved work is pushed.
     */
    writeAccess: boolean;
    /** Whether it was made just now rather than found. */
    made: boolean;
}

/** How a task's agent ended its run, as the agent read its own last event. */
@friendlyName("AgentEnded")
@extension("x-porelo-common", true)
model AgentEnded {
    /** When the task's log was last written, ISO-8601. */
    at: string;
    /** Whether the prompt was answered to its end. */
    finished: boolean;
    /** "" when finished; else the text as the agent or its provider gave it. */
    error: string;
    /**
     * Whose the error is: "provider" or "agent". A provider's is named as the provider's, so a person
     * looks there - credits, key, limits - and not at Porelo. "porelo" when Porelo ended the run at its
     * time limit, or when a memory bound ended it.
     */
    source: string;
    /** The provider's HTTP status, when the provider refused: 402, 401, 429, 403. */
    status?: int64;
    /**
     * Changed files and commits in the workspace that never reached the gate: work an agent wrote
     * before it ended and did not push.
     */
    unpushed: int64;
    /**
     * What the agent answered: its last message, as the record its definition declares as the last
     * message gives it, "" when it declares none or wrote none. A long answer keeps its end, at most
     * 16 KiB of its UTF-8 and starting at a whole character, since a work order asks for its last line.
     */
    answer: string;
    /** Whether the answer was longer and only its end is kept. */
    answerCut: boolean;
    /**
     * Whether Porelo ended the run because its time limit passed (Start's minutes): its container was
     * stopped as a stop does, its log, workspace and result kept. finished is false and error names
     * the minutes.
     */
    limit: boolean;
    /**
     * What was taken of the file the task hands back, once its end took it. Absent for a task started
     * without Start's result, and while nothing was taken.
     */
    result?: TaskResult;
}

/**
 * How the work ended. FAILED is derived, never declared by a task.
 *
 * One of `DONE`, `BLOCKED`, `FAILED`.
 */
@friendlyName("EndOutcome")
@extension("x-porelo-common", true)
@extension("x-porelo-words", #["DONE", "BLOCKED", "FAILED"])
scalar EndOutcome extends string;

/** How the work of a task ended, and why. */
@friendlyName("TaskEnded")
@extension("x-porelo-common", true)
model TaskEnded {
    outcome: EndOutcome;
    /** The task's reason, or agentEnded.error for a derived FAILED. */
    why: string;
    /** When the task declared it, or agentEnded.at for a derived FAILED, ISO-8601. */
    at: string;
}

/** What the host took of the one file a task hands back, named by Start's result. */
@friendlyName("TaskResult")
@extension("x-porelo-common", true)
model TaskResult {
    /** The file's name, as Start was given it. */
    name: string;
    /**
     * "handed": taken whole, its text answered by Result. "missing": no file of that name was there.
     * "too-large": larger than 1 MiB (1048576 bytes). "unreadable": a link, a directory or anything but
     * a regular file, one the host may not read, or one that is not UTF-8 text or holds a control
     * character other than tab, line feed and carriage return. A client shows a word it does not know
     * by itself; this list may grow.
     */
    state: string;
    /**
     * What was read; for "too-large" the size the file's attributes give. 0 for "missing", and for
     * "unreadable" where nothing could be read.
     */
    bytes: int64;
}

/**
 * Whether a finished run's last message was a question. See Task.asked.
 *
 * One of `ASKED`, `DID_NOT_ASK`, `CANNOT_SAY`.
 */
@friendlyName("Asked")
@extension("x-porelo-common", true)
@extension("x-porelo-words", #["ASKED", "DID_NOT_ASK", "CANNOT_SAY"])
scalar Asked extends string;

/** Where a task's reviewed work landed. */
@friendlyName("Landed")
@extension("x-porelo-common", true)
model Landed {
    /** The branch it was forwarded to, such as porelo/shell. */
    branch: string;
    /** The ref a reading task fetches it by, refs/porelo/landed/<task>/<branch>. */
    ref: string;
    /**
     * What a reading task's clone holds it as after git fetch, origin/landed/<task>/<branch>: the name
     * its order gives, copied unchanged.
     */
    remote: string;
    /** The commit forwarded there. */
    commit: string;
}

/**
 * What a task may do at its place and through its own endpoint: the actions push, reply, openThreads and
 * resolveThreads, the endpoint rights start, stop, done and report, and the one judgment, reject.
 *
 * No method answers a missing right: no caller of this interface can lack one. A task meets it as the rule
 * "RightMissing: <right> (<act>)", <right> a value of Right, in the refusal of what it handed to its mailbox and
 * in its gate's log for a push; a method of its own endpoint that its rights lack answers
 * MethodNotFound.
 *
 * A request holds it too, so it is a closed list here.
 */
@friendlyName("Right")
@extension("x-porelo-common", true)
enum Right {
    push,
    reply,
    openThreads,
    resolveThreads,
    start,
    stop,
    done,
    report,
    reject,
}

/** A right a task holds, as an answer names it: one of Right's words, or one a later daemon adds. */
@friendlyName("HeldRight")
@extension("x-porelo-common", true)
@extension("x-porelo-words", #["push", "reply", "openThreads", "resolveThreads", "start", "stop", "done", "report", "reject"])
scalar HeldRight extends string;

/** What an operation of a service does, as the service itself says: read changes nothing, write may. */
@friendlyName("ToolAccess")
@extension("x-porelo-common", true)
enum ToolAccess {
    read,
    write,
}

/**
 * Resources or prompts a task may use, by name, by pattern or both; without either it is none. A pattern is a regular
 * expression that has to match the whole name.
 */
@friendlyName("GrantedNames")
@extension("x-porelo-common", true)
model GrantedNames {
    names?: string[];
    patterns?: string[];
}

/**
 * What a task may call of one service or outside MCP server. Each member but service adds to the grant, so one that
 * names the service alone grants nothing. It is judged at each call, so a pattern also covers what the service adds
 * later.
 */
@friendlyName("ToolGrant")
@extension("x-porelo-common", true)
model ToolGrant {
    /** A service the project file lists as signed, or an outside MCP server it names. */
    service: string;
    /** The tools by their exact names. */
    tools?: string[];
    /** Regular expressions for tools; each has to match the whole name. */
    patterns?: string[];
    /**
     * Every tool the service gives this access; write covers read too. A tool whose access is not known is never granted
     * by it. An outside server's tools never have one Porelo trusts, so naming it there is refused as toolNotReleased.
     */
    access?: ToolAccess;
    resources?: GrantedNames;
    prompts?: GrantedNames;
    /** Whether the server may ask the task's model for an answer. Absent means false. */
    sampling?: boolean;
}

/**
 * Where a run works. Exactly one field is set; a Place with none or several is refused as
 * InvalidParameter.
 */
@friendlyName("Place")
@extension("x-porelo-common", true)
model Place {
    /** A push at this machine's gate. */
    gatePush?: GatePush;
    /**
     * A pull request by its https address, such as "https://forge.example/owner/repo/pull/12": no user, query or
     * fragment, at most 2048 ASCII characters, otherwise InvalidParameter. Its host names a
     * forge instance this machine knows, otherwise UnknownForge.
     */
    pullRequest?: string;
    /** The task's own pull request, the one its pushes opened. */
    ownPullRequest?: boolean;
}

/** A push at the gate. Its threads follow the task's container and the push's name, whatever its head. */
@friendlyName("GatePush")
@extension("x-porelo-common", true)
model GatePush {
    /** The project's repository; absent for the task's own. */
    repository?: string;
    /** The push's name, which is its task's name (PendingPush.name). */
    name: string;
    /**
     * The full commit (40 or 64 lower-case hex digits) the push's head must still be, for another task's waiting
     * push only: a start that tries reviewed work names the commit reviewed, and is refused as PlaceUnreadable
     * MovedSinceReview when the head has moved since. Absent: whatever its head is.
     */
    commit?: string;
}

/**
 * The build of one commit the task pushed, as Porelo handed it into the task: build-<first 12 of commit>.txt in
 * /porelo/files, and each delivered log beside it. A log's text is in the task only.
 */
@friendlyName("Build")
@extension("x-porelo-common", true)
model Build {
    commit: string;
    /** "queued" | "running" | "success" | "failure" | "cancelled" | "unknown" */
    verdict: string;
    /**
     * Every job the forge reports for the commit, in its order, once the verdict is "failure" or final: with the
     * project's builds.logs "failure" (the default) a log for each failed job, with "all" a log for every job once
     * the verdict is final. Empty while queued or running, and for "unknown". At most 50.
     */
    jobs: BuildJob[];
    /** UTC, when the verdict last changed. */
    since: string;
    /**
     * Why "unknown" - a rate limit, a credential the forge refused, the vault shut, no build for that commit, no
     * verdict within the deadline - or what more the forge said; empty otherwise.
     */
    detail: string;
    /**
     * Each run of a workflow for the commit, with its own state, at every answer of the reader - also while queued or
     * running, one line each on a tile. Empty when the reader names none. At most 50.
     */
    runs: BuildRun[];
}

/** One run of a workflow for a commit. */
@friendlyName("BuildRun")
@extension("x-porelo-common", true)
model BuildRun {
    /** As the forge spells it, one line of printable text. */
    name: string;
    /** What became of it, lower case, or its state while it is not finished: "queued" | "in_progress" | ... */
    result: string;
    /** What started it, lower case as the forge spells it: "push", "pull_request", ...; at most 64 code points. */
    event?: string;
    /** The forge's run id, one printable line of at most 64 code points; absent when the reader names none. */
    id?: string;
}

/** One job of a build. */
@friendlyName("BuildJob")
@extension("x-porelo-common", true)
model BuildJob {
    /** As the forge spells it, workflow and job: "Build / unit tests". */
    name: string;
    /**
     * What became of it, as the forge says it, lower case: "success" | "failure" | "cancelled" | "skipped" | ...;
     * while it is not finished, its state: "queued" | "in_progress" | ... A client shows one it does not know as it
     * comes.
     */
    result: string;
    /**
     * Its log's name in /porelo/files, the log's last 64 KiB: build-<first 12 of commit>-<n>.log, n counting from 1 in
     * this list; empty when no log of it was delivered.
     */
    log: string;
    /** The id of one of this build's runs; absent when the reader names none or an unknown run. */
    run?: string;
    /**
     * For a failed job, at most 50 failed tests as the runner names them, each one printable line of at most
     * 200 code points. Absent when the reader names none.
     */
    failedTests?: string[];
    /**
     * The forge's HTTPS job page, at most 2048 ASCII characters without spaces or user information; absent when
     * the reader gives none of that form. Build status prints a page only on the repository upstream's host;
     * it groups jobs under their run's trigger and id, lists unassigned jobs apart, and prints a failed job's
     * tests instead of its log when tests are named.
     */
    url?: string;
}

/** One file handed to a running task, as the record holds it. */
@friendlyName("HandedFile")
@extension("x-porelo-common", true)
model HandedFile {
    /** As it appears in /porelo/files. */
    name: string;
    bytes: int64;
    /** Of the content, lower-case hex. */
    sha256: string;
    /** UTC, when it was complete in the task. */
    at: string;
    /**
     * Who handed it in: the account the call came from, or "porelo" for what Porelo hands in itself (a build's
     * verdict and log). A client compares against "porelo", never guesses from the file's name.
     */
    by: string;
    /** The task's run it went to: Task.run then. */
    run: string;
    /**
     * The https address a fetched file came from, as the task's porelo-mcp said it, never checked. Absent for a file a
     * person or Porelo handed in, never empty.
     */
    from?: string;
}

/**
 * One thing that keeps the account's unattended starts back. kind is restart, after a restart of the host
 * until the person says Go on; emergency, after an emergency stop (Panic) until the person lifts it; host,
 * set by the host's administration while it locks the person or is taken down, and lifted only by it. A
 * client shows a kind it does not know by its word, never as no hold. id names this one hold: a lift names
 * it, and a hold set anew (a second restart) has another. since is when it began, ISO-8601 UTC, "" where it
 * cannot be read. by names who set it, as "<kind>:<id>" (person:cli, person:socket, host:porelo-host);
 * absent for a restart. reasons, for kind host only: lock, down, or both.
 */
@friendlyName("StartsHold")
@extension("x-porelo-common", true)
model StartsHold {
    kind: string;
    id: string;
    since: string;
    by?: string;
    reasons?: string[];
}

/** A checkout Porelo made: its path on the machine, and the project and repository a start names to run there again. */
@friendlyName("MadeCheckout")
@extension("x-porelo-common", true)
model MadeCheckout {
    path: string;
    project: string;
    repository: string;
}

/**
 * Where one source's builds are read, as project.yml's builds keys spell them; kept on this machine alone.
 * credential is the vault entry's name, never its value.
 */
@friendlyName("SourceBuild")
@extension("x-porelo-common", true)
model SourceBuild {
    adapter: string;
    address: string;
    api?: string;
    credential?: string;
    logs?: string;
}

/**
 * How a subtree's address was found.
 *
 * One of `remote`, `kept`, `project`, `made`.
 */
@friendlyName("SubtreeAddressFrom")
@extension("x-porelo-common", true)
@extension("x-porelo-words", #["remote", "kept", "project", "made"])
scalar SubtreeAddressFrom extends string;

/** A subtree of a checkout, as its history and this machine say. */
@friendlyName("Subtree")
@extension("x-porelo-common", true)
model Subtree {
    /** Its prefix in the checkout, of one path component or several (vendor/lib). */
    directory: string;
    /**
     * Where it comes from. Absent while no remote of the checkout holds its split commit and nothing is kept for it
     * on this machine.
     */
    address?: string;
    /**
     * How the address was found: remote (a remote of the checkout holds the split commit), kept (KeepSubtreeSource),
     * project (project.yml names it) or made (this machine made the checkout). Absent with address. Found by remote
     * or project it is a suggestion: a start uses it only once the person keeps it with KeepSubtreeSource.
     */
    addressFrom?: SubtreeAddressFrom;
    /** The remote, with addressFrom remote. */
    remote?: string;
    /**
     * The branch it is pulled from, as kept, made, or the remote's branch that holds the split commit. Absent when
     * none is known.
     */
    branch?: string;
    /** The source's commit it was last added or pulled at (git-subtree-split). */
    split: string;
    /**
     * Whether it was added and pulled with --squash. A false one refuses a start, since its whole history would reach
     * the task.
     */
    squashed: boolean;
    /**
     * Whether the source's branch moved past split, as its address answered. Absent where it was not asked, as an
     * address only suggested, or could not be; movedWhy then says why.
     */
    moved?: boolean;
    movedWhy?: string;
    /**
     * The build source kept for it. Absent where none is kept; the project's builds then serve it where they read its
     * address.
     */
    build?: SourceBuild;
}

/**
 * What a release did with one source.
 *
 * One of `pushed`, `unchanged`, `refused`, `uncertain`.
 */
@friendlyName("SourcePushState")
@extension("x-porelo-common", true)
@extension("x-porelo-words", #["pushed", "unchanged", "refused", "uncertain"])
scalar SourcePushState extends string;

/**
 * What kind of place approved work goes to. It alone decides what a screen says, never the form of the address; an
 * unknown one is shown by its address.
 *
 * One of `CHECKOUT`, `FORGE`, `SOURCES`.
 *
 * - `CHECKOUT`: The work of a guarded task of 'default' started in a checkout on this machine, one Porelo made at an earlier start
 *   included, goes back into that checkout, its subtrees' directories with it. Nothing leaves the machine; the person
 *   pushes on.
 * - `FORGE`: The work of an online task, or of a guarded one started without a checkout, goes to the central forge; on
 *   a host with its own forge an approval brings it to that forge first, and PushToCentral on to the central one. A
 *   start that names a project other than 'default' is one of these, also when it is made in a checkout.
 * - `SOURCES`: The work of a guarded task whose start made its checkout from several addresses goes to each of them, for
 *   its directory.
 */
@friendlyName("WorkTargetKind")
@extension("x-porelo-common", true)
@extension("x-porelo-words", #["CHECKOUT", "FORGE", "SOURCES"])
scalar WorkTargetKind extends string;

/** Where a task's work goes: at once for an online task, once approved for a guarded one. */
@friendlyName("WorkTarget")
@extension("x-porelo-common", true)
model WorkTarget {
    kind: WorkTargetKind;
    /**
     * With CHECKOUT the checkout's top folder on the daemon's machine, with FORGE the central forge's address without a
     * credential, with SOURCES "": each address stands in CanStart's sources before the start and in the task's own
     * (Task.sources) after it.
     */
    address: string;
    /**
     * The branch the work goes to when none is named. With CHECKOUT the branch named at the start, else porelo/<task>, at a
     * pull request too. With FORGE the branch of the pull request the task works at or goes on in, else the branch
     * recorded for the task, else porelo/<task>. "" with SOURCES, and where Approve would answer BranchRequired or
     * BranchRefused.
     */
    branch: string;
    /**
     * The pull request the task was placed at with the right push, with CHECKOUT and FORGE alike; absent otherwise. With
     * CHECKOUT it says where the person pushes the approved branch to.
     */
    pullRequest?: WorkPullRequest;
}

/** The pull request a task's own commits are meant for. */
@friendlyName("WorkPullRequest")
@extension("x-porelo-common", true)
model WorkPullRequest {
    /** Its https address. */
    url: string;
    /** Who owns the repository its branch is in: for one from a fork, not the owner of url's. Absent where the forge does not say it. */
    owner?: string;
    /** The branch it comes from. Absent where the forge does not say it. */
    branch?: string;
}

/** What one source got from a release of the task's work. */
@friendlyName("SourcePush")
@extension("x-porelo-common", true)
model SourcePush {
    directory: string;
    address: string;
    /** The branch at the source. */
    branch: string;
    /**
     * pushed: branch holds the task's work, put there by this release or an earlier one of the same work.
     * unchanged: the task changed nothing in the directory, so no branch was made.
     * refused: nothing went, and detail says why.
     * uncertain: a push was sent and its end is not known. Releasing again is safe: no push is forced, and work that
     * did land answers pushed.
     */
    state: SourcePushState;
    /**
     * The commit split out, and when it was pushed (ISO-8601 UTC), both of the push that put it there; "" unless
     * pushed.
     */
    commit: string;
    at: string;
    /** For a person; "" when there is nothing to say. */
    detail: string;
}

/** One source of a task, as its start recorded it. */
@friendlyName("TaskSource")
@extension("x-porelo-common", true)
model TaskSource {
    directory: string;
    /** "" in what a task itself is answered, as in its push: where a source lies is the person's alone. */
    address: string;
    /** The branch its changes go to. */
    branch: string;
    /** As SourceCheck.pushChecked was at the start. */
    pushChecked: boolean;
    /** Its last release, kept in every state until the next one replaces it; absent before the first. */
    push?: SourcePush;
    /**
     * As Task.builds, buildReader, buildProblem and buildsCredential, for this source's branch. Followed in an online
     * project alone.
     */
    builds: Build[];
    buildReader: string;
    buildProblem: string;
    buildsCredential?: MissingCredential;
}

/**
 * A value a task was started with, and where it came from: "command line", "file <path>", "environment",
 * "default", or what a client of Start says, such as "form" - "client" when it says nothing. values holds exactly
 * one value for a parameter project.yml does not declare a list, and 1 to 16 values, in the order given, each
 * once, for one it declares with list: true. Each value is checked against the declaration on its own and holds
 * no control character, so no newline.
 */
@friendlyName("ParameterValue")
@extension("x-porelo-common", true)
model ParameterValue {
    values: string[];
    origin: string;
}

/** Something a later source took away from what the project sets, and which source did. */
@friendlyName("RemovedSetting")
@extension("x-porelo-common", true)
model RemovedSetting {
    /** As SettingToAllow.key. */
    key: string;
    /** The source that removed it: "porelo.yml of <repository>" or "the local override". */
    by: string;
}

/**
 * A credential this machine lacks for something beside the agent: what it is for, what is needed, and what to run
 * ON THAT MACHINE to make it. storeCommand reads nothing on standard input.
 */
@friendlyName("MissingCredential")
@extension("x-porelo-common", true)
model MissingCredential {
    /** "builds" for now; show an unknown one as it comes. */
    for: string;
    /**
     * The id of the credential that answers the need and whose value this machine does not hold, or that the
     * project file names. Absent when no credential answers the need.
     */
    credential?: string;
    /**
     * What is needed: the instance of the adapter that reads the builds, the service "build" and the function
     * "read-status", the holder (the person), as a credential is found by.
     */
    need: Need;
    /**
     * The adapter that reads the builds, by the name the project's builds.adapter gives it ("forge-a" for one); ""
     * for a task whose record was kept before this field.
     */
    forge: string;
    storeCommand: string[];
    /**
     * What it takes after storeCommand ran: "ask-again" (CanStart answers anew) or "restart" (a running task
     * follows its builds only from its next start). Show an unknown one as it comes.
     */
    afterStore: string;
}

/**
 * A project this machine knows about.
 *
 * Not something Porelo creates: a project is somebody's directory with a project.yml in it, and
 * this reports what has been seen of one rather than owning it.
 */
@friendlyName("Project")
@extension("x-porelo-common", true)
model Project {
    /** Project name, as its file declares it. */
    name: string;
    /** offline, guarded or online. "" when no task has recorded one. */
    securityClass: string;
    /**
     * Absolute path of its project.yml on the daemon's machine, which every gate method and Start
     * take. "" when nothing recorded one, or when the recorded file is no longer there - reported
     * absent rather than as a path nothing can read, so a call made with it cannot fail for a
     * reason that looks like a fault in the daemon.
     */
    file: string;
    /**
     * A host carries it for this person and it has no file here yet, so file is "". Nothing fetched
     * it to say so. TakeProject brings the file, when the person acts on this row; false everywhere
     * else, and once the file is here.
     */
    carried: boolean;
    /**
     * The host the organization places it on, as this machine last read the organization; "" where it is placed on
     * none. Absent where that is not known: no reading kept, one that cannot be read or that waits
     * and does not name it, or a host that carries it and does not say its own name. Never read as none.
     */
    host?: string;
    /**
     * The host's published project progress: pending, carried, taking, waiting-for-token, held or refused.
     * cannot-say when the checked publication is unavailable or refused. Absent off a host and
     * for a valid older publication without progress. A state other than carried withholds carrying.
     */
    hostState?: string;
    /**
     * The host's explanation, or a bounded printable refusal naming the rejected field/value.
     * Absent when there is no explanation. waiting-for-token needs the person's forge token once
     * per new repository to install its read key and copy it; the host keeps no token.
     */
    hostWhy?: string;
    /** Completed copies in the current taking run. Absent in every other state and while counting. */
    hostTakingDone?: int64;
    /** Deduplicated repositories to copy in this taking run. Absent while counting or outside taking. */
    hostTakingTotal?: int64;
    /** UTC instant when this project's current taking run began. Absent outside taking. */
    hostTakingSince?: string;
    /**
     * The project's host file and why it does not read. Absent when the file reads or this machine
     * is no host of the project for this person; other projects remain listed when one file fails.
     */
    hostFileError?: string;
    /**
     * Whether this machine is a host of the project for this person: true where the host's file for it
     * is here, readable or not (hostFileError then says why not), false everywhere else. The one field
     * that decides "this machine is the project's host"; never read that from hostState, which is also
     * absent on a host for a valid older publication without progress.
     */
    hostedHere: boolean;
    /** The gate's mirror for it. "" when it has never used the gate. */
    mirror: string;
    /** How many pushes are waiting for review in that mirror. */
    pending: int64;
    /** How many of its tasks exist right now, running or stopped. */
    tasks: int64;
    /**
     * How many of those are up. A project with none is the ordinary case - between tasks, or after
     * one was stopped and can still be resumed - so both numbers are given rather than one being
     * inferred from the other. This list is every project, not only the busy ones.
     */
    running: int64;
    /**
     * Whether a task image for this project exists, so work can start here without building one
     * first. That is the whole claim: it does NOT say the image still matches the project file as
     * it stands now. A project that has never run answers false, which is a normal state and not a
     * fault - it means the first task here will spend minutes building before anything happens.
     */
    prepared: boolean;
    /**
     * Latest recorded task start or message event of this project on this machine, ISO-8601 instant.
     * "" when none can be read. Not a judgment that the project is unused.
     */
    lastUsed: string;
    /**
     * The repositories this project has, its own first.
     *
     * Never empty for a project whose file can be read: every project has its own repository. Empty
     * means the file could not be read, which is NOT the same as a project with one repository - do
     * not render it as one.
     *
     * A project 'carried' and not taken here yet has no file: its rows are the repositories the
     * host's file names, each carriedHere and nothing measured; none where the host carries it whole.
     *
     * Objects rather than parallel lists of names, mirrors and counts: lists indexed together drift
     * the moment one is built from a different source, and the drift is silent.
     */
    repositories: Repository[];
    /**
     * ABSENT, READY, STALE or UNKNOWN - what 'prepared' cannot say.
     *
     * STALE means an image exists and was built before the project file changed under it, so work
     * would start in something the file no longer describes and nothing would mention it. That is
     * the state this field exists for; a bool could only ever say whether something was there.
     *
     * UNKNOWN is an image that does not record what it was built from - built by an older Porelo, or
     * belonging to a project whose file has moved. Not stale: nothing here knows either way, and
     * reporting it as stale would send somebody rebuilding for no reason.
     *
     * Only the base image and the image snippet decide this. Egress, limits and the upstream change
     * what a task may do rather than what it is built from, and counting them would call an image
     * stale after an edit that could not have changed it - which teaches people to ignore the word.
     */
    preparedState: string;
    /**
     * Commits the upstream has that this project's mirror does not. MEANINGLESS unless
     * behindReason is MEASURED - it is 0 for every other reason, and 0 there does not mean up to
     * date. Never render this number without behindMeasured beside it.
     */
    behind: int64;
    /**
     * When 'behind' was measured, RFC 3339. "" when it never was.
     *
     * Not optional decoration. The daemon measures on a timer, because a reply field that fetched
     * would make this list occasionally take thirty seconds for reasons nothing on screen explains
     * - so what you get is a number with an age, and the only thing worse than a stale answer is a
     * stale answer that looks fresh.
     */
    behindMeasured: string;
    /**
     * Why 'behind' is what it is. New values may appear; render an unrecognised one rather than
     * throwing, by the same rule as every other enumeration here.
     *
     *   MEASURED       the number is real, and behindMeasured says when it was taken
     *   NEVER_CHECKED  nothing has looked yet. NOT the same as being up to date
     *   NO_UPSTREAM    the mirror was created empty, so there is nothing to be behind
     *   OFFLINE        the project reaches nothing by class, so asking would break that promise
     *   FAILED         looking failed; behindDetail says what git said
     */
    behindReason: string;
    /**
     * What went wrong, for FAILED. "" otherwise. Prose for a person - never parsed, and never
     * rendered as a number.
     */
    behindDetail: string;
    /**
     * What project.yml names under 'credentials:': a vault entry's name to the destination it is for, which
     * every task of the project holds. Names only, never a value.
     */
    credentials: Record<string>;
}

/**
 * One repository of a project, and the state that belongs to it rather than to the project.
 *
 * A project is a unit of work over one or more repositories and a task works on exactly one of
 * them, so each of these has its own mirror, its own review branch and its own distance from its
 * own upstream. A screen that showed one of each per PROJECT would be showing one repository's
 * numbers against all of them.
 */
@friendlyName("Repository")
@extension("x-porelo-common", true)
model Repository {
    /** What Start and the gate methods take as 'repository'. */
    name: string;
    /**
     * Whether this is the project's own repository - where project.yml and what the project is run by
     * live. Reported rather than left to be worked out by comparing this to the project's name.
     */
    own: boolean;
    /**
     * Where approved work goes, or "" when it has none. A repository without an upstream is one
     * whose work stays on this machine, which is a legitimate state.
     */
    upstream: string;
    /** The bare mirror on this machine, or "" when it has never been used. */
    mirror: string;
    /** Pushes waiting for review in that mirror. The project's own 'pending' is the sum of these. */
    pending: int64;
    /**
     * Commits this repository's upstream has that its mirror does not. MEANINGLESS unless
     * behindReason is MEASURED, exactly as on the project. Never render it without behindMeasured.
     */
    behind: int64;
    /** When 'behind' was measured, RFC 3339. "" when it never was. */
    behindMeasured: string;
    /** Why 'behind' is what it is. Same values as the project's. */
    behindReason: string;
    behindDetail: string;
    /**
     * Commits the host forge's copy of this repository has that its central forge lacks, as the
     * host last answered: the commits for 'central' ahead, 0 for up-to-date. Absent where no answer
     * gave a number, which is NOT 0: 0 says nothing waits to reach central. Absent off a host.
     */
    ahead?: int64;
    /**
     * When 'ahead' was answered, RFC 3339; absent with it. A later answer that was refused keeps
     * both as they were.
     */
    aheadMeasured?: string;
    /**
     * How the host forge's copy stands against central, as the host last said: up-to-date, ahead,
     * moved-on (central has commits the copy lacks, and the copy none central lacks, or which is not
     * known), diverged (each holds commits the other lacks: a task merges central/main), cannot-say or
     * no-central. cannot-say is also
     * what Porelo records when the host's answer was refused or could not be asked. New values may
     * appear. Absent off a host, before the host's first answer, and where carriedHere is not
     * true; ahead, aheadMeasured and centralWhy with it.
     */
    central?: string;
    /**
     * Why 'central' is cannot-say, one line: the host's own (no-read-key, unreachable,
     * no-central-main, local) or Porelo's (host-answer-refused: <field/value>, host-command-failed). Absent
     * otherwise.
     */
    centralWhy?: string;
    /**
     * Whether this machine, a host of the project, carries this repository: the host's file names
     * it or carries the project whole, and its forge keeps a copy. A start on one it does not carry
     * is refused. Absent on a machine that is no host of the project.
     */
    carriedHere?: boolean;
    /**
     * The project's hostState/hostWhy while it waits or cannot be read. Otherwise the repository's
     * own progress when published: taken, waiting, not-carried, held or no-central; a legacy project
     * progress without repository progress uses carried. Unknown states refuse the whole publication.
     * Placement is always necessary: host progress can only withhold carriedHere, never grant it.
     */
    hostState?: string;
    hostWhy?: string;
    /**
     * The project's tasks on this repository, running or stopped; a task naming no repository counts
     * on the project's own. A task of a repository the file no longer names counts on the project
     * alone.
     */
    tasks: int64;
    /** How many of those are up. */
    running: int64;
    /**
     * Everything a task on this repository may reach, each saying which block granted it: always the
     * project's, since what a task may reach is the project's alone.
     */
    egress: Grant[];
    /** What a task on this repository may consume, and where each key came from: always the project. */
    limits: ResolvedLimits;
    /**
     * The agent the project file names for this repository, by the name Agents reports; "" when it
     * names none. Start takes it when its own 'agent' is omitted. Whether it is installed here is
     * CanStart's question.
     */
    agent: string;
    /** The nickname the project file gives this repository's agent, or "" when it gives none. */
    nickname: string;
    /**
     * The name this repository's agent goes by in a conversation and on its commits: "Agent
     * <nickname>", or "Agent <Name>", capitalized, without one. Show it as it is; never build it.
     */
    goesBy: string;
    /**
     * Whether it is a checkout Porelo made for the project on this machine, which no project file names and no other
     * machine offers. Absent when it is not.
     */
    keptHere?: boolean;
    /**
     * With keptHere: the repositories it holds, as Subtrees answers them, their addresses not asked: moved is absent.
     */
    subtrees?: Subtree[];
}

/** One thing a repository may reach. */
@friendlyName("Grant")
@extension("x-porelo-common", true)
model Grant {
    /** The set name or the host. */
    value: string;
    /** "set" or "domain". */
    kind: string;
    /** Which block declared it: "project", since what a task may reach is the project's alone. */
    from: string;
}

/**
 * What a task on one repository may consume, resolved.
 *
 * What a task may consume is the project's alone, so the three '...From' fields say "project" - which
 * covers BOTH a value the project file wrote and Porelo's own default, which this side cannot tell
 * apart today. Do not render "project" as "written by hand".
 */
@friendlyName("ResolvedLimits")
@extension("x-porelo-common", true)
model ResolvedLimits {
    /** Memory limit, or "" for no limit. */
    memory: string;
    /** CPU limit, or "" for no limit. */
    cpus: string;
    /** Process limit. */
    pids: int64;
    memoryFrom: string;
    cpusFrom: string;
    pidsFrom: string;
}

/** Where a credential is used: one instance of an adapter, and optionally a part of it. */
@friendlyName("CredentialInstance")
@extension("x-porelo-common", true)
model CredentialInstance {
    /** The adapter serving the instance, as Adapters names it: "forge-a", "git" for Porelo's own. */
    adapter: string;
    /** Scheme, host and port, ending in "/": "https://forge.example/". */
    address: string;
    /**
     * A part below the address, without a leading "/": "acme/" for one organization. Absent for the
     * whole instance. A record for a part is chosen over one for the whole.
     */
    path?: string;
}

/** Whose credential it is. A task's credential is never another task's, a project's never a person's. */
@friendlyName("CredentialHolder")
@extension("x-porelo-common", true)
model CredentialHolder {
    /** PERSON, TASK, PROJECT, HOST or ORGANIZATION. Read as a string; a new one is never an error. */
    kind: string;
    /** A task's id or a project's name; absent for PERSON, HOST and ORGANIZATION. */
    identity?: string;
}

/** What something needs a credential for. Exactly one of instance and address is given. */
@friendlyName("Need")
@extension("x-porelo-common", true)
model Need {
    instance?: CredentialInstance;
    /**
     * A repository's address. Mapped to its instance as a project file without git or reviews is: the
     * installed adapter whose git addresses cover it (INSTANCE_UNKNOWN when none does,
     * INSTANCE_AMBIGUOUS when two do).
     */
    address?: string;
    /** The service the credential is used with: "git", "review", "build", ... */
    service: string;
    /** The function of that service, when only one is needed. */
    function?: string;
    holder: CredentialHolder;
    /** The account's login, when it must be that one. */
    account?: string;
    /** The kind, when it must be that one. */
    kind?: string;
}

/** One service of an installed program, as its describe names it. */
@friendlyName("AdapterServiceDescribed")
@extension("x-porelo-common", true)
model AdapterServiceDescribed {
    /** The service's name: agent, build-tool or transport. */
    name: string;
    /** The contract it follows. */
    contract: string;
    /** The contract's major. */
    version: int64;
    /** The contract's minor the program describes; absent for 0 and from a daemon before this field. */
    minor?: int64;
    /** The functions it serves, in the contract's spelling. */
    functions: string[];
    /** The kinds of credential it takes. */
    credentialKinds: string[];
}

/** A gate method was called without naming a project file. */
@friendlyName("ProjectRequired")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "invalid")
model ProjectRequired {
    @statusCode _: 422;
    error: "ProjectRequired";
    parameters: {};
}

/** A file name Porelo does not take; 'reason' says why. */
@friendlyName("FileNameRefused")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "invalid")
model FileNameRefused {
    @statusCode _: 422;
    error: "FileNameRefused";
    parameters: {
        name: string;
        reason: string;
    };
}

/**
 * Start refuses a repository reached over ssh at a host this machine never met, before anything is
 * made: CanStart answers the same as UNKNOWN_HOST_KEY. detail says what to do.
 */
@friendlyName("UnknownHostKey")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "conflict")
model UnknownHostKey {
    @statusCode _: 409;
    error: "UnknownHostKey";
    parameters: {
        host: string;
        hostKeys: HostKey[];
        detail: string;
    };
}

/**
 * Start refuses a repository whose upstream cannot be read when there is no mirror yet to start from,
 * before anything is made: CanStart answers the same as UPSTREAM_<cause>. 'cause' is KEY_REFUSED,
 * NOT_FOUND, UNREACHABLE or UNREADABLE, or UNKNOWN_HOST_KEY for a host whose key changed since it was
 * trusted; 'fix' is the command that helps, or "".
 */
@friendlyName("UpstreamUnreadable")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unavailable")
model UpstreamUnreadable {
    @statusCode _: 503;
    error: "UpstreamUnreadable";
    parameters: {
        cause: string;
        detail: string;
        fix: string;
    };
}

/**
 * The name is not a task Porelo created.
 *
 * An error rather than an empty-looking answer, deliberately. WorkHeld answers "readable: false"
 * for a task nobody could look inside, and a name that was never a task is not that - conflating
 * them would let a client's wrong argument arrive as a legitimate answer, which is the failure
 * the Backups documentation gap produced.
 */
@friendlyName("NoSuchTask")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unknown")
model NoSuchTask {
    @statusCode _: 404;
    error: "NoSuchTask";
    parameters: {
        task: string;
    };
}

/**
 * A Stop, a Start bringing a task back, or another call naming a task, named a task the caller did not
 * start, or none; any call but Stop may also name the caller itself. 'parent' is the task that did, ""
 * for one a person started or none.
 */
@friendlyName("NotItsOwn")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "refused")
model NotItsOwn {
    @statusCode _: 403;
    error: "NotItsOwn";
    parameters: {
        task: string;
        parent: string;
    };
}

/** A Start named another project than the caller's own, or none. 'own' is the caller's. */
@friendlyName("ProjectNotItsOwn")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "refused")
model ProjectNotItsOwn {
    @statusCode _: 403;
    error: "ProjectNotItsOwn";
    parameters: {
        project: string;
        own: string;
    };
}

/** A Start, CanStart or ReviewOpen named a pull request at a host that is no forge instance this machine knows. */
@friendlyName("UnknownForge")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unknown")
model UnknownForge {
    @statusCode _: 404;
    error: "UnknownForge";
    parameters: {
        host: string;
    };
}

/** A Start or CanStart named ownPullRequest, and no pull request comes from the task's branch. */
@friendlyName("NoPullRequest")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unknown")
model NoPullRequest {
    @statusCode _: 404;
    error: "NoPullRequest";
    parameters: {
        branch: string;
    };
}

/** A Start or CanStart named a gate push that is not this task's own; 'head' is the push's head. */
@friendlyName("NotTheTasksPush")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "refused")
model NotTheTasksPush {
    @statusCode _: 403;
    error: "NotTheTasksPush";
    parameters: {
        head: string;
    };
}

/**
 * Why a signature could not be judged.
 *
 * One of `listingUnreadable`, `verifierFailed`.
 */
@friendlyName("CheckImpossibleReason")
@extension("x-porelo-common", true)
@extension("x-porelo-words", #["listingUnreadable", "verifierFailed"])
scalar CheckImpossibleReason extends string;

/**
 * VerifySignature could not judge, so nothing is known of the signature: never read as a refusal of it, nor as an
 * answer. listingUnreadable: the organization's listing, the project's file or the task's record cannot be read or is not
 * on this machine; 'detail' names which. verifierFailed: ssh-keygen did not run or did
 * not answer in time.
 */
@friendlyName("CheckImpossible")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unavailable")
model CheckImpossible {
    @statusCode _: 503;
    error: "CheckImpossible";
    parameters: {
        reason: CheckImpossibleReason;
        detail: string;
    };
}

/**
 * Why a place could not be read.
 *
 * One of `NoSuchPush`, `NotInProject`, `MovedSinceReview`, `MissingForgeToken`, `ForgeAdapterMissing`,
 * `Unreachable`, `HeadNotFetched`.
 */
@friendlyName("PlaceUnreadableReason")
@extension("x-porelo-common", true)
@extension("x-porelo-words", #[
    "NoSuchPush", "NotInProject", "MovedSinceReview", "MissingForgeToken", "ForgeAdapterMissing", "Unreachable",
    "HeadNotFetched",
])
scalar PlaceUnreadableReason extends string;

/** A Start or CanStart named a place that could not be read; nothing was made. 'detail' is for a person. */
@friendlyName("PlaceUnreadable")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unavailable")
model PlaceUnreadable {
    @statusCode _: 503;
    error: "PlaceUnreadable";
    parameters: {
        reason: PlaceUnreadableReason;
        detail: string;
    };
}

/** The vault cannot be read. Unlock it before starting again; nothing was made. */
@friendlyName("VaultLocked")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unavailable")
model VaultLocked {
    @statusCode _: 503;
    error: "VaultLocked";
    parameters: {};
}

/**
 * The named log is not a file in that task's state directory.
 * A log or a session recording that is not there, is not the one a client's of names, or ends before
 * the position a client holds, as after a new run: the client starts again from Tail or Screen.
 */
@friendlyName("NoSuchLog")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unknown")
model NoSuchLog {
    @statusCode _: 404;
    error: "NoSuchLog";
    parameters: {
        task: string;
        log: string;
    };
}

/** A pull request address the forge does not know; nothing was made. */
@friendlyName("NoSuchPullRequest")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unknown")
model NoSuchPullRequest {
    @statusCode _: 404;
    error: "NoSuchPullRequest";
    parameters: {
        url: string;
    };
}

/** The acting person, or the task on its own socket, may not do this; 'message' says why. */
@friendlyName("NotAllowed")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "refused")
model NotAllowed {
    @statusCode _: 403;
    error: "NotAllowed";
    parameters: {
        message: string;
    };
}

/**
 * This machine lists no project of that name.
 *
 * An error rather than an empty answer, for the same reason NoSuchTask is one: a caller that asked
 * about something that is not there has a wrong argument, and reporting it as "nothing to do" lets
 * that wrong argument arrive as a legitimate result.
 */
@friendlyName("NoSuchProject")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unknown")
model NoSuchProject {
    @statusCode _: 404;
    error: "NoSuchProject";
    parameters: {
        project: string;
    };
}

/**
 * A first start's yes cannot be taken. reason is NOT_A_CHECKOUT, MOVED_ON (the text is no longer what the hash named),
 * NOTHING_ASKED or NOT_WRITTEN; detail says it in words.
 */
@friendlyName("FirstStartRefused")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "refused")
model FirstStartRefused {
    @statusCode _: 403;
    error: "FirstStartRefused";
    parameters: {
        reason: string;
        detail: string;
    };
}

/**
 * Show's file is not a picture Porelo keeps; kind is what its bytes were read as ("svg" for an SVG
 * Porelo refuses to clean, "html", "unknown", ...). Nothing was kept.
 */
@friendlyName("NotAPicture")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "invalid")
model NotAPicture {
    @statusCode _: 422;
    error: "NotAPicture";
    parameters: {
        kind: string;
    };
}

/**
 * Show's file, or an SVG as cleaned, has more bytes than the project's limits.shown_bytes. Nothing was
 * kept.
 */
@friendlyName("PictureTooLarge")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "invalid")
model PictureTooLarge {
    @statusCode _: 422;
    error: "PictureTooLarge";
    parameters: {
        limit: int64;
    };
}

/** The installed adapters could not be listed: detail names the directory. */
@friendlyName("EcosystemsNotListed")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "failed")
model EcosystemsNotListed {
    @statusCode _: 500;
    error: "EcosystemsNotListed";
    parameters: {
        detail: string;
    };
}

/**
 * The kind of workspace a task has.
 *
 * One of `own`, `foreign`, `readOnly`, `allRepositories`, `none`.
 */
@friendlyName("TaskWorkspace")
@extension("x-porelo-common", true)
@extension("x-porelo-words", #["own", "foreign", "readOnly", "allRepositories", "none"])
scalar TaskWorkspace extends string;

/**
 * What became of a task after a restart of the host.
 *
 * One of `HELD`, `WAITING`, `BACK`, `NOT_BACK`, `PERSON`.
 */
@friendlyName("TaskAfterRestart")
@extension("x-porelo-common", true)
@extension("x-porelo-words", #["HELD", "WAITING", "BACK", "NOT_BACK", "PERSON"])
scalar TaskAfterRestart extends string;

/**
 * Whether a task's work counts as built.
 *
 * One of `pending`, `success`, `failure`.
 */
@friendlyName("TaskBuilt")
@extension("x-porelo-common", true)
@extension("x-porelo-words", #["pending", "success", "failure"])
scalar TaskBuilt extends string;

/** What the HTTP library answers for every contract. */
alias LibraryErrors = InvalidParameter | MethodNotFound | StreamRequired;

/** What every call of the daemon may answer instead. */
alias CommonErrors =
    | LibraryErrors
    | NoConversation
    | NoSuchDestination
    | ProjectRequired
    | Failed
    | FileNameRefused
    | UnknownHostKey
    | UpstreamUnreadable
    | NoSuchTask
    | NotItsOwn
    | ProjectNotItsOwn
    | UnknownForge
    | NoPullRequest
    | NotTheTasksPush
    | CheckImpossible
    | PlaceUnreadable
    | VaultLocked
    | NoSuchLog
    | NoSuchPullRequest
    | NotAllowed
    | NoSuchProject
    | FirstStartRefused
    | NotAPicture
    | PictureTooLarge
    | EcosystemsNotListed;
