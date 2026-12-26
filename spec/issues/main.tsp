import "@typespec/http";
import "@typespec/openapi";
import "@typespec/streams";
import "@typespec/events";
import "@typespec/sse";
import "../common/errors.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;
using TypeSpec.Events;
using TypeSpec.SSE;

/**
 * The issues service: the commands-and-views interface. A caller reads views, each answered whole,
 * and executes batches of commands, each checked on its expectations before its first write and answered with what
 * became of every command. The token comes with each call over the owner-only socket, lent for that call alone; the
 * adapter keeps no secret, never logs the token and never puts it in an error. The board is named in every call,
 * as IssueTrackers.open(access, board) binds it. Functions: read (Schema, WholeBoard, Reload, Issues, ChangedSince),
 * unlisted (Unlisted), comments (Comments), labels (Labels), execute (Execute), attachments (Attach, Fetch); read is
 * mandatory.
 * The adapter alone owns its durable cache of the board, each issue in it with its cache time, and the one
 * rate-limit gate. Reload is a hard refresh, for a person's reload alone; ChangedSince is a soft one; WholeBoard,
 * Schema, Unlisted and Issues answer from the cache, a cache that holds nothing read anew first, Issues reading
 * from the tracker only an issue the cache does not hold or one an unclear write left. A change token holds a cache
 * time; the caller keeps it beside its board and passes it back, never judging it. A change token from before the
 * last hard refresh, or one the adapter never gave, is answered whole from the cache, never with an error.
 *
 * Every call but Schema and Labels may be asked for as a stream and then answers in several events; each also answers
 * once without one. continues says that another event follows, and token is set in the last event only (continues
 * false).
 * The errors are those of the reads: Execute answers them inside its results.
 *
 * An issue has one name in every call and answer, its ref: the id people of the tracker see, such as
 * web#502 or NOMBA-123456. The adapter alone knows its form and turns it into what the tracker needs, with
 * the board's address each call carries; a caller compares it as a whole and never takes it apart or makes one. The
 * same goes for a parent, a child, a blocker and an issue just created.
 */
@service(#{ title: "Issues" })
@info(#{ version: "3.0" })
@extension("x-porelo-contract", #{
    service: "issues",
    contract: "Issues",
    functions: #[
        #{
            name: "read", mandatory: true, since: 0,
            calls: #["Schema", "WholeBoard", "Reload", "Issues", "ChangedSince"],
        },
        #{ name: "unlisted", mandatory: false, since: 0, calls: #["Unlisted"] },
        #{ name: "comments", mandatory: false, since: 0, calls: #["Comments"] },
        #{ name: "labels", mandatory: false, since: 0, calls: #["Labels"] },
        #{ name: "execute", mandatory: false, since: 0, calls: #["Execute"] },
        #{ name: "attachments", mandatory: false, since: 0, calls: #["Attach", "Fetch"] },
    ],
})
namespace Porelo.Issues;

/** What every call of this contract may answer instead. */
alias Errors =
    | Common.InvalidParameter
    | Common.MethodNotFound
    | Common.Failed
    | RateLimited
    | CredentialRefused
    | NotFound
    | NotSupported
    | Invalid
    | Refused
    | Unreachable
    | NotLoaded
    | Internal;

/** The instance and the token a call is made with, lent for that call alone; api is the instance's address. */
model Access {
    api?: string;
    token: string;
}

/** The request of Schema. */
model SchemaRequest {
    access: Access;
    board: string;
}

/** The answer of Schema. */
model SchemaAnswer {
    schema: Schema;
}

/** What the board holds, answered once. */
@post
@route("/Issues/Schema")
@operationId("Schema")
@extension("x-porelo-function", "read")
op schema(@body request: SchemaRequest): SchemaAnswer | Errors;

/** The request of WholeBoard. */
model WholeBoardRequest {
    access: Access;
    board: string;
}

/** The answer of WholeBoard. */
model WholeBoardAnswer {
    issues: Issue[];
    read: int64;
    continues: boolean;
    token?: string;
}

/** The events of WholeBoard. */
@events
union WholeBoardEvents {
    more: WholeBoardAnswer,
    last: WholeBoardAnswer,
}

