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

/** What a task may reach, and the questions about what it may not. */
@service(#{ title: "Egress" })
@info(#{ version: "1.1" })
@extension("x-porelo-contract", #{
    service: "egress",
    contract: "Egress",
    functions: #[
        #{ name: "Egress", mandatory: true, since: 0 },
    ],
})
namespace Porelo.Egress;

/** What every call of this contract may answer instead. */
alias Errors = CommonErrors | NoClearance | ScopeRequired;

/** A curated group of hosts a project can opt into by name. */
model EgressSet {
    /** What a project writes in its egress.sets list, and what SetEgress takes. */
    name: string;
    /** Human-readable name, for a listing. */
    label: string;
    /** The hosts it grants, in the order the file declares them. */
    domains: string[];
}

/** A host a task may reach, and who granted it. */
model EgressHost {
    host: string;
    /**
     * "agent <name>", "provider <name>", "set <name>", "project", "upstream", or, with a repository's own settings's
     * step (2), "porelo.yml of <repository>" and "the local override". The first grant wins, so a host
     * in both a set and an agent's list is reported as the agent's.
     */
    origin: string;
}

/**
 * How far a change to a running task goes. There is no default: "this run only" and "this run
 * and the project file" are different intentions, and a client that did not say which it meant
 * must not have one picked for it.
 *
 * - `RUN`: The running task, and nothing else. The project file is untouched and the next task will
 *   ask again - a resumed task loses it too, because its ruleset and resolver are rebuilt from
 *   what is on disk.
 * - `RUN_AND_PROJECT`: The running task, and detail says what a person writes into the project file so the next task
 *   starts with it. Porelo changes no project file itself.
 */
enum Scope {
    RUN,
    RUN_AND_PROJECT,
}

/**
 * What became of widening a running task.
 *
 * - `WIDENED`: Applied to the running task. With RUN_AND_PROJECT, detail names the project file and holds the
 *   egress section a person writes into it; persisted is always false.
 * - `NARROWED`: NarrowTask: taken back from the running task.
 * - `PREVIEWED`: What it would do, having changed nothing.
 * - `NO_CHANGE`: Every name was already granted to this run.
 * - `NOT_RUNNING`: No such task, or it is not up. Nothing can be changed in a container that is gone.
 * - `REFUSED_BY_CLASS`: The project is offline, so its tasks reach nothing and this is not a way around that.
 * - `REFUSED_NAME`: A name asked for is refused for this task - by its agent, its project or its repository - and
 *   a widening does not take a refusal back. Nothing was changed; detail names it and who refused.
 * - `NO_PROJECT_FILE`: The run WAS changed, and no section for the project file can be said: nothing knows where it
 *   is, or the change would not read there. Not a failure: the task can now reach the host, and
 *   detail says why.
 * - `FAILED`: The run could not be widened at all. detail says why.
 */
@extension("x-porelo-words", #[
    "WIDENED", "NARROWED", "PREVIEWED", "NO_CHANGE", "NOT_RUNNING", "REFUSED_BY_CLASS", "REFUSED_NAME",
    "NO_PROJECT_FILE", "FAILED",
])
scalar WidenOutcome extends string;

/**
 * What became of a change to a project's egress.
 *
 * - `CHANGED`: No longer sent: Porelo changes no project file. A change without dryRun is refused with Failed.
 * - `PREVIEWED`: What it would do, with dryRun set; entry is the egress section to write.
 * - `NO_CHANGE`: The file already says that.
 * - `NO_SUCH_SET`: A named set is not installed on this machine, so the file would name nothing real. Nothing
 *   was written; detail says which.
 * - `REFUSED_BY_CLASS`: The project's security class forbids declaring egress at all - an offline project declares
 *   nothing. detail says so in the words the project reader uses.
 * - `UNREADABLE`: The project file could not be read. detail says why.
 * - `NOT_WRITTEN`: No longer sent: Porelo changes no project file.
 */
