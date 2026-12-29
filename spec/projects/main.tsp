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

/** The projects of this machine and their repositories. */
@service(#{ title: "Projects" })
@info(#{ version: "2.1" })
@extension("x-porelo-contract", #{
    service: "projects",
    contract: "Projects",
    functions: #[
        #{ name: "Projects", mandatory: true, since: 0 },
    ],
})
namespace Porelo.Projects;

/** What every call of this contract may answer instead. */
alias Errors =
    | CommonErrors
    | DefaultRepositoryInUse
    | NoSuchDefaultRepository
    | NotProposable
    | DeployKeyRefused
    | NoSuchCheckout
    | NoSuchSubtree
    | NotThatSource
    | CheckoutNotClean
    | ForgeReadingGone;

/** The request of HostKeys. */
model HostKeysRequest {
    /**
     * The host on its port, as a person types it: 'forge.example.org', and off port 22
     * 'forge.example.org:7999' or '[2001:db8::1]:7999' - ssh remembers a host on another port
     * as another host. A port of 22 written out is the same as none. Answered in that form.
     */
    host: string;
}

/** The answer of HostKeys. */
model HostKeysAnswer {
    host: string;
    /** Whether this machine already remembers a key for it. */
    known: boolean;
    keys: HostKey[];
}

/**
 * What a host offers, so a person can compare it with what they were told.
 *
 * Shown, never recorded: recording is TrustHostKey, which takes the fingerprint back. Accepting a
 * host key on first use would be easier and is exactly what an interception looks like, so this
 * machine refuses to decide it - attended or not, because a timer that learns a host at three in
 * the morning has answered the question this refuses to answer.
 */
@post
@route("/Projects/HostKeys")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false scans any host and port from the host's own network")
op HostKeys(@body request: HostKeysRequest): HostKeysAnswer | Errors;

/** The request of TrustHostKey. */
model TrustHostKeyRequest {
    /** As HostKeys takes it: with its port off port 22. */
    host: string;
    /** SHA256:..., exactly as HostKeys gave it. */
    fingerprint: string;
}

/** The answer of TrustHostKey. */
model TrustHostKeyAnswer {
    recorded: boolean;
    type: string;
    fingerprint: string;
    detail: string;
}

/**
 * Records ONE key for a host: the one a person confirmed.
 *
 * The fingerprint comes from them, not from here. The host is asked again and the key is recorded
 * only if it still offers that one - which is what stops a key that arrived between being shown
 * and being confirmed from being the one written down.
 */
@post
@route("/Projects/TrustHostKey")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false the person's own judgement")
op TrustHostKey(@body request: TrustHostKeyRequest): TrustHostKeyAnswer | Errors;

/** One thing a project deletion removes. */
model Removal {
    /** MIRROR, IMAGE, BUILD, REGISTRY, UPSTREAM_RECORD or TASK. */
    kind: string;
    /** The thing itself - a path, an image name, a container name - as a person would recognise it. */
    what: string;
}

/** The request of TakeProject. */
model TakeProjectRequest {
    project: string;
}

/** The answer of TakeProject. */
model TakeProjectAnswer {
    file: string;
    reason: string;
    words: string;
}

/**
 * Brings the file of a project Project.carried names, as a start would. For a person's act, never
 * for a list: it fetches once, and on a host replaces the person's forge token.
 *
 * A refusal is an answer: file is "", reason is the contract's word, and words say it to a person.
 * On success reason and words are "". A name this machine does not carry for this person is
 * reason "not-carried" and writes nothing.
 */
@post
@route("/Projects/TakeProject")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false the person's own decision about a start or a project")
op TakeProject(@body request: TakeProjectRequest): TakeProjectAnswer | Errors;

/** The request of WatchProjects. */
model WatchProjectsRequest {}

/** The answer of WatchProjects. */
model WatchProjectsAnswer {
    projects: Project[];
}

/** The events of WatchProjects. */
@events
union WatchProjectsEvents {
    more: WatchProjectsAnswer,
    last: WatchProjectsAnswer,
}

/**
 * The same answer, again whenever it changes.
 *
 * Called without asking for a stream this answers once, exactly as Projects does, so a client that cannot
 * stream is not locked out of the data.
 *
 * Asked for a stream it sends the whole list on every change and nothing in between. Unlike
 * Watch there is no age to exclude: every field here is a count, a state or a recorded
 * moment, and "behindMeasured" moving IS a change - the age an interface draws beside the
 * number resets with it.
 *
 * Slower than Watch on purpose. A scan runs the container runtime and reads the gate's refs
 * for every project, and what it answers changes on human timescales: a project created, a
 * push arriving at the gate, an environment prepared. The one place where latency costs
 * something real is Prompts, where a question expires; work waiting at the gate has no
 * deadline.
 */
@post
@route("/Projects/WatchProjects")
@extension("x-porelo-function", "Projects")
@extension("x-porelo-stream", "asked")
@extension("x-mcp", true)
op WatchProjects(@body request: WatchProjectsRequest): WatchProjectsAnswer | SSEStream<WatchProjectsEvents> | Errors;

/** The request of SyncUpstream. */
model SyncUpstreamRequest {
    /** Project NAME, as Projects.name gives it. */
    project: string;
    /**
     * Which of the project's repositories to measure. Default: the project's own.
     *
     * Each has its own mirror and its own upstream, so a project's distance was never one number
     * once it had a second repository. Measuring one and showing it against all of them would be a
     * number that is right about one repository.
     */
    repository?: string;
}

/** The answer of SyncUpstream. */
model SyncUpstreamAnswer {
    /**
     * MEASURED, NO_SUCH_PROJECT, NO_MIRROR, UNREADABLE or FAILED.
     *
     * NO_SUCH_PROJECT also answers a repository the project does not have; 'detail' says which.
     *
     * NO_MIRROR is ordinary: a project that has never used the gate has nothing to measure against.
     */
    outcome: string;
    /**
     * Commits the upstream has that this repository's mirror does not. MEANINGLESS unless
     * 'measured'.
     */
    behind: int64;
    /**
     * Whether the number above means anything. False for a repository with no upstream, and for one
     * this machine could not reach.
     */
    measured: boolean;
    /** What the measurement itself reported: MEASURED, NEVER_CHECKED, NO_UPSTREAM, OFFLINE or FAILED. */
    reason: string;
    detail: string;
}

/**
 * Measures one repository's distance from its upstream, now.
 *
 * Its own operation on purpose. The distance is otherwise measured on a timer and read from a
 * record, because measuring reaches the network - and a listing that fetched would make the queue
 * cost what a listing must not. So this cannot be a flag on a read; it is something somebody asked
 * for.
 *
 * It goes through the same measurement the timer uses and writes the same record, so a triggered
 * fetch and a timed one cannot disagree about how far behind a project is, and Projects shows
 * whichever ran last without being told.
 */
