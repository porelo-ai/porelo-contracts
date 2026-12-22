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
 * What the watcher of one task's network block answers: the blocked connections, the questions about them and the
 * answers. The watcher serves it, not the daemon, on a socket of its own for each task.
 *
 * It trusts the daemon's word on who answered, because only the account reaches this socket, which lies owner-only in an
 * owner-only directory and admits only a connection of the account's own user.
 */
@service(#{ title: "Clearance" })
@info(#{ version: "1.0" })
@extension("x-porelo-contract", #{
    service: "clearance",
    contract: "Clearance",
    functions: #[
        #{ name: "Clearance", mandatory: true, since: 0 },
    ],
})
namespace Porelo.Clearance;

/** What every call of this contract may answer instead. */
alias Errors = LibraryErrors | Failed;

/** The request of Report. */
model ReportRequest {
    /** Host or address the task asked for. */
    destination: string;
    /** tcp or udp. */
    protocol: string;
    /** The port; absent or 0 when there is none. */
    port?: int64;
    /** Where in the ruleset it was stopped. The watcher passes it on to nobody. */
    prefix?: string;
}

/** The answer of Report. */
model ReportAnswer {
    /** What was decided. */
    verdict: VerdictWord;
}

/**
 * Reports one connection the task's network block stopped, and answers when it is decided: when a person answers or
 * the question runs out. Called by the reader of the blocked packets, which runs inside the container's network
 * namespace and cannot reach the session bus from there. The question goes out to every subscriber before it is decided.
 */
@post
@route("/Clearance/Report")
@extension("x-porelo-function", "Clearance")
op Report(@body request: ReportRequest): ReportAnswer | Errors;

/**
 * What became of a blocked connection.
 *
 * - `allow`: Allow this destination from now on.
 * - `deny`: Leave it blocked.
 * - `timeout`: No answer arrived in time. Treated as deny, but recorded differently.
 * - `withdrawn`: A withdrawal of the destination's name overtook its allow, which then applied nothing; the destination is asked
 *   about again when it comes back.
 */
@extension("x-porelo-words", #["allow", "deny", "timeout", "withdrawn"])
scalar VerdictWord extends string;

/**
 * Where a decision came from.
 *
 * - `prompt`: The prompt Porelo raised on this machine.
 * - `client`: A client over the clearance socket.
 * - `granted`: Nobody was asked: the name had been granted to this run.
 * - `limit`: Nobody was asked: the run had asked as many questions as one person is asked, and the destination stays blocked. A
 *   client can still answer it.
 * - `host`: Nobody was asked: the destination is the host as the task reaches it, where an allow would open every port the host
 *   listens on, or another IPv4 link-local address such as a cloud's metadata service. It stays blocked, and no client
 *   can allow it.
 * - `withdrawal`: Nothing was decided: a withdrawal of the destination's name overtook its allow. Only told to subscribers, with the
 *   verdict withdrawn, and never written to the journal.
 */
@extension("x-porelo-words", #["prompt", "client", "granted", "limit", "host", "withdrawal"])
scalar VerdictSource extends string;

/** The request of Subscribe. */
model SubscribeRequest {}

/** The answer of Subscribe. */
model SubscribeAnswer {
    /**
     * Names the question, for Verdict: pass it back unchanged. Absent on a connection that is no question, since it is
     * settled already or never asked about.
     */
    key?: string;
    /** Host or address the task asked for. */
    destination: string;
    /** The address an allow opens, for Verdict. Absent on a connection reported by the reader. */
    address?: string;
    /** tcp or udp. */
    protocol: string;
    /** The port, 0 when there is none. */
    port: int64;
    /**
     * The name the resolver answered the address for, "" when it answered none. On a question the watcher read itself
     * alone.
     */
    name?: string;
    /**
     * What a person is shown: the name with the address, or the address, each with its port. Absent on a connection
     * reported by the reader.
     */
    shown?: string;
    /** The task's project. Absent on a connection reported by the reader. */
    project?: string;
    /**
     * When it was blocked, ISO-8601; with a verdict, when it was decided. Absent on a connection reported by the reader.
     */
    at?: string;
    /** Where in the ruleset it was stopped. On a question the watcher read itself alone. */
    prefix?: string;
    /**
     * When the watcher gives up, ISO-8601: "" when it never will, and with a verdict, as nothing waits any more. It belongs
     * to the question, not to the packet. Absent on a connection reported by the reader.
     */
    deadline?: string;
    /** What was decided; absent while the question is open. */
    verdict?: VerdictWord;
    /** Where the decision came from; absent while the question is open. */
    source?: VerdictSource;
    /**
     * How many events were dropped since the last one on this stream, because it was read more slowly than they arrived.
     * Absent when none were.
     */
    missed?: int64;
}

/** The events of Subscribe. */
@events
union SubscribeEvents {
    more: SubscribeAnswer,
    last: SubscribeAnswer,
}

/**
 * Every blocked connection of the task, as it happens, for whatever wants to watch - a desktop client, a terminal, the
 * daemon. Both the questions and the answers go out: an answer is the same event carrying a verdict, and a question
 * that ran out is told the same way. Only a stream: one event alone would look like it worked and then deliver
 * nothing ever again.
 *
 * A subscriber is first told the questions put and not yet decided, then what comes, each question and its answer in
 * order. The watcher never waits for a subscriber that stopped reading: what does not fit is counted and told in missed.
 */
@post
@route("/Clearance/Subscribe")
@extension("x-porelo-function", "Clearance")
@extension("x-porelo-stream", "only")
op Subscribe(@body request: SubscribeRequest): SubscribeAnswer | SSEStream<SubscribeEvents> | Errors;

/** The request of Verdict. */
model VerdictRequest {
    /** The question's key, unchanged. */
    key: string;
    /** The address to open when the verdict allows it, from the event. */
    address: string;
    /** Whether to let it through; absent is no. */
    allow?: boolean;
    /**
     * Who answered, as the daemon's own connection established them. The watcher records it as it is given. Absent when
     * nobody established them.
     */
    by?: AnsweredBy;
}

/** The answer of Verdict. */
model VerdictAnswer {
    /** Whether the answer was taken. */
    ok: boolean;
    /** Why it was not taken, in words; absent with ok true. */
    error?: string;
}

/**
 * Answers a question, so a decision can come from somewhere other than the notification Porelo itself raised. It may
 * arrive for a destination nobody asked about, and after a question ran out, which is the only way an expired one is
 * ever answered. The first answer of a person stands.
 */
@post
@route("/Clearance/Verdict")
@extension("x-porelo-function", "Clearance")
op Verdict(@body request: VerdictRequest): VerdictAnswer | Errors;

/**
 * Who answered a question: an owner by owner, a task by project and task together, a caller nobody established by
 * unknown.
 */
model AnsweredBy {
    /** The login of the account that answered. */
    owner?: string;
    /** The project of the task that answered. */
    project?: string;
    /** The container of the task that answered. */
    task?: string;
    /** Why nobody knows who answered. */
    `unknown`?: string;
}