/**
 * WholeBoard and ChangedSince cover the board's items, the open issues of the board's scopes that are no items,
 * and the issues off the board that an item waits on; Issue.onBoard tells them apart.
 * WholeBoard answers the board from the cache alone, asking the tracker nothing, with a token that is the cache
 * time of the answer; a cache that holds nothing, or one whose data structures changed version, is read anew first.
 */
@post
@route("/Issues/WholeBoard")
@extension("x-porelo-function", "read")
@extension("x-porelo-stream", "asked")
op WholeBoard(@body request: WholeBoardRequest): WholeBoardAnswer | SSEStream<WholeBoardEvents> | Errors;

/** The request of Reload. */
model ReloadRequest {
    access: Access;
    board: string;
}

/** The answer of Reload. */
model ReloadAnswer {
    issues: Issue[];
    read: int64;
    continues: boolean;
    token?: string;
}

/** The events of Reload. */
@events
union ReloadEvents {
    more: ReloadAnswer,
    last: ReloadAnswer,
}

/**
 * The hard refresh, for a person's reload alone: throws the cache away, reads every repository's issues, the project's
 * items with their values, the project fields and the organization's issue field definitions anew into it, and
 * answers the board as WholeBoard does, with a token that is the cache time of that read.
 */
@post
@route("/Issues/Reload")
@extension("x-porelo-function", "read")
@extension("x-porelo-stream", "asked")
op Reload(@body request: ReloadRequest): ReloadAnswer | SSEStream<ReloadEvents> | Errors;

/** The request of Unlisted. */
model UnlistedRequest {
    access: Access;
    board: string;
}

/** The answer of Unlisted. */
model UnlistedAnswer {
    issues: Issue[];
    failed: Record<Failure>;
    read: int64;
    continues: boolean;
}

/** The events of Unlisted. */
@events
union UnlistedEvents {
    more: UnlistedAnswer,
    last: UnlistedAnswer,
}

/** Every open issue of the board's scopes that is no item: the whole picture only, never a change. */
@post
@route("/Issues/Unlisted")
@extension("x-porelo-function", "unlisted")
@extension("x-porelo-stream", "asked")
op Unlisted(@body request: UnlistedRequest): UnlistedAnswer | SSEStream<UnlistedEvents> | Errors;

/**
 * Which issues beside the ones named are answered too.
 *
 * One of `parent`, `children`, `siblings`, `blockers`.
 */
enum Related {
    parent,
    children,
    siblings,
    blockers,
}

/** The request of Issues. */
model IssuesRequest {
    access: Access;
    board: string;
    refs: string[];
    related: Related[];
}

/** The answer of Issues. */
model IssuesAnswer {
    issues: Asked[];
    missing: string[];
    read: int64;
    continues: boolean;
}

/** The events of Issues. */
@events
union IssuesEvents {
    more: IssuesAnswer,
    last: IssuesAnswer,
}

/**
 * The issues named and, as related asks, those that stand to them; missing names the references the tracker does not
 * know.
 */
@post
@route("/Issues/Issues")
@extension("x-porelo-function", "read")
@extension("x-porelo-stream", "asked")
op Issues(@body request: IssuesRequest): IssuesAnswer | SSEStream<IssuesEvents> | Errors;

/** The request of ChangedSince. */
model ChangedSinceRequest {
    access: Access;
    board: string;
    since: string;
}

/** The answer of ChangedSince. */
model ChangedSinceAnswer {
    changed: Issue[];
    gone: string[];
    whole: boolean;
    failed: Record<Failure>;
    read: int64;
    continues: boolean;
    token?: string;
}

/** The events of ChangedSince. */
@events
union ChangedSinceEvents {
    more: ChangedSinceAnswer,
    last: ChangedSinceAnswer,
}

/**
 * The poll, one call: runs the soft refresh (one quick check of the tracker, reads of only what moved), then answers
 * from the cache the issues whose cache time is after the token's time, the issues that left after it, and a new
 * token. whole is true when the token is from before the last hard refresh or one the adapter never gave; then
 * changed is the whole board. failed names the scopes whose read the tracker refused, read again by the next soft
 * refresh; a failure of the quick check itself is an error, and the caller keeps its token.
 */
