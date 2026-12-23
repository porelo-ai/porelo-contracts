import "@typespec/http";
import "@typespec/openapi";
import "../common/main.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;
using Porelo.Common;

/** The account's event log. */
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
 * stopped at once - one line each, hash-chained, and each line's hash anchored in the user's systemd
 * journal, which the account can append to but not rewrite. A read: nothing here changes anything.
 */
@post
@route("/Events/Events")
@extension("x-porelo-function", "Events")
@extension("x-mcp", true)
op Events(@body request: EventsRequest): EventsAnswer | Errors;

/** One event, as the log holds it. */
model Event {
    /** When it was recorded, ISO-8601. */
    at: string;
    /**
     * approved, rejected, clearance, hand-in, credential, project-applied, stopped-all, arrived, passed-on or
     * started; unreadable for a line that cannot be read, its other fields "". started is a task another
     * task started through its MCP endpoint: task is the one started, detail names the parent.
     * rejected by a task holding the right reject: task is the one whose push was discarded, detail
     * names the task that rejected it. passed-on is one source's release: detail names its directory, address, branch
     * and state.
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
