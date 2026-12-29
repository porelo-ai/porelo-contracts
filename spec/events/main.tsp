import "@typespec/http";
import "@typespec/openapi";
import "../common/main.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;
using Porelo.Common;

/** The account's event log: what matters for security, and the life of each task with its runs' numbers. */
@service(#{ title: "Events" })
@info(#{ version: "1.1" })
@extension("x-porelo-contract", #{
    service: "events",
    contract: "Events",
    functions: #[
        #{ name: "Events", mandatory: true, since: 0 },
    ],
})
namespace Porelo.Events;

/** What every call of this contract may answer instead. */
alias Errors = CommonErrors;

/** The request of Events. */
model EventsRequest {
    /** Only events at or after this instant, as 2026-10-28T03:00:00Z. Omitted, all. */
    since?: string;
}

/** The answer of Events. */
model EventsAnswer {
    events: Event[];
}

/**
 * The account's event log: every security-relevant event of this node - an approval or rejection,
 * a clearance at run time, a hand-in, a credential a start gave, a project file applied, every task
 * stopped at once - and the life of each task, from its creation to its removal, with the numbers of
 * its runs. One line each, hash-chained, and each line's hash anchored in the user's systemd
 * journal, which the account can append to but not rewrite. A read: nothing here changes anything.
 */
@post
@route("/Events/Events")
@extension("x-porelo-function", "Events")
@extension("x-mcp", true)
op Events(@body request: EventsRequest): EventsAnswer | Errors;

/**
 * One event of the log. The log on the machine holds more, which this call does not answer: each line's number, and for
 * some lines who decided, a run and values. The hash covers them too.
 */
model Event {
    /** When it was recorded, ISO-8601. */
    at: string;
    /**
     * What happened. A reader shows a kind it does not know as it is, since a further one changes no version.
     *
     * - `approved`: A task's work was approved.
     * - `rejected`: A task's work was rejected at its gate. By a task holding the right reject: task is the one that
     *   pushed, and detail names the task that rejected it, or says that the push was not discarded after all.
     * - `arrived`: A push arrived at a task's gate: detail names its commits, when it arrived, and whether it was
     *   accepted, accepted unsigned, or refused and why.
     * - `source-released`: What a source repository got of a task's work: detail names its directory, the state, the
     *   branch with the commit, and a reason where there is one.
     * - `unheld`: A task's comment, reply or resolving of a thread went to its place at once, held for nobody: detail
     *   names the place and which of them it was, never its text.
     * - `clearance`: A connection was allowed or denied while the task ran, or the task's clearance mode was changed.
     * - `hand-in`: A file was handed into a task, or taken back.
     * - `credential`: A start gave a task a credential beyond its agent's own.
     * - `project-applied`: A project file was applied to this machine.
     * - `started`: A task was started by another through its MCP endpoint: task is the one started, detail names the
     *   parent.
     * - `task-created`: A task was made.
     * - `run-started`: A run of a task began.
     * - `run-ended`: A run of a task ended: detail names how, as done, failed, stopped or removed.
     * - `run-numbers`: What an ended run took was recorded: its time, requests, tokens and tool calls, as far as known.
     *   The numbers are in the log on the machine, not in detail. It comes after the line that ended the run, not always
     *   as the next one.
     * - `task-stopped`: A task was stopped. A run still open ended with it and has no `run-ended`.
     * - `task-removed`: A task was removed. A run still open ended with it and has no `run-ended`.
     * - `stopped-all`: Every task of the account was to stop at once: detail names those that stopped and those that did
     *   not.
     * - `starts-held`: The account's unattended starts are held, as after a restart of the host: detail names the hold.
     * - `starts-lifted`: Such a hold was lifted: detail names it and who lifted it.
     * - `task-back`: A task a restart of the host interrupted came back.
     * - `task-not-back`: A task a restart of the host interrupted could not come back: detail says why.
     * - `view-opened`: A view of a task's virtual screen was opened.
     * - `view-ended`: A view of a task's virtual screen ended. Where its command was killed, the line is written at the
     *   next opening.
     * - `unreadable`: A line that cannot be read. Its other fields are "".
     */
    kind: string;
    /** The project, or "". */
    project: string;
    /** The task's container, or "". */
    task: string;
    /** What happened, in words and values; never a secret. */
    detail: string;
    /** This line's hash, and the one before it ("" for the first). */
    hash: string;
    previous: string;
}

/** The request of VerifyEvents. */
model VerifyEventsRequest {}

/** The answer of VerifyEvents. */
model VerifyEventsAnswer {
    holds: boolean;
    lines: int64;
    /** The number of the first line whose chain breaks, or 0. */
    firstBroken: int64;
    /** Lines whose hash the journal does not hold, other than those counted in beforeAnchor. */
    notAnchored: int64[];
    /** Hashes the journal holds that no line has: a line changed or removed afterwards. */
    missing: string[];
    /** Whether the journal could be read at all; false means nothing was checked against it. */
    anchorRead: boolean;
    /**
     * Lines ahead of the first anchored one and older than the oldest hash the journal still holds of
     * this log, and not held: rotated out, vouched for by the chain alone.
     */
    beforeAnchor: int64;
}

/**
 * Checks the log's chain, and every line against the hashes the user's journal holds. 'holds' is
 * true only when the chain is whole, every line is anchored but those ahead of the first anchored one
 * and older than the oldest hash the journal still holds of this log, and the journal holds no hash
 * the log has lost. A log with lines and no hash in the journal does not hold.
 */
@post
@route("/Events/VerifyEvents")
@extension("x-porelo-function", "Events")
@extension("x-mcp", "false checking the event log against the journal is the person's audit")
op VerifyEvents(@body request: VerifyEventsRequest): VerifyEventsAnswer | Errors;
