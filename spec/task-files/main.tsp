import "@typespec/http";
import "@typespec/openapi";
import "../common/main.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;
using Porelo.Common;

/** Files handed to a running task, and files a person takes out of a task. */
@service(#{ title: "TaskFiles" })
@info(#{ version: "1.3" })
@extension("x-porelo-contract", #{
    service: "task-files",
    contract: "TaskFiles",
    functions: #[
        #{ name: "TaskFiles", mandatory: true, since: 0 },
        #{ name: "TakeOut", mandatory: false, since: 3 },
    ],
})
namespace Porelo.TaskFiles;

/** What every call of this contract may answer instead. */
alias Errors =
    | CommonErrors
    | NotRunning
    | FileTooLarge
    | FileDiffers
    | PartOutOfOrder
    | HandInInProgress
    | NoSuchFile
    | ReminderNotAccepted
    | NoSuchPath
    | NotAPlainFile
    | CopyGone
    | FolderRefused;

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
 * A name already in /porelo/files is replaced, and the record says so. The task must be running. This call brings
 * nothing back: TakeOut takes a file out of a task, for the person alone and after the reminder.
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
 * directory. It names the files and never holds their content. It records what HandIn, HandInFetched and TakeBack did; a
 * file copied into a container by other means is not in it, nor is one TakeOut took out.
 */
@post
@route("/TaskFiles/HandIns")
@extension("x-porelo-function", "TaskFiles")
@extension("x-mcp", true)
op HandIns(@body request: HandInsRequest): HandInsAnswer | Errors;

/** The request of TakeOut. */
model TakeOutRequest {
    task: string;
    /**
     * The file's absolute path in the task's container, such as /workspace/shop/report.pdf. One that is not absolute is
     * InvalidParameter naming path. Every part repeats it.
     */
    path: string;
    /**
     * True says that the person was reminded, for this one file, that it comes from an agent and may do harm when it is
     * opened or run, and goes on; a yes to one file is none to another. False is
     * ReminderNotAccepted, before anything is read; left out, null or no truth value it is InvalidParameter naming
     * accepted. Every part repeats it.
     */
    accepted: boolean;
    /** Where the part starts, 0 for the first; below 0 or above the file's bytes is InvalidParameter naming offset. */
    offset: int64;
    /**
     * The copy the first answer named; every later part names it. Absent, a new copy is made, and offset is then 0, or
     * InvalidParameter naming offset.
     */
    copy?: string;
}

/** The answer of TakeOut: one part, and what the whole file is. */
model TakeOutAnswer {
    /** The copy every further part is read from, a name the daemon drew. */
    copy: string;
    /**
     * The last segment of the path asked for. The agent chose it: it is a proposal to show as text, never a path to
     * write to. The person chooses where the file goes; a client takes over no right to run it and never opens it by
     * itself.
     */
    name: string;
    /** The whole file's size. */
    bytes: int64;
    /** The whole file's sha256, lower-case hex. */
    sha256: string;
    /** Where this part starts, as asked. */
    offset: int64;
    /** The part, base64, at most 2 MiB (2 097 152 bytes) decoded; empty only where offset equals bytes. */
    part: string;
}

/**
 * Takes one file out of a task, in parts, for the person alone. Served on the person's own socket only: a task's own
 * socket answers MethodNotFound and its description lacks the call.
 *
 * The first call copies the whole file, answers nothing before the copy is complete, and every part is read from that
 * copy and never from the task again, so the parts fit together though the agent changes the file meanwhile. The limit
 * holds for the bytes read, whatever size the file says it has. The first answer names the copy, the whole file's bytes and its sha256; the caller goes on
 * at offset plus the part's length until it holds bytes, and believes the file only when the sha256 is right. After a
 * lost connection it goes on where it stopped, with the same copy. An empty file is a success with an empty part, and so
 * is an offset equal to bytes. A copy belongs to its task, to that run of it (Task.run) and to its path: with another one it is CopyGone. It stays
 * after the last part, so an answer that was lost can be asked for again, and goes once an offset equal to bytes was
 * answered, when nobody asked for a part for 10 minutes, and when the daemon starts again; CopyGone then says to begin
 * anew, and a new copy may hold other bytes.
 *
 * Every part of the path, links in it too, is followed inside what the task itself sees, a
 * directory a person mounted into it included, and never leads out of that to the host. Only a plain file comes out. The
 * task may be running or stopped, and a stopped one stays stopped. Porelo writes down who took which file out, with its
 * path, bytes and sha256, in a record of its own that HandIns does not list.
 */
@post
@route("/TaskFiles/TakeOut")
@extension("x-porelo-function", "TakeOut")
@extension("x-porelo-since", 3)
@extension("x-mcp", "false only the person takes a file out of a task, after the reminder")
op TakeOut(@body request: TakeOutRequest): TakeOutAnswer | Errors;

