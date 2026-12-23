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

/** What a task reports and shows to whoever started it. */
@service(#{ title: "TaskReports" })
@info(#{ version: "1.1" })
@extension("x-porelo-contract", #{
    service: "task-reports",
    contract: "TaskReports",
    functions: #[
        #{ name: "TaskReports", mandatory: true, since: 0 },
    ],
})
namespace Porelo.TaskReports;

/** What every call of this contract may answer instead. */
alias Errors = CommonErrors | NoSuchDraft;

/** Something a task reported back to whoever started it: plain text, numbered per task. */
model TaskReport {
    /** The task's own sequence, 1, 2, ...; never reused, also after the task is removed. */
    seq: int64;
    /** One line the caller's brief asks for; Porelo passes it through unread and never checks it. */
    kind: string;
    /** At most 65,536 characters; it may hold line breaks. */
    text: string;
    /** When the host kept it, ISO-8601 UTC. */
    at: string;
}

/**
 * How a task says its work ended.
 *
 * One of `DONE`, `BLOCKED`.
 */
enum DoneOutcome {
    DONE,
    BLOCKED,
}

/** The request of Done. */
model DoneRequest {
    task: string;
    outcome?: DoneOutcome;
    why?: string;
}

/** The answer of Done. */
model DoneAnswer {}

/**
 * The task's own declaration of how its work ended, carried only by a task socket whose project's
 * mcp.methods includes Done. task must be that socket's task, never even a child or another project.
 * A call over the person's socket, or naming anybody else, is NotItsOwn. outcome defaults to DONE.
 * why is the one free text accepted: at most 1024 UTF-8 bytes, one line, no control characters,
 * refused rather than trimmed or cut. BLOCKED requires a non-blank why; DONE without why stores "".
 * It reaches only the task's reader, never another agent's prompt. Task sockets without Logs or Tail
 * receive no ended in List or Watch. The daemon stores outcome, why and its time in its private
 * durable task record, outside the mailbox mount. A declared DONE gives stopped or IDLE work
 * activity DONE and state "done"; BLOCKED leaves activity as observed. Work that resumes output is WORKING
 * again without losing the declaration; ENDED is unchanged. A later start clears the declaration.
 * This replaces no completion message to the room, and neither stops nor removes the container.
 */
@post
@route("/TaskReports/Done")
@extension("x-porelo-function", "TaskReports")
@extension("x-mcp", true)
op Done(@body request: DoneRequest): { @body answer: DoneAnswer } | Errors;

/** The request of Report. */
model ReportRequest {
    task: string;
    kind: string;
    text: string;
}

/** The answer of Report. */
model ReportAnswer {
    seq: int64;
}

/**
 * The task reports back to whoever started it: plain text and a one-line kind, kept with the task's
 * records and numbered in the task's own sequence. On the task socket only, when the project's
 * limits.reports is above 0 and its mcp.methods includes Report; past the bound, NotAllowed names it.
 * task must be that socket's task, else NotItsOwn. Porelo passes kind through unread and never checks it.
 */
@post
@route("/TaskReports/Report")
@extension("x-porelo-function", "TaskReports")
@extension("x-mcp", true)
op Report(@body request: ReportRequest): ReportAnswer | Errors;

/** The request of Reports. */
model ReportsRequest {
    task: string;
    after?: int64;
}

/** The answer of Reports. */
model ReportsAnswer {
    reports: TaskReport[];
    last: int64;
    more: boolean;
}

/**
 * The reports after `after` (all when absent), oldest first, at most 1 MiB; `more` when some were
 * left out. Kept as long as the task's records (records.kept_days), a removed task's included. Porelo
 * keeps nothing about who read what: a reader keeps the last seq it took. last is the task's last
 * sequence number.
 */
@post
@route("/TaskReports/Reports")
@extension("x-porelo-function", "TaskReports")
@extension("x-mcp", "false what any task reported back, for whoever started it: never another agent's prompt")
op Reports(@body request: ReportsRequest): ReportsAnswer | Errors;

/** A picture a task showed its person, as Porelo kept it: Porelo's own copy, named by Porelo's number. */
model ShownDraft {
    /** The task's own sequence, 1, 2, ...; never reused, also after the task is removed. */
    number: int64;
    /** When the host kept it, ISO-8601 UTC. */
    at: string;
    /** png, jpeg, webp, gif or svg, as Porelo read it from the bytes, never from the file's name. */
    kind: string;
    /** The kept bytes; for an svg, the cleaned ones. */
    size: int64;
    /** Lower-case hex SHA-256 of the kept bytes; for an svg, of the cleaned ones. */
    sha256: string;
    /**
     * In pixels, read from the picture's header; for an svg from its root's width and height, else its
     * viewBox, and absent when it states none.
     */
    width?: int64;
    height?: int64;
    /**
     * The file name the agent gave, cleaned to display text (at most 128 characters, no control or
     * bidirectional characters, no path). Shown only as text: never a path, link or name to open.
     */
    name: string;
    /**
     * true when this draft was pushed out past limits.shown: Porelo no longer keeps it, and ShownContent
     * answers NoSuchDraft for it. Absent otherwise.
     */
    dropped?: boolean;
}

/** The request of Shown. */
model ShownRequest {
    task: string;
}

/** The answer of Shown. */
model ShownAnswer {
    drafts: ShownDraft[];
}

/** The events of Shown. */
@events
union ShownEvents {
    more: ShownAnswer,
    last: ShownAnswer,
}

/**
 * The task's kept drafts, oldest first, then, asked for a stream, one answer per change: a new draft,
 * or one it was sent pushed out, again with dropped: true; each change is sent once. A draft kept and
 * pushed out again between two looks, about twice a second, may never be sent. Without a stream it
 * answers once with every kept draft. The drafts of a removed task are kept too: neither removing
 * the task nor records.kept_days removes them, only limits.shown pushes them out. Never over a task
 * socket.
 */
@post
@route("/TaskReports/Shown")
@extension("x-porelo-function", "TaskReports")
@extension("x-porelo-stream", "asked")
@extension("x-mcp", "false a task's pictures are for its person, never another agent's prompt")
op Shown(@body request: ShownRequest): ShownAnswer | SSEStream<ShownEvents> | Errors;

/** The request of ShownContent. */
model ShownContentRequest {
    task: string;
    number: int64;
    offset?: int64;
}

/** The answer of ShownContent. */
model ShownContentAnswer {
    data: string;
    more: boolean;
}

/**
 * The kept bytes of one draft from offset (0 when absent), standard base64, at most 262,144 bytes
 * decoded per answer; more when bytes follow. NoSuchDraft for a number not kept. Never over a task
 * socket.
 */
@post
@route("/TaskReports/ShownContent")
@extension("x-porelo-function", "TaskReports")
@extension("x-mcp", "false a task's pictures are for its person, never another agent's prompt")
op ShownContent(@body request: ShownContentRequest): ShownContentAnswer | Errors;

/** The task keeps no draft of that number: never shown, pushed out, or gone with the task's records. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchDraft {
    @statusCode _: 404;
    error: "NoSuchDraft";
    parameters: {
        task: string;
        number: int64;
    };
}