@post
@route("/Issues/ChangedSince")
@extension("x-porelo-function", "read")
@extension("x-porelo-stream", "asked")
op ChangedSince(@body request: ChangedSinceRequest): ChangedSinceAnswer | SSEStream<ChangedSinceEvents> | Errors;

/** The request of Comments. */
model CommentsRequest {
    access: Access;
    board: string;
    issue: string;
}

/** The answer of Comments. */
model CommentsAnswer {
    comments: Comment[];
    continues: boolean;
}

/** The events of Comments. */
@events
union CommentsEvents {
    more: CommentsAnswer,
    last: CommentsAnswer,
}

/** The comments of one issue. */
@post
@route("/Issues/Comments")
@extension("x-porelo-function", "comments")
@extension("x-porelo-stream", "asked")
op Comments(@body request: CommentsRequest): CommentsAnswer | SSEStream<CommentsEvents> | Errors;

/** The request of Labels. */
model LabelsRequest {
    access: Access;
    board: string;
    scope: string;
}

/** The answer of Labels. */
model LabelsAnswer {
    labels: Label[];
}

/** The labels of one scope, answered once. */
@post
@route("/Issues/Labels")
@extension("x-porelo-function", "labels")
op Labels(@body request: LabelsRequest): LabelsAnswer | Errors;

/** The request of Execute. */
model ExecuteRequest {
    access: Access;
    board: string;
    batches: Batch[];
    withinMillis: int64;
}

/** The answer of Execute. */
model ExecuteAnswer {
    results: BatchResult[];
    continues: boolean;
}

/** The events of Execute. */
@events
union ExecuteEvents {
    more: ExecuteAnswer,
    last: ExecuteAnswer,
}

/**
 * Never fails for what the tracker answers: every batch has its result.
 * Checks the tracker once before a batch and checks the batch's expectations against the cache just brought up to
 * date; a stale expectation is answered conflict, with nothing sent. Nothing is read back after a write.
 * Asked for a stream, the results come in events under the bound of one event, in the batches' order; a result too
 * large
 * for one event comes without its issues, which the caller reads by name.
 * withinMillis is how long the whole call may take, counted from its arrival, its wait for another call of the board
 * included. Once it is over nothing more is sent: a batch still waiting is notWritten, a command not sent is notSent,
 * one sent without a clear answer is unknown.
 */
@post
@route("/Issues/Execute")
@extension("x-porelo-function", "execute")
@extension("x-porelo-stream", "asked")
op Execute(@body request: ExecuteRequest): ExecuteAnswer | SSEStream<ExecuteEvents> | Errors;

/** The request of Attach. */
model AttachRequest {
    access: Access;
    board: string;
    /** The issue the file is for, in any of the board's scopes; the adapter writes nothing into it. */
    issue: string;
    /**
     * The file to send: an absolute path without a "." or ".." part or "//", not under /proc, /sys or /dev, on which no
     * link is followed, of a regular file. The adapter neither changes nor removes it.
     */
    path: string;
    /**
     * The file's name as the tracker is to show it: at most 255 bytes, no "/", no control character, not "." or "..",
     * with an ending usual for its type, such as .jpg or .jpeg for image/jpeg, in upper or lower case.
     */
    name: string;
    /** Its media type as type/subtype without parameters, one that limits.attachment.attach names. */
    contentType: string;
}

/** The answer of Attach. */
model AttachAnswer {
    /** The attachment's lasting address; absent while continues is true, always there once it is false. */
    url?: string;
    continues: boolean;
}

/** The events of Attach. */
@events
union AttachEvents {
    more: AttachAnswer,
    last: AttachAnswer,
}

/**
 * Sends the file at path to the tracker as an attachment and answers its address. It writes nothing into the issue: the
 * caller writes the address into the issue's body with its next Execute.
 *
 * Asked for a stream, an event with continues true carries nothing and says only that the transfer goes on; the last
 * one carries the answer.
 *
 * A path, name, type or size that is not taken is Invalid before anything is sent; its message names the types taken.
 * An issue the tracker does not know is NotFound with what "issue". A board that takes no attachments answers
 * NotSupported with function "attachments", as an adapter without this function does. Where the answer to the upload
 * was lost, the call is Unreachable and whether the tracker kept the file is unknown; as nothing links it, the caller
 * may attach again.
 */