@extension("x-porelo-words", #[
    "CHANGED", "PREVIEWED", "NO_CHANGE", "NO_SUCH_SET", "REFUSED_BY_CLASS", "UNREADABLE", "NOT_WRITTEN",
])
scalar EgressOutcome extends string;

/** The request of Sets. */
model SetsRequest {}

/** The answer of Sets. */
model SetsAnswer {
    sets: EgressSet[];
    /** Directories searched, most specific first. Empty means none is installed. */
    locations: string[];
}

/**
 * The curated egress sets installed on this machine.
 *
 * What a chooser offers, so nobody has to author a host list. Scanned from a directory each time
 * it is asked, so a set an operator dropped in appears without anything being rebuilt - and
 * theirs wins over a packaged one of the same name, which is why the locations are given in the
 * order they are searched.
 *
 * Not every set can be complete: os-packages-fedora reaches mirrors named by a mirrorlist, which
 * differ by region and by day, so hosts beyond the list arrive as clearance prompts. An interface
 * should not present it as equivalent to the others.
 */
@post
@route("/Egress/Sets")
@extension("x-porelo-function", "Egress")
@extension("x-mcp", true)
op Sets(@body request: SetsRequest): SetsAnswer | Errors;

/** The request of Egress. */
model EgressRequest {
    /** Project NAME, as Projects.name gives it. */
    project: string;
    /**
     * Which of its repositories to answer for. Default: the project's own.
     *
     * What a task may reach is the project's alone, so every repository answers the same; one the
     * file does not name is refused. Each host says what granted it, in EgressHost.origin.
     */
    repository?: string;
    /**
     * Agent whose grants to include. Default: the agent the project file names for the repository,
     * else the only one installed.
     */
    agent?: string;
}

/** The answer of Egress. */
model EgressAnswer {
    hosts: EgressHost[];
    /**
     * Hosts an agent declares it asks for and is deliberately not given. Distinguishable from a
     * host nobody added, which is the distinction the firewall itself cannot make.
     */
    refused: string[];
    /**
     * What the repository's porelo.yml or the person's .porelo.yml beside it took away, in 'default', each
     * with the file that did: from the project's egress or from what the checked-in file added. Empty
     * outside 'default' and without a repository.
     */
    removed: RemovedSetting[];
}

/**
 * What a project may reach, and who granted each host.
 *
 * The agent's own hosts and its provider's are included, because what an operator wants to know
 * is what a task will reach and half of it is not in the project file. Which agent that is
 * follows the same rule a run does: the one named, the repository's, or the only one installed.
 */
@post
@route("/Egress/Egress")
@extension("x-porelo-function", "Egress")
@extension("x-mcp", "false chooses among the person's installed agents and their sign-ins to answer")
op Egress(@body request: EgressRequest): EgressAnswer | Errors;

/** The request of SetEgress. */
model SetEgressRequest {
    /** Project NAME, as Projects.name gives it. */
    project: string;
    /**
     * Which of the project's repositories the change is asked for. Default: the project's own.
     *
     * What a task may reach is the project's alone, so the section is the project's egress whichever
     * repository is named; one the file does not name is refused.
     */
    repository?: string;
    /** Curated sets to declare. A set this machine does not have is refused. */
    addSets?: string[];
    removeSets?: string[];
    /** Hosts to declare directly, for a mirror no set covers. */
    addDomains?: string[];
    removeDomains?: string[];
    /** Answer PREVIEWED with entry rather than refusing; nothing is written either way. */
    dryRun?: boolean;
}