@post
@route("/Projects/SyncUpstream")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false reaches the network or the person's forge with the person's credentials")
op SyncUpstream(@body request: SyncUpstreamRequest): SyncUpstreamAnswer | Errors;

/** The request of Backups. */
model BackupsRequest {
    /** Project NAME, as Projects.name gives it. */
    project: string;
    /**
     * Which of the project's repositories the backups are of. Default: the project's own.
     *
     * A bundle belongs to ONE repository's mirror. Asking without this and restoring what comes back
     * into a different repository would write one history over another's.
     */
    repository?: string;
}

/** The answer of Backups. */
model BackupsAnswer {
    backups: Backup[];
}

/**
 * What backups have been taken of a project's mirror.
 *
 * A bundle is written wherever an operator names it, so nothing could work this out afterwards -
 * this is read from a record written when each one was taken. An interface cannot offer to restore
 * from a list it cannot read, which is what this is for.
 *
 * Newest first. Empty is an ordinary answer: a project nobody has backed up, or one backed up by a
 * Porelo older than the record.
 */
@post
@route("/Projects/Backups")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false the machine's backups of every project's mirror are the person's")
op Backups(@body request: BackupsRequest): BackupsAnswer | Errors;

/** One backup of a repository's mirror. */
model Backup {
    /** When it was written, ISO-8601. */
    taken: string;
    /** Absolute path on the daemon's machine. */
    bundle: string;
    /** How many pushes were waiting for review when it was taken. What a restore would bring back. */
    refs: int64;
    /**
     * Whether that file is still there. A record is not the bundle: the file can be moved, deleted
     * or replaced afterwards and nothing here would know, so an absent one is shown rather than
     * quietly dropped - somebody moved it, and that is worth seeing.
     */
    present: boolean;
    /**
     * Its size now, or 0 when it is gone. Not what it was when taken: this is read from disk, and
     * claiming a size for a file that is not there would be inventing one.
     */
    bytes: int64;
}

/** The request of RestoreBackup. */
model RestoreBackupRequest {
    /** Project NAME, as Projects.name gives it. */
    project: string;
    /**
     * Which of the project's repositories to restore INTO. Default: the project's own.
     *
     * This writes over a mirror, and the pushes it destroys exist only there - so a bundle taken of
     * one repository restored into another destroys the only copy of work that was never its. Pass
     * the repository the bundle came from, as Backups was asked for it.
     */
    repository?: string;
    /** Absolute path of the bundle, as Backups reports it. */
    bundle: string;
    /** Says what would happen and changes nothing. */
    dryRun?: boolean;
    /** Proceeds although unreviewed work would be destroyed. */
    force?: boolean;
}

/** The answer of RestoreBackup. */
model RestoreBackupAnswer {
    /** RESTORED, PREVIEWED, HOLDS_WORK, NO_SUCH_PROJECT, NO_SUCH_BACKUP or FAILED. */
    outcome: string;
    /** The mirror that would be written, or was. */
    mirror: string;
    /**
     * Refs nobody reviewed. Non-empty with HOLDS_WORK, and also under force - it is what force
     * destroys, so it is worth showing afterwards as well as before.
     */
    unreviewed: string[];
    detail: string;
}

/**
 * Restores a project's mirror from a bundle.
 *
 * Refuses when the mirror holds pushes nobody has reviewed, and names them. Those exist ONLY in the
 * mirror - not on the upstream, not in a workspace, not in the bundle being restored - so
 * overwriting one destroys the only copy. Same outcome name as DeleteProject and Stop, for the same
 * situation.
 */
@post
@route("/Projects/RestoreBackup")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false removes what cannot be had back")
op RestoreBackup(@body request: RestoreBackupRequest): RestoreBackupAnswer | Errors;

/** The request of DeleteBackup. */
model DeleteBackupRequest {
    /** Project NAME, as Projects.name gives it. */
    project: string;
    /** Absolute path, exactly as Backups reported it. */
    bundle: string;
    /** Reports what would go, having removed nothing. */
    dryRun?: boolean;
}

/** The answer of DeleteBackup. */
model DeleteBackupAnswer {
    /** DELETED, PREVIEWED, NO_SUCH_BACKUP or FAILED. */
    outcome: string;
    /**
     * Whether the file itself was there to remove. False with DELETED means the record was cleared
     * for a bundle somebody had already moved - which is a tidy-up, not a loss.
     */
    fileRemoved: boolean;
    /** How many pushes it held, from the record. What a person is giving up. */
    refs: int64;
    detail: string;
}

/**
 * Removes one backup: the bundle file and the record of it.
 *
 * The bundle may be somebody's only copy of work that never reached the gate, so this takes the
 * path rather than an index - a list that shifted between reading it and acting on it would
 * otherwise delete a different backup than the one somebody chose.
 */
@post
@route("/Projects/DeleteBackup")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false removes what cannot be had back")
op DeleteBackup(@body request: DeleteBackupRequest): DeleteBackupAnswer | Errors;

/** The request of DefaultRepositories. */
model DefaultRepositoriesRequest {}

/** The answer of DefaultRepositories. */
model DefaultRepositoriesAnswer {
    repositories: DefaultRepository[];
}

/**
 * The repositories of the project 'default': where every task runs whose start names no other project, also one in a
 * checkout whose origin a project names. Every machine has 'default', its settings are Porelo's
 * ('guarded' unless a start chooses online, nothing reachable beyond the agent's provider, blocked connections refused, no
 * conversation), and it is never removed. A task is started in it with Start(project: "default",
 * repository: <name>) like any other. Removing it, giving its
 * tasks egress or a credential, and choosing another upstream are refused, naming a project
 * repository as the way.
 */
@post
@route("/Projects/DefaultRepositories")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false which repositories every project claims is the person's to read")
op DefaultRepositories(@body request: DefaultRepositoriesRequest): DefaultRepositoriesAnswer | Errors;

/** The request of AddToDefault: exactly one of upstream and checkout; both or neither is InvalidParameter. */
model AddToDefaultRequest {
    /** An address its history comes from and its approved work goes to: ssh or https, or a path on this machine. */
    upstream?: string;
    /** What to call it. Default: after its address. */
    name?: string;
    /**
     * A checkout on this machine to enter: an absolute path in it. The entry is the one a start in that checkout makes on
     * the command line: source is CHECKOUT, upstream and checkout are the checkout's top folder, and remote is its origin
     * without a credential, "" when it has none. What KeepSubtreeSource kept for its subtrees, or Porelo made it with, is
     * then kept for the repository in 'default' too, so a start there does not ask for it again - also for an entry
     * already there. A directory the entry has an address for stays as it is, and an address only suggested is never
     * taken over. Refused, with nothing added or kept, as NoSuchCheckout when the path is in no checkout, and as
     * InvalidParameter naming checkout when the checkout holds no commit yet. A call made before CanStart lets its answer
     * count what is taken over.
     */
    checkout?: string;
}

