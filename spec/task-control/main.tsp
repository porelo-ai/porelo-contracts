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

/**
 * What tasks there are, how one starts, runs and ends, and what this daemon is.
 *
 * The daemon's contracts are the interface between Porelo and anything with a user in front of it. This one stands
 * first among them: every daemon serves it, and `Info` names the others.
 *
 * Everything is reached over one unix socket, owner-only, in Porelo's runtime directory
 * ($XDG_RUNTIME_DIR/porelo/porelod.sock). There is no port and no authentication of its own: the
 * filesystem decides who may connect, and a remote client forwards the socket over SSH rather
 * than reaching a listener.
 *
 * A call is an HTTP/1.1 POST with one JSON object, its answer is one JSON object. A call sent with
 * `Accept: text/event-stream` asks for a stream where the call has one: each answer but the last is the event `more`,
 * the last one the event `last`, and an error after the first event the event `error`. A stream that ends without
 * `last` or `error` is a broken call, never an end.
 *
 * A member marked optional is genuinely absent, not empty. Everything else is always present -
 * a string that has no value arrives as "", because an interface has to render something.
 *
 * Compatibility: NOT IN FORCE YET. Everything below describes what this interface promises once there is a
 * release. There is none: the version is a snapshot, there is no release tag, and the only
 * clients are the daemon and the interface in this same organization, changed together by the
 * people writing them. Until that stops being true, a call here may be renamed, removed or
 * given a different meaning in place, and the interface is adapted in the same breath - rather
 * than raising a major version to carry a mistake nobody ever depended on.
 *
 * What this exemption does NOT license: silently changing a call while a client still reads
 * the old meaning. The rule it replaces is "keep the old shape"; the rule it does not replace is
 * "both sides agree, deliberately, and the change is written down".
 *
 * It ends at the first release, and the decision to release is the decision to freeze this. From
 * then on the interface only grows, exactly as described below, and a shape that turns out wrong
 * costs a new major version instead of an edit.
 *
 * A fleet is not upgraded at once, so a client has to work against a daemon older than
 * itself. Three things make that possible, and a client should use all three.
 *
 * 1. The major version of a contract is the promise. Within it a contract only ever
 *    grows: new calls, new optional request members, new answer members, each raising the minor. Nothing that is
 *    here will be removed, renamed, given a different type, or made to mean something else. A change that
 *    cannot be made that way raises the major. A client reads each contract's version from `Info` and uses a
 *    contract whose major it understands. Version numbers are compared for nothing else.
 *
 * 2. Per feature, not per connection. Calling a call an older daemon does not have answers
 *    MethodNotFound. That is a normal answer, not a fault: an interface
 *    disables that one feature and keeps everything else. The same goes for an optional request member an
 *    older daemon ignores - it will behave as though it were not given, which is what its
 *    default says it does.
 *
 * 3. Unknown values must not be fatal. New answer members will appear in answers a client did
 *    not expect, and new values will appear in lists of words it does not know - Outcome in
 *    particular will gain entries. A client MUST ignore members it does not recognize and MUST
 *    render an unrecognized word rather than failing on it. This is part of the
 *    contract: adding a word to an answer is not treated as a breaking change, so a client that cannot
 *    survive one will break on a routine release.
 *
 * `Info` also reports the daemon's own version, which is a build
 * version and moves independently of the contracts' versions. Show it, log it, and
 * put it in a bug report - but do not gate features on it. What a daemon can do is answered
 * by 1 and 2 above, which stay true no matter how the product is numbered.
 *
 * `GET /openapi` returns this description from the running daemon, with every contract it serves.
 * A client that wants certainty rather than assumption can read the contract off the thing
 * it is talking to.
 */
@service(#{ title: "TaskControl" })
@info(#{ version: "1.18" })
@extension("x-porelo-contract", #{
    service: "task-control",
    contract: "TaskControl",
    functions: #[
        #{ name: "TaskControl", mandatory: true, since: 0 },
        #{ name: "HostDirectory", mandatory: false, since: 16 },
    ],
})
namespace Porelo.TaskControl;

/** What every call of this contract may answer instead. */
alias Errors =
    | CommonErrors
    | StartsHeld
    | SourcesRefused
    | CheckoutRefused
    | EarlierWorkWaits
    | BranchTaken
    | ContainerNameTaken
    | NoResultNamed
    | ChildLimitReached
    | RunTooLong
    | AgentNotAllowed
    | ParameterNotAllowed
    | CallerKeyUsed
    | NoCertifiedKey
    | NotReleased
    | PromptRequired
    | UnattendedOnly
    | RunTooShort
    | MadeWithAnother
    | AlreadyStarting
    | StartRuleBroken
    | NoAgent
    | RightsChanged
    | SignInNeeded
    | NotACheckout
    | ForgeCredentialRefused
    | ForgeRateLimited
    | PageCursorRefused
    | PullRequestEnded
    | ReviewWorking
    | ReviewKeepsClass
    | SeveralReviews
    | AgentNotNamed
    | ViewNotClosed
    | HostDirectoryRefused;

/**
 * What the work in a task is doing, as against what its container is doing.
 *
 * "running" answers the container's question. This answers the one an operator has, and they are
 * not the same: a task blocked on a question nobody saw and a task grinding through a build are
 * both running: true, and that difference is the one that costs an afternoon.
 *
 * - `DONE`: The agent declared completion through its own task socket. Its container is stopped, or its
 *   observed activity is IDLE. No waiting reason is added. A later start clears the declaration.
 * - `DEAD`: Its container is not up. Stopped, finished or dead - all three are gone.
 * - `WAITING`: Waiting for a person to answer something, said by the thing that asked rather than guessed
 *   from how long it has been quiet. waitingFor says what about.
 * - `WORKING`: Producing output; for an attached agent that declares its rest, its screen shows it not at rest.
 * - `IDLE`: Up and quiet, with no recorded question for a person. This does not mean "waiting for a message";
 *   silence cannot say that. inboxWaiting counts what is waiting, for a client to interpret.
 * - `AT_REST`: Up and attached, and its agent's screen shows it at rest at its prompt, by the agent's own
 *   declaration of what rest looks like, on two looks at least 1.5 s apart. Not IDLE, which is
 *   inferred from a quiet log. An agent that declares no rest stays UNKNOWN; a question to a person
 *   on its screen is never read as rest.
 * - `ENDED`: Up, and its agent's run has ended - finished, or stopped by an error its agent read from its own
 *   output. agentEnded says how. Neither working nor idle: nothing will happen any more on its own.
 * - `UNKNOWN`: Up, and nothing on this side can see what it is doing - a task somebody attached a terminal
 *   to writes its work to that terminal. Its own value rather than "idle", because a state that
 *   is silently wrong is worse than one that says it does not know.
 */
@extension("x-porelo-words", #["DONE", "DEAD", "WAITING", "WORKING", "IDLE", "AT_REST", "ENDED", "UNKNOWN"])
scalar Activity extends string;

/**
 * How a person is meant to be involved in a task.
 *
 * - `SHELL`: A terminal in the container, driven by hand.
 * - `AGENT`: The agent's own session, attached, with a person working through it.
 * - `UNATTENDED`: Started with a prompt and left to run. Nobody is expected to be watching.
 */
enum Mode {
    SHELL,
    AGENT,
    UNATTENDED,
}

/**
 * What Start would do to one task, answered before anybody presses it.
 *
 * An interface names its action by this and shows a refusal as unavailable with its reason, rather
 * than letting somebody find out by pressing. Answered per task in List and Watch rather than by a
 * call per row: an interface drawing forty tiles would otherwise ask forty times for something the
 * listing already knew.
 *
 * Distinct from StartOutcome, which answers "can work begin in this PROJECT at all" - agent,
 * provider, credential. This answers "what happens to THIS task". A client MUST render a value it
 * does not know rather than failing on it; this enumeration will gain entries.
 *
 * - `CREATE`: Nothing exists under this name. Start creates the container and starts it.
 * - `RESUME`: It exists and is stopped. Start brings it back with the workspace, the branch and the
 *   uncommitted changes it already has.
 * - `RUNNING`: It is already running: its container is up and its agent's run still goes on, or the run has
 *   ended in a task that is not UNATTENDED and the start gave no prompt. Start refuses rather than
 *   starting a second one; Attach is what somebody wants.
 * - `NEEDS_VAULT`: It would be resumed, but the gate token it has to come back holding is in a vault that is
 *   locked. The per-task face of StartOutcome's VAULT_LOCKED, and for the same reason: the one
 *   thing that helps is unlocking, so an interface offers that instead of reporting a failure.
 * - `SUPERSEDED_NAME`: Its name carries a run id from before one container per task, so nothing maps it to a task and
 *   nothing starts it. Remove is what applies. 'startDetail' names the task it belonged to.
 * - `PREDATES_RESTART`: It was started before this machine restarted. Its sockets were under the runtime directory,
 *   which the system clears on restart, and the container is bound to one of them, so Start
 *   refuses. The workspace is still inside the container: 'startDetail' says how to copy it out
 *   before Remove.
 * - `NOT_READY`: Something not specific to this task is in the way - project file, agent, provider or
 *   credential. 'startDetail' carries the StartOutcome value naming which.
 * - `RERUN`: Its container was up and its agent's run had ended. Start ran the agent again in it, continuing
 *   its session: with the prompt given or, for an UNATTENDED task given none, with Porelo's line to
 *   read its inbox. Only on Start's reply, never as a task's startAction.
 */
@extension("x-porelo-words", #[
    "CREATE", "RESUME", "RUNNING", "NEEDS_VAULT", "SUPERSEDED_NAME", "PREDATES_RESTART", "NOT_READY", "RERUN",
])
scalar StartAction extends string;

/**
 * What an agent's screen says about waiting for a person. See Task.screen.
 *
 * One of `WAITING`, `NOT_WAITING`, `UNDECLARED`, `UNSEEN`.
 */
