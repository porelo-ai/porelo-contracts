import "@typespec/http";
import "@typespec/openapi";
import "@typespec/events";
import "@typespec/sse";
import "@typespec/streams";
import "../common/main.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;
using TypeSpec.Events;
using TypeSpec.SSE;

/** Every form a member can take. */
@service(#{ title: "Sample" })
@info(#{ version: "1.2.0" })
@extension("x-porelo-contract", #{ service: "sample", contract: "Sample", functions: #[#{ name: "core", mandatory: true, since: 0 }] })
namespace Porelo.Sample;

/** A closed list in a request. */
enum Color {
    red,
    darkBlue: "dark-blue",
    default,
}

/** A fault. */
model Fault {
    place: string;
    /** How bad. */
    @extension("x-porelo-words", #["low", "very-high", "new"])
    level: string;
}

/** Every form of member.
 * Its second line has a `code` and a [bracket]. */
model Every {
    /** Text. */
    text: string;
    flag: boolean;
    whole: int64;
    fraction: float64;
    color: Color;
    one: Porelo.Common.Shared;
    list: string[];
    models: Fault[];
    deep: Record<Fault[]>;
    withNulls: (string | null)[];
    numbers: Record<int64>;
    free: Record<unknown>;
    any: unknown;
    nullable: string | null;
    nullableModel: Fault | null;
    nullableList: Fault[] | null;
    optionalText?: string;
    optionalFlag?: boolean;
    optionalWhole?: int64;
    optionalFraction?: float64;
    optionalColor?: Color;
    optionalModel?: Fault;
    optionalList?: string[];
    optionalMap?: Record<string>;
    givenText?: string | null;
    givenModel?: Fault | null;
    givenList?: string[] | null;
    givenWhole?: int64 | null;
    @extension("x-porelo-unreadable", "leave-out")
    faint?: int64;
    @extension("x-porelo-unreadable", "leave-out")
    faults?: Fault[];
    `default`?: string;
    `new`?: boolean;
    `for`?: string[];
    hashCode?: string;
    `with-hyphen`?: string;
    self?: Every;
}

model ReadRequest {
    every: Every;
}

model ReadAnswer {
    every: Every;
}

model NothingRequest {}

model NothingAnswer {}

model FollowRequest {
    since?: string;
}

model FollowAnswer {
    lines: string[];
}

@events
union FollowEvents {
    more: FollowAnswer,
    last: FollowAnswer,
}

model WatchRequest {}

model WatchAnswer {
    line: string;
}

@events
union WatchEvents {
    more: WatchAnswer,
    last: WatchAnswer,
}

/** The sample refuses. */
@error
@extension("x-porelo-kind", "refused")
model Refused {
    @statusCode _: 403;
    error: "Refused";
    parameters: {};
}

alias Errors = Refused | Porelo.Common.NotFound;

/** Reads every form. */
@extension("x-porelo-function", "core")
@post
@route("/Sample/Read")
op Read(@body request: ReadRequest): ReadAnswer | Errors;

@extension("x-porelo-function", "core")
@post
@route("/Sample/Nothing")
op Nothing(@body request: NothingRequest): NothingAnswer | Errors;

/** Follows the lines, once or as they come. */
@extension("x-porelo-function", "core")
@extension("x-porelo-stream", "asked")
@post
@route("/Sample/Follow")
op Follow(@body request: FollowRequest): FollowAnswer | SSEStream<FollowEvents> | Errors;

@extension("x-porelo-function", "core")
@extension("x-porelo-stream", "only")
@post
@route("/Sample/Watch")
op Watch(@body request: WatchRequest): SSEStream<WatchEvents> | Errors;