/** The answer of AddToDefault. */
model AddToDefaultAnswer {
    /** The entry, new or already there; never looked for by the address that was sent. */
    repository: DefaultRepository;
}

/**
 * Adds a repository to 'default': by its address, named by hand or picked from a forge's list, or by a checkout on this
 * machine. The same address or the same checkout again answers the entry already there. Refused with Failed for a name that is taken
 * or is not a repository name, and with a checkout when the record of kept addresses cannot be read,
 * with nothing added, or not written: the repository is then added, and the same call again takes over.
 */
@post
@route("/Projects/AddToDefault")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false the project's configuration is the person's")
op AddToDefault(@body request: AddToDefaultRequest): AddToDefaultAnswer | Errors;

/** The request of RemoveFromDefault. */
model RemoveFromDefaultRequest {
    /** The repository's name in 'default'. */
    name: string;
}

/** The answer of RemoveFromDefault. */
model RemoveFromDefaultAnswer {
    removed: boolean;
    keys: MachineDeployKey[];
}

/**
 * Takes a repository out of 'default'. Its mirror, and anything waiting in it, stays. 'removed' is
 * false when 'default' has no repository of that name. This machine's deploy key for it is forgotten
 * and answered in 'keys', as RemoveProject answers them, so it is removed at the forge too. The addresses kept for its
 * subtrees are forgotten, those AddToDefault took over included; what is kept for the checkout they came from stays,
 * unless that checkout is the repository's upstream itself.
 */
@post
@route("/Projects/RemoveFromDefault")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false the project's configuration is the person's")
op RemoveFromDefault(@body request: RemoveFromDefaultRequest): RemoveFromDefaultAnswer | Errors;

/** The request of NamedDefaultRepositories. */
model NamedDefaultRepositoriesRequest {}

/** The answer of NamedDefaultRepositories. */
model NamedDefaultRepositoriesAnswer {
    repositories: NamedDefaultRepository[];
}

/**
 * The repositories of 'default' that a project of the organization names: the project that names
 * the checkout's origin (or the address) and its key for the repository there. For a person to know: a start in such a
 * checkout stays in 'default', and only one that names the project goes into it. Empty when the organization names
 * none of them.
 */
@post
@route("/Projects/NamedDefaultRepositories")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false which repositories every project claims is the person's to read")
op NamedDefaultRepositories(@body request: NamedDefaultRepositoriesRequest): NamedDefaultRepositoriesAnswer | Errors;

/** The request of LeaveDefault. */
model LeaveDefaultRequest {
    /** The repository's name in 'default', as NamedDefaultRepositories gives it. */
    name: string;
}

/** The answer of LeaveDefault. */
model LeaveDefaultAnswer {
    removed: DefaultRepository;
    keys: MachineDeployKey[];
}

/**
 * Takes a repository out of 'default' on the person's word, through the same removal
 * RemoveFromDefault and 'porelo project default remove' make: its mirror, and anything waiting in
 * it, stays, and this machine's deploy key for it is forgotten and answered in 'keys'. Refused with
 * DefaultRepositoryInUse while a task of 'default' works on it, and with NoSuchDefaultRepository for
 * a name 'default' does not have; either way nothing is removed.
 */
@post
@route("/Projects/LeaveDefault")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false the project's configuration is the person's")
op LeaveDefault(@body request: LeaveDefaultRequest): LeaveDefaultAnswer | Errors;

/** A repository of 'default' that a project of the organization names. */
model NamedDefaultRepository {
    /** Its name in 'default', what LeaveDefault takes. */
    name: string;
    /** Where its history comes from and its approved work goes in 'default'. */
    upstream: string;
    /** The organization's project that names it. */
    project: string;
    /** The repository's key in that project, what Start's 'repository' takes there. */
    projectRepository: string;
    /** The command that takes it out of 'default' at a terminal. */
    removal: string;
}

/**
 * Tasks of 'default' still work on the repository, by container name; it stays in 'default' until
 * they are removed.
 */
@error
@extension("x-porelo-kind", "conflict")
model DefaultRepositoryInUse {
    @statusCode _: 409;
    error: "DefaultRepositoryInUse";
    parameters: {
        name: string;
        tasks: string[];
    };
}

/** 'default' has no repository of that name; nothing was removed. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchDefaultRepository {
    @statusCode _: 404;
    error: "NoSuchDefaultRepository";
    parameters: {
        name: string;
    };
}

/** One repository of 'default'. */
model DefaultRepository {
    /** What Start's 'repository' takes. */
    name: string;
    /** Where its approved work goes. */
    upstream: string;
    /**
     * The checkout on this machine it was added from, whose own files give its settings; "" when it was added by address.
     */
    checkout: string;
    /**
     * Where its history comes from and its approved work goes, one place both ways: CHECKOUT (the checkout it was
     * started in, whose remote the person pulls and pushes themselves; upstream is then that checkout's path) or REMOTE
     * (an address). The entry an online task from a checkout works on is REMOTE too: upstream is then the central
     * address, and checkout still names the checkout whose own files give its settings.
     */
    source: string;
    /** The checkout's origin when it was added from one, shown only and never reached; else the address. */
    remote: string;
    /**
     * The placed project that names the same repository, or "". It changes nothing here: a task goes into that project
     * only when its start names it.
     */
    claimedBy: string;
    /**
     * Whether a proposal is still to be offered for it: UNASKED (never answered), ASKED (TakeProposal
     * took the person's answer, whichever it was) or CONFIGURED (a porelo.yml or .porelo.yml in its
     * checkout, or a project of the organization naming it). CONFIGURED is worked out from what is
     * there each time it is asked, never recorded, so no client derives whether to ask. An older
     * daemon sends no such field.
     */
    proposal: string;
}

/** The request of ProposeProject. */
model ProposeProjectRequest {
    /** The project: "default" alone. */
    project: string;
    /** The repository's name in 'default', as DefaultRepositories gives it. */
    repository: string;
}

/** The answer of ProposeProject. */
model ProposeProjectAnswer {
    /** One adapter's answer, in every reply but the last. */
    adapter?: ProposalAdapter;
    /** The merged proposal, in the last reply alone. */
    proposal?: Proposal;
}