@post
@route("/Issues/Attach")
@extension("x-porelo-function", "attachments")
@extension("x-porelo-stream", "asked")
op Attach(@body request: AttachRequest): AttachAnswer | SSEStream<AttachEvents> | Errors;

/** The request of Fetch. */
model FetchRequest {
    access: Access;
    board: string;
    /** The issue whose body links the attachment, in any of the board's scopes. */
    issue: string;
    /** The attachment's address, exactly as the issue's body has it. */
    url: string;
    /**
     * The file to write: an absolute path without a "." or ".." part or "//", not under /proc, /sys or /dev, on which
     * no link is followed. Its folder is there and the file is not: the adapter makes it, with mode 0600.
     */
    into: string;
}

/**
 * The answer of Fetch; every member but continues is absent while continues is true, and every one is there once it is
 * false.
 */
model FetchAnswer {
    /**
     * The name the issue's body gives the attachment, else one made from its address; cleaned so that it is a file's
     * name: at most 255 bytes, no "/", no control character, not "." or "..". Its ending need not fit its type.
     */
    name?: string;
    /**
     * Its media type as type/subtype without parameters, as the tracker says it; application/octet-stream where the
     * tracker says none or one of another form.
     */
    contentType?: string;
    /** The bytes written. */
    size?: int64;
    continues: boolean;
}

/** The events of Fetch. */
@events
union FetchEvents {
    more: FetchAnswer,
    last: FetchAnswer,
}

/**
 * Writes an attachment of an issue into the file into and answers what it is. The caller owns the file afterwards; when
 * the call fails, the adapter removes what it wrote of it.
 *
 * Asked for a stream, an event with continues true carries nothing and says only that the transfer goes on; the last
 * one carries the answer.
 *
 * Only an address the issue's body links now is fetched, read from the tracker for this call; every other one is
 * NotFound with what "attachment", and an issue the tracker does not know is NotFound with what "issue". Where the
 * adapter itself wrote that body shortly before and the tracker does not show the link yet, it reads again until it
 * does, for up to 60 seconds, and only then answers NotFound. A path that is not taken, or an attachment larger than
 * limits.attachment allows, is Invalid. An attachment the tracker gives no program is Refused, and its message says why
 * in words for a person. A board that takes no attachments answers NotSupported with function "attachments", as an
 * adapter without this function does.
 */
@post
@route("/Issues/Fetch")
@extension("x-porelo-function", "attachments")
@extension("x-porelo-stream", "asked")
op Fetch(@body request: FetchRequest): FetchAnswer | SSEStream<FetchEvents> | Errors;

/**
 * Why an issue is closed.
 *
 * One of `completed`, `notPlanned`.
 */
enum CloseReason {
    completed,
    notPlanned,
}

/** One issue as the tracker shows it. fields holds each board field's value by the field's name. */
model Issue {
    /**
     * The id people see, and the issue's only name in every call and answer; no two issues share one. 1 to 200
     * characters, without white space, a control character, a colon, a comma or an at sign. For an issue of the board's
     * scopes at most 128 ASCII letters, digits, ".", "_", "#" and "-", a letter or digit first and no "..". It holds a
     * "/", such as other/repo#12, only for an issue outside those scopes, or where the id without one would break this
     * form or name two issues. A caller that does not take such an issue leaves it out and reads the rest.
     */
    ref: string;
    /**
     * Puts issues in the order people of this tracker expect: two keys are compared character by character. 1 to 200
     * characters of printable ASCII. For sorting alone: it need not be unique, and nothing is looked up, stored as a
     * reference or linked by it.
     */
    sortKey: string;
    /**
     * The shortest form in which people of this tracker name the issue inside the project, such as #502, never cut to
     * a width; the ref where there is no shorter one. One line of 1 to 200 characters, none of them a control
     * character. For showing alone: it need not be unique, and nothing is looked up, stored as a reference or linked
     * by it.
     */
    shortName: string;
    /**
     * How a commit message names the issue so that the tracker finds it, such as shop/web#502. 1 to 200
     * characters of printable ASCII without a space, no "-" first and no "..".
     */
    mention: string;
    url: string;
    scope: string;
    version: string;
    updated: string;
    created?: string;
    author?: Author;
    title: string;
    body: string;
    type?: string;
    open: boolean;
    closed?: string;
    closeReason?: CloseReason;
    assignees: string[];
    labels: string[];
    parent?: string;
    children: string[];
    blockedBy: string[];
    onBoard: boolean;
    archived: boolean;
    column?: string;
    movesTo: string[];
    fields: Record<FieldValue>;
    fieldsSet: Record<string>;
}