@extension("x-porelo-words", #["WAITING", "NOT_WAITING", "UNDECLARED", "UNSEEN"])
scalar ScreenState extends string;

/**
 * What ended a task's last run, where Porelo knows it was none of the agent's doing. See Task.endedBy.
 *
 * - `memory_limit`: The task reached its own memory limit, limits.memory in the project.
 * - `person_memory_limit`: The person's work together reached the memory bound the host sets for each person.
 * - `machine_memory`: The machine had no memory left.
 *
 * memory_limit here says what ended the task; the word of the same name in Protection says that a limit is kept.
 */
@extension("x-porelo-words", #["memory_limit", "person_memory_limit", "machine_memory"])
scalar TaskEndedBy extends string;

/**
 * Which helper of a task an entry is about. See HelperEnded.name.
 *
 * - `gate`: Takes the task's pushes; without it nothing can be pushed.
 * - `broker`: Lends the agent its provider's credentials; its relay counts as this helper.
 * - `repository`: Lends the credentials of the package repositories; its relay counts as this helper.
 * - `clearance`: Watches the connections the task's network block stops, and asks a person where it is set to.
 * - `mcp`: Serves the task's MCP tools.
 * - `egress`: Answers the task's name lookups and carries its web connections; without it the task reaches no name.
 */
@extension("x-porelo-words", #["gate", "broker", "repository", "clearance", "mcp", "egress"])
scalar HelperName extends string;

/**
 * Which memory was short when a helper ended. See HelperEnded.endedBy.
 *
 * - `helper_memory_limit`: The helper reached the bound Porelo sets for it.
 * - `person_memory_limit`: The person's work together reached the memory bound the host sets for each person.
 * - `machine_memory`: The machine had no memory left.
 * - `memory`: Memory was the reason and the bound is not known, as when porelod was not running at that moment.
 */
@extension("x-porelo-words", #["helper_memory_limit", "person_memory_limit", "machine_memory", "memory"])
scalar HelperEndedBy extends string;

/** A helper of a task that ended for want of memory. */
model HelperEnded {
    name: HelperName;
    endedBy: HelperEndedBy;
}

/**
 * What runs a task's container. See Task.runtime.
 *
 * - `standard`: The container runtime's own; the task shares the machine's kernel.
 * - `gvisor`: gVisor, which gives the task a kernel of its own.
 */
@extension("x-porelo-words", #["standard", "gvisor"])
scalar TaskRuntime extends string;

/** Work another task of the same project landed in the same repository, for a new task to start on. */
model LandedBase {
    /** The task whose landed work it is, by its name. */
    task: string;
    /** The branch it landed on, as Landed.branch gives it. Needed only when the task landed on several. */
    branch?: string;
    /**
     * The full commit the caller expects there, as Landed.commit gives it. When the landed work is another commit by
     * then, the start is refused with reason "landed_moved" and nothing is made. Absent, it starts on what is there.
     */
    commit?: string;
}

/**
 * One task on this machine, running or not.
 *
 * A task is a container plus the helpers Porelo started beside it. Both halves matter: a
 * container that is up with no helpers has lost its gate or its clearance watcher, and is not
 * the same thing as a healthy task.
 */
model Task {
    /** Container name, which is what every other method takes as its task parameter. */
    name: string;
    /** Project the task belongs to, or "" when nothing recorded it. */
    project: string;
    /**
     * Which of the project's repositories this task works on.
     *
     * "" for a container created before repositories existed. That is a task on the project's own
     * repository - the only one there was - and is to be rendered as such, NOT as "unknown".
     *
     * A task works on exactly one repository, fixed when the task was created. Carry it over when
     * offering to start a stopped task again, and pass it back as Start's 'repository'.
     */
    repository: string;
    /**
     * The commit this task's configuration was verified at, or "" when nothing verified it.
     *
     * A task of an organization's project runs against the file its start judged, and that file moves on.
     * "What was this task actually running under" is asked after something went wrong, so it is kept
     * with the task rather than read back out of the project.
     */
    commit: string;
    /** offline, guarded or online - or "" when nothing recorded it. */
    securityClass: string;
    /**
     * The runtime its container runs under. Absent, nothing recorded it: the runtime is not known, and the task counts
     * as weaker.
     */
    runtime?: TaskRuntime;
    /**
     * The protections this task does not have, in the words Describe explains, as its last start recorded them: not
     * what the machine keeps now. It is there whenever runtime is, for every runtime: a standard task
     * that no security label confines names security_label. Empty, the task lacks none. Absent, nothing is known, which is
     * never read as lacking none.
     * gate is named where the task has work to hand on and no gate holds it. A task with none to hand on, as workspace
     * says (none, readOnly, allRepositories), does not name it.
     */
    lacks?: Protection[];
    /**
     * Whether this task runs with less protection than Porelo's own. True when its runtime or what it lacks is not
     * known, or when it lacks egress_enforced, credentials_outside or gate; false otherwise, also where only
     * security_label is missing. The daemon says it, and a client keeps no rule of its own. Absent, it reads as true.
     */
    @extension("x-porelo-absent", "default")
    weaker?: boolean = true;
    /**
     * "done" when activity is DONE; otherwise the container runtime's own words, such as
     * "Up 4 minutes" or "Exited (143) 2 seconds ago". Use activity for the work and running for the
     * container; a running container can hold completed work. Other free text is not parsed.
     */
    state: string;
    /** Whether the runtime says it is up. */
    running: boolean;
    /** How many recorded helper processes are alive. */
    helpers: int64;
    /**
     * Agent running in it, by the name Agents reports. "" when it has none, or when the task was
     * started by a Porelo that did not record it.
     */
    agent: string;
    /**
     * The model provider its agent was brokered to, by the name Providers reports. "" when it was
     * brokered to none, or when the task was started by a Porelo that did not record it.
     */
    provider: string;
    /**
     * The model its agent runs on, as its start settled it: the start's own, else the repository's
     * porelo.yml's for its provider, else project.yml's. "" for the agent's own default. A task
     * brought back keeps it.
     */
    `model`: string;
    /**
     * What a person is shown for the model, as the file that named it gives it. "" when it gives
     * none, and for a model the start named.
     */
    modelLabel: string;
    /**
     * Where the model came from: "start", "repository", "project", or "agent" when nothing named one
     * and the agent runs on its own default. A task started before it was recorded reads "start"
     * where it has a model and "agent" where it has none. "" when nothing recorded the task.
     */
    modelFrom: string;
    /**
     * The reasoning effort its agent was started with, as Start took it: one of the agent's efforts.
     * Absent when the start named none, and the agent runs on its own. A task brought back keeps it.
     */
    effort?: string;
    /**
     * The conversation of its project it takes part in, as its start named it, kept through a restart and a
     * bring-back. Absent for a standalone task, which no peer and no person reaches through a chat.
     */
    conversation?: string;
    /**
     * How somebody is meant to be involved: SHELL, AGENT or UNATTENDED, spelled as Mode spells
     * them. A string rather than the Mode type because it has a fourth state the type does not: ""
     * for a task started before this field existed, where nothing recorded one and inventing an
     * answer would be worse than admitting there is none.
     */
    mode: string;
    /**
     * Whether the task was started without an agent (Start.noAgent): its agent is "" and its mode SHELL, and no
     * agent can be started in it.
     */
    noAgent: boolean;
    /**
     * What an unattended task was asked to do, or the first turn an attended task was started with.
     * Kept after it has finished, because "what was this asked to do" is a question people have
     * about a task that is over. "" for a shell, and for an attended task started without one.
     */
    prompt: string;
    /** Ref its work goes to, such as refs/porelo/incoming/shell. "" when it has no gate. */
    branch: string;
    /**
     * The branch its work carries beyond the gate, as its start settled it (Start's branch): what an online task's push arrives as at the forge, and where a guarded
     * task's approval goes by default in a project with a branch block. porelo/<task> for a task
     * started before it was recorded; "" when it has no gate.
     */
    forgeBranch: string;
    /**
     * The time limit in minutes its last unattended run was given (Start's minutes, default 30). 0 for an
     * attended session, which has none, and for a task whose run predates this field.
     */
    minutes: int64;
    /**
     * Where its reviewed work landed, one entry per branch, readable by a task started with readLanded naming
     * it. [] while its work waits at the gate, where only a task started at exactly that push (Start's
     * place.gatePush) sees it, and for a task that never landed anything.
     */
    landed: Landed[];
    /**
     * Whether its commits are signed by a key of its own, certified at its start by a key that certifies the
     * project's tasks, as TaskCertificates says, and judged at its gate when they arrive. false for a task whose
     * starter's agent held no such key, and for every task started before this field existed.
     */
    certified: boolean;
    /**
     * When its current certificate ends, ISO-8601 in UTC, renewed by 'porelo task certify'. "" when it
     * has none, or for a task started before this field existed.
     */
    certifiedUntil: string;
    /**
     * Whether its work is meant to end with its current certificate, at certifiedUntil, so that nobody need be asked
     * to renew it. true only where its start said so with certificateMeantToEnd and that certificate is still the one
     * its key was released with; false once it was certified anew, and for every other task. A key certified ahead
     * does not make it true: such a task can still be at work when its certificate ends.
     */
    certificateMeantToEnd: boolean;
    /**
     * Whether the file of its project was verified: false where nothing verified it (commit is ""),
     * true for the project default, which has no file to verify. With certified it is the task's
     * mark, shown wherever the task is: certified false is "unsigned", verified false is
     * "unverified". Absent from a daemon before this field, which is never read as true.
     */
    verified?: boolean;
    /**
     * When the container's current state began, ISO-8601: a running task since it started, a stopped one since
     * it exited. "" when the runtime could not say - a container that was created and never started
     * has no honest answer. This is what "idle for forty minutes" is arithmetic on; state is not.
     */
    since: string;
    /**
     * What the work is doing. A recorded done declaration applies only to stopped or IDLE work;
     * WORKING, WAITING, AT_REST, UNKNOWN and ENDED keep their meaning. The declaration stays until a start.
     */
    activity: Activity;
    /**
     * Last modification time of task.log, as an ISO-8601 instant; "" without a readable log.
     * Ask Tail(last: 1) for the last line when showing it. This timestamp alone does not change Watch.
     */
    lastWrote: string;
    /**
     * Number of .json files in the host-side inbox/new, 0 without a readable mailbox.
     * Reported for running, ended and stopped tasks alike; a change does change Watch.
     */
    inboxWaiting: int64;
    /**
     * How its agent's run ended: while activity is ENDED, and for a stopped task whose container
     * stopped with its run (activity DEAD). Absent while it runs, and for an agent that does not read
     * its own end.
     */
    agentEnded?: AgentEnded;
    /**
     * What ended the task's last run, where Porelo knows it was none of the agent's doing; for an attended task, what
     * ended its agent's session. Absent, nothing is known, which never says that memory was not the reason. It stands
     * until the task's next run begins, and through a restart of porelod.
     *
     * agentEnded.error, where the task has an agentEnded, says the same in words for a person; endedBy is for a client that acts on it. An end at the
     * time limit has no word here: agentEnded.limit says it, and stays false for an end by memory.
     */
    endedBy?: TaskEndedBy;
    /**
     * The recorded helpers that are not running and whose end Porelo knows to be for want of memory, in the order they
     * are recorded in. Absent, never empty, when nothing is known, which never says that every helper is well or that
     * memory was not the reason. An entry goes once its helper runs again, and all go with the task's next start; a
     * stopped task keeps them. The helper that follows the builds is never among them: buildProblem says in words that
     * it ended while the task runs.
     */
    helpersEnded?: HelperEnded[];
    /**
     * The task's declaration, else FAILED when agentEnded.finished is false, else absent.
     * A declaration from before outcomes reads as DONE with why "" and the mark's modification time.
     * This does not change activity: only a declared DONE can give stopped or IDLE work activity DONE.
     */
    ended?: TaskEnded;
    /**
     * What was taken of the file it hands back, the same as agentEnded.result, and also for a task
     * whose agent did not end on its own: after Done, a stop or a prompt run. Absent for a task started
     * without Start's result, and while nothing was taken.
     */
    result?: TaskResult;
    /**
     * The sequence number of the task's last report, 0 before its first; it changes when a report
     * arrives, so Watch sends the row again. Reports answers the reports themselves.
     */
    reports: int64;
    /**
     * The kind of workspace Porelo recorded for the task, so a reader derives nothing: own (its own
     * branch and a gate), foreign (another task's push or pull request, frozen; read only but for push at a pull request in 'default'), readOnly
     * (one repository under /workspace/ read only, no gate), allRepositories (every repository read
     * only, no gate) or none (an empty directory, no gate).
     */
    workspace: TaskWorkspace;
    /**
     * What it is waiting to be told: a clearance question, or review while its work is on the
     * gate's waiting list. A passed online push supplies no review reason. "" for a stopped task.
     */
    waitingFor: string;
    /**
     * What this task does with a blocked connection: "prompt", "allow", "deny" or "off" - the value
     * Start was given. "" when nothing recorded it, which is every task started before this field
     * existed.
     *
     * "off" is the one to mark wherever the task appears: nobody is asked, while the firewall stays
     * loaded and still closes every address nobody allowed. It is a state somebody chose, and an
     * interface that shows it like any other run is hiding the choice.
     */
    clearance: string;
    /**
     * A changeable caption somebody gave this task. "" when nobody has, which is every task by
     * default and is a normal state rather than a gap.
     *
     * BESIDE the name, never instead of it: 'name' is what every other method takes and what
     * somebody types into porelo at the machine, so a row that showed only this would make the
     * interface and the command line disagree about what a thing is called. Absent and empty are
     * deliberately the same state.
     */
    label: string;
    /**
     * The key Start's callerKey gave this task, as given; "" when its start was given none. The
     * caller's own and opaque to porelo: never shown as a caption, never changed by Label, kept by a
     * resume and through a restart of the caller, the daemon and the machine, and carried by a task
     * whose start failed once its container was made.
     */
    callerKey: string;
    /**
     * What became of the task after a restart of the host took it down; absent for a task no restart
     * took. HELD: interrupted, waiting for the person's Go on (LiftStartsHold). WAITING: Go on was
     * given and it waits for something named in afterRestartWhy (the vault's unlock, another hold).
     * BACK: brought back by Go on, its session continued. NOT_BACK: it cannot come back by itself,
     * afterRestartWhy says why; the person's own start is the way. PERSON: a task a person drove,
     * which waits for the person to open it. Kept through a restart of porelod.
     */
    afterRestart?: TaskAfterRestart;
    /** Why a task is WAITING or NOT_BACK, in words for the person; absent otherwise. */
    afterRestartWhy?: string;
    /**
     * When its work record was last written, as TaskRecord.updatedAt, so Watch sends the row again once a run's end, a
     * stop or a removal is in the record. Absent without a record, and where the record cannot be read.
     */
    recordUpdatedAt?: string;
    /**
     * Whether this task's own work is on the gate's waiting list, using its recorded class.
     * 1 when its recorded ref waits for review, 0 otherwise. An online task's ordinary push passes
     * on at once. Rescued refs remain in the gate's queue; a name suffix alone does not link a task.
     *
     * Answered here rather than left to a join, because there is no join to make: 'name' is a
     * CONTAINER name (porelo-<project>_<task>, or porelo_<task> in project porelo, for a new task,
     * the older forms for one made before),
     * PendingPush.name is a TASK name, and several containers over time share one ref. Anything lined up from the two would be right for at most
     * one of them and silently wrong for the rest.
     */
    waiting: int64;
    /**
     * Name within the project, which is what Start takes. 'name' is the container it produced.
     *
     * Carried rather than derived: an interface must not cut a prefix off 'name' to get it, because
     * the two are related only by a rule Porelo owns and may change - it changed in this release. ""
     * for a container from before this field existed, where nothing recorded one.
     */
    task: string;
    /** The same name within the project, under the name the rows of other clients read; "" as for task. */
    short: string;
    /**
     * The name the task's start was given by the person or the task that started it; "" when the
     * start took its name from the repository, numbered it, or was made before this field existed.
     */
    named: string;
    /**
     * What a client shows for the task: the display its start was given, else named, else short, else the
     * container name. Never what a method takes - that is name - and two tasks, also of one project, can show
     * the same one.
     */
    display: string;
    /** What Start would do to this task, without doing it. */
    startAction: StartAction;
    /**
     * Which refusal, when startAction is one: the StartOutcome value for NOT_READY, the task a
     * SUPERSEDED_NAME belonged to, free text otherwise. For RESUME, "" - or, for a task the
     * machine's restart took down, "the machine restarted; starting it brings it back whole", so an
     * interface can say why it is down without reading a boot log. For one started with a prompt and left
     * to run, "the machine's restart interrupted its run; it stays stopped with its session kept, and its
     * next start continues it": nothing starts it on its own. "" otherwise.
     */
    startDetail: string;
    /**
     * What this task is doing that takes minutes and has no other visible sign, such as "building".
     * "" when it is in none.
     *
     * Here rather than only in Start's stream, because a stream is seen only by the call that started
     * it. A window opened a minute later, or a second machine watching the same daemon, would otherwise
     * see a task with nothing behind it.
     * The output itself is read with Tail.
     */
    phase: string;
    /**
     * Whether the agent's own screen shows it waiting for a person - DERIVED from a rule the agent's
     * package declares, read from the screen tmux draws in an attached task. Never observed, and kept
     * apart from activity and waitingFor, which are: render it as a reading, not a fact.
     *
     * WAITING      a declared rule matched
     * NOT_WAITING  the agent declares rules and none matched - quiet is not waiting
     * UNDECLARED   the agent declares nothing for its screen, so nothing can be said. Not NOT_WAITING:
     *              "this agent cannot tell us" is honest, "not waiting" would not be
     * UNSEEN       nothing here can see its screen: not attached, not running, or a pager is over it
     */
    screen: ScreenState;
    /** What it waits for, when the rule that matched says. "" otherwise. */
    screenWaitingFor: string;
    /**
     * The agent declares rules, its screen has been read for a day, and none has ever matched: more
     * likely a declaration its current version no longer fits than an agent that never waits.
     */
    screenUnproven: boolean;
    /**
     * What its last unattended run said last, from the run's own records, where the agent declares
     * which record that is. Observed, not derived. "" when it does not say, or said nothing yet. The
     * run's next start replaces it.
     */
    lastMessage: string;
    /**
     * Whether that last message put something to the person. DERIVED, and three-valued on purpose:
     * CANNOT_SAY is what every agent answers until one can declare that it stopped to ask - a run that
     * ended with a question looks exactly like one that finished.
     */
    asked: Asked;
    /** Where asked came from: "declared" for a rule the agent declares, "" for none. */
    askedFrom: string;
    /**
     * The session its agent was running, recorded where the agent declares how to name one - from an
     * unattended run's records, or an attached agent's own session files when the task stops. Starting
     * the task again continues it, and says so. "" when none is recorded: the next start is a fresh
     * session. An identifier, not a credential; gone when the task is removed.
     */
    session: string;
    /**
     * Whether the task's last start, an unattended run's or an attached one's, continued a recorded
     * session: false for a fresh one, an agent that names no session, or a task not started since.
     */
    sessionContinued: boolean;
    /**
     * What this task was given beyond its agent's own credential, from the project and its run: a vault
     * entry's name to the destination it is for. Names only, never a token.
     */
    credentials: Record<string>;
    /**
     * For each of those credentials a person granted: who and when, as it stood when the task started - the
     * person this task acts as. Empty when none is a grant.
     */
    grants: Record<Authorization>;
    /**
     * The values it was started with, by the name project.yml declares under 'parameters:', each with where
     * it came from. Fixed for the task's life, as its environment is. Empty when it was started with none.
     */
    parameters: Record<ParameterValue>;
    /**
     * The container this task is: the id Porelo recorded when it was created. A task's name is the next free one
     * in its project, so after a remove a later task can carry the same name; HandIns tells their records apart
     * by this. "" for a task with none recorded.
     */
    run: string;
    /**
     * The bytes one file handed to this task may have: the project's limits.hand_in when it started (64 MiB
     * unless the project file says otherwise), fixed for the task's life like its other limits. A client
     * refuses a larger file before reading it; HandIn refuses it too, as FileTooLarge.
     */
    handInLimit: int64;
    /**
     * The bytes one file taken out of this task may have: the project's limits.take_out when the task was made (64 MiB
     * unless the project file says otherwise, and for a task made before the setting), fixed for the task's life. A
     * client refuses a larger file before it asks for a part; TakeOut refuses it too, as FileTooLarge.
     */
    takeOutLimit: int64;
    /**
     * The directory of the host that is mounted into this task. An empty path says that the task has none. Absent, the
     * daemon cannot say: the task's record cannot be read, or the daemon is older than 1.16. From a daemon that offers
     * HostDirectory, a client about to remove a task and make it anew takes absent as not known, never as none, and
     * removes nothing. A daemon that does not offer it mounts none.
     */
    hostDirectory?: MountedDirectory;
    /** What is in /porelo/files now, as this run was handed it, oldest first. Empty when nothing was. */
    files: HandedFile[];
    /**
     * What the builds of this run's pushes did, the newest push first, each with its newest verdict. Empty outside
     * an online project that names a forge under builds, and before the first push. A helper on the host follows
     * every commit the task pushes; the task asks for nothing and holds no forge credential.
     */
    builds: Build[];
    /**
     * The forge whose builds of this task's pushes are followed, as the project names it under builds.forge
     * ("forge-a"); "" when the project names none, or the task is not online. With builds empty and buildProblem
     * empty, it means no push yet.
     */
    buildReader: string;
    /**
     * Why the named reader does not follow them: not installed, would not start, speaks another version of the
     * build protocol, the task's launch stopped before the helper that follows them, or that helper ended while the
     * task runs. "" while it follows them, and when buildReader is "". What goes wrong while it follows - a
     * rate limit, a refused credential, the vault shut - is each Build's detail instead.
     */
    buildProblem: string;
    /**
     * Set when this start follows no builds because the host's configured vault entry is absent.
     * The sentence remains in buildProblem; afterStore is "restart", even once the entry is stored.
     */
    buildsCredential?: MissingCredential;
    /**
     * The rights the task's start recorded, written out: a start that named none shows the default set
     * at own work and [] for a task that only reads or has no workspace.
     */
    rights: HeldRight[];
    /**
     * What the task may call of the services and outside MCP servers of its project, as its start recorded it, written
     * out: a start that named none shows what it took. [] for a task that may call nothing.
     */
    toolGrants: ToolGrant[];
    /** The tasks whose landed work it reads, as its start recorded them; [] for none. */
    readLanded: string[];
    /** Whether it has the project's services, as its start recorded it. */
    projectServices: boolean;
    /**
     * Where the task's current or last run works, as Start's place took it. A start that named none
     * works at the task's own gate push, which is then given here. Absent for a task without a gate.
     */
    place?: Place;
    /**
     * The number of the pull request place names, as its forge's adapter answered it. Absent for any other place, and
     * where the adapter did not say it.
     */
    pullRequestNumber?: int64;
    /**
     * How many of the task's items, over its runs and places, wait for the owner account's decision: as many as
     * HeldItems of Gate lists for it, the released ones that did not arrive included. Absent while the task's hold journal
     * cannot be read; the daemon's log and `porelo doctor` name it.
     */
    held?: int64;
    /**
     * Changes with every change of what HeldItems of Gate lists for this task: an item added, decided, edited, lapsed,
     * or released and come back, also when it comes back as it was; it never returns to an earlier value. It may change
     * while the list stays the same, as when an item is being sent. Opaque: a client compares it for equality alone and
     * reads HeldItems again when it differs. Absent when held is.
     */
    heldRevision?: string;
    /**
     * The repositories its checkout holds as subtrees, by directory, as its start recorded them. Empty for a task on one
     * repository without subtrees, whose builds are in builds alone.
     */
    sources: TaskSource[];
    /**
     * Whether the work counts as built, over the pushed sources and the checkout's own repository where it has builds:
     * success only once each one's newest verdict is, failure when any is failure or cancelled, else pending. A source
     * without changes is left out, and one whose builds nothing can read, whose buildProblem says why; one the newest
     * work did not reach is pending. Absent for a task without sources, before the first release, and where no build is
     * followed.
     */
    built?: TaskBuilt;
    /** The checkout, when Porelo made it. */
    checkoutMade?: MadeCheckout;
    /** The view of the task's virtual screen. Absent: the task has none. */
    view?: TaskView;
}

/** The view of a task's virtual screen, which a person opens with a command on the task's machine and no call opens. */
model TaskView {
    /**
     * Whether a view is open, whoever opened it and wherever: what holds now, never what was recorded, so it is right
     * after a killed command and after a restart of the daemon too.
     */
    open: boolean;
}

/**
 * What became of a Stop or a Remove.
 *
 * One enumeration serves both because one enumeration implements both. A client should render
 * every value it can receive: a refusal is the interesting outcome, not an error case.
 *
 * - `NOT_A_TASK`: Stop: the name is not one Porelo created. Nothing was touched.
 * - `NOTHING_TO_STOP`: Stop: no container and no helpers by that name.
 * - `STOPPED`: Stop: the container is down and the helpers are gone.
 * - `HOLDS_WORK`: Stop: refused, because the task holds commits that never reached the gate. work says what.
 *   Re-ask Remove with force to discard it, or with rescue to push it into the mirror first.
 * - `NOTHING_KNOWS`: Stop: nothing could say whether there was work, so it was not removed.
 * - `RESCUE_NEEDS_IT_RUNNING`: Stop: rescue was asked for, but the container is already down and cannot be read.
 * - `RESCUE_FAILED`: Stop: rescue was attempted and failed. detail says why. Nothing was removed.
 * - `REMOVED`: Remove: the container was removed and its helpers were already gone.
 * - `STILL_RUNNING`: Remove: refused because the task is running. Stop it, or ask again with force.
 */
@extension("x-porelo-words", #[
    "NOT_A_TASK", "NOTHING_TO_STOP", "STOPPED", "HOLDS_WORK", "NOTHING_KNOWS", "RESCUE_NEEDS_IT_RUNNING",
    "RESCUE_FAILED", "REMOVED", "STILL_RUNNING",
])
scalar Outcome extends string;

/**
 * One start, whoever began it: a client, the planner, a task or the command line. It is here from the moment its
 * arguments are accepted; a dry run is not.
 *
 * It has succeeded when its task is handed to its session or its run, whether the call of Start has returned or not.
 * It then goes, and never before its task is in tasks. One that was stopped goes too. One that failed stays until a
 * start of the same project is accepted that names the same task or the same callerKey, "" never matching, at most 24
 * hours after it failed, and through a restart of the daemon. One whose process is gone before it ended, such as a
 * start inside a daemon that was stopped, is FAILED.
 *
 * Its task can be in tasks at the same time: while it is brought back, once its container exists, and after a failure
 * that kept it. container is then the task's name.
 */
model RunningStart {
    /** Names this start to StopStart. Opaque, and never given to another start. */
    id: string;
    /** Project the task belongs to, or "" when it has none. */
    project: string;
    /** Task name within the project. */
    task: string;
    /** What a client shows for the task, as Task.display. */
    display: string;
    /** The agent it starts, by the name Agents reports; "" when it has none or none is settled yet. */
    agent: string;
    /** SHELL, AGENT or UNATTENDED, as Task.mode. */
    mode: string;
    /** The key Start's callerKey gave, as given; "" when the start was given none. */
    callerKey: string;
    /** The task's container, by the name every other call takes. Absent while it does not exist, also once it is removed. */
    container?: string;
    /** When the start began, ISO-8601 in UTC. */
    startedAt: string;
    state: RunningStartState;
    /** The step it is at; for FAILED the one that failed, with its cause. Absent where the first had not begun. */
    step?: StartStep;
    /** How many of the repositories are fetched, and of how many. Both only while repositories are fetched. */
    done?: int64;
    of?: int64;
    /**
     * How much of the start is done, from 0 to 1. It never goes back, and it moves only when something is really done,
     * never by a clock.
     */
    @minValue(0) @maxValue(1) progress: float64;
    /**
     * How many seconds are probably left, by the earlier starts on this machine. Absent where none was measured, and for
     * FAILED.
     */
    @minValue(0) secondsLeft?: int64;
    /** Always with FAILED, else absent: why, the word StartAnswer.reason has; "start_failed" where the start had none. */
    reason?: string;
    /** Always with FAILED, else absent: the lines that say why, for a person. */
    detail?: string[];
    /** With FAILED, where the start was refused with a named error; absent where it was not, as from the command line. */
    refusal?: StartRefusal;
}

/** The named error of this contract a start was refused with, as the call that started it was answered. */
model StartRefusal {
    /** The error's name, such as CallerKeyUsed. */
    name: string;
    /** The error's parameters, as the error has them. */
    parameters: Record<unknown>;
}

/**
 * Where a listed start stands.
 *
 * - `STARTING`: It is under way.
 * - `FAILED`: It ended without success. reason and detail say why; its task may be there all the same.
 */
@extension("x-porelo-words", #["STARTING", "FAILED"])
scalar RunningStartState extends string;

/** The request of List. */
model ListRequest {}

/** The answer of List. */
model ListAnswer {
    tasks: Task[];
    unrecognized: string[];
    startsHeld?: StartsHold[];
    restartedAt?: string;
    usageReached?: UsageLimit[];
    deputy?: Deputy;
    /**
     * The starts under way and the failed ones, as RunningStart says; an empty list is none. Absent from a daemon older
     * than 1.14, and always on a task's own socket.
     */
    @extension("x-porelo-task", "false a task is told of no start, since one may be another project's")
    starts?: RunningStart[];
}

/**
 * Every task on this machine, running or stopped.
 *
 * unrecognized names the containers named like a task that are not one: Porelo holds no container id for them
 * (made before it recorded one, or by something else), so no method acts on them and none adopts them. A client
 * shows them as what they are, never as tasks: removing one removes what is in it.
 *
 * startsHeld names what keeps the account's unattended starts back: a start that runs an agent with nobody
 * attached is refused StartsHeld while one stands. Absent where it was not read; an empty list is none.
 * restartedAt is when the host last started, ISO-8601 UTC, read once per porelod process; absent where it
 * cannot be read.
 * usageReached names each agent and provider whose usage limit an answer said is reached, for one of the
 * account's credentials; an empty list is none, as a fresh account answers. Absent only when the account's
 * records exist but cannot be read; a caller then takes every agent as reached.
 * deputy says whether the account's deputy runs; NONE while the account has none.
 * starts names every start under way, and every failed one while it is kept. A task's own socket never answers it.
 */
@post
@route("/TaskControl/List")
@extension("x-porelo-function", "TaskControl")
@extension("x-mcp", true)
op List(@body request: ListRequest): ListAnswer | Errors;

/**
 * An agent's usage limit, reached for one of the account's credentials with a provider. agent and provider are
 * their names; since is when an answer first said so, until when the provider said it resets, both ISO-8601 UTC.
 * until is absent where the provider named no time (a spent paid balance among them): the entry then ends after
 * a fixed hour, and the next answer that is still limited records it again. Cleared by a positive answer of the
 * same agent, provider, credential and model.
 */
model UsageLimit {
    agent: string;
    provider: string;
    since: string;
    until?: string;
}

/**
 * The account's deputy. state is NONE (the account has none), LIVE (its task runs) or DOWN (it has one and its
 * task does not run); task names the deputy's task where state is LIVE or DOWN.
 */
model Deputy {
    state: string;
    task?: string;
}

/** The account's unattended starts are held back; 'holds' names what holds them. Nothing was started. */
@error
@extension("x-porelo-kind", "conflict")
model StartsHeld {
    @statusCode _: 409;
    error: "StartsHeld";
    parameters: {
        holds: StartsHold[];
    };
}

/** The request of Show. */
model ShowRequest {
    task: string;
    path: string;
}

/** The answer of Show. */
model ShowAnswer {
    number: int64;
}

/**
 * The task shows its person a picture: a file in its /workspace. The daemon takes a copy out of the
 * container, never following a link, keeps it only when its bytes are a PNG, JPEG, WebP, GIF or SVG
 * within limits.shown_bytes, and numbers it in the task's own sequence. An SVG is parsed on the host
 * and written anew from an allowlist: no script, event handler, foreignObject, style element, link,
 * animation or reference outside the file; only the cleaned SVG is kept. On the task socket only, and
 * there only when the project's mcp.methods includes Show: without it the socket does not carry the
 * method (MethodNotFound). NotAllowed when the project's limits.shown is 0; task
 * must be that socket's task, else NotItsOwn. Past limits.shown the oldest draft is pushed out. path is
 * absolute under /workspace or relative to it; one that leaves it (.., a link) is FileNameRefused.
 * NotAPicture names the kind seen: png, jpeg, webp or gif for one whose header states more than 16384
 * pixels a side or 100000000 in all, or whose bytes end with its header; "svg" for an SVG of an XML
 * version other than 1.0, with a DOCTYPE, an entity, a processing instruction other than the XML
 * declaration, more than 10,000 elements, a depth over 64, or one too costly to draw (use references
 * adding more than 10,000 instances or leading back to themselves, a filter value past its bound, a
 * side over 16,384 pixels). PictureTooLarge names the bound, also for an SVG whose cleaned bytes
 * exceed it.
 */
@post
@route("/TaskControl/Show")
@extension("x-porelo-function", "TaskControl")
@extension("x-mcp", true)
op Show(@body request: ShowRequest): ShowAnswer | Errors;

/** The request of Result. */
model ResultRequest {
    task: string;
    /**
     * Take the file now before answering, as at an end that is not Done. Absent or false answers what
     * was taken.
     */
    now?: boolean;
}

/** The answer of Result. */
model ResultAnswer {
    name: string;
    state: string;
    bytes: int64;
    content?: string;
    /**
     * When the answered file was taken, RFC 3339 in UTC. It moves only when a take finds other bytes
     * than the file kept, so asking again with now for the same file answers the same time. Absent
     * before anything was taken.
     */
    takenAt?: string;
    /**
     * Only with now: what this take found when it found no usable file while an earlier one is
     * answered: "missing", "too-large" or "unreadable". Absent when the answer is this take's own file
     * or nothing was handed before.
     */
    found?: string;
}

/**
 * The file a task hands back, as the host took it, read from this machine's files alone: also after
 * its container is gone and after the task was removed, until the next start of its name, which
 * forgets it. The host takes the file at the task's end: at Done, at the end of a prompt run, when a
 * listing finds its agent ended or its container stopped, and at its removal; with now also on this
 * call, while the task runs or after it stopped, as long as its result folder is there. The file
 * taken at Done is final for that run and is kept as it was. Every other take replaces an earlier
 * file with a newer one, and a take that finds no usable file keeps the earlier one. content is the
 * file's UTF-8 text, only when state is "handed". Before anything was taken this answers state
 * "missing" with bytes 0. NoResultNamed for a task started without Start's result; NoSuchTask for a
 * name no task holds and nothing was kept for.
 */
@post
@route("/TaskControl/Result")
@extension("x-porelo-function", "TaskControl")
@extension("x-mcp", "false what any task handed back, another project's too, for the person to read")
op Result(@body request: ResultRequest): ResultAnswer | Errors;

/** The request of Watch. */
model WatchRequest {}

/** The answer of Watch. */
model WatchAnswer {
    tasks: Task[];
    unrecognized: string[];
    startsHeld?: StartsHold[];
    restartedAt?: string;
    usageReached?: UsageLimit[];
    deputy?: Deputy;
    /**
     * The starts under way and the failed ones, as RunningStart says; an empty list is none. Absent from a daemon older
     * than 1.14, and always on a task's own socket.
     */
    @extension("x-porelo-task", "false a task is told of no start, since one may be another project's")
    starts?: RunningStart[];
}

/** The events of Watch. */
@events
union WatchEvents {
    more: WatchAnswer,
    last: WatchAnswer,
}

/**
 * The same answer, again whenever it changes.
 *
 * Called without asking for a stream this answers once, exactly as List does, so a client that cannot
 * stream is not locked out of the data.
 *
 * Asked for a stream it sends the whole list on every change and nothing in between. The age
 * in state is deliberately not a change: it moves on its own, and a view that redrew for it
 * would redraw every second forever.
 *
 * startsHeld, restartedAt, usageReached and deputy as List answers them; a hold set or lifted, a limit
 * recorded, cleared or ended, a change of the deputy's state, one of a task's heldRevision and a view opened or
 * ended are each a change. So is each change of a start, sent at most once a second for one start; a start that
 * begins, fails or goes is always sent. On a task's own socket a change of a start alone sends nothing.
 */
@post
@route("/TaskControl/Watch")
@extension("x-porelo-function", "TaskControl")
@extension("x-porelo-stream", "asked")
@extension("x-mcp", true)
op Watch(@body request: WatchRequest): WatchAnswer | SSEStream<WatchEvents> | Errors;

/**
 * A task can work on several repositories at once, each a directory of its checkout added with git subtree and
 * --squash. A source is one such repository, its directory its prefix in the checkout, with no slash at its end.
 *
 * One repository chosen for a new checkout: where it comes from and which branch is added.
 */
model ChosenSource {
    /**
     * Its https or ssh address, as the forge or project.yml gives it; for a project's repository its name in the
     * project instead, with project set on the call.
     */
    address: string;
    /** The branch that is added. Absent: the repository's default branch. */
    branch?: string;
    /**
     * Its directory in the checkout, one path component. Absent: the repository's name after its address. Two
     * sources that would share one, case ignored, are each refused as DIRECTORY_TAKEN.
     */
    directory?: string;
}

/** Where a new checkout is made. */
model NewCheckout {
    /** An existing directory on the machine. Absent: the machine's place for checkouts (AccountSettings.checkouts). */
    folder?: string;
    /** The checkout's directory in it, which also names its repository: lowercase letters, digits and inner hyphens. */
    name: string;
}

/**
 * Why a new checkout cannot be made at a place: the folder is not there or is no directory, cannot be written,
 * already holds the name, or the name is not one a checkout takes.
 *
 * One of `FOLDER_MISSING`, `NOT_WRITABLE`, `NAME_TAKEN`, `NAME_REFUSED`.
 */
@extension("x-porelo-words", #["FOLDER_MISSING", "NOT_WRITABLE", "NAME_TAKEN", "NAME_REFUSED"])
scalar CheckoutReason extends string;

/**
 * Whether one source can take part in a start. New values may appear; show an unknown one by SourceCheck.detail.
 *
 * One of `READY`, `UNKNOWN_HOST_KEY`.
 *
 * - `SUBMODULE`: A submodule, in a checkout that also holds subtrees or in a chosen repository: the gate would get only the
 *   pointer, neither its commit nor its files. In a checkout it has a check of its own, with its path as directory.
 * - `NOT_SQUASHED`: The subtree was added or pulled without --squash.
 * - `ADDRESS_UNKNOWN`: No address is known for it: KeepSubtreeSource first.
 * - `ADDRESS_UNCONFIRMED`: address is only suggested, by a remote of the checkout or by project.yml: KeepSubtreeSource with it, once for
 *   this checkout and directory. The lines that make a directory a subtree are text any commit can carry, so nothing
 *   is pushed to an address the person has not confirmed.
 * - `PUSH_REFUSED`: The forge refuses the person's credential the task's branch.
 * - `BRANCH_TAKEN`: The source already holds the task's branch.
 * - `UNKNOWN_BRANCH`: The named branch is not at the address.
 * - `DIRECTORY_TAKEN`: Two sources would share one directory.
 * - `NOT_ALLOWED`: The address, directory or branch is not one Porelo takes, two sources have one address or one has the
 *   checkout's own, so that their branches would meet, or one's directory lies in another's; detail says which.
 * - `NOT_ON_BASE`: The subtree's commit is not on the branch the task starts from.
 * - `UNREADABLE`: The address cannot be read; detail says why.
 * - `CREDENTIAL_MISSING`: No credential of the person's serves git at its instance; missing names it.
 */
@extension("x-porelo-words", #[
    "READY", "SUBMODULE", "NOT_SQUASHED", "ADDRESS_UNKNOWN", "ADDRESS_UNCONFIRMED", "PUSH_REFUSED", "BRANCH_TAKEN",
    "UNKNOWN_BRANCH", "DIRECTORY_TAKEN", "NOT_ALLOWED", "NOT_ON_BASE", "UNKNOWN_HOST_KEY", "UNREADABLE",
    "CREDENTIAL_MISSING",
])
scalar SourceOutcome extends string;

/** What CanStart found of one source. */
model SourceCheck {
    /** As it would be in the checkout; with DIRECTORY_TAKEN more than one check names the same. */
    directory: string;
    address?: string;
    branch?: string;
    outcome: SourceOutcome;
    /**
     * With READY: whether the source was asked if it takes the task's branch. false where it could not be (a plain git
     * remote, a local path): the start goes on, a client warns, and a refusal shows at the release. Absent otherwise.
     */
    pushChecked?: boolean;
    /** For a person, always set, never a secret. */
    detail: string;
    /** With CREDENTIAL_MISSING. */
    missing?: MissingCredential;
    /** With UNKNOWN_HOST_KEY: the host as TrustHostKey wants it, and what it offers now. */
    host?: string;
    hostKeys?: HostKey[];
}

/**
 * Start's sources cannot all take part: nothing was made, or what was made is removed again. sources as CanStart
 * answers them with SOURCES_REFUSED.
 */
@error
@extension("x-porelo-kind", "conflict")
model SourcesRefused {
    @statusCode _: 409;
    error: "SourcesRefused";
    parameters: {
        sources: SourceCheck[];
    };
}

/** The new checkout cannot be made at that place: nothing was made. As CanStart answers it with CHECKOUT_REFUSED. */
@error
@extension("x-porelo-kind", "conflict")
model CheckoutRefused {
    @statusCode _: 409;
    error: "CheckoutRefused";
    parameters: {
        reason: CheckoutReason;
        detail: string;
    };
}

/**
 * One step of a start, as the start takes it. The interface shows text, waitingOn and cause, and writes none of its own.
 */
model StartStep {
    /**
     * Stable name: CHECKOUT, SOURCE, CHECKS, CREDENTIALS, WORKSPACE, CONVERSATION, IMAGE, CONTAINER, HELPERS or AGENT.
     * A later release may add one; show an unknown one by its text.
     */
    step: string;
    /** STARTED, WAITING, DONE or FAILED. An unknown one is shown by its text. */
    state: string;
    /** One English sentence, such as "Joining the conversation on chat". */
    text: string;
    /** What it waits on, such as "the room's homeserver"; "" when it waits on nothing outside Porelo. */
    waitingOn: string;
    /** FAILED only: the dependency's last error line, at most 300 characters; "" otherwise. */
    cause: string;
    /**
     * The task's container, on every step once it exists (HELPERS, AGENT); absent before. A client
     * that stops reading Start at AGENT STARTED follows the task by it: the run goes on without it.
     */
    container?: string;
    /**
     * On CHECKOUT, the source being fetched and added: one STARTED, then one DONE or FAILED for each. Absent otherwise.
     */
    directory?: string;
}

/** The directory of the host a person had mounted into a task, or that there is none. */
model MountedDirectory {
    /** Its absolute path on the machine the task runs on; "" when the task has none. */
    path: string;
    /** Where it stands in the task, an absolute path in its container. Absent when the task has none. */
    place?: string;
    /** UTC, when the person accepted the reminder. Absent when the task has none. */
    accepted?: string;
}

/**
 * The request of Start.
 *
 * A member marked x-porelo-function belongs to that function, one without the mark to TaskControl. A daemon that does
 * not offer the function, as Describe tells, refuses the member as InvalidParameter naming it, before anything is read
 * or made; with several, the first in this order. Left out, null or false it asks for nothing; any other value does,
 * an empty list too. A task's own socket judges by the functions of the person's, not by the calls it is cut to.
 */
model StartRequest {
    /**
     * Task name within the project. Omitted, the repository's name, or the next free one (my-first-2), never an
     * existing task's.
     */
    task?: string;
    /**
     * Optional container spelling: [a-z][a-z0-9-]*, at most 16 characters, no underscore or porelo- prefix.
     * Recorded at creation, alongside the project's short spelling; an existing task keeps its name.
     * Container creation currently retains the legacy name.
     */
    short?: string;
    /**
     * The name a person is shown for the task, given back as display by its row and by its running start. One line of
     * 1 to 100 characters, counted as code points, without control characters and without the separators U+2028 and
     * U+2029. Any other is refused as InvalidParameter naming display, before anything is made, in a dry run too; it is
     * never cut. It need not be unique, no call takes it, and no name, key, certificate or right comes from it. A
     * start that brings back a task keeps the one the task has, or none. Default: none. Not offered through a task's
     * MCP start.
     */
    @extension("x-porelo-task", "false a task could show the person another one under a name they trust")
    display?: string;
    /** Project NAME, as Projects.name gives it. REQUIRED - there is no default directory any more. */
    project?: string;
    /**
     * Agent to run, by the name Agents reports. Default: the agent the project file names for the
     * repository (Repository.agent), else the one found signed in on this machine, else the only one
     * installed, or an error naming them all when that does not decide.
     */
    agent?: string;
    /**
     * Provider to route through; one named here is never replaced. Default, the same whether the agent is
     * named or not: the agent's own declared default when the vault holds its credential, else a provider
     * the agent can use whose credential the vault holds, else the declared default, or an error when it
     * declares none. A project file may name a repository's agent, never a provider.
     */
    provider?: string;
    /** Overrides the stored credential kind for this run. */
    @extension("x-porelo-function", "Vault")
    credentialType?: string;
    /**
     * Waits on this agent's running sign-in when its selected model credential is missing.
     * The wait has its own 30-minute limit, independent of minutes. Afterwards the vault is
     * re-checked for exactly the credential this start needs. A sign-in for another provider,
     * or one that stored nothing, leaves SignInNeeded; a locked vault answers VaultLocked.
     * Missing other credentials (forge, builds, other grants) never cause this wait.
     * Omitted or false refuses immediately. Not offered through a task's MCP start.
     */
    @extension("x-porelo-task", "false a task waits for no sign-in of the person's")
    @extension("x-porelo-function", "Agents")
    waitForSignIn?: boolean;
    /**
     * Stops and keeps the task when its session's shell exits normally. Omitted means false.
     * A detach or interrupt keeps it running. Refused with exitCode 64 beside rm. A start that
     * cannot record either choice ends with exitCode 70 and nothing started.
     * Not offered through a task's MCP start.
     */
    @extension("x-porelo-task", "false how a session ends is the person's choice")
    stopOnExit?: boolean;
    /**
     * Ends the session when its agent ends, with no shell left, and stops and keeps the task.
     * Implies stopOnExit. Omitted means false. Refused with exitCode 64 unless mode is AGENT; an
     * omitted mode is SHELL, or UNATTENDED with a prompt. Not offered through a task's MCP start.
     */
    @extension("x-porelo-task", "false how a session ends is the person's choice")
    endWithAgent?: boolean;
    /** Lifetime of the gate token. Default: 8. */
    @extension("x-porelo-function", "Gate")
    tokenHours?: int64;
    /** Upstream to gate against. Default: the project's own. */
    @extension("x-porelo-function", "Gate")
    upstream?: string;
    /**
     * Which of the project's repositories this task works on. REQUIRED, and there is no default.
     *
     * A project is a unit of work over one or more repositories, and a task works on exactly one of
     * them. The project's own repository - where project.yml and what the project is run by live - is
     * one of the choices, and is how an agent gets a task for planning. Project.repositories lists
     * what to offer, its own first.
     *
     * Not defaulted even when a project has exactly one. A default would be paid for later and
     * somewhere else: a project that grew a second repository would silently change what an existing
     * call does. Omitting it is refused, and the refusal names what there is to choose from.
     */
    repository?: string;
    /**
     * Credentials this task holds beyond the agent's own and the project's: a vault entry's name to the
     * destination or provider it is for. They add to the project's and cannot point one of its elsewhere.
     * Each reaches the task as PORELO_TOKEN_<ENTRY> and PORELO_URL_<ENTRY>, a token worthless anywhere else.
     */
    @extension("x-porelo-function", "Vault")
    credentials?: Record<string>;
    /**
     * Values for what project.yml declares under 'parameters:', by name. Each is checked against its
     * declaration before anything is made, a declared default fills one left out, and the task records each
     * with the origin the client gives ("client" when it gives none). Refused when a value is not allowed, names
     * nothing declared, or a required one is missing: CanStart answers PARAMETER_REFUSED. A task brought back keeps
     * the values it was made with and refuses new ones.
     * A parameter declared with list: true takes 1 to 16 values; any other exactly one. The task sees a list
     * parameter as one variable whose values are joined by a newline, in their order, and its guide names one
     * line per value.
     */
    @extension("x-porelo-function", "Projects")
    parameters?: Record<ParameterValue>;
    /**
     * The task's branch at the forge, named outright: what an online task's push arrives as, and where a
     * guarded task's approval goes by default in a project with a branch block. Omitted, project.yml's
     * branch.template makes it (porelo/<task> without one), but for an online start from a checkout: that takes the
     * branch the checkout is on, unless it is on none or on the repository's default branch. It must match
     * branch.pattern; CanStart answers BRANCH_REFUSED for one that does not. Settled at the start and kept: a task
     * brought back keeps it.
     */
    @extension("x-porelo-function", "Gate")
    branch?: string;
    /**
     * Makes this one task online: what it pushes, and each comment it signed with its certified key, goes on to the
     * central forge at once, with no approval; a comment no certified key signed is held all the same. The forge is the one the checkout's own files configure, else the checkout's origin; CanStart's target names it before
     * anything is made. Absent or false the task is guarded, in 'default'; a project's file decides for its own tasks. Its
     * class is recorded: a task brought back keeps it and refuses online beside its name. What cannot be online is refused
     * with reason "online_refused", as ONLINE_REFUSED says. Not offered through a task's MCP start.
     */
    @extension("x-porelo-task", "false whether work goes out unread is the person's choice")
    @extension("x-porelo-function", "Gate")
    online?: boolean;
    /**
     * Starting branch; a remote caller supplies its local checkout branch explicitly.
     * Otherwise base_branch in project.yml, then the repository default. A resume keeps its base.
     */
    @extension("x-porelo-function", "Gate")
    from?: string;
    /**
     * Starts on work another task of this project landed in the same repository, in place of a branch. Only a landed
     * record is taken: work still waiting at the gate, a free commit, or a task that landed nothing in this repository
     * is refused with exitCode 64 before anything is made, and so is fromLanded beside from, upstream, noGate,
     * allRepositories, readOnly, sources or a place at another task's work. The task named is readable as if it stood in
     * readLanded, so its later work can be fetched. The gate keeps the base for the task's life, whatever becomes of the
     * task named, and its review shows its own commits against it. A resume keeps its base and takes no new one. Not
     * offered through a task's MCP start.
     */
    @extension("x-porelo-function", "Gate")
    fromLanded?: LandedBase;
    /**
     * Goes on in an open pull request of this task's repository whose own task is gone, by its address as Place.pullRequest
     * takes one: the task works on that pull request's branch, starts from its head, and what it passes on goes to that same
     * branch, so no second pull request is made. Checked before anything is made: one that is merged or closed is refused
     * with reason "pull_request_ended", one whose branch no longer stands at the head its forge answered with
     * "pull_request_moved", and one whose branch a task of this machine still holds, a stopped one included, with
     * "branch_taken". One of another repository, from a fork, whose forge does not say its branch or that branch's owner, on
     * the repository's default branch, or on a branch branch.pattern does not match is refused with exitCode 64. So are
     * every pull request of a repository made of subtrees, whose sources have branches of their own, and
     * goesOnIn in 'default' or beside online, from, fromLanded, branch, upstream, noGate, allRepositories, readOnly, sources,
     * checkout or a place at another task's work. An address that is none is InvalidParameter; a forge that is not known or
     * cannot be read is UnknownForge, NoSuchPullRequest or PlaceUnreadable, as for a place. A task brought back keeps its
     * branch and takes no new one. Not offered through a task's MCP start.
     */
    @extension("x-porelo-function", "Gate")
    goesOnIn?: string;
    /**
     * Runs with no workspace and no git gate: the agent gets an empty directory and can commit
     * nowhere. On a daemon that does not offer Gate, a start without it is refused as InvalidParameter naming noGate,
     * unless it is readOnly or allRepositories, which have no gate.
     */
    noGate?: boolean;
    /**
     * Gives the task every repository of the project to read, the project's own among them, instead
     * of one to work on: each at its main as this machine takes it, under /workspace/<repository>/,
     * read only and without .git, and never what tasks pushed for review. No gate and no push target;
     * its end asks nothing about work: without rm it is stopped and kept, with its Result, until it is
     * removed; with rm it is removed. Its agent, image and egress are the
     * project's own repository's, which is the task's 'repository'. A repository that cannot be read
     * is named among the output lines and left out; none readable refuses the start (exitCode 69).
     * Refused with exitCode 64 beside repository, branch, from, noGate or upstream. Unnamed, the task
     * is named "all", or the next free one. Not offered through a task's MCP start. An existing task
     * is brought back only as the kind it was made: allRepositories for a task on one repository, or
     * repository or noGate for one that reads them all, is refused with exitCode 64. A prompt run
     * ends it the same way, whatever its exit.
     */
    @extension("x-porelo-task", "false a task is not offered every repository of the project")
    @extension("x-porelo-function", "Projects")
    allRepositories?: boolean;
    /**
     * Gives the task its one repository to read instead of to work on: that repository alone, at its
     * main as this machine takes it, under /workspace/<repository>/, read only and without .git, and
     * never what tasks pushed for review. Its agent, image and egress are that repository's, as for a
     * task that works on it; 'repository' names it and is required as it is without readOnly. No gate
     * and no push target; its end asks nothing about work: without rm it is stopped and kept, with
     * its Result, until it is removed; with rm it is removed. The repository not readable here
     * refuses the start (exitCode 69). Refused with exitCode 64 beside allRepositories, branch, from,
     * noGate or upstream ("--read-only works on one repository read only and with no gate, so it
     * takes no <options>"). An existing task is brought back only as the kind it was made: readOnly
     * for a task made otherwise, or allRepositories or noGate for one made readOnly, is refused with
     * exitCode 64. Not offered through a task's MCP start.
     */
    @extension("x-porelo-task", "false a task is not offered a start that only reads")
    @extension("x-porelo-function", "Projects")
    readOnly?: boolean;
    /**
     * The name of the one file the task hands back at its end: a file name, no directory, at most 255
     * bytes of UTF-8, no control character, never "." or "..". The task finds /run/porelo/result/
     * writable, and is told the name in its guide. At its end the host takes the file from there, at
     * most 1 MiB of UTF-8 text, and keeps it on this machine until the next start of the name; Result
     * answers it, and Task.result and AgentEnded.result say what was taken. A name that is no file's
     * is refused with exitCode 64 before anything is made. A task brought back keeps the name it was
     * made with: another is refused with exitCode 64.
     */
    result?: string;
    /**
     * Files the task is given to read, file name to UTF-8 text. Each name as 'result' takes one: a file name,
     * no directory, at most 255 bytes of UTF-8, no control character, never "." or "..". At most 16 files, each
     * at most 1 MiB of UTF-8, and all of them together, written as JSON, under 8 MiB
     * less 64 KiB, which is left for the rest of the Start: a caller keeps the prompt, parameters and
     * credentials within it. Otherwise refused with exitCode 64 before anything is made ("--given: <why>"), in
     * dryRun too. The host keeps them where only its account reads them and mounts them read only at
     * /run/porelo/given/, and the task's guide names them as the current text, newer than any copy under
     * /workspace/. Porelo itself never reads what they hold; screenGiven says whether the message filter does.
     * A task brought back keeps the files it was made with, and a start that brings it back with given is
     * refused with exitCode 64; a new task of the name has only its own. Not offered through a task's MCP start.
     */
    @extension("x-porelo-task", "false a task hands no files to another one")
    @extension("x-porelo-function", "TaskFiles")
    given?: Record<string>;
    /**
     * Whether each file of given is screened by the message filter before anything is made. Absent means true.
     * Screened, a file the filter withholds stops the start with reason "given_withheld" (exitCode 65), and one it
     * cannot judge, or a filter that cannot be reached, with reason "given_unscreened" (exitCode 69); either reply
     * carries givenRefused, the file's name, and its line names the file alone, never what it holds. Screened in
     * dryRun too. false hands every file over unread. Without given it changes nothing and is accepted. Not
     * offered through a task's MCP start.
     */
    @extension("x-porelo-function", "Messaging")
    screenGiven?: boolean;
    /** Does everything up to starting the container, then stops and reports. Nothing is created. */
    dryRun?: boolean;
    /** What to do with a blocked connection: prompt, allow, deny or off. Default: "prompt". */
    @extension("x-porelo-function", "Egress")
    clearance?: string;
    /**
     * Removes the container when the session ends. Default: false.
     *
     * REPLACES 'keep', whose default was the other way round: the command a person reaches for first
     * removed what it had just made, which is how an operator lost a task by typing the obvious
     * thing. Keeping is the safe default; throwing away is the deliberate one.
     */
    rm?: boolean;
    /**
     * Unused: accepted and ignored, so a client that sends it keeps working. Start answers when its
     * start has ended either way.
     */
    now?: boolean;
    /**
     * How somebody is meant to be involved, recorded on the task and answered by List and Watch.
     * Default: UNATTENDED when a prompt is given, SHELL otherwise - so a caller that gives a prompt
     * need not repeat itself, and one that gives neither gets the honest answer for a container
     * nobody is attached to.
     */
    mode?: Mode;
    /**
     * Starts the task with no agent and no right: no agent is selected, no agent files, provider credential,
     * provider proxy or phantom token are made, and the task has no MCP endpoint, whatever the project file says.
     * At another task's waiting push it gets the project's services (egress, repository broker, host services)
     * and no credential. Recorded on the task (Task.noAgent); no agent can ever be started in it, which is refused
     * as NoAgent. With it, agent, provider, credentialType, prompt, model, effort, subagents, maxTurns, result,
     * tokenHours, credentials, waiting for a sign-in, ending the session with its agent, a non-empty rights and a mode other than SHELL are refused
     * with exitCode 64 before anything is made; rights is then none. Omitted means false. Not offered through a task's MCP start.
     */
    noAgent?: boolean;
    /**
     * What an unattended task is asked to do. Recorded on the task and kept after it finishes.
     *
     * Giving one makes this call RUN the agent, not merely start the container: the call lasts as
     * long as the run does, and on a stream the agent's own output arrives as it is produced. The
     * exit code in the reply is then the agent's. Without a prompt the container comes up and the
     * call returns, as it always did. With mode AGENT the prompt runs nothing: the call returns once
     * the task stands, and the agent's attended session, when it first starts, takes the prompt as
     * its first turn and then waits for the person. An agent that cannot take one is refused with 64.
     */
    prompt?: string;
    /**
     * Starts a new attended task's agent session at once, with nobody attached, in the task's own
     * screen, as a first attach would: the prompt is its first turn, no time limit applies, and the
     * session stays up for a person to attach to and for Tell to wake. The call answers once the
     * session stands; a session that cannot be started (its agent's binary refused, its effort no
     * longer taken, the screen not started) ends it with that reason, the task kept running and the
     * prompt kept for the next attach. Taken only with mode AGENT: true with any other mode, an
     * omitted one included, is refused with exitCode 64 before anything is made. A task that exists
     * is brought back without it. Omitted means false.
     */
    openSession?: boolean;
    /**
     * Model to ask the agent for, one word. Omitted, the repository's porelo.yml's for the task's
     * provider, else project.yml's (providers.<provider>.model), else the agent's own default. A model
     * for an agent that declares no model flag, a model that is not one word, and through a task's
     * MCP endpoint one its mcp.agents does not allow, whichever file named it, are refused with
     * exitCode 2 before anything is made. A task brought back keeps the model it was made with.
     * A client leaves this out to take the default when the person did not choose a model. Sending
     * even that same model explicitly records modelFrom as "start", rather than its file's source.
     */
    `model`?: string;
    /**
     * Reasoning effort to start the agent with: one of the values its Agent entry lists in efforts,
     * handed to it as its definition says. Absent, nothing is passed and the agent runs on its own;
     * "no effort" has no other spelling. A value the agent does not list, or any for an agent that
     * lists none, is refused with exitCode 64 before anything is made. A task brought back keeps the
     * effort it was made with: the same is taken, another is refused with exitCode 64. A client marks
     * a proposed effort only where the chosen agent lists it.
     */
    effort?: string;
    /** Turn limit, when the agent declares one. Only for a run: an attended task's session has none. */
    maxTurns?: int64;
    /**
     * The most subagents the agent may run at the same time inside the task; 0 for none. Default: the
     * project file's limits.subagents, else 0. A number the agent's definition says it cannot enforce
     * is refused with exitCode 64 before anything is made, and so is anything but a whole number from
     * 0 to 2147483647 (a fraction, a string, a boolean); CanStart answers SUBAGENTS_REFUSED for the
     * project file's number. A task brought back keeps its number and hands it to its agent again: the
     * same number is taken, another is refused with exitCode 64.
     */
    subagents?: int64;
    /**
     * How long the agent may run, in minutes. Default: 30. On expiry Porelo stops the task as a stop
     * does, ending its agent in the container, and keeps what it produced - the exit code is 124, the
     * log holds what it managed to say, and List's agentEnded says limit: true. The limit holds when
     * porelod restarts during the run: at its start and once a minute, porelod ends a run whose
     * minutes passed while no process waited on it any more. Only for a run: an
     * attended task's session lasts as long as the person keeps it. Anything but a whole number from 1
     * to 2147483647 (0, a negative number, a fraction, a string, a boolean) is refused with exitCode 64
     * before anything is made, in the command line's words; only an absent one takes the default.
     */
    minutes?: int64;
    /**
     * A key of the caller's own, kept with the task from its creation and given back on its row by List
     * and Watch as callerKey, so a caller that restarts finds every task it started. Opaque to porelo:
     * it is never shown as a caption, Label never changes it, and a start that brings back an existing
     * task keeps the key that task was created with. At most 200 characters and no control characters,
     * else InvalidParameter. Default: none.
     *
     * A key names one task for ever: per project, a start with a key that a task has or had, running,
     * ended or removed (as long as the project's records are kept), makes nothing and is refused
     * CallerKeyUsed naming that task. A start that brings that same task back by its name keeps its key
     * and is never refused for it. A start that made nothing frees its key. The key proves nothing about
     * its caller, and a task's endpoint cannot give one (ParameterNotAllowed).
     */
    callerKey?: string;
    /**
     * The purpose of a key the person certified ahead (KeyStock, CertifyStock): the start takes the oldest
     * key of exactly this purpose from the project's stock whose release covers the start, that key names
     * the task, and the task starts certified with no ssh agent asked, attended or not, with a workspace or
     * without one. A start with allRepositories needs a key released for the whole project; every other
     * start, with a workspace, readOnly or noGate, a key whose repositories hold the repository the start
     * is settled on, by its key in the project file (the project's own for noGate naming none); a key
     * certified before releases covers every start until it ends. It needs callerKey and no task name.
     * The stock is looked at first: with keys left and none released for the start, it is refused
     * NotReleased; with no key left, or only ones other starts took, NoCertifiedKey. Both make nothing,
     * reserve no name, spend no key and leave the caller's key unclaimed. A key found, the caller key is
     * claimed before it is drawn, so a start refused CallerKeyUsed draws nothing. A start refused before its container
     * gives its key back; after that the key is spent. A task's endpoint cannot give it
     * (ParameterNotAllowed). Default: none, and the start certifies as before.
     */
    @extension("x-porelo-function", "TaskCertificates")
    certifiedAhead?: string;
    /**
     * Says that the task's work is meant to end with the time its key was released for, as an analysis's is; its row
     * says so in certificateMeantToEnd. It changes no certificate, no end and no right. true without certifiedAhead
     * is refused as InvalidParameter naming certificateMeantToEnd, before anything is made, since such a task has no
     * released time. Omitted means false. Not offered through a task's MCP start.
     */
    @extension("x-porelo-task", "false a task draws no key from a stock")
    @extension("x-porelo-function", "TaskCertificates")
    certificateMeantToEnd?: boolean;
    /**
     * The conversation of its project the task is put into, [a-z][a-z0-9-]{0,47}: any other name is refused with
     * exitCode 64 before anything is made. Kept with the task: one brought back keeps it, and naming another is
     * refused with exitCode 64. Absent, the task is in none. Not offered through a task's MCP start.
     */
    @extension("x-porelo-task", "false who takes part in a conversation is the person's choice")
    @extension("x-porelo-function", "Messaging")
    conversation?: string;
    /**
     * Asks the person's own computer for the task's certificate, on a stream only: one continuing reply
     * may carry certify, answered by Certify on another connection. An interface sends it for a machine
     * that is not its own, as a host starts no task uncertified and holds no person's agent.
     * A start in default on a machine that is no host asks nothing, as nothing there needs a certificate.
     */
    @extension("x-porelo-function", "TaskCertificates")
    certify?: boolean;
    /**
     * Streams each step as its own reply, carrying step and no line. Default false: the stream is lines only, as before.
     */
    steps?: boolean;
    /**
     * The rights the run holds, actions and judgments in one list. Absent takes the default set, push and
     * reply, for own work alone; with readOnly, allRepositories or noGate absent is the empty set, and push
     * named there is refused as StartRuleBroken with the rule pushWithoutOwnWork. An empty list is a start
     * holding no right and never becomes the default set. A start from a checkout in 'default' at a pull request may name
     * push, whoever wrote it. Guarded, its commits go into the checkout, on the target's branch, once approved, also for a pull
     * request from a fork. Online, they go to the pull request's branch at once, only over the head the task started from
     * or what this gate put there; one from a fork, from the repository's default branch, or whose branch the forge does not say, is then refused
     * as StartRuleBroken with the rule foreignWorkLeadsOut. Every other limit of a task at another's work stays: no
     * project services, no added credentials, no tool grants and no clearance of allow or off. Anywhere else at another's
     * work, in a named project too, push is refused with that rule. A start whose
     * place is another task's work has no default: absent there is refused as StartRuleBroken with the rule
     * foreignWorkNamesNoRights. A list that breaks one of Porelo's own start rules is refused as
     * StartRuleBroken before anything is made. A task brought back keeps its recorded parts when the start
     * names none; one naming other parts is refused as RightsChanged.
     */
    rights?: Right[];
    /**
     * What the task may call of the services the project file lists as signed and of the outside MCP servers it names.
     * Absent takes everything the project file releases, as it stands at the start; at a start through a task's own
     * endpoint absent takes the grant of the task that starts, so that task need not know its own. An empty list grants
     * nothing, in both cases, and never becomes either. At another task's unreviewed work absent grants nothing, and
     * a list that is not empty is refused as StartRuleBroken with the rule foreignWorkLeadsOut. What was taken is
     * recorded: a file that releases more later gives a task no more, one that releases less takes it away. A service or server the file does not list is refused
     * as StartRuleBroken with the rule serverNotListed, an entry the file does not release with toolNotReleased, and one
     * beyond the starting task's own grant with exceedsParent. A service named twice, or a pattern
     * that is no regular expression, is InvalidParameter naming toolGrants. A task brought
     * back keeps its recorded grant when the start names none; one naming another is refused as RightsChanged.
     * A daemon whose TaskControl is older than 1.3 does not judge it: ask Info before relying on it.
     */
    toolGrants?: ToolGrant[];
    /**
     * Tasks of the same project whose reviewed work this one may read, once it landed: its clone fetches
     * each one's landed refs as refs/remotes/origin/landed/<task>/<branch>, read only. Work still waiting
     * at the gate is shown only to a task whose place is exactly that push, never through this list.
     * Absent and empty both read none, though an empty list still asks for Gate. A name that is not a plain task name is refused with
     * InvalidParameter.
     */
    @extension("x-porelo-function", "Gate")
    readLanded?: string[];
    /**
     * Whether the task gets the project's services: its credentials, package repositories, host services
     * and egress, as one switch. Absent is true for own work, read only and no workspace. At another
     * task's work it is always off, and true there is refused as StartRuleBroken with the rule
     * foreignWorkLeadsOut.
     */
    @extension("x-porelo-function", "Projects")
    projectServices?: boolean;
    /**
     * Where the run works. Absent means the task's own gate push. A gate push or pull request of another
     * task of the same project makes the run's workspace that task's work, frozen at its head and read
     * only; no field of its own names that kind. In 'default' a start from a checkout takes a pull request of its origin's
     * repository, whose head is fetched from the forge, never from the checkout; there the right push lets the task commit
     * on top. One of another repository, or any for a checkout without an origin, is refused before a credential is
     * used. A pull request the forge does not know as NoSuchPullRequest; a
     * place that cannot be read as PlaceUnreadable. A further
     * run at the same place is a further Start of the same task: there is no round or sequence.
     * A task that is running answers as it does without a place.
     */
    @extension("x-porelo-function", "Gate")
    place?: Place;
    /**
     * The repositories of a new checkout, from the person's forges (project "default") or from the project's own. Each
     * is added with git subtree add --squash, in this order; the task then starts in that checkout as in one on disk. No
     * remote and no address of a source is left in it. Refused with exitCode 64 beside repository, upstream,
     * allRepositories, readOnly, noGate or from, and for a task that exists: continuing a task never changes its
     * sources. Not offered through a task's MCP start.
     */
    @extension("x-porelo-function", "Projects")
    sources?: ChosenSource[];
    /**
     * Where the new checkout is made; required with sources and refused with exitCode 64 without. A start that fails
     * before its task is made removes the checkout and leaves the folder as it was. Not offered through a task's MCP
     * start.
     */
    @extension("x-porelo-function", "Projects")
    checkout?: NewCheckout;
    /**
     * A directory of the machine the task runs on, by its absolute path, to be mounted into the task at
     * /porelo/exchange: the task and the person both read, change and delete what is in it. Porelo adds entries to the
     * directory's access list for it and never changes its owner; Remove takes them away again, unless another task
     * still uses the directory, and leaves everything in it. What is judged, changed and mounted is one and the same
     * directory, links in its path resolved, and the start is refused where that is not certain. A path that is not
     * absolute, an empty one too, is InvalidParameter naming hostDirectory. One that cannot be mounted, or whose
     * reminder was not accepted, is HostDirectoryRefused, before anything is made or changed. With dryRun it is judged
     * the same way, and nothing is changed, the access list neither.
     *
     * Porelo keeps it with the task, outside what the task can reach: a start that brings the task back leaves both
     * members out, mounts the same directory again and needs no new reminder; one that names either for a task that
     * exists is InvalidParameter naming it. Send it only to a daemon whose Describe names HostDirectory, since one
     * older than its members may pass over them. Default: none. Not offered through a task's MCP start, and refused at
     * a start asked on a task's own socket.
     */
    @extension("x-porelo-task", "false a directory of the host is the person's alone to open to a task")
    @extension("x-porelo-function", "HostDirectory")
    hostDirectory?: string;
    /**
     * True says that the person was reminded, for this directory of this machine and this start, and goes on: that it is
     * potentially insecure, since the task can read, change and delete everything in it, a program it leaves there runs
     * as the person when they use it, and Porelo changes the directory's access list. Left out or false beside hostDirectory, the start is HostDirectoryRefused with NOT_ACCEPTED. Without
     * hostDirectory it changes nothing. Never set by a client on its own. Not offered through a task's MCP start.
     */
    @extension("x-porelo-task", "false only the person accepts the reminder")
    @extension("x-porelo-function", "HostDirectory")
    hostDirectoryAccepted?: boolean;
    /**
     * The id of the CanStartAnswer.runtimeNotice the person was shown. A start that goes ahead records that notice as
     * said; an id that is not the one of this start's own notice records nothing and refuses nothing. Omitted, the
     * start goes ahead too, and the notice is left to be said.
     */
    @extension("x-porelo-task", "false a task could mark as said what the person was never shown")
    runtimeNoticeShown?: string;
}

/** The answer of Start. */
model StartAnswer {
    /** One line of output. Set on every continuing reply unless steps: true was requested. */
    line?: string;
    /** One step, on a streamed reply only with steps: true. A reply carries line or step, never both. */
    step?: StartStep;
    /**
     * What a certify: true start asks the person's computer to sign. Answer it by Certify. A reply
     * carrying it carries nothing else.
     */
    certify?: CertificateAsk;
    /** Every step, on the final reply when not streamed. Absent when streamed. */
    steps?: StartStep[];
    /** Container name of the started task. Set on the final reply, and only then. */
    container?: string;
    /** Starting branch and source, once settled; independent of the task forge branch. */
    baseBranch?: string;
    /**
     * CHECKOUT, FROM, PROJECT or DEFAULT; LANDED for a start with fromLanded, whose baseBranch is the branch the work
     * landed on; PULL_REQUEST for one with goesOnIn, whose baseBranch is the pull request's branch.
     */
    baseSource?: string;
    /**
     * The full commit the task really started from, on the final reply of a start that made a task with a gate, with
     * fromLanded or without. Absent where there is none, as in a repository that holds no commit yet.
     */
    baseCommit?: string;
    /**
     * With baseCommit on a start with fromLanded: how many commits the upstream's main branch holds that the landed work
     * lacks, asked of the upstream at this start. 0 says it lacks none. Nothing is refused or merged for it.
     */
    baseBehind?: int64;
    /**
     * Why baseBehind is not known, in words: the upstream could not be asked, or the project is offline. Set in its place.
     */
    baseBehindWhy?: string;
    /** What the launch returned. 0 is success. Set on the final reply. */
    exitCode?: int64;
    /**
     * Why the start ended without a task, or without bringing back the task it named, as one word; set
     * on the final reply of such a start and absent otherwise. It names the cause; action names what an
     * interface may offer for it, and the typed errors stay as they are. Each word comes with one exit
     * code, but "organization_refused", which comes with the organization's own:
     * "wrong_use" (64): the options, names or values given cannot go together or are not allowed.
     * "not_set_up" (69): this machine is not set up for tasks yet.
     * "project_refused" (2): the project file cannot be read, or the project refuses the start.
     * "central_behind" (69): a new task on a host needs central's newest main, and this copy is behind.
     * "settings_refused" (64): the repository's own settings or its image cannot be used.
     * "agent_refused" (2): the agent or provider asked for cannot run this start.
     * "machine_unsupported" (69): podman, OpenSSH or the commit hooks are below what a task needs, or the runtime the
     * project asks for cannot run a task here, as RUNTIME_UNAVAILABLE says; the output names it.
     * "tool_settings_refused" (69): the tool repositories cannot be matched to a credential or set up.
     * "name_taken" (64): another task already holds the container's name.
     * "caller_key_used" (65): a task of the project has or had the caller's key, and none is made.
     * "no_certified_key" (69): the project's stock holds no certified key of the start's purpose, and none is made.
     * "not_released" (69): the stock's keys of the start's purpose are released for other repositories, and none is made.
     * "leftover_not_deleted" (70): what an earlier start left under the name could not be deleted.
     * "vault_locked" (69): the vault is shut and the start needs it open.
     * "vault_needed" (77): the vault is shut and the task's messages or shell are not allowed without it.
     * "sign_in_needed" (69): the agent's provider needs a sign-in first.
     * "task_running" (65): the task is running, or its agent's run still goes.
     * "task_kept_as_made" (64): the task was made another way than this start asks, and stays so.
     * "task_of_another_project" (64): the task belongs to another project than the one named.
     * "parts_broken" (64): what the task may do, as it recorded it, breaks a rule of Porelo's own.
     * "rights_changed" (69): this start's parts or place are not the ones the task recorded.
     * "last_run_not_kept" (70): what the task's last run left could not be kept.
     * "last_run_just_ended" (75): the task's last run ended just now and how cannot be read yet.
     * "run_place_not_reached" (69): the task's workspace could not be moved to where its run begins.
     * "starts_held" (75): the account's unattended starts are held after a restart of the host; nothing was made.
     * "memory_short" (75): too little of the memory the host gives each person is free for one more task, or for
     * one brought back; nothing was made, and a later try can succeed.
     * "task_predates_restart" (69): the machine restarted since the task ran, and it cannot come back.
     * "helpers_not_up" (70): the task's helpers did not all come up.
     * "online_refused" (64): the task cannot be online, as ONLINE_REFUSED says; nothing was made.
     * "credential_refused" (69): a credential the task needs is missing, cannot be lent, or goes nowhere.
     * "host_never_met" (69): this machine has never met the host the repository is at.
     * "upstream_unreadable" (69): the repository's upstream cannot be read, and no mirror stands in.
     * "agent_missing" (69): no agent is installed to attach to or to run the prompt.
     * "agent_unavailable" (69): the task's agent cannot be chosen, asked or built.
     * "sources_refused" (65): a repository of the task's checkout cannot take part; SourcesRefused says which and why.
     * "checkout_refused" (64): the new checkout cannot be made at that place.
     * "branch_taken" (64): another task of this machine works on the task's branch, or an online task may not take it, as
     * BranchTaken says.
     * "earlier_work" (65): earlier work under the task's name waits at its gate.
     * "landed_moved" (65): the landed work fromLanded names is another commit than the one it pins; nothing was made.
     * "pull_request_ended" (65): the pull request goesOnIn names is merged or closed; nothing was made.
     * "pull_request_moved" (65): the branch of the pull request goesOnIn names is not at the head its forge answered;
     * nothing was made.
     * "secrets_found" (65): what the task would be given holds a secret.
     * "gate_not_open" (69): the task needs its gate, and the gate did not open.
     * "conversations_unreachable" (69): the task cannot take part in the conversation its start names.
     * "nothing_to_read" (69): no repository the task was to read could be read.
     * "host_refused" (65): the Porelo host refused the task.
     * "host_unreachable" (69): the Porelo host's helper could not be run.
     * "certification_refused" (65): the task would run without a certificate, and that is not allowed; for an online task
     * also that the person's ssh agent holds no Ed25519 key, as SIGNING_KEY_MISSING says.
     * "certificates_refused" (70): the certificates the task is handed cannot be read or placed.
     * "broker_down" (70): the credential broker the task asked for did not come up.
     * "mcp_missing" (69): the task's MCP endpoint needs something this machine does not have or reach.
     * "mcp_failed" (70): the task's MCP endpoint did not come up.
     * "profile_not_kept" (70): the session end chosen for the task cannot be recorded.
     * "command_failed" (70): a command the start ran failed.
     * "setup_failed" (70): a file or helper the task needs could not be set up.
     * "start_failed" (70): the start failed for a reason no other word names.
     * "no_prompt" (2): the task was started without a prompt, so its agent has nothing to run.
     * "binary_refused" (70): the agent's binary in the task cannot be trusted or checked.
     * "run_not_begun" (70): the run could not begin.
     * "effort_gone" (64): the task was started with an effort its agent no longer takes.
     * "container_gone" (69): the task's container is gone, so there is nothing to bring back.
     * "network_block_open" (69): a probe from inside the task, as its agent's user, reached what the network
     * block must keep out; no agent's session came up, and the output names what was reached.
     * "network_block_unreadable" (69): a probe from inside the task could not show the network block holding; no
     * agent's session came up, and the output says why.
     * "egress_rules_differ" (70): the egress rules loaded in the task are not the ones Porelo prepared, or could
     * not be compared with them; the task was stopped and kept, no agent's session came up, and the output names
     * each difference. 'porelo doctor' checks the machine, and the task's hooks.log holds the same lines.
     * "record_unreadable" (69): the task's record or the runtime's listing of it could not be read.
     * "given_withheld" (65): the message filter withheld a given file; givenRefused names it.
     * "given_unscreened" (69): a given file could not be screened: the filter could not judge it or could not be
     * reached; givenRefused names it.
     * "filter_being_taken_out" (75): the message filter is being taken out of this installation; nothing was made.
     * "forge_being_taken_out" (75): this host's forge is being taken out; nothing was made.
     * "gvisor_being_taken_out" (75): gVisor, which the project asks for, is being taken out of this machine; nothing
     * was made.
     * "conversation_being_taken_out" (75): a part of the installation the task's conversation needs is being taken
     * out, so the task was not enrolled in it.
     * "organization_refused" (64, 65, 66, 69, 70 or 78): the organization's project refused the start;
     * the output names the organization's word.
     * The command line's start also ends with these four, which this method never answers:
     * "task_not_chosen" (75): the checkout already has tasks of the project and nobody said which to go into.
     * "host_answer_unreadable" (69): a start on a host did not answer one started or refusal object alone.
     * "host_not_certified" (65): the host asked for a certificate this machine does not give.
     * "host_key_mismatch" (77): the host showed another ssh host key than the organization's card of it pins.
     * "start_stopped" (70): StopStart ended the start.
     * A client shows a word it does not know by itself; this list may grow.
     */
    reason?: string;
    /**
     * The name of the given file a screened start was refused for, on the final reply of a start whose reason is
     * given_withheld or given_unscreened; absent otherwise. Never anything the file holds.
     */
    givenRefused?: string;
    /**
     * Set on the final reply when a start without task took the repository's name followed by a number
     * because the name itself was held: "name my-first is held by the task my-first; this task is my-first-2".
     * The holder is "the task <name>", "a container of that name" or "a start reserving it". Absent when
     * the first name was free or the start named its task.
     */
    nameNote?: string;
    /** Everything that was printed, for a caller that did not ask to stream. Empty when it did. */
    output?: string[];
    /**
     * What it did, or the refusal it answered with. Set on the final reply: CREATE, RESUME or RERUN
     * for what it did; RUNNING, NEEDS_VAULT or PREDATES_RESTART for a refusal.
     *
     * A refusal is an ordinary reply, not an error, and carries container and exitCode like any
     * other - the exit code is the refusal's. NEEDS_VAULT in particular arrives this way, so an
     * interface can offer to unlock the vault rather than report a failure.
     */
    action?: StartAction;
    /**
     * How many recorded helpers were started, and how many the task is recorded as having had. Fewer
     * started than recorded is a partial start and an interface should say so. Absent when the task
     * was created rather than resumed - 0 of 0 would claim an answer to a question nobody asked.
     */
    helpersStarted?: int64;
    helpersRecorded?: int64;
    /** What went wrong per helper, for the ones that did not come back. */
    problems?: string[];
    /** Set when the image the container was built from has changed since it was created. */
    imageDrift?: string;
    /**
     * One line the run itself wrote, as its agent shows it, on a streamed reply while this start's own
     * run goes on: a start given a prompt, or one that runs an UNATTENDED task's agent again from its
     * inbox without one (action RESUME or RERUN). Apart from line, which is Porelo's own. A caller
     * that reads too slowly loses lines rather than holding the run; a last runLine then says how
     * many, and Logs has them all.
     */
    runLine?: string;
    /**
     * What this start's own run answered, on the final reply of a start that ran its agent, streamed
     * or not - given a prompt, or an UNATTENDED task's run from its inbox without one: the record its
     * agent declares as its last message, or else the run's last lines. At most 16 KiB of UTF-8, cut
     * at a code point. Absent when this call ran nothing: a refusal, a task found running, or a task
     * that is not UNATTENDED brought back without a prompt.
     */
    result?: string;
    /** ANSWER for the agent's own answer, LAST_LINES for the run's last lines in its stead. */
    resultKind?: string;
    /** Whether result was cut to fit. */
    resultCut?: boolean;
    /** The checkout this start made, on the final reply. */
    checkoutMade?: MadeCheckout;
    /** The sources the task works on, on the final reply; absent for a task on one repository without subtrees. */
    sources?: Subtree[];
}

/** The events of Start. */
@events
union StartEvents {
    more: StartAnswer,
    last: StartAnswer,
}

/**
 * Starts a task: creates one that is not there, or brings back one that is stopped.
 *
 * One verb, because the caller cannot know which case they are in - and pressing is not how
 * somebody should find out. That is what startAction on the listing is for. A task that is already
 * running is refused rather than started twice. One whose container is up but whose agent's run has
 * ended is run again (action RERUN, answered only when the agent ran).
 *
 * Asked for a stream it sends lines as they happen; steps: true adds step-only answers. An interface should show
 * them: building an image takes minutes, and showing nothing for that long is indistinguishable
 * from having hung. Start answers when its start has ended, "now" given or not; meanwhile the task is
 * in List and Watch with its phase set, and Tail reads the output.
 *
 * On a host, a start that creates a task first has the host follow central once ('porelo host follow') and is
 * refused with exitCode 69, reason "central_behind", before anything is made unless the host's copy of the
 * repository then holds central's main: a copy behind central that the follow could not move (a change of its
 * workflows), one that diverged from it, or a standing that cannot be read. Its line names the way back. A task
 * brought back is not asked, and neither is a guarded start from a checkout in 'default', which uses nothing of the
 * host's copy. CanStart does not ask the host to follow and does not answer this.
 *
 * The task outlives this call and this connection either way. Closing the socket mid-build does not
 * cancel it; List shows it afterwards.
 */
@post
@route("/TaskControl/Start")
@extension("x-porelo-function", "TaskControl")
@extension("x-porelo-stream", "asked")
@extension("x-mcp", true)
op Start(@body request: StartRequest): StartAnswer | SSEStream<StartEvents> | Errors;

/** The request of CheckoutPullRequests. */
model CheckoutPullRequestsRequest {
    /** The checkout's path on this machine; one that is not absolute is InvalidParameter. */
    checkout: string;
    /** The branch the pull requests are open from; "" is InvalidParameter. */
    branch: string;
    /** From the previous answer's cursor; absent for the first page. */
    cursor?: string;
}

/** The answer of CheckoutPullRequests. */
model CheckoutPullRequestsAnswer {
    /** Newest first, as the forge gives them; may be empty although cursor names a further page. */
    pullRequests: CheckoutPullRequest[];
    /** The next page's cursor; absent on the last page. */
    cursor?: string;
}

/** One open pull request from a branch of a checkout's repository. */
model CheckoutPullRequest {
    /** Its number at the forge. */
    number: int64;
    /** Its https address, which StartReview takes. */
    url: string;
    /** Its title as the forge has it; may be "". */
    title: string;
    /** The branch it goes into; absent where the forge does not say. */
    target?: string;
    /**
     * The task of this checkout that reviews it, such as "review-128"; absent when none does. Where several do, the one
     * whose agent works now, else the newest; StartReview then answers SeveralReviews.
     */
    task?: string;
    /** Whether the agent of task works now, so that StartReview is refused; false without task. */
    working: boolean;
}

/**
 * The pull requests open from a branch of a checkout's own repository, in pages. The forge is asked for every open one of
 * the repository, and the branch's own are picked out, so a page may be empty and still name a further one: that none is
 * open is known only once cursor is absent, and is an ordinary answer. One from a fork, or whose owner the forge does not
 * say, is left out. Reads alone; the forge is asked with the person's credential.
 *
 * A forge this machine does not know is UnknownForge, a missing credential PlaceUnreadable with MissingForgeToken, a forge
 * that does not answer PlaceUnreadable with Unreachable, and a shut vault VaultLocked.
 */
@post
@route("/TaskControl/CheckoutPullRequests")
@extension("x-porelo-function", "TaskControl")
@extension("x-porelo-since", 11)
@extension("x-mcp", "false spends the person's forge identity on a checkout of theirs")
op CheckoutPullRequests(@body request: CheckoutPullRequestsRequest): CheckoutPullRequestsAnswer | Errors;

/** The request of StartReview. */
model StartReviewRequest {
    /** The checkout's path on this machine; one that is not absolute is InvalidParameter. */
    checkout: string;
    /** The pull request's address, exactly as CheckoutPullRequest.url gave it. */
    url: string;
    /**
     * The agent that reviews, by the name Agents reports. May be left out where one is installed; left out
     * where several are, it is AgentNotNamed.
     */
    agent?: string;
    /** What the person adds to the prompt every review is given. */
    text?: string;
    /** As Start's certify: asks the person's own computer for the task's certificate, on a stream only. */
    certify?: boolean;
    /**
     * Whether the review is online; absent or false is guarded, also where the task that reviews the pull request is
     * online. A task that runs again keeps its class, so one that is online is named with true every time; the other class
     * is ReviewKeepsClass.
     */
    online?: boolean;
}

/** The answer of StartReview. */
model StartReviewAnswer {
    /** The review's task, on every reply. */
    task: string;
    /** What Start answers with steps: true. */
    start: StartAnswer;
}

/** The events of StartReview. */
@events
union StartReviewEvents {
    more: StartReviewAnswer,
    last: StartReviewAnswer,
}

/**
 * Has an agent review one open pull request of a checkout's repository, in a task of 'default'. The task of this checkout
 * that reviews it already runs again; otherwise one is made, named review-<number> or the next free name after it. The
 * checkout is added to 'default' when it is not in it yet.
 *
 * The review is guarded or online, as online says:
 * - guarded: its comments wait for release, a change of code for approval. A new one has the rights reply, openThreads and
 *   push.
 * - online: a comment signed with the task's key goes out at once, an unsigned one waits for release, and the agent may
 *   change no code. A new one has the rights reply and openThreads.
 *
 * A task that runs again keeps its rights and its class. It runs only when online names that class; otherwise it is
 * ReviewKeepsClass, in both directions, and nothing was made.
 *
 * CanStart answers for a new review with the checkout, the pull request as place, the rights of its class, and online for
 * an online one; for a guarded one that runs again with its name and without rights. It does not answer ReviewWorking,
 * ReviewKeepsClass or SeveralReviews. An online review needs the person's key, a new one and one that runs again: without
 * it CanStart answers SIGNING_KEY_MISSING with addKeyCommand, and the start ends with reason certification_refused before
 * anything is made. CanStart refuses online beside the name of a task that is there, so for an online one that runs again
 * it is asked as for a new one: SIGNING_KEY_MISSING then holds for it too, while any other answer is about a new review and
 * says nothing sure of this one.
 *
 * It lasts as long as the agent's run and outlives this call, as a Start with a prompt does. Whatever refuses it before
 * the start is an error, and nothing was made; what the start itself refuses is a final reply whose start carries reason
 * and exitCode. A first start in the checkout is asked and confirmed before, by FirstStart and ConfirmFirstStart. One of
 * another repository is PlaceUnreadable with NotInProject, one the forge does not know NoSuchPullRequest.
 *
 * A forge this machine does not know is UnknownForge, a missing credential PlaceUnreadable with MissingForgeToken, a forge
 * that does not answer PlaceUnreadable with Unreachable, and a shut vault VaultLocked.
 * Several tasks that review it are SeveralReviews, also while the agent of one works; ReviewWorking is for the only one.
 */
@post
@route("/TaskControl/StartReview")
@extension("x-porelo-function", "TaskControl")
@extension("x-porelo-since", 11)
@extension("x-porelo-stream", "asked")
@extension("x-mcp", "false the person's own start, with their forge identity")
op StartReview(@body request: StartReviewRequest): StartReviewAnswer | SSEStream<StartReviewEvents> | Errors;

/** The folder is no checkout of a repository, or is not there. */
@error
@extension("x-porelo-kind", "invalid")
model NotACheckout {
    @statusCode _: 422;
    error: "NotACheckout";
    parameters: {
        /** The path as it was given. */
        checkout: string;
        /** For a person. */
        detail: string;
    };
}

/** The forge refused the person's credential: expired, revoked, wrong, or without the scope it needs. */
@error
@extension("x-porelo-kind", "refused")
model ForgeCredentialRefused {
    @statusCode _: 403;
    error: "ForgeCredentialRefused";
    parameters: {
        /** The forge's host. */
        host: string;
        /** For a person. */
        detail: string;
    };
}

/** The forge limits how often it is asked; retryAfter is in seconds, absent when it did not say. */
@error
@extension("x-porelo-kind", "unavailable")
model ForgeRateLimited {
    @statusCode _: 503;
    error: "ForgeRateLimited";
    parameters: {
        /** The forge's host. */
        host: string;
        /** Seconds until it may be asked again. */
        retryAfter?: int64;
        /** For a person. */
        detail: string;
    };
}

/** The cursor is not known, or no longer. Ask again from the first page. */
@error
@extension("x-porelo-kind", "invalid")
model PageCursorRefused {
    @statusCode _: 422;
    error: "PageCursorRefused";
    parameters: {
        /** For a person. */
        detail: string;
    };
}

/** The pull request is merged or closed; nothing was made. */
@error
@extension("x-porelo-kind", "conflict")
model PullRequestEnded {
    @statusCode _: 409;
    error: "PullRequestEnded";
    parameters: {
        /** The pull request's address. */
        url: string;
        /** For a person. */
        detail: string;
    };
}

/** The agent of the task that reviews the pull request works now; nothing was started. */
@error
@extension("x-porelo-kind", "conflict")
model ReviewWorking {
    @statusCode _: 409;
    error: "ReviewWorking";
    parameters: {
        /** The task's name. */
        task: string;
        /** For a person. */
        detail: string;
    };
}

/**
 * The task that reviews the pull request has another class than StartReview's online asks for, and a task keeps its class;
 * nothing was made or started. Naming its class runs it again, where securityClass has one; a review of the other class
 * needs it removed first.
 */
@error
@extension("x-porelo-kind", "conflict")
model ReviewKeepsClass {
    @statusCode _: 409;
    error: "ReviewKeepsClass";
    parameters: {
        /** The task's name. */
        task: string;
        /**
         * The class it has: guarded or online, or "" when it cannot be read. A task without a readable class runs again
         * under neither value of online.
         */
        securityClass: string;
        /** For a person. */
        detail: string;
    };
}

/** Several tasks of the checkout review the pull request; nothing was started. All but one have to be removed first. */
@error
@extension("x-porelo-kind", "conflict")
model SeveralReviews {
    @statusCode _: 409;
    error: "SeveralReviews";
    parameters: {
        /** The pull request's address. */
        url: string;
        /** The tasks' names. */
        tasks: string[];
        /** For a person. */
        detail: string;
    };
}

/** Several agents are installed and none was named; nothing was made. */
@error
@extension("x-porelo-kind", "invalid")
model AgentNotNamed {
    @statusCode _: 422;
    error: "AgentNotNamed";
    parameters: {
        /** Their names, as Agents reports them. */
        agents: string[];
        /** For a person. */
        detail: string;
    };
}

/** What a start asks a person's computer to certify: the key of the one principal, until the end. */
model CertificateAsk {
    /** The id of this one wait, for Certify. */
    start: string;
    /** The task's public key, ssh-ed25519 AAAA... */
    key: string;
    /** The one principal the certificate names, task:<project>:<task>. */
    principal: string;
    /** The certificate's key id. */
    key_id: string;
    /** When it ends, ISO-8601 in UTC. */
    valid_before: string;
    /**
     * The keys that may certify, as TaskCertificates says whose they are; empty for a task with no project, which its
     * starter's key certifies.
     */
    certifiers: string[];
}

/** The request of Stop. */
model StopRequest {
    /** Container name. */
    task: string;
}

/** The answer of Stop. */
model StopAnswer {
    outcome: Outcome;
    /** How many helper processes were stopped. */
    helpers: int64;
    /** The names of what is still alive afterwards: helpers and the container. Worth showing when it is not empty. */
    surviving: string[];
    /** Why, in words, for an outcome that needs one. "" otherwise. */
    detail: string;
}

/**
 * Stops a task and the helpers Porelo started beside it.
 *
 * The container is stopped, NOT removed: its filesystem is the task's workspace, so removing it
 * would throw away the agent's work. Removal is Remove's decision, and asking for it here is what
 * purge used to do.
 *
 * On the way down it writes what the task holds, while that is still knowable - whoever removes it
 * later cannot ask the container itself.
 */
@post
@route("/TaskControl/Stop")
@extension("x-porelo-function", "TaskControl")
@extension("x-mcp", true)
op Stop(@body request: StopRequest): StopAnswer | Errors;

/** The request of StopStart. */
model StopStartRequest {
    /** The start, by its id in List or Watch. */
    id: string;
}

/** The answer of StopStart. */
model StopStartAnswer {
    outcome: StopStartOutcome;
    /** Why, in words, for NOT_STOPPED; "" otherwise. */
    detail: string;
}

/**
 * What became of a StopStart.
 *
 * - `STOPPED`: The start is ended, and it is in List no more.
 * - `ALREADY_OVER`: Nothing was under way by that id: the start succeeded, failed or was stopped before, or the id is
 *   unknown. A failed one stays in List.
 * - `NOT_STOPPED`: It could not be ended. detail says why, and the start is still in List.
 */
@extension("x-porelo-words", #["STOPPED", "ALREADY_OVER", "NOT_STOPPED"])
scalar StopStartOutcome extends string;

/**
 * Ends a start under way, whoever began it, before its container exists and after.
 *
 * What the start made for a new task is taken away. A task that was there before, brought back or run again, is
 * stopped and keeps its work. The call that began the start is answered with reason "start_stopped".
 *
 * Either the start is ended or it succeeds, never both: once its task is handed to its session or its run, this answers
 * ALREADY_OVER and touches nothing, and Stop ends the task. Not served on a task's own socket, which answers
 * MethodNotFound.
 */
@post
@route("/TaskControl/StopStart")
@extension("x-porelo-function", "TaskControl")
@extension("x-porelo-since", 14)
@extension("x-mcp", "false only the person's own programs stop a start")
op StopStart(@body request: StopStartRequest): StopStartAnswer | Errors;

/** The request of Remove. */
model RemoveRequest {
    /** Container name. */
    task: string;
    /** Push what it holds into the gate's mirror before removing it. */
    rescue?: boolean;
    /**
     * Remove it anyway: stops it if it is running, and discards work that never reached the gate.
     * One flag for both refusals, deliberately - it is the "I mean it" answer, and splitting it would
     * invite passing whichever one happens to unblock this run without reading the other.
     */
    force?: boolean;
}

/** The answer of Remove. */
model RemoveAnswer {
    outcome: Outcome;
    /** What it held, when that is why it was refused. "" otherwise. */
    work: string;
    /** Where rescued work was put. "" when none was. */
    rescuedRef: string;
    /** Whether the container was removed. */
    removed: boolean;
    /** Why, in words, for an outcome that needs one. "" otherwise. */
    detail: string;
    /**
     * How many paths the container had that its image did not - what the agent installed inside it,
     * which is destroyed with the container and has nowhere to arrive, unlike the workspace. Counted
     * only when it was removed, and zero otherwise. Show it beside the removal: nothing else records
     * that any of it existed. Absent when it was removed but the runtime could not count them: the
     * number is unknown, never zero.
     */
    discarded?: int64;
}

/**
 * Removes a task: its container, its state, and the workspace inside it.
 *
 * Refuses rather than destroys, in three ways, and an interface should render each as a question
 * rather than an error:
 *
 *   STILL_RUNNING   it is up. Stop it first, or pass force.
 *   HOLDS_WORK      it holds commits that never reached the gate. 'work' says what. Ask again with
 *                   rescue to push them into the mirror first, or force to discard them.
 *   NOTHING_KNOWS   nothing could say what it holds, so nothing was removed.
 *
 * The record NOTHING_KNOWS rests on is written by Stop. Where that record lives decides whether
 * this guard survives a restart of the machine; see the note on the runtime directory.
 */
@post
@route("/TaskControl/Remove")
@extension("x-porelo-function", "TaskControl")
@extension("x-mcp", "false removes what cannot be had back")
op Remove(@body request: RemoveRequest): RemoveAnswer | Errors;

/**
 * Why work could not start here, or that it could.
 *
 * New values may appear; render an unrecognised one rather than throwing, by the same rule as
 * every other enumeration here. The three that mean different ACTIONS are NO_PROVIDER_CHOSEN
 * (pick a provider), CREDENTIAL_MISSING (store a secret) and VAULT_LOCKED (unlock it) - showing
 * any of those as another is telling somebody to do the wrong thing.
 *
 * - `READY`: Nothing is in the way.
 * - `NO_PROJECT_FILE`: The project file is not there, or cannot be read.
 * - `BAD_TASK_NAME`: The task name is one Start would refuse: lowercase letters, digits and inner hyphens, not
 *   only digits, and 'porelo-<project>-<task>' at most 64 characters, which no shorter form of a
 *   new task's container name exceeds. 'detail' says which.
 * - `PARAMETER_REFUSED`: A value handed in is one project.yml's 'parameters:' does not allow, names no declaration, or a required
 *   one is missing. 'detail' names it and what is allowed. Answered in every mode: no value nothing allows
 *   reaches a task.
 * - `BRANCH_REFUSED`: The task's branch at the forge - named with 'branch', or made by project.yml's branch.template from
 *   the task's name and values - is not one branch.pattern accepts or git can name, or the template names
 *   a value the start does not give. 'detail' names the branch and the pattern.
 * - `NO_REPOSITORY_CHOSEN`: No repository was named and Start never picks one, not even for a project that has exactly
 *   one. Somebody chooses a REPOSITORY; Project.repositories lists them, its own first, and
 *   'detail' names them too. This is the outcome a start dialog turns into its required choice.
 * - `UNKNOWN_REPOSITORY`: A repository was named and the project has none of that name. 'detail' lists what it has.
 * - `UNKNOWN_HOST_KEY`: The chosen repository is reached over ssh at a host this machine never met. 'host' names it and
 *   'hostKeys' says what it offers now: a person confirms one with TrustHostKey
 *   against what its owner publishes, then asks again. Before, the start went ahead without a gate.
 * - `UPSTREAM_KEY_REFUSED`: The chosen repository's upstream was read as the gate's clone would read it, and could not be,
 *   with no mirror yet for the task to start from. Asked last, once everything else is ready, because
 *   it reaches the network. 'detail' says what was tried and ends with the command that fixes it.
 *   With a mirror there, the start goes on from it and Start prints why among its output lines:
 *   CanStart answers READY and does not ask the network. A successful read counts for 30 seconds,
 *   so a dialog that asks again while a person chooses does not reach the upstream each time; a
 *   refusal is never kept, so asking again after a fix sees it.
 *   The host refused what was offered: no key it accepts, or a token it does not. 'detail' names
 *   what was offered - nothing stored, or which vault entry.
 * - `UPSTREAM_NOT_FOUND`: The host answered and has no such repository, or none the credential may read.
 * - `UPSTREAM_UNREACHABLE`: Nothing answered: no route, no such name, a timeout of ten seconds.
 * - `UPSTREAM_UNREADABLE`: Anything else; 'detail' carries git's own last line.
 * - `NO_AGENT`: Nothing is installed to run. A task with no agent can still be started as a plain shell, so
 *   this is not "the machine is broken".
 * - `UNKNOWN_AGENT`: A name was given and nothing is installed under it.
 * - `SEVERAL_AGENTS`: Several are installed and none was named. Somebody chooses an agent.
 * - `NO_PROVIDER_CHOSEN`: The agent names no default provider and none was chosen. Somebody chooses a PROVIDER - not a
 *   secret, which is why this is not folded into CREDENTIAL_MISSING.
 * - `UNKNOWN_PROVIDER`: The provider asked for is not declared on this machine.
 * - `WRONG_DIALECT`: The provider is declared but does not serve the dialect this agent speaks.
 * - `UNKNOWN_TO_AGENT`: The agent speaks each provider's own wire format ('native') and lists the providers it knows,
 *   and the one asked for is not among them: it would be told only the name, and fail inside the
 *   task. 'detail' names the agent, the provider and the ones it knows.
 * - `VAULT_LOCKED`: The vault cannot be read, so this question cannot be answered yet. NOT a missing credential:
 *   the one thing that helps is unlocking, and telling somebody to store a secret they already
 *   have is the instruction that cannot help them.
 * - `CREDENTIAL_MISSING`: The vault is readable and holds nothing under the name this run would look for. 'credential'
 *   names it.
 * - `CREDENTIAL_UNUSABLE`: Something is stored and cannot be brokered - the wrong kind for this provider. 'detail' says
 *   what.
 * - `UNKNOWN_DESTINATION`: A credential the project or the run names is for a destination nobody declared here, or the run points
 *   one of the project's elsewhere. 'credential' names it; 'detail' says whether the project or the run
 *   named it. Start refuses the same case with NoSuchDestination, before anything is launched.
 * - `AUTHORIZATION_NEEDED`: A credential the project or the run names is one a person grants (oauth-device, oauth-code), and
 *   nobody has granted it. 'credential' names the entry; 'detail' gives the command that grants it, and
 *   Authorize is how an interface grants it. Start refuses an unattended or agent run for it; a shell
 *   starts with a warning. A grant that ended at the service is not seen here: it is found when spent.
 * - `HOST_SERVICES_NEED_A_GATE`: The start would have no gate (noGate), and the project declares host services, which a task
 *   reaches at the gate's address. 'detail' names them. Start refuses the same case before anything is
 *   created.
 * - `ALL_REPOSITORIES_REFUSED`: allRepositories was asked beside an option that names one repository or its gate: repository,
 *   branch or noGate. 'detail' names them, in the words Start refuses with (exitCode 64).
 * - `READ_ONLY_REFUSED`: readOnly was asked beside an option it cannot go with: allRepositories, branch, from, noGate or
 *   upstream.
 *   'detail' names them, in the words Start refuses with (exitCode 64).
 * - `LANDED_REFUSED`: fromLanded names work the task cannot start on: none that landed in this repository, several branches with none
 *   named, another commit than the one pinned, or an option it cannot go with. 'detail' says which, in the words
 *   Start refuses with (exitCode 64, or 65 for a commit that moved).
 * - `PULL_REQUEST_REFUSED`: goesOnIn names a pull request the task cannot go on in, or stands beside an option it cannot go with. 'detail' says
 *   why, in the words Start refuses with (exitCode 64, or 65 for one that ended or moved).
 * - `GIVEN_REFUSED`: given holds a name that is no file's, more than 16 files, one over 1 MiB, or more than one
 *   message carries. 'detail' says which, in the words Start refuses with (exitCode 64).
 * - `EFFORT_REFUSED`: effort names a value the agent does not list in its efforts, or the agent lists none. 'detail'
 *   names the agent and the values it takes, in the words Start refuses with (exitCode 64).
 * - `SUBAGENTS_REFUSED`: project.yml's limits.subagents, or the repository's, asks the agent for more subagents at the same
 *   time than its definition says it can enforce. 'detail' names the agent and where the number came
 *   from, in the words Start refuses with (exitCode 64).
 * - `MODEL_REFUSED`: The model the start would settle - the repository's porelo.yml's or project.yml's for the
 *   provider - is one the agent cannot take: its definition declares no model flag. 'detail' names
 *   the model and the file. Start refuses the same case before anything is created (exitCode 2).
 * - `SETTINGS_NOT_ALLOWED`: In 'default', the repository's porelo.yml, or the person's .porelo.yml beside it, sets something
 *   other than the project does, its image among it, and this machine has not allowed exactly that;
 *   or, in a project written on this machine, the repository's porelo.yml, which nobody signs, adds
 *   a base image, a line or a variable to the image that this machine has not allowed.
 *   settingsToAllow lists what is new, changed or removed since the last allowance (the first time,
 *   all of it); settingsHash names the whole state asked for now. AllowSettings with that hash allows
 *   it, and asking again answers READY until the files ask for something else. Start refuses the
 *   same case, and asks in a terminal.
 * - `SETTINGS_UNSIGNED`: In an organization's project, a commit that changed the repository's porelo.yml is not signed by
 *   a project admin or a developer with access to that repository. 'file' and 'commit' name it,
 *   'detail' says it in words; a history rewritten under the change this machine took last is refused
 *   the same way, with 'commit' "". Nothing here can allow it: a person signs with their own commit.
 * - `HOST_UNREAD`: /etc/porelo-host holds a host.yml the installation's kind cannot be read from (not root's alone,
 *   not YAML, or no installation local or host), or the directory's owner and mode cannot be read, so
 *   whether this machine is a host cannot be said; the directory without host.yml is no host. 'detail'
 *   names the file and why. Answered whatever else would be; Start refuses every start the same way
 *   (exitCode 65).
 * - `SOURCES_REFUSED`: A source - chosen, or a subtree of the repository's checkout - cannot take part. 'sources' says which and why.
 *   Start refuses the same case as SourcesRefused.
 * - `CHECKOUT_REFUSED`: The new checkout cannot be made where 'checkout' says. 'checkoutReason' says why. Start refuses the same case as
 *   CheckoutRefused.
 * - `MEMORY_SHORT`: On a host where each person has a memory bound, too little of it is free for one more task. 'detail' says how much
 *   the person may use, how much is in use and how much is free. Stopping a task helps. Wherever
 *   Start would refuse with reason memory_short (exitCode 75), this is answered before every other obstacle; what
 *   Start refuses before it looks at the memory, as with HOST_UNREAD, keeps its own answer.
 * - `RUNTIME_UNAVAILABLE`: The runtime the project asks for cannot run a task here: it is missing, unreadable, older than
 *   this Porelo accepts, not to be trusted or being taken out, or a task's bounds cannot be set under it. 'detail' says
 *   which, and the command that helps where one does.
 * - `ONLINE_REFUSED`: online was asked and the task cannot be online: its repository is not one of 'default', there is
 *   neither a configured central forge nor an origin, the task is brought back, the machine is a host with its own
 *   forge, or online stands beside noGate, readOnly or allRepositories. Also, for a guarded start too, when the
 *   checkout's own files set security_class. 'detail' says which, in the words Start refuses with (exitCode 64).
 * - `FORGE_CREDENTIAL_MISSING`: No credential of the person's answers what the task will need at its forge: PUSH for an
 *   online start, REVIEW for one at a pull request, both for one that is both, the first one missing named. A guarded
 *   start from a checkout at no pull request needs none, nor does a central repository that is a folder of this machine.
 *   missingForgeCredential says which and the command that helps. Read from this machine's records alone, so one missing
 *   for fetching alone does not hold a start back here. SIGNING_KEY_MISSING is answered before it. Start refuses
 *   the same case with reason credential_refused (exitCode 69).
 * - `SIGNING_KEY_MISSING`: An online start, and the person's ssh agent holds no Ed25519 key; a key of another type does not
 *   count. addKeyCommand adds one. Start refuses the same case with reason certification_refused (exitCode 65).
 */
@extension("x-porelo-words", #[
    "READY", "NO_PROJECT_FILE", "BAD_TASK_NAME", "PARAMETER_REFUSED", "BRANCH_REFUSED", "NO_REPOSITORY_CHOSEN",
    "UNKNOWN_REPOSITORY", "UNKNOWN_HOST_KEY", "UPSTREAM_KEY_REFUSED", "UPSTREAM_NOT_FOUND", "UPSTREAM_UNREACHABLE",
    "UPSTREAM_UNREADABLE", "NO_AGENT", "UNKNOWN_AGENT", "SEVERAL_AGENTS", "NO_PROVIDER_CHOSEN", "UNKNOWN_PROVIDER",
    "WRONG_DIALECT", "UNKNOWN_TO_AGENT", "VAULT_LOCKED", "CREDENTIAL_MISSING", "CREDENTIAL_UNUSABLE",
    "UNKNOWN_DESTINATION", "AUTHORIZATION_NEEDED", "HOST_SERVICES_NEED_A_GATE", "ALL_REPOSITORIES_REFUSED",
    "READ_ONLY_REFUSED", "LANDED_REFUSED", "PULL_REQUEST_REFUSED", "GIVEN_REFUSED", "EFFORT_REFUSED",
    "SUBAGENTS_REFUSED", "MODEL_REFUSED", "SETTINGS_NOT_ALLOWED", "SETTINGS_UNSIGNED", "HOST_UNREAD", "SOURCES_REFUSED",
    "CHECKOUT_REFUSED", "MEMORY_SHORT", "RUNTIME_UNAVAILABLE", "ONLINE_REFUSED", "FORGE_CREDENTIAL_MISSING",
    "SIGNING_KEY_MISSING",
])
scalar StartOutcome extends string;

/**
 * What a task needs a forge credential for.
 *
 * One of `FETCH`, `PUSH`, `REVIEW`.
 */
@extension("x-porelo-words", #["FETCH", "PUSH", "REVIEW"])
scalar ForgeNeed extends string;

/** The forge credential a start would need and this machine does not have. */
model MissingForgeCredential {
    need: ForgeNeed;
    /** The forge's address, without a credential. */
    address: string;
    /** The one command to run ON THAT MACHINE, as arguments; never a secret among them. */
    command: string[];
}

/** One setting a repository's porelo.yml asks for that this machine has not allowed. */
model SettingToAllow {
    /** Where it is, as a dotted path; a list entry as path[entry]: "egress.domains[repo.example.org]". */
    key: string;
    /** What it would be, as text to show. "" with removed. */
    value: string;
    /** What it was when last allowed, or what the project sets; "" when it is new. */
    was: string;
    /** Whether porelo.yml takes it away (null, "!entry" or "!*"). */
    removed: boolean;
}

/**
 * The request of CanStart.
 *
 * Its members belong to the functions they belong to in StartRequest, and are refused alike; with several, the first
 * in the order here.
 */
model CanStartRequest {
    /**
     * Project NAME, as Start takes it. Omitted, no project is checked - which is how an interface
     * asks about the machine before a project has been chosen. A name this machine does not have is
     * an ANSWER here (NO_PROJECT_FILE, naming what it does have), not an error.
     */
    project?: string;
    /**
     * Which of the project's repositories the task would be for, exactly as Start takes it.
     * Omitted with a project given, the answer is NO_REPOSITORY_CHOSEN - because that is what Start
     * would do. Pass noGate when the run would have no gate: such a run needs none, and one named is
     * still refused as Start refuses it, before anything about its agent.
     */
    repository?: string;
    /** Whether the run would have no workspace and no git gate, as Start takes it. On a daemon without Gate, a question without it is refused as Start is. */
    noGate?: boolean;
    /**
     * Whether the run would read every repository of the project, as Start takes it. Answered from the
     * options alone: beside repository, noGate or branch it is ALL_REPOSITORIES_REFUSED; otherwise no
     * repository needs naming, and the rest is answered as for a run without a gate. Whether each
     * repository can be read is not asked here, since that reaches every upstream: Start names each one
     * it cannot read, and refuses when it can read none.
     */
    @extension("x-porelo-function", "Projects")
    allRepositories?: boolean;
    /**
     * Whether the run would read its one repository, as Start takes it. Beside allRepositories, noGate
     * or branch, from or upstream it is READ_ONLY_REFUSED; otherwise the repository is named as for any
     * start (else NO_REPOSITORY_CHOSEN), and the rest is answered as for a run on it without a gate.
     */
    @extension("x-porelo-function", "Projects")
    readOnly?: boolean;
    /**
     * The files Start would be given, as it takes them; checked by the same rule, GIVEN_REFUSED
     * otherwise. Their text is not kept.
     */
    @extension("x-porelo-function", "TaskFiles")
    given?: Record<string>;
    /** The effort Start would be given, as it takes it; one the agent does not list is EFFORT_REFUSED. */
    effort?: string;
    /**
     * The task name Start would be given. Omitted, no name is checked. The length rule needs the
     * project, so without one only the characters are.
     */
    task?: string;
    /**
     * Optional container spelling: [a-z][a-z0-9-]*, at most 16 characters, no underscore or porelo- prefix.
     * Recorded at creation, alongside the project's short spelling; an existing task keeps its name.
     * Container creation currently retains the legacy name.
     */
    short?: string;
    /**
     * Whether the run would have no agent, as Start takes it. No agent, provider, sign-in or model is then asked for, and
     * agent and provider of the answer are "", as is credential but with UNKNOWN_DESTINATION, where it names the entry.
     * A model the project file names for a provider this machine does not know is still UNKNOWN_PROVIDER, and everything
     * else is checked as for any start. With it, agent, provider, credentialType, effort, a non-empty credentials and a
     * non-empty rights are refused as InvalidParameter naming the member, where Start answers exitCode 64. A credential
     * nobody has granted does not hold such a start back, since it is a shell. Omitted means false.
     */
    noAgent?: boolean;
    /**
     * Agent to run. Omitted, the agent the project file names for the repository, else the only one
     * installed.
     */
    agent?: string;
    /** Provider to route through. Omitted, the one Start would take. */
    provider?: string;
    /** Overrides the stored credential kind for this question, as Start takes it. */
    @extension("x-porelo-function", "Vault")
    credentialType?: string;
    /**
     * The credentials the run would add, as Start takes them. Each the project or the run names must be for a
     * destination declared here, or the answer is UNKNOWN_DESTINATION.
     */
    @extension("x-porelo-function", "Vault")
    credentials?: Record<string>;
    /**
     * The values Start would be handed, as it takes them. One the project's declaration does not allow is
     * PARAMETER_REFUSED.
     */
    @extension("x-porelo-function", "Projects")
    parameters?: Record<ParameterValue>;
    /**
     * The task's branch at the forge, named outright, as Start takes it. Omitted, the one Start
     * would settle. One its pattern refuses is BRANCH_REFUSED.
     */
    @extension("x-porelo-function", "Gate")
    branch?: string;
    /**
     * Whether the task would be online, as Start takes it. One that cannot be is ONLINE_REFUSED, and beside goesOnIn it is
     * PULL_REQUEST_REFUSED.
     */
    @extension("x-porelo-function", "Gate")
    online?: boolean;
    /** The explicit starting branch, as Start takes it; only checked, nothing started. */
    @extension("x-porelo-function", "Gate")
    from?: string;
    /**
     * The landed work the run would start on, as Start takes it; only checked, nothing started. One Start would refuse
     * is LANDED_REFUSED.
     */
    @extension("x-porelo-function", "Gate")
    fromLanded?: LandedBase;
    /**
     * The open pull request the run would go on in, as Start takes it; read at its forge, nothing started. One Start would
     * refuse is PULL_REQUEST_REFUSED; a forge that cannot be read is the same error as at Start.
     */
    @extension("x-porelo-function", "Gate")
    goesOnIn?: string;
    /** The upstream override, as Start takes it; only checked, nothing started. */
    @extension("x-porelo-function", "Gate")
    upstream?: string;
    /**
     * The run's rights, as Start takes them, push at a pull request in 'default' among them; refused by the same errors.
     */
    rights?: Right[];
    /**
     * What the run may call of the project's services and outside MCP servers, as Start takes it; absent and empty mean
     * what they mean there: absent takes everything the project file releases, or through a task's own endpoint the grant
     * of the task that asks, at another task's unreviewed work nothing, and an empty list grants nothing. Refused by the same errors, serverNotListed and
     * toolNotReleased before the repository, the agent or its credential is looked at. Without a project it is not judged.
     */
    toolGrants?: ToolGrant[];
    /** The tasks whose landed work the run would read, as Start takes them. */
    @extension("x-porelo-function", "Gate")
    readLanded?: string[];
    /** Whether the run would get the project's services, as Start takes it; refused by the same errors. */
    @extension("x-porelo-function", "Projects")
    projectServices?: boolean;
    /** Where the run would work, as Start takes it; refused by the same errors. */
    @extension("x-porelo-function", "Gate")
    place?: Place;
    /** The sources and the new checkout, as Start takes them; only checked, nothing made. */
    @extension("x-porelo-function", "Projects")
    sources?: ChosenSource[];
    @extension("x-porelo-function", "Projects")
    checkout?: NewCheckout;
}

/** What a person is told once before the first task that lacks these protections under this runtime. */
model RuntimeNotice {
    /** As Task.runtime, for the task this start would make. */
    runtime: TaskRuntime;
    /** As Task.lacks, for the task this start would make. */
    lacks: Protection[];
    /** What StartRequest.runtimeNoticeShown takes. Given by the daemon, never made by a client. */
    id: string;
}

/** The answer of CanStart. */
model CanStartAnswer {
    /**
     * Whether work could start. True exactly when outcome is READY, so branch on whichever suits -
     * but never infer the ACTION from this alone: three different things somebody has to do all
     * arrive as false.
     */
    ready: boolean;
    /**
     * Credentials missing for optional services beside the agent; these do not hold the start back.
     * Empty off a host, with no project, or before the check gets this far. A shut vault answers
     * VAULT_LOCKED with missing empty. Each entry here has afterStore "ask-again".
     */
    missing: MissingCredential[];
    outcome: StartOutcome;
    /** The agent this was answered for. "" when none was settled. */
    agent: string;
    /** The provider serving it. "" when the agent is not brokered, or none was settled. */
    provider: string;
    /**
     * The vault key this run would look for. "" when the question never got that far.
     *
     * The name ACTUALLY looked for, not the one that ought to apply: a vault written before
     * credentials were keyed by provider still answers under the agent's own name, so this can be
     * either. Render this, not a name of your own composing - otherwise the sentence on screen names
     * a key that would be right in a vault the person does not have.
     */
    credential: string;
    /**
     * What to run ON THAT MACHINE to store it, as arguments, with CREDENTIAL_MISSING. Empty
     * otherwise. Answered here rather than joined together from Providers() by a client: it is a
     * string this already builds, and a second place that builds it is a second place it can drift.
     */
    storeCommand: string[];
    /**
     * What to run ON THAT MACHINE to copy the API key the agent already holds into the vault, as arguments,
     * with CREDENTIAL_MISSING. Empty otherwise, also for an agent found signed in with a subscription, whose
     * sign-in is never copied: the person signs in for Porelo instead. Offer it before storeCommand, since
     * nothing has to be retyped.
     */
    importCommand: string[];
    /**
     * Where the agent was named: FLAG, PROJECT (the repository's own agent in the project file),
     * SIGNED_IN (the one agent found signed in) or ONLY_ONE. "" when none was settled. Show an unknown
     * one as it comes.
     */
    agentSource: string;
    /** Where its sign-in was found, an absolute path on that machine. "" when none was. */
    agentFoundIn: string;
    /**
     * With SEVERAL_AGENTS: the agents found signed in, for a choice to put first. No client reads
     * detail for them.
     */
    signedIn: string[];
    /** What to run ON THAT MACHINE to sign the agent in, as arguments. Empty where there is nothing to run. */
    loginCommand: string[];
    /** Prose for a person, always set. Never parsed. */
    detail: string;
    /**
     * With UNKNOWN_HOST_KEY: the host, spelled exactly as TrustHostKey wants it - with its port off
     * port 22. "" otherwise.
     */
    host: string;
    /** With UNKNOWN_HOST_KEY: what that host offers right now. Empty otherwise. */
    hostKeys: HostKey[];
    /**
     * With SETTINGS_NOT_ALLOWED: what is to be allowed, in the order porelo.yml writes it. Empty
     * otherwise.
     */
    settingsToAllow: SettingToAllow[];
    /**
     * With SETTINGS_NOT_ALLOWED: the SHA-256, hex, over settingsToAllow exactly as answered; what
     * AllowSettings takes. "" otherwise.
     */
    settingsHash: string;
    /** With SETTINGS_UNSIGNED: the file, relative to the repository ("porelo.yml"). "" otherwise. */
    file: string;
    /** With SETTINGS_UNSIGNED: the commit that changed it unsigned, full hash. "" otherwise. */
    commit: string;
    /**
     * One check for each source: for a call with sources, one entry for each of them in the call's order, two that
     * share a directory included; otherwise one for each subtree of the repository's checkout and, beside subtrees, for
     * each submodule, by directory. Empty for a guarded start in a checkout, whose subtrees' repositories get nothing, for
     * a start on one repository without subtrees, and where the question never got that far. Nothing is fetched or made, so a chosen repository's submodule is found by Start alone.
     */
    sources: SourceCheck[];
    /** With CHECKOUT_REFUSED. */
    checkoutReason?: CheckoutReason;
    /**
     * Where the task's work would go. Set as soon as the repository is settled, whatever the outcome; absent before, for
     * noGate, readOnly and allRepositories, and in an offline project.
     */
    target?: WorkTarget;
    /** With FORGE_CREDENTIAL_MISSING. */
    missingForgeCredential?: MissingForgeCredential;
    /** With SIGNING_KEY_MISSING: what to run ON THAT MACHINE to add a key, as arguments. Empty otherwise. */
    addKeyCommand: string[];
    /**
     * There only for a start whose task would count as weaker, while this account was not yet told what a task of this
     * runtime lacks. The daemon that runs the tasks keeps what was said, for each runtime with the set of protections it
     * lacks; another set is said again. A client shows it and passes its id with the start, and a start that goes ahead
     * records it. A start without it goes ahead too and leaves the notice to be said. The command line gives the notice
     * itself.
     */
    runtimeNotice?: RuntimeNotice;
}

/**
 * Whether work could start here, asked before anything is created.
 *
 * This exists because the only other way to find out was to start a task and read an exit code and
 * a stream of prose. It takes the same choices Start takes and answers from the same code, so a
 * check that says READY and a Start that refuses cannot disagree. A directory of the host is the exception: it is no
 * choice here, and Start may refuse it after READY as HostDirectoryRefused.
 *
 * What it CANNOT tell you: whether the credential is still valid at the provider. It answers that
 * something usable is stored under the name this run would look for, which is a different claim.
 */
@post
@route("/TaskControl/CanStart")
@extension("x-porelo-function", "TaskControl")
@extension("x-mcp", "false reaches the network or the person's forge with the person's credentials, and names vault entries")
op CanStart(@body request: CanStartRequest): CanStartAnswer | Errors;

/** The request of Tail. */
model TailRequest {
    /** Container name. */
    task: string;
    /** File name within the task's state directory, ending in .log. Not a path. */
    log: string;
    /**
     * Start this many lines before the end instead of at the first line; then follow. A long log
     * is never sent whole for a client that shows its end.
     */
    last?: int64;
    /**
     * Through the task's agent: each line as the agent shows it, the lines it hides left out. As
     * they are when the task has no agent here, or its agent formats nothing.
     */
    formatted?: boolean;
}

/** The answer of Tail. */
model TailAnswer {
    /**
     * As they go on the wire, escaped and formatted, the lines of one reply fit one message: the lines
     * that do not are the next reply's, and one line too long alone comes cut to its first part.
     */
    lines: string[];
    /**
     * Byte position in the log where this reply's first line starts, so a client can later ask for
     * what lies before it.
     */
    offset: int64;
    /**
     * What offset is a position in: an opaque name of this log, from its file key and creation time.
     * A new run's log, made anew in its place, has another; a client passes it on to LogBefore.
     */
    of: string;
}

/** The events of Tail. */
@events
union TailEvents {
    more: TailAnswer,
    last: TailAnswer,
}

/**
 * Reads one of a task's log files, and asked for a stream follows it as it is written.
 *
 * The log name is checked against the files that are there rather than resolved as a path.
 */
@post
@route("/TaskControl/Tail")
@extension("x-porelo-function", "TaskControl")
@extension("x-porelo-stream", "asked")
@extension("x-mcp", true)
op Tail(@body request: TailRequest): TailAnswer | SSEStream<TailEvents> | Errors;

/** The request of Screen. */
model ScreenRequest {
    /** Container name. */
    task: string;
    /** How many of its last lines, at most the 10 000 a session keeps. 20 when absent. */
    last?: int64;
    /** Keep the colour and attribute escapes, for a client that draws them. Plain text when absent. */
    escapes?: boolean;
}

/** The answer of Screen. */
model ScreenAnswer {
    /**
     * The last lines of history and screen, a wrapped line joined into one, the blank screen below
     * them left out.
     */
    lines: string[];
    /**
     * Whether the task has a terminal session: false for unattended work or a session that ended,
     * and then lines is empty.
     */
    live: boolean;
    /**
     * Byte position of the end of porelod's recording of the session's output: the first before for
     * ScreenBefore. Absent when porelod keeps no recording of this session.
     */
    end?: int64;
    /**
     * What end is a position in: an opaque name of this recording, from the session's start. A new
     * session's recording has another; a client passes it on to ScreenBefore. "" without a recording.
     */
    of: string;
}

/**
 * What a task's terminal session shows, read without attaching: for work in a terminal, which has
 * no log to follow. A snapshot, not a stream; a client asks again.
 */
@post
@route("/TaskControl/Screen")
@extension("x-porelo-function", "TaskControl")
@extension("x-mcp", "false the person's own terminal sessions")
op Screen(@body request: ScreenRequest): ScreenAnswer | Errors;

/** The request of CloseView. */
model CloseViewRequest {
    /** Container name. */
    task: string;
}

/** The answer of CloseView. */
model CloseViewAnswer {
    /** True when a view was open and is closed; false when none was open or the task has none. */
    closed: boolean;
}

/**
 * Closes the open view of a task's virtual screen, whoever opened it. It ends the view alone, never the task or a
 * program on its screen. A view that does not end in time is answered ViewNotClosed.
 */
@post
@route("/TaskControl/CloseView")
@extension("x-porelo-function", "TaskControl")
@extension("x-porelo-since", 13)
@extension("x-mcp", "false the view is the person's own")
op CloseView(@body request: CloseViewRequest): CloseViewAnswer | Errors;

/** The task's view did not end in time. It may still be open, and the person can try again. */
@error
@extension("x-porelo-kind", "unavailable")
model ViewNotClosed {
    @statusCode _: 503;
    error: "ViewNotClosed";
    parameters: {
        task: string;
    };
}

/**
 * Start of a guarded or offline task whose name's earlier work still waits at the gate: nothing was created. 'commit'
 * and 'subject' are that work's. Approve or reject it first, or start under another name. In every class also
 * while work rescued from an earlier task waits, if that task had a landed base or the start names fromLanded:
 * 'task' is then the name that work waits under, <task>-rescued.
 */
@error
@extension("x-porelo-kind", "conflict")
model EarlierWorkWaits {
    @statusCode _: 409;
    error: "EarlierWorkWaits";
    parameters: {
        task: string;
        commit: string;
        subject: string;
    };
}

/**
 * Start of a task whose branch at the forge another task of the project's repository holds on this
 * machine, in every class; or of an online task whose project's branch.pattern matches the upstream's default branch, or
 * when the upstream could not be asked; or, outside 'default', of an online task whose branch the upstream holds already:
 * nothing was created. In 'default' an online task goes on from such a branch, and its work only fast-forwards it. 'task' is the task's
 * name as Start settled it; 'detail' says which; name another branch with Start's 'branch' or other values.
 */
@error
@extension("x-porelo-kind", "conflict")
model BranchTaken {
    @statusCode _: 409;
    error: "BranchTaken";
    parameters: {
        task: string;
        branch: string;
        detail: string;
    };
}

/**
 * Start refuses an actual container name held by another task or unrecognized state, before task
 * files, helpers or secrets are made. project and task are the requested logical owner. Optional
 * ownerProject and ownerTask identify the proven owner; absence means occupied with unknown ownership.
 * Optional blocking is the path in the account's state that holds the name when no owner is proved,
 * with every control or format character shown as '?'; transport state Porelo does not recognize is
 * cleared as 'porelo doctor' on that machine says. Otherwise choose another task name. The CLI answers
 * exit 64 for the same refusal.
 */
@error
@extension("x-porelo-kind", "conflict")
model ContainerNameTaken {
    @statusCode _: 409;
    error: "ContainerNameTaken";
    parameters: {
        container: string;
        project: string;
        task: string;
        ownerProject?: string;
        ownerTask?: string;
        blocking?: string;
    };
}

/** Result for a task that was started without Start's result: it hands nothing back. */
@error
@extension("x-porelo-kind", "unknown")
model NoResultNamed {
    @statusCode _: 404;
    error: "NoResultNamed";
    parameters: {
        task: string;
    };
}

/**
 * The refusals of a task's MCP socket, the per-task socket porelod serves a task's porelo-mcp on
 * when its project's file has an 'mcp' section. Over that socket the caller is the socket's task, never
 * a field of the call; nothing was started or stopped.
 *
 * A Start would have the caller running more tasks at once than 'mcp.tasks' allows. 'running' counts
 * its tasks running or being started now, 'limit' is the file's.
 */
@error
@extension("x-porelo-kind", "conflict")
model ChildLimitReached {
    @statusCode _: 409;
    error: "ChildLimitReached";
    parameters: {
        parent: string;
        running: int64;
        limit: int64;
    };
}

/**
 * A Start asked for a longer run than 'mcp.minutes' allows; 'minutes' is what it asked for, or the
 * default it would get.
 */
@error
@extension("x-porelo-kind", "refused")
model RunTooLong {
    @statusCode _: 403;
    error: "RunTooLong";
    parameters: {
        minutes: int64;
        limit: int64;
    };
}

/**
 * A Start named an agent, or a model of it, that 'mcp.agents' does not allow, or named no agent. 'model'
 * is "" for none; 'allowed' names each allowed agent, as agent:model where its models are listed.
 */
@error
@extension("x-porelo-kind", "refused")
model AgentNotAllowed {
    @statusCode _: 403;
    error: "AgentNotAllowed";
    parameters: {
        agent: string;
        `model`: string;
        allowed: string[];
    };
}

/**
 * A Start carried a parameter a task may not set. It may set rights, toolGrants, readLanded,
 * projectServices, task, project, repository, branch, from, prompt, agent, model, effort, minutes, mode, maxTurns, parameters,
 * dryRun and steps; whatever widens what the started task may reach, hold or spend is the project file's or
 * a person's. certifiedAhead, certificateMeantToEnd and callerKey are not a task's to set: a child draws no key from a
 * stock. Nor is display, the name a person is shown.
 */
@error
@extension("x-porelo-kind", "refused")
model ParameterNotAllowed {
    @statusCode _: 403;
    error: "ParameterNotAllowed";
    parameters: {
        parameter: string;
    };
}

/**
 * A Start's callerKey names a task of the project already: task is that task's container name,
 * startedAt its start (ISO-8601 UTC), ended whether it has ended or was removed. Nothing was made and no key
 * left a stock.
 */
@error
@extension("x-porelo-kind", "conflict")
model CallerKeyUsed {
    @statusCode _: 409;
    error: "CallerKeyUsed";
    parameters: {
        task: string;
        startedAt: string;
        ended: boolean;
    };
}

/**
 * A Start's certifiedAhead found no certified key of that purpose left in the project's stock; the
 * start waits for the person to certify more.
 */
@error
@extension("x-porelo-kind", "conflict")
model NoCertifiedKey {
    @statusCode _: 409;
    error: "NoCertifiedKey";
    parameters: {
        project: string;
        purpose: string;
    };
}

/**
 * A Start's certifiedAhead found keys of that purpose left in the project's stock, none released for
 * the start: repository is the one the start is settled on, absent for a start with allRepositories,
 * which needs a key released for the whole project. Nothing was made, no name reserved and no key
 * spent; the start waits for the person to certify keys for it.
 */
@error
@extension("x-porelo-kind", "conflict")
model NotReleased {
    @statusCode _: 409;
    error: "NotReleased";
    parameters: {
        project: string;
        purpose: string;
        repository?: string;
    };
}

/** A Start carried no prompt: a task starts another only to run one, unattended. */
@error
@extension("x-porelo-kind", "invalid")
model PromptRequired {
    @statusCode _: 422;
    error: "PromptRequired";
    parameters: {};
}

/** A Start asked for another mode than UNATTENDED; 'mode' is what it asked for. */
@error
@extension("x-porelo-kind", "refused")
model UnattendedOnly {
    @statusCode _: 403;
    error: "UnattendedOnly";
    parameters: {
        mode: string;
    };
}

/** A Start asked for a run of less than a minute; 'minutes' is what it asked for. */
@error
@extension("x-porelo-kind", "invalid")
model RunTooShort {
    @statusCode _: 422;
    error: "RunTooShort";
    parameters: {
        minutes: int64;
    };
}

/**
 * A Start bringing a task back named another agent or model than the task was made with; 'agent' and
 * 'model' are the task's own, "" for the agent's default model.
 */
@error
@extension("x-porelo-kind", "conflict")
model MadeWithAnother {
    @statusCode _: 409;
    error: "MadeWithAnother";
    parameters: {
        task: string;
        agent: string;
        `model`: string;
    };
}

/** A Start named a task another Start is making or bringing back now. */
@error
@extension("x-porelo-kind", "conflict")
model AlreadyStarting {
    @statusCode _: 409;
    error: "AlreadyStarting";
    parameters: {
        task: string;
    };
}

/**
 * A Start or CanStart broke one of the rules Porelo keeps itself, refused before anything is made. 'rule' is
 * foreignWorkLeadsOut (another task's work with project services, push, added credentials, a list of toolGrants that is
 * not empty, or a clearance of allow or off; push is taken at a pull request in 'default' for a task from a checkout,
 * but for an online one at a pull request from a fork, from the default branch, or whose branch the forge does not say), foreignWorkNamesNoRights (another task's work and no rights named),
 * rejectWithPush, rejectOverOwnWork, pushWithoutOwnWork (which gives way at such a pull request too), exceedsParent (a start through a task's endpoint asking more
 * than the starting task holds), serverNotListed (toolGrants names a service or server the project file does not list)
 * or toolNotReleased (toolGrants names an entry the project file does not release for it). 'detail' names the part that
 * breaks it, the first one found: `toolGrants` where they are what breaks foreignWorkLeadsOut, the name for serverNotListed, the
 * name, a blank and the entry for toolNotReleased, and `toolGrants`, a blank and the same for a grant that
 * exceedsParent, such as `toolGrants planner tools getStory`. No name holds a blank, so what stands after the name's
 * blank is the entry. An entry is its place in ToolGrant, a blank and its value: `tools getStory`, `patterns set.*`,
 * `access write`, `resources.names <name>`, `resources.patterns <pattern>`, `prompts.names <name>`,
 * `prompts.patterns <pattern>` or `sampling true`.
 */
@error
@extension("x-porelo-kind", "refused")
model StartRuleBroken {
    @statusCode _: 403;
    error: "StartRuleBroken";
    parameters: {
        rule: string;
        detail: string;
    };
}

/** A start or run asked an agent of a task started without one (Start.noAgent); nothing was started. */
@error
@extension("x-porelo-kind", "conflict")
model NoAgent {
    @statusCode _: 409;
    error: "NoAgent";
    parameters: {
        task: string;
    };
}

/** A Start of an existing task named parts other than the ones its first start recorded. */
@error
@extension("x-porelo-kind", "conflict")
model RightsChanged {
    @statusCode _: 409;
    error: "RightsChanged";
    parameters: {};
}

/**
 * The agent's selected model credential is missing. No task, hooks or helpers were made;
 * no upstream probe or token purchase ran. running names this agent's sign-in, when one runs;
 * it is "" while that sign-in is being prepared and has no container name yet.
 */
@error
@extension("x-porelo-kind", "conflict")
model SignInNeeded {
    @statusCode _: 409;
    error: "SignInNeeded";
    parameters: {
        agent: string;
        running?: string;
    };
}

/**
 * Why a directory of the host is not mounted.
 *
 * - `NOT_ACCEPTED`: The start does not say that the person accepted the reminder. Judged first, before the disk is read.
 * - `NOT_THERE`: Nothing stands at the path.
 * - `NO_FOLDER`: What stands there is no directory.
 * - `KEPT_CLOSED`: It is, holds or lies in what no task may see, by whatever path or link it was named: Porelo's own
 *   configuration, data, state and runtime directory with the sockets, and the person's SSH directory. The person's
 *   acceptance does not lift it.
 * - `NO_ACCESS_LISTS`: Its file system has no access lists, without which the task could not work in it.
 * - `REPLACED`: Another directory stands at the path than the one the task was made with, or than the one just judged.
 */
@extension("x-porelo-words", #["NOT_ACCEPTED", "NOT_THERE", "NO_FOLDER", "KEPT_CLOSED", "NO_ACCESS_LISTS", "REPLACED"])
scalar HostDirectoryReason extends string;

/**
 * The directory of the host is not mounted, and no task starts without it; 'reason' says why. It also answers a start
 * that brings a task back, with NOT_THERE or REPLACED: the task stays stopped, with its work.
 */
@error
@extension("x-porelo-kind", "refused")
model HostDirectoryRefused {
    @statusCode _: 403;
    error: "HostDirectoryRefused";
    parameters: {
        path: string;
        reason: HostDirectoryReason;
    };
}

/** The request of Projects. */
model ProjectsRequest {}

/** The answer of Projects. */
model ProjectsAnswer {
    projects: Project[];
}

/**
 * Every project this machine knows, one row each.
 *
 * A row whose file is "" can be started when carried is false and repositories is not empty: a project whose
 * recorded file is gone or does not read lists no repository, and that tells the two apart.
 *
 * A field that belongs to a function this daemon does not offer, as Describe names them, is "", 0, false or
 * absent, and that says nothing of the project. Each such field, with its function: Projects carried, host,
 * hostState, hostWhy, hostTakingDone, hostTakingTotal, hostTakingSince, hostFileError, hostedHere, behind,
 * behindMeasured, behindReason and behindDetail, and of each repository ahead, aheadMeasured, central, centralWhy,
 * carriedHere, hostState, hostWhy, behind, behindMeasured, behindReason, behindDetail, keptHere and subtrees; Gate
 * mirror and pending, also of each repository; TaskCare prepared and preparedState; Vault credentials; Egress each
 * repository's egress.
 *
 * Every project this machine knows about, alphabetically.
 *
 * The list is assembled from what is durable: the gate mirrors, the tasks that exist, and the
 * project files task starts have recorded. A project appears here once somebody has run a task
 * with it - there is no registration step, because nobody would run one.
 *
 * This is the method that makes the gate reachable from an interface. Pending, Review, Approve,
 * Reject and Start all take a project file path, and a client on another machine has no
 * filesystem here to find one in.
 */
@post
@route("/TaskControl/Projects")
@extension("x-porelo-function", "TaskControl")
@extension("x-mcp", true)
op Projects(@body request: ProjectsRequest): ProjectsAnswer | Errors;

/** An agent binary installed on this machine. */
model Agent {
    /** Name the binary calls itself by, which is what Start takes. */
    name: string;
    /** Human-readable name. */
    label: string;
    /** The command it runs inside the container. */
    binary: string;
    /**
     * The build this agent pins, from its own manifest, or "" when it pins none. NOT what the
     * binary answers if asked its version: nothing here executes it to find out, so two machines
     * showing the same value are running the same declared build.
     */
    version: string;
    /** Where the binary was found. */
    from: string;
    /** The services its describe names, each with its contract, version and functions. */
    services: AdapterServiceDescribed[];
    /**
     * What the agent finds of itself on this machine, and presence only: SIGNED_IN, NOT_SIGNED_IN or
     * CANNOT_SAY, which an agent built before it can be asked answers and is never not signed in. It
     * and the fields after it are as the reading before this call found them: the daemon reads them
     * when the agent's program is new or changed and again in the background after an answer, at
     * most once in 10 seconds (under the polling factor), so a sign-in shows within about 10 seconds
     * and one call.
     */
    found: string;
    /** The provider it was found signed in to, or "". */
    foundProvider: string;
    /** The paths found, its command on this account's PATH included. */
    foundPaths: string[];
    /**
     * How it was found SIGNED_IN where not by sign-in files of its own: "vault" when the vault
     * holds the credential a start of it takes, for foundProvider, as the start judges it. Absent
     * when its own sign-in files were found. A shut vault is CANNOT_SAY, never NOT_SIGNED_IN. A
     * client starting this agent passes foundProvider as the start's provider: it may not be the default.
     */
    foundVia?: string;
    /**
     * The reasoning efforts this agent takes, in its definition's order, as Start's effort takes them.
     * Empty for an agent whose definition declares none: it takes no effort. An older daemon omits it,
     * and a client takes that as empty.
     */
    efforts?: string[];
    /**
     * The flag its definition declares for a model, which Start's model is passed with. Absent for
     * an agent that takes no model: Start refuses a model for it, so a client orders none.
     */
    modelFlag?: string;
    /**
     * How this agent logs itself in, as arguments to its own binary, and where that is described.
     *
     * Declared by the agent, never guessed here: some agents open a browser and some print a link
     * and a code, and only the second kind works on a machine somebody reaches over ssh. A client
     * runs loginCommand in a TERMINAL on that machine: the login runs in a container of its own, and what
     * it makes goes into the vault.
     *
     * canLogIn is false for most agents: one whose credential is an API key has nothing to log in
     * to, and the manifest saying nothing is how it says so.
     */
    canLogIn: boolean;
    /**
     * What to run ON THAT MACHINE, in a terminal, to log this agent in. Empty when it cannot.
     *
     * Answered rather than composed by a client: a client that spells out 'porelo vault login
     * <agent>' is right until the day that verb moves, and then every client is wrong at once.
     */
    loginCommand: string[];
    /**
     * What that command will run inside its throwaway container - the agent's own binary and
     * whatever it declared. Shown so a person can see what they are about to start; running it is
     * loginCommand's business, not a client's.
     */
    loginArguments: string[];
    /** Where that login is described, or "". Worth reading BEFORE running one on a remote machine. */
    loginDocumentation: string;
    /**
     * How its sign-in works: "paste-code", "device-code" or "loopback". Absent when the definition
     * names none. A loopback sign-in is refused over SSH, before its container starts.
     */
    loginFlow?: string;
    /** Hosts this agent needs, added to a task's egress on top of the project's own. */
    allowedDomains: string[];
    /**
     * Hosts this agent declares and is deliberately NOT given. Not the same as absent from
     * allowedDomains: these were asked for and refused on purpose, which is worth showing beside
     * what was granted rather than leaving as a silence.
     */
    refusedDomains: string[];
    /**
     * What this agent fetches when its image is built, each with the digest that pins it. Empty is
     * a real state and not a gap: an agent that writes its tool into the image fetches nothing, so
     * it has a pinned version and no digest at all.
     */
    artifacts: InstallArtifact[];
    /**
     * The identity this agent's commits carry, from its own manifest. This is what tells a person
     * looking at a commit whether an agent or a person wrote it, and it is what the pre-push guard
     * on an operator's own checkout matches on.
     */
    commitsAs: GitIdentity;
}

/** How an agent signs its work. */
model GitIdentity {
    /** Author name on its commits. */
    name: string;
    /** Author address on its commits. */
    email: string;
}

/** One file an agent fetches while its image is built. */
model InstallArtifact {
    /** Where it is fetched from. */
    url: string;
    /**
     * Expected SHA-256, or "" when there is none - in which case 'unverified' says whether that is
     * deliberate.
     */
    sha256: string;
    /** Absolute path it is installed at. */
    target: string;
    /**
     * Whether it is knowingly unverifiable. An artifact with no digest and no reason is a mistake;
     * one with a reason is a decision somebody made and can be shown as such.
     */
    unverified: boolean;
    /** Why it cannot be verified. "" unless 'unverified'. */
    reason: string;
    /**
     * Who installs it: "root", before the agent's root steps, or "agent", as the agent's user.
     * Absent, from a daemon older than the field, means "agent".
     */
    owner?: string;
}

/**
 * An installed agent binary that never runs: either an earlier location holds one of the same
 * file name, or another binary claimed the same declared name first.
 */
model ShadowedAgent {
    /** The binary that is installed and not in use. */
    path: string;
    /**
     * The one that runs instead. Locations are searched most specific first - the operator's own
     * directory, then the packaged one - so this is a rule and not an accident of scan order.
     */
    usedInstead: string;
}

/** The request of Agents. */
model AgentsRequest {}

/** The answer of Agents. */
model AgentsAnswer {
    /**
     * One entry per agent NAME, never two: they are held by name, so a name appears once whatever
     * is installed. A second binary claiming a name already taken does not appear here at all - it
     * lands in 'failures'.
     */
    agents: Agent[];
    /**
     * Binaries that are installed and could not be asked what they are, by file name. An agent
     * that fails to describe itself is unusable, and leaving it out would read as not installed.
     * A name collision is NOT here: nothing is broken in that case, one copy runs.
     */
    failures: Record<string>;
    /**
     * Binaries that are installed and never run. Two causes, one consequence: an earlier location
     * holds the same file name, or another binary claimed the same declared name first. Neither has
     * an Agent entry to carry a flag, which is why this is a list rather than a field on one.
     */
    shadowed: ShadowedAgent[];
}

/**
 * Agent binaries installed on this machine. An agent is started only when its program is new or
 * changed (path, size, modification time, inode or mode), so an unchanged machine is answered in
 * milliseconds. One that would not start for a lasting reason is asked again only once its program
 * changed; one that timed out or failed to start is asked again by the next call. A second program
 * saying a name another has already is in 'failures'.
 */
@post
@route("/TaskControl/Agents")
@extension("x-porelo-function", "TaskControl")
@extension("x-mcp", "false the person's installed agents and their sign-ins")
op Agents(@body request: AgentsRequest): AgentsAnswer | Errors;

/** The request of Describe. */
model DescribeRequest {}

/** The answer of Describe. */
model DescribeAnswer {
    functions: string[];
    protections: Protection[];
}

/** One protection of a task, as Describe explains each: one a daemon keeps, or in Task.lacks one a task is without. */
@extension("x-porelo-words", #[
    "keeps_work_over_stop", "no_new_privileges", "capabilities_dropped", "private_network", "reaping_init",
    "memory_limit", "processor_limit", "process_limit", "security_label", "egress_enforced", "credentials_outside",
    "gate"
])
scalar Protection extends string;

/**
 * What this daemon offers and what it protects a task with, in one answer. A method of the task core, every daemon
 * answers it, one that offers nothing but the core too; on the person's own socket alone, never on a task's.
 *
 * functions names each function of this contract (as porelo-tasks-contract's parts list names them) whose every
 * method this daemon answers on the person's own socket: SignFor and HandInFetched, which only a task's own socket
 * carries, are not counted. A name says the methods are there, never that a call of them succeeds. A client that needs
 * one method relies on its function's name and asks nothing else. HostDirectory has no method: its name says that Start
 * takes the members marked with it and does what they say.
 *
 * protections names each protection this daemon keeps for a task of the standard runtime that runs here now, as one of
 * these words:
 *   "keeps_work_over_stop": the work of a task is kept over a stop of its container, the files it wrote inside its
 *   workspace and outside it.
 *   "no_new_privileges": nothing in a task's container gains a privilege it did not start with.
 *   "capabilities_dropped": a task's container holds no capability beyond the few Porelo adds back.
 *   "private_network": a task's container has a network namespace of its own, where its firewall is loaded.
 *   "reaping_init": the first process of a task's container reaps every process orphaned in it.
 *   "memory_limit": a task's container is held to a memory limit.
 *   "processor_limit": a task's container is held to a processor limit.
 *   "process_limit": a task's container is held to a limit on its number of processes.
 *   "security_label": the processes of a task's container are confined by the machine's SELinux or AppArmor label:
 *   SELinux enforces and podman labels its containers, or Porelo's AppArmor profile is in force for this Porelo. Where
 *   neither holds, as for an account's own install under AppArmor, the word is not named; tasks start there too.
 *   "egress_enforced": the programs and hooks the network block needs, to load it and to change it, are there; each
 *   start proves the block in its own task and is refused where it does not hold.
 *   "credentials_outside": a task gets stand-ins worthless elsewhere, and the real credential stays outside its
 *   container. A property of this build's start, which has no other way to hand a task a credential: no probe
 *   reads it.
 *   "gate": what the git gate needs is there, so a task's work can be held for a person.
 * The first eight are what the container runtime keeps; the last four Porelo reads or keeps itself. A word stands only where
 * the probes it rests on (the same as porelo doctor's, without its proof; no container is started) answered OK
 * within 10 seconds: one that is degraded, unknown, could not run or did not answer in time leaves its word out, and
 * the call itself does not fail. Where a start is refused on every task, no word is named: a podman that fails
 * 'podman version', answers a version that cannot be read or is below 5, or whose pause.pid names a process that
 * does not run, which fails every podman call; OpenSSH or pasta too old; the hooks not registered; nft or nsenter missing, without which the hook that loads a task's
 * firewall refuses its container; or a runtime that tells no process of its tasks. A word says what is kept when
 * a task runs here now, never that the next start keeps it: each start still proves its own and is refused where
 * it does not hold. One whole reading of the probes is answered again for 30 seconds from when it began, so a word
 * may be that old; one that its 10 seconds cut answers its own call alone. The functions are read at each call.
 * What one task has is in its own row: runtime names what it runs under, and lacks the protections it is without; a
 * task started without a gate is marked there.
 *
 * Both lists are sets, in no order a client relies on. A word not named is a protection not there; a word a client
 * does not know is shown and not relied on.
 */
@post
@route("/TaskControl/Describe")
@extension("x-porelo-function", "TaskControl")
@extension("x-mcp", "false which protections and functions this machine has are the person's to read")
op Describe(@body request: DescribeRequest): DescribeAnswer | Errors;

/** A contract the daemon serves. */
model ContractVersion {
    /** Its name, as the paths of its calls begin: TaskControl. */
    contract: string;
    /** Its version, MAJOR.MINOR. */
    version: string;
}

/** The request of Info. */
model InfoRequest {}

/** The answer of Info. */
model InfoAnswer {
    vendor: string;
    product: string;
    /**
     * The daemon's own version, a build version that moves independently of the contracts' versions. Show it, log it
     * and put it in a bug report, but do not gate features on it.
     */
    version: string;
    url: string;
    /** Every contract this daemon serves. */
    contracts: ContractVersion[];
}

/**
 * Who answers here, and which contracts it serves at which version. Answered at once, with no probe behind it;
 * what the daemon offers and protects is Describe's to say.
 */
@post
@route("/TaskControl/Info")
@extension("x-porelo-function", "TaskControl")
@extension("x-mcp", "false which product and contracts a daemon has is for a client that connects to it")
op Info(@body request: InfoRequest): InfoAnswer | Errors;

/**
 * The description of every contract this daemon serves on this socket, as one OpenAPI 3.1 document, from the running
 * daemon. On a task's socket it names the calls that socket offers, and leaves out what a task is not offered.
 */
@get
@route("/openapi")
@extension("x-mcp", "false the description of the calls is what the MCP tools are made from")
op getDescription(): {
    /** The document. */
    @body document: Record<unknown>;
};