/** The answer of SetEgress. */
model SetEgressAnswer {
    outcome: EgressOutcome;
    /** Hosts the change adds, with the origin that grants each. In the order they were granted. */
    opens: EgressHost[];
    /** Hosts it takes away. */
    closes: EgressHost[];
    /**
     * What reaching a forge costs a guarded project, when this change opens one and the project
     * did not already reach one. "" otherwise - said once, when it becomes true.
     */
    cost: string;
    /** Why it was refused. "" when nothing went wrong. */
    detail: string;
    /**
     * With PREVIEWED, the egress section as the project file must read for the change, YAML in the
     * file's own form, which a person writes. Absent otherwise.
     */
    entry?: string;
}

/**
 * Says what a change to what a project may reach would do, and the egress section a person writes
 * for it.
 *
 * The highest-consequence change in the product, so it answers in hosts rather than in set names: a
 * set is a name for several hosts and whoever adds one is entitled to see them. Porelo changes no
 * project file: with dryRun the answer is PREVIEWED and entry holds the egress section as the file
 * must read, checked in the whole file by the reader that would read it later. Without dryRun a
 * change is refused with Failed, whose message names the file and holds the same section.
 *
 * Nothing here applies to a task that is already running: a container's ruleset and resolver are
 * built when it starts.
 */
@post
@route("/Egress/SetEgress")
@extension("x-porelo-function", "Egress")
@extension("x-mcp", "false what a task may reach is the person's to decide")
op SetEgress(@body request: SetEgressRequest): SetEgressAnswer | Errors;

/** The request of SetClearance. */
model SetClearanceRequest {
    task: string;
    /** prompt, allow, deny or off. */
    mode: string;
    /** Says what would happen and changes nothing. */
    dryRun?: boolean;
}

/** The answer of SetClearance. */
model SetClearanceAnswer {
    /**
     * CHANGED, UNCHANGED, PREVIEWED, NO_SUCH_TASK, NOT_RUNNING, UNKNOWN_MODE, NOT_RECORDED or
     * FAILED.
     *
     * UNCHANGED is not a failure: it was already in that mode and nothing was restarted, which is
     * worth saying rather than reporting a change that did not happen.
     */
    outcome: string;
    /** The mode before. "" for a task started before this was recorded. */
    was: string;
    /** The mode after. "" when nothing changed. */
    now: string;
    detail: string;
}

/**
 * Turns enforcement on or off on a task that is already running.
 *
 * Deliberately not WidenTask with a special value. Those grant and withdraw names, and that the
 * firewall stays loaded is what they mean; folding "stop asking about anything" into them would
 * make one method mean two unrelated things, and the quiet one would be the dangerous one.
 *
 * What it cannot undo: turning enforcement off does not recall a connection that was already
 * refused - the packet was dropped and nothing retries it - and turning it back on does not recall
 * anything waved through while it was off. The ruleset is loaded throughout, so this never opens a
 * destination by itself; what changes is whether a blocked connection produces a question.
 */
@post
@route("/Egress/SetClearance")
@extension("x-porelo-function", "Egress")
@extension("x-mcp", "false what a task may reach is the person's to decide")
op SetClearance(@body request: SetClearanceRequest): SetClearanceAnswer | Errors;

/** The request of NarrowTask. */
model NarrowTaskRequest {
    /** Task name, as List reports it. */
    task: string;
    /** Names to take back. Anything not currently granted to this run is ignored, not an error. */
    domains: string[];
    /** RUN or RUN_AND_PROJECT. Required; there is no default. */
    scope: Scope;
    /** Reports what it would take back, having changed nothing. */
    dryRun?: boolean;
}

/** The answer of NarrowTask. */
model NarrowTaskAnswer {
    /**
     *   NARROWED         taken back from the run; with RUN_AND_PROJECT detail says what to write
     *   PREVIEWED        what it would take back, having changed nothing
     *   NO_CHANGE        none of these names is granted to this run
     *   NOT_RUNNING      no such task, or it is not up
     *   NO_PROJECT_FILE  the RUN was narrowed and no section can be said; NOT a failure
     *   FAILED           the run could not be narrowed; detail says why
     */
    outcome: WidenOutcome;
    /** Names taken back, in the order they were asked for. */
    closes: string[];
    /**
     * How many addresses came out of the firewall. Zero with a non-empty 'closes' is a real state:
     * the name was granted and the container never reached it, so nothing was in the set.
     */
    addresses: int64;
    /** Always false: Porelo changes no project file. With RUN_AND_PROJECT, detail holds what to write. */
    persisted: boolean;
    /** Why it was refused or what went wrong. "" otherwise. */
    detail: string;
}