/** An issue answered by the reference it was asked by, which stays the key even for a scope renamed since. */
model Asked {
    asked: string;
    issue: Issue;
}

/**
 * How an author stands to the repository.
 *
 * One of `owner`, `member`, `collaborator`, `contributor`, `none`.
 */
enum Standing {
    owner,
    member,
    collaborator,
    contributor,
    none,
}

/** Who wrote it. */
model Author {
    name: string;
    standing: Standing;
}

/**
 * The kind of a field's value.
 *
 * One of `text`, `number`, `option`, `date`, `iteration`.
 */
enum FieldValueKind {
    text,
    number,
    option,
    date,
    iteration,
}

/** A field's value: number as its decimal text, date as yyyy-mm-dd, option and iteration by name or title. */
model FieldValue {
    kind: FieldValueKind;
    value: string;
}

/**
 * What the tracker can do.
 *
 * One of `issueTypes`, `severalAssignees`, `closeReasons`, `parents`, `childOrder`, `blockers`, `rank`,
 * `unlisted`, `labelList`, `labelEdit`.
 */
enum Capability {
    issueTypes,
    severalAssignees,
    closeReasons,
    parents,
    childOrder,
    blockers,
    rank,
    unlisted,
    labelList,
    labelEdit,
}

/**
 * The most the tracker takes: characters of each text, and how many of the rest. For an optional number left out the
 * adapter names no limit, and the tracker's own refusal counts; attachment left out says that the board takes none.
 */
model TextLimits {
    title: int64;
    body: int64;
    comment: int64;
    /** The most issues below one parent. */
    children?: int64;
    /** The most blockers of one issue. */
    blockers?: int64;
    /** The most labels of one issue. */
    labels?: int64;
    /** The most characters of a label's name. */
    labelName?: int64;
    /** What Attach and Fetch take; absent, the board takes no attachments. */
    attachment?: AttachmentLimits;
}

/** What a board takes as attachments; every size is in bytes. */
model AttachmentLimits {
    /** Each media type Attach takes, with the largest file of it. */
    attach: Record<int64>;
    /** The largest image Fetch writes. */
    image: int64;
    /** The largest file Fetch writes that is no image. */
    file: int64;
    /** The media types that count as images. */
    images: string[];
    /**
     * The beginnings of the https addresses the tracker serves its attachments under, compared as written. A caller
     * finds the attachments of a text by them; that an address begins so does not say that Fetch takes it, since Fetch
     * judges the whole address.
     */
    addresses: string[];
    /**
     * The adapter's own words for a person who removes an attachment, at most 500 characters of plain text, such as
     * that the file stays at the tracker; absent where there is nothing to say.
     */
    removalNote?: string;
}

/**
 * The option of the priority's field that stands for each word. Each names an option the field has. A word left out has
 * none and cannot be set; an option that stands for no word is read as no priority.
 */
model PriorityOptions {
    highest?: string;
    high?: string;
    medium?: string;
    low?: string;
    lowest?: string;
}

/**
 * The field that holds an issue's priority, and what its options mean. The field's values pass as they are, by the
 * option's name.
 */
model PriorityField {
    /** The field's name. It need not stand in Schema.fields, since it may be the organization's and not the board's. */
    field: string;
    options: PriorityOptions;
}

/**
 * What the board holds: its columns, fields, issue types and scopes, what the tracker can do and how long a text may
 * be.
 */
model Schema {
    columns: string[];
    fields: Field[];
    types: string[];
    scopes: string[];
    capabilities: Capability[];
    limits: TextLimits;
    /**
     * The names of all labels the forge gives a new repository; empty where it gives
     * none, absent where the adapter does not say.
     */
    defaultLabels?: string[];
    /** Absent where the board has no such field; the tracker then keeps no priority. */
    priority?: PriorityField;
}