/** The events of ProposeProject. */
@events
union ProposeProjectEvents {
    more: ProposeProjectAnswer,
    last: ProposeProjectAnswer,
}

/**
 * Asks every installed ecosystem adapter what it recognizes in a repository of 'default' and merges
 * the answers into a project.yml draft, as 'porelo project init' does: one implementation, two
 * renderings. Streamed: one reply per adapter as it answers, carrying 'adapter', then a last reply
 * carrying 'proposal'; asked for no stream it is refused with StreamRequired. Nothing is written
 * and nothing is recorded - TakeProposal records the person's answer. Only a repository of 'default'
 * added from a checkout on this machine is read, as the person sees it; any other is refused with
 * NotProposable and stays UNASKED. A credential is named by its id alone: no reply carries a value.
 * An older daemon answers MethodNotFound, which a client reads as "this machine cannot propose".
 */
@post
@route("/Projects/ProposeProject")
@extension("x-porelo-function", "Projects")
@extension("x-porelo-stream", "only")
@extension("x-mcp", "false the project's configuration is the person's")
op ProposeProject(
    @body request: ProposeProjectRequest,
): ProposeProjectAnswer | SSEStream<ProposeProjectEvents> | Errors;

/** One ecosystem adapter's answer to ProposeProject. */
model ProposalAdapter {
    /** Its name, as Ecosystems lists it. */
    name: string;
    /**
     * recognized; refused (it could not be started or asked); or its own refusal as its contract
     * names it, NotRecognized or Unreadable.
     */
    state: string;
    /** Why, for any state but recognized; else "". */
    why: string;
}

/** What the adapters' answers make together. */
model Proposal {
    /** The repository's name in the draft. */
    repository: string;
    /**
     * Where a task of the drafted project takes it from, or absent when the checkout names no address
     * that can be kept.
     */
    upstream?: string;
    /**
     * The project.yml draft, as it would be written: read back through the project file's reader
     * before it is answered.
     */
    draft: string;
    /** Every value an adapter found, but a credential. */
    values: ProposedValue[];
    /**
     * Keys two adapters gave different values for; left out of the draft. Never a value of the part VIEW: there `true`
     * wins and stands in the draft.
     */
    disagreements: Disagreement[];
    /** What an adapter read and could place nowhere. */
    unplaced: ProposalUnplaced[];
    /** Values found but left out of the draft: unknown, or running into another. */
    notPlaced: ProposedValue[];
    /** Why a value was refused from the draft, one sentence each. */
    refused: string[];
    /** What an adapter could not look up, where what it read stands; one sentence each. */
    notes: string[];
}

/** One value an adapter found. */
model ProposedValue {
    /** TOOLS, RULES or VIEW. */
    part: string;
    key: string;
    /** "" when unknown. */
    value: string;
    /** Where it was read, relative to the checkout or the person's home; "" for the machine's own. */
    file: string;
    /** Its line there, 0 when the file says it as a whole. */
    line: int64;
    /** YOURS (the account porelod runs as), CHECKOUT or MACHINE. */
    origin: string;
    /** The adapter knows the key and could not read its value. */
    `unknown`: boolean;
    /** What the adapter says of it, or "". */
    note: string;
    /** The adapter that found it. */
    adapter: string;
}

/** A key two adapters gave different values for. */
model Disagreement {
    key: string;
    /** Every value given for it, with its adapter. */
    values: ProposedValue[];
}

/** What an adapter read and could place nowhere. */
model ProposalUnplaced {
    file: string;
    line: int64;
    note: string;
    adapter: string;
}

/** The request of TakeProposal. */
model TakeProposalRequest {
    /** The project: "default" alone. */
    project: string;
    /** The repository's name in 'default'. */
    repository: string;
    /** TOOLS, TOOLS_AND_DRAFT or NONE. */
    choice: string;
}

/** The answer of TakeProposal. */
model TakeProposalAnswer {
    /** The repository as it is now. */
    repository: DefaultRepository;
    /** The project.yml draft, under TOOLS_AND_DRAFT alone. */
    draft?: string;
}

/**
 * Records the person's answer to a proposal for a repository of 'default': ASKED, whichever the
 * choice, so no interface asks again. TOOLS and TOOLS_AND_DRAFT ask the adapters again and write the
 * tools they found as the checkout's .porelo.yml, with a line in its .git/info/exclude so no tracked
 * file changes, or for a repository added by address, read from its mirror's export, under
 * $XDG_CONFIG_HOME/porelo/projects/default/<repository>/; nothing is written when they found none,
 * and a .porelo.yml that is there is never written over (NotProposable, reason configured).
 * TOOLS_AND_DRAFT also answers the project.yml draft, which the person files themselves. Nothing is
 * recorded when any of it fails. Refused as ProposeProject is, and the repository then stays UNASKED.
 */
@post
@route("/Projects/TakeProposal")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false the person's own decision about a start or a project")
op TakeProposal(@body request: TakeProposalRequest): TakeProposalAnswer | Errors;

/**
 * ProposeProject or TakeProposal cannot read this repository: 'reason' is no-checkout (a repository
 * whose checkout is gone, or one added by address whose mirror holds no default branch yet - a
 * mirror's default branch is read in its place), not-default (a project other than 'default') or,
 * from TakeProposal alone, configured (a .porelo.yml is where the tools would be written). Nothing
 * was written or recorded.
 */
@error
@extension("x-porelo-kind", "conflict")
model NotProposable {
    @statusCode _: 409;
    error: "NotProposable";
    parameters: {
        reason: string;
    };
}

/** The request of Prune. */
model PruneRequest {
    /** Remove what is found. Without it nothing is removed. */
    apply?: boolean;
    /** Remove what holds work nobody has looked at too. */
    includingWork?: boolean;
}

/** The answer of Prune. */
model PruneAnswer {
    applied: boolean;
    removes: PrunedThing[];
    keeps: PrunedThing[];
    /** What could not be looked at, and why: a locked vault, for one. */
    unchecked: string[];
}

/**
 * Shows what nothing on this machine owns any more, and removes it with apply - what 'porelo prune'
 * does. Orphaned means only: a project with no running task and no readable project
 * file, with its mirrors, image, build context and stopped tasks; what is kept for a task whose
 * container is gone; and images, build contexts, records and vault entries named after a project
 * that exists nowhere. A running task and a placed project are never in it.
 *
 * What holds work nobody has looked at - a push nobody reviewed, a stopped task's workspace, a
 * message waiting for a person - is in 'keeps', saying what in 'holds', and stays unless
 * includingWork. Without apply nothing is removed and 'removes' is what would go.
 */