/**
 * Takes names back from a running task, and optionally says what to write into its project file.
 *
 * THIS STOPS NEW CONNECTIONS AND NOT THE ONES ALREADY RUNNING. The name stops resolving and its
 * recorded addresses come out of the firewall, so nothing new can be reached - but the ruleset
 * accepts established traffic without consulting the set again, so a transfer in progress runs to
 * its end. Do not render this as "the host is now unreachable": it is not, yet. If a transfer has
 * to stop, stopping the task is what does that.
 *
 * The addresses removed are the ones recorded when each grant was applied, never the answer to
 * resolving the name again now - a CDN or round-robin answers the daemon and the container
 * differently, and the addresses that differ are exactly the ones that would be left open.
 *
 * 'scope' is required, exactly as for WidenTask. Narrowing only the run when somebody meant the
 * project too leaves the next task starting with the host still open.
 */
@post
@route("/Egress/NarrowTask")
@extension("x-porelo-function", "Egress")
@extension("x-mcp", "false what a task may reach is the person's to decide")
op NarrowTask(@body request: NarrowTaskRequest): NarrowTaskAnswer | Errors;

/** The request of WidenTask. */
model WidenTaskRequest {
    /** Container name, from Task.name. */
    task: string;
    /** Host names to grant. A grant covers what is under it, as the resolver does. */
    domains: string[];
    /** Required. RUN or RUN_AND_PROJECT. */
    scope: Scope;
    /** Stop before changing anything and report what would happen. */
    dryRun?: boolean;
}

/** The answer of WidenTask. */
model WidenTaskAnswer {
    outcome: WidenOutcome;
    /** The names it grants, in the order they were asked for. */
    opens: string[];
    /** Always false: Porelo changes no project file. With RUN_AND_PROJECT, detail holds what to write. */
    persisted: boolean;
    /**
     * Why it was refused; with RUN_AND_PROJECT, the project file and the egress section a person
     * writes into it. "" when there is nothing to say.
     */
    detail: string;
}

/**
 * Gives a task that is already running somewhere new to reach.
 *
 * The alternative is to stop the run and start another one, which throws away a workspace, a gate
 * token, commits that never reached the gate and an agent halfway through something - to add one
 * host. This changes it in place: the resolver is told without being restarted, and the name is
 * recorded so the clearance watcher lets it through without asking anybody.
 *
 * Names only. A set is a name for several hosts and granting one would be the same operation
 * repeated.
 *
 * **The attempt that was already refused is not retried.** The packet was dropped; whether the
 * agent tries again is the agent's business. An interface may say the host is now reachable and
 * must not say that the request which just failed will now succeed.
 */
@post
@route("/Egress/WidenTask")
@extension("x-porelo-function", "Egress")
@extension("x-mcp", "false what a task may reach is the person's to decide")
op WidenTask(@body request: WidenTaskRequest): WidenTaskAnswer | Errors;

/**
 * Which of the four questions a ReachRow answers.
 *
 * - `REACH`: What a task can connect to.
 * - `HOLD`: What a task has in its hands.
 * - `SPEND`: What a task can use up.
 * - `PRODUCE`: What a task can leave behind.
 */
