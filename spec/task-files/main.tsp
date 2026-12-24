import "@typespec/http";
import "@typespec/openapi";
import "../common/main.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;
using Porelo.Common;

/** Files handed to a running task. */
@service(#{ title: "TaskFiles" })
@info(#{ version: "1.2" })
@extension("x-porelo-contract", #{
    service: "task-files",
    contract: "TaskFiles",
    functions: #[
        #{ name: "TaskFiles", mandatory: true, since: 0 },
    ],
})
namespace Porelo.TaskFiles;

/** What every call of this contract may answer instead. */
alias Errors = CommonErrors | NotRunning | FileTooLarge | FileDiffers | PartOutOfOrder | HandInInProgress | NoSuchFile;

/** One line of a task's hand-in record. */
model HandIn {
    /** "given", "replaced" (a file of that name was there and is replaced) or "taken back". */
    event: string;
    file: HandedFile;
}

/** The request of HandIn. */
model HandInRequest {
    task: string;
    /** A plain file name: not empty, at most 255 bytes, no '/', not starting with '.', no control characters. */
    name: string;
    /** The whole file's size. */
    bytes: int64;
    /** The whole file's sha256, lower-case hex. */
    sha256: string;
    /** Where this part starts. */
    offset: int64;
    /** The part, base64. */
    part: string;
}

/** The answer of HandIn. */
model HandInAnswer {
    /** Bytes the daemon holds for this file. */
    received: int64;
    /** Set once the last part made it complete and it is in the task. */
    file?: HandedFile;
}

/**
 * Hands a file to a running task. It appears in the container as /porelo/files/<name>, owned by root and
 * readable by the agent, which cannot change or remove it, and it appears whole or not at all: nothing reaches
 * the task until the last part has arrived and the content's sha256 is what the caller said.
 *
 * In parts, because a reply is one message: a whole request, the JSON around 'part' included, may be at most
 * 8 MiB (8 388 608 bytes), so a part's base64 stays below about 8 000 000 characters. Any part from 1 byte up
 * is accepted; parts of at most 2 MiB decoded are recommended, and a client on a slow link sends smaller ones.
 * Every part repeats name, bytes and sha256, and 'offset' is where it starts. A client on another machine
 * carries bytes over this, never a path, so the same call works from anywhere the socket reaches.
 *
 * A part whose offset is not what the daemon holds for that name, bytes and sha256 is refused as
 * PartOutOfOrder, which says where to go on: a client resumes there after a lost connection. A hand-in nobody
 * continues for 10 minutes is dropped, and the record says nothing of it - it never reached the task. A second
 * hand-in of the same name with other bytes or sha256 while one is in flight is refused as HandInInProgress. A file
 * HandInFetched is handing in never holds this call back, whatever its name.
 *
 * A name already in /porelo/files is replaced, and the record says so. The task must be running. Nothing comes
 * back out of a task through this or any other method here.
 */
@post
@route("/TaskFiles/HandIn")
@operationId("HandIn")
@extension("x-porelo-function", "TaskFiles")
@extension("x-mcp", "false what a person hands into a task")
op handIn(@body request: HandInRequest): HandInAnswer | Errors;

/** The request of HandInFetched. */
model HandInFetchedRequest {
    /**
     * As HandIn takes it, and without a format character or a line or paragraph separator (Unicode Cf, Zl and Zp),
     * which are InvalidParameter naming name.
     */
    name: string;
    /** The whole file's size. */
    bytes: int64;
    /** The whole file's sha256, lower-case hex. */
    sha256: string;
    /** Where this part starts. */
    offset: int64;
    /** The part, base64. */
    part: string;
    /**
     * The address the file was fetched from: https, without a user, a query, a fragment or a control character, at most
     * 2048 characters. Anything else, an empty one too, is InvalidParameter naming from.
     */
    from: string;
}

/** The answer of HandInFetched. */
model HandInFetchedAnswer {
    /** Bytes the daemon holds for this file. */
    received: int64;
    /** Set once the last part made it complete and it is in the task. */
    file?: HandedFile;
}