@post
@route("/Projects/Prune")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false removes what cannot be had back")
op Prune(@body request: PruneRequest): PruneAnswer | Errors;

/** One thing Prune found. */
model PrunedThing {
    /** PROJECT, TASK, IMAGE, BUILD, RECORD, VAULT or SOCKET. */
    kind: string;
    /** A project, a container, an image, a path or a vault entry. */
    name: string;
    /** What of it goes, as a person recognises it. */
    what: string[];
    /** What it holds that nobody has looked at, or why it was not removed; "" for what goes. */
    holds: string;
}

/** The request of RemoveProject. */
model RemoveProjectRequest {
    name: string;
    /** Says what would go, and removes nothing. */
    dryRun?: boolean;
    /** Removes it although work is waiting for review. That work is destroyed. */
    force?: boolean;
}

/** The answer of RemoveProject. */
model RemoveProjectAnswer {
    /** DELETED, PREVIEWED, HOLDS_WORK, TASKS_RUNNING or FAILED. */
    outcome: string;
    /** Refs nobody reviewed, with HOLDS_WORK and with force - it is what force destroys. */
    unreviewed: string[];
    /** Tasks that are up, with TASKS_RUNNING. */
    running: string[];
    /**
     * What goes: the mirrors, the task image, the build directory, the registry entry, the recorded
     * distance, the project's file and every task. Filled for a REFUSAL too, so the cost stands
     * beside the reason.
     */
    removes: Removal[];
    /**
     * What is deliberately NOT touched - the real upstream above all. Named so a confirmation never
     * lists the operator's own things among the casualties.
     */
    keeps: string[];
    detail: string;
    /**
     * This machine's deploy keys for the project, which it forgot with it: remove each at the forge by its
     * title and fingerprint - that is what grants access. Empty with a refusal and a preview.
     */
    keys: MachineDeployKey[];
    /** This machine's message key, whose line the project's machine-signers should lose. */
    signer: MachineKey;
}

/**
 * Removes a project of this machine alone: a file a person wrote, and what Porelo built for it.
 *
 * It deletes, so it refuses first: a mirror may hold pushes nobody has reviewed and tasks may still
 * be up. A project of the organization and 'default' are refused with NotAllowed, and a name this
 * machine does not list with NoSuchProject.
 */
@post
@route("/Projects/RemoveProject")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false removes what cannot be had back")
op RemoveProject(@body request: RemoveProjectRequest): RemoveProjectAnswer | Errors;

/** The request of Clear. */
model ClearRequest {
    /** The project, or empty for the whole account. */
    project?: string;
    /** Says what would go, and removes nothing. */
    dryRun?: boolean;
    /** Clears work nobody reviewed and running tasks too. That work is destroyed. */
    force?: boolean;
}

/** The answer of Clear. */
model ClearAnswer {
    /** Each thing, in the order it was handled. */
    items: ClearedItem[];
    /** The deploy keys this machine had at forges, for a person to remove there by title and fingerprint. */
    keys: MachineDeployKey[];
    /**
     * This machine's machine-signers line, for a person to take out of each project that lists it; "" when
     * it has no message key.
     */
    signer: string;
    /** Whether it stopped before removing anything: work nobody reviewed, or a running task. force clears it. */
    refused: boolean;
}

/**
 * Clears a project from this machine, or with no project the whole account, in one step - 'porelo project
 * clear' and 'porelo clear', from the same code.
 *
 * Per project: its tasks with their workspaces and mailboxes (refused originals included), its mirrors and
 * image, its conversation through the transport's 'clear' and what this machine kept for it,
 * and its deploy keys from the vault. The account: every project, the built-in project's tasks, then what
 * each transport keeps for the account. The vault, the person's keys and the packages stay.
 *
 * What only a person's credentials can remove is answered, never attempted: the deploy keys at the forges
 * (keys) and this machine's line in each project's machine-signers (signer). Run twice, the second answer
 * has no items.
 */
@post
@route("/Projects/Clear")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false removes what cannot be had back")
op Clear(@body request: ClearRequest): ClearAnswer | Errors;

/** This machine's message key, as a project's machine-signers names it. */
model MachineKey {
    /** 'porelo\@<host>'. */
    principal: string;
    /** 'ssh-ed25519 AAAA...'. */
    key: string;
    /** The machine-signers line: principal and key. */
    line: string;
    fingerprint: string;
}

/** The request of DeployKey. */
model DeployKeyRequest {
    project: string;
    /** Default: the project's own. */
    repository?: string;
    /** Retained for compatibility; ignored. */
    readOnly?: boolean;
    /** Retained for compatibility; ignored. */
    new?: boolean;
    /** The repository's address, used to name its host when the project is unknown. */
    upstream?: string;
}

/** The answer of DeployKey. */
model DeployKeyAnswer {
    key: MachineDeployKey;
}

/**
 * Retired: always answers DeployKeyRefused. Git uses the person's own ssh key for an ssh address,
 * or a credential declared for the git instance and person at an HTTPS address.
 */
@post
@route("/Projects/DeployKey")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false the project's configuration is the person's")
op DeployKey(@body request: DeployKeyRequest): DeployKeyAnswer | Errors;

/** The request of ProjectFileSchema. */
model ProjectFileSchemaRequest {}

/** The answer of ProjectFileSchema. */
model ProjectFileSchemaAnswer {
    sections: Record<string[]>;
    open: string[];
    keys: ProjectFileKey[];
}

/**
 * The keys a project file may hold in each section, as this machine's Porelo knows them - for an editor
 * built from what the machine would accept. 'sections' maps a section ("" is the top level;
 * 'mail.peers.<peer>' and 'repositories.<repository>' stand for each named one) to its keys; 'open' names
 * what Porelo does not check - the project's own names and each transport's settings. 'keys' describes
 * every key in 'sections', so a form a person new to Porelo can fill is built from Porelo's own words.
 */
@post
@route("/Projects/ProjectFileSchema")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", true)
op ProjectFileSchema(@body request: ProjectFileSchemaRequest): ProjectFileSchemaAnswer | Errors;

/** One key a project file may hold, described. */
model ProjectFileKey {
    /**
     * Where it sits, as in 'sections': "" for the top level, 'mail.peers.<peer>' and
     * 'repositories.<repository>' for each named one.
     */
    section: string;
    name: string;
    /** What it means, in one sentence. */
    describe: string;
    /** string, boolean, integer, list or map. */
    type: string;
    /** The values it takes when they are a fixed set, such as security_class's; empty otherwise. */
    values: string[];
    /** What it is when the file does not say, spelt as the file would; "" for nothing. */
    default: string;
    /** Whether a project file without it is refused. */
    required: boolean;
}