/**
 * The kind of a field.
 *
 * One of `text`, `number`, `select`, `date`, `iteration`.
 */
enum FieldKind {
    text,
    number,
    select,
    date,
    iteration,
}

/** One field of the board; options are a select's. */
model Field {
    name: string;
    kind: FieldKind;
    options: string[];
}

/** One comment on an issue. */
model Comment {
    ref: string;
    url?: string;
    author?: Author;
    written: string;
    text: string;
}

/** One label of a scope. */
model Label {
    name: string;
    color?: string;
    description?: string;
}

/**
 * A part of an issue.
 *
 * One of `title`, `body`, `type`, `open`, `assignees`, `labels`, `parent`, `children`, `blockedBy`, `onBoard`,
 * `column`, `rank`, `boardField`.
 */
enum PartKind {
    title,
    body,
    type,
    open,
    assignees,
    labels,
    parent,
    children,
    blockedBy,
    onBoard,
    column,
    rank,
    boardField,
}

/** One part of an issue; field names the field for the kind boardField alone. */
model Part {
    kind: PartKind;
    field?: string;
}

/** Commands carried out in their order, once every expectation holds. */
model Batch {
    id: string;
    expectations: Expectation[];
    commands: Command[];
}

/** The version of an issue the caller saw and the parts it relies on. */
model Expectation {
    issue: string;
    seen: string;
    parts: Part[];
}

/** An issue by its reference, or by the local id a batch gave one it creates; exactly one is set. */
model IssueId {
    ref?: string;
    `local`?: string;
}

/** A list of names to hold: exactly, or added and removed. */
model Members {
    exactly?: string[];
    added?: string[];
    removed?: string[];
}

/** A list of issues to hold: exactly, or added and removed. */
model MembersOfIssues {
    exactly?: IssueId[];
    added?: IssueId[];
    removed?: IssueId[];
}

/**
 * Where an issue is put; before and after name the other issue.
 *
 * One of `first`, `last`, `before`, `after`.
 */
enum PositionKind {
    first,
    last,
    before,
    after,
}

/** A place in the board's order; issue is given for before and after. */
model Position {
    kind: PositionKind;
    issue?: IssueId;
}

/**
 * What a command does.
 *
 * One of `createIssue`, `setTitle`, `setBody`, `setType`, `close`, `reopen`, `setAssignees`, `setLabels`,
 * `setParent`, `setChildren`, `setBlockers`, `putOnBoard`, `moveTo`, `rank`, `setField`, `addComment`,
 * `createLabel`, `updateLabel`, `deleteLabel`.
 */
enum CommandKind {
    createIssue,
    setTitle,
    setBody,
    setType,
    close,
    reopen,
    setAssignees,
    setLabels,
    setParent,
    setChildren,
    setBlockers,
    putOnBoard,
    moveTo,
    rank,
    setField,
    addComment,
    createLabel,
    updateLabel,
    deleteLabel,
}

/** What of a label changes; a member left out keeps what stands. */
model LabelEdit {
    name?: string;
    color?: string;
    description?: string;
}

/** One change. Which kinds a member belongs to is said at the member; for every other kind it is left out. */
model Command {
    id: string;
    kind: CommandKind;
    /** every case on an issue; createIssue's local id as issue.local */
    issue?: IssueId;
    /** createIssue, createLabel, updateLabel, deleteLabel */
    scope?: string;
    /** createIssue's title, setTitle, setBody, addComment */
    text?: string;
    /** createIssue's body */
    body?: string;
    /** createIssue, setType */
    type?: string;
    /** close */
    reason?: CloseReason;
    /** setAssignees, setLabels */
    members?: Members;
    /** setChildren, setBlockers */
    issues?: MembersOfIssues;
    /** setParent; absent clears it */
    parent?: IssueId;
    /** moveTo */
    column?: string;
    /** rank */
    position?: Position;
    /** setField */
    field?: string;
    /** setField; absent value clears it */
    value?: FieldValue;
    /** label cases */
    label?: Label;
    /** label cases */
    name?: string;
    /** label cases */
    edit?: LabelEdit;
}