/**
 * Hands a file a task's porelo-mcp fetched into that task, and says from which address. Served only on a task's own
 * socket, and only for that task, which is the socket's and never a parameter; any other socket answers MethodNotFound
 * and its description lacks the call.
 *
 * The file appears, its parts are sent and resumed, and a call is refused as HandIn says. Every part repeats from too.
 * One fetched file at a time is handed into a task: while one is unfinished, a part of another name, or of the same
 * name with other bytes, sha256 or from, is refused as HandInInProgress, which names the unfinished one. One nobody
 * continues for 10 minutes is dropped, as with HandIn. from is kept and shown as porelo-mcp said it, never checked
 * against what was fetched.
 *
 * A fetched file replaces only a fetched one: a name that holds a person's or Porelo's file is refused as
 * FileNameRefused, also with the last part when that file came while the parts were sent.
 */
@post
@route("/TaskFiles/HandInFetched")
@extension("x-porelo-function", "TaskFiles")
@extension("x-porelo-since", 2)
@extension("x-mcp", "false porelo-mcp's own call to hand in what it fetched, never an agent's tool")
op HandInFetched(@body request: HandInFetchedRequest): HandInFetchedAnswer | Errors;

/** The request of TakeBack. */
model TakeBackRequest {
    task: string;
    name: string;
}

/** The answer of TakeBack. */
model TakeBackAnswer {
    file: HandedFile;
}

/** Takes a handed-in file out of /porelo/files again. The task must be running. */
@post
@route("/TaskFiles/TakeBack")
@extension("x-porelo-function", "TaskFiles")
@extension("x-mcp", "false what a person hands into a task")
op TakeBack(@body request: TakeBackRequest): TakeBackAnswer | Errors;

/** The request of HandIns. */
model HandInsRequest {
    task: string;
}

/** The answer of HandIns. */
model HandInsAnswer {
    `record`: HandIn[];
}

/**
 * Every hand-in, replacement and removal under a task's name, oldest first: of every run that carried the
 * name, told apart by 'run' - and also after the task is gone, since the record is kept in the state
 * directory. It names the files and never holds their content. It records what these methods did; a file
 * copied into a container by other means is not in it.
 */
@post
@route("/TaskFiles/HandIns")
@extension("x-porelo-function", "TaskFiles")
@extension("x-mcp", true)
op HandIns(@body request: HandInsRequest): HandInsAnswer | Errors;

/** A file goes only to a running task, and only a running task gives one back. */
@error
@extension("x-porelo-kind", "conflict")
model NotRunning {
    @statusCode _: 409;
    error: "NotRunning";
    parameters: {
        task: string;
    };
}

/** The file has more bytes than the task's handInLimit. Refused before any byte is kept. */
@error
@extension("x-porelo-kind", "invalid")
model FileTooLarge {
    @statusCode _: 422;
    error: "FileTooLarge";
    parameters: {
        bytes: int64;
        limit: int64;
    };
}

/** The parts did not add up to the sha256 that was said, or ran past 'bytes'. Nothing was placed. */
@error
@extension("x-porelo-kind", "invalid")
model FileDiffers {
    @statusCode _: 422;
    error: "FileDiffers";
    parameters: {
        expected: string;
        actual: string;
    };
}

/** The part does not start where the daemon is: go on at 'received'. */
@error
@extension("x-porelo-kind", "conflict")
model PartOutOfOrder {
    @statusCode _: 409;
    error: "PartOutOfOrder";
    parameters: {
        name: string;
        received: int64;
    };
}

/**
 * Another file is being handed in: 'received' of its 'bytes' are here. For HandIn it has the name asked; for
 * HandInFetched it is the task's one unfinished fetched file, whatever its name, and 'name' is that file's.
 */
@error
@extension("x-porelo-kind", "conflict")
model HandInInProgress {
    @statusCode _: 409;
    error: "HandInInProgress";
    parameters: {
        name: string;
        received: int64;
        bytes: int64;
    };
}

/** The task holds no handed-in file of that name. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchFile {
    @statusCode _: 404;
    error: "NoSuchFile";
    parameters: {
        task: string;
        name: string;
    };
}