/** The request of CheckProjectFile. */
model CheckProjectFileRequest {
    text: string;
}

/** The answer of CheckProjectFile. */
model CheckProjectFileAnswer {
    refused: string[];
    refusedHere: string[];
    warnings: string[];
}

/**
 * Checks a draft project.yml against this machine, before a person commits it. 'refused' is what Porelo
 * refuses anywhere and blocks the commit; 'refusedHere' is what this machine's follow would refuse (an egress
 * set it does not have); 'warnings' is what only this machine lacks, or a key a later Porelo may know.
 *
 * A section under 'mail.transports' is asked of that transport here, when it is installed and its describe
 * lists 'settings': what it refuses anywhere comes back in 'refused', what it warns of in 'warnings', each
 * beginning 'mail.transports.<scheme>: '. A transport that does not offer the check leaves its section open.
 */
@post
@route("/Projects/CheckProjectFile")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false tells which vault entries, destinations and transports exist, and runs a transport on the text")
op CheckProjectFile(@body request: CheckProjectFileRequest): CheckProjectFileAnswer | Errors;

/** The request of ProviderModels. */
model ProviderModelsRequest {
    /** Project NAME, as Start takes it. */
    project: string;
    /** The repository the task would be for, as Start takes it. Omitted, project.yml alone answers. */
    repository?: string;
}

/** The answer of ProviderModels. */
model ProviderModelsAnswer {
    models: ProviderModel[];
}

/**
 * The model a start on the project would run on for each provider this machine knows, when the start
 * names none: the repository's porelo.yml's for that provider, else project.yml's
 * (providers.<provider>.model), else the agent's own default. So New work shows it before starting.
 * A file that does not read, or names a provider this machine does not know, is Failed, as Start
 * refuses it.
 */
@post
@route("/Projects/ProviderModels")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", true)
op ProviderModels(@body request: ProviderModelsRequest): ProviderModelsAnswer | Errors;

/** One provider's model, as a start that names none settles it. */
model ProviderModel {
    /** The provider, by the name Providers reports. */
    provider: string;
    /** The model's id. "" when nothing names one, and the agent runs on its own default. */
    `model`: string;
    /**
     * What a person is shown for it, as the file that named it gives it. "" when it gives none: a
     * repository's model takes no label from project.yml's.
     */
    label: string;
    /** "repository", "project", or "agent" when nothing names one. */
    from: string;
}

/** The deploy key could not be had: no upstream a key can be for, or the vault is locked. */
@error
@extension("x-porelo-kind", "conflict")
model DeployKeyRefused {
    @statusCode _: 409;
    error: "DeployKeyRefused";
    parameters: {
        message: string;
    };
}

/** The request of Subtrees. */
model SubtreesRequest {
    checkout?: string;
    project?: string;
    repository?: string;
}

/** The answer of Subtrees. */
model SubtreesAnswer {
    subtrees: Subtree[];
    submodules: string[];
    origin: string;
    branch: string;
}

/**
 * The subtrees of a checkout, from the git-subtree lines of its history, by directory, each with its address, its
 * branch and whether it was squashed. Exactly one of checkout, a path on this machine, and project with repository is
 * given, else InvalidParameter. Asks each address kept or made whether its branch moved, never one only suggested, whose
 * movedWhy says so; writes nothing. submodules names the submodules at the checkout's HEAD, which refuse a start beside a subtree. origin is the checkout's own address
 * without a credential, "" when it has none or when a credential in it cannot be told apart, and branch the one checked out, "" when none is.
 */
@post
@route("/Projects/Subtrees")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false a checkout on the person's disk is the person's to read")
op Subtrees(@body request: SubtreesRequest): SubtreesAnswer | Errors;

/** The request of KeepSubtreeSource. */
model KeepSubtreeSourceRequest {
    checkout?: string;
    project?: string;
    repository?: string;
    directory: string;
    /**
     * Read with the person's credential for its own host; refused as NotThatSource unless it holds the subtree's split
     * commit.
     */
    address: string;
    /** Absent: the address's default branch. */
    branch?: string;
    build?: SourceBuild;
}

/** The answer of KeepSubtreeSource. */
model KeepSubtreeSourceAnswer {
    subtree: Subtree;
}

/**
 * Keeps where one subtree of a checkout comes from, on this machine and never in the repository: its address, its
 * branch and, where the project's builds do not read it, its build source. Replaces what was kept for it. Answers the
 * subtree as Subtrees then reads it.
 */
@post
@route("/Projects/KeepSubtreeSource")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false where work is pushed is the person's choice")
op KeepSubtreeSource(@body request: KeepSubtreeSourceRequest): KeepSubtreeSourceAnswer | Errors;

/** The request of ForgetSubtreeSource. */
model ForgetSubtreeSourceRequest {
    checkout?: string;
    project?: string;
    repository?: string;
    directory: string;
}

/** The answer of ForgetSubtreeSource. */
model ForgetSubtreeSourceAnswer {
    forgotten: boolean;
}

/** Forgets what KeepSubtreeSource kept for one directory; forgotten is false when nothing was. */
@post
@route("/Projects/ForgetSubtreeSource")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false where work is pushed is the person's choice")
op ForgetSubtreeSource(@body request: ForgetSubtreeSourceRequest): ForgetSubtreeSourceAnswer | Errors;

/**
 * What became of pulling one directory.
 *
 * One of `pulling`, `pulled`, `unchanged`, `failed`.
 */