/** The request of FilesOf. */
model FilesOfRequest {
    task: string;
    /** The folder's absolute path in the task's container. Absent: /workspace. One that is not absolute is InvalidParameter. */
    path?: string;
    /** Whether files and folders whose name begins with a dot are listed too. Absent: they are not. */
    hidden?: boolean;
    /** The next of the page before. Absent: the first page. */
    from?: int64;
}

/** The answer of FilesOf. */
model FilesOfAnswer {
    /** The folder as it was named, without . and .. in it; a link in it stays. */
    path: string;
    /** The folder above it, absent for the root. */
    parent?: string;
    /** Always /workspace, where the task's work is. */
    home: string;
    entries: TaskFileEntry[];
    /** The from of the entries after these, absent when there are none. */
    next?: int64;
}

/**
 * One file or folder in a folder of a task. Its name is the agent's: show it as text, never as markup, a command or a
 * path of the person's machine, and make characters nobody sees visible, such as those that turn the direction of writing.
 */
model TaskFileEntry {
    /** Its name; what is no valid text and each control character in it is replaced by U+FFFD. */
    name: string;
    /** Its absolute path in the container, to ask with. Absent where a character of the name was replaced: shown, not to be chosen. */
    path?: string;
    /** Whether it opens as a folder; true for a link that leads to one. */
    folder: boolean;
    /** Whether it is a link. */
    link: boolean;
    /**
     * Whether it can be opened, as a folder, or taken out, as a file. False for a link that leads nowhere, for a pipe, a
     * socket or a device, and for what the daemon cannot read.
     */
    readable: boolean;
    /** A plain file's size, through a link the size of the file it leads to. Absent for everything else. */
    bytes?: int64;
}

/**
 * The files and folders in one folder of a task, one level, for the person alone. Served on the person's own socket only:
 * a task's own socket answers MethodNotFound and its description lacks the call.
 *
 * It needs no accepted reminder, since only names and sizes leave the task, never what a file holds. Sorted by name, case
 * ignored, at most 1000 entries in one answer. Each call reads the folder anew, so a page may miss or repeat an entry the
 * agent made or removed meanwhile. The folder asked for, every link in its path and every link in it lead where they lead
 * inside what the task itself sees, a directory a person mounted into it included, and never out of that to the host.
 * The task may be running or stopped, and a stopped one stays stopped. A folder that cannot be read is FolderRefused,
 * as Machine's Folder answers it, never with NO_CHECKOUT.
 */
@post
@route("/TaskFiles/FilesOf")
@extension("x-porelo-function", "TakeOut")
@extension("x-porelo-since", 3)
@extension("x-mcp", "false the person looks through a task's files to take one out")
op FilesOf(@body request: FilesOfRequest): FilesOfAnswer | Errors;

/** HandIn, HandInFetched and TakeBack need a running task. TakeOut and FilesOf never answer it: they serve a stopped one too. */
@error
@extension("x-porelo-kind", "conflict")
model NotRunning {
    @statusCode _: 409;
    error: "NotRunning";
    parameters: {
        task: string;
    };
}

/**
 * The file has more bytes than the task lets through, which 'limit' says: its handInLimit for a file handed in, refused
 * before any byte is kept, its takeOutLimit for TakeOut, refused before any byte is answered.
 */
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

/** A file is taken out only when the person accepted the reminder for it; nothing was read. */
@error
@extension("x-porelo-kind", "refused")
model ReminderNotAccepted {
    @statusCode _: 403;
    error: "ReminderNotAccepted";
    parameters: {
        path: string;
    };
}

/** Nothing stands at that path in the task, or a link there leads nowhere. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchPath {
    @statusCode _: 404;
    error: "NoSuchPath";
    parameters: {
        task: string;
        path: string;
    };
}

/** What stands at a path that is no plain file. */
@extension("x-porelo-words", #["FOLDER", "PIPE", "SOCKET", "DEVICE", "OTHER"])
scalar FileKind extends string;

/** Only a plain file is taken out; 'kind' says what stands there. */
@error
@extension("x-porelo-kind", "invalid")
model NotAPlainFile {
    @statusCode _: 422;
    error: "NotAPlainFile";
    parameters: {
        path: string;
        kind: FileKind;
    };
}

/** The daemon holds no such copy for this task and path any more: begin anew, without copy and at offset 0. */
@error
@extension("x-porelo-kind", "conflict")
model CopyGone {
    @statusCode _: 409;
    error: "CopyGone";
    parameters: {
        copy: string;
    };
}

/**
 * Why a folder is not read: it is not there, is no folder, the account cannot open it, or, for Checkout, git takes it
 * for no repository of this account.
 *
 * One of `NOT_THERE`, `NO_FOLDER`, `NO_ACCESS`, `NO_CHECKOUT`.
 */
@extension("x-porelo-words", #["NOT_THERE", "NO_FOLDER", "NO_ACCESS", "NO_CHECKOUT"])
scalar FolderReason extends string;

/** The folder is not read; 'reason' says why. */
@error
@extension("x-porelo-kind", "refused")
model FolderRefused {
    @statusCode _: 403;
    error: "FolderRefused";
    parameters: {
        path: string;
        reason: FolderReason;
    };
}