@extension("x-porelo-words", #["REACH", "HOLD", "SPEND", "PRODUCE"])
scalar ReachPart extends string;

/**
 * What kind of guard a ReachRow is.
 *
 * - `CONTROL`: Holds even against an agent that tries to get round it.
 * - `ACCIDENT_CATCHER`: Stops the ordinary mistake and nothing more. Never render it as containment.
 * - `NOT_BOUNDED`: A path left open on purpose or by nature, named so nobody counts it as closed.
 */
@extension("x-porelo-words", #["CONTROL", "ACCIDENT_CATCHER", "NOT_BOUNDED"])
scalar ReachKind extends string;

/** One thing a task can reach, hold, spend or produce, and what bounds it. */
model ReachRow {
    part: ReachPart;
    /** What is bounded, as the page "How far a task can get" names it. Markdown. */
    subject: string;
    /** The bound, in the page's words, with every number read off the code that enforces it. Markdown. */
    bound: string;
    kind: ReachKind;
    /** What this machine's own setting adds to the bound. Absent where nothing on the machine decides. */
    machine?: string;
    /**
     * With a task asked about, its own bound where its run was widened or narrowed, or its clearance
     * mode answers differently. Absent where the task has the machine's bound.
     */
    task?: string;
}

/** The request of Reach. */
model ReachRequest {
    /**
     * Container name, from Task.name. Default: this machine, for no task in particular. A task that
     * does not exist is NoSuchTask.
     */
    task?: string;
}

/** The answer of Reach. */
model ReachAnswer {
    rows: ReachRow[];
}

/**
 * What a task on this machine can reach, hold, spend and produce, and what bounds each.
 *
 * The rows are the page "How far a task can get", in its order: its tables' rows, then the paths it
 * says are not bounded. A test holds the two together, so an interface showing this shows what an
 * operator reading the page is told.
 *
 * With a task, every row is answered for that task: the names its run was granted and not taken
 * back, what its clearance mode does with an undeclared reach, and an authority it was handed.
 */
@post
@route("/Egress/Reach")
@extension("x-porelo-function", "Egress")
@extension("x-mcp", true)
op Reach(@body request: ReachRequest): ReachAnswer | Errors;

/** The request of Prompts. */
model PromptsRequest {}

/** The answer of Prompts. */
model PromptsAnswer {
    ...Prompt;
}

/** The events of Prompts. */
@events
union PromptsEvents {
    more: PromptsAnswer,
    last: PromptsAnswer,
}

/**
 * Blocked connections from every running task, as they happen.
 *
 * Streaming only: answering this once would look like it worked and then deliver nothing ever
 * again, so a call that asks for no stream is refused.
 *
 * One subscription covers every task, including tasks started after the call - an interface
 * does not discover and connect to each task's own socket.
 */
@post
@route("/Egress/Prompts")
@extension("x-porelo-function", "Egress")
@extension("x-porelo-stream", "only")
@extension("x-mcp", "false the window's live feed of every task's refusals")
op Prompts(@body request: PromptsRequest): PromptsAnswer | SSEStream<PromptsEvents> | Errors;

/** The request of Decide. */
model DecideRequest {
    /** Container name, from Prompt.task. */
    task: string;
    /** From Prompt.key, unchanged. */
    key: string;
    /** From Prompt.destination. */
    address: string;
    /** Whether to let it through. */
    allow?: boolean;
}

/** The answer of Decide. */
model DecideAnswer {
    /** Whether the answer was taken. False when the task's watcher took nothing from it. */
    ok: boolean;
    /**
     * Why the answer was not taken, as one line of display text. Present only with ok false; its
     * wording is free and may change, so a client shows it and never matches on it.
     */
    reason?: string;
}

/**
 * Answers one prompt.
 *
 * A task that is not running has no watcher to tell, and that is refused rather than accepted
 * and dropped: an answer that goes nowhere leaves the operator believing they unblocked
 * something.
 */
@post
@route("/Egress/Decide")
@extension("x-porelo-function", "Egress")
@extension("x-mcp", "false the person's own judgement")
op Decide(@body request: DecideRequest): DecideAnswer | Errors;

/** The task is not running, so nothing can act on the answer. */
@error
@extension("x-porelo-kind", "conflict")
model NoClearance {
    @statusCode _: 409;
    error: "NoClearance";
    parameters: {
        task: string;
    };
}

/** WidenTask was called without saying how far the change goes. */
@error
@extension("x-porelo-kind", "invalid")
model ScopeRequired {
    @statusCode _: 422;
    error: "ScopeRequired";
    parameters: {};
}

/**
 * A connection a task tried to make and was stopped for.
 *
 * This is the one event with a deadline. The task is blocked while it waits, and the watcher
 * gives up after its own timeout - so an interface that shows these must show them as they
 * arrive, which is why Prompts is a stream and not a poll.
 *
 * The answer comes back on the same stream: the same destination again, with verdict set. An
 * interface should match it to the question by task and key rather than showing it twice.
 */
model Prompt {
    /** Container name, for routing the answer back to the right task. */
    task: string;
    /**
     * Pass this to Decide unchanged. It is derived from the other fields, but the derivation is
     * the daemon's and a client that rebuilt it would answer a prompt that does not exist.
     */
    key: string;
    /** Host or address the task asked for. */
    destination: string;
    /** The address the decision is about. Absent where the connection was reported without it. */
    address?: string;
    /** tcp or udp. */
    protocol: string;
    port: int64;
    /** On a question: the name the resolver answered the address for, "" when it answered none. */
    name?: string;
    /** What to show a person: the name with the address, or the address, each with its port. */
    shown?: string;
    /** The task's project. */
    project?: string;
    /** On an event carrying a verdict: where the decision came from, as Clearance names it. */
    source?: string;
    /**
     * When it was blocked, ISO-8601 - and on an event carrying a verdict, when it was decided. "" on a question
     * reported through Clearance, as 'prefix' and 'deadline' are.
     * The two are the same field because they are the same event twice; keep the question's own
     * value if you want the block time of an answered prompt.
     */
    at: string;
    /**
     * Where in the ruleset it was stopped, for an operator who needs to know which rule fired.
     * Empty on an event carrying a verdict: nothing decided it a second time.
     */
    prefix: string;
    /**
     * When the watcher gives up, ISO-8601, on an open question. "" when it never will, and "" on
     * an event carrying a verdict - nothing is waiting any more.
     *
     * A moment rather than a length, and computed where the timeout lives: an interface showing
     * "three minutes left" would otherwise be doing arithmetic on a number nobody sent it. It is
     * measured from when the question was asked rather than from "at", because "at" is when the
     * connection was blocked and a reader that has fallen behind would publish a deadline already
     * in the past.
     *
     * It belongs to the question, not to the packet. A dropped connection is retried, so the same
     * destination arrives again while one question is open - "at" moves with each, the deadline does
     * not. Recomputing it per event would hand a countdown a fresh minute every retry and it would
     * never visibly run out.
     */
    deadline: string;
    /**
     * A destination is announced as open at most once. Its connection is retried and the watcher
     * sees every retry, but a key it has already answered is not published again - so a client that
     * took a settled question off screen never has it put back with buttons under it.
     *
     * Absent while the question is open. Once it is settled the same destination arrives again
     * carrying "allow", "deny" or "timeout", and that is the only way an interface learns that a
     * prompt ran out: nothing will ask about it again, so a question that simply stops arriving is
     * indistinguishable from one still waiting for its operator.
     *
     * "withdrawn" ends a question without deciding it: a withdrawal of the destination's name came
     * first, so an allow for it applied nothing. Its next retry is asked about again.
     */
    verdict?: string;
    /**
     * How many events were dropped since the previous one on this stream, because it was read more
     * slowly than they arrived. Absent when none were.
     *
     * A dropped question is not asked again, so its task stays blocked until its deadline with
     * nothing on screen. A client that sees this should tell its operator that questions may be
     * waiting unseen, rather than go on as if it had seen everything.
     */
    missed?: int64;
}