@extension("x-porelo-words", #["pulling", "pulled", "unchanged", "failed"])
scalar PullSubtreesState extends string;

/** The request of PullSubtrees. */
model PullSubtreesRequest {
    checkout?: string;
    project?: string;
    repository?: string;
    directories: string[];
}

/** The answer of PullSubtrees. */
model PullSubtreesAnswer {
    directory?: string;
    state?: PullSubtreesState;
    detail?: string;
    commit?: string;
}

/** The events of PullSubtrees. */
@events
union PullSubtreesEvents {
    more: PullSubtreesAnswer,
    last: PullSubtreesAnswer,
}

/**
 * Brings the named directories up to their sources' branches with git subtree pull --squash, in the checkout on this
 * machine. Each commit's message names the directory and the commit alone, never what the source's own commits say.
 * On a stream one reply for each directory's change of state; without one, the last directory's end alone. A directory
 * that fails leaves the checkout as it was before it, and the rest are still pulled.
 */
@post
@route("/Projects/PullSubtrees")
@extension("x-porelo-function", "Projects")
@extension("x-porelo-stream", "asked")
@extension("x-mcp", "false changes the person's checkout")
op PullSubtrees(@body request: PullSubtreesRequest): PullSubtreesAnswer | SSEStream<PullSubtreesEvents> | Errors;

/** No checkout of this machine is at that path. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchCheckout {
    @statusCode _: 404;
    error: "NoSuchCheckout";
    parameters: {
        checkout: string;
    };
}

/** The checkout has no subtree in that directory. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchSubtree {
    @statusCode _: 404;
    error: "NoSuchSubtree";
    parameters: {
        checkout: string;
        directory: string;
    };
}

/** The address does not hold the subtree's split commit or could not be asked; detail says which. */
@error
@extension("x-porelo-kind", "invalid")
model NotThatSource {
    @statusCode _: 422;
    error: "NotThatSource";
    parameters: {
        address: string;
        detail: string;
    };
}

/** PullSubtrees changes nothing while the checkout holds work that is not committed; files names it. */
@error
@extension("x-porelo-kind", "conflict")
model CheckoutNotClean {
    @statusCode _: 409;
    error: "CheckoutNotClean";
    parameters: {
        checkout: string;
        files: string[];
    };
}

/** The request of ForgeRepositories. */
model ForgeRepositoriesRequest {
    /** One instance alone, as AdapterInstance.address spells it. Ignored with reading. */
    instance?: string;
    /** Keeps the repositories whose full name holds it, case ignored. */
    search?: string;
    reading?: string;
}

/** The answer of ForgeRepositories. */
model ForgeRepositoriesAnswer {
    repositories: ForgeRepository[];
    refused: ForgeRefusal[];
    reading: string;
    paged?: ForgePaged;
}

/**
 * Every repository the person's forge credentials on this machine reach, by instance and full name, each instance
 * read through its adapter. An instance that cannot answer is named in refused, and the others still answer.
 *
 * A reading is kept for ten minutes. reading names the whole of it, and given again with another search it is searched
 * without asking a forge; one no longer kept answers ForgeReadingGone, and the caller asks without it. When the rows
 * do not fit one message, repositories holds the first and paged says how ForgeRepositoriesPage gives the rest.
 */
@post
@route("/Projects/ForgeRepositories")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false spends the person's forge identity")
op ForgeRepositories(@body request: ForgeRepositoriesRequest): ForgeRepositoriesAnswer | Errors;

/** The request of ForgeRepositoriesPage. */
model ForgeRepositoriesPageRequest {
    reading: string;
    from: int64;
}

/** The answer of ForgeRepositoriesPage. */
model ForgeRepositoriesPageAnswer {
    repositories: ForgeRepository[];
    next?: int64;
}

/** The rest of a ForgeRepositories answer, page by page, in its order. */
@post
@route("/Projects/ForgeRepositoriesPage")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false spends the person's forge identity")
op ForgeRepositoriesPage(@body request: ForgeRepositoriesPageRequest): ForgeRepositoriesPageAnswer | Errors;

/** One repository a forge credential of the person reaches. */
model ForgeRepository {
    /** As AdapterInstance.address spells it, and the adapter that read it. */
    instance: string;
    adapter: string;
    /** Owner and name, as the forge spells them. */
    fullName: string;
    /** What ChosenSource.address takes; ssh absent where the forge gives none. */
    https: string;
    ssh?: string;
    /**
     * Absent where the forge says the repository is empty. One that is present need not exist: RepositoryBranches
     * answering no branches is what shows an empty repository.
     */
    defaultBranch?: string;
    `private`: boolean;
    /** Whether the credential may push there; absent where the forge did not say. */
    push?: boolean;
}

/** An instance that could not answer, and why. */
model ForgeRefusal {
    instance: string;
    /**
     * no-credential, vault-locked, credential-refused (renew it), not-supported (its adapter lists no repositories),
     * rate-limited, unreachable, forge-answer (it could not be read) or bounds (more than 100 pages, never cut short).
     * Show an unknown one by detail.
     */
    reason: string;
    detail: string;
    /** With no-credential. */
    missing?: MissingCredential;
}

/** How much of an answer there is when its reply holds only the first rows. */
model ForgePaged {
    /** What the Page call takes: these rows, a search already applied. Not the answer's own reading. */
    reading: string;
    total: int64;
    /** Where the next page starts, as the Page call's from. */
    next: int64;
}

/** The reading named is no longer kept: ask anew without it. */
@error
@extension("x-porelo-kind", "unknown")
model ForgeReadingGone {
    @statusCode _: 404;
    error: "ForgeReadingGone";
    parameters: {
        reading: string;
    };
}

/** The request of RepositoryBranches. */
model RepositoryBranchesRequest {
    address?: string;
    project?: string;
    repository?: string;
    search?: string;
    reading?: string;
}

/** The answer of RepositoryBranches. */
model RepositoryBranchesAnswer {
    branches: BranchRow[];
    defaultBranch?: string;
    reading: string;
    paged?: ForgePaged;
}

/**
 * The branches of one repository, as its address answers git, with the person's credential for it and never through a
 * forge's API. Exactly one of address and project with repository is given, else InvalidParameter. search, reading and
 * paged as in ForgeRepositories. An empty repository answers no branches. Refused as UnknownHostKey and
 * UpstreamUnreadable.
 */
@post
@route("/Projects/RepositoryBranches")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false reaches the person's forges")
op RepositoryBranches(@body request: RepositoryBranchesRequest): RepositoryBranchesAnswer | Errors;

/** The request of RepositoryBranchesPage. */
model RepositoryBranchesPageRequest {
    reading: string;
    from: int64;
}

/** The answer of RepositoryBranchesPage. */
model RepositoryBranchesPageAnswer {
    branches: BranchRow[];
    next?: int64;
}

/** The rest of a RepositoryBranches answer, page by page, in its order. */
@post
@route("/Projects/RepositoryBranchesPage")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false reaches the person's forges")
op RepositoryBranchesPage(@body request: RepositoryBranchesPageRequest): RepositoryBranchesPageAnswer | Errors;

/** One branch and the commit it names. */
model BranchRow {
    name: string;
    commit: string;
}

/** The request of AllowSettings. */
model AllowSettingsRequest {
    repository: string;
    hash: string;
    project?: string;
}

/** The answer of AllowSettings. */
model AllowSettingsAnswer {
    outcome: string;
}

/**
 * A person's yes to the settings a SETTINGS_NOT_ALLOWED answer showed, for a repository of 'default',
 * or of the project named, which CanStart was asked about. outcome is ALLOWED, after which CanStart
 * answers READY for them, or CHANGED when porelo.yml moved since the hash was answered: nothing is
 * allowed, and CanStart shows the new list. A name that is no repository of the project is CHANGED
 * too, with nothing to allow.
 */
@post
@route("/Projects/AllowSettings")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false the person's own decision about a start or a project")
op AllowSettings(@body request: AllowSettingsRequest): AllowSettingsAnswer | Errors;

/**
 * A package, a tool or another setting a first start found, and the file it was read from. Where
 * something is set and could not be read without running something, value starts with "unknown: " and
 * says why.
 */
model Finding {
    what: string;
    value: string;
    source: string;
    note: string;
}

/** A kind of project a first start recognized. */
model ProjectKind {
    /** For programs, an open list of words. */
    @extension("x-porelo-words", #["node", "java", "python", "flutter", "dart"])
    key: string;
    /** For a person, without the word project: "Node". */
    name: string;
}

/** One place that asks for a tool, and what it asks. */
model FirstStartAsk {
    /** The version or range the place asks for. */
    value: string;
    /** Where, as in Finding. */
    source: string;
}

/**
 * A tool the project needs in a task. failure alone says whether something is wrong, and version alone which version the
 * task gets; an unknown version is no failure by itself. Without a failure the tool is there as asked, set up or fetched
 * by the project's own wrapper: with a version that one, without one in a version nobody chose and nothing asked for, as
 * the npm inside Node's archive. With a failure and a version it is there, otherwise than asked. With a failure and no
 * version it is not there, or may not be what was asked; the text says which.
 */
model FirstStartTool {
    /** For programs, an open list of words, as the contract Ecosystem's Tool has it. */
    @extension("x-porelo-words", #[
        "node", "npm", "pnpm", "yarn", "nub", "bun", "package-manager", "java", "graalvm", "maven", "shfmt", "gradle",
        "python", "uv", "flutter", "dart",
    ])
    key: string;
    /** For a person: "Node". */
    name: string;
    /** The version a task gets, as a person calls it: "25" for Java, "26.15.1" for Node. Absent when none is known. */
    version?: string;
    /** Why it is not set up, or why what was asked may not be met, for a person to read. Absent when nothing is wrong. */
    failure?: string;
    /** What the project asks of it, one entry for each place that asks; empty when none does. */
    asks: FirstStartAsk[];
}

/** The request of FirstStart. */
model FirstStartRequest {
    checkout: string;
    proxy?: Record<string>;
}

/** The answer of FirstStart. */
model FirstStartAnswer {
    outcome: string;
    found: Finding[];
    hosts: string[];
    marked: string[];
    file: string;
    fileName: string;
    project: string;
    hash: string;
    notes: string[];
    /** The kinds of project recognized, each key once, in the order the adapters are asked; empty when none was. */
    kinds: ProjectKind[];
    /**
     * Every adapter's tools in that order. Those equal in key, version and failure are one entry, with the asks of all.
     */
    tools: FirstStartTool[];
    /**
     * What went wrong and belongs to no tool, for a person to read, for any outcome: an adapter that is not used, failed
     * or could not read, a lookup that failed, a file that could not be read, a value that is not taken.
     */
    failures: string[];
}

/**
 * What a first start in a checkout on this computer is to do, changing no checkout or project. outcome is ASK_NEW
 * (nothing is configured and something was recognized), KNOWN (nothing to ask), NO_PLUGIN or
 * NOTHING_RECOGNIZED. project is always 'default', and what would be written is a new porelo.yml; an existing
 * porelo.yml is KNOWN, with its settings still checked by CanStart. A project.yml in the checkout is not looked at: a
 * checkout that holds that alone is answered as one without a file, and a project counts only when a start names it.
 * found, hosts and marked are for a person to read before a yes, and 'marked' names the hosts only the checkout names,
 * in no curated set, for which a yes is not the default. file is the text that would be written, and hash names exactly
 * that text and its filename. An interface then starts as usual, in 'default'.
 * notes are remarks for a person to read, for any outcome, such as what an adapter read and could place nowhere. What went
 * wrong is never among them: it stands in the failure of the tool it concerns, or else in failures, and in one of them
 * alone. Notes, kinds, tools and failures are not part of what a hash names.
 * Where a file would be made, each adapter first looks up what it read (Resolve), the one time an adapter opens a
 * connection for its answer: the lines it fetched are in found, each 'image line' whole, and in the file and its hash.
 * proxy holds the caller's HTTP_PROXY, HTTPS_PROXY, NO_PROXY and their lower-case forms, as its environment has them; only these names are
 * read, and only an adapter's process gets them. They never appear in an answer, a note or a log. Without proxy, an
 * adapter looks up with none.
 * fileName names the file a yes writes, "porelo.yml", or is "" when none would be written.
 */
@post
@route("/Projects/FirstStart")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false the person's own decision about a start or a project")
op FirstStart(@body request: FirstStartRequest): FirstStartAnswer | Errors;

/** The request of ConfirmFirstStart. */
model ConfirmFirstStartRequest {
    checkout: string;
    hash: string;
    proxy?: Record<string>;
}

/** The answer of ConfirmFirstStart. */
model ConfirmFirstStartAnswer {
    project: string;
}

/**
 * A person's yes to the text a hash names: writes a new porelo.yml into the checkout, adds the checkout to
 * 'default' and allows what its repository settings ask, so the following start asks nothing again.
 * It takes no project.yml. A No has no call, and nothing is kept. The lookup FirstStart made answers the yes; one no longer kept is made
 * anew, through proxy as FirstStart takes it, and a text that changed with it is MOVED_ON.
 */
@post
@route("/Projects/ConfirmFirstStart")
@extension("x-porelo-function", "Projects")
@extension("x-mcp", "false the person's own judgement")
op ConfirmFirstStart(@body request: ConfirmFirstStartRequest): ConfirmFirstStartAnswer | Errors;

/**
 * What became of removing a project.
 *
 * - `DELETED`: Everything Porelo built for it is gone.
 * - `PREVIEWED`: What would go, having removed nothing.
 * - `HOLDS_WORK`: Refused: work reached the gate and nobody reviewed it. The same name Stop uses, for the same
 *   situation, so it can read the same on a screen.
 * - `TASKS_RUNNING`: Refused: tasks are still up.
 * - `NO_SUCH_PROJECT`: Nothing here knows that project.
 * - `FAILED`: Something could not be removed. detail says what.
 */
@extension("x-porelo-words", #["DELETED", "PREVIEWED", "HOLDS_WORK", "TASKS_RUNNING", "NO_SUCH_PROJECT", "FAILED"])
scalar DeleteOutcome extends string;

/** Something wrong with one answer. */
model Problem {
    /** Which answer, named as the call named it. */
    field: string;
    what: string;
    /**
     * Whether it stops the project being created. A non-fatal one is worth showing and not worth
     * blocking on - a base image that is not on the machine yet will simply be pulled.
     */
    fatal: boolean;
}