/**
 * Why something failed.
 *
 * One of `rateLimited`, `credentialRefused`, `notFound`, `notSupported`, `invalid`, `refused`, `unreachable`,
 * `notLoaded`, `internal`.
 */
enum FailureKind {
    rateLimited,
    credentialRefused,
    notFound,
    notSupported,
    invalid,
    refused,
    unreachable,
    notLoaded,
    `internal`,
}

/** Why something failed; which of the optional members are given depends on the kind. */
model Failure {
    kind: FailureKind;
    message: string;
    retryAfter?: int64;
    what?: string;
    capability?: string;
    part?: Part;
}

/**
 * What became of a command.
 *
 * One of `done`, `unchanged`, `partly`, `failed`, `unknown`, `notSent`.
 */
enum CommandResultKind {
    done,
    unchanged,
    partly,
    failed,
    `unknown`,
    notSent,
}

/** What became of one command. */
model CommandResult {
    command: string;
    kind: CommandResultKind;
    /** partly, failed, unknown */
    why?: Failure;
    /** unknown: the tracker was asked to the end; never sent again then */
    lookedUp?: boolean;
    /** unknown: the references found, when several match */
    matches?: string[];
}

/**
 * What became of a batch.
 *
 * One of `written`, `conflict`, `notWritten`.
 */
enum BatchResultKind {
    written,
    conflict,
    notWritten,
}

/** What became of one batch. */
model BatchResult {
    batch: string;
    kind: BatchResultKind;
    /** written */
    commands?: CommandResult[];
    /** written: local id -> issue reference */
    created?: Record<string>;
    /** written: command id -> comment reference */
    comments?: Record<string>;
    /** written and conflict */
    issues?: Issue[];
    /** conflict: issue reference -> parts that changed */
    changed?: Record<Part[]>;
    /** notWritten */
    command?: string;
    /** notWritten */
    why?: Failure;
}

/** The tracker limits how often it is asked; retryAfter is in seconds. */
@error
@extension("x-porelo-kind", "unavailable")
model RateLimited {
    @statusCode _: 503;
    error: "RateLimited";
    parameters: {
        retryAfter: int64;
        message: string;
    };
}

/** The tracker refused the token. */
@error
@extension("x-porelo-kind", "refused")
model CredentialRefused {
    @statusCode _: 403;
    error: "CredentialRefused";
    parameters: {
        message: string;
    };
}

/** The tracker does not know what the call names; what says which, "issue" or "attachment" for Attach and Fetch. */
@error
@extension("x-porelo-kind", "unknown")
model NotFound {
    @statusCode _: 404;
    error: "NotFound";
    parameters: {
        what: string;
        message: string;
    };
}

/** The adapter does not serve the function, or the tracker lacks the capability, that the call needs. */
@error
@extension("x-porelo-kind", "not-supported")
model NotSupported {
    @statusCode _: 501;
    error: "NotSupported";
    parameters: {
        function?: string;
        capability?: string;
        message?: string;
    };
}

/** The tracker cannot take what the call asks; part names where. */
@error
@extension("x-porelo-kind", "invalid")
model Invalid {
    @statusCode _: 422;
    error: "Invalid";
    parameters: {
        part?: Part;
        message: string;
    };
}

/** The tracker refused what the call asks; part names where. */
@error
@extension("x-porelo-kind", "refused")
model Refused {
    @statusCode _: 403;
    error: "Refused";
    parameters: {
        part?: Part;
        message: string;
    };
}

/** The tracker did not answer. */
@error
@extension("x-porelo-kind", "unavailable")
model Unreachable {
    @statusCode _: 503;
    error: "Unreachable";
    parameters: {
        message: string;
    };
}

/** The board is not loaded. */
@error
@extension("x-porelo-kind", "unavailable")
model NotLoaded {
    @statusCode _: 503;
    error: "NotLoaded";
    parameters: {
        message: string;
    };
}

/** The adapter itself failed. */
@error
@extension("x-porelo-kind", "failed")
model Internal {
    @statusCode _: 500;
    error: "Internal";
    parameters: {
        message: string;
    };
}
