import "@typespec/http";
import "@typespec/openapi";
import "@typespec/openapi3";
import "@typespec/json-schema";

using Http;
using OpenAPI;

/** Serves a project's planning board - its workflow, stories and issues kept in a tracker or in a local directory - to the person's programs on the same computer. The planner listens on no port, only on two Unix sockets in porelo-planner of the account's runtime directory (XDG_RUNTIME_DIR, else /run/user/<uid>), the folder of mode 0700 and each socket of mode 0600, so only the account reaches them; the caller is fixed by the socket a call came through, never by a header. planner.sock is the person's: every operation is served there, with no token and no signature, and every call over it is the person's. tasks.sock is the tasks': it serves GET /run without a signature and, with a task's signature, the operations marked `x-mcp: true` whose path names a project, but those marked `x-porelo-task` too, and GET /openapi; a call there without a valid signature answers 401, one of any other operation 403 NotForAgents, as said below, and a call over either socket answers 401 with an empty body when its body is larger than 1056672 bytes, the longest title and text a request takes with their JSON; a call may take fewer, as it says, and attachFile alone takes more, a file of at most 25000000 bytes, a larger one answered 413 AttachmentTooLarge. Every call sends `Host: localhost`, the one value taken. A Porelo task calls in the task form: `Porelo-Task-Signature: porelo-service-planner-task-request-1;t=<time>;n=<nonce>;s=<sshsig>`: the UTC time in seconds in decimal, no leading zero, at most 60 s off the planner's clock; 16 random bytes as nonce, each taken once; and an OpenSSH signature (SSHSIG) in the namespace porelo-service-planner, made with the task's key and carrying its certificate. Nonce and signature are base64url without padding, in their one canonical form. It signs the ASCII label porelo-service-planner-task-request-1 and one zero byte, then each of these fields as its length in four bytes, big endian, and its bytes - the method, the raw request target as sent (the path and, when there is one, `?` and the raw query), the Host header (localhost), the Content-Type header (empty when absent), the SHA-256 of the body as sent (of no bytes when absent), the time as in the header and the nonce - and last the run field: the SHA-256 of the 32 bytes GET /run answers on tasks.sock, new at each start of the planner, which binds the signature to this run, so a signature made for an earlier run answers 401 NotCertified and its signer asks GET /run again. A request with two such headers, with an Authorization header, with a Host other than localhost, or with a malformed or late signature answers 401 with an empty body. The signature's key is an OpenSSH user certificate whose one principal is `task:<project>:<task>`; that project must be the one in the path, and for GET /openapi, which names none, it is the project judged for. A signature without such a certificate, with not exactly one such principal, or of another project than the path's answers 401 NotCertified before Porelo is asked. porelod then judges the signature for that project over its socket (VerifySignature, service planner): the certificate issued by a key that certifies the project's tasks, the organization's for its project or in a project of no organization that of the person's own identity card, and valid now. A signature Porelo refuses answers 401 NotCertified with Porelo's reason, and so does one Porelo cannot judge, because porelod does not answer, saying so; the window's calls go on either way. A task may call only the operations marked `x-mcp: true` whose path names a project, and GET /openapi; any other operation answers 403 NotForAgents before its body is read, GET /plans among them, which names no project to hold a task's certificate to and would read every project's plans. An operation marked `x-porelo-task` with `false` and the reason is not for a task either, though its `x-mcp` is true for an agent that calls for the person over planner.sock: a task's call of it answers 403 NotForAgents before its body is read, and porelo-mcp offers it to no task. Of the operations a task may call, it is served those its grant and the project's file allow: each says in `x-mcp-access` whether it is `read`, which writes nothing to the tracker or to a plan, though it may have the planner read the tracker anew, or `write`; the planner names the operation and its access to Porelo with each call, and one Porelo does not allow answers 403 OperationNotGranted. The planner itself answers so to a task whose role holds the right `plan`, for every `write` that does not need that right, and to a deputy the person switched off, for every `write` but answerNeedsYou and reportTask, which answer it NotThisPlan (404). GET /openapi is no operation in this sense and open to every certified task. While Porelo verifies four task calls, a further one answers 503 VerifierBusy at once, with `Retry-After: 1`, and asks no porelod. A task never puts an issue or a story into a closed state of the workflow, nor into a state behind a reading state: one later in the workflow's order than the first reading state, the state of a work rule whose role reads, such as Reading. Judged is each state the call names, the destination and those passed on the way, wherever the item stands, for a new issue as for one that stands; while the project's work rules are not read, every state a task names is refused. Such an item answers 403 PersonOnly before it is judged - in moveIssues and applyBoardChange as that item's refusal alone, the batch's other items going on, in createIssue as the call's answer. One task may do more, the person's assistant, which startAssistant starts: it puts an issue or a story that stands into a closed state other than the workflow's first, which rejects it, and one that stands or a new issue into an open state behind a reading state, while the work rules are read. Never into the first closed state, which completes the work, so in a workflow of one closed state it closes nothing; and it makes no new issue in a closed state. The planner knows it by the exact key it started it under in that project, while Porelo's list of tasks names it: an assistant that ended or was replaced, a task of a like name or key, a plan's assistant and a task the list does not name are bound as every other, and while the list cannot be read such a call answers TasksUnreadable. That is judged when the call is taken: a save queued then is written also after the task ended. Its move has the effects of the person's own, so work of a released plan that waited for the item may start; it answers no reading and approves no push. What a task's call writes names its caller `task:<project>:<task>`: the save's line in the planner's log, and in a tracker's store one comment per write on each issue or story it changed, made as soon as that write stands, opening with `<!-- porelo:caller -->` and naming the caller and what changed, a move from the state the item stood in right before it (a move into that same state is named nowhere); a comment the task writes itself opens with its task's name and holds no `<!--`. A call that fails on a fault the planner answers by no other name answers 500 with the problem `urn:porelo-planner:Unexpected` and fixed words, the same for every such fault; the planner's log names the cause. */
@service(#{ title: "Porelo Planner" })
@info(#{ version: "9.0" })
@server(
  "http://localhost",
  "Over the Unix socket planner.sock (the person) or tasks.sock (a task), never a port."
)
@tagMetadata(#[
  #{
    name: "tracker",
    description: "The project's board as its tracker holds it: its workflow, stories and issues, their saves and the questions about them. No answer of this group tells of a plan, a run or a task but where an operation says so.",
  },
  #{
    name: "plan",
    description: "What the planner keeps beside the board: the work rules, plans, runs, the tasks it starts and the questions about them. An operation of this group passes a refusal of the board on as the tracker group answers it.",
  },
  #{
    name: "service",
    description: "What belongs to neither group: the planner's health and log, its list of projects, the stream of changes, the mock mode and this description.",
  }
])
@extension(
  "x-porelo-contract",
  #{ service: "planner", contract: "Planner", functions: #[] }
)
@useAuth(NoAuth | taskSignature)
namespace Porelo.Planner;

/** A Porelo task's OpenSSH signature of the request, made with its certified key in the namespace porelo-service-planner, as the description of the API gives its form, bound to this run of the planner by the digest of the bytes GET /run answers; sent over tasks.sock alone. A missing, malformed, repeated, late or replayed signature answers 401 with an empty body, one whose certificate names no one principal of the project in the path, or that Porelo does not certify for it, 401 NotCertified, an operation not marked for agents 403 NotForAgents, and a call while four are being verified 503 VerifierBusy. */
model taskSignature is ApiKeyAuth<
  ApiKeyLocation.header,
  "Porelo-Task-Signature"
>;

@minLength(32)
@maxLength(32)
@JsonSchema.contentEncoding("binary")
scalar RunBytes extends string;

/** The name of a project or a repository. */
@pattern("^[a-z0-9][a-z0-9._-]{0,99}$")
scalar Name extends string;

/** The name of an agent the work rules make responsible for repositories, such as `Planner`, written as a placement's `lane` names it. */
@minLength(1)
@maxLength(255)
scalar PlanAgentName extends string;

/** A story's identifier, as the project's tracker or its local store names it, such as `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short form to show its `shortName`. */
@pattern("^(?!.*\\.\\.)[A-Za-z0-9][A-Za-z0-9._#-]{0,127}$")
scalar StoryId extends string;

/** Puts stories and issues in the order people of the tracker expect: two keys are compared character by character. For sorting alone: it need not be unique, and nothing is looked up, stored as a reference or linked by it. */
@pattern("^[ -~]{1,200}$")
scalar SortKey extends string;

/** The shortest form in which people of the tracker name a story or an issue inside the project, such as `#502`, never cut to a width; the whole id where there is no shorter one, for a store without an adapter and in the mock mode. One line. For showing alone: it need not be unique, and nothing is looked up, stored as a reference or linked by it. */
@pattern("^[^\\x00-\\x1f\\x7f-\\x9f\\u2028\\u2029]{1,200}$")
scalar ShortName extends string;

/** The format a store writes its texts in, an open name: MARKDOWN for a tracker's and the local directory store, PLAIN, or a store's own. A reader shows a format it does not know as plain text. */
@pattern("^[A-Z][A-Z0-9_]{0,31}$")
scalar TextFormat extends string;

/** An issue's identifier, as the project's tracker or its local store names it, such as `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short form to show its `shortName`. */
@pattern("^(?!.*\\.\\.)[A-Za-z0-9][A-Za-z0-9._#-]{0,127}$")
scalar IssueId extends string;

/** A story's run, drawn by the planner when the run starts and kept while it stands; opaque to the window, which compares it only for equality. */
@pattern("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")
scalar RunId extends string;

/** The caller's own key of this save, drawn once for it, such as a random UUID. The same key with the same content answers as the first call did and makes nothing new, also after the planner restarted; a repeat while the first call still runs waits for it. So a save that was queued and then refused needs a new key to be sent anew: its old key answers that it was queued, and sends nothing. A call itself refused with nothing written frees its key. The same key with other content, or from another caller, is refused as RequestKeyReused and writes nothing; `confirm` is content. So is a key whose save is no longer kept: the board is read before anything is sent again. `GET /projects/{project}/saves/{save}` takes the key in place of the save's id. The key stays with the planner and is written into no issue. The newest 1000 ended saves of a project are kept; in a project without an adapter they are kept only until the planner stops. */
@minLength(1)
@maxLength(128)
@pattern("^[A-Za-z0-9][A-Za-z0-9._-]{0,127}$")
scalar RequestKey extends string;

/** A save's group of commands, drawn by the planner when the window's save is taken; opaque to the window, which compares it only for equality and sends it back to resend or drop the group. */
@pattern("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")
scalar SaveId extends string;

/** The store's revision the answer was read at; opaque to the window, which compares it only for equality. At most 200 printable characters without spaces, however many repositories the project has, since the window sends it back as the `Last-Event-ID` header. */
@pattern("^[!-~]{1,200}$")
scalar Revision extends string;

/** An item's own stored edit basis, opaque to the window, which compares it only for equality: two equal versions of one item mean its own stored state is unchanged. A value it takes from another item, such as a sub-issue's inherited worker or a story's state its issues give, is not part of it; neither is a comment or another item's change. 40 or 64 lower-case hexadecimal characters: a store gives a SHA-256 of the item's own stored state. */
@pattern("^([0-9a-f]{40}|[0-9a-f]{64})$")
scalar Version extends string;

/** The new version of each item a write changed, by item id, read from the board the save left, in the form `seen` takes: the items the write targets, any item it made, and every story that held or now holds an issue it wrote, so a next write that changes such a story's list finds its version here. A caller sends its next write's `seen` from it and needs no read between two writes. An item the board no longer holds as one item is left out. If the read-back fails, items whose new versions are unknown are left out. A write that changes nothing answers its targets' current versions. The keys are the planner's own item ids, so no pattern is repeated for them here and an agent's tool takes the answer whole. */
model WrittenVersions {
  ...Record<Version>;
}

/** The versions the person saw, by item id: the edit basis a write is checked against. The planner determines the write's targets, the items whose own stored state it changes, each request schema naming them; a target whose version here differs from the one it stands at is refused (ItemChanged), and a target without an entry is refused (BasisIncomplete), never taken as one not to check. An entry for an item that is no target is not checked, so a window may send the version of every item it showed. Always present; `{}` for a write without targets. At most 2000 entries, so the check of one write never holds an unbounded map: the most targets a write can name, a full batch of moves each carrying its story's issues, is far larger, while a window sends the versions of the items it acts on; an object of more entries is refused like one that names no versions. */
@JsonSchema.maxProperties(2000)
model Seen {
  ...Record<Version>;
}

/** A label's name as the tracker holds it: 1 to 1,000 characters, of which the tracker may take fewer, without a control character, a character that hides or turns text - a format, zero-width or bidi character, a soft hyphen (U+00AD), a combining grapheme joiner (U+034F), the Mongolian vowel separator (U+180E) or a tag character (U+E0000 to U+E007F) -, or a line or paragraph separator. The pattern is read without the u flag, so a tag character stands in it as its UTF-16 surrogate pair. */
@minLength(1)
@maxLength(1000)
@pattern("^(?:(?!\\uDB40[\\uDC00-\\uDC7F])[^\\x00-\\x1f\\x7f-\\x9f\\xad\\u034f\\u061c\\u180e\\u200b-\\u200f\\u202a-\\u202e\\u2060-\\u2064\\u2066-\\u206f\\ufeff\\u2028\\u2029]){1,1000}$")
scalar LabelName extends string;

/** An item's labels on its tracker, in the store's order, each at most once: the topic labels and any label of the person's own, which the planner shows and keeps but never sets. A label the tracker holds whose name is no LabelName is left out here and stays on the tracker, never written. Empty where the store holds none. */
@maxItems(1000)
model Labels is LabelName[];

/** One of the nine labels every repository of a project carries, the labels the planner sets: the seven topic labels and the two platform labels, windows (WSL included, which has no label of its own) and macos. Where this description speaks of the topic labels, it means all nine. */
enum TopicLabel {
  documentation,
  security,
  tests,
  build,
  dependencies,
  performance,
  usability,
  windows,
  macos,
}

/** The topic labels an item carries after the write, each at most once: a topic label named is put on, one left out is taken off, and a label outside the topic labels that the item carries already stays as it is. A name outside the topic labels is refused, as LabelNotAllowed on an edit and as IssueNotAllowed (field labels) on a new issue, and so is a name given twice (EditNotAllowed or IssueNotAllowed, field labels). */
@JsonSchema.uniqueItems
@maxItems(9)
model TopicLabels is TopicLabel[];

/** An item a write changes, with the version it stands at. */
model Target {
  /** An issue's or a story's id. */
  id: string;

  version: Version;
}

/** A target an ItemChanged refusal names, as the store holds it now: exactly one of issue, story and unlisted, with gone false; or gone true and none of them when the store holds no one readable item by that id any more. */
model ChangedItem {
  id: string;
  gone: boolean;
  issue?: Issue;
  story?: Story;
  unlisted?: UnlistedIssue;
}

@extension("x-porelo-request", true)
model Level {
  /** How much the planner's log holds, the least first; INFO when none was set. */
  level: LogLevel;
}

model Health {
  status: "UP";

  /** The planner's package version, as its .deb and .rpm carry it; a snapshot built locally ends in `+local.` and the minute it was built (UTC, YYYYMMDDHHMM). */
  @example("0.1.0~snapshot.36")
  @pattern("^(0|[1-9][0-9]*)(\\.(0|[1-9][0-9]*)){2}(~snapshot\\.(0|[1-9][0-9]*)(\\+local\\.[0-9]{12})?)?$")
  version: string;

  /** The commit the planner was built from; null for a build without a Git checkout. */
  @pattern("^[0-9a-f]{40}$") commit: string | null;

  /** Whether porelod answers the planner now; while it does not, task records, reports and reviews are unread and no task's call is let through. Always false in the mock mode. */
  poreloAnswers: boolean;

  /** The planner's log file, an absolute path; absent where it keeps none, as in the mock mode. */
  log?: string;
}

/** Whether this computer, the WSL distribution on Windows, has what plans need, as Porelo reads it. READY, the Matrix homeserver is installed: the planner makes plans. HOMESERVER_REMOVING, it is being removed: plans are read and go on until it is gone, and no draft is released. HOMESERVER_MISSING, it is not installed, or not completely: a story's tasks run one after the other with no plan, whatever else is installed. UNREADABLE names why it cannot be read: the planner then makes no plan write and the board still reads and moves. The mock mode answers READY. */
model Installation {
  @extension(
    "x-porelo-words",
    #["READY", "HOMESERVER_REMOVING", "HOMESERVER_MISSING", "UNREADABLE"]
  )
  kind: string;

  /** Under UNREADABLE, why the installation cannot be read. */
  reason?: string;
}

/** One project of Porelo's list and where the planner stands to it. */
model ProjectRow {
  /** The project's name. */
  name: string;

  /** open, opening, unreadable and vaultLocked are those of a project planned here; elsewhere, one another host carries; unknown, one whose host Porelo has not said yet; noRepository, one Porelo lists without a repository, which is not planned since it needs one. */
  @extension(
    "x-porelo-words",
    #[
      "open",
      "opening",
      "unreadable",
      "vaultLocked",
      "elsewhere",
      "unknown",
      "noRepository"
    ]
  )
  state: string;

  /** How many items ask the person: the issues a run of the planner raised for the person, from its work record, each open analysis that asks, once however many stories it has, each running plan that reached its usage bound, plus the lines of the project's held saves as listHeldSaves answers them, from its outbox, with no board read; only for an open project, and absent while either cannot be read. An issue a person took over by hand since counts until the project's board is read. */
  @minValue(0) @maxValue(2147483647) needsYou?: int64;

  /** How many runs of the planner are at work in the project, from its work record, with no board read; only for an open project. */
  @minValue(0) @maxValue(2147483647) atWork?: int64;

  /** The name Porelo's list gives the host that carries the project; only for elsewhere. */
  host?: string;

  /** Each open analysis of the project, from its making until it is accepted or ended, the oldest first, answered with no board read; only for an open project, empty where it has none, and absent while they cannot be read. */
  analyses?: OpenAnalysis[];
}

/** An analysis neither accepted nor ended. */
model OpenAnalysis {
  analysis: AnalysisId;
  stories: StoryId[];
  standing: AnalysisStanding;

  /** The task of each of its agents that has one, by its machine, its project on Porelo and its name; empty before the start. */
  tasks: AnalysisTask[];

  /** The id of the draft of a plan the analysis belongs to; absent where it belongs to none. */
  @pattern("^[a-z0-9-]{1,64}$") plan?: string;
}

/** A project's workflow. */
model Workflow {
  revision: Revision;

  /** As the Board's confirmedAt, at the time of this read. */
  @format("date-time") confirmedAt: string | null;

  lookFailure?: LookFailure;
  tracker: Tracker;

  /** The states in workflow order. */
  states: State[];

  /** The board's columns in order. */
  phases: Phase[];

  /** What was found wrong reading the workflow, and each story, issue or reference left out because it could not be read, in the planner's words. The rest of the board is answered. */
  faults: string[];

  /** Whether the store keeps a move's `reason` with the item it closes; a window offers the reason only when true and reads an answer without it as false. */
  reasons: boolean;
}

/** One state of the workflow. */
model State {
  name: string;

  /** What the workflow marks the state as: CLOSED, WORKING while somebody works in it, REVIEW for the one state that waits for the person's review, else WAITING. */
  @extension("x-porelo-words", #["WAITING", "WORKING", "REVIEW", "CLOSED"])
  kind: string;

  /** Whether moving an issue into the state needs a stage record. An open story's state is derived from its issues: building starts in the first measured open state, the open state before it is the backlog, and a story waits for review in the state of the kind REVIEW. */
  measured: boolean;

  /** The label of the box the board shows for a waiting or closed state at the top of its phase's column; a story dropped on it moves into the state. A waiting state's box takes an open story from a state before it in the workflow, in any phase, a closed state's box any open story. Absent when the state takes no drop but a working state's start, which no box stands on. */
  @maxLength(40) box?: string;

  /** Whether the state is the pre-analysis, in which a story without issues, or only with issues closed as not planned, stands until its first issues are made; absent reads as false. At most one state carries it, and its `kind` is WORKING. */
  preAnalysis?: boolean;
}

/** One column of the board and its states. */
model Phase {
  name: string;

  /** The names of the column's states, in order. */
  states: string[];
}

/** How work is done in the project's working states. */
model WorkRules {
  /** The sound work rules, in the order of the project's file. */
  rules: WorkRule[];

  /** What was found wrong reading the work rules, in the planner's words; a rule at fault is left out of `rules`, and the board is shown and changed without it. */
  faults: string[];
}

/** How work is done in a working state. */
model WorkRule {
  /** The working state. */
  state: string;

  /** The states work may start from. */
  from: string[];

  /** The state a story or issue reaches when the work is done. */
  done: string;

  /** The state that follows the done state, or null when none does. */
  then: string | null;

  /** The state a blocked work goes to, or null when none is named. */
  blocked: string | null;

  /** Whether one task works the whole story or one each repository. */
  @extension("x-porelo-words", #["story", "repository"]) per: string;

  /** The ways the work may run, such as SHELL, AGENT or UNATTENDED. */
  modes: string[];

  /** The work order given to the task. */
  order: string;

  /** The model for each agent, in order of preference. */
  models: Record<string>;

  /** What the work results in, where the rule names it: ANALYSIS or ESTIMATE, for which a start makes an analysis in place of tasks, or READINESS, a check a task makes; absent for a rule that names none. */
  @extension("x-porelo-words", #["ANALYSIS", "ESTIMATE", "READINESS"])
  result?: string;
}

/** Why the planner's last look at the tracker failed. The board stays as confirmedAt says; the planner looks again by itself, for a rate limit not before retryAt. Absent after a look that answered. */
model LookFailure {
  /** RateLimited when the tracker's rate limit is reached, Unreachable when the tracker or the adapter could not be reached, Refused when the tracker refused the look. */
  @extension("x-porelo-words", #["RateLimited", "Unreachable", "Refused"])
  kind: string;

  /** What the tracker or the adapter said, with no secret in it. */
  @maxLength(1000) message: string;

  /** For a rate limit, the time the planner looks again; absent when the tracker named none. */
  @format("date-time") retryAt?: string;
}

/** The whole board at one revision, as an event of the stream carries it - the workflow, the project's repositories, the stories and the issues in no story. */
model Board {
  revision: Revision;

  /** When the tracker last confirmed the board, by a whole read or by a look at its changes that answered. Null while the source has not confirmed the board. A start reads the adapter's WholeBoard view from its cache; the planner keeps the board in memory. A look that fails keeps the time, and lookFailure says why. */
  @format("date-time") confirmedAt: string | null;

  lookFailure?: LookFailure;
  tracker: Tracker;

  /** The priorities the tracker offers, the highest first; only these can be set. Empty where it has none. */
  @maxItems(5) priorities: Priority[];

  /** What the board takes as attachments, or null where it takes none: a project kept in a local directory, the mock mode, and a tracker that keeps no files. While it is null attachFile, fetchAttachment and removeAttachment answer NotOffered. A change of it sends the board whole. */
  attachments: AttachmentLimits | null;

  /** True while the Porelo-Vault the planner takes the forge token from is locked: the board is the one last read, held in memory, and a call that needs the tracker answers VaultLocked. Absent otherwise, which means false. The planner notices an unlock by itself and reads the board again. */
  vaultLocked?: boolean;

  /** The project's repositories, its own first, the others in the order project.yml names them; a new issue may be added in each of them, whether or not a story names an issue of it. */
  repositories: Name[];

  /** What the store found wrong in the project's repositories themselves, at most one warning of a kind per repository, in the order of `repositories`; empty when nothing. A tracker's store compares each repository's labels with the topic labels at the project's first read and at each Refresh, and one repository's again at the preview and the confirm of its correction, and keeps what it found between them, so a plain read of the board reads no repository's labels. Neither the first read nor a Refresh waits for the labels: until they are read the board carries the warnings last read, and then the board with the new ones follows on the stream. A store that holds no repository's labels, the Git and the local store, answers it empty. */
  @maxItems(100) repositoryWarnings: RepositoryWarning[];

  /** The states in workflow order. */
  states: State[];

  /** The board's columns in order. */
  phases: Phase[];

  /** What was found wrong reading the workflow, and each story, issue or reference left out because it could not be read, in the planner's words. The rest of the board is answered. */
  faults: string[];

  /** Whether the store keeps a move's `reason` with the item it closes; a window offers the reason only when true and reads an answer without it as false. */
  reasons: boolean;

  /** Every story, without its description. */
  stories: Story[];

  /** The open issues of the project's repositories that are no items of the project, as one made by hand on the tracker is, in the order of the repositories. None of them is on the board. Empty when there are none; a store without a tracker answers it empty, and a window reads an answer without it as empty. */
  unlisted?: UnlistedIssue[];

  /** Every breach of the stories' rules on this board, the stories' in the board's order and then the issues', the same rules whichever store keeps the project. Unlike `faults`, a breach leaves nothing out, and it is only shown: no move, preview or save reads it, and none is refused or warned for it. The whole board carries it, and a delta replaces the list when it changes; a window that reads none shows none. */
  rules?: RuleBreach[];

  /** Every save of the project's queue not yet ended, oldest first: queued, or being written; empty when none is, and on a store whose saves go through no outbox. A save written whole leaves the list; one refused or held moves to `GET /projects/{project}/saves` with its reason. */
  @maxItems(1000) pendingSaves: PendingSave[];

  /** The issues in no story, directly or through a parent, exactly as listIssues with story=none answers them at this revision: by workflow state, then the store's priority and rank, including warned rows with duplicate ids. */
  noStory: Issue[];
}

/** The difference from the last Board answer sent on this connection. Apply only when both `after` and `before` match the frame and revision held; otherwise read the whole Board again by reconnecting. The initial Board, and each Board the stream sends whole again, is frame 0. Each sent change increments frame by one. The new revision can equal before when only what stands beside the items changed, such as a failed look. Stories and noStory replace all rows of each id supplied, in occurrence order; removed ids remove every row of that id. A changed group includes every current row of its id, preserving duplicate ids. Order lists give the whole new order, repeating duplicate ids; consume each id's rows in their supplied occurrence order. Without an order list retain the old order. Other absent members retain their old values; present members replace them whole, including empty lists and false. */
model BoardDelta {
  @minValue(1) frame: int64;
  @minValue(0) after: int64;
  before: Revision;
  revision: Revision;

  /** New or changed stories, each whole with its issues; empty when none changed. */
  stories: Story[];

  removedStories: string[];

  /** Present when the vault's state changed since the last answer sent: true once it was found locked, false once the planner read the board again after an unlock; as `Board.vaultLocked` says. */
  vaultLocked?: boolean;

  /** New or changed issues in no story; empty when none changed. */
  noStory: Issue[];

  /** Ids no longer in noStory, including issues that joined a story. */
  removedIssues: string[];

  storyOrder?: string[];
  noStoryOrder?: string[];
  states?: State[];
  phases?: Phase[];
  faults?: string[];
  reasons?: boolean;
  repositories?: Name[];
  repositoryWarnings?: RepositoryWarning[];
  unlisted?: UnlistedIssue[];
  rules?: RuleBreach[];

  /** Present when the pending saves changed, the whole list; as `Board.pendingSaves` says. */
  pendingSaves?: PendingSave[];

  tracker?: Tracker;

  /** The priorities as Board has them, present when they changed since the last answer sent. */
  @maxItems(5) priorities?: Priority[];

  /** Present when the board's confirmedAt changed; as `Board.confirmedAt` says. A later time alone sends no event: the next change carries it. A board whose confirmedAt or lookFailure went away is sent whole as a board event instead, since a change cannot clear a member. */
  @format("date-time") confirmedAt?: string;

  /** Present when the board's lookFailure changed to another; as `Board.lookFailure` says. */
  lookFailure?: LookFailure;
}

/** One breach of the stories' rules. IssueInNoStory - an issue that is not closed stands in a state past the workflow's first and in no story, directly or under a parent. StoryPriorityBelowIssue - a story's priority is below the highest priority of its open issues, its sub-issues included; an issue without a priority is not ranked. IssueFinishedOverOpenBlocker - an issue stands in the workflow's first closed state while an issue it waits on, on the board or outside it, is open; an issue closed as not planned waits on nothing. IssueClosedOverOpenSubIssue - an issue is closed while a sub-issue of its own is open. StoryFinishedOverOpenIssue - a story stands in the workflow's first closed state while one of its issues, its sub-issues included, is not closed; a story whose issues are not all known is not judged. */
model RuleBreach {
  /** The story's or the issue's id. */
  item: string;

  @extension(
    "x-porelo-words",
    #[
      "IssueInNoStory",
      "StoryPriorityBelowIssue",
      "IssueFinishedOverOpenBlocker",
      "IssueClosedOverOpenSubIssue",
      "StoryFinishedOverOpenIssue"
    ]
  )
  rule: string;

  /** The breach in the planner's fixed words, naming items only by their ids. */
  words: string;
}

/** One save the outbox keeps for the person, a group of commands not written whole: refused by the store before it wrote, or held after a command that may stand in part. Every group can be dropped; one that is `resendable` can also be resent. Groups each of whose one command not yet written makes exactly one change, to the same field of the same item and the same value, with the same settledByMaker and earlier flags, repository and branch, fold into one line, told by its newest group: its id, reason, changes, commands and flags, with the tries of every group folded. A group with more than one command not yet written, or whose one command makes no change or more than one, stays a line of its own. */
model HeldSave {
  id: SaveId;

  /** Every group folded into the line, oldest first, its `id` last; the one group alone when nothing folds with it. */
  @minItems(1) @maxItems(1000) saves: SaveId[];

  /** Why the save is held, in one plain sentence of the planner's fixed words for the reason of its first command refused or held, naming what the reason is about where there is something. */
  @maxLength(512) reason: string;

  /** How the save stands: REFUSED when nothing of what is listed was written; UNKNOWN when it may have been written and the planner reads the board again by itself to tell, so a person need not decide yet; HELD when a person has to decide. Absent from a planner that does not tell it; `reason` says the same in words. */
  ending?: SaveEnding;

  /** The items on the tracker that read like what the save makes, by their references, where the planner cannot tell whether one of them is the save's own; absent when it names none. */
  @minItems(1) @maxItems(100) matches?: ItemTitle[];

  /** What the save would change, for every command of it not yet written, in their order: one line per field of an item. Empty when its commands change no field the board names, as a comment, a new item or a repository's labels do. */
  @maxItems(2000) changes: HeldChange[];

  /** The forge's answer to the save's last try, as that try keeps it; absent when the last try kept none, as for a refusal the planner made itself, or when the save has no try. */
  answer?: HeldAnswer;

  /** The tries of the save that ended refused or held, oldest first, each kept with its time, how it ended, why and the forge's answer: at most the newest 100 of each command, at most the newest 1000 in all, the older left out. Empty for a save kept before its tries were. */
  @maxItems(1000) tries: HeldTry[];

  /** Whether whoever made the group settles it, so that it is not sent again through this list; `resendable` is then false. */
  settledByMaker: boolean;

  /** Whether the group was kept from another repository or branch the project named before; it is never run against this one, so it can be dropped but not resent. */
  earlier: boolean;

  /** Whether the group can be sent again by `resendSave`: false for one its maker settles, for one kept from another source, and for a text the store refused as not savable for its own words, which sent again could never pass. A window offers Resend only when true. */
  resendable: boolean;

  /** The clone URL of the repository the group was to be written to; present only when `earlier`. */
  @maxLength(4096) repository?: string;

  /** The branch the group was to be written to; present only when `earlier` and that source named a branch. */
  @maxLength(255) branch?: string;

  /** Every command of the group in its order, those already written included, each with its own `state` and `ending`; what is still to be saved are those not DONE. */
  @minItems(1) @maxItems(200) commands: HeldCommand[];
}

/** One field of one item a held save would change: the value it would write, and the value the tracker held at the planner's last read of the board. `now` and `nowAt` are both absent when the item was never read or the store tells no time of its read, and for a value the board does not hold, such as an item's text; `nowUnset` and `nowAt` tell a value read and empty. */
model HeldChange {
  /** The issue or story the field belongs to, by its id. */
  @pattern("^(?!.*\\.\\.)[A-Za-z0-9][A-Za-z0-9._#-]{0,127}$")
  target: string;

  /** The field by the name its item carries it under on the board (state, worker, priority, size, title, labels, blockedBy, issues, and plan, an issue's field Plan, which a save clears with no saved value), or for a value the board does not hold by its own name (reason, estimateMinutes, rank, a text part such as whatMustBeTrue, and attachment). An attachment is told by its file's name, one change for each file: in saved for a file the save adds, and in now, with no saved value, for a file it removes; where no board was read, a removal has neither. An issue's or a story's own section is told as `section:` and its heading. A rename also gives `heading:` and its original heading, with the new heading in saved. A loose paragraph gives `paragraph:` and its exact original text, with its replacement in saved or no saved value for a removal. */
  @pattern("^([a-z][A-Za-z]{0,63}|(section|heading):[^\\x00-\\x1f\\x7f-\\x9f\\u2028\\u2029#]{1,120}|paragraph:[\\s\\S]{1,262144})$")
  field: string;

  /** The value at the planner's last read; a list joined by a comma and a blank. Absent when not known or read empty. */
  now?: string;

  /** True when the value was read and empty; absent otherwise. */
  nowUnset?: boolean;

  /** When the board holding `now` was read, in UTC; present exactly when `now` or `nowUnset` is. */
  @format("date-time") nowAt?: string;

  /** The value the save would write; a list joined by a comma and a blank. Absent when the save removes or empties the value. */
  saved?: string;

  /** True for an issue's state change when the issue changed since the save was judged and its state at the planner's last read, `now`, stands later in the workflow's order than `saved`, so that sending the save again would set the issue back; absent otherwise, and for every other field. */
  movesBack?: boolean;
}

/** One try of a held save that ended refused or held. */
model HeldTry {
  /** When the try ended, in UTC. */
  @format("date-time") at: string;

  /** REFUSED when the store refused it before it wrote anything; HELD when it may stand in part. */
  @extension("x-porelo-words", #["REFUSED", "HELD"]) result: string;

  /** Why the try ended so, in one plain sentence of the planner's fixed words, as a save's `reason` is. */
  @maxLength(512) reason: string;

  /** The forge's answer to the try; absent when it gave none. */
  answer?: HeldAnswer;

  /** How each command of the try ended, for one call over several commands that failed whole; absent for a try of one command. */
  @minItems(1) @maxItems(200) outcomes?: HeldOutcome[];
}

/** How one command of a try over several ended. */
model HeldOutcome {
  /** The command's id, as its save's `commands` names it. */
  @pattern("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/[0-9]{1,3}$")
  command: string;

  /** What the command writes, as a command's `target` names it. */
  @maxLength(256) target: string;

  ending: SaveEnding;
}

/** How a save or a command of it ended, by one name everywhere. SAVED stands at the tracker. REFUSED was refused before it wrote anything. NOT_SENT was not sent: it waits for the commands before it, or for the tracker, and is sent by the planner, or with the save it waits in. UNKNOWN may have been written: the tracker did not say, and the planner reads the board again to tell, so it is never told as not saved. NEEDLESS wrote nothing, since the board shows it already or a later change replaced it. HELD waits for a person to decide. A reader treats a name it does not know as none. */
@extension(
  "x-porelo-words",
  #["SAVED", "REFUSED", "NOT_SENT", "UNKNOWN", "NEEDLESS", "HELD"]
)
scalar SaveEnding extends string;

/** The forge's own answer to a call that was refused, word for word: its message and further words joined by a semicolon and a blank, with any token removed and control characters escaped, at most 4096 bytes in UTF-8. */
model HeldAnswer {
  /** The HTTP status the forge answered with; 0 when it answered none. */
  @minValue(0) @maxValue(999) status: int64;

  /** The forge's words; empty when it gave none. */
  @maxLength(4096) text: string;

  /** The id the forge gave the request, for its support; absent when it gave none. */
  @pattern("^[A-Za-z0-9][A-Za-z0-9:._-]{0,127}$") requestId?: string;
}

/** One command of a held save, told by its kind, its target and where it stands; what it would change is in its save's `changes`. */
model HeldCommand {
  /** The command's id, its group's id and its place in the group. */
  @pattern("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/[0-9]{1,3}$")
  id: string;

  /** What the command writes: WRITE a move's states, workers, priorities and reasons; SET_FIELDS an issue's fields; SET_TEXT an item's title and text; SET_BLOCKERS an issue's blockers; SET_STORY_ISSUES a story's issues; CORRECT_LABELS a repository's labels; COMMENT a comment; CREATE_ISSUE, CREATE_IDEA and CREATE_STORY a new item; ADD_UNLISTED an issue made outside the project. */
  @extension(
    "x-porelo-words",
    #[
      "WRITE",
      "SET_FIELDS",
      "SET_TEXT",
      "SET_BLOCKERS",
      "SET_STORY_ISSUES",
      "CORRECT_LABELS",
      "COMMENT",
      "CREATE_ISSUE",
      "CREATE_IDEA",
      "CREATE_STORY",
      "ADD_UNLISTED"
    ]
  )
  kind: string;

  /** The issue or story the command writes, or for CORRECT_LABELS and a new item the repository it writes to, by its name. */
  @pattern("^(?!.*\\.\\.)[A-Za-z0-9][A-Za-z0-9._#-]{0,127}$")
  target: string;

  /** QUEUED waits for the commands before it; DONE is written; REFUSED was refused by the store before it wrote anything; HELD may stand in part, or waits behind a command that does. */
  @extension("x-porelo-words", #["QUEUED", "DONE", "REFUSED", "HELD"])
  state: string;

  /** Why the command is refused or held, as the store's refusal of that name; NotOffered for a failure that is none of them, NONE for a command queued or done. */
  @extension(
    "x-porelo-words",
    #[
      "NONE",
      "NoSuchStory",
      "NoSuchIssue",
      "WorkflowMissing",
      "CredentialRefused",
      "NoForgeAccess",
      "VaultLocked",
      "Unreachable",
      "Unreadable",
      "ItemsDirectoryRefused",
      "StaleRevision",
      "Changed",
      "BasisIncomplete",
      "NotSavable",
      "InStory",
      "Busy",
      "PartlySaved",
      "LabelsNotKept",
      "NotOffered"
    ]
  )
  reason: string;

  /** How the command itself ended: SAVED for one DONE; UNKNOWN for one that may have been written and is being looked up; NOT_SENT for one never sent, as behind another; REFUSED or HELD otherwise. */
  ending?: SaveEnding;

  /** The kind of a failure the planner did not foresee, by its class alone, absent for any other reason; its words stand in the planner's log with the save's id. */
  @minLength(1) @maxLength(128) failure?: string;

  /** What the reason is about, cleaned as every refusal's words are: at most 256 characters, no control, format, private-use, unassigned or separator character and no blank that shows as nothing; empty when the reason names nothing or its words were not clean. */
  @maxLength(256) subject: string;

  /** What the command makes, present only for a CREATE_ISSUE, CREATE_IDEA or CREATE_STORY not yet written whose titles are all clean; the kind of item comes from `kind` and its repository from `target`. */
  creates?: HeldCreate;
}

/** What a held command that makes a new item makes: its title, the titles of the issues made with it, whether the tracker told how its last try ended, and the one item that already stands under its title. Every title is the person's own text, cleaned as a subject is, shown as plain text. */
model HeldCreate {
  /** The new issue's or story's title. */
  @minLength(1) @maxLength(1000) title: string;

  /** For CREATE_IDEA, the titles of the new issues made with the story, in their order; absent otherwise. */
  @maxItems(200) issues?: ItemTitle[];

  /** False when the command is the one the save's last try held, that try ended without the tracker saying whether it wrote, and the save is a window's of this source, so the item may already stand; true otherwise, as for a command still waiting behind it, which was never sent. */
  outcomeKnown: boolean;

  /** The one item of the board, or open issue of the project's repositories outside it, that has the title in the target repository, whenever it was made; absent while the outcome is known, when the board holds none or more than one, or when the board shown is not the target's. */
  standing?: HeldStanding;
}

/** An item that already stands under a held create's title. */
model HeldStanding {
  /** The item's id, as the board names its issues and stories. */
  @maxLength(256) id: string;

  @maxLength(1000) title: string;

  /** The item on the tracker; absent for an item of a store that keeps no link, as a local directory. */
  @format("uri") link?: string;
}

/** An open issue of one of the project's repositories that is no item of the project. Its title is the tracker's text, shown as plain text. */
model UnlistedIssue {
  version: Version;
  id: IssueId;
  repository: Name;
  title: string;

  /** An open name of what the issue is; a window shows a kind it does not know as an issue. Known kinds are story, when the tracker's issue type is Story and the issue is in the project's own repository, and issue otherwise. */
  @pattern("^[a-z][A-Za-z]{0,63}$") kind: string;

  /** The issue's page on the tracker, as the tracker gives it. */
  @format("uri") link: string;

  /** The login of the account that opened the issue, shown as plain text; left out when the tracker named none of a login's form, as for an account the tracker no longer holds; the window then shows no author. */
  @pattern("^[A-Za-z0-9](?:[A-Za-z0-9]|-(?=[A-Za-z0-9])){0,38}(?:\\[bot\\])?$")
  author?: string;

  /** How that account stands to the issue's repository, in the words of the Issues contract's Standing, whatever the tracker calls it, shown as plain text; left out when the tracker told none; the window then shows none. */
  @extension(
    "x-porelo-words",
    #["owner", "member", "collaborator", "contributor", "none"]
  )
  authorAssociation?: string;
}

/** A batch of moves with the versions seen, its preview's targets, and the digest of its preview; a batch that confirms its warnings may leave the digest out, and the planner's preview of the same moves stands for it. */
@extension("x-porelo-request", true)
model Moves {
  requestKey?: RequestKey;
  seen: Seen;
  @maxItems(200) moves: Move[];
  digest?: PreviewDigest;

  /** Whether the person confirmed the preview's warnings. */
  confirm?: boolean = false;
}

/** A batch of moves to preview against the board as the planner reads it; it carries no versions. */
@extension("x-porelo-request", true)
model MovesPreviewRequest {
  @maxItems(200) moves: Move[];
}

/** A SHA-256 over what a preview showed, as 64 lower-case hexadecimal characters; opaque to the window, which only sends it back with the save. */
@pattern("^[0-9a-f]{64}$")
scalar PreviewDigest extends string;

/** What a batch of moves would write, and what a person confirms before it is saved. */
model MovePreview {
  revision: Revision;
  digest: PreviewDigest;

  /** Every issue and story the batch changes, each once with the version it stands at: those it moves and the issues a story's move carries along. The save sends them back in `seen`. */
  targets: Target[];

  /** Every issue the batch moves, each once, in the order the save names them. */
  issues: MovedIssue[];

  /** Every story the batch moves. */
  stories: MovedStory[];

  /** What the batch can do harm by; empty when it is saved without asking. */
  warnings: MoveWarning[];
}

/** An issue a batch moves, or one a warning names, with its state now and after the batch. */
model MovedIssue {
  id: IssueId;
  repository: Name;
  from: string;
  to: string;
}

/** A story a batch moves, with the state it shows now and the one it is moved to. */
model MovedStory {
  id: StoryId;
  from: string;
  to: string;
}

/** One harm a batch can do. ISSUES_ALONG - a story's move carries issues along: item is the story, issues each issue a move to the completed state takes, or, for any other move, each issue it carries that stands in a working state or in another repository than the project's own. SKIPS_STATES - a move forward past waiting states: item is the story or issue, from and to its states, skipped the states passed. */
model MoveWarning {
  @extension("x-porelo-words", #["ISSUES_ALONG", "SKIPS_STATES"]) kind: string;

  /** The story or issue the warning is about. */
  item: string;

  /** The item's state now. */
  from: string;

  /** The state the batch moves the item to. */
  to: string;

  issues: MovedIssue[];
  skipped: string[];
}

/** One move, naming exactly one story or one issue. An open story follows its issues: it is moved to close it, or into a waiting state whose State names a `box` from a state before it in the workflow, which carries along each of its issues standing in such a state and is refused (MoveNotAllowed) when one of them is held; with no issue left to it, to its own state before building, carrying none. Its other moves to an open state are refused (MoveNotAllowed). Its move to the workflow's first closed state closes it as completed and closes with it each of its issues in Review; to a later closed state, closes it as not planned and closes with it each of its issues in an open state of the workflow. A closed story is reopened only into the workflow's first state, and alone. */
@extension("x-porelo-request", true)
model Move {
  story?: StoryId;

  /** An issue of the board. One warned StateOutsideWorkflow moves from the state it stands in into a state of the workflow, which repairs it, under the same rules as any issue. */
  issue?: IssueId;

  /** The state it moves to. */
  to: string;

  /** The person's one sentence why the item is closed: what was built, or why not. Taken only on a move into a closed state and optional there, a blank one counting as none; a story's reason is given to each issue the same move closes; when the story stands in that state already, the same move sent again, each issue of it standing there too keeps it, so a comment that failed is written then; an issue's own move in the batch keeps its own reason or none. It holds at most 280 code points after trimming and no control, format, surrogate, unassigned or private-use character, no line or paragraph separator, and none of U+115F, U+2800 or U+3164, which show as blank; it is refused (MoveNotAllowed, whose own `reason` parameter is the planner's words, not this text) on a move into a state that is not closed, on an issue move whose issue stands in that state already, and on a store that keeps no reasons, before anything is written. */
  reason?: string;
}

/** A batch of moves taken into the project's queue: the save's id and every item the batch moves, each once. A batch that changes nothing queues no save: `save` is absent and every item UNCHANGED. */
model SaveQueued {
  /** The queued save, which getSave reads; absent when nothing was queued. */
  save?: SaveId;

  items: QueuedItem[];
}

/** An item a batch of moves names, QUEUED in its save, or UNCHANGED when the batch queued none. */
model QueuedItem {
  id: IssueId;
  @extension("x-porelo-words", #["QUEUED", "UNCHANGED"]) state: string;
}

/** What an agent's batch of moves queued, left unchanged and refused, every issue sent once, in the order sent, with the id of the save it queued. */
model MovesQueued {
  /** The queued save, which getSave reads; absent when nothing was queued. */
  save?: SaveId;

  items: MoveQueued[];
}

/** One issue of an agent's batch: QUEUED when its move is queued, UNCHANGED when it stood there already, REFUSED with the refusal the rules gave when the batch was taken. */
model MoveQueued {
  id: IssueId;

  @extension("x-porelo-words", #["QUEUED", "UNCHANGED", "REFUSED"])
  state: string;

  /** Why the move is refused; present exactly when REFUSED. */
  refusal?: TrackerProblem;
}

/** The saves the project's outbox keeps refused or held for the person, as `GET /projects/{project}/saves` answers them. */
model HeldSaveList {
  /** Every held save, in line order; empty when none is held. */
  @maxItems(100) saves: HeldSave[];
}

/** Where a queued save stands: QUEUED while it waits whole, SAVING while it is being written or a part of it is written and the rest waits, SAVED once written whole with the revision it left, and a note when the planner itself ended it, HELD once it was refused or held, with the reason. */
model SaveState {
  id: SaveId;

  @extension("x-porelo-words", #["QUEUED", "SAVING", "SAVED", "HELD"])
  state: string;

  /** How the save ended or why it waits: SAVED or NEEDLESS with the state SAVED; REFUSED, UNKNOWN or HELD with the state HELD; NOT_SENT while it waits for the tracker. After REFUSED nothing of what was refused was written, and of an agent's save no person is asked: its caller reads the board, corrects the save and sends what is missing anew with a new `requestKey`, since the old key answers as the first call did. UNKNOWN may have been written and the planner looks it up, so it is read again later; HELD waits for a person. Its caller sends neither again. Absent while it waits for its turn or is written, and for a save stopped on its call of which a write stands, as `items` then names, or may stand. */
  ending?: SaveEnding;

  /** The revision the save left; present exactly when SAVED. */
  revision?: Revision;

  /** Why the save was refused or is held, in one plain sentence of the planner's fixed words; present exactly when HELD. */
  @maxLength(512) reason?: string;

  /** Words for the person on how the planner itself ended the save after the tracker did not tell whether its write stood, or once nothing of it was left to write: found written on the tracker, sent again on its own and written, or needless, since the board shows it already or a later change replaced it. Also present when SAVED and the tracker refused to write the state of a story whose issues the save moved or made: the save stands, and the planner writes that state again with the next save that moves, makes or adds an issue of the story. Present only when SAVED and in one of these cases; absent otherwise. */
  @maxLength(512) note?: string;

  /** The items the save writes, each once, in the order of its commands, a story whose priority it raised included; of a save stopped part way on its call, those of which a write stands; of one that ended REFUSED and left the queue, the same where a part stands, and every item it would have written where none does. */
  items: string[];
}

/** A save of the project's queue not yet ended: QUEUED while it waits whole, SAVING while it is being written or a part of it is written and the rest waits, with what it changes, in the lines `GET /projects/{project}/saves` carries, each naming its item as `target`. */
model PendingSave {
  id: SaveId;
  @extension("x-porelo-words", #["QUEUED", "SAVING"]) state: string;
  @maxItems(2000) changes: HeldChange[];
}

/** Where the planner keeps a project's stories and issues. */
model Tracker {
  /** `local` when the planner keeps them in a directory of this computer, which the person may choose; `adapter` when a tracker keeps them that the planner reads and writes through an adapter, whatever forge it is. */
  @extension("x-porelo-words", #["adapter", "local"]) kind: string;

  /** Present only for `adapter`, and always then: the name of the adapter, as its executable is found. */
  adapter?: string;

  /** Present only for `adapter`: the name of the tracker's product to show to a person, such as GitHub, as the adapter names it; absent where it names none, and a window then shows `adapter`. */
  displayName?: string;

  /** Present only for `local`: the directory the planner uses, the default included. It is named absolute, unlike a path in a refusal's reason, since it is the person's own choice, shown to them and offered as where a folder dialog opens, and the answer goes only over the person's socket. A kept or default directory that is no ItemsDirectory is never answered here: the project's reads are refused as ItemsDirectoryRefused instead. */
  items?: ItemsDirectory;

  /** Present only for `local`: the project's default directory, which `items` equals while no other directory is kept and which a PUT of `null` goes back to; a window offers going back to it only while `items` differs. */
  default?: ItemsDirectory;
}

/** The directory a local project's stories and issues are kept in, with the versions seen; it has no target. No other member is taken, and no member twice. */
@extension("x-porelo-request", true)
model ItemsDirectoryRequest {
  ...Record<never>;

  /** The directory, or an explicit null for the default directory. */
  directory: ItemsDirectory | null;

  seen: Seen;
}

/** A directory of this computer as an absolute path in normal form, the same rule for the planner and the window: at most 4095 bytes in UTF-8; no `.` or `..` segment, no empty segment such as `//`, and no trailing separator, the root alone excepted; no C0 or C1 control character (U+0000 to U+001F, U+007F to U+009F, U+0085 among them), no U+2028 or U+2029, no bidirectional control (U+202A to U+202E, U+2066 to U+2069), and no unpaired surrogate; no white space at its start or end, which is refused, never trimmed. It starts with `/`. */
@minLength(1)
@maxLength(4095)
scalar ItemsDirectory extends string;

/** Who works an issue, an agent through the tasks the planner starts or a person by hand. */
enum Worker {
  AGENT,
  MANUAL,
}

/** An issue's new worker, with the versions seen; its target is the issue. No other member is taken. */
@extension("x-porelo-request", true)
model WorkerRequest {
  ...Record<never>;
  requestKey?: RequestKey;
  worker: Worker;
  seen: Seen;
}

/** The board's revision after the save and the new versions of what it changed. */
model WorkerSaved {
  revision: Revision;
  versions: WrittenVersions;
}

/** A story's priority, the highest first. */
enum Priority {
  Highest,
  High,
  Medium,
  Low,
  Lowest,
}

/** A story's new priority, with the versions seen; its target is the story. No other member is taken. */
@extension("x-porelo-request", true)
model PriorityRequest {
  ...Record<never>;
  requestKey?: RequestKey;
  priority: Priority;
  seen: Seen;
}

/** The board's revision after the save and the new versions of what it changed: the story. */
model PrioritySaved {
  revision: Revision;
  versions: WrittenVersions;
}

/** An idea a person wrote, with the versions seen; its target is the story named, if one is. No other member is taken. */
@extension("x-porelo-request", true)
model NewIssueRequest {
  ...Record<never>;
  requestKey?: RequestKey;
  repository: Name;

  /** One line without control characters; the spaces around it are dropped. At most 1,000 characters; the tracker may take fewer. */
  @minLength(1) @maxLength(1000) title: string;

  /** The paragraph the issue's file opens with. */
  @minLength(1) @maxLength(262144) mustBeTrue: string;

  size?: Size;

  /** The new issue's estimate in minutes, written with it; none when it is left out. null is read as left out. */
  @extension("x-porelo-null", "left-out") @minValue(1) @maxValue(100000) estimateMinutes?: int64 | null;

  /** Who works the new issue; AGENT when it is left out. */
  worker?: Worker;

  seen: Seen;

  /** The name of the caller that proposed the idea, written into the new issue's text under what must be true; left out when the person did. An empty or malformed name is refused, never taken as none. */
  proposedBy?: CallerLabel;

  /** The new issue's priority; Medium when it is left out. */
  priority?: Priority;

  /** The story the new issue is hung into, last in its list; none when it is left out. */
  story?: StoryId;

  /** The requested initial state. Without a state the issue is made in the workflow's first state. Under a story that stands in the pre-analysis it is made in the first state after it, whatever open state is named; a closed or unknown state is refused. A tracker's store checks the placement before creating anything and writes it in the create's single save; closed states are refused. Other stores create in the first state and then move, answering PartlySaved if that move fails. */
  @minLength(1) @maxLength(100) state?: string;

  /** Whether the warnings of the move to state are confirmed, as a batch of moves confirms them, and the lines of the title and mustBeTrue that name who asked for them; without it such a line refuses the issue (TextNeedsConfirm). A dated line is refused either way (TextDated). */
  confirm?: boolean = false;

  /** The new issue's topic labels; none when left out. On GitHub they are written in the create's single save and the issue read back, as an edit's labels are. */
  labels?: TopicLabels;
}

/** The new issue's id, the board's revision after the save and the new versions of the issue and its named story. */
model IssueAdded {
  id: IssueId;
  revision: Revision;
  versions: WrittenVersions;

  /** The stories raised with the new issue in the same save; absent when none was. */
  raised?: StoryId[];
}

/** The idea format, as a new story carries it: one story and an issue in each repository it concerns, each repository named once, or the story alone. One line means no control character or line break (U+0000 to U+001F, U+007F to U+009F, U+2028, U+2029); the spaces around a title, gain or test are dropped, and lengths count code points. */
@extension("x-porelo-request", true)
model Idea {
  ...Record<never>;
  story: IdeaStory;

  /** The story's new issues, in its order; empty for a story made without an issue, and never left out. */
  issues: IdeaIssue[];
}

/** A new story's title, what a user gains, its test and its priority, saved in the project's own repository; its state is the one the request that carries it gives it: the workflow's first state for an idea, its issues' for a story over issues that stand. */
@extension("x-porelo-request", true)
model IdeaStory {
  ...Record<never>;

  /** One line. */
  @minLength(1) @maxLength(1000) title: string;

  /** What a user gains, one line. */
  @minLength(1) @maxLength(400) gain: string;

  /** How a person sees it work, one line. */
  @minLength(1) @maxLength(400) test: string;

  priority: Priority;
}

/** One issue of the idea, saved in the workflow's first state in its repository. */
@extension("x-porelo-request", true)
model IdeaIssue {
  ...Record<never>;

  /** One of the project's repositories, named by no other issue of the idea. */
  repository: Name;

  /** One line. */
  @minLength(1) @maxLength(1000) title: string;

  /** The paragraph the issue's file opens with; not blank. */
  @minLength(1) @maxLength(262144) mustBeTrue: string;

  size?: Size;

  /** Who works the issue, as the person chose it. */
  worker: IdeaWorker;
}

/** A new story with its issues, or without any, in the idea format, with the versions seen; it has no target. No other member is taken. */
@extension("x-porelo-request", true)
model StoryRequest {
  ...Record<never>;
  requestKey?: RequestKey;
  idea: Idea;
  seen: Seen;

  /** Whether the caller confirms the lines the write adds or changes that name who asked for them; without it such a line refuses the write (TextNeedsConfirm). A dated line is refused either way (TextDated). */
  confirm?: boolean = false;
}

/** A new story over issues that stand on the board, with the versions seen; its targets are the issues named, and on a retry the story the earlier attempt made. No other member is taken, and no new issue is made. */
@extension("x-porelo-request", true)
model StoryFromIssuesRequest {
  ...Record<never>;
  requestKey?: RequestKey;
  story: IdeaStory;

  /** The issues the story takes, in its order, each named once. */
  @JsonSchema.uniqueItems
  @minItems(1)
  @maxItems(1000)
  existing: IssueId[];

  seen: Seen;

  /** Whether the caller confirms the lines the write adds or changes that name who asked for them; without it such a line refuses the write (TextNeedsConfirm). A dated line is refused either way (TextDated). */
  confirm?: boolean = false;
}

/** The new story's id, its issues' ids - the new ones in the idea's order, or the existing ones in the order named - the board's revision after the save and the new versions of what it changed. */
model StoryAdded {
  id: StoryId;
  issues: IssueId[];
  revision: Revision;
  versions: WrittenVersions;
}

/** An issue's fields to set, with the versions seen; its target is the issue. A member left out stays as it is, null clears it where the issue may be without it, and no other member is taken. */
@extension("x-porelo-request", true)
model IssueFieldsRequest {
  ...Record<never>;
  requestKey?: RequestKey;

  /** The issue's size, XS to XL; null clears it. */
  @pattern("^(XS|S|M|L|XL)$") size?: string | null;

  /** The issue's estimate in minutes; null clears it. */
  @minValue(1) @maxValue(100000) estimateMinutes?: int64 | null;

  priority?: Priority;

  /** The issue's order within its priority, the lowest first; null clears it. */
  @minValue(1) @maxValue(99999) rank?: int64 | null;

  seen: Seen;
}

/** A story's whole issue list, in its order, with the versions seen; its targets are the story and every issue hung in or taken out. No other member is taken. */
@extension("x-porelo-request", true)
model StoryIssuesRequest {
  ...Record<never>;
  requestKey?: RequestKey;
  @maxItems(1000) issues: IssueId[];
  seen: Seen;
}

/** An issue the board offers among its unlisted issues, by its id, with the versions seen; its target is the unlisted issue, by its own version. No other member is taken. An id of no form is refused (EditNotAllowed, field issue); one the board does not offer answers NotUnlisted. */
@extension("x-porelo-request", true)
model ListIssueRequest {
  ...Record<never>;
  requestKey?: RequestKey;
  issue: IssueId;
  seen: Seen;
}

/** An issue's whole list of blockers, with the versions seen; its target is the issue. No other member is taken. */
@extension("x-porelo-request", true)
model BlockedByRequest {
  ...Record<never>;
  requestKey?: RequestKey;
  @maxItems(1000) blockedBy: IssueId[];
  seen: Seen;
}

/** A comment's text; no other member is taken. */
@extension("x-porelo-request", true)
model CommentRequest {
  ...Record<never>;
  requestKey?: RequestKey;

  /** The person's text, as they wrote it; not blank, at most 262,144 characters; the tracker may take fewer. */
  @minLength(1) @maxLength(262144) text: string;
}

/** An issue's title and named parts to write, with the versions seen; its target is the issue. A member left out stays as it is, null removes a part where the issue may be without it, and no other member is taken. */
@extension("x-porelo-request", true)
model IssueTextRequest {
  ...Record<never>;
  requestKey?: RequestKey;

  /** One line without control characters; the spaces around it are dropped. At most 1,000 characters; the tracker may take fewer. */
  @minLength(1) @maxLength(1000) title?: string;

  /** The first paragraph, which says what the issue covers; one paragraph, never removed. */
  @minLength(1) @maxLength(262144) covers?: string;

  /** The paragraph after the lead Why this size; one paragraph; null removes it. */
  @minLength(1) @maxLength(262144) whyThisSize?: string | null;

  /** What must be true, never removed: one paragraph is written after the lead What must be true, a text of several paragraphs as the section What must be true. */
  @minLength(1) @maxLength(262144) whatMustBeTrue?: string;

  /** The section Plan; null removes it. */
  @minLength(1) @maxLength(262144) plan?: string | null;

  /** The section Acceptance; null removes it. */
  @minLength(1) @maxLength(262144) acceptance?: string | null;

  /** The section Open questions; null removes it. */
  @minLength(1) @maxLength(262144) openQuestions?: string | null;

  /** The section To be checked; null removes it. */
  @minLength(1) @maxLength(262144) toBeChecked?: string | null;

  /** The section Findings; null removes it. */
  @minLength(1) @maxLength(262144) findings?: string | null;

  sections?: OwnSectionsEdit;

  /** Loose paragraphs above the first section, with no lead and excluding the first covers paragraph. Each text must match exactly one original paragraph as read, including its line endings (CRLF in a CRLF body) and spaces; each is named once. Replacements are applied at their original positions before the named parts. */
  paragraphs?: ParagraphEdit[];

  labels?: TopicLabels;
  seen: Seen;

  /** Whether the caller confirms the lines the write adds or changes that name who asked for them; without it such a line refuses the write (TextNeedsConfirm). A dated line is refused either way (TextDated). */
  confirm?: boolean = false;
}

/** A story's title and parts to write, with the versions seen; its target is the story. A member left out stays as it is, null removes a part where the story may be without it, and no other member is taken. Each of plan, acceptance, openQuestions and toBeChecked is the section of that name as setIssueText writes it. */
@extension("x-porelo-request", true)
model StoryTextRequest {
  ...Record<never>;
  requestKey?: RequestKey;

  /** One line without control characters; the spaces around it are dropped. At most 1,000 characters; the tracker may take fewer. */
  @minLength(1) @maxLength(1000) title?: string;

  /** The first paragraph, which says what the story covers and stands before every lead; one paragraph, never removed. */
  @minLength(1) @maxLength(262144) covers?: string;

  /** What must be true, never removed: one paragraph is written after the lead What must be true, before What a user gains and The test; a text of several paragraphs as the section What must be true, above every other section. */
  @minLength(1) @maxLength(262144) whatMustBeTrue?: string;

  /** The paragraph after the lead What a user gains; one paragraph; null removes it. */
  @minLength(1) @maxLength(262144) gain?: string | null;

  /** The paragraph after the lead The test; one paragraph; null removes it. */
  @minLength(1) @maxLength(262144) test?: string | null;

  /** The section Plan; null removes it. */
  @minLength(1) @maxLength(262144) plan?: string | null;

  /** The section Acceptance; null removes it. */
  @minLength(1) @maxLength(262144) acceptance?: string | null;

  /** The section Open questions; null removes it. */
  @minLength(1) @maxLength(262144) openQuestions?: string | null;

  /** The section To be checked; null removes it. */
  @minLength(1) @maxLength(262144) toBeChecked?: string | null;

  sections?: OwnSectionsEdit;
  labels?: TopicLabels;
  seen: Seen;

  /** Whether the caller confirms the lines the write adds or changes that name who asked for them; without it such a line refuses the write (TextNeedsConfirm). A dated line is refused either way (TextDated). */
  confirm?: boolean = false;
}

/** The sections under a heading of the person's own, each written or removed by its heading, in this order; a heading is named once. A rename is checked against the body read before any of the edits. */
@maxItems(50)
model OwnSectionsEdit is OwnSectionEdit[];

/** A file as its bytes, never inside JSON. */
@format("binary")
scalar FileBytes extends string;

/** An attachment's id, opaque. It holds only for the version of the item it was read with: read the item again after any write to it. */
@minLength(1)
@maxLength(200)
scalar AttachmentId extends string;

/** One file attached to an issue or a story, as its text links it. */
model Attachment {
  id: AttachmentId;

  /** The link's words, without control characters and marks of the writing direction; the id when nothing else is left. */
  name: string;

  /** The file's address at the tracker, as the text holds it. */
  @format("uri") url: string;

  /** Whether the text shows it as an image, or its type is one of the board's `images`. */
  image: boolean;

  /** The media type told from the name's ending, or null when it tells none; fetchAttachment answers the file's own. */
  contentType: string | null;

  /** The size in bytes as the text names it, so rounded as it is written there, or null when it names none. */
  @minValue(0) size: int64 | null;

  /** ATTACHMENTS for an entry of the item's section Attachments, of one line or of two parts, TEXT for a link elsewhere in its text, which removeAttachment does not take out. A caller takes a word it does not know as TEXT. */
  @extension("x-porelo-words", #["ATTACHMENTS", "TEXT"]) place: string;
}

/** What a board takes as attachments; every size is in bytes. */
model AttachmentLimits {
  /** Each media type attachFile takes, with the largest file of it. */
  attach: Record<int64>;

  /** The largest image fetchAttachment answers. */
  @minValue(0) image: int64;

  /** The largest file fetchAttachment answers that is no image. */
  @minValue(0) file: int64;

  /** The media types that count as images. */
  images: string[];

  /** The tracker's own words to show a person before they remove an attachment, plain text such as that the file stays at the tracker; absent where it has none. */
  removalNote?: string;
}

/** The answer to an attached file: the save, and the attachment as the item now holds it, its id holding for the version in `versions`. */
model AttachmentSaved {
  ...EditSaved;
  attachment: Attachment;
}

/** The answer to a removed attachment: the save, and that the file stays. */
model AttachmentRemoved {
  ...EditSaved;

  /** Always true: the file stays at the tracker for whoever has its address and may read it; only the text no longer links it. */
  fileStays: boolean;
}

/** The board's revision after the save and the new versions of what it changed. */
model EditSaved {
  revision: Revision;
  versions: WrittenVersions;
}

/** The revision after a fetch. */
model Refreshed {
  /** The revision, or null for a tracked project that holds no board yet. */
  revision: Revision | null;
}

/** One item read anew at one revision: `story` when the item is a story, with its issues, `issue` when it is an issue; exactly one of the two is present. */
model ItemRefreshed {
  revision: Revision;
  story?: StoryDetail;
  issue?: IssueDetail;
}

/** Stories at one revision. */
model StoryList {
  revision: Revision;
  stories: Story[];

  /** The next page cursor, or null when the selection is complete. */
  next: string | null;
}

/** One story at one revision. */
model StoryReply {
  revision: Revision;
  story: StoryDetail;
}

/** A story currently closed as completed, with the time of that close. */
model FinishedStory {
  id: StoryId;
  title: string;
  @format("uri") link: string | null;
  @format("date-time") closedAt: string;
}

/** One story as the board shows it. Two stories share an id only when each carries the warning IdTwice; neither is then worked, moved or edited, and a read of the story by that id answers NoSuchStory. */
model Story {
  version: Version;
  id: StoryId;
  sortKey: SortKey;
  shortName: ShortName;
  title: string;

  /** One of the workflow's states; with a warning about its state, a value the workflow does not know, which the board shows in a column of its own at its end named after the value, or empty when no state can be told for it (NoState). */
  state: string;

  /** When the story was closed as done, the day its test passed; null while it is open or closed for another reason, or where its store keeps no such time. */
  @format("date-time") closedAt: string | null;

  priority: string;

  /** The lowest priority the story may be set to: the highest priority of its open issues before review, its sub-issues included, whatever the story's own priority is; a priority set below it is refused (MoveNotAllowed). Null when none of those issues has a priority. */
  leastPriority: string | null;

  /** The story's size, XS to XL, given when it was estimated, or null when it has none. It is the story's own, never added up from its issues' sizes. */
  size: string | null;

  labels: Labels;

  /** The story's web page, or null when it has none. */
  @format("uri") link: string | null;

  /** The issues the story names, in its order, then the sub-issues below them at any depth that it does not name itself, each once with its parent: a move of the story carries them. */
  issues: Issue[];

  /** What the store could not read in the story, which the board shows beside it; empty when nothing. The story is never left out for it. */
  warnings: ItemWarning[];

  /** The start of the assistant for the story's pre-analysis and what became of it, so that a window can open its terminal or say why none runs. Absent where no pre-analysis of the story is recorded, and once it is over. */
  preAnalysis?: StartedTask;
}

/** One story with its description. */
model StoryDetail {
  version: Version;
  id: StoryId;
  shortName: ShortName;
  title: string;

  /** One of the workflow's states; with a warning about its state, a value the workflow does not know, which the board shows in a column of its own at its end named after the value, or empty when no state can be told for it (NoState). */
  state: string;

  /** When the story was closed as done, the day its test passed; null while it is open or closed for another reason, or where its store keeps no such time. */
  @format("date-time") closedAt: string | null;

  priority: string;

  /** The lowest priority the story may be set to: the highest priority of its open issues before review, its sub-issues included, whatever the story's own priority is; a priority set below it is refused (MoveNotAllowed). Null when none of those issues has a priority. */
  leastPriority: string | null;

  /** The story's size, XS to XL, given when it was estimated, or null when it has none. It is the story's own, never added up from its issues' sizes. */
  size: string | null;

  labels: Labels;

  /** The story's web page, or null when it has none. */
  @format("uri") link: string | null;

  /** The issues the story names, in its order, then the sub-issues below them at any depth that it does not name itself, each once with its parent: a move of the story carries them. */
  issues: Issue[];

  /** What the store could not read in the story, which the board shows beside it; empty when nothing. The story is never left out for it. */
  warnings: ItemWarning[];

  /** The story's text. */
  description: string;

  descriptionFormat: TextFormat;

  /** The files attached to the story, those of its section Attachments first and then those linked elsewhere in its text, each in the text's order; empty when there are none, and on a board that takes no attachments. */
  attachments: Attachment[];
}

/** Issues at one revision: a whole story's with next null, or a page of those in no story. */
model IssueList {
  revision: Revision;
  issues: Issue[];

  /** The next page cursor, or null when the selection is complete. */
  next: string | null;
}

/** One issue at one revision. */
model IssueReply {
  revision: Revision;
  issue: IssueDetail;
}

/** One issue on the board. Two issues share an id only when each carries the warning IdTwice; neither is then worked, moved or edited, and a read of the issue by that id answers NoSuchIssue. */
model Issue {
  version: Version;
  id: IssueId;
  sortKey: SortKey;
  shortName: ShortName;
  repository: Name;
  title: string;

  /** One of the workflow's states; with a warning about its state, a value the workflow does not know, which the board shows in a column of its own at its end named after the value. */
  state: string;

  /** When the issue entered its state, from its store: the time of the project's Status value on GitHub. Null when its store cannot tell, as the Git and local stores cannot, never the time it was read, a file's time or a guess. */
  @format("date-time") stateSince: string | null;

  /** The issue's size, or null when it has none. */
  size: string | null;

  /** The issue's priority, Highest to Lowest; absent when the store holds none, or one outside them, which the issue's warnings then name. */
  priority?: string;

  labels: Labels;

  /** For an issue left to build, the minutes expected of it less those its work took so far, never below zero; what it took is its Minutes field as the store holds it. Expected is its estimate; without one, the median minutes of the finished issues of its size in its repository, from at least five of them; with fewer, that median over every repository, from at least five; with fewer still, the project's starting figure for the size. Null when it is not left to build or nothing gives an expectation. */
  @minValue(0) minutesLeft: float64 | null;

  /** The issues of the board blocking it. */
  blockedBy: IssueId[];

  /** The issues blocking it that the board does not hold, such as those of a repository outside the project. No building work is offered for it while any of them, or any of its board blockers, is not done; analysis, estimation and every other work take it like any other. A board blocker is done once it stands in the review state or in a closed state, and holds again once it is back in rework; a wait outside the board is done only once its tracker closed it. Work already started goes on. Empty when there are none. */
  @example(#[
    #{
      reference: "other-org/elsewhere#7",
      done: false,
      link: "https://github.com/other-org/elsewhere/issues/7",
    },
    #{ reference: null, done: null, link: null }
  ])
  waitsOn: Wait[];

  /** The issue this one is a sub-issue of, or null. */
  parent: IssueId | null;

  /** The issue's web page, or null when it has none. */
  @format("uri") link: string | null;

  /** Who works it. A head that names none is worked by an agent; a sub-issue is worked as its parent is. */
  @extension("x-porelo-words", #["AGENT", "MANUAL"]) worker: string;

  /** What the store could not read in the issue, which the board shows beside it; empty when nothing. The issue is never left out for it. */
  warnings: ItemWarning[];
}

/** What is wrong in one of the project's repositories itself, rather than in a story or an issue: for TopicLabels, its labels differ from the topic labels every repository of a project carries - documentation, security, tests, build, dependencies, performance, usability, windows and macos, each with its color and description - or it still carries one of the labels the forge gives a new repository, as the tracker's adapter names them. Its own labels, those of neither list, are no part of it. It holds back no item and no work. */
model RepositoryWarning {
  repository: Name;

  /** An open name of what is wrong; a window shows a kind it does not know with its repository alone. The known kind is TopicLabels. */
  @pattern("^[A-Z][A-Za-z]{0,63}$") kind: string;

  /** The topic labels the repository lacks, in the topic labels' order. */
  @maxItems(9) missing: LabelName[];

  /** The labels the forge gives a new repository that it still carries, less the topic labels, in the order the tracker's adapter names them; empty where it names none. */
  @maxItems(1000) defaults: LabelName[];

  /** The topic labels the repository carries with another color or description, in the topic labels' order. */
  @maxItems(9) differing: LabelName[];

  /** The change the store offers to set the repository right, a Labels with no choices, or null when it offers none. */
  correction: Correction | null;
}

/** One call a repository's Labels correction makes on its forge: Delete a default label, which also takes it off every issue of the repository that carries it, Create a missing topic label, or Update a topic label's color and description to the topic labels'. */
model LabelCall {
  @extension("x-porelo-words", #["Delete", "Create", "Update"]) action: string;
  label: LabelName;

  /** The color it is written with, six lower-case hexadecimal digits; null for a Delete. */
  @pattern("^[0-9a-f]{6}$") color: string | null;

  /** The description it is written with, at most 100 characters; null for a Delete. */
  @maxLength(100) description: string | null;
}

/** What a store could not read in a story or an issue it still shows. A warning about the item's state, parent, blockers, id, kind, worker or risk, but for ParentArchived and PreAnalysisMissing, holds it back, and every issue under it at any depth: no work starts on them, no edit changes them or adds them to a story or as a blocker or takes them out, and no move names them. A warning about the state alone still lets the item move, since a move into a state of the workflow sets it right, and lets each issue under it move too; so does the correction a store offers for it. ClosedUnderOpenState and ParentArchived hold work alone, on the issue and on every issue under it: an edit and a move may still name them. */
model ItemWarning {
  /** An open name of what is wrong; a window shows a kind it does not know as any other. Known kinds are StateOutsideWorkflow, NoState, NoPriority, IdTwice, ParentOutsideProject, ParentArchived, BlockerOutsideProject, IssueOutsideProject, WrongParent, BodyNotSectioned, StoryOutsideOwnRepository, ParentInOtherRepository, BlockedByStory, ParentCircle, SubIssueOfSubIssue, PastOnePage, DependsOnUnplaced, UnknownWorker, UnknownRisk, StoryUnderIssue, AlsoNeedsNotOnBoard, BodyTooLong, UnknownSize, UnknownPriority, UnreadableNumber, IssueBehindStory, UnknownLabel, ClosedUnderOpenState, OpenUnderClosedState, PreAnalysisMissing. ClosedUnderOpenState is an issue's that its tracker has closed while its state is an open one of the workflow: it is shown in that state and no work starts on it. OpenUnderClosedState is an issue's that its tracker has open while its state is a closed one: it is shown in that state, counts as done and holds nothing back. Either is repaired by a move of the issue: into another state, which leaves an issue closed under an open state closed unless that state is a closed one, or into the state it shows, which reopens or closes it on the tracker. ParentArchived is an issue's whose parent, a story or an issue, is archived on the tracker and so not shown: the issue is shown without it and no work starts on it, while an edit and a move may still name it. IssueBehindStory is a story's: its words name each of its issues that stands before the state its issues give it, such as an issue in Idea in a story being implemented; it holds nothing back. UnknownLabel is a local item's whose file names a label outside the topic labels, as a hand edit of the file may; the label is shown and kept, and it holds nothing back. PreAnalysisMissing is a story's with no issue left to it that was set at the tracker itself to a state after the pre-analysis and before building: it holds neither work nor change back and offers no correction. */
  @pattern("^[A-Z][A-Za-z]{0,63}$") kind: string;

  /** Words saying what is wrong, for a tooltip, shown as plain text. They are fixed but for the places a store names: where a store sets nothing right itself, they name where the item is kept, so the person sets it right by hand there. */
  text: string;

  /** Whether the planner holds back work on the item for this warning: no work starts on it, nor on any issue under it. Every warning that holds a move and an edit holds work too; ClosedUnderOpenState and ParentArchived hold work alone. Since kinds are open, a window tells by this field which warning holds work. */
  holds: boolean;

  /** Whether the planner holds back the item's moves and edits for this warning: neither an edit nor a move names it, but for a move out of a state the workflow does not know. A warning that holds work but not change, ClosedUnderOpenState or ParentArchived, leaves an edit and a move of its issue taken; for ClosedUnderOpenState a move into the state it shows is the repair. OpenUnderClosedState holds neither. Since kinds are open, a window tells by this field which warning holds a change. */
  holdsChange: boolean;

  /** The one change the store offers to set the warning right, or null when it offers none: the store decides it when it reads the board, and offers none while another warning holds the item back. A tracker's store offers a Move for an issue's StateOutsideWorkflow, and a Priority for a story's NoPriority and UnknownPriority with the priorities the board offers in `priorities`; none when that is empty. */
  correction: Correction | null;
}

/** The one change that sets a warning right, which the person picks and confirms on the board. */
model Correction {
  /** An open name of the change; a window offers a kind it does not know as none. Known kinds are Move - the issue moved into the state picked, previewed and saved through /moves/preview and /moves as any move of it -, Priority - the story's priority set to the one picked, previewed and saved through /corrections/preview and /corrections - and Labels - a repository's labels brought to the topic labels, previewed and saved through /corrections/preview and /corrections. */
  @pattern("^[A-Z][A-Za-z]{0,63}$") kind: string;

  /** What the person picks from, each a name a request sends back as its `choice`; a state whose name is none such is not offered. At least one for every kind but a Labels, which offers none and has it empty. For a Move, the states in the workflow's order: its open states that no work alone enters, so a correction neither closes the item nor starts work on it. They are what the window offers: a Move is judged as any move by /moves, which may move the issue into any state of the workflow, a closed one too. For a Priority, the priorities the store can hold, the highest first, each one of Highest, High, Medium, Low and Lowest. */
  @maxItems(64) choices: StateName[];
}

/** The correction of one warning on one story, issue or repository, with what the person picked, previewed against the board as the planner reads it; it names exactly one story, one issue or one repository and carries no versions. */
@extension("x-porelo-request", true)
model CorrectionRequest {
  story?: StoryId;
  issue?: IssueId;
  repository?: Name;

  /** The kind of the warning it sets right. */
  @pattern("^[A-Z][A-Za-z]{0,63}$") warning: string;

  /** What the person picked among the correction's `choices`: a state's name for a Move, a priority for a Priority; left out for a Labels, which offers none. The planner checks it against the choices it offers and refuses any other, and a missing one, (CorrectionRefused). */
  @pattern("^[A-Za-z][A-Za-z0-9 _-]{0,63}$") choice?: string;
}

/** A correction the person confirmed, with the digest of its preview and the versions seen, its preview's targets; it names exactly one story, one issue or one repository. A repository's has no targets and sends `seen` as exactly `{}`. */
@extension("x-porelo-request", true)
model CorrectionConfirm {
  requestKey?: RequestKey;
  seen: Seen;
  story?: StoryId;
  issue?: IssueId;
  repository?: Name;
  @pattern("^[A-Z][A-Za-z]{0,63}$") warning: string;

  /** What the person picked, as its preview was asked with; left out for a Labels. */
  @pattern("^[A-Za-z][A-Za-z0-9 _-]{0,63}$") choice?: string;

  digest: PreviewDigest;
}

/** What a correction would write, and the digest its save sends back. */
model CorrectionPreview {
  revision: Revision;
  digest: PreviewDigest;

  /** Every item the correction changes, each once with the version it stands at. The save sends them back in `seen`. Empty for a Labels, which changes no item. */
  targets: Target[];

  /** The story it writes, or null. */
  story: StoryId | null;

  /** The issue it writes, or null. */
  issue: IssueId | null;

  /** The repository whose labels it writes, or null. */
  repository: Name | null;

  /** The kind of the warning it sets right. */
  warning: string;

  /** What the item holds now of what the correction changes, empty when none is told; a Priority's warning tells none, so it is empty for one, and so is a Labels', whose calls say what changes. */
  from: string;

  /** What it is written with, the choice picked; empty for a Labels, which its calls say. */
  to: string;

  /** For a Labels, every call it makes on the repository's forge, in the order it makes them: each default label deleted, then each missing topic label created, then each differing one updated, each in its list's order; the repository's own labels are never named. Empty for every other kind. */
  @maxItems(1009) calls: LabelCall[];
}

/** The board's revision and the versions of the corrected targets after the save; a correction never writes a state, so it stops no run. */
model CorrectionSaved {
  revision: Revision;
  versions: WrittenVersions;
}

/** An open issue of the story no task of the proposal names, since the board holds it back. A warning holds it back from every work; a blocker or a wait not done only from the building work, the one that builds and pushes and takes work from the backlog state, so analysis, estimation and every other work take it. */
model HeldIssue {
  issue: IssueId;

  /** Why, in the words of its warnings, of its id that names two issues, of the blockers it waits on, or of a held parent above it, named as "it stands under" the parent followed by the parent's own reason. */
  reason: string;
}

/** An issue an issue of the board waits on that the board does not hold. */
model Wait {
  /** The issue's id as the tracker names it, which for one outside the project may hold a `/`, such as `other-org/elsewhere#7`; or null when the tracker names a blocker the person's login cannot read. */
  reference: string | null;

  /** Whether it is done; null when it could not be read, which holds the issue back as not done. */
  done: boolean | null;

  /** Where a person reads it on the tracker, or null when not known. */
  @format("uri") link: string | null;
}

/** One issue with its text and sub-issues. */
model IssueDetail {
  version: Version;
  id: IssueId;
  shortName: ShortName;
  repository: Name;
  title: string;

  /** One of the workflow's states; with a warning about its state, a value the workflow does not know, which the board shows in a column of its own at its end named after the value. */
  state: string;

  /** When the issue entered its state, from its store: the time of the project's Status value on GitHub. Null when its store cannot tell, as the Git and local stores cannot, never the time it was read, a file's time or a guess. */
  @format("date-time") stateSince: string | null;

  /** The issue's size, or null when it has none. */
  size: string | null;

  /** The issue's priority, Highest to Lowest; absent when the store holds none, or one outside them, which the issue's warnings then name. */
  priority?: string;

  labels: Labels;

  /** For an issue left to build, the minutes expected of it less those its work took so far, never below zero; what it took is its Minutes field as the store holds it. Expected is its estimate; without one, the median minutes of the finished issues of its size in its repository, from at least five of them; with fewer, that median over every repository, from at least five; with fewer still, the project's starting figure for the size. Null when it is not left to build or nothing gives an expectation. */
  @minValue(0) minutesLeft: float64 | null;

  /** The issues of the board blocking it. */
  blockedBy: IssueId[];

  /** The issues blocking it that the board does not hold, such as those of a repository outside the project. No building work is offered for it while any of them, or any of its board blockers, is not done; analysis, estimation and every other work take it like any other. A board blocker is done once it stands in the review state or in a closed state, and holds again once it is back in rework; a wait outside the board is done only once its tracker closed it. Work already started goes on. Empty when there are none. */
  @example(#[
    #{
      reference: "other-org/elsewhere#7",
      done: false,
      link: "https://github.com/other-org/elsewhere/issues/7",
    },
    #{ reference: null, done: null, link: null }
  ])
  waitsOn: Wait[];

  /** The issue this one is a sub-issue of, or null. */
  parent: IssueId | null;

  /** The issue's web page, or null when it has none. */
  @format("uri") link: string | null;

  /** Who works it. A head that names none is worked by an agent; a sub-issue is worked as its parent is. */
  @extension("x-porelo-words", #["AGENT", "MANUAL"]) worker: string;

  /** What the store could not read in the issue, which the board shows beside it; empty when nothing. The issue is never left out for it. */
  warnings: ItemWarning[];

  /** The issue's text. */
  text: string;

  textFormat: TextFormat;
  subIssues: IssueId[];

  /** The issue's What must be true paragraph; absent when the text has none. */
  whatMustBeTrue?: string;

  /** The files attached to the issue, those of its section Attachments first and then those linked elsewhere in its text, each in the text's order; empty when there are none, and on a board that takes no attachments. */
  attachments: Attachment[];
}

@extension("x-porelo-request", true)
model StoryWorkProposalRequest {
  ...Record<never>;

  /** A state named by the workflow. */
  to: string;

  issues?: ChosenIssues;
}

/** The story's issues the work is for, each an open issue of the story an agent works, standing in a state the target's rule takes work from, or in the target itself where the story's run raised it with the reason the Start passes over, or for a proposal with any reason a Start may pass over, and it is worked there again; absent for the story's own work, its least advanced open issues the rule takes from. A list naming any other issue is refused whole. */
@JsonSchema.uniqueItems
@minItems(1)
@maxItems(1000)
model ChosenIssues is IssueId[];

model StoryWorkProposal {
  modes: string[];
  repositories: PlanRepositoryWork[];

  /** START until the run supplies an active coordinator record; otherwise TELL. */
  @extension("x-porelo-words", #["START", "TELL"]) coordinator: string;

  @maxLength(4000) comment: string = "";
  readingRounds: ReadingRounds = 2;
  issueReadingRounds: IssueReadingRounds[] = #[];
  revision: Revision;

  /** The story's open issues a person works (worker MANUAL), in story order: no task of this proposal names them, and a person moves them through the work by hand. */
  manual: IssueId[];

  /** The story's open issues held back, in story order, each with why: by a warning about their state, parent, blockers or id, as the run of another story began it and goes on with it, or, for the building work alone, by an open blocker or wait. No task of this proposal names them. A Start naming one is refused; a plan's release gives one that only a blocker or a wait holds to the task of its blockers or keeps it waiting in its run. */
  held: HeldIssue[] = #[];

  /** The agents of the planner's machine that take no model, by name, sorted: Porelo lists them without a model flag and refuses any model for them. The planner starts them with none, whatever a rule or an order names; the window asks no model for them and sends the one their rule offers. Empty where Porelo could not list its agents. */
  noModel: string[];

  /** What the release of the Start's stock has to name, before a run exists, in the order of the names: each repository of the first tasks the order offers and of the story's open issues an agent works, those held back included, once. `wanted` counts the first tasks an unattended order starts without a press; `left` is absent, as no stock exists yet. `repositories` names only the repositories whose work starts now. */
  releaseRepositories: ReleaseRepository[];

  /** Whether a first task of the order reads every repository of the project. */
  wholeProject: boolean;

  /** The one issue the work is for: the one the Start names, where it names exactly one and the run would hold back no other issue of the story; absent for the work of a story. */
  issue?: IssueId;

  /** The analysis the Start makes, present exactly for a working state whose rule's `result` is ANALYSIS or ESTIMATE. The Start then starts no task of a run: `repositories` is empty, `modes` keeps its values only since an order names a `mode`, and that mode, `readingRounds` and `issueReadingRounds` have no effect. `releaseRepositories` and `wholeProject` name what the analysis's agents need, reviewers included. */
  analysis?: ProposedAnalysis;
}

/** The analysis a Start would make, with the work rules' values, which hold unless the order's `analysis` chooses others. Computing it makes nothing. */
model ProposedAnalysis {
  /** Each agent, the lanes before the whole-set reviewers, each name once. */
  @minItems(1) agents: ProposedAnalysisAgent[];

  /** How many hours the analysis runs at most, from the start of its agents. */
  @minValue(1) @maxValue(168) hours: int64;

  /** Its usage bound in tokens for each issue of its stories, cache reads included. */
  @minValue(1) tokensPerIssue: int64;
}

/** One agent of an analysis a Start would make. */
model ProposedAnalysisAgent {
  /** Its name in the analysis, as AnalysisAgent has it once made; the order names it by this. */
  @minLength(1) @maxLength(64) name: string;

  /** LANE, the agent of the repositories one owner works; REVIEWER, a whole-set reviewer. */
  @extension("x-porelo-words", #["LANE", "REVIEWER"]) kind: string;

  repositories: Name[];

  /** Whether its task reads all repositories of the project, read only. */
  wholeProject: boolean;

  /** The agent program proposed, by the name Porelo lists it. */
  @minLength(1) agent: string;

  @minLength(1) `model`: string;

  /** The effort proposed; absent for none. An open name, since its values are Porelo's per agent. */
  @minLength(1) @maxLength(128) effort?: string;

  /** Every agent program the rule offers it, each with the model it offers, in the rule's order, the proposed one first. */
  @minItems(1) offered: PlanOffer[];
}

@extension("x-porelo-request", true)
model PlanRepositoryWork {
  ...Record<never>;
  repository: Name;

  /** The proposal's issue identities in order; immutable at acceptance. */
  issues: IssueId[];

  main: PlanWorker;

  /** The standing tasks this repository's rework goes on in, by their container names, as Porelo answered when the work was proposed; more than one where its issues were built by different tasks. In a proposal alone: absent in a run's record, and never read from an order. Absent where the work starts in new tasks, and where Porelo gave no whole answer. */
  @JsonSchema.uniqueItems @minItems(1) goesOnIn?: string[];
}

@extension("x-porelo-request", true)
model PlanWorker {
  ...Record<never>;
  name: string;

  /** The role the work rule offers this task, as the project's work rules define it: one that pushes work for work that builds; one that reports findings for a reading started by hand, which starts one task per issue reading the issue's last landed build. The planner's words: of a role sent back only the name is read, and it must be the offered one. */
  role: TaskRole;

  @minLength(1) agent: string;
  @minLength(1) `model`: string;

  /** The rule's order, expanded after the operator's final choices. */
  @maxLength(4000) brief: string;

  /** The effort chosen: the rule's for the issues' risk as proposed, or the person's as sent back; left out for none, and null is read as left out. An open name, not an enum, since its values are Porelo's per agent. */
  @extension("x-porelo-null", "left-out") @minLength(1) @maxLength(128) effort?: string | null;

  /** Where the rule's choice of agent, model and effort came from, for example "Reading, risk harm"; the planner's words, which it never takes back from a caller. Empty when not known. */
  chosenBy?: string;

  /** Every agent the rule offers this task, each with the model it offers, in the rule's order, the proposed agent first, so a window can preselect the first one ready on the machine the task goes to. The planner's words, which it never takes back from a caller; absent where it names none, as in a run's record or from an older planner. */
  offered?: PlanOffer[];
}

@extension("x-porelo-request", true)
model PlanOffer {
  ...Record<never>;
  @minLength(1) agent: string;
  @minLength(1) `model`: string;
}

@minValue(1)
@maxValue(10)
scalar ReadingRounds extends int64;

@extension("x-porelo-request", true)
model IssueReadingRounds {
  ...Record<never>;
  issue: IssueId;
  rounds: ReadingRounds = 2;
}

@extension("x-porelo-request", true)
model StoryWorkRequest {
  ...Record<never>;
  project: Name;
  story: StoryId;
  to: string;
  mode: string;
  seen: Seen;
  repositories?: PlanRepositoryWork[];
  @maxLength(4000) comment?: string;

  /** What the person found, for a rework from outside its reading, such as a story dropped from Review onto Reworking: such a start needs it, nonblank, and is refused without it as ReworkNeedsFindings; every other start is refused with it as InvalidSettings. It is written as each such issue's Findings, one bullet a line, before the offers, and handed to the task's order as a reading's findings are. */
  @maxLength(4000) findings?: string;

  readingRounds?: ReadingRounds = 2;

  /** Only proposal issues, each at most once. */
  issueReadingRounds?: IssueReadingRounds[];

  issues?: ChosenIssues;
  replaces?: RunId;
  passOver?: PassOver;

  /** What the person chose for the analysis the Start makes; without it the proposal's values hold. At a Start into a state whose rule asks for no analysis or estimate it is refused as InvalidSettings. */
  analysis?: ChosenAnalysis;
}

/** The person's choices for the analysis a Start makes, whole. */
@extension("x-porelo-request", true)
model ChosenAnalysis {
  ...Record<never>;

  /** Each agent the proposal names, once, in any order. A name the proposal does not hold, one missing or one named twice is refused as InvalidSettings. */
  @minItems(1) agents: ChosenAnalysisAgent[];

  /** How many hours the analysis runs at most, from the start of its agents, 1 to 168; another value is refused as InvalidSettings. */
  hours: int64;

  /** The usage bound in tokens for each issue, above 0; another value is refused as InvalidSettings. */
  tokensPerIssue: int64;
}

/** The agent program, model and effort one agent of the analysis works with. */
@extension("x-porelo-request", true)
model ChosenAnalysisAgent {
  ...Record<never>;

  /** The agent's name, as the proposal gives it. */
  @minLength(1) @maxLength(64) name: string;

  /** An agent program the proposal offers this agent; another is refused as WorkNotAllowed. */
  @minLength(1) agent: string;

  /** Any model that is a plain name; the one offered is only the proposal. */
  @minLength(1) `model`: string;

  /** The effort; left out for none. */
  @minLength(1) @maxLength(128) effort?: string;
}

/** The reason of one issue a Start answers with a new run in place of the run named, as the person saw it. */
@extension("x-porelo-request", true)
model PassOver {
  ...Record<never>;
  issue: IssueId;
  reason: PassOverReason;
  run: RunId;
}

/** The run the person saw, which the stop ends only while it stands, and what they saw of it before a move. `tasks`, `offers` and `move` are taken only beside `run`. */
@extension("x-porelo-request", true)
model StopRequest {
  ...Record<never>;
  run?: RunId;

  /** Each task at work the person was shown, as movesOverWork names it, in any order. */
  @maxItems(1000) tasks?: string[];

  /** Each offer not yet started the person was shown, in any order. */
  @maxItems(1000) offers?: OfferId[];

  /** The batch of moves the run is stopped for, as saveMoves is sent it right after, but without a `requestKey`: the stop saves nothing of it, so one sent here is checked and then passed over. */
  move?: Moves;
}

/** What works on the items of a batch of moves. */
model MovesOverWork {
  /** Each run with a task at work over the batch, once; empty when none works there. */
  runs: RunAtWork[];
}

/** A run with tasks at work over a batch of moves, with what its stop ends. */
model RunAtWork {
  story: StoryId;

  /** The story's state now. */
  from: string;

  /** The state the batch moves the story to; empty when it moves only issues of it. */
  to: string;

  run: RunId;

  /** Each task at work, which the stop ends. */
  tasks: string[];

  /** Each offer not yet started, which the stop withdraws. */
  offers: OfferId[];
}

/** The offers the order recorded and what became of their starts. The planner, not the window, hands each offer to Porelo's Start, with the offer as Start's callerKey, and again by itself only while it waits; the answer comes after the planner's first pass over these offers has ended, at most 60 seconds, and an offer Porelo has not answered by then is `starting` and is followed by the planner on. A group of the order is offered only while the plan places it to start now: `tasks` holds the offers placed now and `held` every other group of the order with its reason, which is offered by itself, with the settings the person chose, once the plan places it. An order whose groups all wait answers no task, which is no refusal: the order was taken. */
model StoryWorkOrder {
  ...Record<never>;
  revision: Revision;

  /** The offers the plan places to start now, as ordered, for display; nothing in them is handed to Start by the window. Empty where every group of the order waits. */
  tasks: PlanningStartTask[];

  /** Each group of the order the plan holds back now, with its reason; absent or empty where none waits. Its offer is recorded and is not in `tasks` or `starts`. */
  held?: HeldGroup[];

  /** One entry for each offer in `tasks`, in the same order. */
  starts: StartedTask[];

  /** The analysis the Start made, present exactly for a working state whose rule's `result` is ANALYSIS or ESTIMATE; `tasks` and `starts` are then empty and `held` is absent. Its agents are not started yet: getAnalysis answers its release, and startAnalysis starts them once the person released the keys. */
  analysis?: AnalysisId;
}

/** What became of the start of one offer. `key` is the callerKey the planner gave Start, always the offer's id, by which the task is found again in Porelo's task list and records. The task is named by its container and its machine, which together open its terminal. */
model StartedTask {
  ...Record<never>;
  @format("uuid") offer: string;

  /** The callerKey Start was given; equal to `offer`. */
  @format("uuid") key: string;

  /** starting: Start was called and has not answered yet. started: Porelo started the task, `container` and `machine` are present. waiting: Porelo cannot start now and the planner asks again by itself, nothing was made and nothing is lost; `waitsOn` says for what. refused: Porelo refused, or the planner starts no task of the offer (NotStartedByPlanner); `refusal` has its name, parameters and words, and the planner does not ask again. A waiting start that was pressed for, or that of the person's assistant, ends with the planner's restart and is pressed for again; the planner gives back the keys of such a press when it ends. */
  @extension("x-porelo-words", #["starting", "started", "waiting", "refused"])
  state: string;

  /** The started task's container name, present with started. */
  container?: string;

  /** The machine the task runs on, present with started. */
  machine?: string;

  /** Present with waiting. vaultLocked: the Porelo-Vault is locked, so unlock it. startsHeld: the account's unattended starts are held and the person lifts the hold in Porelo. noCertifiedKey: the stock of keys for the run (or for this pressed start) is used up, so the person certifies more in Porelo. notReleased: keys are left in that stock, but the release of none names the task's repository, or the whole project for a task that reads every repository, so the person releases it in Porelo; the run's or the plan's stock `releaseRepositories` says what the release has to name. conversationUnreachable: the plan's chat cannot be reached now, which passes by itself; the project's `planHeld` says why in Porelo's words. functionNotOffered: this machine's Porelo no longer offers a function the work needs, `functions` names each; nothing was taken, and the planner goes on by itself once they are offered. memoryShort: Porelo refused the start because too little of the person's memory on the host is free; nothing was made, the planner asks again by itself, and the project's `planHeld` says why in Porelo's words. Stopping a task helps. signInNeeded: Porelo answered SignInNeeded, since the agent `signInAgent` names has no sign-in on this machine for the provider of its model, one for another provider not counting; the person signs it in, nothing was made, and the planner asks again by itself. */
  @extension(
    "x-porelo-words",
    #[
      "vaultLocked",
      "startsHeld",
      "noCertifiedKey",
      "notReleased",
      "conversationUnreachable",
      "functionNotOffered",
      "memoryShort",
      "signInNeeded"
    ]
  )
  waitsOn?: string;

  /** Present exactly with signInNeeded: the agent that needs the sign-in, by the name Porelo's Start names it. */
  signInAgent?: string;

  /** Present exactly with functionNotOffered: each function the work needs and this machine's Porelo does not offer, once, by the name Porelo's contract gives it, such as Gate; at least one. A reader shows a name it does not know. */
  functions?: string[];

  refusal?: TaskRefusal;
}

/** One group of a run's work the plan holds back: it is offered by itself once the plan places it to start, with the settings the person chose. An offer whose Start is in flight is never held back, and a started task is never stopped by a placement. */
model HeldGroup {
  ...Record<never>;

  /** The plan's name of the group; the repository for an offer of no group, a reading, a rework or one the person pressed for, that its plan's usage bound holds back, and for every offer of a plan that cannot be read now. */
  group: string;

  /** The lane the group runs in; empty where the plan places no group of it. */
  lane: string;

  task: PlanningStartTask;

  /** Why the group waits, by its placement's code, such as LANE_BUSY (another group, or a task Porelo's restart took and that may come back, works in its lane), PLAN_USAGE_REACHED (a usage bound of its plan is reached, which keeps a reading, a rework and an offer the person pressed for too) or NOT_PLACED (the plan does not place it yet, or cannot be read now, which keeps every offer of it); a code not known is shown by its text. Absent where the plan places the group to start and only the plan's own reasons (`planHeld`) keep it. */
  reason?: string;

  /** The reason in words, present with `reason`. */
  reasonText?: string;
}

/** One reason why the plan starts nothing now; CONVERSATION_UNREACHABLE, MEMORY_SHORT and SIGN_IN_NEEDED keep only the starts they name, and the rest of the plan goes on. Porelo's hold after a restart is one of STARTS_HELD, named in `holds` like every other. */
model PlanHeldReason {
  ...Record<never>;

  /** STARTS_HELD: the account's unattended starts are held, `holds` names each, or none where Porelo did not say, which is never read as no hold. VAULT_LOCKED: the Porelo-Vault is locked; the placements rest on the last read (`placedAt`). USAGE_REACHED: the agents' usage limit is reached. RECORDS_UNREAD: Porelo's task records are not read yet. CONVERSATION_UNREACHABLE: a plan's chat cannot be reached now, in Porelo's words, which keeps that plan's tasks that start in its chat and passes by itself. FUNCTION_NOT_OFFERED: this machine's Porelo does not offer a function the plans' work needs, `text` names each; it passes by itself once they are offered. MEMORY_SHORT: too little of the person's memory on the host is free; `text` says in Porelo's words what the person may use, what is in use and what is free. It keeps only the starts Porelo refused for it, stops no other offer and passes by itself. SIGN_IN_NEEDED: Porelo refused a start because the agent `agent` names has no sign-in on this machine for the provider of its model; it keeps only that agent's starts, which start by themselves once the person signed it in. Each such agent is a reason of its own. */
  @extension(
    "x-porelo-words",
    #[
      "STARTS_HELD",
      "VAULT_LOCKED",
      "USAGE_REACHED",
      "RECORDS_UNREAD",
      "CONVERSATION_UNREACHABLE",
      "FUNCTION_NOT_OFFERED",
      "MEMORY_SHORT",
      "SIGN_IN_NEEDED"
    ]
  )
  code: string;

  /** The reason in words. */
  text: string;

  /** For STARTS_HELD, each hold of the account's starts, Porelo's after a restart included; empty otherwise. */
  holds: StartsHold[];

  /** Present exactly with SIGN_IN_NEEDED: the agent that needs the sign-in, by the name Porelo's Start names it. */
  agent?: string;
}

/** One hold of the account's unattended starts, as Porelo lists it. */
model StartsHold {
  ...Record<never>;

  /** emergency (the person's emergency stop), host (the host holds the starts), restart (Porelo holds the unattended starts after a restart until the person lifts it), or a kind not known, shown by its word and never as no hold. */
  kind: string;

  /** Names the hold, which its lift names. */
  id: string;

  /** When it began; absent where Porelo gave no readable time. */
  @format("date-time") since?: string;

  /** Who set it, as `<kind>:<id>` such as person:cli or host:porelo-host; absent where Porelo names nobody. */
  by?: string;

  /** For kind host, why the host holds (lock, down); absent for the other kinds. */
  reasons?: string[];

  /** Whether the person lifts it on the machine's page of the window; a host's hold only the host lifts. */
  liftable: boolean;
}

/** One group of the run's work, as the plan places it. */
model PlanWorkGroup {
  ...Record<never>;

  /** The plan's name of the group, `<story>:<issue>` for an issue of the run's story. */
  group: string;

  /** The lane the group runs in, the agent responsible for its repository, else the repository. */
  lane: string;

  /** Why the group waits, as `HeldGroup.reason`; absent for a group placed to start or at work. */
  reason?: string;

  /** The reason in words, present with `reason`. */
  reasonText?: string;
}

/** One line of a project's `project.yml` as it should stand there, its indent included, without a line break. */
@minLength(1)
@maxLength(512)
@pattern("^[^\\r\\n]+$")
scalar ProjectFileLine extends string;

/** What the project's `project.yml` still lacks for the person's assistant. */
model AssistantStart {
  ...Record<never>;

  /** The lines to stand in `project.yml`, in the file's order, so that they can be copied as they are; empty when nothing is missing. They hold the planner's own entries alone: `signed`, and under `tools` the entry `planner` with its `access` and its `tools`, the parent keys included. `tools` names every operation the assistant is given, those that read too, since Porelo grants a tool by name only where the file names it. Each is whole: where a line of that key stands already, this one replaces it and names again what stands in it. Nothing else of the file is ever among them, nor a fault found reading it. */
  @maxItems(32) projectFileLines: ProjectFileLine[];

  /** The newest offer of the person's assistant recorded for this project and what became of it, in any state, whether its task still runs or not, so that a window opened anew finds it: its `key` is the callerKey of the start in Porelo's list. Absent where none is recorded. */
  last?: StartedTask;

  /** The words the start of a story's pre-analysis is filled in with, as the project's `stories/work.yml` gives them; `{story}` in them stands for the story's id, and the window replaces it. Absent where the file gives none; the window then uses its own. */
  @minLength(1) @maxLength(4000) preAnalysisWords?: string;
}

/** The recorded offer of the person's assistant and what became of its start, as for a story's work. */
model AssistantStarted {
  ...Record<never>;
  task: PlanningStartTask;
  start: StartedTask;
}

@extension("x-porelo-request", true)
model AssistantRequest {
  ...Record<never>;
  requestKey?: RequestKey;

  /** The person's first words to the assistant, an idea or a task, not blank, counted in Unicode code points. */
  @minLength(1) @maxLength(4000) words: string;

  /** Whether the caller confirms the lines of the words that name who asked for them; without it such a line refuses the offer (TextNeedsConfirm). A dated line is refused either way (TextDated); a refused offer is not recorded. */
  confirm?: boolean = false;

  /** The agent the person chose for the assistant, 1 to 128 UTF-16 code units, not blank, with no control character. It must be an agent a sound work rule offers, else the request is refused (WorkRefused) before anything is recorded. `agent` and `model` come together: one without the other is refused (InvalidSettings). With both absent the planner takes the first sound work rule's agent, model and effort. */
  @minLength(1) @maxLength(128) agent?: string;

  /** The model the person chose, with the same bounds as `agent`; any plain name, the rule's own only being the default. */
  @minLength(1) @maxLength(128) `model`?: string;

  /** The story the assistant is for: an open story without issues, or only with issues closed as not planned, in a state before the pre-analysis. Absent for an assistant of no story. */
  story?: StoryId;

  /** The versions seen; the target is the story. `story` and `seen` come together: one without the other is refused (InvalidSettings). */
  seen?: Seen;
}

/** One task for Porelo's Start. The members `readOnly`, `allRepositories`, `noGate`, `place`, `rights`, `readLanded` and `projectServices` are named as Start takes them and are handed to it as given: the window derives none of them and adds none. The order has no other member for Start's parts but Start's `toolGrants`, which the planner hands on by itself, from the role's tools in the work rules, for the person's assistant as startAssistant says, or as an empty list, and names here nowhere; and none for `credentials`, `clearance` or `upstream`, which the planner never hands on. No member names the kind of the workspace: `readOnly` is one repository read only, `allRepositories`, which stands without `readOnly`, is every repository of the project read only, `noGate` is no workspace, a `place` at another task's push or pull request is that task's work, and anything else is the task's own work. repository and role are present for work and absent for the person's assistant; repositoryKey goes with repository and is also absent where project.yml names no such repository; result is present only for a task whose role hands back a result, and given only for it. */
model PlanningStartTask {
  ...Record<never>;
  @format("uuid") offer: string;

  /** The repository's name at the forge, as the board and its issues name it. */
  repository?: Name;

  /** The key project.yml gives `repository`, the project's name for the project's own: the name Porelo knows it by, for everything the window asks Porelo about this start. Present whenever `repository` is, except where project.yml names no such repository; the window then asks Porelo nothing about this start and never takes `repository` in its place. */
  repositoryKey?: Name;

  issues: IssueId[];

  /** work for a task a work rule offers, which names its role; assistant for the person's assistant, which names none. */
  @extension("x-porelo-words", #["work", "assistant"]) kind: string;

  /** The role bound to the offer, as the project's work rules define it, for the person to read; Start is handed no role. Present for work, absent for the person's assistant. */
  role?: TaskRole;

  /** The name of the existing Porelo task Start is to run again, handed to Start as its task as given: present exactly for an author sent back to its own work, at its task's gate push or at its task's own pull request, and absent for every new task. Never present where the place is another task's work. */
  task?: TaskLabel;

  /** Present only as true: Start is asked under a task name of the window's own choosing, one no task of the project holds, never the repository's own task. Set for a task that reads another task's work and for the building work of an issue the run's Start held back; absent for every other. Never present together with `task`. */
  ownTask?: boolean;

  /** Present only as true, on at most one task of an answer: the first task with mode AGENT whose role pushes work, or the person's assistant. The window opens its terminal on that task; when none qualifies, none is marked. */
  opensTerminal?: boolean;

  agent: string;
  `model`: string;

  /** The effort Start is handed: the one the person's order sent back for a task started by hand, the rule's for the issues' risk for one that starts by itself; absent for none. */
  @minLength(1) @maxLength(128) effort?: string;

  /** Where the rule's choice of agent, model and effort came from; absent when not known. */
  chosenBy?: string;

  mode: string;

  /** The complete starting prompt, at most 65536 UTF-8 bytes. */
  prompt: string;

  /** The plain name of the file the task hands back, without a directory: readiness.json for a readiness check, the one stage that hands back its result; a story's analysis and estimate are analyses. */
  @pattern("^[A-Za-z0-9][A-Za-z0-9._-]{0,127}$") result?: string;

  /** The files the task is given to read, read only, in the order of its issues: each issue's text as the store holds it now, newer than any copy in the task's checkout. Absent or empty for work that pushes. At most 16 files, each text at most 65536 UTF-8 bytes, all together at most 1048576. */
  @maxItems(16) given?: GivenFile[];

  /** Start's `screenGiven`, always named and never left to Porelo's default: whether the message filter screens each file of `given` before the task is made. The planner always sets it, with files or without, so a file the filter withholds stops the start. */
  screenGiven: boolean;

  /** Start's `readOnly`, present only as true, for a task that only reads one repository; never beside `allRepositories`, which Start refuses. */
  readOnly?: boolean;

  /** Start's `allRepositories`, present only as true and without `readOnly`, for a task that reads every repository of the project. */
  allRepositories?: boolean;

  /** Start's `noGate`, present only as true, for a task without a workspace. */
  noGate?: boolean;

  /** Start's `rights`, always named and never left to Porelo's default: the actions and judgments of the task's role in one list. An empty list is a task holding no right. */
  @JsonSchema.uniqueItems @maxItems(9) rights: RightName[];

  /** Start's `readLanded`, always named: the Porelo task names whose forwarded work the task also reads, so Porelo's gate gives it their branches read only; empty for none. */
  readLanded: TaskLabel[];

  /** Start's `projectServices`, always named: whether the task has the project's services; always false for a task at another task's work. */
  projectServices: boolean;

  /** The values Start is handed for the parameters its project file declares, each name with a list of values, a one-value parameter a list of one; present only on a planned stage's task of a project a tracker keeps, never on that of the person's assistant, and absent, never null, otherwise. */
  parameters?: PlanningStartParameters;

  /** Where the run works, handed to Start as its `place` unchanged; absent only for a new task's own gate push, which Start takes as the default. A task at another task's work always names its place, the one push or pull request it reads, which alone tells Start whose work it is. The gate push of a task sent back to its own work is that task's own, and the order's `task` names it. */
  place?: RunPlace;
}

/** Where a run works. Exactly one member is present. */
@JsonSchema.minProperties(1)
@JsonSchema.maxProperties(1)
model RunPlace {
  ...Record<never>;
  gatePush?: GatePush;

  /** A pull request at the forge by its address, such as https://github.com/owner/repo/pull/12, or http at a machine's own forge: ASCII only, with a host and without user info, query or fragment; Porelo judges at Start which forge the host names. */
  @minLength(9)
  @maxLength(2048)
  @pattern("^https?://[!-~]+$")
  pullRequest?: string;

  /** The task's own pull request, the one its pushes opened; present only as true. */
  ownPullRequest?: boolean;
}

/** A push waiting at Porelo's gate, named by its task's name within the project. */
model GatePush {
  ...Record<never>;

  /** The project's repository; absent for the task's own. */
  repository?: Name;

  name: TaskLabel;
}

/** The parameters of Start the planner orders; no other name is allowed. */
model PlanningStartParameters {
  ...Record<never>;

  /** Every issue the task owns, in the order of the task's issues, each once. */
  @JsonSchema.uniqueItems
  @minItems(1)
  @maxItems(16)
  ISSUE: TrackerIssue[];

  /** The name of the stage's phase the task works, as one value. */
  @minItems(1) @maxItems(1) PHASE: PhaseName[];
}

model GivenFile {
  /** A plain file name made from the id of an issue the task owns, with .md; a character a file name does not take, and a `.` at the id's end, is written as `-`, such as `web-12.md` for `web#12`. Two ids of one order never give one name. */
  @pattern("^(?!.*\\.\\.)[A-Za-z0-9][A-Za-z0-9._-]{0,139}\\.md$")
  name: string;

  /** The issue's text, at most 65536 UTF-8 bytes. */
  text: string;
}

@pattern("^[A-Za-z0-9][A-Za-z0-9_.-]{0,127}$")
scalar CallerLabel extends string;

@pattern("^[A-Za-z0-9][A-Za-z0-9_.-]{0,127}$")
scalar TaskLabel extends string;

/** What a task may do. All but decide and plan are Porelo's fixed words, as its Start takes them: the actions at its place (push, reply, openThreads, resolveThreads), the rights of its own endpoint (start, stop, done, report) and the one judgment, reject. What each of these allows is Porelo's to say. decide is the planner's own, the right of a plan's deputy: a task that holds it reads, answers and reports in its plan, as `x-needs-right` names it at an operation. plan is the planner's own too, the right of a plan's assistant: a task that holds it changes the inputs of its own running plan and splits its stories, and is refused every other operation that writes. Porelo is never sent either. */
enum Right {
  push,
  reply,
  openThreads,
  resolveThreads,
  start,
  stop,
  done,
  report,
  reject,
  decide,
  plan,
}

/** A role of the project's tasks, as its work rules define it: a name, how its task ends and the parts of a start. The planner knows no role by its name, so a role a project adds is served like any other; Porelo is never handed a role, only the parts. */
@extension("x-porelo-request", true)
model TaskRole {
  ...Record<never>;

  /** The role's name in the project's work rules, shown as given; the work rules load no name that holds a control character or a format character, such as one that changes the direction of text. */
  @minLength(1)
  @maxLength(64)
  @pattern("^[^\\u0000-\\u001F\\u007F-\\u009F\\u2028\\u2029]+(?![\\s\\S])")
  name: string;

  /** How a task of the role ends, from the planner's fixed list: it pushes work, reports findings, gives points at a place, or hands back a result. A role that may reject ends as GIVES_POINTS and holds reject among its rights. */
  endKind: TaskEndKind;

  /** The kind of the role's workspace, in the words Porelo's task row records it by: the task's own work, another task's work, read only for one repository or for all, or no workspace. Shown only; a start order tells the workspace by Start's own members. */
  workspace: TaskWorkspace;

  /** Whether a task of the role also reads the forwarded work of the tasks whose build it reads. */
  readLanded: boolean;

  /** Whether a task of the role has the project's services; never true for another task's work. */
  projectServices: boolean;

  /** The role's actions and judgments in one list; empty for a role holding no right. */
  @JsonSchema.uniqueItems @maxItems(11) rights: Right[];
}

/** A Git ref name of 1 to 255 characters (Unicode code points), letters beyond ASCII included, without "..", control characters, spaces, line or paragraph separators or any of ~^:?*[\, not starting with - or /, not ending with / or .lock. */
@minLength(1)
@maxLength(255)
@pattern("^(?![-/])(?![\\s\\S]*\\.\\.)(?![\\s\\S]*/$)(?![\\s\\S]*\\.lock$)[^\\u0000-\\u0020\\u007F-\\u009F\\u2028\\u2029~^:?*\\[\\\\]+$")
scalar RefName extends string;

/** Where a task's work landed, copied unchanged from Porelo's task row; the planner never derives one of these names. A reader's order names the commit and the remote-tracking name, read after `git fetch origin`. */
@extension("x-porelo-request", true)
model Landing {
  ...Record<never>;
  branch: RefName;

  /** The ref Porelo serves the work under, a RefName starting with refs/. */
  @minLength(6)
  @maxLength(255)
  @pattern("^refs/(?![\\s\\S]*\\.\\.)(?![\\s\\S]*/$)(?![\\s\\S]*\\.lock$)[^\\u0000-\\u0020\\u007F-\\u009F\\u2028\\u2029~^:?*\\[\\\\]+$")
  ref: string;

  /** The remote-tracking name a reader sees after a plain git fetch, such as origin/landed/t/b. */
  remote: RefName;

  /** The landed commit, 40 or 64 lowercase hex digits. */
  @pattern("^([0-9a-f]{40}|[0-9a-f]{64})$") commit: string;
}

/** container is required for every event but REFUSED and forbidden for it, since Porelo started none; ended is required only for ENDED and forbidden for the others; landed, with at least one entry, is required only for LANDED and forbidden for the others, whose end carries its own; refusal is required only for REFUSED and forbidden for the others. */
@extension("x-porelo-request", true)
model TaskEventRequest {
  ...Record<never>;
  @format("uuid") offer: string;
  event: TaskEventKind;
  container?: TaskLabel;

  /** The machine's name as the person sees it, 1 to 128 Unicode code points (not UTF-16 code units), without control characters or line breaks. Kept and answered back verbatim, never used as a path, a file name or a URL. */
  @minLength(1)
  @maxLength(128)
  @pattern("^[^\\u0000-\\u001F\\u007F-\\u009F\\u2028\\u2029]+(?![\\s\\S])")
  machine: string;

  ended?: TaskEnded;
  @minItems(1) landed?: Landing[];
  refusal?: TaskRefusal;
}

/** What a Start was refused with, kept as given; the planner judges no name of Porelo's. The planner's own refusal of an offer it does not start is named NotStartedByPlanner, with the right or the reason in `detail`. */
@extension("x-porelo-request", true)
model TaskRefusal {
  ...Record<never>;

  /** Porelo's name for the refusal, 1 to 64 letters and digits. */
  @pattern("^[A-Za-z0-9]{1,64}$") name: string;

  /** The refusal's parameters, each key 1 to 64 characters; no control character anywhere. */
  @JsonSchema.maxProperties(16) parameters: Record<RefusalValue>;

  /** Porelo's words, with no control character but line breaks, and a longer text shortened in its middle. Empty where Porelo sent none; the planner puts no sentence of its own in their place. For NotStartedByPlanner alone the planner's words. */
  @maxLength(1000) detail: string;
}

@extension("x-porelo-request", true)
model TaskEnded {
  ...Record<never>;
  @format("date-time") @maxLength(128) at: string;
  finished: boolean;
  @maxLength(4000) why: string;

  /** The agent's unmapped answer, at most 65536 UTF-8 bytes. */
  answer: string;

  @minValue(0) @maxValue(2147483647) unpushed: int64;

  /** Where the task's work landed, copied unchanged from Porelo's task row; absent or empty while the work still waits at the gate. */
  landed?: Landing[];

  /** The outcome the task declared, copied unchanged from Porelo's end record; absent when it declared none. BLOCKED and FAILED leave the task's issues in their state under Needs you, whatever finished says, and why carries the task's reason; DONE and an absent outcome are judged by finished and unpushed, and the end of a task whose role reports findings by finished and its findings alone, since it delivers only its answer. */
  outcome?: TaskOutcome;

  /** Why the task's work will never land, one line in the planner's words, such as "Its task ended failed, so its work never lands."; present once the planner has settled it, absent while the work may still land. The planner keeps it in the run's record, so it is settled once and no longer read from Porelo's records, a restart included; the screen shows it on the offer's row in place of waiting for its landing. The planner alone sets it: a task event whose ended names it is refused. */
  @minLength(1) @maxLength(400) neverLands?: string;
}

@extension("x-porelo-request", true)
model ReadingRequest {
  ...Record<never>;
  story: StoryId;
  @minValue(0) @maxValue(2147483647) round: int64;
  choice: ReadingChoice;
  @maxLength(4000) comment: string;
  seen: Seen;

  /** The rework's mode, one of the Reworking rule's modes. mode, agent and model come together or not at all; without them a rework takes the rule's first mode and first model, and another choice refuses them as InvalidSettings. */
  @maxLength(128) mode?: string;

  /** The rework's agent, one of the Reworking rule's agents. */
  @maxLength(128) agent?: string;

  /** The rework's model, the Reworking rule's model for that agent. */
  @maxLength(128) `model`?: string;
}

@extension("x-porelo-request", true)
model ResaveRequest {
  save: SaveId;
}

/** The held saves of the run that `resaveWork` takes: each keeps a task's end the store refused before it wrote while the run is not halted; empty for none. */
model Resavable is SaveId[];

model StoryWorkReply {
  work: PlanWork | null;
  resavable: Resavable;
}

/** One issue's work at one revision. */
model IssueWorkReply {
  revision: Revision;
  work: IssueWork;
}

/** What the planner's runs know of one issue. An issue without work is at work in no run, asks nobody, has no reading rounds and no findings, and stands in no working state without a run: every flag false, attention NONE and no other member. */
model IssueWork {
  issue: IssueId;

  /** Absent when no reading record is known. */
  @minValue(0) @maxValue(2147483647) rounds?: int64;

  @minValue(1) @maxValue(2147483647) roundsMost?: int64;
  atWork: boolean;

  /** Whether the person must act on it: a run of this planner raised it, with the reason in attention. An issue a person works, or one with no run here, is never raised. */
  needsYou: boolean;

  readingStopped: boolean;

  /** Whether an issue an agent works stands in a working state while no run of this planner works it or a story holding it now, with a task offered or started, and no run raised it, such as work started elsewhere, set by a commit or moved by hand beside a run that ended; it is shown, not raised. */
  noRunHere: boolean;

  /** Why the person must act, the reason the run reported; NONE when needsYou is false. BLOCKING_FINDINGS says a reading found what blocks the issue in a run of no running plan, or where no rework may follow; in a running plan the rework follows by itself while readings are left. ROUND_LIMIT says the last reading granted found it. NOTHING_PUSHED says the task ended and Porelo's gate knows no push of it: its agent made no change, or handed none in; the issue stays in its state, and the task's answer says why. INVALID_FINDINGS says a reader's findings could not be read: its reading stops, readingStopped true, for Read again or Review anyway. FAILED and BLOCKED of a reader stop its reading the same way. PLACE_CHANGED says what was read where the issue's work waits, or another author's end, named another task or place than the one the run keeps: the kept place stands and nothing moved. REJECTED_WITHOUT_POINTS says the push where the issue's work waits was rejected with nothing open, so no rework can say what to change. REVIEW_ROUNDS_USED says points stand open there after as many reworks at that place as the issue's readings allowed. PLACE_UNREADABLE says what is open there could not be read, wholly or in part; nothing moved, and it is read again. START_REFUSED says Porelo refused to start the issue's offered task, which stays offered: the refusal stands under Needs you until a Start of it goes through. NO_CERTIFIED_KEY says the issue's offered task found no certified key in its plan's stock for one polling period (`planner.poll-interval`, three minutes unless set; the planner counts it from its first pass that finds none, so it begins again after a restart): the offer stays offered with no refusal and is asked for again, and the reason is recorded again at a later pass if a person's move cleared it while no key is drawn. It ends once a start draws a key, Porelo refuses the offer for another reason, which then stands, or the run stops. A task the person pressed draws from the stock of its own press, which Certify more for the plan does not fill, so it asks nobody. NOT_RELEASED says the same of an offered task that found keys left in its stock for one polling period, but none whose release names the task's repository, or the whole project for a task that reads every repository: it ends as NO_CERTIFIED_KEY does, and the two replace each other when the cause changes. The person's release of the repository is the way out; an ended plan asks for neither. RESULT_WAITS says Porelo holds the result of the issue's stage task but the planner cannot take it for want of access to the forge; the planner takes it when the task hands it in again after access is given, which clears the reason. A later hand-in refused or found missing replaces it with NEXT_STEP_UNAVAILABLE, and a stop, a halt or the person's move ends it too. An issue whose working state asks for the story's analysis or estimate says NONE while it waits for that analysis: the analysis itself asks the person, as `needsYou` of getProjectWork names it. PLACE_CLOSED says the pull request there was closed unmerged; MERGED_OTHER_HEAD says it merged, landed or was approved at another head than the one a reviewer reviewed there, or with none reviewed. Under a reviewer's rule, work merged or landed at the head reviewed, or approved there with nothing open and nothing held, moves the issue on to its rule's done state, Review; completing it is the person's, and rejecting it the person's or their assistant's. STOPPED_ON_REPORT says the plan's deputy reported the issue's task, which was stopped, or works on where the plan's stops of the hour are used up; only the person answers it. */
  @extension(
    "x-porelo-words",
    #[
      "NONE",
      "BLOCKING_FINDINGS",
      "ROUND_LIMIT",
      "UNPUSHED",
      "NOTHING_PUSHED",
      "FAILED",
      "BLOCKED",
      "STOPPED",
      "INVALID_FINDINGS",
      "SAVE_REFUSED",
      "NEXT_STEP_UNAVAILABLE",
      "PLACE_CHANGED",
      "REJECTED_WITHOUT_POINTS",
      "REVIEW_ROUNDS_USED",
      "PLACE_UNREADABLE",
      "START_REFUSED",
      "STOP_HELD",
      "NO_CERTIFIED_KEY",
      "NOT_RELEASED",
      "RESULT_WAITS",
      "PLACE_CLOSED",
      "MERGED_OTHER_HEAD",
      "STOPPED_ON_REPORT"
    ]
  )
  attention: string;

  @maxItems(100) findings?: Finding[];

  /** The last answer a plan's deputy gave for the issue, kept until the next answer or until the issue asks anew; absent where no deputy answered. */
  answered?: IssueAnswered;

  /** The report of the plan's deputy the issue's task was stopped or named by, while the issue asks the person for it; absent otherwise. */
  reported?: IssueReported;
}

/** A deputy's answer to an issue that asked. */
model IssueAnswered {
  answer: DeputyAnswerWord;

  /** The plan whose deputy answered. */
  @pattern("^[a-z0-9-]{1,64}$") plan: string;

  @format("date-time") at: string;

  /** The deputy's own words for why. */
  @maxLength(400) reason: string;

  /** The reason the issue had asked for, one of the values of `attention`. */
  askedFor: string;
}

/** A deputy's report of the task that works an issue. */
model IssueReported {
  finding: ReportFindingWord;

  /** The plan whose deputy reported. */
  @pattern("^[a-z0-9-]{1,64}$") plan: string;

  /** What the plan's watch had counted, in the unit WatchFinding gives; absent for RULE_BROKEN. */
  @minValue(0) measured?: int64;

  /** The bound it passed or reached, in the same unit; absent for RULE_BROKEN. */
  @minValue(1) bound?: int64;

  /** The work rule's name, for RULE_BROKEN alone. */
  @minLength(1) @maxLength(128) rule?: string;

  /** The deputy's own words for why. */
  @maxLength(400) reason: string;

  outcome: ReportOutcome;
}

/** One story's recorded run; an issue of no story a released plan works has its run under its own id. */
model StoryWork {
  story: StoryId;
  work: PlanWork;
  resavable: Resavable;
}

/** What the runs of a project are or changed, as the event `work` of the stream carries it, read with the board at `revision` or, for a change of a run or the rules alone, with the board told last. Frame 0 is whole: it replaces all work held, a story or issue it leaves out has none, and an absent `plan` means that none runs. The first on each connection is frame 0, and so is one that no change can express: one with `unavailable`, the first after it, and one whose running plan went away. Each other frame follows the one before by one and tells what changed: `stories` and `issues` replace the work of each id they name, the removed lists name those that have none any more, and an absent member left the work held as it was; a frame with none of them moves only `revision`. `rules` is told in each frame 0 and when it changed, also with `unavailable`. A frame that does not follow the one held is not applied: reconnect instead. A frame with `unavailable` tells that the work record cannot be read: all work and the running plan are unknown, never none, until the next frame 0 without it. */
model WorkFrame {
  @minValue(0) frame: int64;

  /** The revision of the board the work was read with. */
  revision: Revision;

  /** The work record's generation the work was read at; absent with `unavailable`. A generation that moved while nothing here changed sends no frame. */
  @minValue(0) generation?: int64;

  /** Why the work record cannot be read; absent while it can. */
  unavailable?: string;

  /** Each story whose recorded run is new or changed, by story; in frame 0 each with one. */
  stories?: StoryWork[];

  /** The stories that have no recorded run any more. */
  removedStories?: StoryId[];

  /** Each issue whose work is new or changed, by issue; in frame 0 each with any. */
  issues?: IssueWork[];

  /** The issues that have no work any more. */
  removedIssues?: IssueId[];

  /** The id of the project's newest running plan, in frame 0 and when another one runs. */
  @pattern("^[a-z0-9-]{1,64}$") plan?: string;

  /** This computer's installation, in frame 0 and when it changed. */
  installation?: Installation;

  /** A digest of the work rules as read, in frame 0 and when it changed; `getWorkRules` is read anew only when it differs from the one held. Absent in frame 0 when the rules could not be read. */
  @pattern("^[0-9a-f]{64}$") rules?: string;
}

model ProjectWorkReply {
  /** Each run with a task at work, an issue asking the person, an issue that waits for its story's analysis or an unattended offer waiting for a key, by story. */
  runs: ProjectWorkRun[];

  /** Each open item that asks the person, an issue or an analysis: the issues by story and issue, then the analyses, the oldest first, one item for each, also over several stories. An issue that waits for its story's analysis is no item. An issue of a running plan's run that waits for a key, as no released task is left or its repository is not released, is no item here: its plan's stock in `planStocks` says `needsYou` for all of them, one item for the plan. */
  needsYou: ProjectWorkNeed[];

  /** Each reason why the project's plan starts nothing now, or keeps some of its starts back as PlanHeldReason says, the board's held line; absent or empty where none stands. */
  planHeld?: PlanHeldReason[];

  /** When the plan's placements were read; where VAULT_LOCKED stands they rest on this earlier read. */
  @format("date-time") placedAt?: string;

  /** Each story with a recorded run, by story; one left out has none. Absent while the planner holds no board to read them against, which is not known yet. */
  stories?: StoryWork[];

  /** Each issue with work, by issue; one left out has none, as `IssueWork` says. Absent while the planner holds no board to read them against, which is not known yet. */
  issues?: IssueWork[];

  /** The id of the project's newest running plan, as getProjectPlans lists it; absent while no plan runs. */
  @pattern("^[a-z0-9-]{1,64}$") plan?: string;

  /** The one stock of certified keys of each running plan that has a recorded run, by the plan's id; absent where no such plan runs. */
  planStocks?: PlanStock[];

  /** Each running plan that starts nothing more, or nothing more of a model, as a usage bound of its own is reached: one item a plan that asks the person, beside `needsYou`, by the plan's id. Its tasks at work go on, and so do the project's other plans. It leaves once the person raises the bound with setPlanInputs or ends the plan, or once a sum that was not known is known and below the bound. Absent where no plan reached one. */
  plansOverBound?: PlanOverBound[];

  /** This computer's installation, which decides whether the planner makes plans; a window that reads none takes plans as available. */
  installation?: Installation;
}

/** A running plan that reached a usage bound of its own, with what its tasks used. */
model PlanOverBound {
  /** The plan's id, as getPlans names it. */
  @pattern("^[a-z0-9-]{1,64}$") plan: string;

  /** The plan's total alone once it is reached, as it keeps every start, else each model's bound reached. */
  @minItems(1) reached: PlanBoundReached[];
}

/** One usage bound of a plan that is reached, and the tokens used against it. */
model PlanBoundReached {
  /** The model the bound is for; absent for the plan's total. */
  `model`?: string;

  /** The bound in tokens, cache reads included. */
  @minValue(1) bound: int64;

  /** The tokens the plan's tasks used, as Porelo's task records gave them at the planner's last look at what to start; absent where they do not give every token, which counts as reached. */
  @minValue(0) used?: int64;
}

/** The stock of certified keys of a running plan, whose purpose is `planner/<plan>`: the tasks of every story and every issue of no story of the plan draw from it, and so do the plan's deputy and its assistant, and it ends with the plan. Without a key left for the deputy or the assistant the plan goes on without it. Issues a split makes take only keys the stock has left. */
model PlanStock {
  /** The plan's id, as getPlans names it. */
  @pattern("^[a-z0-9-]{1,64}$") plan: string;

  /** Whether an issue of the plan's runs waits for a key, as no released task is left or its repository is not released: one item that asks the person for the whole plan, in place of an item for each such issue. */
  needsYou: boolean;

  /** How many certified keys the stock is to hold, the sum of `keysWanted` of the plan's runs and what the plan's deputy, also while it is switched off, and its assistant may still draw until the plan ends; the first task of an issue that waits for a blocker counts from the release on. */
  @minValue(0) @maxValue(2147483647) keysWanted: int64;

  /** The certified keys left in the stock; absent where Porelo did not say, which is never none. */
  @minValue(0) @maxValue(2147483647) keysLeft?: int64;

  /** What the stock's release has to name, over all the plan's runs together, in the order of the names: each repository of an offer that waits or of an open issue an agent works in the plan's stories and its issues of no story, those held back included, once; `wanted` adds up to `keysWanted`, a task that reads every repository and names none counted in the project's own. Absent while that is not known yet, as without a board or where a task's repository cannot be told: absent is not known, an empty list none. */
  releaseRepositories?: ReleaseRepository[];

  /** Whether a task that waits for a key of the stock reads every repository of the project; present with `releaseRepositories`. */
  wholeProject?: boolean;
}

/** One repository a stock's release has to name, so that its tasks may start there: a repository of an offer that waits for a key, or of an open issue an agent works, those held back included, which stands here before its first task is offered. A key without a release fits every repository. */
model ReleaseRepository {
  ...Record<never>;
  repository: Name;

  /** The tasks that wait for a key there, counted as `keysWanted` counts them, so one task that works an issue with its blockers counts once; 0 for a repository whose tasks are not offered yet. */
  @minValue(0) @maxValue(2147483647) wanted: int64;

  /** The certified keys left in the stock that fit the repository, those without a release among them; absent where Porelo did not say, as `keysLeft` is, and before a stock exists. */
  @minValue(0) @maxValue(2147483647) left?: int64;
}

model ProjectWorkRun {
  story: StoryId;

  /** The planner's id of the ordered run, as `getStoryWork` answers it; the stock of the run's certified keys has the purpose `planner/<run>`, unless the run names a `plan`. */
  run: string;

  /** The id of the running plan whose stock the run draws its keys from, one of `planStocks`; absent for a run with a stock of its own, as a start from the board makes, and once the plan ended. */
  @pattern("^[a-z0-9-]{1,64}$") plan?: string;

  /** When the run started. */
  since: string;

  tasks: ProjectWorkTask[];

  /** How many of the run's offers the planner starts from its stock, without a press, are not started yet, so how many certified keys the stock is to hold: unattended offers by a role that starts no one, not refused by Porelo; in a run that names a `plan`, also one for each issue it holds back until a blocker or a wait is done; 0 for a stopped or halted run. */
  @minValue(0) @maxValue(2147483647) keysWanted: int64;

  /** The certified keys left in the run's stock; absent where Porelo did not say, which is never none, for a stopped or halted run, whose stock is ended, and for a run that names a `plan`, whose keys `planStocks` counts. */
  @minValue(0) @maxValue(2147483647) keysLeft?: int64;

  /** What the release of the run's stock has to name, in the order of the names: each repository of an offer that waits or of an open issue an agent works in the run's story, those held back included, once, so an issue added to the story in a new repository stands here before any task of it is offered; `wanted` adds up to `keysWanted`, a task that reads every repository and names none counted in the project's own. Absent for a run that names a `plan`, whose stock `planStocks` holds, and while it is not known yet, as without a board or where a task's repository cannot be told. */
  releaseRepositories?: ReleaseRepository[];

  /** Whether a task that waits for a key of the run's stock reads every repository of the project; present with `releaseRepositories`. */
  wholeProject?: boolean;

  /** The one issue the run's work is for: the one its Start named, where it named exactly one and the run holds back no other issue; absent for the work of a story. */
  issue?: IssueId;

  /** The latest end of a release the planner saw in the run's stock, whenever a pass read the stock, also while the run's plan is held or its work waits; kept with the run so it holds after a restart: a run that waits for a key with an end here had a release whose keys were used or expired; for one without, the planner saw none, which may still have expired unseen. Absent while the planner saw no release for the run. */
  @format("date-time") lastReleaseEnd?: string;

  /** Each group of the run the plan holds back now, with its reason; absent or empty where none waits. */
  held?: HeldGroup[];
}

// Spread, never a schema of its own.
alias TaskRuntimeFacts = {
  /** Whether the task runs or ran with less protection than Porelo's own, as Porelo's record of it says. The planner keeps no rule of its own. Absent, it reads as true. */
  weaker?: boolean;

  /** The runtime the task's container runs or ran under, in the word of Porelo's record, one not known here too. Absent, it is not known. */
  runtime?: string;

  /** The protections the task does not have, in the words of Porelo's record, those not known here too. Empty, it lacks none; absent, nothing is known, which is never read as lacking none. */
  lacks?: string[];
};

model ProjectWorkTask {
  /** The key the task's offer was started by, which Porelo records as the caller's key. */
  key: string;

  task: TaskLabel;
  issues: IssueId[];

  /** The name of the role the task was started with. */
  role: string;

  /** The working state the task works its issues in. */
  state: string;

  /** When the task started. */
  since: string;

  /** False for a task that ended and is named because an item of `needsYou` names one of its issues. */
  atWork: boolean;

  /** When the task's end was reported. Absent while it works, since the record keeps no time for a report before the end. */
  lastReport?: string;

  /** Where the task works, as PlanWorkTask gives it; absent for a new task's own gate push. */
  place?: RunPlace;

  /** How many held items that wait for the owner account Porelo's newest record of the task gives, as PlanWorkTask's `held` does; absent when it is unknown, never 0. */
  @minValue(0) @maxValue(2147483647) threads?: int64;

  ...TaskRuntimeFacts;
}

/** One item that asks the person: an issue, with `issue`, `story` and `reason`, or an analysis, with `analysis` alone. Exactly one of the two stands, and `since` always. */
model ProjectWorkNeed {
  /** The issue that asks; absent for an analysis. */
  issue?: IssueId;

  /** The issue's story, present exactly with `issue`. */
  story?: StoryId;

  /** The reason the board gives the issue, the values of an issue's `attention`; present exactly with `issue`. */
  @extension(
    "x-porelo-words",
    #[
      "BLOCKING_FINDINGS",
      "ROUND_LIMIT",
      "UNPUSHED",
      "NOTHING_PUSHED",
      "FAILED",
      "BLOCKED",
      "STOPPED",
      "INVALID_FINDINGS",
      "SAVE_REFUSED",
      "NEXT_STEP_UNAVAILABLE",
      "PLACE_CHANGED",
      "REJECTED_WITHOUT_POINTS",
      "REVIEW_ROUNDS_USED",
      "PLACE_UNREADABLE",
      "START_REFUSED",
      "STOP_HELD",
      "NO_CERTIFIED_KEY",
      "NOT_RELEASED",
      "RESULT_WAITS",
      "PLACE_CLOSED",
      "MERGED_OTHER_HEAD",
      "STOPPED_ON_REPORT"
    ]
  )
  reason?: string;

  /** The analysis that asks; absent for an issue. */
  analysis?: AnalysisNeed;

  /** For an issue when the last task that worked it ended, else when its run started; for an analysis when it came to the standing it asks with. */
  since: string;
}

/** An analysis that asks the person, whether a Start, the person or a plan's draft made it. */
model AnalysisNeed {
  analysis: AnalysisId;
  stories: StoryId[];

  /** What is wanted: NOT_STARTED, READY, STOPPED or QUESTION. Never RUNNING, which asks nobody. */
  standing: AnalysisStanding;
}

/** The result format porelo-stage-result-1, as a readiness check's task wrote it to readiness.json, of at most 1048576 bytes, as Porelo's Result hands it: one entry per issue the order named. A story's analysis and estimate are analyses of the analysis module and hand back no such file. READINESS needs ready and takes nothing else for a ready issue, and lacks and why for an issue not ready. No text holds a control or direction character; lengths are in code points. Unknown members are refused, so a later format changes format. */
model StageResultFile {
  ...Record<never>;
  format: "porelo-stage-result-1";
  kind: StageResultKind;
  @minItems(1) issues: StageResultIssue[];
}

/** One issue's entry of a readiness check; ready is required. */
model StageResultIssue {
  ...Record<never>;
  id: IssueId;

  /** Whether the issue names a plan, a size and its blockers, or that it has none. */
  ready?: boolean;

  /** What an issue not ready lacks. */
  @JsonSchema.uniqueItems
  @minItems(1)
  @maxItems(3)
  lacks?: StageResultLack[];

  /** One line why the issue is not ready, kept beside it. */
  @minLength(1) @maxLength(200) why?: string;
}

model TaskEventReply {
  revision: Revision;
  work: PlanWork;
  tasks: PlanningStartTask[];
}

model ReadingReply {
  issue: Issue;
  work: PlanWork;
  revision: Revision;
  tasks: PlanningStartTask[];
}

model PlanWork {
  run: RunId;
  tasks: PlanWorkTask[];
  coordinator: string | null;
  since: string;
  atWork: boolean;
  repositories: PlanRepositoryWork[];
  comment: string;
  readingRounds: int64;
  issueReadingRounds: IssueReadingRounds[];
  issues: PlanWorkIssue[];

  /** The run's offers made without a request of the window's, which wait for their Start: an author sent back to answer the points open at the gate push its work waits at, with the role that built the work and that push as its place, started under that push's name; an author sent back to answer the points open at its task's own pull request, once Porelo forwarded the gate push there, with the same role and place ownPullRequest, started under the same task's name; or an author of an issue that was built before, started again in the task of that build, with the place ownPullRequest, while its pull request is open, as a new task with no place that goes on in that pull request where the task is gone or somebody else's commit stands on its branch, and as a new task with no place from the default branch once it is merged, which is asked right before the Start; or, where the reading rule names a role that reads another task's work, a task of that role at a new head at the place the work waits at, with that place, started under a task name of its own, never the name of the task whose work it reads; or the building work of an issue the run's Start held back by a blocker or a wait not done, once each of them stands in review or closed, with the building rule's role, no place and no result, for that one issue, which the run's repositories then list, started under a task name of its own, and served only while nothing holds the issue back on the board as it stands. The planner starts each once through Porelo's Start, so the window only shows them; empty when none waits, and for a stopped or halted run. */
  @maxItems(64) starts: PlanningStartTask[];

  /** Each group of the run's work with its lane, and the reason of one the plan holds back; absent where the plan names no groups. */
  groups?: PlanWorkGroup[];
}

model PlanWorkTask {
  task: string;
  containerId: string;

  /** The machine's name as the person sees it, kept and answered back verbatim, never used as a path, a file name or a URL. Null until a report names it. Length is measured in Unicode code points, not UTF-16 code units. */
  @minLength(1)
  @maxLength(128)
  @pattern("^[^\\u0000-\\u001F\\u007F-\\u009F\\u2028\\u2029]+(?![\\s\\S])")
  machine: string | null;

  repository: Name;
  issues: IssueId[];
  state: string;
  done: string;
  mode: string;
  agent: string;
  `model`: string;

  /** The effort the task's order said it starts with, as the person's order sent it back; null when nobody said, as for a task that started by itself, never the offered effort. */
  effort: string | null;

  /** The role the task was started with, as the project's work rules defined it then. */
  role: TaskRole;

  /** The Porelo task names whose forwarded work the task was started to read besides; empty for none. */
  readLanded: TaskLabel[];

  since: string;
  atWork: boolean;
  ended: TaskEnded | null;

  /** Where the run works, as the offer the task was bound to handed it to Start. Absent for a new task's own gate push, which Start takes as the default. A pull request is an address from outside, to be shown as plain text and never opened by itself. */
  place?: RunPlace;

  /** How many held items that wait for the owner account Porelo's newest record of this task gives, as that record was read since the planner started. Absent when it is unknown: no record of the task was read, or Porelo's record gives no count because the task's hold journal cannot be read or the record predates the count. Absent is shown as unknown, never as 0; the number is shown as served and nothing is judged from it. */
  @minValue(0) @maxValue(2147483647) held?: int64;

  ...TaskRuntimeFacts;
}

model PlanWorkIssue {
  issue: IssueId;

  /** Why the issue needs attention, NONE if it does not; MANUAL says a person now works it by hand, so no further task of the run takes it, no role is bound to it and it needs nobody's attention; it is shown as the person's. BLOCKING_FINDINGS and ROUND_LIMIT both stop a reading with blocking findings, readingStopped true: below the readings granted and at them. In a run of a running plan a reading below them leads to its rework by itself and asks nobody, so BLOCKING_FINDINGS stands there only where no rework may follow, such as at an issue a person works by hand; a rework that cannot be offered leaves the reading stopped with NEXT_STEP_UNAVAILABLE. INVALID_FINDINGS stops a reading whose findings could not be read, readingStopped true, with a round counted, roundsMost raised by one without using up the limit, and no findings kept: the person has the same build read again or takes it to Review; an issue moved meanwhile gets NEXT_STEP_UNAVAILABLE without a stop, as at any end. FAILED says the task did not finish or declared its work failed, BLOCKED that it declared its work blocked; the issue stays in its state and the task's why says what went wrong. NOTHING_PUSHED says the task ended and Porelo's gate knows no push of it: its agent made no change, or handed none in; the issue stays in its state, and the task's answer says why. A reader's FAILED or BLOCKED stops its reading as INVALID_FINDINGS does, readingStopped true, with a round counted, roundsMost raised by one without using up the limit, and no findings kept. PLACE_CHANGED says what was read where the issue's work waits, or another author's end, named another task or place than the run keeps, or that Porelo refused to start the issue's rework at its kept place as NotTheTasksPush; the kept place stands and nothing moved. It also says that a rework waits, its offer still offered, as another task holds the branch of the open pull request of the issue's last build, or its task cannot go on there and the pull request's address is not known: no new task starts beside an open pull request, and the start is tried again. PLACE_UNREADABLE says the same of a rework while that pull request or its forge cannot be read. START_REFUSED says Porelo refused to start the issue's offered task, with `startRefusal` naming why; the offer stays offered, and each issue the planner moved to its working state for that Start goes back to the state it came from, in a write checked against the versions read just before, tried again while the tracker is busy; where one of them was moved since, nothing goes back and they ask with NEXT_STEP_UNAVAILABLE. The same give-back follows a stop, a halt, a new order, a story gone and a wait for a key run out of an offer whose task never started. STOP_HELD says Porelo would not stop the issue's started task because it holds work that never reached the gate: the task and the issue's lane stay, and `startRefusal` carries Porelo's words as its `detail` under the name HoldsWork. NO_CERTIFIED_KEY says the issue's offered task found no certified key in its plan's stock for one polling period (`planner.poll-interval`, three minutes unless set; counted from the planner's first pass that finds none, so it begins again after a restart): the offer stays offered with no refusal, and it starts once a start draws a key, which clears the reason; the run's stop replaces it, and so does START_REFUSED where Porelo refuses the offer for another reason. The person's Certify more for the plan is the way out, and a task the person pressed, which draws from the stock of its own press, asks nobody. NOT_RELEASED says the same of an offered task that found keys left in its stock for one polling period, but none whose release names the task's repository, or the whole project for a task that reads every repository: it ends as NO_CERTIFIED_KEY does, and the two replace each other when the cause changes. The person's release of the repository is the way out; an ended plan asks for neither. RESULT_WAITS says Porelo holds the result of the issue's stage task but the planner cannot take it for want of access to the forge; the planner takes it when the task hands it in again after access is given. A later hand-in refused or found missing replaces it with NEXT_STEP_UNAVAILABLE; a stop, a halt or the person's move ends it too. An issue that waits for its story's analysis or estimate says NONE, since the analysis itself asks the person; acceptAnalysis moves the issue on. REJECTED_WITHOUT_POINTS, REVIEW_ROUNDS_USED, PLACE_UNREADABLE, PLACE_CLOSED and MERGED_OTHER_HEAD stop an issue whose work waits at a place: rejected with nothing open, its reworks there used up, what is open there unreadable, closed unmerged, or merged, landed or approved at another head than the one reviewed; nothing moved. Points or findings open there, with nothing held and no task of the issue offered or at work, send the issue back to its rework instead, its author offered again in starts; a reviewer offered there and not started yet holds the rework back, and an end read there voids that reviewer. A move of the issue by hand clears its reason and its stop. STOPPED_ON_REPORT says the plan's deputy reported the issue's task, which was stopped, or works on where the plan's stops of the hour are used up; only the person answers it. */
  @extension(
    "x-porelo-words",
    #[
      "NONE",
      "BLOCKING_FINDINGS",
      "ROUND_LIMIT",
      "UNPUSHED",
      "NOTHING_PUSHED",
      "FAILED",
      "BLOCKED",
      "STOPPED",
      "INVALID_FINDINGS",
      "SAVE_REFUSED",
      "NEXT_STEP_UNAVAILABLE",
      "PLACE_CHANGED",
      "REJECTED_WITHOUT_POINTS",
      "REVIEW_ROUNDS_USED",
      "PLACE_UNREADABLE",
      "START_REFUSED",
      "STOP_HELD",
      "NO_CERTIFIED_KEY",
      "NOT_RELEASED",
      "RESULT_WAITS",
      "PLACE_CLOSED",
      "MERGED_OTHER_HEAD",
      "STOPPED_ON_REPORT",
      "MANUAL"
    ]
  )
  reason: string;

  @minValue(0) @maxValue(2147483647) rounds: int64;
  @minValue(1) @maxValue(2147483647) roundsMost: int64;
  atWork: boolean;
  needsYou: boolean;
  readingStopped: boolean;
  findings: Finding[];

  /** What Porelo refused the Start of the issue's offered task with, present while that refusal stands, the reason being START_REFUSED, or PLACE_CHANGED for a rework refused as NotTheTasksPush; with STOP_HELD it is the stop Porelo refused, named HoldsWork, with no parameters; with NEXT_STEP_UNAVAILABLE it is, named NotStartedByPlanner, why the planner did not make the issue's last start, as its story, an issue or a blocker changed since it was pressed or an earlier try of it failed and used its key, and absent where that reason has another cause. Its parameter `pullRequest` says that the start was not made for what became of the pull request of the issue's last build: CLOSED for one closed unmerged, UNKNOWN where nobody can tell, OTHER_CHOICE where the rework asks for a mode, agent, model or effort the task of that build cannot change to. The person's next Start of the issue passes over it and begins as a new task from the default branch. A StartRuleBroken names its `rule` and `detail` in the refusal's parameters as Porelo gave them, and a RightsChanged names nothing. */
  startRefusal?: TaskRefusal;
}

model Finding {
  @minValue(1) @maxValue(100) number: int64;
  @extension("x-porelo-words", #["BLOCKING", "NOTE"]) severity: string;

  /** A display-only relative label, without a leading slash or backslash or any parent segment. */
  @maxLength(512) file?: string;

  @minValue(1) @maxValue(2147483647) line?: int64;
  @maxLength(4000) text: string;
}

/** What every refusal has; the last part of its type is the refusal's name. A refusal of the board is a TrackerProblem, one of the plans and runs a PlanProblem. */
@error
model Problem {
  @pattern("^urn:porelo-planner:[A-Z][A-Za-z]+$") type: string;
  title: string;
  status: int64;

  /** The planner's words for the refusal, never a credential or a local path. */
  detail: string;
}

/** A refusal of the board: what it names is an item, a save, a text or the tracker. */
@error
model TrackerProblem {
  @pattern("^urn:porelo-planner:[A-Z][A-Za-z]+$") type: string;
  title: string;
  status: int64;

  /** The planner's words for the refusal, never a credential or a local path. */
  detail: string;

  parameters: TrackerProblemParameters;
}

/** Typed subjects and checked words describing the refusal; only the members the refusal names are present, never one written as null. */
model TrackerProblemParameters {
  project?: string;
  story?: string;
  issue?: string;
  repository?: string;

  /** The branch of the source a SaveFromElsewhere refusal names, when it named one. */
  branch?: string;

  /** The held save a resend or a drop is refused for. */
  save?: SaveId;

  /** A forge's https origin, for NoForgeAccess. */
  address?: string;

  /** The right a forge names as missing, for NoForgeAccess, when it names one. */
  right?: string;

  /** The directory an ItemsDirectoryRefused refusal names, absolute: the person's own choice, named to them over the person's socket, unlike a path in a refusal's reason. */
  directory?: ItemsDirectory;

  item?: string;

  /** The attachment a NoSuchAttachment or AttachmentInText refusal names, as the call named it. */
  attachment?: string;

  /** The media type an AttachmentTooLarge or AttachmentTypeRefused refusal is about; absent when it could not be told. */
  contentType?: string;

  /** The media types attachFile takes on this board, for AttachmentTypeRefused. */
  allowed?: string[];

  /** The largest file taken, in bytes, for AttachmentTooLarge. */
  @minValue(0) limit?: int64;

  /** The address of a file the tracker took before attachFile was refused: the file stands there and no text links it. Absent when none was uploaded. */
  @format("uri") uploaded?: string;

  /** The number of the line a TextDated refusal names in the text sent, counted from 1. */
  @minValue(1) line?: int64;

  /** The line a TextDated refusal names, as sent. */
  text?: string;

  /** Each line a TextNeedsConfirm refusal names as naming who asked for it, as `<part> line <n>: <line>`. */
  warnings?: string[];

  /** The targets an ItemChanged refusal names, each once. */
  changed?: string[];

  /** Each target an ItemChanged refusal names, as the store holds it now or gone. */
  items?: ChangedItem[];

  /** The targets a BasisIncomplete refusal names, for which `seen` holds no version. */
  missing?: string[];

  /** The member of a new issue's or an edit's body a refusal is about, or empty. */
  field?: string;

  /** A move's state it left, or for BoardLoading the place the board is read from, such as GitHub. */
  from?: string;

  to?: string;

  /** The entries a BoardLoading read has read so far. */
  @minValue(0) read?: int64;

  /** The entries the last read held, for BoardLoading, when one was read before. */
  @minValue(0) total?: int64;

  /** When a BoardLoading read began. */
  @format("date-time") since?: string;

  /** The seconds a VaultLocked refusal asks the caller to wait before asking again, the same as its Retry-After header, so a caller reading either is told the same. */
  @minValue(1) retryAfter?: int64;

  /** For SavesUnavailable, whether nothing of the call was written to the tracker nor will be, so it may be sent again with the same `requestKey`; false when it may stand or still be written. */
  nothingSaved?: boolean;

  /** For Busy, the time in UTC after which the planner sends itself a save the tracker turned away for its rate limit; present only for such a save. */
  @format("date-time") until?: string;

  reason?: string;

  /** Comma-joined, each issue with its state. */
  issues?: string;

  /** Comma-joined repositories. */
  pushed?: string;

  failed?: string;
  detail?: string;

  /** An idea's or a stage result's faults, each starting with the field it names, in fixed words. */
  @maxItems(100) faults?: FaultText[];

  /** The text part a refused text write is about, by its heading as the text writes it (What must be true, Plan), or `title`; empty when the write names no one part. For TextDated also a section's own heading, `paragraph` for a loose paragraph, `words` for the first words to an assistant, or `answer` for the person's words to an analysis's question. For an InvalidName refusal of a page's continuation that belongs to another selection, `next`, beside the project. */
  part?: string;

  /** What is wrong in the part a refused text write names. */
  @extension(
    "x-porelo-words",
    #[
      "HEADING",
      "LEAD",
      "BLANK_LINE",
      "CODE_BLOCK",
      "HTML_COMMENT",
      "OPEN_BLOCK",
      "LENGTH",
      "SECTIONS"
    ]
  )
  fault?: string;

  /** The line of the part that holds the fault, at most its first 200 characters, each control or text-turning character in it shown as U+FFFD; empty for LENGTH and SECTIONS. For a QuerySyntax refusal, the offending token. */
  found?: string;

  /** The key of a new issue of a board change a KeyRefused or NoSuchKey refusal names. */
  key?: string;

  /** Where in the text a QuerySyntax or WrongType refusal stands, counted from 1 in characters. */
  position?: int64;

  /** What a QuerySyntax refusal expected, or the type a WrongType refusal names, as words. */
  expected?: string[];

  /** The view an UnknownView, UnknownColumn, WrongType or ViewUnavailable refusal names, at most 200 characters. */
  view?: string;

  views?: string[];

  /** The column an UnknownColumn or WrongType refusal names, at most 200 characters. */
  column?: string;

  columns?: string[];

  /** How many characters a QueryTooLong text has. */
  characters?: int64;

  /** How many characters a text may have. */
  most?: int64;

  /** The operation an OperationNotGranted refusal names, as this description names it. */
  operation?: string;
}

/** An analysis's id, drawn by the planner when the analysis is made: at most 39 lower-case letters, digits and hyphens, so that its chat `analysis-<id>` is a conversation name Porelo takes. */
@pattern("^[a-z0-9][a-z0-9-]{0,38}$")
scalar AnalysisId extends string;

/** How an analysis stands for the person, worked out by the planner alone, so that every page says the same. The first that holds: RUNNING while its agents are being started or it is being accepted; NOT_STARTED where it is made and no start of it is under way; READY where nothing holds its acceptance (`waiting` is empty), also after a bound stopped it; STOPPED once a bound stopped it, or once the task of one of its agents ended without a finished result, also while other agents still work: `waiting` names that agent, `state` stays RUNNING, `stoppedBy` stays absent, and extendAnalysis answers NOT_STOPPED, so analyzeAgain is the way on; QUESTION where a question to the person is open, or where no agent works any more and a blocking finding waits for the person; RUNNING otherwise. Points the person has not decided change nothing of it. */
@extension(
  "x-porelo-words",
  #["RUNNING", "QUESTION", "READY", "STOPPED", "NOT_STARTED"]
)
scalar AnalysisStanding extends string;

/** The stories to analyze, at the versions the person saw. */
@extension("x-porelo-request", true)
model AnalysisRequest {
  ...Record<never>;

  @JsonSchema.uniqueItems
  @minItems(1)
  @maxItems(50)
  stories: StoryId[];

  /** The version of each story and issue the person saw, by its id; a story or issue named here whose version changed since is refused as AnalysisChanged. */
  @JsonSchema.maxProperties(3000) seen: Record<Version>;
}

/** The values the person's key stock for the analysis, `planner/analysis/<id>`, is released with: the planner fills every one, so the person only confirms them. */
model AnalysisRelease {
  ...Record<never>;

  /** The stock's purpose, `planner/analysis/<id>`. */
  @pattern("^planner/analysis/[a-z0-9][a-z0-9-]{0,38}$") stock: string;

  /** The unused keys the stock is to hold before the agents start, those it holds already included: one for each agent the start, Extend or Analyze again starts. Keys already used are not in it; it is the `count` KeyStock takes. */
  @minValue(1) @maxValue(2147483647) tasksWanted: int64;

  /** The repositories the lanes work, each with the unused keys wanted there, one for each agent that works it, never counting tasks started before. */
  releaseRepositories: ReleaseRepository[];

  /** True where a whole-set reviewer, or a lane of more than one repository, reads all repositories of the project. */
  wholeProject: boolean;

  /** The end the analysis gets, which the release's keys are kept within: before its start, the time asked plus the hours its Start chose, else the work rules' analysis hours (one hour without rules); for an Extend, the new end it asks for; once started, the end it runs until. Where it follows the clock, the stream does not send the analysis again for it alone, so read the analysis anew right before the release. */
  @format("date-time") until: string;
}

/** One agent of an analysis. */
model AnalysisAgent {
  ...Record<never>;
  @minLength(1) @maxLength(64) name: string;

  /** LANE, the agent of the repositories one owner works; REVIEWER, a whole-set reviewer. */
  @extension("x-porelo-words", #["LANE", "REVIEWER"]) kind: string;

  repositories: Name[];

  /** Whether its task reads all repositories of the project, read only. */
  wholeProject: boolean;

  role: string;
  `model`: string;

  /** Absent before its start. Then `weaker`, `runtime` and `lacks` are absent too and say nothing: an absent `weaker` reads as true only where the task is there. */
  task?: AnalysisTask;

  /** WAITING before its start; RUNNING while it works or answers another agent, also with a result to the current revision that is not finished; ASKING while it waits for the person; RESULT_GIVEN with a finished result to the current revision, one that analyzes every issue it was to and leaves no question open; REVISING with its newest result to an older revision; ENDED once its task was stopped by a bound, by the acceptance or by the end of the analysis, and before that once its task ended without a finished result to the current revision. An agent whose task ends by itself after its finished result stays RESULT_GIVEN. */
  @extension(
    "x-porelo-words",
    #["WAITING", "RUNNING", "ASKING", "RESULT_GIVEN", "REVISING", "ENDED"]
  )
  live: string;

  /** How many results of it were read. */
  @minValue(0) results: int64;

  /** The revision its newest result is to, 0 before its first. */
  @minValue(0) resultRevision: int64;

  /** The faults of its newest result where that was refused, which its task was told; else empty. */
  @maxItems(20) refused: string[];

  /** What Porelo's latest take of its result file found where it found no usable file; absent else. */
  @extension("x-porelo-words", #["missing", "too-large", "unreadable"])
  found?: string;

  ...TaskRuntimeFacts;
}

/** An agent's Porelo task, absent before its start: its machine, its project on Porelo and its name, which together open its terminal. */
model AnalysisTask {
  ...Record<never>;
  @minLength(1) @maxLength(128) machine: string;
  @minLength(1) @maxLength(128) project: string;
  @minLength(1) @maxLength(128) name: string;
}

/** An analysis made, before its agents start. */
model AnalysisMade {
  ...Record<never>;
  analysis: AnalysisId;

  /** The analysis's chat, `analysis-<id>`, which its agents' tasks start in. */
  chat: string;

  agents: AnalysisAgent[];
  release: AnalysisRelease;
}

/** The agents started, each with its task. */
model AnalysisStarted {
  ...Record<never>;
  analysis: AnalysisId;
  agents: AnalysisAgent[];
}

/** An analysis as it stands. */
model Analysis {
  ...Record<never>;
  analysis: AnalysisId;
  stories: StoryId[];
  chat: string;

  /** The analysis's revision, 1 at its start and one more for each change the person accepted. */
  @minValue(1) revision: int64;

  /** MADE before its agents start, RUNNING while they run, STOPPED once a bound stopped them, ACCEPTED once the person accepted it, and ENDED once the person ended it (endAnalysis), or a change of its draft's stories, or the stop or the undone Start of the run that made it, its agents stopped; an ended analysis takes no more answers. */
  @extension(
    "x-porelo-words",
    #["MADE", "RUNNING", "STOPPED", "ACCEPTED", "ENDED"]
  )
  state: string;

  /** Which bound stopped the agents, while the state is STOPPED; absent else. USAGE is a usage read as at or over its bound, or one that could not be read at three polls in a row; fewer do not stop it for USAGE. */
  @extension("x-porelo-words", #["TIME", "USAGE"]) stoppedBy?: string;

  /** When the analysis's time bound stops its agents; absent before its start. */
  @format("date-time") end?: string;

  /** The time bound in hours the analysis runs under: the hours its Start chose, else the work rules', at its start and at Analyze again, the hours entered at Extend; absent before its start. */
  @minValue(1) @maxValue(168) hours?: int64;

  /** The usage bound in tokens, the tokens per issue its Start chose, else the work rules', times its issues; 0 before its start. */
  @minValue(0) bound: int64;

  /** The tokens its agents' tasks used, cache reads included, summed from Porelo's task records at the last poll that could read every agent's usage; a poll that cannot leaves it as it was. */
  @minValue(0) usage: int64;

  release: AnalysisRelease;
  agents: AnalysisAgent[];

  /** The points of each agent's newest result, with the person's answers. */
  points: AnalysisPoint[];

  /** The agents' questions to the person, with the person's answers. */
  questions: AnalysisQuestion[];

  /** The open questions between agents. */
  between: AnalysisBetween[];

  /** The changes the person's accepted proposals made, each with the revision it formed. */
  changes: AnalysisChange[];

  /** What still holds the acceptance, one line each, as NOT_ACCEPTABLE names it; empty where it can be accepted: an agent without a finished result to the current revision, an agent whose newest result was refused, an open issue without an analysis that an agent was given, a blocking finding, and an open question to the person or between agents. An agent whose task ended without a finished result is named as such. Neither points the person has not decided nor what `changed` holds are named here: the acceptance takes both by their keys. */
  waiting: string[];

  /** How it stands for the person; absent once it is accepted or ended. */
  standing?: AnalysisStanding;

  /** How far its acceptance is, present only while it is being accepted; each step tells it anew by the event `analysis`. */
  accepting?: AnalysisAccepting;

  /** The state its acceptance moves the issues of its stories to, and once it is accepted, the state it moved them to; an issue acceptAnalysis leaves where it is does not go there. Absent where the acceptance moves no issue, where its issues go to different states, and once it is ended. */
  movesTo?: StateName;

  /** Whether endAnalysis ends it: true while it is open and neither the run of a story nor the draft of a plan has it, before its start too; false while it is being accepted, and once it is accepted or ended. */
  endable: boolean;

  /** What accepting it would write over: each part of an issue it writes, by the issue's analysis or by a proposal for its size or estimate, where the value on the board now is neither the one the analysis began with, nor the one its own last save wrote, nor the one it is about to write. A section it does not write is none. A person changed it, or a program did. Worked out over the board the planner holds; a move, a title or a label is never named. Empty where nothing differs, and once it is accepted or ended. */
  changed: AnalysisOverwrite[];

  /** The open issues of its stories, by the board the planner holds now, that nobody analyzes in it: those that are not part of it, such as one that joined a story later or was left out at the Start, and those in a repository no lane works, such as the project's own, with no analysis among the agents' newest results or the points the person decided. A story gone from the board is left out. They get no plan, hold no acceptance and keep their state at it, also in the analysis of a plan's draft. Empty once it is accepted or ended. */
  notAnalyzed: IssueId[];
}

/** One part of an issue that changed on the board since the analysis began, and that accepting it would write over. */
model AnalysisOverwrite {
  /** Its key, which an acceptance names. It stands for the issue, the part, and both values as they read, for a section its whole text: where one of them changes, the key is another, so a yes never counts for a change the person was not shown. */
  key: string;

  issue: IssueId;

  /** Which part: the section Plan, Acceptance or To be checked, the size or the estimate. */
  @extension(
    "x-porelo-words",
    #["PLAN", "ACCEPTANCE", "TO_BE_CHECKED", "SIZE", "ESTIMATE"]
  )
  part: string;

  /** The value on the board now, for SIZE its word and for ESTIMATE its minutes in digits; absent where the issue has none. For a section always absent: its text stands in the issue. */
  now?: string;

  /** The value the analysis writes, in the same form; for a section always absent: its text stands in the analysis's point. */
  writes?: string;
}

/** The steps of an acceptance under way, and the one it is at. */
model AnalysisAccepting {
  /** Each step the acceptance has work for, in order; one without work is left out. */
  @minItems(1) steps: AnalysisAcceptStep[];

  /** The step it is at, one of `steps`: those before it are done. */
  at: AnalysisAcceptStepName;
}

/** One step of an acceptance, with what it does. */
model AnalysisAcceptStep {
  step: AnalysisAcceptStepName;

  /** With SAVE, how many points it writes. */
  @minValue(0) points?: int64;

  /** With SAVE, how many issues that stand on the board it writes; with MOVE, how many it moves. */
  @minValue(0) issues?: int64;

  /** With SAVE, how many new issues it makes. */
  @minValue(0) newIssues?: int64;

  /** With MOVE, the state the issues go to. */
  to?: StateName;
}

/** A step of an acceptance. CHECK judges every point against the board; SAVE writes them, as one save; MOVE moves the issues of the run that asked for the analysis on to its rule's done state, but for those acceptAnalysis leaves where they are; STOP stops the agents and ends the analysis's key stock. */
@extension("x-porelo-words", #["CHECK", "SAVE", "MOVE", "STOP"])
scalar AnalysisAcceptStepName extends string;

/** What the person said yes to with the acceptance. */
@extension("x-porelo-request", true)
model AnalysisAcceptRequest {
  ...Record<never>;

  /** The key of each point the person has not decided yet, OPEN or IN_DISCUSSION, as the person was shown them, blocking findings excepted; empty where none is undecided. */
  @JsonSchema.uniqueItems undecided: string[];

  /** The key of each entry of the analysis's `changed` the person was shown and said yes to write over. Left out, none was shown, as with an empty list: the acceptance is refused where there is one. A key that stands for no difference any more changes nothing. */
  @JsonSchema.uniqueItems changed?: string[];
}

/** An analysis after a block of the person's answers. */
model AnalysisAnswered {
  ...Record<never>;
  analysis: Analysis;

  /** The keys of the block's questions that were answered already, such as on an agent's console, in the order the block sent them: what the block says to them is dropped, and the answer given before stands. Empty where none was. */
  @maxItems(100) answeredAlready: string[];
}

/** One point of an agent's newest result, by `kind`: ISSUE, an issue's analysis (`issue`, `plan`, `size`, `estimate`, `toCheck`, and `acceptance` where the agent gave one); FINDING, a finding across issues (`findingKind`, `issues`, `text`, `blocks`); PROPOSAL, a proposed change on the board (`proposalKind`, and as it needs `issue`, `story`, `repository`, `title`, `text`, `size`, `estimate`, `blocker`). */
model AnalysisPoint {
  ...Record<never>;

  /** The point's key, which an answer and an acceptance name. It stands for the point as it reads: one a newer result changed has another key, so an answer or a yes never counts for content the person was not shown; one that stayed as it was keeps its key. */
  key: string;

  /** The point's id in its agent's result. */
  id: string;

  agent: string;
  task?: AnalysisTask;
  @extension("x-porelo-words", #["ISSUE", "FINDING", "PROPOSAL"]) kind: string;

  @extension(
    "x-porelo-words",
    #["OPEN", "IN_DISCUSSION", "ACCEPTED", "REJECTED"]
  )
  standing: string;

  /** Why the person rejected it. */
  reason?: string;

  /** The revision an accepted proposal formed. */
  revision?: int64;

  filed?: IssueId;
  issue?: IssueId;
  issues?: IssueId[];
  plan?: string;
  @extension("x-porelo-words", #["XS", "S", "M", "L", "XL"]) size?: string;

  /** Minutes. */
  @minValue(1) @maxValue(100000) estimate?: int64;

  toCheck?: string[];

  /** An ISSUE point's proposed Acceptance, apart from its plan, written into the issue's Acceptance section at the analysis's acceptance. Absent where the agent gave none, which is missing, not empty: the issue's Acceptance section then stays as it is. */
  acceptance?: string;

  @extension("x-porelo-words", #["CONTRACT", "OVERLAP", "SCOPE", "TIME"])
  findingKind?: string;

  /** Whether the finding holds the acceptance until it is rejected. */
  blocks?: boolean;

  text?: string;

  @extension(
    "x-porelo-words",
    #["NEW_ISSUE", "SIZE", "ESTIMATE", "BLOCKER_ADDED", "BLOCKER_REMOVED"]
  )
  proposalKind?: string;

  story?: StoryId;
  repository?: Name;
  title?: string;
  blocker?: IssueId;
}

/** One question of an agent to the person. Once answered, it is written as a decision into each issue it names at the acceptance, whether it carries a finding or not. */
model AnalysisQuestion {
  ...Record<never>;
  /** The question's key, which an answer names. It stands for the question as it reads: one a newer result changed has another key, so an answer holds only for the question it was given to; one that stayed as it was keeps its key. */
  key: string;
  agent: string;
  task?: AnalysisTask;
  text: string;
  example: string;
  issues: IssueId[];

  /** The id of the blocking SCOPE finding of the same agent's result the question carries: a part of an issue's proposed plan that neither the order nor an approved design the story names. The analysis is not accepted while the question is open, and the person's answer settles the finding. Absent for a question that carries none. */
  finding?: string;

  /** The choices offered; empty for a question for a fact, whose answer is the person's words alone. */
  choices: AnalysisChoice[];

  @extension("x-porelo-words", #["OPEN", "IN_DISCUSSION", "ANSWERED"])
  standing: string;

  answer?: AnalysisQuestionAnswer;
}

/** An open question of one agent to another. */
model AnalysisBetween {
  ...Record<never>;
  key: string;
  from: string;
  fromTask?: AnalysisTask;
  to: string;
  toTask?: AnalysisTask;
  text: string;
}

/** The person's answer to one question, a choice it offers, the person's own words, or both. */
@extension("x-porelo-request", true)
model AnalysisQuestionAnswer {
  ...Record<never>;

  /** The question's key. */
  question: string;

  /** The id of a choice the question offers; absent for a question that offers none. */
  choice?: string;

  /** The person's own words; needed for a question that offers no choice. */
  @minLength(1) @maxLength(4000) words?: string;
}

/** The person's answer to one point. */
@extension("x-porelo-request", true)
model AnalysisAnswerRequest {
  ...Record<never>;

  /** The point's or question's key, as getAnalysis answers it. */
  @minLength(1) @maxLength(200) point: string;

  answer: AnalysisAnswerKind;

  /** Why the person rejects it; required with REJECT. */
  @minLength(1) @maxLength(2000) reason?: string;
}

/** The person's answers to one block of questions. */
@extension("x-porelo-request", true)
model AnalysisQuestionsRequest {
  ...Record<never>;
  @minItems(1) @maxItems(100) answers: AnalysisQuestionAnswer[];
}

/** The new bounds of an analysis a bound stopped. */
@extension("x-porelo-request", true)
model AnalysisExtendRequest {
  ...Record<never>;

  /** Hours from now, 1 to 168; another value is refused as BOUNDS. */
  hours: int64;

  /** Tokens per issue, above 0; another value is refused as BOUNDS. */
  tokensPerIssue: int64;
}

/** A refusal of an analysis. */
@error
model AnalysisProblem {
  @pattern("^urn:porelo-planner:[A-Z][A-Za-z]+$") type: string;
  title: string;
  status: int64;

  /** The planner's words for the refusal, never a credential or a local path. */
  detail: string;

  parameters: AnalysisProblemParameters;
}

model AnalysisProblemParameters {
  project?: string;
  analysis?: string;
  story?: string;

  /** For AnalysisRefused, what was refused. */
  @extension(
    "x-porelo-words",
    #[
      "UNKNOWN_POINT",
      "ANSWERED",
      "UNKNOWN_CHOICE",
      "STARTED",
      "NOT_STARTED",
      "STOPPED",
      "NOT_STOPPED",
      "BOUNDS",
      "NOT_ACCEPTABLE",
      "ACCEPTED",
      "ENDED",
      "NOT_ENDABLE"
    ]
  )
  code?: string;

  /** For AnalysisChanged, each story or issue that changed; for NOT_ACCEPTABLE, each reason: what still holds the acceptance; how many undecided points the request does not name, or names that are undecided no more; each entry of `changed` the request does not name, with its issue, its part and, for a size or an estimate, both values; each point that cannot be applied, with its issue and why; each issue the board refused with why, with the issues written already where a write failed after others stood; or that the analysis is being accepted. */
  @maxItems(3000) reasons?: string[];

  release?: AnalysisRelease;

  /** The operation an OperationNotGranted refusal names, as this description names it. */
  operation?: string;

  /** For ToolNotReleased, the role of the work rules that names the tool. */
  role?: string;

  /** For ToolNotReleased, the service or outside MCP server the role names; absent where Porelo could not judge the role's tools. */
  server?: string;

  /** For ToolNotReleased, the entry of the role the project's file does not release, as Porelo's Start names it; absent where the file does not list the server, and with `server`. */
  entry?: string;

  /** Present exactly with AnalysisStartRefused: Porelo's name for the refusal, its parameters and its words. */
  refusal?: TaskRefusal;
}

/** A refusal of the plans and runs, which may also name what a refusal of the board names. */
@error
model PlanProblem {
  @pattern("^urn:porelo-planner:[A-Z][A-Za-z]+$") type: string;
  title: string;
  status: int64;

  /** The planner's words for the refusal, never a credential or a local path. */
  detail: string;

  parameters: PlanProblemParameters;
}

model PlanProblemParameters {
  project?: string;
  story?: string;
  issue?: string;
  repository?: string;

  /** The branch of the source a SaveFromElsewhere refusal names, when it named one. */
  branch?: string;

  /** The held save a resend or a drop is refused for. */
  save?: SaveId;

  /** A forge's https origin, for NoForgeAccess. */
  address?: string;

  /** The right a forge names as missing, for NoForgeAccess, when it names one; for NeedsRight the right of the planner's own the task's role lacks. */
  right?: string;

  /** The directory an ItemsDirectoryRefused refusal names, absolute: the person's own choice, named to them over the person's socket, unlike a path in a refusal's reason. */
  directory?: ItemsDirectory;

  item?: string;

  /** The number of the line a TextDated refusal names in the text sent, counted from 1. */
  @minValue(1) line?: int64;

  /** The line a TextDated refusal names, as sent. */
  text?: string;

  /** Each line a TextNeedsConfirm refusal names as naming who asked for it, as `<part> line <n>: <line>`. */
  warnings?: string[];

  /** The targets an ItemChanged refusal names, each once. */
  changed?: string[];

  /** Each target an ItemChanged refusal names, as the store holds it now or gone. */
  items?: ChangedItem[];

  /** The targets a BasisIncomplete refusal names, for which `seen` holds no version. */
  missing?: string[];

  /** The member of a new issue's or an edit's body a refusal is about, or empty. */
  field?: string;

  /** A move's state it left, or for BoardLoading the place the board is read from, such as GitHub. */
  from?: string;

  to?: string;

  /** The entries a BoardLoading read has read so far. */
  @minValue(0) read?: int64;

  /** The entries the last read held, for BoardLoading, when one was read before. */
  @minValue(0) total?: int64;

  /** When a BoardLoading read began. */
  @format("date-time") since?: string;

  /** The seconds a VaultLocked refusal asks the caller to wait before asking again, the same as its Retry-After header, so a caller reading either is told the same. */
  @minValue(1) retryAfter?: int64;

  /** For SavesUnavailable, whether nothing of the call was written to the tracker nor will be, so it may be sent again with the same `requestKey`; false when it may stand or still be written. */
  nothingSaved?: boolean;

  /** For Busy, the time in UTC after which the planner sends itself a save the tracker turned away for its rate limit; present only for such a save. */
  @format("date-time") until?: string;

  reason?: string;

  /** Comma-joined, each issue with its state. */
  issues?: string;

  /** Comma-joined repositories. */
  pushed?: string;

  failed?: string;
  detail?: string;

  /** An idea's or a stage result's faults, each starting with the field it names, in fixed words. */
  @maxItems(100) faults?: FaultText[];

  /** The text part a refused text write is about, by its heading as the text writes it (What must be true, Plan), or `title`; empty when the write names no one part. For TextDated also a section's own heading, `paragraph` for a loose paragraph, `words` for the first words to an assistant, or `answer` for the person's words to an analysis's question. For an InvalidName refusal of a page's continuation that belongs to another selection, `next`, beside the project. */
  part?: string;

  /** What is wrong in the part a refused text write names. */
  @extension(
    "x-porelo-words",
    #[
      "HEADING",
      "LEAD",
      "BLANK_LINE",
      "CODE_BLOCK",
      "HTML_COMMENT",
      "OPEN_BLOCK",
      "LENGTH",
      "SECTIONS"
    ]
  )
  fault?: string;

  /** The line of the part that holds the fault, at most its first 200 characters, each control or text-turning character in it shown as U+FFFD; empty for LENGTH and SECTIONS. For a QuerySyntax refusal, the offending token. */
  found?: string;

  /** The key of a new issue of a board change a KeyRefused or NoSuchKey refusal names. */
  key?: string;

  /** Where in the text a QuerySyntax or WrongType refusal stands, counted from 1 in characters. */
  position?: int64;

  /** What a QuerySyntax refusal expected, or the type a WrongType refusal names, as words. */
  expected?: string[];

  /** The view an UnknownView, UnknownColumn, WrongType or ViewUnavailable refusal names, at most 200 characters. */
  view?: string;

  views?: string[];

  /** The column an UnknownColumn or WrongType refusal names, at most 200 characters. */
  column?: string;

  columns?: string[];

  /** How many characters a QueryTooLong text has. */
  characters?: int64;

  /** How many characters a text may have; for VariantLimit how many variants a plan may keep, for VariantTooLarge how many bytes one may have; for DeputyLimit how often an answer may be given for an issue; for BoundReached the most sub-agents of the lane, or the highest WIP limit where no lane and no story is named. */
  most?: int64;

  /** The oldest revision of the plan's events kept, for RevisionGone. */
  @minValue(1) oldest?: int64;

  tasks?: string[];
  task?: string;
  @format("uuid") offer?: string;

  @extension("x-porelo-words", #["STARTED", "ENDED", "STOPPED", "LANDED"])
  event?: string;

  rounds?: int64;

  /** For DraftNotReady, each open check of the draft, as getDraft names it; for DraftAnalysisNotAccepted, the one check ANALYSIS_NOT_ACCEPTED or ANALYSIS_NOT_MADE. */
  @maxItems(3000) checks?: PlanDraftCheck[];

  /** For DraftAnalysisNotAccepted, the draft's analysis, absent while none is made. */
  analysis?: string;

  /** For FunctionsNotOffered, each function the work needs and this machine's Porelo does not offer, once, by the name Porelo's contract gives it, such as Gate; at least one. A reader shows a name it does not know. */
  functions?: string[];

  /** The plan a refusal of a plan's deputy, of its assistant or of a plan's work names. */
  plan?: string;

  /** The bound the person set for the story a BoundReached refusal names; absent where they set none, and then nothing may be added. */
  bound?: PlanStoryBound;

  /** What the assistant already added to the story a BoundReached refusal names; absent where `bound` is. */
  used?: PlanStoryUsed;

  /** The lane a BoundReached or InvalidInput refusal is about. */
  lane?: string;

  /** The answer a NotTheDeputys or DeputyLimit refusal names. */
  answer?: DeputyAnswerWord;

  /** The finding a ReportNotConfirmed refusal names. */
  finding?: ReportFindingWord;

  /** For PlanNotRunning, HELD or ENDED; for ItemMoved, where the item or the task stands now. */
  state?: string;

  /** For ItemMoved, who made the change, one of the kinds of PlanMaker. */
  maker?: string;

  /** For ItemMoved, the plan's revision that holds the change. */
  @minValue(1) revision?: int64;

  /** The operation an OperationNotGranted refusal names, as this description names it. */
  operation?: string;

  /** For ToolNotReleased, the role of the work rules that names the tool. */
  role?: string;

  /** For ToolNotReleased, the service or outside MCP server the role names; absent where Porelo could not judge the role's tools. */
  server?: string;

  /** For ToolNotReleased, the entry of the role the project's file does not release, as Porelo's Start names it; absent where the file does not list the server, and with `server`. */
  entry?: string;

  /** For ProjectFileLacks, the lines `project.yml` still lacks, as AssistantStart gives them. */
  @minItems(1) @maxItems(32) projectFileLines?: ProjectFileLine[];
}

/** The board in short, as getOutline answers it. */
model Outline {
  revision: Revision;
  stories: OutlineStory[];

  /** The issues no story names that are not sub-issues of an issue a story names. */
  issues: OutlineIssue[];

  /** The next page cursor, or null when the selection is complete. */
  next: string | null;
}

/** One story in short. */
model OutlineStory {
  id: StoryId;
  title: string;
  state: string;
  priority: string;
  issues: OutlineIssue[];
}

/** One issue in short; size and priority are null where the board shows none. */
model OutlineIssue {
  id: IssueId;
  title: string;
  state: string;
  size: string | null;
  priority: string | null;
}

/** An issue's text by its parts, each by the name setIssueText writes it under; a part the text does not hold is absent. */
@extension("x-porelo-request", true)
model TextParts {
  ...Record<never>;
  covers?: string;
  whyThisSize?: string;
  whatMustBeTrue?: string;
  plan?: string;
  acceptance?: string;
  openQuestions?: string;
  toBeChecked?: string;
  findings?: string;
}

/** One issue with its fields and its text by parts. */
model IssueParts {
  revision: Revision;
  version: Version;
  id: IssueId;
  repository: Name;
  title: string;
  state: string;
  size: string | null;
  priority: string | null;
  worker: string;

  /** The story that names the issue, or null when none does. */
  story: string | null;

  blockedBy: IssueId[];

  /** The text's parts, or null when its sections cannot be told apart for certain. */
  parts: TextParts | null;

  /** Sections under the person's own second-level headings, by heading without the two hashes; no named part, Also needs or Attachments is included. Only ATX headings (`## Heading`) are listed: a heading underlined with dashes, or one a text edit cannot name (such as one holding `#`, or over 120 characters), is left out and stays as written. Null when the text cannot be split unambiguously. */
  sections: Record<string> | null;

  /** The loose paragraphs in body order, above the first heading of the first or second level, without a lead and excluding covers; text after a first-level heading is not among them. Each is the exact text to name in setIssueText, keeping the body's own line endings inside it (CRLF in a CRLF body), without its final line ending. Null when the text cannot be split unambiguously. */
  paragraphs: string[] | null;

  /** The whole text, given only when its parts are null. */
  text?: string;

  /** The first thing to repair, given only when the parts are null. */
  fault?: string;

  /** The files attached to the issue, as getIssue answers them, also when the parts are null. */
  attachments: Attachment[];
}

/** A question of the planner's language and, to follow an answer's pages, the cursor; no other member is taken. */
@extension("x-porelo-request", true)
model QueryRequest {
  ...Record<never>;

  /** The question, at most 4000 characters. */
  @minLength(1) @maxLength(4000) text: string;

  /** The `next` of the preceding page of this same text, left out for the first page. null is read as left out. */
  @extension("x-porelo-null", "left-out") after?: string | null;
}

/** One column of an answer. */
model QueryColumn {
  name: string;

  /** A TIME cell is an ISO-8601 instant, a LIST cell an array of strings. */
  @extension(
    "x-porelo-words",
    #["STRING", "INTEGER", "DECIMAL", "BOOLEAN", "TIME", "LIST"]
  )
  type: string;

  nullable: boolean;
}

/** One page of an answer of the planner's language. */
model QueryAnswer {
  revision: Revision;
  view: string;
  columns: QueryColumn[];

  /** The rows of this page, each an array of cells in the order of `columns`; a cell is a string, a number, a boolean, null or an array of strings. */
  rows: unknown[][];

  /** The rows of the whole answer, not of this page. */
  @minValue(0) total: int64;

  /** The next page's cursor, or null when the answer is complete. */
  next: string | null;
}

/** One page of an answer over the plans and runs. */
model PlanQueryAnswer {
  revision: Revision;
  view: string;
  columns: QueryColumn[];

  /** The rows of this page, each an array of cells in the order of `columns`; a cell is a string, a number, a boolean, null or an array of strings. */
  rows: unknown[][];

  /** The rows of the whole answer, not of this page. */
  @minValue(0) total: int64;

  /** The next page's cursor, or null when the answer is complete. */
  next: string | null;

  /** The work record's generation the answer was read at. */
  @minValue(0) generation: int64;
}

/** The breaches of the stories' rules at a revision. */
model Breaches {
  revision: Revision;
  breaches: Breach[];
}

/** One breach of a stories' rule, with the story it concerns and the issues it names. */
model Breach {
  @extension(
    "x-porelo-words",
    #[
      "IssueInNoStory",
      "StoryPriorityBelowIssue",
      "IssueFinishedOverOpenBlocker",
      "IssueClosedOverOpenSubIssue",
      "StoryFinishedOverOpenIssue"
    ]
  )
  rule: string;

  /** The story the breach concerns, or null for a breach of an issue's own. */
  story: string | null;

  issues: IssueId[];
  words: string;
}

/** The items whose title or text holds every word searched for. */
model SearchAnswer {
  revision: Revision;
  @maxItems(200) matches: SearchMatch[];
  more: boolean;

  /** The next page cursor, or null when the selection is complete. */
  next: string | null;
}

/** One matching story or issue and where its words were found. */
model SearchMatch {
  id: string;
  @extension("x-porelo-words", #["STORY", "ISSUE"]) kind: string;
  title: string;
  state: string;

  /** Where the words were found, `title`, a part's name or `text` (a text that cannot be split, or words outside every part), each once. */
  found: string[];
}

/** Issues each moved to a state. */
@extension("x-porelo-request", true)
model StateMoves {
  ...Record<never>;
  requestKey?: RequestKey;
  @minItems(1) @maxItems(200) moves: StateMove[];
}

/** One issue or story moved to a state, each once in a batch. */
@extension("x-porelo-request", true)
model StateMove {
  ...Record<never>;

  /** The issue's or the story's id; a story passes no states on its way (no through). */
  issue: IssueId;

  @pattern("^[A-Za-z][A-Za-z0-9 _-]{0,63}$") to: string;

  /** Why the issue is closed, taken only on a move into a closed state, as Move's reason; with through, it goes with the last step. */
  @maxLength(2000) reason?: string;

  /** The states the issue passes before its target, in order, each judged and saved as a move of its own on the board the steps before it leave, so the issue's history shows each stage. A step the rules refuse refuses the whole move with that step named (its from and to), and nothing of it is saved; a store failure after a step stood answers the issue PartlySaved, naming the steps that stand. No closed state is passed, none twice, and neither the issue's own state nor its target. */
  @JsonSchema.uniqueItems @maxItems(20) through?: StateName[];
}

/** New issues and changes of existing issues, applied in one call. */
@extension("x-porelo-request", true)
model BoardChange {
  ...Record<never>;
  requestKey?: RequestKey;
  @maxItems(100) creates?: NewItem[];
  @maxItems(100) updates?: ItemUpdate[];

  /** Whether the caller confirms the lines the write adds or changes that name who asked for them; without it such a line refuses its item (TextNeedsConfirm). A dated line is refused either way (TextDated). */
  confirm?: boolean = false;
}

/** A key of the caller's naming a new issue inside one body. */
@pattern("^[A-Za-z0-9_-]{1,64}$")
scalar ItemKey extends string;

/** An existing issue's or story's id, or the key of a new issue of the same body. */
@minLength(1)
@maxLength(200)
scalar ItemRef extends string;

/** One new issue. Without a state the issue is made in the workflow's first state. Under a story that stands in the pre-analysis it is made in the first state after it, whatever open state is named; a closed or unknown state is refused. */
@extension("x-porelo-request", true)
model NewItem {
  ...Record<never>;
  key: ItemKey;
  repository: Name;
  @minLength(1) @maxLength(1000) title: string;

  /** The text by parts; whatMustBeTrue is required. */
  parts: TextParts;

  size?: Size;

  /** The issue's estimate in minutes, written with its other field values in the save that makes it, within the bounds setIssueFields takes; one out of bounds refuses the whole change before anything is written. Left out, the issue has none. */
  @minValue(1) @maxValue(100000) estimateMinutes?: int64;

  @pattern("^[A-Za-z][A-Za-z0-9 _-]{0,63}$") state?: string;
  priority?: Priority;
  worker?: Worker;
  story?: ItemRef;
  @maxItems(1000) blockedBy?: ItemRef[];
}

/** Changes of one existing issue; a member left out stays as it is, a part null is removed as setIssueText removes it, and blockedBy is the whole new list. */
@extension("x-porelo-request", true)
model ItemUpdate {
  ...Record<never>;
  issue: IssueId;
  @minLength(1) @maxLength(1000) title?: string;
  parts?: ItemUpdateParts;
  @pattern("^(XS|S|M|L|XL)$") size?: string | null;

  /** The issue's estimate in minutes, written beside its size as setIssueFields writes it; null clears it. A store that keeps no estimate refuses the update as setIssueFields does. */
  @minValue(1) @maxValue(100000) estimateMinutes?: int64 | null;

  /** Taken only beside state: the states the issue passes before its target, in order, each judged and saved as a move of its own on the board the steps before it leave, so the issue's history shows each stage. A step the rules refuse refuses the whole move with that step named (its from and to), and no step of it is saved, while the update's other members written before it stand and answer PartlySaved; a store failure after a step stood answers the issue PartlySaved, naming the steps that stand. No closed state is passed, none twice, and neither the issue's own state nor its target. An issue someone else moved since the call read it, into a state passed or the target too, is answered ItemChanged and not moved. */
  @JsonSchema.uniqueItems @maxItems(20) through?: StateName[];

  @pattern("^[A-Za-z][A-Za-z0-9 _-]{0,63}$") state?: string;
  priority?: Priority;
  worker?: Worker;
  story?: ItemRef;
  @maxItems(1000) blockedBy?: ItemRef[];
}

/** An issue's text by its parts, each by the name setIssueText writes it under; a part the text does not hold is absent. */
@extension("x-porelo-request", true)
model ItemUpdateParts {
  ...Record<never>;
  covers?: string;
  whyThisSize?: string | null;
  whatMustBeTrue?: string;
  plan?: string | null;
  acceptance?: string | null;
  openQuestions?: string | null;
  toBeChecked?: string | null;
  findings?: string | null;
}

/** Fields of many issues and priorities of stories, set in one save. */
@extension("x-porelo-request", true)
model ManyFields {
  ...Record<never>;
  requestKey?: RequestKey;
  @maxItems(200) issues?: IssueFieldsSet[];
  @maxItems(100) stories?: StoryPrioritySet[];
}

/** One issue's fields to set; a member left out stays as it is, and at least one is named. */
@extension("x-porelo-request", true)
model IssueFieldsSet {
  ...Record<never>;
  issue: IssueId;
  priority?: Priority;
  @pattern("^(XS|S|M|L|XL)$") size?: string | null;
  story?: StoryId;
}

/** One story's priority to set. */
@extension("x-porelo-request", true)
model StoryPrioritySet {
  ...Record<never>;
  story: StoryId;
  priority: Priority;
}

/** What a batch saved and refused, per item, the revision after it and the new versions of what it changed. */
model BatchSaved {
  revision: Revision;
  results: ItemResult[];
  versions: WrittenVersions;
}

/** One item of a batch: SAVED when its change stands, UNCHANGED when it asked for what stood already, REFUSED with the refusal as the call alone would have answered it. */
model ItemResult {
  /** The item's id; for a new issue, its id when it stands, otherwise null. */
  item: string | null;

  /** A new issue's key, as sent. */
  key?: ItemKey;

  @extension("x-porelo-words", #["SAVED", "UNCHANGED", "REFUSED"])
  outcome: string;

  /** A moved issue's state after the batch. */
  state?: string;

  /** The item's known version after the batch, for a SAVED or UNCHANGED item the read-back holds as one item; absent for a REFUSED item or when its new version could not be read. */
  version?: Version;

  /** For an issue, the stories raised with it in the same save. */
  raised?: StoryId[];

  refusal?: TrackerProblem;
}

/** A reason as a fixed code and its text. */
model PlanReason {
  @pattern("^[A-Z][A-Z0-9_]{0,63}$") code: string;
  text: string;
}

/** A usage bound in tokens, cache reads included, in total and optionally per model. */
@extension("x-porelo-request", true)
model PlanTokens {
  @minValue(1) tokens: int64;

  /** The bound per model, by the model's name. */
  perModel?: Record<TokenCount>;
}

/** How many issues and minutes the assistant may add to a story. */
@extension("x-porelo-request", true)
model PlanStoryBound {
  @minValue(0) issues: int64;
  @minValue(0) minutes: int64;
}

/** The plan's end and its usage bound in tokens. */
model PlanBounds {
  /** When the plan ends at the latest. */
  @format("date-time") end: string;

  /** The usage bound in tokens in total, cache reads included. */
  @minValue(1) tokens: int64;

  /** The usage bound per model, by the model's name, where one is set. */
  perModel?: Record<TokenCount>;

  /** Per story, by its id, how many issues and minutes the assistant may add, where one is set. */
  storyBounds?: Record<PlanStoryBound>;

  /** Per story, by its id, what the assistant added of its bound in this plan; a story of storyBounds that is absent here has nothing added. Absent for a draft, and where nothing was added yet. */
  storyUsed?: Record<PlanStoryUsed>;
}

/** The issues and minutes the assistant added to a story in one plan: those the tracker took, by the estimates they were made with. */
model PlanStoryUsed {
  @minValue(0) issues: int64;
  @minValue(0) minutes: int64;
}

/** What the plan promised a story when it joined the running plan, frozen then. */
model PlanBaseline {
  /** When the story joined and its baseline was frozen. */
  @format("date-time") at: string;

  /** The end the story was planned for when it joined. */
  @format("date-time") end: string;
}

/** A story of the plan's scope, or an issue of no story the scope holds, with its baseline and forecast. It names exactly one of `story` and `issue`. */
model PlanStory {
  /** The story; absent for an issue of no story. */
  story?: StoryId;

  /** The issue of no story the scope holds, which owns its group `<issue>` as a story owns its issues' groups `<story>:<issue>`; absent for a story. */
  issue?: IssueId;

  /** The story's or issue's short name; absent where the board does not hold it. */
  shortName?: ShortName;

  baseline: PlanBaseline;

  /** The end the story's estimates give as last computed; the plan's end while none is known. */
  @format("date-time") endByEstimates: string;

  /** The end with every issue at its 80th percentile; absent where that is not measured. */
  @format("date-time") endWithEveryIssueAtP80?: string;

  /** The story's or issue's title as the tracker holds it; absent where the plan does not name it. */
  @maxLength(300) title?: string;

  /** The story or issue on the tracker; absent where the plan does not name it. */
  @format("uri") link?: string;

  /** The first end by estimates after joining, frozen once known; absent until known. */
  @format("date-time") planned?: string;

  /** The first time all its issues stood in review or closed; absent until reached. */
  @format("date-time") reached?: string;

  /** Reached minus planned in minutes, positive when late; absent unless both are known. */
  offBy?: float64;

  /** The milestones the story or issue reached, in the order reached. */
  milestones: PlanMilestone[];
}

/** One task of a placement's group. */
model PlanPlacementTask {
  task: TaskLabel;

  ...TaskRuntimeFacts;
}

/** Where a group is placed: a group is one issue of a story or one issue of no story, one of its sub-issues as a step of it, or a step the issue takes beside its build, placed on the lane of the agent that works it and, when one of the agent's sub-agents works it, on that sub-agent's sub-lane. A reader ignores a placement whose kind it does not know. */
model PlanPlacement {
  @doc("The group, which it keeps over the plan's life: `<story>:<issue>` for an issue of a story, `<issue>` for an issue of no story, `<story>:<issue>:<sub-issue>` or `<issue>:<sub-issue>` for a sub-issue placed as a step of its issue, and `<story>:<issue>@<kind>` or `<issue>@<kind>` for a step beside the issue's build.")
  group: string;

  /** The issue the group belongs to; for a step, a sub-issue's too, the issue it is a step of. */
  issue: IssueId;

  /** The short name of the group's own issue: the sub-issue's for a sub-issue placed as a step, else that of `issue`; absent where the board does not hold it. */
  shortName?: ShortName;

  /** The lane, the agent responsible for the repository whose task works the group, by its name, such as `Planner`, as the work rules' `plan.owners` name it; a repository no agent is named for is a lane of its own, named by the repository. */
  lane: string;

  /** The sub-lane, the agent's sub-agent that works the group, such as `sub-agent 1`, or `readings` for a reading of the issue's plan or code by a sub-agent of another model; absent when the agent works it itself. No two groups stand on one sub-lane at once: an issue at work that finds the agent's row and every sub-agent's taken by others at work stands on a further sub-lane of its own, numbered on past the lane's sub-agents. */
  @minLength(1) @maxLength(64) subLane?: string;

  /** The repository whose task works the group, by its name; absent where the planner names none. */
  @minLength(1) @maxLength(255) repository?: string;

  /** GROUP for an issue's own work, its build, and for a sub-issue placed as a step of it; for a step beside the build, in the order an issue takes them, PLAN_READING (the plan's reading before the build), CODE_READING (the code's reading with its fixes), VM_RUN (the native build and the run on a VM), PUSH, FORGE_BUILD (the forge's Build of the pushed commit) and PIN_RAISE (the raise of the issue's pin where an issue of another repository waits for it). Only a GROUP starts a task. A reader ignores a kind it does not know. */
  kind: string;

  /** The groups this one waits for, by their group; it starts once each has ended. An early delivery, such as an agreed contract, is a sub-issue of the delivering issue placed as a group of its own, so a group that needs only the contract names that sub-issue's group, never its parent's. Absent where it needs none. */
  @maxItems(1000) needs?: string[];

  /** Whether the group is on the critical path: the chain from the plan's last end back through what each group waited for, the group before it on its lane or the need released last. */
  critical?: boolean;

  /** True for a group whose issue has no estimate, absent for any other. It is placed in its turn and counts zero minutes, so its start and end say when its turn comes, not how long it takes, and the ends of its story count only what is estimated. The reason may name something else that holds it. */
  unestimated?: boolean;

  /** The title of the group's issue as the tracker holds it, where the group is one issue; absent otherwise. */
  @maxLength(300) title?: string;

  /** The size of the group's issue, where it is one issue and sized; absent otherwise. */
  @extension("x-porelo-words", #["XS", "S", "M", "L", "XL"]) size?: string;

  /** The priority of the group's issue, where it is one issue; absent otherwise. */
  @extension("x-porelo-words", #["Highest", "High", "Medium", "Low", "Lowest"])
  priority?: string;

  /** The group's issue on the tracker, where it is one issue; absent otherwise. */
  @format("uri") link?: string;

  /** Where the group is a sub-issue placed as a step of its own: its parent issue's group, on whose row it stands before the parent's remaining work; for a step beside an issue's build, that issue's group. Absent for an issue's own group. */
  parent?: string;

  /** The sub-issue the step is, by its id, where the group is a sub-issue; absent otherwise. */
  step?: IssueId;

  /** The group's place, counted from 1. */
  @minValue(1) order: int64;

  /** Why it stands there. A group at work reads AT_WORK; a group that starts now reads what decided it over another group of its lane, STORY_ORDER, PRIORITY, CRITICAL_PATH or ISSUE_ID, or LANE_FREE when no other could start; any other reads what it waits for: LANE_BUSY, BLOCKED_BY, STORY_ORDER, PRIORITY, CRITICAL_PATH, ISSUE_ID, WIP_LIMIT, UNESTIMATED, WAITS_AT_GATE or ELSEWHERE. A reader takes a code it does not know as a wait. */
  reason: PlanReason;

  /** Whether the group's task is at work or starts now. */
  startsNow?: boolean;

  /** When the forecast starts the group; absent for a group at its gate, one a wait holds or one that waits on such a group. A group not started keeps the start of its last placement while only time passes. */
  @format("date-time") start?: string;

  /** When the forecast ends the group; absent for a group at its gate or one without a time. */
  @format("date-time") end?: string;

  /** Each task of the group at work or ended that the plan's runs started. The three members are absent for one no record of Porelo's was read for, which reads as weaker. Absent where the planner knows no task of the group. */
  tasks?: PlanPlacementTask[];
}

/** One issue's work that landed, over the one task of the plan that built or reworked it. An issue built and then reworked has one each. A reading has none, nor has an issue done without a task of this plan. */
model PlanDone {
  /** The group the issue has among the placements. */
  group: string;

  issue: IssueId;

  /** The issue's short name; absent where the board does not hold it. */
  shortName?: ShortName;

  /** The issue's title as the tracker holds it; absent where the planner does not hold it. */
  @maxLength(300) title?: string;

  /** The issue's size; absent where it has none. */
  @extension("x-porelo-words", #["XS", "S", "M", "L", "XL"]) size?: string;

  /** The issue on the tracker; absent where the planner does not hold it. */
  @format("uri") link?: string;

  /** The lane its task worked on, named as a placement's. */
  lane: string;

  /** The sub-lane it stands on, named as a placement's; absent on the agent's own row. No two of the plan's done work stand on one sub-lane at once. */
  @minLength(1) @maxLength(64) subLane?: string;

  /** The repository whose task worked it, by its name; absent where the planner names none. */
  @minLength(1) @maxLength(255) repository?: string;

  /** When its task started. */
  @format("date-time") start: string;

  /** When its task ended; the work is done since it landed, which may be later. */
  @format("date-time") end: string;
}

/** A project's plans, in the order they started, the oldest first. */
model PlanList {
  plans: PlanListed[];
}

/** One plan of a project, as getProjectPlans lists it. */
model PlanListed {
  @pattern("^[a-z0-9-]{1,64}$") id: string;

  /** The plan's name as the person gave it; absent while it has none. */
  @minLength(1) @maxLength(120) name?: string;

  @extension("x-porelo-words", #["DRAFT", "RUNNING", "ENDED"]) state: string;

  /** When the plan started; for a draft, when it was made. */
  @format("date-time") started: string;

  /** When the plan ended, for an ended plan alone. */
  @format("date-time") ended?: string;
}

/** Every plan of every project, as listPlans answers it. */
model PlansList {
  /** The plans, by project name, then in the order they started or were drafted. */
  plans: PlanSummary[];
}

/** One plan of a project, summed up for the list of every plan. */
model PlanSummary {
  @pattern("^[a-z0-9-]{1,64}$") id: string;

  /** The plan's name as the person gave it; absent while it has none. */
  @minLength(1) @maxLength(120) name?: string;

  @extension("x-porelo-words", #["DRAFT", "RUNNING", "ENDED"]) state: string;
  project: Name;

  /** The revision of the plan's last event. */
  @minValue(1) revision: int64;

  /** Each story of the plan's scope, then each issue of no story it holds, in the order they joined. */
  stories: PlanSummaryStory[];

  /** How many issues the plan's scope holds. */
  @minValue(0) issues: int64;

  /** How many of the scope's issues stand in review or later on the board the store holds; absent while it holds none. */
  @minValue(0) built?: int64;

  bounds: PlanSummaryBounds;

  /** When the draft was made, for a draft alone; a later change of it does not move it. */
  @format("date-time") made?: string;

  /** When the plan started; absent for a draft. */
  @format("date-time") started?: string;

  /** When the plan ended, for an ended plan alone: the time of the event that ended it, else its end, which passed. */
  @format("date-time") ended?: string;

  /** Why the plan ended, for an ended plan alone: ENDED_BY_PERSON, the person ended it; ENDED_REVIEWED, every issue of it stands in review or is closed; ENDED_TIME, its end time passed. */
  endedReason?: PlanReason;

  /** The share of the plan's time used, from its start to now or to when it ended, over its start to its end; absent for a draft. */
  @minValue(0) @maxValue(1) timeUsed?: float64;

  /** The tokens the plan's tasks used, cache reads included, from Porelo's task records; absent for a draft and wherever the figure is not known whole, never 0 in its place. */
  @minValue(0) tokensUsed?: int64;

  /** How many items of getProjectWork's needsYou name an issue the plan's scope holds, none of which is an analysis, one more while the running plan reached a usage bound of its own, and one more while its stock says `needsYou`. */
  @minValue(0) needsYou: int64;

  /** Each lane's answer from the plan's last analysis, as getPlan names it; empty before a first analysis. */
  @maxItems(100) lanes: PlanLane[];

  /** For a draft, the checks that stand before its release over the board the store holds, empty when it may be released; absent for a plan that is no draft and while the store holds no board. The code is one of NO_PLAN_FIELD, NOT_ON_BOARD, NOT_IN_STORY, NOT_IN_BACKLOG, NO_ESTIMATE, DEPENDENCY_OUTSIDE, HELD_BY_PLAN, STORY_HELD, ANALYSIS_NOT_ACCEPTED and ANALYSIS_NOT_MADE; a reader shows the words of a code it does not know. */
  checks?: PlanReason[];
}

/** A story of a plan's scope, or an issue of no story it holds. It names exactly one of `story` and `issue`. */
model PlanSummaryStory {
  /** The story; absent for an issue of no story. */
  story?: StoryId;

  /** The issue of no story the scope holds; absent for a story. */
  issue?: IssueId;

  /** Its title on the board the store holds; absent while it holds none or holds no such item. */
  title?: string;
}

/** A plan's end and its usage bound in tokens; a draft's are those the work rules give now. */
model PlanSummaryBounds {
  /** When the plan ends at the latest. */
  @format("date-time") end: string;

  /** The usage bound in tokens in total, cache reads included. */
  @minValue(1) tokens: int64;
}

/** A project's plan as last computed. */
model Plan {
  @pattern("^[a-z0-9-]{1,64}$") id: string;

  /** The plan's name as the person gave it with renamePlan; absent while it has none, where the window shows `Plan <id>`. */
  @minLength(1) @maxLength(120) name?: string;

  @extension("x-porelo-words", #["DRAFT", "RUNNING", "ENDED"]) state: string;

  /** The revision of the plan's last event; endPlan and setPlanInputs send it back as `seen`. */
  @minValue(1) revision: int64;

  bounds: PlanBounds;

  /** Why the plan is held, empty while it is not. */
  held: PlanReason[];

  /** Why the plan ended, for an ended plan alone: ENDED_BY_PERSON, the person ended it; ENDED_REVIEWED, every issue of it stands in review or is closed; ENDED_TIME, its end time passed. */
  ended?: PlanReason;

  /** Each story of the plan's scope and each issue of no story it holds, in the plan's order: as the person's last order has them, those it does not name last; while the person set none, the stories first, then the issues of no story, each in the order they joined. */
  stories: PlanStory[];

  /** The groups' placements in order, only when asked for with `placements=true`. */
  placements?: PlanPlacement[];

  /** The work of a running plan that is done, each as it was built, ordered by start; only when asked for with `placements=true`, absent for a draft and an ended plan. */
  done?: PlanDone[];

  /** The agents the plan's work rules made responsible for repositories when it started, for a draft when it was drafted, each name once, in the order the rules name them. A placement's lane has one of these names, or that of a repository the rules name no agent for. The list does not change while the plan runs, whether or not an agent has work in it now, so the window gives each agent a color that stays. Only when asked for with `placements=true`, for a draft and an ended plan too; absent where the work rules name no agent. */
  @minItems(1) agents?: PlanAgentName[];

  /** Each lane's agent's answer from the plan's last analysis: the most sub-agents that make sense for its work. Absent before a first analysis. */
  @maxItems(100) lanes?: PlanLane[];

  /** The tokens the plan's tasks used, cache reads included, from Porelo's task records, beside the bound in `bounds.tokens`; absent for a draft and wherever the figure is not known whole, never 0 in its place, and in the answers of the plan's writes. */
  @minValue(0) tokensUsed?: int64;

  calibration: PlanCalibration;

  /** The name of the plan's chat within its project, `plan-<plan id>`, which the window opens in the person's own client; in every answer of a plan but a draft's, which has no chat, and that of a plan whose id is too long to name one. The plan's new tasks are in it, the readers of landed work among them; a reader of work nobody has reviewed is not, nor is a rework that goes on in an open pull request as a new task. */
  @pattern("^[a-z][a-z0-9-]{0,47}$") conversation?: string;

  /** The plan's deputy: whether the person has it switched on, whether it runs, when it ran and what it did. A plan never waits for it. Absent where the work rules name no role of a deputy, and where several plans are listed. */
  deputy?: PlanDeputy;

  /** What the plan is placed by now beside the board, whoever set it; absent for a draft and an ended plan, and where several plans are listed. */
  inputs?: PlanInputsInForce;
}

/** The inputs in force of a running plan. The WIP limit and the sub-agents are the assistant's where it set them, at most the person's, and a WIP limit also where the person set none; else the person's. */
model PlanInputsInForce {
  /** The most tasks at work at once; absent where there is no limit. */
  @minValue(1) wip?: int64;

  /** The sub-agents of each lane one is set for, by the lane as the placements name it. */
  subAgents: Record<SubAgentCount>;

  /** The remaining estimates set in this plan, by the issue's id; the issue's estimate on the tracker is another. */
  remainingEstimates: Record<PlanRemaining>;

  /** The blockers that count in this plan alone, by the id of the issue they hold back; those on the tracker are not among them. */
  blockers: Record<IssueId[]>;
}

/** What was said to be left of an issue. */
model PlanRemaining {
  /** The minutes left at that time; while the issue is worked they run down from then. */
  @minValue(1) minutes: int64;

  /** When it was set. */
  @format("date-time") at: string;
}

/** A plan's deputy, which runs only while the person has it switched on; a draft's says OFF with empty lists. */
model PlanDeputy {
  /** OFF: switched off, or the plan is a draft or ended, whatever was switched last, so none is started and no answer or report of one is taken. STARTING: switched on, and its task has not called yet. RUNNING: switched on, and its task is live. NOT_RUNNING: switched on, and none is live for the reason `why` names, one that fell silent included; one starts by itself once the reason is gone, and the plan goes on meanwhile. Whatever the state but RUNNING, the last of `ran` without `until` may be a task that is stopped and not gone yet, which takes no part any more. */
  @extension(
    "x-porelo-words",
    #["OFF", "STARTING", "RUNNING", "NOT_RUNNING"]
  )
  state: string;

  /** Why it does not run, in plain words for the person, never empty, Porelo's own words at its end where Porelo refused the start; the planner adds no name, no account and no path of its own. Present exactly with NOT_RUNNING. */
  why?: string;

  /** Each time the person switched it on or off, in their order; the plan's end is none of them. Of a long history the oldest entries may be dropped, as of `ran` and `acts`, so `state` alone says what holds now. */
  switches: PlanDeputySwitch[];

  /** Each time it ran, in their order. */
  ran: PlanDeputyRun[];

  /** Each answer and each report, in their order; a report of a task with several issues is one act for each. */
  acts: PlanDeputyAct[];
}

/** One time the person switched a plan's deputy. */
model PlanDeputySwitch {
  @format("date-time") at: string;

  /** True for on, false for off. */
  on: boolean;
}

/** One time a plan's deputy ran. */
model PlanDeputyRun {
  @format("date-time") since: string;

  /** Absent while it runs. */
  @format("date-time") until?: string;

  ...TaskRuntimeFacts;
}

/** One act of a plan's deputy: an answer, with `answer` alone, or a report, with `finding` and `outcome`. */
model PlanDeputyAct {
  @format("date-time") at: string;
  issue: IssueId;
  answer?: DeputyAnswerWord;
  finding?: ReportFindingWord;
  outcome?: ReportOutcome;
}

/** Throughput frozen at start, or the calibration a draft would use now. */
model PlanCalibration {
  /** The whole-estimate multiplier; 1 before enough measurements exist. */
  @minValue(0.1) @maxValue(10) factor: float64;

  @extension("x-porelo-words", #["MEASURED", "NONE"]) source: string;

  /** Finished stories and issues of no story with usable spans. */
  @minValue(0) stories: int64;

  /** Distinct ordinary plans supplying the usable spans. */
  @minValue(0) plans: int64;
}

/** One lane's answer from the plan's analysis. */
model PlanLane {
  /** The lane, as its placements name it. */
  lane: string;

  /** The most sub-agents that make sense for the lane's work; the person sets as many or fewer. */
  @minValue(0) @maxValue(8) subAgentsMost: int64;
}

/** The plan's revision the person saw. */
@extension("x-porelo-request", true)
model PlanSeen {
  ...Record<never>;
  @minValue(1) revision: int64;
}

/** Ends the plan the person saw, while it runs. */
@extension("x-porelo-request", true)
model PlanEndRequest {
  ...Record<never>;
  seen: PlanSeen;
}

/** The plan's new name and the plan's revision the person saw. */
@extension("x-porelo-request", true)
model PlanRenameRequest {
  ...Record<never>;

  /** The new name: 1 to 120 code points, not only blanks, without a control character, a line or paragraph separator or an unpaired surrogate; kept as given, blanks at its ends taken off. */
  @minLength(1) @maxLength(120) name: string;

  seen: PlanSeen;
}

/** Whether the plan's deputy is to be switched on. It carries no revision, since it sets one value whole and the plan's revision moves on by itself. */
@extension("x-porelo-request", true)
model PlanDeputyRequest {
  ...Record<never>;

  /** True switches it on, false off. */
  on: boolean;
}

/** One issue of a draft, with its story or none. */
@extension("x-porelo-request", true)
model PlanDraftIssue {
  ...Record<never>;
  issue: IssueId;

  /** The story it is chosen with, which holds it or its parent; absent for an issue of no story. */
  story?: StoryId;
}

/** The issues of a new draft, in the person's order. */
@extension("x-porelo-request", true)
model PlanDraftCreateRequest {
  ...Record<never>;
  @maxItems(500) issues: PlanDraftIssue[];
}

/** A draft's issues, in the person's order, the work modes the person chose, and the draft's revision the person saw. */
@extension("x-porelo-request", true)
model PlanDraftRequest {
  ...Record<never>;
  @maxItems(500) issues: PlanDraftIssue[];

  /** The work mode the person chose for each story and issue of no story, whole: a run left out has no choice and is ordered in the plan's default, so absent or empty clears every choice. Each run once, one the draft's issues name, with a mode among the draft answer's `offered` for it; any other is refused as InvalidSettings and nothing is written. */
  @maxItems(500) modes?: PlanDraftModeChoice[];

  seen: PlanSeen;
}

/** The work mode the person chose for one story, or one issue of no story, of a draft. */
@extension("x-porelo-request", true)
model PlanDraftModeChoice {
  ...Record<never>;

  /** The story's id, or the issue's id for an issue of no story. */
  @minLength(1) @maxLength(256) run: string;

  /** One of the modes the draft answer offers for the run. */
  @minLength(1) @maxLength(128) mode: string;
}

/** The work modes of one story, or one issue of no story, of a draft, as its order would be judged on the board as last read. */
model PlanDraftModes {
  ...Record<never>;

  /** The story's id, or the issue's id for an issue of no story. */
  run: string;

  /** The modes its work rule names, in the rule's order. */
  @minItems(1) offered: string[];

  /** The mode its release orders it in: the person's choice, else the mode a plan takes by default, the unattended mode where the rule offers it, else the rule's first. */
  chosen: string;

  /** Whether `chosen` is the person's choice; else it is the plan's default, which follows the work rules and which a window does not send back. A choice the rule no longer offers stays named, and the release is refused as InvalidSettings (400) until another is chosen. */
  picked: boolean;
}

/** What stands against an issue of a draft. */
@extension(
  "x-porelo-words",
  #[
    "NO_PLAN_FIELD",
    "NOT_ON_BOARD",
    "NOT_IN_STORY",
    "NOT_IN_BACKLOG",
    "NO_ESTIMATE",
    "DEPENDENCY_OUTSIDE",
    "HELD_BY_PLAN",
    "STORY_HELD",
    "ANALYSIS_NOT_ACCEPTED",
    "ANALYSIS_NOT_MADE"
  ]
)
scalar PlanDraftCheckKind extends string;

/** What the person may do to settle a check: take the issue it names into the draft, or leave the checked issue out. */
@extension("x-porelo-words", #["TAKE_IN", "LEAVE_OUT"])
scalar PlanDraftSettle extends string;

/** One open check of a draft. */
model PlanDraftCheck {
  kind: PlanDraftCheckKind;

  /** The draft's issue the check stands on. */
  issue: string;

  /** What the check names besides: the field for NO_PLAN_FIELD, the state for NOT_IN_BACKLOG, the story for NOT_IN_STORY, the blocker for DEPENDENCY_OUTSIDE, the plan's id for HELD_BY_PLAN and STORY_HELD, or the field's text where it is no plan's mark, the draft's analysis for ANALYSIS_NOT_ACCEPTED, why none could be made for ANALYSIS_NOT_MADE, in one line of the planner's words; absent for the others, and for ANALYSIS_NOT_MADE while no reason is kept, as after a restart of the planner. */
  names?: string;

  /** How the person may settle it in the draft, in this order; empty for a check settled outside the draft: NO_PLAN_FIELD, which the person settles by adding the text field Plan to the project's board, ANALYSIS_NOT_ACCEPTED, which the person settles by accepting the draft's analysis, and ANALYSIS_NOT_MADE, which goes once the planner made the analysis, tried again at the person's next read of the draft and at its release. */
  settles: PlanDraftSettle[];
}

/** What a draft could hold of the board, as planCandidates answers it. */
model PlanCandidates {
  /** The board's revision the answer was judged on. */
  revision: Revision;

  /** Whether the project's board has the text field Plan, which a released plan marks its issues in. Without it no draft of the project can be released, whatever `ready` says of an issue; a project kept in a local directory keeps no plans. */
  planField: boolean;

  /** The issues of the board, those of no story among them, in the board's order; with `text` only those it finds. */
  candidates: PlanCandidate[];
}

/** One issue of the board, judged as a draft that holds it alone would be. It is judged with the first story of the board that lists it; a sub-issue no story lists, with the first that lists the issue it is directly a part of; else with none. */
model PlanCandidate {
  /** The issue's id. */
  issue: string;

  /** The issue's estimate in minutes, which need not be whole; absent where it has none. */
  @minValue(0) estimate?: float64;

  /** Whether it stands in review or later, or is closed. */
  built: boolean;

  /** Whether a draft could release it together with the blockers its `reasons` name: true only where nothing else stands against it and for each blocker a DEPENDENCY_OUTSIDE names, the blocker or the issue it is a part of is itself ready, followed through that one's own blockers. A missing field Plan is left out of account; `planField` says it. */
  ready: boolean;

  /** What stands against it, in the order of the kinds; empty when nothing does. */
  reasons: PlanCandidateReason[];
}

/** One thing that stands against an issue: a draft's check, without how it is settled in a draft. NO_PLAN_FIELD, NOT_IN_STORY, ANALYSIS_NOT_ACCEPTED and ANALYSIS_NOT_MADE never come here, since they are said of a draft. NOT_ON_BOARD comes for an id that two issues of the board share: it stands once among the candidates, without an estimate, neither built nor ready. */
model PlanCandidateReason {
  /** DEPENDENCY_OUTSIDE comes once for each blocker a draft would be refused for. Picking the blocker, or the issue it is a part of, settles it, so it leaves the issue ready where one of the two is itself ready. Where neither is, the issue is not ready, and its DEPENDENCY_OUTSIDE stays among the reasons. */
  kind: PlanDraftCheckKind;

  /** What the reason names besides, as `names` of PlanDraftCheck does for its kind; absent where that names nothing. */
  names?: string;
}

/** A plan's draft with its open checks on the board as last read, and its plan placed on that board. Nothing of it runs; it is not to be acted on until the person releases it. */
model PlanDraft {
  @pattern("^[a-z0-9-]{1,64}$") id: string;

  /** The draft's name as the person gave it; absent while it has none. */
  @minLength(1) @maxLength(120) name?: string;

  /** The revision of the draft's last event; putDraft, deleteDraft and releasePlan send it back as `seen`. */
  @minValue(1) revision: int64;

  /** When the draft was made; a later change of it does not move it. */
  @format("date-time") made: string;

  /** The id of the draft's analysis, which getAnalysis answers; absent where the work rules ask for none, the draft holds no story, or none could be made, which the check ANALYSIS_NOT_MADE says. */
  draftAnalysis?: string;

  /** The draft's issues in the person's order. */
  issues: PlanDraftIssue[];

  /** The open checks, in the draft's order and per issue in the order of their kinds; empty when it may be released. */
  checks: PlanDraftCheck[];

  /** The work modes of each story and issue of no story whose order would be made, in the draft's order: none for a run whose issues a person works alone or whose order would be refused. */
  modes: PlanDraftModes[];

  /** The plan a release now would start, in state DRAFT and at the draft's revision, with its placements unless getDraft is asked without them: each open issue of the draft the board holds on its agent's lane with its forecast time, counted as ready to start whatever its open checks. One that waits on an issue outside the draft has no time and the reason BLOCKED_BY; one without an estimate is marked `unestimated`. An issue the board does not hold, or a closed one, has no placement; a draft of no issue has no story and no placement. Computed at each answer and never kept. Its bounds are the end and tokens a release proposes, from the work rules at this answer, else 12 hours and 600,000,000 tokens. */
  plan: Plan;

  release: PlanDraftRelease;
}

/** What a release of the draft has to name, as its orders would make them on the board as last read, counted by the rules the orders follow and written nowhere: the tasks proposed are `firstTasks`, `heldBack`, `laterTasks`, `deputyStarts` and `assistantStarts` together. A story whose order would be refused counts nothing. */
model PlanDraftRelease {
  ...Record<never>;

  /** The first tasks of its stories and issues of no story the planner starts from the plan's stock with no press, one task working an issue with its blockers counted once. */
  @minValue(0) @maxValue(2147483647) firstTasks: int64;

  /** The first tasks of its issues a blocker or a wait holds back until it is done. */
  @minValue(0) @maxValue(2147483647) heldBack: int64;

  /** Issues a split adds later are in none of the counts. The readings and reworks the planner's reading rounds allow each open issue an agent works, held back ones included: one reading, and a rework and a reading for each further round. */
  @minValue(0) @maxValue(2147483647) laterTasks: int64;

  /** The starts of the plan's deputy over the time the plan is to run, also while it is switched off; 0 where the work rules name no deputy. They stand in no other count. */
  @minValue(0) @maxValue(2147483647) deputyStarts: int64;

  /** The starts of the plan's assistant over the time the plan is to run; 0 where the work rules name none. They stand in no other count. */
  @minValue(0) @maxValue(2147483647) assistantStarts: int64;

  /** The repositories its tasks may start in, as PlanStock's `releaseRepositories` names them once the plan runs; absent where a task's repository cannot be told. */
  releaseRepositories?: ReleaseRepository[];

  /** Whether a task of it reads every repository of the project; present with `releaseRepositories`. */
  wholeProject?: boolean;

  /** Its issues a person works, in the draft's order: no order names them and nothing counts them, and the other issues of their stories start; each stays in the plan. */
  byPerson: string[];
}

/** Releases the draft the person saw, with the end and the bound on tokens the person read, and with the deputy switched on or off. */
@extension("x-porelo-request", true)
model PlanReleaseRequest {
  ...Record<never>;
  seen: PlanSeen;

  /** When the plan ends, later than now and at most 168 hours after now, else InvalidSettings; it is the plan's end in place of the work rules' hours. */
  @format("date-time") end: string;

  /** The most tokens the plan's tasks may use, cache reads included, in place of the work rules' bound: once they are used it starts nothing more, and tasks at work go on. */
  @minValue(1000000) @maxValue(100000000000) tokens: int64;

  /** Whether the plan starts with its deputy switched on, false where the person did not ask for one; true is refused as InvalidSettings where the work rules name no role of a deputy. */
  deputy: boolean;
}

/** What became of the order of one story, or one issue of no story, of a released plan: the offers it made, or the refusal that left it without a run. */
model PlanOrder {
  /** The story, or the issue of no story. */
  run: string;

  /** The story; absent for an issue of no story. */
  story?: StoryId;

  /** The plan's issues the order named, those that wait in its run for a blocker or a wait among them. */
  issues: string[];

  /** The offers the order made, by id; empty where it was refused, and where every issue it named waits for a blocker or a wait. */
  offers: OfferId[];

  /** The name of the refusal that left it without a run, as a problem names it; absent where it was ordered. */
  refused?: string;

  /** The planner's words for that refusal; absent where it was ordered. */
  detail?: string;
}

/** A released plan as it started, with what became of the order of each of its stories and issues of no story. */
model PlanReleased {
  plan: Plan;

  /** Each order, in the plan's order. */
  orders: PlanOrder[];
}

/** The inputs the person sets on a running plan; a member left out stays as it is. */
@extension("x-porelo-request", true)
model PlanInputsRequest {
  ...Record<never>;

  /** The plan's issues in the order the person set, each named once. */
  issueOrder?: IssueId[];

  /** The sub-agents per lane, by the lane as the placements name it, at most 4 each. A lane the plan does not know is refused. */
  subAgents?: Record<SubAgentCount>;

  /** The most tasks at work at once; an issue of a task already at work counts no further. */
  @minValue(1) wip?: int64;

  /** When the plan ends at the latest. One other than the plan's is at most 168 hours after now, else InvalidSettings. */
  @format("date-time") end?: string;

  usage?: PlanTokens;

  /** Per story, by its id, how many issues and minutes the assistant may add. */
  storyBounds?: Record<PlanStoryBound>;

  seen: PlanSeen;
}

/** One change of the inputs of a running plan by its assistant. */
@extension("x-porelo-request", true)
model PlanInputChangeRequest {
  ...Record<never>;
  change: PlanInputChange;

  /** Why, one line of words, kept in the plan's events. */
  @minLength(1) @maxLength(400) reason: string;

  seen: PlanSeen;
}

/** What changes: exactly one of the members; none or several are refused as InvalidSettings. */
@extension("x-porelo-request", true)
@JsonSchema.minProperties(1)
@JsonSchema.maxProperties(1)
model PlanInputChange {
  ...Record<never>;
  remainingEstimate?: PlanRemainingChange;
  planBlocker?: PlanBlockerChange;
  subAgents?: PlanSubAgentsChange;
  wip?: PlanWipChange;
}

/** What is left of an issue of the plan, from now on. The issue's estimate on the tracker stays. */
@extension("x-porelo-request", true)
model PlanRemainingChange {
  ...Record<never>;
  issue: IssueId;
  @minValue(1) @maxValue(100000) minutes: int64;
}

/** One more blocker of an issue, which counts in this plan alone. The tracker's blockers stay. One the issue already has in this plan or on the tracker changes nothing, and no call takes one away again. */
@extension("x-porelo-request", true)
model PlanBlockerChange {
  ...Record<never>;

  /** The issue that waits. */
  issue: IssueId;

  /** The issue it waits for. */
  blockedBy: IssueId;
}

/** How many sub-agents one lane has, at most as many as the person set for it, and none where the person set none. */
@extension("x-porelo-request", true)
model PlanSubAgentsChange {
  ...Record<never>;

  /** The lane, as the placements name it. */
  @minLength(1) @maxLength(255) lane: string;

  @maxValue(4) count: SubAgentCount;
}

/** The most tasks at work at once, at most what the person set. */
@extension("x-porelo-request", true)
model PlanWipChange {
  ...Record<never>;

  /** The limit; left out, the assistant's own goes and the person's stands again, or none where the person set none. */
  @minValue(1) count?: int64;
}

/** Splits a story of a running plan into new issues. */
@extension("x-porelo-request", true)
model PlanSplitRequest {
  ...Record<never>;

  /** The new issues, in the order they are made. */
  @minItems(1) @maxItems(100) issues: PlanSplitIssue[];

  /** Why, one line of words, kept in the plan's events. */
  @minLength(1) @maxLength(400) reason: string;

  seen: PlanSeen;
}

/** One new issue of a split. */
@extension("x-porelo-request", true)
model PlanSplitIssue {
  ...Record<never>;

  /** One line without control characters, as NewIssueRequest takes it. */
  @minLength(1) @maxLength(1000) title: string;

  /** The paragraph the issue's text opens with, as NewIssueRequest takes it. */
  @minLength(1) @maxLength(262144) mustBeTrue: string;

  /** Its estimate, which counts against the story's bound. */
  @minValue(1) @maxValue(100000) estimateMinutes: int64;

  /** The repository of the project it is made in. */
  repository: Name;
}

/** What became of a split. */
model PlanSplit {
  /** The plan's revision that holds it, the same one for the same split sent again, also where every issue was refused; absent while it is not known of an issue whether it stands, since the plan holds the split only once that is known of each. */
  @minValue(1) revision?: int64;

  /** Each issue, in the order sent. */
  issues: PlanSplitResult[];
}

/** What became of one new issue: its id where it stands, or the refusal, never both; with neither it is not known yet whether it stands, and the same call sent again tells. */
model PlanSplitResult {
  issue?: IssueId;
  refusal?: TrackerProblem;
}

/** Inputs of a running plan. In a request a member left out stands as it is; in a variant as answered it is one the plan had none of. */
@extension("x-porelo-request", true)
model PlanInputs {
  ...Record<never>;

  /** The plan's issues in the order the person set, each named once. */
  issueOrder?: IssueId[];

  /** The sub-agents per lane, by the lane's repository, at most 4 each. */
  subAgents?: Record<SubAgentCount>;

  /** The most groups at work at once. */
  @minValue(1) wip?: int64;

  /** When the plan ends at the latest. One other than the plan's is at most 168 hours after now, else InvalidSettings. */
  @format("date-time") end?: string;

  usage?: PlanTokens;

  /** Per story, by its id, how many issues and minutes the assistant may add. */
  storyBounds?: Record<PlanStoryBound>;
}

/** The inputs to weigh, a further story, and the plan's revision the caller saw. */
@extension("x-porelo-request", true)
model PlanPreviewRequest {
  ...Record<never>;
  inputs: PlanInputs;

  /** A story of the board weighed as joined to the plan; absent for none. */
  story?: StoryId;

  seen: PlanSeen;
}

/** Where a group stands. */
model PlanSpot {
  /** The lane, as the group's placement names it. */
  lane: string;

  /** The sub-lane, as the group's placement names it; absent when the agent works it itself. */
  @minLength(1) @maxLength(64) subLane?: string;

  /** When the forecast starts the group; absent where it has no start. */
  @format("date-time") start?: string;

  /** When the forecast ends the group; absent where it has no end. */
  @format("date-time") end?: string;
}

/** A group the inputs move. */
model PlanMove {
  /** The group, as its placement names it. */
  group: string;

  from: PlanSpot;
  to: PlanSpot;
}

/** A running plan as given inputs would place it; nothing of it is saved. */
model PlanPreview {
  /** The plan's revision the preview was computed at. */
  @minValue(1) revision: int64;

  /** Each story of the preview's scope, and each issue of no story it holds, with its baseline, ends and milestones. */
  ends: PlanStory[];

  /** The critical path's groups, those whose placement is `critical`, in the order they end, the one that ends last at the end. */
  critical: string[];

  /** Each group placed both in the plan and in the preview whose lane, start or end differs. */
  moved: PlanMove[];

  /** Every placement in order, only when asked for with `placements=true`. */
  placements?: PlanPlacement[];
}

/** The placements the plan's inputs give, at the plan's revision. */
model PlanPlacements {
  @minValue(1) revision: int64;
  placements: PlanPlacement[];
}

/** One page of a plan's variants, ordered by name. It holds whole variants, its JSON under 60,000 characters unless its one variant alone is longer. */
model PlanVariants {
  variants: PlanVariant[];

  /** The name to pass as `after` for the following page; absent on the last page. */
  next?: string;
}

/** A named variant of one plan: inputs the person kept, and what they gave when they were kept. It is no plan: nothing of it runs, is placed or reaches the board. */
model PlanVariant {
  @minLength(1) @maxLength(120) name: string;

  /** When it was kept. */
  @format("date-time") at: string;

  /** The plan's revision it was computed at. */
  @minValue(1) revision: int64;

  /** Every input the variant stands for; one is absent only where the plan had none. */
  inputs: PlanInputs;

  /** The estimates it was computed with, one for each issue. */
  estimates: PlanVariantEstimate[];

  /** The ends it gave, in the plan's order. */
  ends: PlanVariantEnd[];

  /** The calibration it was computed under. */
  calibration: PlanCalibration;
}

/** What a variant was computed with for one issue, in minutes. */
model PlanVariantEstimate {
  issue: IssueId;

  /** The issue's estimate; absent where it had none. */
  @minValue(0) estimate?: int64;

  /** What was left of it; absent where nothing said so. */
  @minValue(0) remaining?: int64;

  /** Where the figures came from. TRACKER: the issue's estimate on the tracker. */
  @extension("x-porelo-words", #["TRACKER"]) source: string;
}

/** The ends a variant gave one story, or one issue of no story; exactly one of `story` and `issue` is present, as in PlanStory. */
model PlanVariantEnd {
  story?: StoryId;
  issue?: IssueId;

  /** The end its estimates gave. */
  @format("date-time") endByEstimates: string;

  /** The end with every issue at its 80th percentile; absent where that was not measured. */
  @format("date-time") endWithEveryIssueAtP80?: string;
}

/** Keeps inputs of a plan as a variant. */
model PlanVariantRequest {
  ...Record<never>;

  /** The variant's name, by the rules of PlanRenameRequest's `name`. */
  @minLength(1) @maxLength(120) name: string;

  /** The inputs to keep; left out, or a member of it left out, the plan's present one. */
  inputs?: PlanInputs;

  seen: PlanSeen;
}

/** Makes a variant's inputs the plan's. */
model PlanVariantTakeRequest {
  ...Record<never>;

  /** The name of the variant to take. */
  @minLength(1) @maxLength(120) name: string;

  seen: PlanSeen;
}

/** One page of what happened under one plan from a revision on, read from the plan's events. */
model PlanReport {
  /** The revision this page starts at. */
  @minValue(1) since: int64;

  /** When the event before `since` was, or the plan's start where there is none; absent where that event is no longer kept. */
  @format("date-time") sinceAt?: string;

  /** The last revision this page covers, which markPlanRead takes; one below `since` when nothing is new. */
  @minValue(0) revision: int64;

  /** The revision the person marked as read last; absent while they never did. */
  @minValue(1) readTo?: int64;

  /** What happened, in the order of the revisions; an event of no group is left out. */
  entries: PlanReportEntry[];

  /** The revision to pass as `since` for the following page; absent on the last page. */
  @minValue(1) next?: int64;

  /** On the last page, the tokens the plan's tasks used, as Plan's `tokensUsed`; absent there wherever the figure is not known whole. */
  @minValue(0) tokensUsed?: int64;

  /** On the last page, the plan's stories and issues of no story, each with its ends and how far it is off, as getPlan answers them. */
  stories?: PlanStory[];
}

/** One event of a plan under the group the person reads it in. */
model PlanReportEntry {
  /** DECISION: what was decided. LEFT_FOR_PERSON: what waits for the person. TASK_STOPPED: a task stopped. AT_GATE: work waits at the gate. LANDED: work landed. ISSUE_CREATED: a new issue. FORECAST_MOVED: an end moved. USAGE: usage spent, or a bound reached. PLANNER_AWAY: the planner did not run. */
  @extension(
    "x-porelo-words",
    #[
      "DECISION",
      "LEFT_FOR_PERSON",
      "TASK_STOPPED",
      "AT_GATE",
      "LANDED",
      "ISSUE_CREATED",
      "FORECAST_MOVED",
      "USAGE",
      "PLANNER_AWAY"
    ]
  )
  group: string;

  event: PlanEvent;

  /** For FORECAST_MOVED the event that moved it, for TASK_STOPPED the attention raised for the same run, which says why; absent for any other group, and where that event is no longer kept. */
  cause?: PlanEvent;
}

/** Marks a plan's report as read. */
model PlanReadRequest {
  ...Record<never>;

  /** The last revision the person read, as the report's `revision` names it. */
  @minValue(1) revision: int64;
}

/** How far the person has read a plan's report. */
model PlanReadMark {
  /** The revision read last. */
  @minValue(1) readTo: int64;
}

/** Who made a change: a kind, and for a task its role and its offer, or the label its call was certified under when no offer names it; never a person's or an account's name. */
model PlanMaker {
  @extension(
    "x-porelo-words",
    #["PERSON", "DEPUTY", "ASSISTANT", "TASK", "PLANNER", "OUTSIDE"]
  )
  kind: string;

  /** The role of a task that made the change, absent when no offer names the task. */
  role?: string;

  /** The offer of a task that made the change, or its label when no offer names it. */
  task?: string;
}

/** One change of the plan. */
model PlanEvent {
  @minValue(1) revision: int64;
  @format("date-time") at: string;

  @extension(
    "x-porelo-words",
    #[
      "PLAN_STARTED",
      "PLAN_ENDED",
      "SCOPE_CHANGED",
      "BOUND_CHANGED",
      "INPUT_CHANGED",
      "PLAN_RENAMED",
      "DEPUTY_SWITCHED_ON",
      "DEPUTY_SWITCHED_OFF",
      "DRAFT_CHANGED",
      "RUN_ORDERED",
      "PLACED",
      "REVIEW_REACHED",
      "TASK_STARTED",
      "TASK_ENDED",
      "TASK_STOPPED",
      "WORK_AT_GATE",
      "WORK_LANDED",
      "ISSUE_MOVED",
      "ISSUE_CREATED",
      "ATTENTION_RAISED",
      "ATTENTION_ANSWERED",
      "ATTENTION_LEFT",
      "PLAN_HELD",
      "PLAN_RESUMED",
      "USAGE_REACHED",
      "PLANNER_AWAY"
    ]
  )
  kind: string;

  maker: PlanMaker;
  reason: PlanReason;

  /** The work rule or right the change was made under, where one applies. */
  rule?: string;

  /** What the change is about, by its id. */
  subject: string;

  /** What changed, as members of strings. */
  change: Record<string>;
}

/** One page of the plan's events. */
model PlanEvents {
  events: PlanEvent[];

  /** The revision to pass as `since` for the following page; absent on the last page. */
  @minValue(1) next?: int64;
}

enum LogLevel {
  ERROR,
  WARN,
  INFO,
  DEBUG,
}

enum Size {
  XS,
  S,
  M,
  L,
  XL,
}

enum IdeaWorker {
  Agent,
  Manual,
}

enum PassOverReason {
  NEXT_STEP_UNAVAILABLE,
  SAVE_REFUSED,
  STOPPED,
  FAILED,
  STOPPED_ON_REPORT,
}

enum TaskEndKind {
  PUSHES_WORK,
  REPORTS_FINDINGS,
  GIVES_POINTS,
  HANDS_BACK_RESULT,
}

enum TaskWorkspace {
  own,
  foreign,
  readOnly,
  allRepositories,
  none,
}

enum TaskEventKind {
  STARTED,
  ENDED,
  STOPPED,
  LANDED,
  REFUSED,
}

enum TaskOutcome {
  DONE,
  BLOCKED,
  FAILED,
}

enum ReadingChoice {
  REVIEW_ANYWAY,
  ONE_MORE_ROUND,
  REWORK,
}

enum StageResultKind {
  READINESS,
}

enum StageResultLack {
  PLAN,
  SIZE,
  BLOCKERS,
}

enum AnalysisAnswerKind {
  ACCEPT,
  REJECT,
  DISCUSS,
}

@extension(
  "x-porelo-words",
  #[
    "push",
    "reply",
    "openThreads",
    "resolveThreads",
    "start",
    "stop",
    "done",
    "report",
    "reject"
  ]
)
scalar RightName extends string;

@extension(
  "x-porelo-words",
  #["JOINED", "TASK_STARTED", "WORK_AT_GATE", "WORK_LANDED", "BUILT"]
)
scalar PlanMilestone extends string;

enum StoryFilter {
  none,
}

@extension("x-porelo-request", true)
model ParagraphEdit {
  ...Record<never>;

  /** The whole loose paragraph as getIssueParts gives it, without its final line ending. */
  @minLength(1) @maxLength(262144) text: string;

  /** One paragraph without a lead or heading, or null to remove it with its separating blank line. */
  @minLength(1) @maxLength(262144) now: string | null;
}

@extension("x-porelo-request", true)
model OwnSectionEdit {
  ...Record<never>;

  /** The heading's text after the two hashes: one line without control characters or #, with no space at either end. It is none of a part's, nor Also needs, nor Attachments. */
  @minLength(1) @maxLength(120) heading: string;

  /** A new heading for this existing section, renamed in place. It must be absent from the body and from the other section entries, and must not be a part's heading, Also needs or Attachments. Requires a non-null text. Its text follows the same one-line rules as heading. */
  @minLength(1) @maxLength(120) as?: string;

  /** The section's text without its heading, or null to remove the section. */
  @minLength(1) @maxLength(262144) text: string | null;
}

model AnalysisChange {
  ...Record<never>;
  @minValue(2) revision: int64;
  line: string;
}

model AnalysisChoice {
  ...Record<never>;
  id: string;
  text: string;
  line: string;
  recommended: boolean;
}

@minLength(1)
@maxLength(1000)
scalar ItemTitle extends string;

@pattern("^[A-Za-z][A-Za-z0-9 _-]{0,63}$")
scalar StateName extends string;

@format("uuid")
scalar OfferId extends string;

/** The issue as a commit message names it so that its tracker finds it, the tracker's `mention`, such as `shop/web#502`: one line of printable ASCII without white space, no `-` first and no `..`, at most 200 characters. */
@pattern("^(?!-)(?!.*\\.\\.)[!-~]{1,200}$")
scalar TrackerIssue extends string;

/** One line that is not blank, at most 64 characters. */
@minLength(1)
@maxLength(64)
@pattern("^(?=[\\s\\S]*\\S)[^\\u0000-\\u001F\\u007F-\\u009F\\u2028\\u2029]+$")
scalar PhaseName extends string;

@maxLength(500)
scalar RefusalValue extends string;

@maxLength(1000)
scalar FaultText extends string;

@minValue(1)
scalar TokenCount extends int64;

@minValue(0)
scalar SubAgentCount extends int64;

@minLength(1)
@maxLength(200)
scalar SelectedWord extends string;

@minLength(1)
@maxLength(100)
scalar SearchWord extends string;

/** The planner's mark of one state of an item or a task, opaque to the caller, which sends it back as read. A new start, report or refusal gives a new one. */
@minLength(1)
@maxLength(128)
scalar DeputyMark extends string;

/** What a deputy may answer an item with. RETRY_START: the refused start is tried again. OFFER_REWORK: the rework is offered again; after ROUND_LIMIT it grants exactly one more reading. RETURN_TO_WORKING: the issue stands in its last working state still, and its work there is offered again; after UNPUSHED the same task goes on with the work it left, with every issue it worked, and after FAILED too the same task goes on where it left commits. LEAVE: the item is left to the person. A request holds it, so it is a closed list here. */
enum DeputyAnswer {
  RETRY_START,
  OFFER_REWORK,
  RETURN_TO_WORKING,
  LEAVE,
}

/** A DeputyAnswer as the planner's answers name it, or one a later planner adds. */
@extension("x-porelo-words", #["RETRY_START", "OFFER_REWORK", "RETURN_TO_WORKING", "LEAVE"])
scalar DeputyAnswerWord extends string;

/** What a deputy reports a task for. STALLED and ROUNDS_EXCEEDED are checked against the plan's watch. RULE_BROKEN is a work rule no measure tells and stands on the deputy's word. A request holds it, so it is a closed list here. */
enum ReportFinding {
  STALLED,
  ROUNDS_EXCEEDED,
  RULE_BROKEN,
}

/** A ReportFinding as the planner's answers name it, or one a later planner adds. */
@extension("x-porelo-words", #["STALLED", "ROUNDS_EXCEEDED", "RULE_BROKEN"])
scalar ReportFindingWord extends string;

/** What became of a report. STOPPED: the task is stopped and its issues ask the person. PERSON_ASKED: this answer stops no task, either because the plan's stops of this hour are used up and the task works on, or because its stop is still pending or held; its issues ask the person. */
@extension("x-porelo-words", #["STOPPED", "PERSON_ASKED"])
scalar ReportOutcome extends string;

/** The versions an answer is checked against, as getPlanWork gave them. */
@extension("x-porelo-request", true)
model NeedVersions {
  ...Record<never>;

  /** The issue's own version. */
  issue: Version;

  /** The item's mark. */
  item: DeputyMark;
}

/** One issue that asks the person, with what the plan's deputy may do about it. An analysis is no item here: only the person answers one. */
model PlanWorkNeed {
  issue: IssueId;
  story: StoryId;

  /** The reason the board gives the issue, the values of an issue's `attention`. */
  @extension(
    "x-porelo-words",
    #[
      "BLOCKING_FINDINGS",
      "ROUND_LIMIT",
      "UNPUSHED",
      "NOTHING_PUSHED",
      "FAILED",
      "BLOCKED",
      "STOPPED",
      "INVALID_FINDINGS",
      "SAVE_REFUSED",
      "NEXT_STEP_UNAVAILABLE",
      "PLACE_CHANGED",
      "REJECTED_WITHOUT_POINTS",
      "REVIEW_ROUNDS_USED",
      "PLACE_UNREADABLE",
      "START_REFUSED",
      "STOP_HELD",
      "NO_CERTIFIED_KEY",
      "NOT_RELEASED",
      "RESULT_WAITS",
      "PLACE_CLOSED",
      "MERGED_OTHER_HEAD",
      "STOPPED_ON_REPORT"
    ]
  )
  reason: string;

  /** When the last task that worked the issue ended, else when its run started. */
  since: string;

  /** What an answer sends back as `seen`. */
  versions: NeedVersions;

  /** The answers the deputy may give now, each once; empty for an item only the person answers. One used up for this issue is left out. */
  deputyAnswers: DeputyAnswerWord[];

  /** The `startRefusal` a PlanWorkIssue gives for this issue in the plan's own run, present exactly when that one is, so with START_REFUSED always. With START_REFUSED or PLACE_CHANGED it is what Porelo refused the issue's start with, with STOP_HELD the stop Porelo refused, and with NEXT_STEP_UNAVAILABLE why the planner did not make the issue's last start. Its `name`, `parameters` and `detail` name the cause; a caller that answers the item reads it first. */
  startRefusal?: TaskRefusal;
}

/** One plan's running work. */
model PlanRunningWork {
  /** The plan's revision the answer was read at. */
  @minValue(1) revision: int64;

  /** The plan's runs, as getProjectWork gives them. */
  runs: ProjectWorkRun[];

  /** The items of the plan's own issues, by story and issue. */
  needsYou: PlanWorkNeed[];
}

/** One finding of the plan's watch. */
model WatchFinding {
  /** STALLED: no sign of work for longer than the estimate times the factor. ROUNDS_EXCEEDED: the reading rounds are used up. STARTS_REFUSED: a start was refused as often as the bound says. */
  @extension("x-porelo-words", #["STALLED", "ROUNDS_EXCEEDED", "STARTS_REFUSED"])
  finding: string;

  issue: IssueId;

  /** The task at work it is about; absent where none is, always for STARTS_REFUSED. */
  task?: TaskLabel;

  /** What was counted: minutes without a sign of work, rounds or refused starts. */
  @minValue(0) measured: int64;

  /** The bound it passed or reached, in the same unit. */
  @minValue(1) bound: int64;
}

/** One task of the plan at work. */
model WatchedTask {
  task: TaskLabel;
  issues: IssueId[];

  /** The last sign of its work, as the planner knows it. */
  @format("date-time") lastSign: string;

  /** Whether STALLED cannot be told of the task, as an issue of it has no estimate. */
  noEstimate: boolean;

  /** What a report of this task sends back as `seen`. */
  mark: DeputyMark;
}

/** What the plan's watch sees now. */
model PlanWatch {
  /** When it was computed. */
  @format("date-time") at: string;

  /** The plan's tasks at work, its deputy and its assistant left out. */
  tasks: WatchedTask[];

  findings: WatchFinding[];
}

/** An answer to one item. */
@extension("x-porelo-request", true)
model NeedAnswerRequest {
  ...Record<never>;
  answer: DeputyAnswer;

  /** Why, one line of words, kept in the plan's events. */
  @minLength(1) @maxLength(400) reason: string;

  seen: NeedVersions;
}

/** What became of an answer. */
model NeedAnswered {
  issue: IssueId;
  answer: DeputyAnswerWord;

  /** The plan's revision that holds it; the same one for the same answer sent again. */
  @minValue(1) revision: int64;
}

/** A report of a task that stalls or breaks a rule. */
@extension("x-porelo-request", true)
model TaskReportRequest {
  ...Record<never>;
  finding: ReportFinding;

  /** The work rule's name, with RULE_BROKEN alone, where it is required. */
  @minLength(1) @maxLength(128) rule?: string;

  /** Why, one line of words, kept in the plan's events. */
  @minLength(1) @maxLength(400) reason: string;

  /** The task's mark, as getPlanWatch gave it. */
  seen: DeputyMark;
}

/** What became of a report. */
model TaskReported {
  task: TaskLabel;
  outcome: ReportOutcome;

  /** The plan's revision that holds it; the same one for the same report sent again. */
  @minValue(1) revision: int64;
}

/** Answers on tasks.sock alone the 32 random bytes of this start of the planner, not secret and unsigned, whose SHA-256 closes a task's signature. Only GET on the raw path /run, without a query, is exempt from the task's signature there; over planner.sock it answers 404. */
@tag("service")
@extension(
  "x-mcp",
  "false the run's bytes, which a task's signature names; asked by the task's own signer, not as a tool"
)
@returnsDoc("The run's 32 bytes.")
@useAuth(NoAuth)
@route("/run")
@get
@summary("The planner's run")
op getRun():
  | {
      @header contentType: "application/octet-stream";
      @body body: RunBytes;
    }
  | Responses.AskedByThePerson;

/** Answers UP while the planner serves calls, with the planner's version, the commit it was built from, whether porelod answers the planner, from the state of its connection, and where its log lies. */
@tag("service")
@extension("x-mcp", "false the health of the process, for its starter")
@returnsDoc("The planner serves calls.")
@route("/health")
@get
@summary("Health")
op getHealth(): Health | Responses.Unauthorized | Responses.NotForAgents;

/** Answers the level of the planner's own log in force. Where the log lies is the health answer's `log` field. */
@tag("service")
@extension("x-mcp", "false the planner's own log is the person's to read")
@returnsDoc("The level in force.")
@route("/log/level")
@get
@summary("The log's level")
op getLogLevel(): Level | Responses.Unauthorized | Responses.NotForAgents;

/** Sets the level of the planner's own log at once and keeps it, so it holds from the next start too. The planner's log takes only its own lines; a library's stay out of it at every level. */
@tag("service")
@extension("x-mcp", "false the planner's own log is the person's to set")
@returnsDoc("The level now in force.")
@route("/log/level")
@put
@summary("Set the log's level")
op putLogLevel(@body body: Level):
  | Level
  | Responses.InvalidLevel
  | Responses.Unauthorized
  | Responses.NotForAgents;

@doc("Only in the mock mode (`porelo-planner --mock`), for the window's tests: forgets every project the mock board was opened for, with the moves saved into its own copy of the mock board, so a project asked for again is served the mock board at `mock@1` and each test starts alike. Outside the mock mode a POST here answers 404, as for a path that does not exist.")
@tag("service")
@extension("x-mcp", "false the mock mode, for the window's tests")
@returnsDoc("The mock board is as it was at the start.")
@route("/mock/reset")
@post
@summary("Restore the mock board")
op resetMock():
  | {
      @statusCode _: 204;
    }
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NotInMockMode;

/** Only in the mock mode (`porelo-planner --mock`), for the window's tests: gives the project a run whose pushed work waits at its author's gate push, with a reviewer offered there, as the planner's own flow makes it on the mock board as first served. The project's work then holds that run alone, in place of any run it held, and its `starts` the reviewer, by its role's name and parts and with the gate push as its place; the mock board itself is left as it is, and a reset forgets the run. Outside the mock mode a POST here answers 404, as for a path that does not exist. */
@tag("service")
@extension("x-mcp", "false the mock mode, for the window's tests")
@returnsDoc("The project's work holds the reviewer offered.")
@route("/mock/projects/{project}/reviewer")
@post
@summary("Offer a reviewer on the mock board")
op offerMockReviewer(...Parameters.Project):
  | {
      @statusCode _: 204;
    }
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NotInMockMode;

/** Only in the mock mode (`porelo-planner --mock`), for the window's tests: gives the project one held save of the window's own, which `GET /projects/{project}/saves` then carries: it would change the priority of an issue of the mock board, and was tried three times, the last held with the forge's answer and its request id. A resend writes it as written whole and a drop removes it, each writing nothing to the mock board; a reset forgets it. Outside the mock mode a POST here answers 404, as for a path that does not exist. */
@tag("service")
@extension("x-mcp", "false the mock mode, for the window's tests")
@returnsDoc("The project's board carries the held save.")
@route("/mock/projects/{project}/held")
@post
@summary("Hold a save on the mock board")
op holdMockSave(
  ...Parameters.Project,

  /** Also five saves to look at the held saves by: one whose details are a long table, the blockers of eight issues refused as changed on the forge, a text refused as not savable for its own words, which can only be dropped, one that would move an issue in Review back to Implementing, its state change told with `movesBack`, beside a priority not written yet, a move whose answer was lost, told as UNKNOWN, and a new issue two items read like, told as HELD with its `matches`. */
  @query(#{ explode: true }) review?: boolean = false,
):
  | {
      @statusCode _: 204;
    }
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NotInMockMode;

/** Answers every project Porelo lists for the person on this computer, in Porelo's order. The planner plans a project of this computer on its own, with no window: it opens it and follows it. A project planned here answers its state, `open`, `opening` while it is read or tried again, `unreadable` when its repository cannot be read as a project's, or `vaultLocked` while its open waits for the person's vault, and, once open, its open analyses in `analyses` and its `needsYou` count of the items that ask the person, analyses among them, and of its held saves, the length of getProjectWork's needsYou and plansOverBound, one for each of its planStocks with `needsYou`, plus the number of lines listHeldSaves answers, read from the work record, the last look at what to start and the outbox with no board read. A project another host carries answers `elsewhere` and `host`, the name Porelo's list gives that host, and no count. A project whose host Porelo has not said yet answers `unknown` and no count and is not planned until it has. A project this computer carries that Porelo lists without a repository, whatever its name, answers `noRepository` and no count: it needs a repository, so it is not planned, opened or tried again until Porelo names one. Until Porelo first answers the planner answers ProjectsNotAnswered (503), so that a person with no project is told from a list not read yet; once it has, a later silence of Porelo keeps the last list, and nothing is closed. The answer carries an `ETag` of its rows; a request whose `If-None-Match` names it answers 304 with no body. The mock mode lists three projects of its own: one open, one elsewhere, one unknown. */
@tag("service")
@extension(
  "x-mcp",
  "false the person's own list of projects, for the window's switcher"
)
@returnsDoc("The projects.")
@route("/projects")
@get
@summary("The person's projects")
op getProjects(
  /** The `ETag` of the list the caller already holds. */
  @header(#{ name: "If-None-Match" }) `If-None-Match`?: string,
):
  | {
      /** A tag of the rows, equal while no row changes. */
      @header(#{ name: "ETag" }) ETag?: string;

      @body body: ProjectRow[];
    }
  | Responses.ProjectsUnchanged
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.ProjectsNotAnswered;

/** Answers the project's states, phases, the faults found reading its workflow and board, and where its stories and issues are kept. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The project's workflow at the given revision.")
@route("/projects/{project}/workflow")
@get
@summary("Read the workflow")
op getWorkflow(...Parameters.Project):
  | Workflow
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.ItemsDirectoryRefused
  | Responses.StoreRefused
  | Responses.BoardLoading
  | Responses.Unreachable;

/** Streams the project's board as Server-Sent Events: event `board`, its `id` the board's revision and its `data` one `Board` object, first on each connection as implicit frame 0. Each later changed answer is event `change`, its `id` the new revision and its `data` one `BoardDelta`, taken against the last answer sent on this connection. Saves, polls and `refresh` publish the current board. An identical answer sends no event. A comment line `: keep-alive` comes every 15 s while nothing changes; a reader that falls behind gets one delta covering every skipped frame. Only sent board changes count as a `change`'s frames; work events, saves events, load events and comments do not count. Event `work`, its `id` the board's revision and its `data` one `WorkFrame`, tells the runs beside the board: each story's recorded run, each issue's work, the running plan, this computer's installation and `rules`, a digest of the work rules. It has frames of its own, and the event of the board may come before the `work` that shows a run's answer to the same save. The first follows the first `board` on each connection and carries every story with a run and every issue with work; a later one carries only what changed. A change of a run alone, or of the work rules, sends `work` and no `change`. After each event that names a new board revision, an event `work` that names the same revision follows, also when no run changed and when the work record cannot be read; with no run changed it carries no stories or issues. So a reader joins the work it holds to its board only while both name one revision, and until then shows the work as that of an older board. A `board` sent whole again at the revision held leaves the work held as it is. While the work record cannot be read, `work` carries `unavailable` with the reason instead, and the board's events go on. A read that ends with `work` alone is told by `load` `{"state": "done"}`. A reconnect, with `Last-Event-ID` or without, gets the current whole board first. An unknown project is refused before the stream starts. Event `saves`, with `data` `{"count": n}`, follows the first `board` on every connection and comes again whenever the held-save list changes: a save is held, resent, dropped or settled against the board, including a change whose count stays the same; a later one comes before the `change` of the same frame, so a save that leaves `pendingSaves` held is told first. The count is the number of lines `GET /projects/{project}/saves` answers; the window reads that list on each `saves` event. While the store reads the board, whole or by a look, event `load` tells the read's progress at least every 5 s, its `data` `{"state": "reading", "since", "read", "total", "lastRead", "from", "kind", "waitsFor"}`. `kind` is `whole` (also when it is absent) for a read of the whole board, item by item, a `refresh` told so from the moment it is asked, even while it waits behind a look; or `look` for a look at the board's item list for what changed since the board held, whose `read` counts the items its list showed so far and whose `total` is the larger of the items the board holds and those listed so far. `waitsFor` is `save` while the read told waits for the project a save or comment of the planner holds, and absent otherwise. A reader ignores a `kind` or `waitsFor` it does not know: an unknown `kind` counts as `whole`, an unknown `waitsFor` as absent. A read ends with its `board` or `change`, with `load` `{"state": "done"}` when it changed nothing, or with `load` `{"state": "failed", "problem", "failure", "parameters"}`: before the first board this ends the stream, after it the stream stays and the board held stands. A local project's kept directory the planner can no longer use fails its read with problem ItemsDirectoryRefused, `failure` its phrase and `parameters` naming the directory as that refusal does, only when it is an ItemsDirectory; no board is read meanwhile, from the default directory neither. While the Porelo-Vault the planner takes the forge token from is locked, event `load` `{"state": "vaultLocked"}` tells it once when it is found locked and again on each new connection after its board; the stream stays, the board held stands, and its `vaultLocked` is true. The planner asks the vault again by itself, at most every 30 s, scaled by its limits; once open, it reads the board again and sends it as a `change` with `vaultLocked` false. Event `analysis`, its `data` one `Analysis` as getAnalysis answers it, comes for each analysis of the project whenever it changes: made, started, a result read, an answer, a revision, a bound reached, the task of an agent ended, extended, analyzed again, each step of its acceptance (`accepting`), accepted or ended, and where a new board changes what it answers (`changed`, `notAnalyzed`, `movesTo`), but not for its `release.until` alone, which may follow the clock; it follows the first `board` once for each analysis neither accepted nor ended, has no frames of its own and does not count as a `change`'s frame. */
@tag("service")
@extension("x-mcp", "false the changes stream, which the window follows")
@returnsDoc("The stream's first board data is a `Board`; subsequent change data is a `BoardDelta`; work data is a `WorkFrame`; load data tells read progress.")
@route("/projects/{project}/events")
@get
@summary("Follow the board's changes")
op getEvents(
  ...Parameters.Project,

  /** The last event id the window saw; the current board comes first in any case. */
  @header(#{ name: "Last-Event-ID" }) `Last-Event-ID`?: string,
):
  | {
      @header contentType: "text/event-stream";
      @body body: string;
    }
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchProject
  | Responses.ItemsDirectoryRefused
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Reads the project at once instead of waiting for the next poll. For a project kept in a local directory, the directory is read and a new revision reaches every stream of the project before this call answers. For a project a tracker keeps through an adapter, it answers at once, before its first board too, and the read's board follows on the stream, with `load` events while the read runs and a failed `load` when it fails; the warnings of its repositories' labels follow once the labels are read. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The revision after the read for a project kept in a local directory; the revision held when the read began for a project a tracker keeps through an adapter, null while it holds no board yet.")
@route("/projects/{project}/refresh")
@post
@summary("Read the repositories now")
op refreshProject(...Parameters.Project):
  | Refreshed
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.ItemsDirectoryRefused
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Reads one issue, or one story with its issues, from the tracker before it answers, so a change made there by hand shows without a read of the whole project. The item is laid onto the board held and answered as getIssue or getStory answers it, with the board's revision; every stream of the project is told the board, also when an item found gone answers NoSuchIssue. It waits for the tracker: a few seconds for one item, and a whole read when no board is held yet or the project's files changed, within the time an agent's POST waits. An item the board does not hold, or the tracker no longer holds, answers NoSuchIssue; a project kept in a local directory, and the mock mode, answer NotOffered, since refreshProject reads them whole. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The item as the tracker holds it now, at the board's revision.")
@route("/projects/{project}/items/{item}/refresh")
@post
@summary("Read one issue or story anew")
op refreshItem(...Parameters.Project, ...Parameters.Item):
  | ItemRefreshed
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchIssue
  | Responses.NotOffered
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Answers the project's stories currently closed as completed, ordered by closedAt ascending and then id. The after day is excluded in UTC: only close times on or after the next day's midnight are included. A reopened story or one closed as not planned is excluded, even if it was completed before. The selection uses one snapshot of the store's last refresh; refreshProject reads it anew. Archived GitHub stories are included, although the ordinary board hides them. Local directory and Git stores expose no close times and answer NotOffered, even for an empty board. Any store whose completed stories have unknown close times also answers NotOffered instead of an incomplete list. A link is null when the store knows none. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("All matching stories, each with its completion time.")
@route("/projects/{project}/stories/finished")
@get
@summary("List stories completed after a day")
op listFinishedStories(
  ...Parameters.Project,

  /** The excluded UTC day, as yyyy-mm-dd; exactly one valid calendar date is required. */
  @format("date")
  @pattern("^\\d{4}-\\d{2}-\\d{2}$")
  @query(#{ explode: true })
  after: string,
):
  | Body<FinishedStory[]>
  | Responses.InvalidDay
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.NotOffered
  | Responses.StoreRefused
  | Responses.Unreachable;

/** Answers a page of the project's stories with all their issues, without descriptions. State and priority select the story's own fields; repository selects a story when any of its issues is of that repository. Values within a filter are alternatives; different filters must all match. Follow next until null, keeping the same filters. Each page is read from the board current then: a cursor stays valid when the board's revision moved between pages, so a story that moved meanwhile may be skipped or answered twice. The window takes its board from the changes stream and pages nothing here. The revision identifies store content. Pages contain at most 60,000 JSON characters including their envelope, except an indivisible item larger than that bound, which is answered alone. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The stories at the given revision, without their descriptions.")
@route("/projects/{project}/stories")
@get
@summary("List the stories")
op listStories(
  ...Parameters.Project,
  ...Parameters.PageLimit,
  ...Parameters.PageAfter,
  ...Parameters.ReadState,
  ...Parameters.ReadRepository,
  ...Parameters.ReadPriority,
):
  | StoryList
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.PageConflict
  | Responses.PageTooLarge
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Makes a story in the project's own repository in one of two ways, told apart by the body's members. A StoryRequest saves an idea a person, or an agent acting for them, wrote: one story in the workflow's first state and an issue in that state in each repository the idea names, or the story alone when it names none, in one save; it changes no item that stands, so its `seen` may be empty and is not checked. The idea is checked against the idea format before anything is saved, and a malformed idea makes nothing (IdeaRefused). A save that stops after a part of it stands answers PartlySaved, naming the repositories that hold their part. A StoryFromIssuesRequest makes a story over issues that stand on the board: each must be an open issue of the workflow and no sub-issue of another issue, and is refused otherwise, each refused id named in the IdeaRefused answer; a story priority below the highest priority of those open issues is refused the same way, as a fault on `story.priority` naming the issue. An issue another story holds leaves that story in the same save, as setStoryIssues moves it, and the story it leaves stays, if need be without issues, while an issue another story holds only under Also needs in its body is refused, since this call never changes that body; work at the issue refuses nothing, as setStoryIssues says. The issues become the story's issues in the order named and keep their own fields, and the story's state follows theirs. Every issue named is a target: it is checked against the version `seen` holds for it, read again from the tracker where the store keeps one, before anything is written; an issue changed since is ItemChanged, one without a version BasisIncomplete, and one hung under another parent there is IssueInStory, with nothing made. The story's body ends in a hidden HTML comment marking the request, a digest of its title, gain, test and the issues named. A save that stops after the story was made answers PartlySaved; after reading the board again, the same story and issues sent with the versions the new board shows, the story the earlier attempt made among them, finish it: the story carrying that request's mark, made by the same person within a day and holding no issue but those named, is taken, never made twice, an issue it already holds is not linked again, and it keeps the priority it holds. A story a person made, or one another request made, is never taken. A store that makes no story from issues that stand answers NotOffered before the body is checked. The JSON body is at most 1056672 bytes. The changes stream announces the new board as it does after any save. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The story is saved, with its issues.")
@route("/projects/{project}/stories")
@post
@summary("Make a story with new issues or none, or from issues that stand")
op createStory(
  ...Parameters.Project,
  @body body: StoryRequest | StoryFromIssuesRequest,
):
  | (CreatedResponse & StoryAdded)
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.EditConflict
  | Responses.IdeaRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Answers one story with its issues and its description. An id two stories share answers NoSuchStory, since no one story is meant. The id of an issue answers NoSuchStory, whatever works it; `getStoryWork` answers a run of an issue of no story, and `getIssue` the issue. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The story at the given revision.")
@route("/projects/{project}/stories/{story}")
@get
@summary("Read one story")
op getStory(...Parameters.Project, ...Parameters.Story):
  | StoryReply
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchStory
  | Responses.ItemsDirectoryRefused
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Answers exactly the issues of one story. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The story's issues at the given revision.")
@route("/projects/{project}/stories/{story}/issues")
@get
@summary("List a story's issues")
op listStoryIssues(...Parameters.Project, ...Parameters.Story):
  | IssueList
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchStory
  | Responses.ItemsDirectoryRefused
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Writes the story's whole issue list, in its order, checked against the versions `seen` holds for the story and for every issue hung in or taken out, whose parent changes: an issue taken out is no longer the story's, an issue hung in becomes the story's, and the order is the one sent. Each issue is named once and is one of the board's; an issue that is a sub-issue of another issue is refused (EditNotAllowed). An issue hung in that another story holds moves: it leaves that story's list and joins this one in the same save, all or none, both stories checked against the versions `seen` holds for them; on GitHub the sub-issue moves from one parent to the other, and the story it leaves stays, if need be without issues. An issue another story holds only under Also needs in its body is refused, since this call never changes that body. A list is refused (EditNotAllowed) for a story the board shows only in part, since a list written whole would drop the issue not shown, and a list that hangs in or takes out an issue a warning holds back; one kept in the list may be reordered. Work at an issue refuses nothing: it may be taken out or hung into another story all the same. On GitHub an issue becomes the story's sub-issue, and one the story's body names under Also needs keeps its place after the sub-issues and is not taken out by this call. An issue hung in that has a higher priority than the story's raises the story to it in the same save, while the issue is open and before review; a story the planner cannot set refuses the call (MoveNotAllowed). A list equal to the story's saves nothing and answers the current revision. The JSON body is at most 1056672 bytes. The changes stream announces the new board as it does after any save. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The list is saved, or was the story's already.")
@route("/projects/{project}/stories/{story}/issues")
@put
@summary("Set a story's issues")
op setStoryIssues(
  ...Parameters.Project,
  ...Parameters.Story,
  @body body: StoryIssuesRequest,
):
  | EditSaved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchItem
  | Responses.EditConflict
  | Responses.EditRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Writes the story's title and its parts, the first paragraph saying what it covers, What must be true, What a user gains, The test, Plan, Acceptance, Open questions and To be checked, and the sections under a heading of the person's own, every other byte of its text as it was. A member left out stays as it is; null removes the part with its lead or heading, and the title, what the story covers and What must be true are never removed. What the story covers stands first and What must be true of one paragraph after it, before What a user gains and The test; What must be true of several paragraphs stands as the section What must be true above every other section, after The test, and the form not written is taken out. The member sections names each section of the person's own by its heading: a text replaces it, null removes it with its heading, and a heading the story lacks is added after its last line, in the order named. An optional as renames an existing section's heading in place; its new heading must not already stand in the body, conflict with another entry or be a part's heading, Also needs or Attachments. Also needs (the story's issues, set through its issues), Attachments (changed through attachFile and removeAttachment), the other headings of a part and the fields are not written by this call; a member naming them, or a section whose heading is one of a part's, is refused (EditNotAllowed), and a body naming nothing is refused. A heading that stands twice in the story is refused when a section names it, with its lines, and nothing is written. The member labels sets the item's topic labels (TopicLabels, the seven topics and the platforms windows and macos): a label outside them that the item carries stays, and a name outside them is refused (LabelNotAllowed) before anything is written. On GitHub the item is read back after the write, since GitHub drops labels without an error for an account that may not set them; labels it carries other than every label sent - the topic labels asked and those of the person's own it carried - are refused (LabelsNotKept, naming the repository and the item), never answered as saved, while what else the edit wrote stands and the changes stream announces it. GitHub matches a label's name in any case, so a label it carries as Tests is the topic label tests: it counts as carried, is taken off when left out, and is never sent beside tests. A topic label the repository lacks is created by GitHub for the write in its own grey without a description and stays so: the next Refresh shows it as differing in the repository's warning, whose Labels correction sets it right. A text and labels equal to the item's save nothing and answer the current revision. The edit is checked against the version `seen` holds for the item, and on GitHub the item is read again right before the write and the edit refused (ItemChanged, naming the item) when a person changed it since; GitHub takes no condition on an issue's update, so a change made in the one round trip between that read and the write is overwritten, and stays in GitHub's own history of the item. A part whose text holds a line Markdown reads as a heading of the first or second level, a lead of another leading part, a blank line in a leading part, a code block, an HTML comment, a pre or a details block left open, or a text that would grow the body past what the tracker takes, is refused (EditNotAllowed) before anything is written; so is a body whose sections cannot be told apart for certain, with the first thing to repair. The JSON body is at most 1056672 bytes. The changes stream announces the new board as it does after any save. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The text is saved, or held it already.")
@route("/projects/{project}/stories/{story}/text")
@put
@summary("Set a story's title and text")
op setStoryText(
  ...Parameters.Project,
  ...Parameters.Story,
  @body body: StoryTextRequest,
):
  | EditSaved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchStory
  | Responses.EditConflict
  | Responses.EditRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Answers what the project's `project.yml` still lacks for the person's assistant, so a window shows the lines before the person writes a word, in `last` what became of the newest offer of one, and in `preAnalysisWords` the words the project gives for a story's pre-analysis. startAssistant checks the lines again. Reads the project's file and Porelo's answer to it, and records, starts and writes nothing. Where either cannot be read it answers ViewUnavailable with the view `assistant`, never an empty list. */
@tag("plan")
@extension("x-mcp", "false what the window shows the person before the start of their assistant")
@returnsDoc("The lines the project's file lacks, none when it lacks nothing, and what became of the newest offer.")
@route("/projects/{project}/assistant")
@get
@summary("Read what the project file lacks for the assistant, and its last start")
op getAssistantStart(...Parameters.Project):
  | AssistantStart
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchProject
  | Responses.RecordUnavailable;

/** Records and starts the person's assistant: one task that talks with the person in its terminal, reads the board and changes it for them. It is another task than a plan's assistant, and holds none of the rights of one. Its kind is assistant, with no role, no repository, no issues and no `rights`, mode AGENT, and as agent and model the person's choice, else the first agent and model of the first sound work rule whose names are 1 to 128 UTF-16 code units; it names no result file. It is started with every repository of the project read only. The planner gives it these operations as its tools and no other, whatever the work rules say: getOutline, searchItems, listIssues, getIssueParts, getStory and getWorkflow to read, applyBoardChange, createStory, setStoryText, moveIssues and comment to write. The project's file has to release them: where it does not, the call is refused as ProjectFileLacks with the lines it lacks, before anything is recorded. What the assistant alone may do with them is said at the head of this contract; that it asks the person before it moves, closes or comments is its brief's, and the planner cannot check it. The planner starts the task itself through Porelo's Start, with the offer as callerKey, again by itself only while it waits, and answers what became of it in `start` (see StartedTask; a locked vault, held starts, no certified key, an agent not signed in and one Porelo does not offer are named there). With `story`, a story without issues, or only with issues closed as not planned, the assistant is for that story's pre-analysis: the planner first moves the story into the state that carries `preAnalysis`, and only then records and starts; where the move is refused, no assistant starts and no offer is recorded. A start Porelo refuses at once moves the story back in the same call; one that waits leaves it in the pre-analysis, and the story names the start in its `preAnalysis`. The changes stream announces the new board as it does after any save. Without `story` the call saves and announces nothing itself. No task events are taken for its offer. The JSON body is at most 65536 bytes; the words are 1 to 4000 characters and not blank, else InvalidSettings. NoAssistant (reason) when no sound work rule offers an agent or the brief would exceed 65536 UTF-8 bytes. WorkRecordUnavailable(project,reason) when the offer cannot be recorded; ViewUnavailable(view,reason) with the view `assistant` when the project's file or Porelo's answer to it cannot be read. A line of the words that carries a date is refused (TextDated), and one naming who asked for it until the body carries `confirm: true` (TextNeedsConfirm); neither records an offer. */
@tag("plan")
@extension("x-mcp", "false starts a task that acts for the person, whom alone it answers to")
@returnsDoc("The recorded offer and what became of its start.")
@route("/projects/{project}/assistant")
@post
@summary("Start the person's assistant")
op startAssistant(...Parameters.Project, @body body: AssistantRequest):
  | AssistantStarted
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchStory
  | Responses.TextConflict
  | Responses.AssistantRefused
  | Responses.NotOffered
  | Responses.StoreRefused
  | Responses.RecordUnavailable
  | Responses.Unreachable;

/** Computes a proposal from one board and its sound work rule. The first mode and ordered model entry are the defaults. Only open issues and open sub-issues in their parent's repository participate. A sub-issue is built by the task that builds its issue; reading belongs to the later run. For a state whose rule's `result` is ANALYSIS or ESTIMATE it names in `analysis` the agents, hours and tokens per issue of the analysis a Start would make, and makes none. Starts nothing and changes neither state nor revision. The JSON body is at most 65536 bytes. An unknown target state is InvalidSettings. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The proposed tasks and defaults at this revision.")
@route("/projects/{project}/stories/{story}/proposal")
@post
@summary("Propose the tasks for a story")
op proposeStoryWork(
  ...Parameters.Project,
  ...Parameters.Story,
  @body body: StoryWorkProposalRequest,
):
  | StoryWorkProposal
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.OperationNotGranted
  | Responses.NoSuchStory
  | Responses.WorkConflict
  | Responses.StoreRefused
  | Responses.RecordUnavailable
  | Responses.Unreachable;

/** Answers every run of the project that has a task at work, an issue asking the person, an issue that waits for its story's analysis or an unattended offer waiting for a key, with its tasks, in one answer: a task is named by the key its offer was started by, with its story, issues, role, state, since when, the time its end was reported, where it works and its open threads. A task that ended stays named for as long as an item of `needsYou` names an issue it worked; a task no run of this planner started is never named. `needsYou` holds each open item that asks the person, an issue with the reason its work gives or an analysis with how it stands, and each run its `run` id, its `keysWanted` (the offers the planner starts from the run's stock without a press and has not started yet, so no offer worked with the person, none whose role starts or stops other tasks and none Porelo refused, and in a plan one for each issue that waits for a blocker; each started task lowers the number and each rework raises it) and its `keysLeft` (the certified keys left in the run's stock, absent where Porelo did not say and for a run that is over). A run of a released plan has no stock of its own while the plan runs: it names its `plan`, and `planStocks` holds each such plan's one stock, which the runs of all its stories and issues draw from, and the plan's deputy and assistant too. Beside its keys, a stock names what its release has to name: `releaseRepositories`, each repository of an offer that waits or of an open issue an agent works, with the tasks that wait for a key there and the keys left that fit it, and `wholeProject`, whether a task reads every repository; a run of no plan names them on itself, with `issue` where its Start named that one issue alone. `stories` holds each story's recorded run as getStoryWork answers it and `issues` the work of each issue that has any as getIssueWork answers it; a story or issue left out has none. Both are read against the board and are absent while the planner holds none to read them against: absent is not known yet, an empty list none. `plan` and `installation` are the running plan and what this computer has of what plans need. Two reads with no change between them are equal. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The project's running work.")
@route("/projects/{project}/work")
@get
@summary("Read the running work of the project")
op getProjectWork(...Parameters.Project):
  | ProjectWorkReply
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.OperationNotGranted
  | Responses.NoSuchProject
  | Responses.BoardLoadingOrUnavailable
  | Responses.Unreachable;

/** Answers the project's sound work rules, one for each working state work is started for, and the faults found reading them. The board reads none of them: getWorkflow names each state's kind from the workflow alone. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The project's work rules.")
@route("/projects/{project}/work/rules")
@get
@summary("Read the work rules")
op getWorkRules(...Parameters.Project):
  | WorkRules
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.OperationNotGranted
  | Responses.NoSuchProject
  | Responses.StoreRefused
  | Responses.BoardLoadingOrUnavailable
  | Responses.Unreachable;

/** Returns null when no run is recorded; working states never recreate a lost record. The id of an issue of no story whose run a released plan works answers that run. A story may run in a plan beside its run of no plan or of an ended plan; it answers the run that runs, with work offered or at work, of two that run the run of no plan, and of runs none of which runs the newest. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The current work and any still-valid offers.")
@route("/projects/{project}/stories/{story}/work")
@get
@summary("Read the current run")
op getStoryWork(...Parameters.Project, ...Parameters.Story):
  | StoryWorkReply
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.OperationNotGranted
  | Responses.NoSuchWork
  | Responses.RunConflict
  | Responses.SaveRefused
  | Responses.BoardLoadingOrUnavailable
  | Responses.Unreachable;

/** Persists the offers and starts them through Porelo's Start, answering each start in `starts`. Recomputes the proposal and validates the window's choices against it. Checks the story against the version `seen` holds for it before recorded active work. Omitted repositories and limits take the proposal's defaults; an omitted comment is empty. Every repository and assignment must occur exactly once. Immutable proposal fields must match, KEEP retains the proposed agent and model, CHANGE selects an agent the rule offers for the issues' risk with any model that is a plain name (the rule's model is only the proposal), and DROP leaves the brief to the main task. The main task's agent and model are taken the same way. CHANGE and DROP need a nonblank comment. OTHER may only be dropped. No prompt comes from the body. Expands order placeholders once per task, with repository text delimited by longer backtick fences. Refuses any brief over 4000 characters or task prompt over 65536 UTF-8 bytes. The JSON body is at most 65536 bytes. Persists scoped opaque offers before answering, and moves nothing but for a Start that makes an analysis. While the story's run holds offers not started yet, a Start must name that run in `replaces` and then replaces those offers; without `replaces` it is refused with the conflict RunChanged, so a replayed Start never gets a second set of offers to launch. `replaces` naming any other run than the one standing, or a run where none stands, is refused the same way. A `passOver` answers one issue's reason with a new run in place of the old one: it names the run, the issue and its reason (NEXT_STEP_UNAVAILABLE, SAVE_REFUSED, STOPPED, FAILED or STOPPED_ON_REPORT) as the person saw them, and is refused with RunChanged when the run, or that issue's reason, changed meanwhile, or when another issue of the run needs attention for another reason. BLOCKED is never passed over, since a blocked task said it cannot go on unless something changes. A `passOver` of any reason is refused with WorkNotAllowed while the last ended task of an issue the run raised reports commits unpushed, which only that task can push, and one of FAILED while the failure stopped a reading, which only a reading choice answers. A halted run takes a Start only with a `passOver` of its SAVE_REFUSED, recorded stopped and replaced in one step. A Start without `passOver` over a run any of whose issues holds a reason, a stopped run's STOPPED included, is refused with RunChanged whatever `replaces` names. The run named in `replaces` or `passOver` is checked against the one standing before anything else about it. Work at work, readings waiting for a choice, and lost working records refuse work; every added field is optional. An issue the run of another story began before it joined this one, and goes on with, is left out and named in the proposal's `held`; the story's other issues start, and a start that names it, or that finds no other issue, is refused with WorkNotAllowed and the same words. A rework rule's start of issues standing outside the readings that name it, such as in Review, needs `findings`, and without them is refused with the conflict ReworkNeedsFindings naming the first such issue; `findings` on any other start is refused as InvalidSettings. The start is first judged as its order judges it, its chosen `repositories` among them, writing nothing; then the findings are written as the Findings section of each such issue its tasks take, one write per issue, one bullet a nonblank line, replacing what stood there as a reading's findings do; then the order is judged again under the run's lock and recorded, and its tasks' orders carry the findings. A write is refused as a text edit of the issue is: ItemChanged (409), EditNotAllowed or TextDated (422), its store refusing the save (502) or busy (503). Findings already written stay on their issues when a later write or the order is then refused; an issue whose state moved between the writes and the order is refused as ItemChanged, as a version `seen` no longer holds. A Start on a story whose run a running plan holds is refused with the conflict PlanRunning naming the `story` and the `plan` until that plan ends, unless it names that run in `replaces` or `passOver`: it neither replaces nor joins the plan's run. An order drops the story's runs of ended plans that hold no task started, no Start sent and no save in flight. A Start into a working state whose rule's `result` is ANALYSIS or ESTIMATE starts no task: it makes an analysis of the story, as makeAnalysis does, at the versions `seen` holds, with the agents, hours and tokens per issue the proposal names or `analysis` chooses, and answers its id in `analysis`. `comment` stands in the first turn of each of its agents, and analyzeAgain keeps it and the choices. The Start moves the issues it orders to the working state and keeps for each the state it had. Moves the tracker refuses undo the Start: the analysis and the run are ended, the issues moved already go back, each unless somebody moved it since, a move back that fails being tried again on the planner's next poll of the analyses, and the refusal is answered. The issues wait there, asking nobody themselves, until the person accepts the analysis (acceptAnalysis), which moves each whose analysis was accepted to the rule's done state, or stops the run (stopStoryWork), which gives them back. That analysis is refused as makeAnalysis refuses it, and nothing is recorded: AnalysisNeedsChat (403) without the Matrix homeserver, AnalysisChanged (409) naming each story or issue that changed in `parameters.reasons`, NoStory (404) for a story the board no longer holds. */
@tag("plan")
@extension(
  "x-mcp",
  "false prepares the tasks the planner starts through Porelo's Start"
)
@returnsDoc("The recorded offers placed to start now and what became of each start, and the groups held back, at the revision the order read, unchanged but for the findings written and, with an analysis made, its issues' moves; no task where every group waits or an analysis is made, which is no refusal.")
@route("/projects/{project}/stories/{story}/work")
@post
@summary("Order the work and start its tasks")
op orderStoryWork(
  ...Parameters.Project,
  ...Parameters.Story,
  @body body: StoryWorkRequest,
):
  | StoryWorkOrder
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.StoryWorkForbidden
  | Responses.StoryWorkNotFound
  | Responses.StoryWorkConflict
  | Responses.EditRefused
  | Responses.StoreRefused
  | Responses.RecordUnavailable
  | Responses.Unreachable;

/** Answers one issue with its text, its sub-issues and its What must be true paragraph when it has one. An id two issues share answers NoSuchIssue, since no one issue is meant. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The issue at the given revision.")
@route("/projects/{project}/issues/{issue}")
@get
@summary("Read one issue")
op getIssue(...Parameters.Project, ...Parameters.Issue):
  | IssueReply
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchIssue
  | Responses.ItemsDirectoryRefused
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Answers what the planner's runs know of one issue: its reading rounds and findings, whether a task works it and whether it asks the person. An issue no run ever worked answers its record with nothing in it. An id the board does not hold, or that two issues share, answers NoSuchIssue. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The issue's work at the given revision.")
@route("/projects/{project}/issues/{issue}/work")
@get
@summary("Read one issue's work")
op getIssueWork(...Parameters.Project, ...Parameters.Issue):
  | IssueWorkReply
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.OperationNotGranted
  | Responses.NoSuchIssue
  | Responses.ItemsDirectoryRefused
  | Responses.StoreRefused
  | Responses.BoardLoadingOrUnavailable
  | Responses.Unreachable;

/** Writes the issue's worker into its head, checked against the version `seen` holds for the issue, saved as a move is saved, under the person's own account. A worker equal to the issue's is saved as nothing. A sub-issue takes its parent's worker and is refused one of its own. Whether work goes on at the issue refuses nothing: the planner reads the change and has the run ask the person. An issue a person works is refused an agent while it or one of its sub-issues stands in a working state, which no task entered. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The worker is saved, or was the issue's already.")
@route("/projects/{project}/issues/{issue}/worker")
@put
@summary("Set who works an issue")
op setWorker(
  ...Parameters.Project,
  ...Parameters.Issue,
  @body body: WorkerRequest,
):
  | WorkerSaved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchIssue
  | Responses.MoveConflict
  | Responses.MoveRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Writes the members the body names, checked against the version `seen` holds for the issue: a member left out stays as it is, and null clears a size, an estimate or a rank; a priority is never cleared, and a body naming no field is refused. A priority above the priority of the issue's story, while the issue is open and before review, raises the story to it in the same save, and the answer's versions include the story; a story the planner cannot set, such as one the board holds back, refuses the issue's priority instead (MoveNotAllowed). Values equal to the issue's save nothing and answer the current revision. The JSON body is at most 65536 bytes. The changes stream announces the new board as it does after any save. Work at the issue refuses nothing. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The fields are saved, or held those values already.")
@route("/projects/{project}/issues/{issue}/fields")
@put
@summary("Set an issue's size, estimate, priority and rank")
op setIssueFields(
  ...Parameters.Project,
  ...Parameters.Issue,
  @body body: IssueFieldsRequest,
):
  | EditSaved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchIssue
  | Responses.IssueConflict
  | Responses.EditRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Writes the issue's whole list of blockers, checked against the version `seen` holds for the issue; whether the list leads back to the issue is judged on the blockers as they stand at the write: a blocker taken out no longer blocks it, one added does. Each blocker is named once, is one of the board's issues and is not the issue itself; a list that would make an issue wait on itself through its blockers, or that adds or takes out a blocker a warning holds back, is refused (EditNotAllowed) before anything is written. A list equal to the issue's saves nothing and answers the current revision. The JSON body is at most 1056672 bytes. The changes stream announces the new board as it does after any save. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The blockers are saved, or were the issue's already.")
@route("/projects/{project}/issues/{issue}/blockedBy")
@put
@summary("Set the issues an issue waits on")
op setBlockedBy(
  ...Parameters.Project,
  ...Parameters.Issue,
  @body body: BlockedByRequest,
):
  | EditSaved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchIssue
  | Responses.IssueConflict
  | Responses.EditRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Writes the issue's title and the named parts of its text the body names, every other byte of the text as it was: what it covers, Why this size, What must be true, Plan, Acceptance, Open questions, To be checked and Findings. A member left out stays as it is; null removes the part with its lead or heading, except what the issue covers and What must be true, whose null is refused, and the title, which is never removed. Also needs, Attachments (changed through attachFile and removeAttachment), the fields and the stage comments are not written by this call; a member of sections that names one of those two headings is refused. The member sections writes or removes sections under the person's own second-level headings; an optional as renames an existing heading in place. A reserved or repeated source heading or an existing rename destination is refused. The member paragraphs rewrites or removes loose paragraphs above the first section, excluding covers and named leads, by an exact unique match with their original text from getIssueParts. All paragraph targets and renames are checked against the body read before any replacement. An unknown member or a body naming nothing is refused (EditNotAllowed). The member labels sets the item's topic labels (TopicLabels, the seven topics and the platforms windows and macos): a label outside them that the item carries stays, and a name outside them is refused (LabelNotAllowed) before anything is written. On GitHub the item is read back after the write, since GitHub drops labels without an error for an account that may not set them; labels it carries other than every label sent - the topic labels asked and those of the person's own it carried - are refused (LabelsNotKept, naming the repository and the item), never answered as saved, while what else the edit wrote stands and the changes stream announces it. GitHub matches a label's name in any case, so a label it carries as Tests is the topic label tests: it counts as carried, is taken off when left out, and is never sent beside tests. A topic label the repository lacks is created by GitHub for the write in its own grey without a description and stays so: the next Refresh shows it as differing in the repository's warning, whose Labels correction sets it right. A text and labels equal to the item's save nothing and answer the current revision. The edit is checked against the version `seen` holds for the item, and on GitHub the item is read again right before the write and the edit refused (ItemChanged, naming the item) when a person changed it since; GitHub takes no condition on an issue's update, so a change made in the one round trip between that read and the write is overwritten, and stays in GitHub's own history of the item. A part whose text holds a line Markdown reads as a heading of the first or second level, a lead of another leading part, a blank line in a leading part, a code block, an HTML comment, a pre or a details block left open, or a text that would grow the body past what the tracker takes, is refused (EditNotAllowed) before anything is written; so is a body whose sections cannot be told apart for certain, with the first thing to repair. The JSON body is at most 1056672 bytes. The changes stream announces the new board as it does after any save. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The text is saved, or held it already.")
@route("/projects/{project}/issues/{issue}/text")
@put
@summary("Set an issue's title and text")
op setIssueText(
  ...Parameters.Project,
  ...Parameters.Issue,
  @body body: IssueTextRequest,
):
  | EditSaved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchIssue
  | Responses.EditConflict
  | Responses.EditRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Writes one comment of the person's text on the issue, with the person's own access. The board shows no comment, so the call carries no versions, the board is not read again and the changes stream announces nothing. A comment opening with the planner's own marker `<!-- porelo:` is refused, since the planner reads its own records from such comments. The JSON body is at most 1056672 bytes. A comment the tracker took without answering is answered PartlySaved, so it is not written twice. A comment a task writes opens with the line `task:<project>:<task>` naming it, and an empty line, before its text; a task's text holding `<!--` anywhere is refused as EditNotAllowed, so it neither carries a line that reads as the planner's own record nor hides words from the person reading the tracker. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The comment is written.")
@route("/projects/{project}/issues/{issue}/comments")
@post
@summary("Write a comment on an issue")
op comment(
  ...Parameters.Project,
  ...Parameters.Issue,
  @body body: CommentRequest,
):
  | {
      @statusCode _: 204;
    }
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchIssue
  | Responses.CommentConflict
  | Responses.EditRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Writes the story's priority into its head, checked against the version `seen` holds for the story, saved as a move is saved, under the person's own account. A priority equal to the story's is saved as nothing and answers the current revision. The priority may change while a task of the story's work is started. A story never stands below its open issues (those not closed and not in review or later, with the issues under them): a priority below the highest of their priorities is refused (MoveNotAllowed, naming the issue), and one above it is saved. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The priority is saved, or was the story's already.")
@route("/projects/{project}/stories/{story}/priority")
@put
@summary("Set a story's priority")
op setPriority(
  ...Parameters.Project,
  ...Parameters.Story,
  @body body: PriorityRequest,
):
  | PrioritySaved
  | Responses.PriorityRefused
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchStory
  | Responses.IssueConflict
  | Responses.MoveRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Checks a batch of moves against the board as it stands, takes it into the project's queue and answers it queued; nothing waits for the tracker. A story moved to an open state takes no issue along; one moved to a closed state after the workflow's first, which rejects it whatever its name, takes its open issues and sub-issues that the board places with it; one moved to the completed state, the workflow's first closed one, is refused (MoveNotAllowed) unless each of its issues stands in Review, the state the last work leads to, or closed after the batch, and takes its issues and sub-issues that stood in Review on the board before the batch, and only those no earlier story move of the batch took, to the completed state with it; a working state is entered only by work, except by an issue a person works (worker MANUAL), which a person moves into and through the working states by hand, and by an issue an agent works; a story enters one only by its work. The body carries the digest of the batch's preview: before the batch is queued, the preview is computed again, and a batch whose preview answers another digest is refused (PreviewChanged), so a confirmation counts only for the batch and the repository the person was shown. The digest is judged against the board as previewed when no save of this window is pending, and otherwise against the board the window's pending saves leave, their moves laid on it. No move is refused for a task at work on its item and none stops one: a window asks movesOverWork first, shows the person what works there, and stops it by stopStoryWork before it sends the batch. A task still at work on an issue the batch moves, or for a story it moves, makes its run ask the person about the issue the task works on once the move is written. A move's `reason` is not part of the digest; on a store that keeps reasons (the workflow's `reasons`) it is written as a comment, after the item is closed, on the story whose shown state the move makes its closed state and on each issue the move closes, and once only, so the same move sent again after a save that failed in its comments writes what is missing. A queued save is written later, in the order the project's saves were taken, whether a window is open or not; a restart resumes it. It is judged once more on one read of what its rules need, and written in one call. Each move is judged on the version `seen` holds for its item or, for an item an earlier pending save of the same window writes, on the version that save left, so a person's own moves never refuse one another; a change by anyone else at the parts a move writes or its rule read refuses that item alone, and nothing of it is written, while a change elsewhere on the item is kept and the move saved beside it. A move on an item that did not stand, or one whose rule reads beyond its own item, is not sent. A move of an item a pending save writes is taken and queued behind that save, never refused for it. The board's `pendingSaves` carries the save while it is queued or being written; once written it leaves them, and refused or held it moves to `GET /projects/{project}/saves` with its own reason - the places of a conflict, the store's refusal or failure, or not sent behind another - for the person to send again or drop. The changes stream announces the board when the save is queued, starts and ends. A move whose call failed after it may have written counts as saved when the board read after it shows it, and is held otherwise. */
@tag("tracker")
@extension(
  "x-mcp",
  "false the save by the digest of a preview the person saw; agents move issues by moveIssues"
)
@returnsDoc("The moves are queued; a batch that changes nothing queues no save and answers no `save`, each item UNCHANGED.")
@route("/projects/{project}/moves")
@post
@summary("Queue moves, each item's saved on its own in turn")
op saveMoves(...Parameters.Project, @body body: Moves):
  | (AcceptedResponse & SaveQueued)
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchItem
  | Responses.MoveConflict
  | Responses.MoveRefused
  | Responses.NotOffered
  | Responses.TrackerUnavailable;

/** Checks a batch of moves as saving it would, against the board as the planner reads it, and answers what it would write and the warnings a person confirms before it is saved: every issue it moves with its repository, old and new state, every story it moves, its warnings, and its targets - every issue and story the batch changes, those a story's move carries along among them - each with its version. Nothing is stopped, written or pushed. The request carries no revision and no versions. The digest answered covers the project's repository and branch, the batch, every target with its version, each from and to state and the warnings, never the board's revision; the save sends it back, and the targets in its `seen`. What works on the items is no part of the preview: movesOverWork answers it. A refusal the save would answer for the batch itself, such as a working state, an unknown item or an open story moved to another open state, is answered here too. A planner that does not know this operation answers 404, and the window then moves nothing. */
@tag("tracker")
@extension("x-mcp", "false the move preview the person confirms in the window")
@returnsDoc("What the batch would do.")
@route("/projects/{project}/moves/preview")
@post
@summary("Answer what a batch of moves would do, writing nothing")
op previewMoves(...Parameters.Project, @body body: MovesPreviewRequest):
  | MovePreview
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchItem
  | Responses.MoveConflict
  | Responses.MoveRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Checks the correction a warning's `correction` offers, other than a Move, against the board as the planner reads it, with what the person picked among its `choices`, and answers what it would write, its targets with their versions and the digest the save sends back; the request carries no revision and no versions. A Priority of a story and the Labels of a repository are the kinds carried out here; any other is answered NotOffered, and so is a Labels by a store that holds no repository's labels. Nothing is written or pushed. The digest covers the project's repository and branch, the item or the repository corrected, every target with its version, the warning's kind, what the item holds now (`from`), the choice and every call, never the board's revision. A repository's labels are read anew from its forge, to their last page as every read of them, before its calls are computed, so no call names a label someone deleted or created since they were last read; a read the forge refuses, or of more labels than the planner reads, is refused as a call that cannot be saved (MoveNotAllowed), named by the forge's status alone, and a read the forge does not answer, or refuses for the login, as the store's refusals answer it. A Move is previewed and saved through /moves/preview and /moves, as any move of the issue. The correction is confirmed by the person in the window or by an agent through its tool, which then sends the preview's targets back as `seen` with its digest; a Move warning's correction stays with moveIssues for an agent, and its preview here answers NotOffered. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("What the correction would write.")
@route("/projects/{project}/corrections/preview")
@post
@summary("Answer what the correction of one warning would write, writing nothing")
op previewCorrection(...Parameters.Project, @body body: CorrectionRequest):
  | CorrectionPreview
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchItem
  | Responses.CorrectionConflict
  | Responses.CorrectionRefused
  | Responses.NotOffered
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Saves the correction its preview showed, once the person in the window or an agent through its tool confirmed it, as a move is saved, under the person's own account. In its turn among the saves, before anything is written, the correction is checked again on the board as it stands: each of the preview's targets must stand at the version `seen` holds for it (ItemChanged; BasisIncomplete for one `seen` lacks), the warning must still stand on the item, no other warning may hold the item back (CorrectionRefused), and the preview, computed again, must answer the digest sent (PreviewChanged). A stale, changed or repeated confirm so writes nothing. Only the warning corrected is lifted, only for this write; any other warning holds the item as before. A correction never writes a state: a Priority writes the story's priority alone, touches no issue and so neither waits on nor stops a run. A Labels makes exactly the calls its preview listed on the repository's forge, with the person's own login there and in the preview's order, and no commit; it has no targets, so `seen` is exactly `{}`, since a repository has no item version, and any other is refused (MoveNotAllowed, "A repository's correction sends its versions seen as {}."). The repository's labels are read anew from its forge, as for the preview; its warning must still stand, so a second run, once the warning is gone, writes nothing (CorrectionRefused), and the calls computed again from them must answer the digest sent, so labels changed since the preview write nothing (PreviewChanged). A call the forge refuses stops the calls after it and is refused as a call that cannot be saved (MoveNotAllowed), named by the forge's status alone, never its words; the calls made before it stay made, and the repository's labels are read again at the next Refresh. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The correction is saved.")
@route("/projects/{project}/corrections")
@post
@summary("Save the correction of one warning whose preview was confirmed")
op saveCorrection(...Parameters.Project, @body body: CorrectionConfirm):
  | CorrectionSaved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchItem
  | Responses.CorrectionConflict
  | Responses.CorrectionRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Answers the board's issues that no story names and that are not sub-issues, at any depth, of an issue a story names. An issue in a state the workflow does not have is listed too, with its warning, after those in the workflow's states. Issues follow the board's order of states, then the order in which the store supplies the board's issues. The story query parameter is required and accepts only none; a missing or other value is refused before any board or work record is read (InvalidName). State and repository filter each issue's own fields; values within a filter are alternatives and different filters must all match. Follow next until null with the same filters. The revision identifies store content. Pages contain at most 60,000 JSON characters including their envelope, except an indivisible larger issue, which is answered alone. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The issues in no story at the board's revision.")
@route("/projects/{project}/issues")
@get
@summary("List the issues in no story")
op listIssues(
  ...Parameters.Project,
  ...Parameters.PageLimit,
  ...Parameters.PageAfter,
  ...Parameters.ReadState,
  ...Parameters.ReadRepository,

  /** Selects only issues in no story. */
  @query(#{ explode: true }) story: StoryFilter,
):
  | IssueList
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.PageConflict
  | Responses.PageTooLarge
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Writes a new issue into the named repository of the project, saved as a move is saved; the story it is hung into, when one is named, is its one target, checked against the version `seen` holds for it, and `seen` is otherwise not checked. On every store, a state the workflow lacks is refused with StateNotAllowed (422) before anything is created, and is never repeated. For a tracker's store, the requested state and fields are written in the create's single save, with one revision, and the state is checked as a move is before anything is created: a closed state is refused with StateNotAllowed (422), and other move checks answer 422 with the move's refusal, never PartlySaved; the item parameter is empty because no issue exists yet. A store without creation in a state keeps the create followed by a move, whose failure is PartlySaved. The JSON body is at most 1056672 bytes. A composed body longer than the tracker takes is refused, never cut. The new issue's topic labels (the seven topics and the platforms windows and macos), when named, are set as an edit sets them: on GitHub a label the issue read back does not carry is refused (LabelsNotKept, naming the repository and the new issue, which stands without it). A new open issue made above its story's priority, before review, raises the story in the same save to the highest priority of its open issues, and the answer names it in `raised`; a story that cannot be set refuses the create instead (MoveNotAllowed). A task's new issue in a closed state of the workflow, in a state behind a reading state or in any state named while the project's work rules are not read is refused with PersonOnly (403) before anything else is judged; the person's assistant alone may make one in an open state behind a reading state, while the work rules are read. The changes stream announces the new board as it does after any save. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The issue and its placement are saved; the answer names the resulting board revision.")
@route("/projects/{project}/issues")
@post
@summary("Add an idea as a new issue")
op createIssue(...Parameters.Project, @body body: NewIssueRequest):
  | (CreatedResponse & IssueAdded)
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.PersonOnly
  | Responses.NoSuchProject
  | Responses.IssueConflict
  | Responses.IssueRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Adds one open issue the board offers among its unlisted issues to the project, checked against the unlisted issue's own version `seen` holds for it, in one save: an issue enters the workflow's first state with Worker Manual, Priority Medium and the rank after the last issue of that priority; a story, an issue of the tracker's issue type Story in the project's own repository, gets Priority Medium and its rank and no state, so its state follows its issues. A store that adds no issue made outside the project answers NotOffered for any issue, before the issue is looked for; the Git store and the mock mode answer so. An issue the board does not offer, one on the board or outside its workflow among them, or one the tracker no longer holds, answers NotUnlisted, and the window reads the board again. On GitHub the issue is read again right before the write: one a person added to the project, closed or moved since the board was read is refused (ItemChanged, naming the issue), and one the board would show only as a warned issue no work starts on once added - a story outside the project's own repository, an issue under a story or an issue that is no item of the project, that is archived, or that the board does not place otherwise, an issue under a sub-issue or under an issue of another repository, an issue blocked by a story or by an item the board does not place, a story that blocks an item of the project - is refused (EditNotAllowed, field issue, naming the warning and what to repair), each before anything is written. A refusal never repeats the tracker's title or text. A failure after GitHub added the issue is PartlySaved, and the issue then stands outside the workflow until its state is moved. The JSON body is at most 65536 bytes. The changes stream announces the new board as it does after any save. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The issue is saved on the project.")
@route("/projects/{project}/items")
@post
@summary("Add an issue made outside the project")
op addUnlistedIssue(...Parameters.Project, @body body: ListIssueRequest):
  | EditSaved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NotUnlisted
  | Responses.EditConflict
  | Responses.EditRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Keeps the directory the planner reads and writes a local project's stories and issues in, for this project, in the planner's own state on this computer and never in the project's files, and reopens the project's store on it; `null` goes back to the default directory. The call is checked in this order: the project's name (InvalidName), the project is known (NoSuchProject), its tracker is `local` (else NotOffered), then the body and the directory (ItemsDirectoryRefused, 400). The body is one JSON object of at most 8192 bytes with exactly the members `directory`, a string or an explicit `null`, and `seen`, an object, and no member twice; it has no target, so its `seen` is not checked against any version. The directory must be an ItemsDirectory that exists, is a directory, is reached through no symbolic link, neither itself nor any directory above it, and is the account's alone, and it is checked again at every read and write; it is never made. A directory refused is answered naming it when it is an ItemsDirectory, and nothing is kept. Choosing the directory in use again keeps nothing anew, reopens nothing and answers the tracker as it stands. Otherwise the project's store is opened anew on the directory, which ends the project's changes streams; a window opens its stream again and is answered the board read from the directory now kept. A write the old store took before the swap ends first; one based on the old store's board that reaches the store after it is refused as Busy, as a save that lost to another, and the window reads the board again. A choice that cannot be written to the planner's state directory is refused as SavesUnavailable, and the project stays as it was. When the directory kept is taken but the project's reads stay refused, as for a default directory outside the rule an ItemsDirectory follows, the choice is kept and the call answers ItemsDirectoryRefused with 409. */
@tag("tracker")
@extension(
  "x-mcp",
  "false where a local project's items lie is the person's choice on this computer"
)
@returnsDoc("The directory is kept, and the project's tracker as it stands now.")
@route("/projects/{project}/tracker/items")
@put
@summary("Choose where a local project's stories and issues are kept")
op setItemsDirectory(...Parameters.Project, @body body: ItemsDirectoryRequest):
  | Tracker
  | Responses.ItemsDirectoryRefused400
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchProject
  | Responses.ItemsDirectoryRefused
  | Responses.NotOffered
  | Responses.TrackerUnavailable;

/** Every save the project's outbox keeps refused or held for the person, the groups written to this project's repository and branch first, in the order they were taken, then those kept from another source; empty when nothing is held, and on a store whose saves go through no outbox. An agent's save refused is not among them: `GET /projects/{project}/saves/{save}` tells its caller. A group stays here until it is resent and written whole, or dropped. A window's group also leaves on its own, dropped by the planner as it tells a board read after the group's newest try, when every change its commands not yet written make is a state, worker, priority, size or estimate that board already holds, or an issue's state the issue has passed in the workflow's order after it changed since the group was judged, so a move back the person saved is never taken as passed; a group folded into a line leaves only with every group of its line. A group its maker settles, one kept from another source, and one with a comment, a reason, a new item, a text or any other change still open never leave on their own. The lines are told against the board the planner holds, as the changes stream's frames are, and the stream tells each change of the list as event `saves`. Before the planner holds a board of the project, the read answers BoardLoading (503) and starts no read of the board. */
@tag("tracker")
@extension("x-mcp", "false a held save is the person's to resend or drop")
@returnsDoc("The held saves, in their line order.")
@route("/projects/{project}/saves")
@get
@summary("Read the held saves")
op listHeldSaves(...Parameters.Project):
  | HeldSaveList
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchProject
  | Responses.TrackerUnavailable;

/** Sends a group of `GET /projects/{project}/saves` that is `resendable` again; a text refused as not savable for its own words is refused again as `NotSavable` and stays held to be dropped. A window's save turns back to queued and runs again, judged on the versions it was judged on when first sent, never on the board as it stands now; its commands already written are not written again. It is answered as a move: the revision once the group is written, and the group then leaves `GET /projects/{project}/saves`; refused again, it stays there with the new reason, and the refusal is answered. While a save in flight writes one of the group's items, the resend waits until that save ends and then sends the group; when that save still flies after the wait, the group stays held and the resend is answered as Busy. Takes no body. A group that is not refused or held, because it runs or another window resent it, is refused as SaveNotHeld; a group its maker settles (`settledByMaker`) as SaveSettledByMaker; a group kept from another repository or branch as SaveFromElsewhere, naming that source, since it was never judged against this one. Of a line of folded saves, named by any of its `saves`, the newest group is sent, once; once it is written, the others of the line are dropped, since they would write the same. A save the planner dropped on its own because the board already holds what it would write is answered as NoSuchSave; a resend that takes the group first is left to run, and the planner does not drop it beside it. A held state change with `movesBack` would set its issue back to an earlier state. */
@tag("tracker")
@extension("x-mcp", "false a held save is the person's to send again")
@returnsDoc("Every command of the group is written.")
@route("/projects/{project}/saves/{save}/resend")
@post
@summary("Send a held save again")
op resendSave(...Parameters.Project, ...Parameters.Save):
  | EditSaved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchSave
  | Responses.SaveConflict
  | Responses.MoveRefused
  | Responses.SaveRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Removes a group of `GET /projects/{project}/saves` from the outbox, one its maker settles and one kept from another source among them, writing nothing to the store; what its commands wrote before they were held stays written. The planner's log names the group's id and its commands' targets. Beside this call only the planner itself removes a held group, a window's whose every change the board already holds, as `GET /projects/{project}/saves` says; a save it removed so is answered as NoSuchSave. A group that is not refused or held, because it runs or another window resent it, is refused as SaveNotHeld. Of a line of folded saves, every group of the line is dropped. */
@tag("tracker")
@extension("x-mcp", "false a held save is the person's to drop")
@returnsDoc("The group left the outbox.")
@route("/projects/{project}/saves/{save}")
@delete
@summary("Drop a held save")
op dropSave(...Parameters.Project, ...Parameters.SaveOrKey):
  | {
      @statusCode _: 204;
    }
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchSave
  | Responses.SaveConflict
  | Responses.TrackerUnavailable;

/** Answers a save's state by the save id a queued move's answer named, or by the `requestKey` its caller gave it; an id wins over a key of the same form: QUEUED while it waits in the project's queue, SAVING while it is being written or a part of it is written and the rest waits for the tracker, SAVED with the revision it left once it is written whole, or HELD with the reason once it was refused or held. With HELD, `ending` says what comes next. After REFUSED nothing of what was refused was written, and of an agent's save no person is asked: its caller reads the board, corrects the save and sends what is missing anew, with a new `requestKey`. UNKNOWN may have been written and HELD waits for a person: its caller sends neither again. HELD without `ending` is a save stopped on its call that stands or may stand in part: its caller reads the board first. It is how an agent, which cannot follow the changes stream, learns how its queued moves ended. A written save is kept to be read, the newest 1000 of the project. For a save it does not hold the answer says which it is: NeverTaken (404), it surely never came and may be sent; NoLongerKept (410), it was taken and has left; SaveNotTold (404), the planner cannot tell which. After the last two the board is read before anything is sent again. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The save's state.")
@route("/projects/{project}/saves/{save}")
@get
@summary("Read how a queued save ended")
op getSave(...Parameters.Project, ...Parameters.SaveOrKey):
  | SaveState
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.SaveNotHere
  | Responses.SaveNoLongerKept;

/** The planner's own follow of the tasks it started takes these events in its own process, not through this operation, each event once, read from Porelo's records: STARTED when a task's record stands, ENDED or STOPPED when it names an end, LANDED when the work left the gate. The planner's own start of an offer takes REFUSED the same way, once per refusal. A window sends none of them; the operation takes the same events from a client that reports them from outside. Accepts STARTED, ENDED, STOPPED, LANDED or REFUSED against an offer. Only ENDED carries Porelo's unmapped ended record. STARTED binds task and container once. REFUSED reports that Porelo refused the Start of the offered task, taken once per refusal; it carries the refusal and no container, since no task started. The offer stays offered, and a later Start of it is still possible, which clears the refusal; the issues the planner moved to their working state for the Start are owed back to the states they came from in the same record write, and given back after it; the issues of the offer ask the person with START_REFUSED, and the refusal's name, parameters and words stand in `startRefusal` of each. A rework at the place its issue keeps that is refused as NotTheTasksPush says the place changed instead, as PLACE_CHANGED. Refused as CallerKeyUsed, as an earlier try of the Start failed and used the offer's key, the offer ends, since no later Start of it is possible; its issues ask with NEXT_STEP_UNAVAILABLE, and the person's next Start of them has a new key. The planner judges no name: any well-shaped one stands as given. REFUSED for an offer that ended, or that already stands refused, is a resend, answered with what stands and recorded once; for an offer Porelo started it is refused as TaskEventConflict. LANDED reports once where a build's work landed after its ENDED, when that end named no landing; only then is the build's reader offered. LANDED for an unknown offer, an offer that did not end done, or one that already landed is refused as TaskEventConflict, so a resend changes nothing. Unknown, void or foreign offers and contradictory bindings are refused. Identical reports replay their disposition after restart, without saving or counting twice, and return only still-valid offers. STOPPED of a task whose end is recorded, its work landed or not, with the task, container and machine of its binding, answers as that end's resend does: with what stands, or with the refusal kept for that end's save, and never TaskEventConflict; while that end's save, refused before writing on a run not halted, waits to be sent again, STOPPED is refused as TaskEventConflict and the resent end saves it. The report is at most 131072 bytes, its answer at most 65536 UTF-8 bytes. Every save refusal halts the run and voids unstarted work. A late end after cancellation only clears activity. An ENDED of a task whose rule hands back a result moves none of its issues, whatever its outcome: a saved result moved them already, and without one they stay with NEXT_STEP_UNAVAILABLE and one line why. */
@tag("plan")
@extension(
  "x-mcp",
  "false the planner takes these events itself, as it follows and starts its tasks"
)
@returnsDoc("The current work and any still-valid offers.")
@route("/projects/{project}/tasks/{task}/events")
@post
@summary("Report the lifecycle of an offered task")
op taskEvent(
  ...Parameters.Project,

  /** The task's own name within the project, as Start took it and Porelo's task record gives it in its name field; never its container, which Porelo's record gives in its task field and the body's container names. */
  @path task: TaskLabel,

  @body body: TaskEventRequest,
):
  | TaskEventReply
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchWork
  | Responses.RunConflict
  | Responses.MoveRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.RecordUnavailable
  | Responses.Unreachable;

/** Answers each run with a task at work over the batch: one of a story the batch moves or moves an issue of, and one whose task works an issue the batch moves or carries along. The window shows them to the person, and after one confirmation stops each by stopStoryWork, naming what was shown, and then saves the batch by saveMoves. An empty list asks nothing. It is read from the runs as last written and from the board the window sees, its pending saves laid on it; a batch previewMoves would refuse is refused the same way. */
@tag("plan")
@extension(
  "x-mcp",
  "false the question the window asks the person before a move that would stop tasks"
)
@returnsDoc("The runs at work over the batch.")
@route("/projects/{project}/work/moves")
@post
@summary("Answer which runs work on what a batch of moves touches, writing nothing")
op movesOverWork(...Parameters.Project, @body body: MovesPreviewRequest):
  | MovesOverWork
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchItem
  | Responses.MoveConflict
  | Responses.MoveRefused
  | Responses.NotOffered
  | Responses.RecordUnavailable;

/** Takes an empty body, or one naming the run the person saw in `run`; a run named that is not one of the story's, or a run named where none stands, is refused with the conflict RunChanged. An empty body stops the run getStoryWork answers for the story. A body that names `tasks` and `offers` too, as movesOverWork answered them, is refused the same way when the run has other tasks at work or other offers not yet started by now, so nothing is stopped that the person was not shown. A body with `move`, the batch the run is stopped for, has that batch judged once more right before the stop, as saveMoves judges it: a batch saveMoves would refuse is refused here with the same refusal and nothing is stopped. The stop then leaves the issues of the batch where they stand, for the move, instead of giving them back. Records cancellation of a run at work, ended with reasons or halted, and voids unstarted offers, retaining states, counts and findings; every reason then reads STOPPED. The planner stops the run's tasks itself, by the keys of their offers, before it answers, a voided offer's task included; the follow of the tasks' records then reports STOPPED or a late ENDED. A task that holds work stays, and its issue asks the person with Porelo's words (STOP_HELD); a stop Porelo did not answer is said the same way on the offer (`startRefusal` named StopPending) and asked again by the planner after a pause, also after a restart, without a second call. A task of another container that carries an offer's key is never stopped. The stop of a run that waits for its story's analysis ends that analysis, its agents stopped and its key stock ended, and moves each issue back to the state it had before the Start, unless somebody moved it since or the batch in `move` holds it; a move back that fails leaves the stop answered and is tried again on the planner's next poll of the analyses. Repeatable; a repeat asks a task that holds work again. */
@tag("plan")
@extension(
  "x-mcp",
  "false the person cancels a run in the window, which stops its tasks"
)
@returnsDoc("The current work and any still-valid offers.")
@route("/projects/{project}/stories/{story}/work/stop")
@post
@summary("Cancel the run")
op stopStoryWork(
  ...Parameters.Project,
  ...Parameters.Story,
  @body body?: StopRequest,
):
  | StoryWorkReply
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchWork
  | Responses.RunConflict
  | Responses.MoveRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.RecordUnavailable
  | Responses.Unreachable;

/** Has the run save the task's end again that the store refused before it wrote, against the board as it stands now; once only, however often it is sent. The run notes the new save before it sends it, and once the end is saved, or refused again under the new save, the save named leaves `GET /projects/{project}/saves`. Refused as SaveOfRun when the run is halted or keeps no such save. `resavable` names the saves this call takes. */
@tag("plan")
@extension(
  "x-mcp",
  "false a run's held save is the person's to have saved again"
)
@returnsDoc("The end is saved, and the work as it stands after it.")
@route("/projects/{project}/stories/{story}/work/resave")
@post
@summary("Save a task's refused end again")
op resaveWork(
  ...Parameters.Project,
  ...Parameters.Story,
  @body body: ResaveRequest,
):
  | StoryWorkReply
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchWork
  | Responses.RunConflict
  | Responses.MoveRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.RecordUnavailable
  | Responses.Unreachable;

/** Checks the story's run, stopped status, exact completed round and the versions `seen` holds for its targets: the issue and every deferred issue of the story it reconciles, so a window sends the versions of the story's issues. The choice clears the stop before an offer leaves. REVIEW_ANYWAY retains findings and saves the rule's done state. ONE_MORE_ROUND offers a rework with the saved blocking findings, whose work is read next, in the Reworking rule's first mode and model; where no readable finding blocks, or no rule takes the issue to a rework, it offers a reader of the same work, in the Reading rule's first mode and model. It grants one more reading only at the limit. REWORK offers rework with the saved blocking findings and the operator's words, which it requires only when no saved finding blocks, in the given mode, agent and model or else the Reworking rule's first ones. A reading stopped as INVALID_FINDINGS, whose findings could not be read, or by a reader that ended FAILED or BLOCKED, takes ONE_MORE_ROUND, a new reader of the same build, and REVIEW_ANYWAY; it refuses REWORK as ReworkNeedsFindings, since nothing guides it. It keeps no findings, as no other stopped reading does, so it is known by that once a failed choice has renamed its reason NEXT_STEP_UNAVAILABLE. Neither counts a reading. Stopped or halted runs refuse choices, and so does an issue that joined another story whose run goes on with it (WorkNotAllowed). The body is at most 65536 bytes. */
@tag("plan")
@extension("x-mcp", "false the person chooses how a stopped reading goes on")
@returnsDoc("The current work and any still-valid offers.")
@route("/projects/{project}/issues/{issue}/reading")
@post
@summary("Choose how a stopped reading continues")
op chooseReading(
  ...Parameters.Project,
  ...Parameters.Issue,
  @body body: ReadingRequest,
):
  | ReadingReply
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchWork
  | Responses.RunConflict
  | Responses.MoveRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.RecordUnavailable
  | Responses.Unreachable;

/** Answers this description as JSON, converted from the YAML the planner was built with when it was built, member for member: every operation with its `x-mcp` marker, `true` for an operation an agent may call as a tool, or a string opening with `false` and the reason it is not offered to agents. A build whose description holds an operation without one marker fails. A task reads it in the task form too; its signature is judged for the project its certificate's principal names, as there is none in the path. */
@tag("service")
@extension(
  "x-mcp",
  "false the description itself, which a caller reads to make its tools"
)
@returnsDoc("The description the planner was built with.")
@route("/openapi")
@get
@summary("The planner's own description")
op getDescription():
  | Body<Record<unknown>>
  | Responses.Unauthorized
  | Responses.VerifierBusy;

/** Answers the board the planner holds in short, without reading the store anew: each story with its id, title, state and priority and each of its issues with its id, state, size and priority, in the board's order, the sub-issues below them following as the board lists them, then the issues no story names that are not sub-issues of an issue a story names. What it says of an item equals what the board says of it at the same revision. State and priority select each story's own fields and each loose issue's own fields; repository selects a story when any of its issues is of that repository, and a loose issue by its own repository. All of a selected story's issues are included. Values within a filter are alternatives; different filters must all match. Follow next until null with the same filters. A story is never split. Pages contain at most 60,000 JSON characters including their envelope, except an indivisible larger item, which is answered alone. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The board in short at the given revision.")
@route("/projects/{project}/outline")
@get
@summary("The board in short")
op getOutline(
  ...Parameters.Project,
  ...Parameters.PageLimit,
  ...Parameters.PageAfter,
  ...Parameters.ReadState,
  ...Parameters.ReadRepository,
  ...Parameters.ReadPriority,
):
  | Outline
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.PageConflict
  | Responses.PageTooLarge
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Attaches a file to an issue or a story: the planner uploads it to the tracker with the person's own access and adds one entry to the section Attachments of the item's text, made at the text's end when it is missing. An image is one line, `![name](address)`. Any other file is an entry of two parts: a list line with its name and size, then, after an empty line and indented by two spaces, `[name](address)` alone in a paragraph, since a tracker may give out a file only where its page shows the link alone. An entry a person wrote on one line, the link beside its size, is read too. The body is the file's bytes alone, and Content-Length is required. The board's `attachments` names the types taken, each with its largest size, and no file is larger than 25000000 bytes. A refusal given before the body was read (401, 403, 404, 411, 413 or 415) carries `Connection: close` and the planner closes the connection after it, so a caller reads the answer even when its sending breaks. `version` is compared before anything is uploaded (ItemChanged), and again when the entry is written. When the entry cannot be saved after the upload, the refusal names the address in `uploaded`: the file then stands at the tracker and no text links it. The entry is never put off by the planner itself, so a Busy of this call carries no `until`. Two cases are no refusal: when the tracker's answer to the write is lost and the text read again does not show the entry, the save is held for the person, as any text save is; and when the planner is stopped between taking the save and writing it, the caller gets no answer and the next start may still write the entry. An item the board does not hold, a story too, answers NoSuchIssue. The call takes no `requestKey`: one sent again after a lost answer may attach the file twice, so the caller reads the item first. The changes stream announces the new board as it does after any save. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@extension(
  "x-porelo-task",
  "false a task sends no file out of its container through the person's access to the tracker"
)
@returnsDoc("The file is attached.")
@route("/projects/{project}/items/{item}/attachments")
@post
@summary("Attach a file to an issue or a story")
op attachFile(
  ...Parameters.Project,
  ...Parameters.Item,

  /** The file's name, which becomes the link's words: at most 255 bytes in UTF-8, not starting with a dot, without `/`, `\`, a control character, a line or paragraph separator or a mark of the writing direction. Another one is refused (AttachmentRefused, reason `name`). */
  @minLength(1) @maxLength(255) @query(#{ explode: true }) name: string,

  /** The file's media type as `type/subtype`, without parameters; absent, the name's ending tells it. */
  @maxLength(255) @query(#{ explode: true }) type?: string,

  ...Parameters.ItemVersion,
  @header contentType: "application/octet-stream",
  @body file: FileBytes,
):
  | AttachmentSaved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.NotForAgents
  | Responses.NoSuchIssue
  | Responses.EditConflict
  | Responses.AttachmentLengthMissing
  | Responses.AttachmentTooLarge
  | Responses.AttachmentTypeRefused
  | Responses.AttachmentRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Answers one attached file as its bytes, read from the tracker with the person's own access. Only an attachment the item holds is fetched, never an address a caller names. The answer always carries Content-Length, and its Content-Type is the file's own, or application/octet-stream when the tracker names none. A file larger than the board's `attachments` allow, `image` for an image and `file` for any other, is not answered (AttachmentTooLarge). */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The file's bytes.")
@route("/projects/{project}/items/{item}/attachments/{attachment}")
@get
@summary("Fetch an attached file")
op fetchAttachment(
  ...Parameters.Project,
  ...Parameters.Item,
  ...Parameters.Attachment,
):
  | {
      @header contentType: "*/*";

      /** `attachment` with the file's name, as `filename` in ASCII and as `filename*` in UTF-8. */
      @header("Content-Disposition") contentDisposition: string;

      /** The file's address at the tracker, without a query and without a fragment. */
      @header("Content-Location") contentLocation: string;

      @body body: FileBytes;
    }
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchAttachment
  | Responses.AttachmentTooLarge
  | Responses.AttachmentNotGiven
  | Responses.NotOffered
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Takes an attachment's entry, with every line of it, out of the section Attachments of an issue's or a story's text, and the heading with its last entry. The file itself stays at the tracker, as `fileStays` says; the board's `attachments` may hold a `removalNote` to show the person before the call. A link elsewhere in the text is not taken out (AttachmentInText). The changes stream announces the new board as it does after any save. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("The entry is taken out; the file stays at the tracker.")
@route("/projects/{project}/items/{item}/attachments/{attachment}")
@delete
@summary("Take an attachment out of an issue or a story")
op removeAttachment(
  ...Parameters.Project,
  ...Parameters.Item,
  ...Parameters.Attachment,
  ...Parameters.ItemVersion,
):
  | AttachmentRemoved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchAttachment
  | Responses.EditConflict
  | Responses.AttachmentInText
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Answers one issue of the board the planner holds with its fields and its text split into the parts setIssueText writes, each by the same name; a part the text does not hold is absent. Its own sections are answered by heading in sections, and its loose leading paragraphs as exact target texts in paragraphs. A text whose sections cannot be told apart for certain answers parts, sections and paragraphs as null and the whole text in `text`, with the first thing to repair in `fault`. An id two issues share answers NoSuchIssue. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The issue at the given revision.")
@route("/projects/{project}/issues/{issue}/parts")
@get
@summary("Read one issue by its text's parts")
op getIssueParts(...Parameters.Project, ...Parameters.Issue):
  | IssueParts
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchIssue
  | Responses.ItemsDirectoryRefused
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Answers a question in the planner's own small language over views the planner computes from the board alone - issues, stories, blockers and breaches: `SELECT column, ... FROM view [WHERE condition] [ORDER BY column [ASC|DESC], ...]`. `SHOW VIEWS` and `SHOW COLUMNS FROM view` list the views and the columns with their types. Conditions take `=`, `<>`, `!=`, `<`, `<=`, `>`, `>=`, `[NOT] IN (...)`, `[NOT] BETWEEN a AND b`, `IS [NOT] NULL` and `[NOT] LIKE 'x%'` or `'%x'`, joined by `AND`, `OR`, `NOT` and parentheses; a comparison with a missing value is unknown and keeps the row out. There is no join, subquery, function, grouping, limit or write. The text is read at most 4000 characters; a refusal names the position and what was expected there. Rows come as arrays in the order of `columns`. A page ends at the last whole row under 60,000 JSON characters including its envelope, one row larger than that alone; follow `next` by sending the same `text` with it as `after` until it is null. A cursor is tied to the board's revision and is answered PageChanged once it moved. A view of queryPlans is refused UnknownView. A body that is no JSON object of a non-empty `text` and at most an `after`, or holds another member, is refused InvalidSettings. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The answer at the given revision and generation.")
@route("/projects/{project}/query")
@post
@summary("Ask the board a question")
op queryTracker(...Parameters.Project, @body body: QueryRequest):
  | QueryAnswer
  | Responses.QueryRefused
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.PageConflict
  | Responses.PageTooLarge
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Answers a question in the language of queryTracker, with the same limits, pages and refusals, over views the planner computes from its plans, its runs and the board: runs, runIssues, offers, plan, placements, planEvents and durations. `SHOW VIEWS` lists these views alone, and a view of queryTracker is refused UnknownView. A cursor is tied to the board's revision and the work record's generation and is answered PageChanged once either moved. The views show the caller what the caller may see, decided before the text runs. The view durations reads the minutes the board's finished issues hold in their Minutes field, never Porelo's records, so it answers also once the computer that ran the tasks is gone; it answers no rows in the mock mode. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The answer at the given revision and generation.")
@route("/projects/{project}/query/plans")
@post
@summary("Ask the plans and runs a question")
op queryPlans(...Parameters.Project, @body body: QueryRequest):
  | PlanQueryAnswer
  | Responses.QueryRefused
  | Responses.Unauthorized
  | Responses.OperationNotGranted
  | Responses.NoSuchProject
  | Responses.PageConflict
  | Responses.PageTooLarge
  | Responses.StoreRefused
  | Responses.BoardLoadingOrUnavailable
  | Responses.Unreachable;

/** Answers the breaches of the stories' rules as the board the planner holds computes them, the board's `rules` grouped: each with its rule, the story it concerns (null for a breach of an issue's own) and the issues it names, for an issue's own breach that issue first, in the board's order. The issues in no story are one breach. An empty list means the board breaks none. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The breaches at the given revision.")
@route("/projects/{project}/breaches")
@get
@summary("The breaches of the stories' rules")
op listBreaches(...Parameters.Project):
  | Breaches
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.ItemsDirectoryRefused
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Answers the stories and issues of the board the planner holds whose title or text holds every word given, matched without regard to case as a whole word, each with its id, kind, title, state and where the words were found: `title`, or the name of the text part as setIssueText names it, or `text` for a story's text and a text whose parts cannot be told apart. Stories come first, then issues, each in the board's order; at most 200 are answered per page and more says whether next is non-null. Follow next until null with the same words to reach every match. Pages contain at most 60,000 JSON characters including their envelope, except an indivisible larger match, which is answered alone. Nothing is read from the store anew. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The matching items at the given revision.")
@route("/projects/{project}/search")
@get
@summary("Find stories and issues by words")
op searchItems(
  ...Parameters.Project,
  ...Parameters.PageLimit,
  ...Parameters.PageAfter,

  @minItems(1)
  @maxItems(10)
  @query(#{ explode: true })
  words: SearchWord[],
):
  | SearchAnswer
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.PageConflict
  | Responses.PageTooLarge
  | Responses.StoreRefused
  | Responses.TrackerUnavailable
  | Responses.Unreachable;

/** Moves many issues and stories to their states in one call, by the rules saveMoves keeps: a story enters a working state only by its work, and is otherwise moved only to close it, through a waiting state's box (a State's `box`) from a state before it in the workflow, carrying its issues standing there, or to reopen it into the workflow's first state, unless no issue is left to it (none, or only issues closed as not planned): such a story moves to any open state before the pre-analysis, written as its own state, carrying none. It is moved into the pre-analysis by startAssistant alone, and to no state after it before it has an issue (MoveNotAllowed); a workflow without a pre-analysis moves it to any open state before the first measured one. A story closed as not planned closes its open issues with it; a reopened story moves none of its issues. The completed state, the workflow's first closed one, is the person's to set, in the window: a move of an issue or a story into it is refused (MoveNotAllowed). A task's move that names a closed state or a state behind a reading state (one later in the workflow's order than the first reading state, the state of a work rule whose role reads), as its destination or a state it passes, and any it sends while the project's work rules are not read, are each refused as that item's PersonOnly (403) before it is judged, wherever the item stands; the batch's other moves go on. The person's assistant alone may name an open state behind a reading state and a closed state after the first, as the head of this contract says. The planner previews the batch on the board as it stands and judges it by the rules at once, nothing waiting for the tracker: it answers each move the rules refuse with its refusal, and queues the rest as one save, which is written later in the order the project's saves were taken, as saveMoves' saves are; a move of an issue a task works on is queued like any other and stops no task: once it is written, the run asks the person about that issue. The moves are queued, not saved: the answer names every issue sent once, in the order sent: QUEUED when its move is queued, UNCHANGED when it stood there already, or REFUSED with the refusal as the call alone would have answered it; `save` names the queued save, and is absent when nothing was queued. getSave with that save id tells whether the moves were saved, with the revision, or held, and why. A queued save is judged on the board the preview read; a change by anyone else since at the parts a move writes or its rule read refuses that item alone when the save is written, and each move not saved then stays in `GET /projects/{project}/saves` with its own reason. An agent's and a window's save of the same item are written in the order taken. The JSON body is at most 65536 bytes. The changes stream announces the board when the save is queued, starts and ends. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("What was queued, left unchanged and refused, per issue.")
@route("/projects/{project}/states")
@post
@summary("Move many issues and stories to their states, queuing what the rules allow")
op moveIssues(...Parameters.Project, @body body: StateMoves):
  | (AcceptedResponse & MovesQueued)
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.RequestKeyReused
  | Responses.Busy;

/** Applies a board change in one call: new issues, each named by a key of the caller's, and changes of existing issues. Every item is judged by the rules the window's own calls keep (createIssue, setIssueText, setIssueFields, setWorker, setBlockedBy, setStoryIssues and moveIssues) against the board as it stands, before anything is written; then the new issues are made with their blockers. What an issue holds already is not written. The existing issues are read once before they are written, then each is written once, text, fields, worker and blockers together, and each story they join or raise once after them; the states follow. An issue changed since the board was read and before that read is refused with ItemChanged. GitHub has no conditional write: a size, estimate, priority, worker, blocker or story link that somebody else changes after that read is written over without an ItemChanged when the issue's write starts within 10 s of the read; an issue begun later is read again and refused. A text is read right before it is written. A blocker or story is named by an existing id or by a key of the same body, resolved to the id made for it. A key is never an id of the board and an issue is changed once in a body, else the whole body is refused (EditNotAllowed). Before anything is written every item is judged on what needs no write, by the rules of the calls named: each text part, each blocker (not the issue itself, an issue of the board or a new issue, none twice, none leading back through the board's blockers and the body's own), a story that is a story of the board, and a state of the workflow; the refusal is the one the call alone would give. An item refused never stops the others; an item whose blocker or story is a key of a refused item, one listed after it included, is refused naming that key (KeyRefused, item and key), and a key naming no item of the body is refused naming it (NoSuchKey, item and key). A refusal or failure of the store for one item never ends the call: the item is REFUSED with it, and once the store cannot be reached or is busy the items after it are refused with the same, untried. The call's time is 90 s times the planner's services limit factor from the call's start: no item starts once the call's time is spent, and an item started finishes all its steps; each item not started is REFUSED with CallTimeSpent (503, item, empty for a new issue; "Not started: the call's time was spent; send it again."), and the caller sends those items again. An item whose later step is refused after an earlier step of it was written is REFUSED as PartlySaved, `issues` naming it and the detail the steps that stand and the refusal of the next. The answer names every item once, new issues first in the order sent, each with its key, its id when it stands and SAVED, UNCHANGED or REFUSED with the refusal; SAVED is told by whether a step of the item wrote. A new open issue made above its story's priority, before review, raises the story in the same save, and the new issue's item names it in `raised`. Each item's title and parts are checked before anything is written, a new issue's whole, an existing issue's against the parts it holds: an item with a line that carries a date is REFUSED with TextDated, and one with a line naming who asked for it with TextNeedsConfirm unless the body carries `confirm: true`. A task's item, new or changed, that names a closed state of the workflow or a state behind a reading state (one later in the workflow's order than the first reading state, the state of a work rule whose role reads), as its state or one it passes, is REFUSED with PersonOnly (403, item and to) before it is judged, wherever the item stands, and so is any that names a state while the project's work rules are not read; the others go on. The person's assistant alone may name an open state behind a reading state and, for an existing issue, a closed state after the first, as the head of this contract says. The JSON body is at most 1056672 bytes. The changes stream announces the new board as it does after any save. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("What was saved and what refused, per item.")
@route("/projects/{project}/changes")
@post
@summary("Apply new and changed issues in one call")
op applyBoardChange(...Parameters.Project, @body body: BoardChange):
  | BatchSaved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.EditConflict
  | Responses.EditRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Sets the priority, size or story of many issues and the priority of stories, judged against the board as it stands by the rules setIssueFields, setStoryIssues and setPriority keep; a member left out stays as it is. What the rules allow is written as one command group, one command per write (an issue's fields, a story's issue list, a story's priority), each checked against the version of its items the board held when judged. A group refused as changed before any of its commands stood is judged again once on the board as it then stands; a second such refusal answers ItemChanged and writes nothing. A store refusal after some commands of the group stood answers PartlySaved (502), `issues` naming the items that stand and the detail what was saved and what was not; a refusal before any stood answers as that refusal alone. A story never stands below its open issues as the call leaves them: an issue given a priority above its story's, or joining a story of a lower priority, raises that story in the same group, and the issue's result names the stories raised in `raised`; a story that cannot be set refuses the issue instead. A story given a priority below the highest of its open issues as the call leaves them is refused (MoveNotAllowed, naming the issue), while a call that lowers the issues and their story together is saved. An issue given a story leaves its old story and joins the new one, as setStoryIssues moves it; work at it goes on. The answer names every item once, issues first, in the order sent: SAVED, UNCHANGED or REFUSED with the refusal; an item refused never stops the others, and no running work refuses the whole call. The JSON body is at most 65536 bytes. The changes stream announces the new board as it does after any save. */
@tag("tracker")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@returnsDoc("What was saved and what refused, per item.")
@route("/projects/{project}/fields")
@put
@summary("Set priority, size and story of many issues, and stories' priorities, in one command group")
op setFieldsOfMany(...Parameters.Project, @body body: ManyFields):
  | BatchSaved
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.BoardOperationNotGranted
  | Responses.NoSuchProject
  | Responses.EditConflict
  | Responses.EditRefused
  | Responses.NotOffered
  | Responses.SaveRefused
  | Responses.Busy
  | Responses.Unreachable;

/** Answers every plan of every project the planner plans on this computer, running, drafted or ended, each as a summary: its project, id, name, state and revision, its stories with their titles, how many issues its scope holds and how many of them are built (in review or later), its bounds, when it started and, for an ended plan, when it ended and why. For a plan that is not a draft it names the share of its time used, from its start to now or to when it ended, and the tokens its tasks used, its assistants' and deputies' among them, replaced ones included, cache reads included: the sum of Porelo's task records of every offer of the plan's runs, matched by the plan each run belongs to, and of every assistant and deputy whose key names the plan; absent, never 0, where a record holds no whole totals, where a task of the plan ran and no record names it, where Porelo does not answer, where a story of the plan was run again in another plan, or where the work record no longer holds a run of the plan. `needsYou` counts the items of getProjectWork's needsYou whose issue the plan's scope holds; an analysis is none of them, also that of a draft. A draft names the checks that stand before its release, each as a code and its words. Titles, the built count and a draft's checks come from the board the project's store holds and are absent while it holds none; the read never waits for a board or a writer. The plans are ordered by project name, then in the order they started or were drafted, the oldest first; several plans of one project, two running among them, stand side by side. A deleted draft is left out. A project whose plans' files cannot be read answers WorkRecordUnavailable (503) for the whole list. The mock mode answers five plans of its two open projects, its times counted from the read. Without the Matrix homeserver it answers PlansNeedHomeserver (403), naming no project, and while the installation cannot be read InstallationUnreadable (503), before anything is read; the mock mode answers as it always did. It is offered to the person's MCP and never to a task: a task's call answers NotForAgents (403) before its signature is judged, as its path names no project to hold the task's certificate to. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("Every plan of every project.")
@route("/plans")
@get
@summary("List every plan of every project")
op listPlans():
  | PlansList
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.RecordUnavailable;

/** Streams, as Server-Sent Events, that a plan of any project the planner plans on this computer changed, so the reader lists the plans again with listPlans. Event `plans`, its `id` and its `data` `{"number": n}` the number of the last change, which only grows, comes first on each connection and again after any plan of any project changed: an event of a plan written, as a plan started, changed, ended as built or by the person, renamed, an issue of it moved on the board, or a draft made, changed, released or deleted. Changes that come within a moment of each other are told by one event. It carries no plan, and a value that changes with no event of a plan, such as the tokens a plan used or a running plan whose end passed, stays as last listed. A comment line `: keep-alive` comes every 15 s while nothing changes. A reader reads the list on each event, the first of each connection included, since a change may come between its last read and the connection. In the mock mode a rename of its plan and a reset are changes. Without the Matrix homeserver it answers PlansNeedHomeserver (403), naming no project, and while the installation cannot be read InstallationUnreadable (503), before the stream starts; the mock mode answers as it always did. A task's call answers NotForAgents (403) before its signature is judged. */
@tag("plan")
@extension(
  "x-mcp",
  "false the stream of the plans' changes, which the window's Plans page follows"
)
@returnsDoc("The stream; each event's data is `{\"number\": n}`.")
@route("/plans/events")
@get
@summary("Follow the changes of every plan")
op getPlansEvents():
  | {
      @header contentType: "text/event-stream";
      @body body: string;
    }
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.RecordUnavailable;

/** Lists every plan of the project, running, ended or still a draft, in the order they started or, for a draft, were drafted, the oldest first: each with its id, its name where the person gave one, its state, when it started and, for an ended plan, when it ended; a deleted draft is left out. A plan starts from the release of its draft and a Start on a story enters none, so several plans of one project may run at once; a plan is read, ended, renamed, previewed and given inputs under `/projects/{project}/plans/{plan}`. A project that never had a plan answers an empty list. A read never waits for a writer. The mock mode lists its fixed plan. Without the Matrix homeserver it answers PlansNeedHomeserver (403), a task's tool call as well, and while the installation cannot be read InstallationUnreadable (503), before its request is read; the mock mode answers as it always did. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The project's plans.")
@route("/projects/{project}/plans")
@get
@summary("List the project's plans")
op getProjectPlans(...Parameters.Project):
  | PlanList
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoSuchProject
  | Responses.RecordUnavailable;

/** Answers of each issue of the board the planner holds whether a draft can release it, and if not, why, by the rules getDraft checks a draft's issues by, so the person picks what can be planned. With `text` it answers only the issues in which every part of it is found, as a part of a word and without regard to case, anywhere in the story's id and title and the issue's id, title and text together, unlike searchItems, which finds whole words in one item; without it every issue of the board. The text is split at blanks; one of blanks alone is refused as InvalidName (400). The answer is one, in no pages. Nothing is read from the store anew and nothing is written. Without the Matrix homeserver it answers PlansNeedHomeserver (403), and while the installation cannot be read InstallationUnreadable (503), before its request is read. While the planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds. */
@tag("plan")
@extension("x-mcp", "false a plan is drafted by the person")
@returnsDoc("Each issue of the board, with what stands against planning it.")
@route("/projects/{project}/plan-candidates")
@get
@summary("Read which issues of the board a draft can release")
op planCandidates(
  ...Parameters.Project,

  /** What to look for, split at blanks; left out, every issue is answered. */
  @minLength(1) @maxLength(1000) @query(#{ explode: true }) text?: string,
):
  | PlanCandidates
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoSuchProject
  | Responses.ItemsDirectoryRefused
  | Responses.StoreRefused
  | Responses.BoardLoadingOrUnavailable
  | Responses.Unreachable;

/** Makes a draft of a new plan from the issues the person chose, sub-issues included, of one story, several or none, and answers it under the id the planner made for it, as a plan's id is always made; the draft is then read, changed, deleted and released under `/projects/{project}/plans/{plan}`. A draft is a plan of its own in state DRAFT, kept in that plan's log across a restart, so a project holds several drafts beside its running plans. Its bounds are the work rules' `plan`, else the planner's defaults, as a plan started by a run takes them. The change is one DRAFT_CHANGED event of the person's; nothing runs, nothing is written on the board, and no store or tracker is asked beside the board as last read, on which the answer names the draft's open checks and places its plan as getDraft does. Where the work rules name a working state whose rule asks for an analysis or an estimate, the draft's stories are analyzed whole: the change makes an analysis of them in the analysis module, starting nothing, whose chat is the draft's `plan-<plan id>` and whose agents set the plan's order themselves; the person starts it from the analysis's page. A change of the draft's stories ends the analysis it had, its agents stopped, and makes a new one over the new stories, also after the old one was accepted; a draft of issues of no story alone has no analysis. An analysis that could not be made refuses nothing: the draft stands with the open check ANALYSIS_NOT_MADE, and the person's next read of it and its release try again. A draft whose id gives no chat name Porelo takes is refused as InvalidSettings (400), writing nothing. An issue named twice, an id of no form, or more than 500 issues are refused as InvalidSettings (400). Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read. The mock mode keeps no draft and answers NoPlan (404). */
@tag("plan")
@extension("x-mcp", "false a plan is drafted by the person")
@returnsDoc("The new draft with its open checks and its plan placed.")
@route("/projects/{project}/plans")
@post
@summary("Draft a new plan from chosen issues")
op createDraft(...Parameters.Project, @body body: PlanDraftCreateRequest):
  | PlanDraft
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.RecordUnavailable;

/** Answers the plan the path names, running or ended, as getProjectPlans lists it. It names the plan's id, state and revision, its bounds (an end and a usage in tokens, from the work rules' `plan` or else the planner's defaults of 12 hours and 600,000,000 tokens, cache reads included), the reasons it is held, and for each story of its scope the baseline frozen when the story joined, the end its estimates give, the end with every issue at its 80th percentile where that is measured, and the milestones reached. Ends use throughput measured in earlier ordinary plans of the current duration model; calibration names the frozen factor and sample counts. Each story or issue of no story also names its first planned end, first reached review time and offBy in minutes, positive when late, null while unknown. With `placements=true` it also names each group's placement, its lane, kind, order and reason, whether it starts now, and its forecast start and end where it has a time, for a running plan the work that is done in `done`, and the agents responsible in the plan in `agents`; a reader ignores a placement kind it does not know. A plan starts from the release of its draft, and a Start on a story enters no plan and joins none. It ends when the person ends it (ENDED_BY_PERSON), once the board shows every issue of its scope in review or later or closed (ENDED_REVIEWED), or at its end time (ENDED_TIME); its running tasks go on, nothing more of it starts, and it never runs again. A read never waits for a recompute: it answers the plan as last computed. The plan names no person and no account: a maker is a kind, and a task is named by its role and its offer. A plan id of no form answers InvalidName (400), and one the project does not hold NoPlan (404). The mock mode answers a fixed plan of agent lanes, its times counted from the read, under the id `mock-plan`. Without the Matrix homeserver it answers PlansNeedHomeserver (403), a task's tool call as well, and while the installation cannot be read InstallationUnreadable (503), before its request is read; the mock mode answers as it always did. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The plan as last computed.")
@route("/projects/{project}/plans/{plan}")
@get
@summary("Read one plan of the project")
op getPlan(
  ...Parameters.Project,
  ...Parameters.Plan,

  /** Whether the answer names the groups' placements. */
  @query(#{ explode: true }) placements?: boolean = false,
):
  | Plan
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.RecordUnavailable;

/** Ends the plan the path names while it runs, as the person decides: the plan's state becomes ENDED with the reason that the person ended it. Tasks that run go on; groups not started stay not started and join a later plan only by the person. `seen` names the plan's revision the person saw; another revision is refused as PlanChanged (409). Answers the plan as it then stands. Answers NoPlan (404) for a plan the project does not hold or one that no longer runs; the project's other plans stay as they are. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read; the mock mode answers as it always did. */
@tag("plan")
@extension("x-mcp", "false a plan is ended by the person")
@returnsDoc("The plan as ended.")
@route("/projects/{project}/plans/{plan}/end")
@post
@summary("End a running plan")
op endPlan(
  ...Parameters.Project,
  ...Parameters.Plan,
  @body body: PlanEndRequest,
):
  | Plan
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.PlanConflict
  | Responses.RecordUnavailable;

/** Answers the events of the plan the path names from a revision on, in revision order: each change of the plan with its time, maker, reason with code and text, the rule or right where one applies, its subject and what changed. A page holds whole events, at least one, its JSON under 60,000 characters; `next` is the revision to pass as `since` for the following page, absent on the last page, and pages followed by `next` skip no event. A revision the planner no longer keeps answers RevisionGone (410) with the oldest kept revision in `parameters.oldest`, never an empty page; so does a later page whose `since` was dropped after the page before it. An item of the plan's scope moved by a save of the planner while the plan runs is an event ISSUE_MOVED with its story, `from` and `to`, made by the person (reason MOVED), by a task named by its role and its offer (MOVED), or, for a run's own save, by the planner as one event of the save (SAVED). A save by the person or a task is named in `save` by its id and in `number` by its place among the project's ended saves; its moves are read from the kept saves in the order they ended and written once each, also when the planner stops right after the save. A story's move that follows from such a save names its `save` alone. A move a read of the tracker finds that no save of the planner made is made by OUTSIDE (MOVED_OUTSIDE), as is a move whose save is kept no more. A task whose offer the planner's record does not hold is named by the label its call was certified under in `task`, without a `role`. A deputy's write on the board that names no reason code is refused as ReasonMissing (400); answerNeedsYou, changePlanInputs and splitStory take their reason in words. Events name ids of runs, offers and saves only, nothing bound to an account. A `since` that is not one whole number from 1 on answers InvalidName (400), and a plan the project does not hold NoPlan (404). Without the Matrix homeserver it answers PlansNeedHomeserver (403), a task's tool call as well, and while the installation cannot be read InstallationUnreadable (503), before its request is read; the mock mode answers as it always did. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("One page of the plan's events.")
@route("/projects/{project}/plans/{plan}/events")
@get
@summary("Read one plan's events")
op getPlanEvents(
  ...Parameters.Project,
  ...Parameters.Plan,

  /** The first revision wanted. */
  @minValue(1) @query(#{ explode: true }) since: int64,
):
  | PlanEvents
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.RevisionGone
  | Responses.RecordUnavailable;

/** Answers what happened under the plan the path names, running or ended, from a revision on: its events in the groups a person reads them in, each with its maker, reason and rule, and on the last page the usage and each story's ends. Without `since` the person's call starts after the revision they marked as read, or at the plan's start while they marked none, and a task's call at the plan's start. Reading never moves the mark. A page holds whole entries, at least one where any is left, its JSON under 60,000 characters. A revision the planner no longer keeps answers RevisionGone (410) with the oldest kept revision in `parameters.oldest`, also without `since` when the revision it would start at is kept no more. Answers NoPlan (404) for a draft and for a plan the project does not hold. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("One page of the plan's report.")
@route("/projects/{project}/plans/{plan}/report")
@get
@summary("Read what happened under one plan")
op getPlanReport(
  ...Parameters.Project,
  ...Parameters.Plan,

  /** The first revision wanted. */
  @minValue(1) @query(#{ explode: true }) since?: int64,
):
  | PlanReport
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.RevisionGone
  | Responses.RecordUnavailable;

/** Answers the running work of the plan the path names: its runs, as getProjectWork gives them, and the items of its own issues that ask the person, each with the versions an answer sends back and the answers the plan's deputy may give now. An item asking with START_REFUSED carries the cause in `startRefusal`. An ended plan answers empty lists. A task needs the right `decide` and has to belong to the plan; the person's call is judged for neither. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@extension("x-needs-right", "decide")
@returnsDoc("The plan's running work.")
@route("/projects/{project}/plans/{plan}/work")
@get
@summary("Read one plan's running work")
op getPlanWork(
  ...Parameters.Project,
  ...Parameters.Plan,
):
  | PlanRunningWork
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.DeputyForbidden
  | Responses.NotOfThisPlan
  | Responses.DeputyUnavailable;

/** Answers what the watch of the plan the path names sees now: its tasks at work, each with the last sign of its work, and the findings that passed their bound. It is computed at each call and changes nothing. An ended plan answers empty lists. Every task of the plan may read it, and no task of another; the person's call is not judged for that. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("What the plan's watch sees.")
@route("/projects/{project}/plans/{plan}/watch")
@get
@summary("Read one plan's watch")
op getPlanWatch(
  ...Parameters.Project,
  ...Parameters.Plan,
):
  | PlanWatch
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NotOfThisPlan
  | Responses.DeputyUnavailable;

/** Answers an item of the plan's own issue in place of the person. `seen` names the versions getPlanWork gave; an item that moved since is refused as ItemMoved, and nothing is written. The answer is one event of the plan, with its maker and reason; it starts nothing by itself, the plan places the issue's work anew. The same answer of the same caller on the same versions counts once and answers the revision of the first. From a task, RETRY_START, OFFER_REWORK and RETURN_TO_WORKING are each taken as often for an issue in the plan as the work rules allow (`deputy.retries`), then the item is the person's alone. LEAVE leaves the item to the person, and it goes on asking. A plan over a usage bound of its own takes LEAVE alone; every other answer is refused as PlanNotRunning with the state HELD. A task needs the right `decide` and has to belong to the plan; the person's call is judged for neither. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@extension("x-needs-right", "decide")
@returnsDoc("The answer as kept.")
@route("/projects/{project}/plans/{plan}/issues/{issue}/needs-you")
@post
@summary("Answer an item that asks the person")
op answerNeedsYou(
  ...Parameters.Project,
  ...Parameters.Plan,
  ...Parameters.Issue,
  @body body: NeedAnswerRequest,
):
  | NeedAnswered
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.NeedForbidden
  | Responses.NoSuchNeed
  | Responses.NeedConflict
  | Responses.SaveRefused
  | Responses.DeputyUnavailable
  | Responses.Unreachable;

/** Reports a task of the plan that stalls or breaks a rule. STALLED and ROUNDS_EXCEEDED have to stand in the plan's watch at this moment. The task is stopped through Porelo and its issues ask the person with STOPPED_ON_REPORT; once the plan's stops of the hour are used up, the task works on, and while Porelo has not confirmed the stop or holds it, the stop is pending or held; its issues ask the person all the same, and the answer is PERSON_ASKED. `seen` is the task's mark of getPlanWatch; one that moved since is refused as ItemMoved. The same report of the same caller on the same mark counts once. Only a task calls it: over planner.sock it answers 404 with an empty body, since the person stops a task in the window. The task needs the right `decide` and has to belong to the plan. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@extension("x-needs-right", "decide")
@returnsDoc("What became of the report.")
@route("/projects/{project}/plans/{plan}/tasks/{task}/report")
@post
@summary("Report a task of the plan")
op reportTask(
  ...Parameters.Project,
  ...Parameters.Plan,

  /** The task, as getPlanWatch names it. */
  @path task: TaskLabel,

  @body body: TaskReportRequest,
):
  | TaskReported
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.DeputyForbidden
  | Responses.NoSuchTask
  | Responses.ReportConflict
  | Responses.DeputyUnavailable;

/** Marks the report of the plan the path names, running or ended, as read up to a revision. Each plan has one mark, which only moves forward: a lower revision answers the mark as it stands, and one above the plan's own is refused as InvalidInput (400). It is no event, and the plan's revision stays. Answers NoPlan (404) for a draft and for a plan the project does not hold. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read. */
@tag("plan")
@extension("x-mcp", "false what is read is the person's to say")
@returnsDoc("The mark as it stands.")
@route("/projects/{project}/plans/{plan}/report/read")
@put
@summary("Mark a plan's report as read")
op markPlanRead(
  ...Parameters.Project,
  ...Parameters.Plan,
  @body body: PlanReadRequest,
):
  | PlanReadMark
  | Responses.PlanReadRefused
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.RecordUnavailable;

/** Sets the inputs the person chooses of the plan the path names, while it runs: the order of its issues, sub-agents per lane, the WIP limit, the end, the usage bound in tokens in total and per model, and per story how many issues and minutes the assistant may add; a member left out stays as it is. `seen` names the plan's revision the person saw; another revision is refused as PlanChanged (409). An issue of the order the plan does not hold or that is named twice, or sub-agents above 4 for a lane, are refused as InvalidInput (400), and an end other than the plan's and more than 168 hours after now as InvalidSettings (400), also for a plan the project does not hold. The change is one INPUT_CHANGED event of the person's; the groups are then placed anew, each change of a placement or of a story's forecast ends one PLACED event of the planner's that names the INPUT_CHANGED event's revision in `movedBy`. Nothing is written on the board: the order is the plan's own, and the board's priorities stay. Answers the placements the inputs give, at the plan's revision after them. Answers NoPlan (404) for a plan the project does not hold or one that no longer runs. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read; the mock mode answers as it always did. */
@tag("plan")
@extension("x-mcp", "false a plan's inputs are the person's to set")
@returnsDoc("The placements the inputs give.")
@route("/projects/{project}/plans/{plan}/inputs")
@patch
@summary("Set a running plan's inputs")
op setPlanInputs(
  ...Parameters.Project,
  ...Parameters.Plan,
  @body body: PlanInputsRequest,
):
  | PlanPlacements
  | Responses.PlanInputRefused
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.PlanConflict
  | Responses.RecordUnavailable;

/** Changes one input of the plan the path names in place of the person, while it runs: what is left of an issue, a blocker that counts in this plan alone, the sub-agents of a lane or the WIP limit. It moves no issue, sets no order, end, usage or scope, and writes nothing on the tracker. The change is one INPUT_CHANGED event with its maker and reason; the groups are then placed anew. `seen` is refused as PlanChanged only where an input, the scope or the plan's state changed after it; placements and the events of tasks do not count. A `seen` the plan no longer keeps the events from is refused so too, one above the plan's revision as InvalidInput. The same call of the same task, its body the same, counts once: sent again it is judged by nothing anew, and answers the revision of the first with the placements as they stand now. After a lost answer read the plan's events from the revision in `seen`, or send the same call again. Sub-agents and the WIP limit go at most as high as the person set them; where the person set no WIP limit, any may be set. A value the person sets makes the assistant's go. Only a task calls it: over planner.sock it answers 404 with an empty body, since the person sets inputs with setPlanInputs. The task needs the right `plan` and has to belong to the plan. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@extension("x-needs-right", "plan")
@returnsDoc("The placements the change gives.")
@route("/projects/{project}/plans/{plan}/inputs")
@post
@summary("Change one input of a running plan")
op changePlanInputs(
  ...Parameters.Project,
  ...Parameters.Plan,
  @body body: PlanInputChangeRequest,
):
  | PlanPlacements
  | Responses.PlanInputChangeRefused
  | Responses.Unauthorized
  | Responses.DeputyForbidden
  | Responses.NotOfThisPlan
  | Responses.PlanInputChangeConflict
  | Responses.DeputyUnavailable;

/** Splits a story of the plan the path names, while it runs, into new issues. Each is made in the story with its estimate, stands in the workflow's Backlog state and joins this plan and no other; its tasks draw on the keys the plan's stock has left. The new issues count against the bound the person set for the story in this plan, in issues and minutes, by what the tracker took; a split past it, or of a story without a bound, is refused as BoundReached before anything is made. What createIssue would refuse of one issue, such as a repository the project does not have or a text that names who asked for it, is that issue's refusal in the answer, and the others stand; priority, worker and labels are what createIssue gives an issue sent without them. `seen` is judged as changePlanInputs judges it, and the same call of the same task, its body the same, makes no second issue, is judged by nothing anew and answers what became of the first. One split of a plan is open at a time: another one is refused as Busy until it is known of each issue of the first whether it stands. After a lost answer send the same call again. Only a task calls it: over planner.sock it answers 404 with an empty body. The task needs the right `plan` and has to belong to the plan. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "write")
@extension("x-needs-right", "plan")
@returnsDoc("What became of each new issue.")
@route("/projects/{project}/plans/{plan}/stories/{story}/split")
@post
@summary("Split a story of a running plan into new issues")
op splitStory(
  ...Parameters.Project,
  ...Parameters.Plan,
  ...Parameters.Story,
  @body body: PlanSplitRequest,
):
  | PlanSplit
  | Responses.PlanSplitRefused
  | Responses.Unauthorized
  | Responses.DeputyForbidden
  | Responses.NotOfThisPlan
  | Responses.PlanSplitConflict
  | Responses.DeputyUnavailable;

/** Computes the plan the path names, while it runs, as given inputs would place it, and with `story` as a further story of the board joined, without saving anything: no event, no revision and no change of the board; the plan reads the same before and after. The inputs are those setPlanInputs takes, without `seen`, a member left out standing as it is; setPlanInputs stays the person's, in the window. `seen` names the plan's revision the caller saw. Answers the revision the preview was computed at, each story's ends and milestones, the critical path as the groups whose placement is `critical` in the order they end, and each group placed both in the plan and in the preview whose lane, start or end differs, with where it stands and where it would stand; with `placements=true` also every placement, as setPlanInputs with the same inputs would answer them. A revision other than `seen` is refused as PlanChanged (409): read the plan again and preview anew, never retry the same call. A story the board does not hold, an issue of the order that neither the plan nor the further story holds, one named twice, or sub-agents above 4 for a lane are refused as InvalidInput (400), a further story's id of no form as InvalidName (400), a body of another shape, or an end other than the plan's and more than 168 hours after now, as InvalidSettings (400). Answers NoPlan (404) for a plan the project does not hold or one that no longer runs. The mock mode answers its fixed plan, nothing moved. Without the Matrix homeserver it answers PlansNeedHomeserver (403), a task's tool call as well, and while the installation cannot be read InstallationUnreadable (503), before its request is read; the mock mode answers as it always did. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The plan as the inputs would place it; nothing saved.")
@route("/projects/{project}/plans/{plan}/preview")
@post
@summary("Preview a running plan under given inputs")
op previewPlan(
  ...Parameters.Project,
  ...Parameters.Plan,

  /** Whether the answer names every placement. */
  @query(#{ explode: true }) placements?: boolean = false,

  @body body: PlanPreviewRequest,
):
  | PlanPreview
  | Responses.PlanInputRefused
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.PlanConflict
  | Responses.RecordUnavailable;

/** Gives the plan the path names, while it runs, the name the person chose. `seen` names the plan's revision the person saw; another revision is refused as PlanChanged (409), and the person reads the plan again. A name that is empty, only blanks, longer than 120 code points, or holds a control character, a line or paragraph separator or an unpaired surrogate is refused as InvalidInput (400). The change is one PLAN_RENAMED event of the person's in the plan's log, its change naming the new name in `name`; it places nothing anew, writes nothing on the board and reaches no store or tracker. Answers the plan, without its placements, at its revision after the rename. Answers NoPlan (404) for a plan the project does not hold or one that no longer runs. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read; the mock mode answers as it always did. */
@tag("plan")
@extension("x-mcp", "false a plan's name is the person's to set")
@returnsDoc("The plan with its new name.")
@route("/projects/{project}/plans/{plan}/name")
@put
@summary("Rename a running plan")
op renamePlan(
  ...Parameters.Project,
  ...Parameters.Plan,
  @body body: PlanRenameRequest,
):
  | Plan
  | Responses.PlanNameRefused
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.PlanConflict
  | Responses.RecordUnavailable;

/** Switches the deputy of the plan the path names on or off, while the plan runs, also while it is held. The plan goes on either way and never waits for its deputy. Switched on, a deputy starts by itself once it can, and until then `deputy` of the plan says why it does not run. Switched off, its key names no task of the plan from that write on, so each later answer and report of it, and its read of the plan's work and watch, is refused as NotThisPlan (404), and each other write of it, on the board too, as OperationNotGranted (403); none of them changes anything. What was taken before stands, and its task is stopped; until it is gone, the other reads its grant allows go on. The switch keeps its value while the work rules name no role of a deputy, when none runs, and holds again once they name one. The change is one DEPUTY_SWITCHED_ON or DEPUTY_SWITCHED_OFF event of the person's in the plan's log, its subject the plan's id and its change empty. The value the plan has already changes nothing and writes no event, so a call whose answer was lost may be sent again. Answers the plan, without its placements. Answers NoPlan (404) for a plan the project does not hold, a draft or one that no longer runs, judged first, and InvalidSettings (400) for either value where the work rules name no role of a deputy. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read. */
@tag("plan")
@extension("x-mcp", "false a plan's deputy is the person's to switch")
@returnsDoc("The plan with its deputy as switched.")
@route("/projects/{project}/plans/{plan}/deputy")
@put
@summary("Switch a running plan's deputy on or off")
op switchDeputy(
  ...Parameters.Project,
  ...Parameters.Plan,
  @body body: PlanDeputyRequest,
):
  | Plan
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.RecordUnavailable;

/** Answers the variants the person kept of the plan the path names, ordered by name, each with its inputs, the estimates and the calibration it was computed with and the ends it gave then. A variant is no plan: nothing of it runs, is placed or reaches the board. What a variant gives now is previewPlan with its `inputs`. A plan that ended has none, since they are dropped with it, and answers an empty list. Answers NoPlan (404) for a draft and for a plan the project does not hold. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read. */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("One page of the plan's variants.")
@route("/projects/{project}/plans/{plan}/variants")
@get
@summary("Read a plan's variants")
op getVariants(
  ...Parameters.Project,
  ...Parameters.Plan,

  /** The name the page starts after, as `next` of the page before gave it. */
  @minLength(1) @maxLength(120) @query(#{ explode: true }) after?: string,
):
  | PlanVariants
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.RecordUnavailable;

/** Keeps inputs of the plan the path names, while it runs, as a variant under the name given, computed as previewPlan computes them. A plan keeps at most 10 variants, each of at most 64 KiB. The same name and inputs at an unchanged plan answer the variant as kept; another content under a kept name replaces it. It is no event, and the plan's revision stays. `seen` names the plan's revision the person saw; another revision is refused as PlanChanged (409). Inputs are refused as setPlanInputs refuses them, and a name as renamePlan does. An eleventh name is refused as VariantLimit (409), a variant over 64 KiB as VariantTooLarge (400), each with the limit in `parameters.most`. Answers NoPlan (404) for a plan that does not run or that the project does not hold. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read. */
@tag("plan")
@extension("x-mcp", "false a plan's variants are the person's to keep")
@returnsDoc("The variant as kept.")
@route("/projects/{project}/plans/{plan}/variants")
@put
@summary("Keep a variant of a running plan")
op putVariant(
  ...Parameters.Project,
  ...Parameters.Plan,
  @body body: PlanVariantRequest,
):
  | PlanVariant
  | Responses.PlanVariantRefused
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.PlanVariantConflict
  | Responses.RecordUnavailable;

/** Removes the variant `name` names from the plan the path names, while it runs. It is no event, and the plan's revision stays. Answers NoVariant (404) for a name the plan does not hold, and NoPlan (404) for a plan that does not run or that the project does not hold. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read. */
@tag("plan")
@extension("x-mcp", "false a plan's variants are the person's to remove")
@route("/projects/{project}/plans/{plan}/variants")
@delete
@summary("Remove a variant of a running plan")
op removeVariant(
  ...Parameters.Project,
  ...Parameters.Plan,

  /** The variant's name. */
  @minLength(1) @maxLength(120) @query(#{ explode: true }) name: string,
):
  | {
      @statusCode _: 204;
    }
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoVariant
  | Responses.RecordUnavailable;

/** Makes the inputs of the variant `name` names those of the plan the path names, while it runs, as setPlanInputs would set them: one INPUT_CHANGED event of the person's, its change naming the variant in `variant`, and the groups placed anew. An issue the plan no longer holds is left out of the order; one the variant does not name keeps its place after the named ones. The variant stays. Refused as InvalidInput (400) are a name against the rules, a variant whose end differs from the plan's and is not after now, since taking it would end the plan, and a change too large for one event of the plan's log; a variant whose end differs from the plan's and is more than 168 hours after now is refused as InvalidSettings (400). `seen` names the plan's revision the person saw; another revision is refused as PlanChanged (409). Answers the placements the inputs give, at the plan's revision after them. Answers NoVariant (404) for a name the plan does not hold, and NoPlan (404) for a plan that does not run or that the project does not hold. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read. */
@tag("plan")
@extension("x-mcp", "false a plan's inputs are the person's to set")
@returnsDoc("The placements the variant's inputs give.")
@route("/projects/{project}/plans/{plan}/variants/take")
@post
@summary("Take a variant's inputs over into its plan")
op takeVariant(
  ...Parameters.Project,
  ...Parameters.Plan,
  @body body: PlanVariantTakeRequest,
):
  | PlanPlacements
  | Responses.PlanVariantTakeRefused
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoVariant
  | Responses.PlanConflict
  | Responses.RecordUnavailable;

/** Deletes the draft the path names, at the revision `seen` names; another revision is refused as PlanChanged (409). The draft ends as one PLAN_ENDED event of the person's with the reason DRAFT_DELETED before it ever ran; its log is kept, and no plan path answers it after: getProjectPlans and listPlans leave it out, and every other path answers NoPlan (404). Nothing is written on the board. Answers NoPlan (404) for a plan the project does not hold, one that is no draft, and a draft already deleted. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read. The mock mode keeps no draft and answers NoPlan (404). */
@tag("plan")
@extension("x-mcp", "false a plan is drafted by the person")
@returnsDoc("The draft is deleted.")
@route("/projects/{project}/plans/{plan}/draft")
@delete
@summary("Delete a draft")
op deleteDraft(
  ...Parameters.Project,
  ...Parameters.Plan,

  /** The draft's revision the person saw. */
  @minValue(1) @query(#{ explode: true }) seen: int64,
):
  | {
      @statusCode _: 204;
    }
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.PlanConflict
  | Responses.RecordUnavailable;

/** Answers the draft the path names: its id, its name where the person gave one, its revision, its issues in the person's order, each with its story or none, and each open check on the board as last read: a project whose board has no text field Plan, which a released plan marks its issues in (NO_PLAN_FIELD, once, on the draft's first issue, with no way to settle it in the draft: the person adds the text field Plan to the project's board, and a project kept in a local directory keeps no plans), an issue the board does not hold (NOT_ON_BOARD), one its story does not hold (NOT_IN_STORY), one outside the backlog state (NOT_IN_BACKLOG), one without an estimate (NO_ESTIMATE), one waiting on an issue not done that neither the draft nor a running plan holds and that stands in no working state of the workflow (DEPENDENCY_OUTSIDE, settled by taking that issue in or leaving the checked one out; a blocker in a working state, worked here or by the planner of another computer, is waited for in the plan), one whose field Plan, its parent's or an open sub-issue's names another plan of any computer, or holds a text that is no plan's mark (HELD_BY_PLAN), and one whose story, or which as an issue of no story, another running plan of this planner holds, by its run or by its scope before its runs are ordered, until that plan ends (STORY_HELD), and, last, where the work rules ask for an analysis and the draft holds a story, a draft whose analysis is not accepted (ANALYSIS_NOT_ACCEPTED, once, on the draft's first issue, naming the analysis, settled in the analysis by its acceptance and not in the draft), or for which none could be made (ANALYSIS_NOT_MADE, once, on the draft's first issue, with the reason where one is kept), each with what it names and how the person settles it. `draftAnalysis` names the draft's analysis. Where the work rules ask for one, the draft holds a story and none stands, the person's read tries once more to make it, starting nothing; a task's read makes none and answers the check as it stands. Its agents set the plan's order as revisions of the draft by the planner: a move of an issue to a place in the order, and a blocker between two of its issues, which the draft keeps and its plan is placed by; the board is not written. Each such revision is one DRAFT_CHANGED event of the planner's whose reason names the agent. A story whose other issue a task of no plan, or of an ended plan, works is held by none: its issue starts in the plan beside that work. It also answers the plan a release now would start, placed as a running plan is, each open issue counted as ready to start: an open check stops no placement, and placing it writes nothing, no event, no mark on the board and no order; a read writes nothing on the board. A draft is the person's choice in the making: nothing of it runs, and it is not to be acted on, by a task least of all, until the person releases it. Answers NoPlan (404) for a plan the project does not hold, one that is no draft, and a deleted draft. Without the Matrix homeserver it answers PlansNeedHomeserver (403), a task's tool call as well, and while the installation cannot be read InstallationUnreadable (503), before its request is read. The mock mode keeps no draft and answers NoPlan (404). */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The draft with its open checks and its plan placed.")
@route("/projects/{project}/plans/{plan}/draft")
@get
@summary("Read a plan's draft with its open checks and its plan placed")
op getDraft(
  ...Parameters.Project,
  ...Parameters.Plan,

  /** Whether the draft's plan names its placements; `false` leaves them out, for a short answer. */
  @query(#{ explode: true }) placements?: boolean = true,
):
  | PlanDraft
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.RecordUnavailable;

/** Sets the issues of the draft the path names as the person chose them, each with its story or none, in the person's order, and the work mode chosen for each story and issue of no story, which its release orders it in. `seen` names the draft's revision the person saw; another revision is refused as PlanChanged (409), judged before the modes. The change is one DRAFT_CHANGED event of the person's, which sets the draft's bounds anew from the work rules and keeps a choice only for a run its issues still name; a run the request names no mode for takes the plan's default, which follows the work rules. Nothing runs and nothing is written on the board. Answers the draft with its open checks and its plan placed, as getDraft does. The blockers the analysis's agents set between the draft's issues stay where both issues stay in it. Where the work rules name a working state whose rule asks for an analysis or an estimate, the draft's stories are analyzed whole: the change makes an analysis of them in the analysis module, starting nothing, whose chat is the draft's `plan-<plan id>` and whose agents set the plan's order themselves, keeping the draft's modes; the person starts it from the analysis's page. A change of the draft's stories ends the analysis it had, its agents stopped, and makes a new one over the new stories, also after the old one was accepted; a draft of issues of no story alone has no analysis. An analysis that could not be made refuses nothing: the draft stands with the open check ANALYSIS_NOT_MADE, and the person's next read of it and its release try again. A draft whose id gives no chat name Porelo takes is refused as InvalidSettings (400), writing nothing. An issue named twice, an id of no form, or more than 500 issues, and a mode for a run the issues do not name, named twice, or one its work rule does not offer are refused as InvalidSettings (400). Answers NoPlan (404) for a plan the project does not hold, one that is no draft, and a deleted draft; a new draft is made by createDraft. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read. The mock mode keeps no draft and answers NoPlan (404). */
@tag("plan")
@extension("x-mcp", "false a plan is drafted by the person")
@returnsDoc("The draft with its open checks and its plan placed.")
@route("/projects/{project}/plans/{plan}/draft")
@put
@summary("Set a draft's issues")
op putDraft(
  ...Parameters.Project,
  ...Parameters.Plan,
  @body body: PlanDraftRequest,
):
  | PlanDraft
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.PlanConflict
  | Responses.RecordUnavailable;

/** Releases the draft the path names, at the revision `seen` names, with the `end` and `tokens` the person read, which the plan keeps in place of the work rules' values, while none of its checks is open: one PLAN_STARTED event of the person's with the reason RELEASED starts it as a running plan of its own beside the project's other plans, under its own id, with exactly the draft's issues and its name; with `deputy` true, one DEPUTY_SWITCHED_ON event of the person's right after it, in the same write, switches its deputy on, which starts by itself once it can, and the plan does not wait for it; it never joins another plan, nor does a later run of its stories join one. Then each story of it is ordered into it by itself, toward the state its backlog leads to, in the mode the draft chose for it, else in the mode UNATTENDED where its work rule offers it, else in the rule's first mode, with the story's chosen issues alone; each order is one event RUN_ORDERED of the plan written with its run, and its offers start as every offer does, an attended one when the person presses it. An issue whose open blockers all go into one task of its own story and repository goes into that task too, whose `issues` are in the order of their blockers and whose `prompt` says which comes after which. Any other issue of the plan that only a blocker or a wait not done holds back refuses nothing: it waits in its story's run, which is made with no offer where all its issues wait, and the planner offers it there by itself once each blocker stands in review or closed. A story refused at its order is named in the answer with its refusal, written as one event RUN_ORDERED with the reason ORDER_REFUSED, and the others run. A story's issue a person works is left out of its order and stays in the plan, and the story's other issues start; a story a person works whole is refused. An issue of no story is ordered the same way, as a story of that one issue under the issue's own id, so its order's `run` is the issue; one whose id cannot stand as a story's, as a local directory's issue id cannot, is held by the plan and named as IssueOfNoStory. After a stop of the planner between the release and an order, the planner's next opening of the project orders each story the release left, once. A revision other than `seen` is refused as PlanChanged (409); an end not later than now or more than 168 hours after now, or tokens outside 1,000,000 to 100,000,000,000, or a mode the draft chose that its work rule no longer offers, or `deputy` true where the work rules name no role of a deputy, as InvalidSettings (400) before anything is written, a wrong end also for a plan the project does not hold; a draft with an open check as DraftNotReady (409) naming each check in `parameters.checks`, and a draft of no issue as DraftEmpty (409); none of them changes anything, but that the release may have made the draft's missing analysis. A draft whose only open check is ANALYSIS_NOT_ACCEPTED is refused as DraftAnalysisNotAccepted (409) naming the analysis in `parameters.analysis`, and that one check in `parameters.checks` as DraftNotReady names its checks; with other checks open it is DraftNotReady naming that check among them. Where the work rules ask for an analysis, the draft holds a story and none stands, the release first tries once more to make it; the one made has then to be accepted, and where none could be made, the check is ANALYSIS_NOT_MADE with the reason, refused the same way as ANALYSIS_NOT_ACCEPTED, the detail saying why. The blockers the draft's analysis set between its issues are written to the board, each issue's blockers on the board and the draft's together, after the marks and before the plan starts; a refused write is refused as a mark is and releases nothing. A release refused at that write, also part-way, or after it takes the blockers it added off each issue again, beside clearing its marks: each issue's blockers stand as before, and one the person added meanwhile stays, unless the release added the same one, which is taken off. Where it is not known yet what a write became, they are taken off once that is settled, also after a restart of the planner. STORY_HELD is judged once more where the plan's start is recorded, so of two releases over one story only the first starts; the other is refused as DraftNotReady and any mark it wrote is cleared again. A story's order refused because another running plan holds it is named with PlanRunning, its `story` and that `plan`. Before the PLAN_STARTED event, the draft's mark `<host id>/<plan id>` is written in the text field Plan of each of its issues that lacks it, checked against the board the draft was judged on; the plan starts only once every one of its issues holds it, so no other planner drafts or starts them, and the plan starts only an issue whose field still names it. A mark that cannot be written leaves the draft a draft, and any mark it wrote is cleared again: DraftNotReady (409) naming each check when an issue changed on the tracker since that read in a way that opens a check, such as another planner's mark set first, which is HELD_BY_PLAN naming that plan; ItemChanged (409) when an issue changed on the tracker since that read and no check is open; MoveNotAllowed (422) naming the issue when its field names another plan or holds another text, or naming the field Plan when the project's board has none, or the project is kept in a local directory, which keeps no such field; PartlySaved (502) when a part of the marks stands and the rest may stand or is held for the owner account; Busy (503) when the project stayed busy; Unreachable (504) when the tracker did not answer. Read the draft again and release anew. A release refused after its marks were written still tells the project's windows of the board it changed. Answers NoPlan (404) for a plan the project does not hold, one that is no draft, and a deleted draft. While the Matrix homeserver is being removed from this computer, as Porelo answers it when asked for this release, it answers HomeserverBeingRemoved (409): the draft stays a draft, no issue is marked and no order is made. Without the homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503), changing nothing. The mock mode keeps no draft and answers NoPlan (404). */
@tag("plan")
@extension("x-mcp", "false a plan is released by the person")
@returnsDoc("The plan as it started, with what became of each order.")
@route("/projects/{project}/plans/{plan}/release")
@post
@summary("Release a draft as a running plan of its own")
op releasePlan(
  ...Parameters.Project,
  ...Parameters.Plan,
  @body body: PlanReleaseRequest,
):
  | PlanReleased
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.PlansNeedHomeserver
  | Responses.NoPlan
  | Responses.DraftConflict
  | Responses.PlanMarkRefused
  | Responses.SaveRefused
  | Responses.RecordUnavailable
  | Responses.Unreachable;

/** Makes an analysis of the stories `stories` names, at the versions `seen` names for the stories and issues the person saw; a story or issue whose version changed since is refused as AnalysisChanged (409) naming each in `parameters.reasons`, and nothing is made. The analysis has one agent for each lane, the repositories one owner of the work rules' key `plan.owners` works (a repository no owner names is a lane of its own), and one for each whole-set reviewer the work rules' key `analysis.reviewers` names, which reads every repository of the stories. No task works in the project's own repository, where its settings live: an issue there gets no lane of its own where a reviewer reads it, and a lane that holds it reads every repository. Making it starts no agent and writes nothing on the board: it answers the analysis's id, its chat `analysis-<id>`, its agents and its release, the values the person's key stock for the analysis `planner/analysis/<id>` is released with before its start: `tasksWanted`, one unused key for each agent; `releaseRepositories`, the repositories the lanes work, each with the unused keys wanted there; and `wholeProject`, true where a whole-set reviewer, a lane of more than one repository or one holding the project's own repository reads all repositories. Without the Matrix homeserver, which carries the analysis's chat, it answers AnalysisNeedsChat (403), and while the installation cannot be read InstallationUnreadable (503), before its request is read. A story the board does not hold is NoStory (404). The mock mode keeps no analysis and answers AnalysisNeedsChat (403). */
@tag("plan")
@extension(
  "x-mcp",
  "false an analysis is made, answered and accepted by the person"
)
@returnsDoc("The analysis made, with its agents and its release.")
@route("/projects/{project}/analyses")
@post
@summary("Make an analysis of stories, starting nothing")
op makeAnalysis(...Parameters.Project, @body body: AnalysisRequest):
  | AnalysisMade
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.AnalysisNeedsChat
  | Responses.NoAnalysis
  | Responses.AnalysisConflict
  | Responses.RecordUnavailable;

/** Answers the analysis the path names as it stands: its stories, its chat, its revision, its state (MADE before its agents start, RUNNING, STOPPED once a bound stopped its agents, ACCEPTED, ENDED), its end time, its usage bound in tokens, its usage counted from its agents' task records at the last poll that could read every agent's, and which bound stopped it; each agent with its task (machine, project, name), its live state, how many results it gave, the revision of its newest one, the faults of a refused newer result and what the planner found at its result file; each point of the agents' newest results (an issue's analysis, a finding across issues, a proposal) with its agent and task and the person's answer; each question to the person and each question between agents with both agents' tasks; the changes the person's accepted proposals made, each with its revision; what still holds the acceptance; what accepting it would write over (`changed`); the open issues no agent of it was given (`notAnalyzed`); whether the person can end it (`endable`); how it stands for the person (`standing`), and while it is being accepted at which step that is (`accepting`). An agent's newest result is read while its task runs, at the planner's polling of the analyses. The analysis's own release is answered as making it answered it, its `tasksWanted` one for each agent that a start, an Extend or Analyze again would start now, never counting the tasks started before. Answers NoAnalysis (404) for an analysis the project does not hold. Without the Matrix homeserver it answers AnalysisNeedsChat (403), a task's tool call as well, and while the installation cannot be read InstallationUnreadable (503). The mock mode keeps no analysis and answers AnalysisNeedsChat (403). */
@tag("plan")
@extension("x-mcp", true)
@extension("x-mcp-access", "read")
@returnsDoc("The analysis.")
@route("/projects/{project}/analyses/{analysis}")
@get
@summary("Read an analysis with its agents, points and questions")
op getAnalysis(...Parameters.Project, ...Parameters.Analysis):
  | Analysis
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.AnalysisNeedsChat
  | Responses.NoAnalysis
  | Responses.RecordUnavailable;

/** Starts each agent of the analysis the path names as a Porelo task in the person's account, in the analysis's chat, its attended session started at once, detached, with its prompt as its first turn and no run limit, each drawing a key of the analysis's own stock `planner/analysis/<id>`; a lane reads its one repository, a whole-set reviewer or a lane of more than one repository all repositories, read only. The analysis then runs until its end time, the hours the Start of the story's work chose, else the work rules' key `analysis.hours` from now (1 hour where they name none in 1 to 168), or until its agents' usage reaches its bound, the tokens per issue that Start chose, else `analysis.tokensPerIssue` (40,000,000 where they name none above 0), times the issues of its stories, or cannot be read at three polls in a row; each of these stops every agent's task. While the stock holds fewer keys left than the agents to start it answers AnalysisKeysNotReleased (409) with the release in `parameters`, and starts nothing. An analysis already started, accepted or ended is AnalysisRefused (409). Answers the analysis's tasks. Answers NoAnalysis (404) for an analysis the project does not hold. Without the Matrix homeserver it answers AnalysisNeedsChat (403) and starts no task, and while the installation cannot be read InstallationUnreadable (503). A Porelo that refuses the start of an agent is AnalysisStartRefused (409) with Porelo's refusal in `parameters.refusal`: the planner tries to stop each agent this call had started, one it cannot stop goes on, and the analysis stands as before. A Porelo that cannot be reached is PoreloUnreachable (503). The mock mode answers AnalysisNeedsChat (403). */
@tag("plan")
@extension(
  "x-mcp",
  "false an analysis is made, answered and accepted by the person"
)
@returnsDoc("Each agent's task.")
@route("/projects/{project}/analyses/{analysis}/start")
@post
@summary("Start an analysis's agents as Porelo tasks")
op startAnalysis(...Parameters.Project, ...Parameters.Analysis):
  | AnalysisStarted
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.AnalysisNeedsChat
  | Responses.NoAnalysis
  | Responses.AnalysisConflict
  | Responses.RecordUnavailable;

/** The person's answer to the point `point` names, as getAnalysis keys it: ACCEPT applies a proposal through the board's writes (a new issue filed, a size, an estimate, a blocker added or removed) and forms a new revision of the analysis that every running agent is told of in its inbox, a notice whose first line is `Revision <n> of the analysis, from the planner:`; an issue's analysis or a finding accepted changes nothing on the board until the analysis is accepted. REJECT takes `reason`. DISCUSS puts the point's words into its agent's inbox and leaves it open, also a question to the person `point` names; it is refused while a bound stopped the agents. A point answered already is AnalysisRefused (409), except that a blocking finding accepted may still be rejected, which lifts it, and an issue's analysis accepted may still be rejected, so that the rest can be accepted without it. While the analysis is being accepted, every answer is AnalysisRefused (409) with the code NOT_ACCEPTABLE. A point the analysis does not hold is AnalysisRefused (409) with the code UNKNOWN_POINT. Answers the analysis. Answers NoAnalysis (404) for an analysis the project does not hold; a write on the board answers as the board's writes do. Without the Matrix homeserver it answers AnalysisNeedsChat (403), and while the installation cannot be read InstallationUnreadable (503). */
@tag("plan")
@extension(
  "x-mcp",
  "false an analysis is made, answered and accepted by the person"
)
@returnsDoc("The analysis after the answer.")
@route("/projects/{project}/analyses/{analysis}/answer")
@post
@summary("Accept, reject or discuss one point of an analysis")
op answerAnalysisPoint(
  ...Parameters.Project,
  ...Parameters.Analysis,
  @body body: AnalysisAnswerRequest,
):
  | Analysis
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.AnalysisNeedsChat
  | Responses.NoAnalysis
  | Responses.AnalysisConflict
  | Responses.SaveRefused
  | Responses.RecordUnavailable
  | Responses.Unreachable;

/** The person's answers to one block of the agents' questions, each a choice the question offers, the person's own words, or both; each answer goes into the asking agent's inbox, and a question left out of the block stays open. A question answered already is left out: its answer stands, what the block says to it is dropped, and `answeredAlready` names it; a block whose questions were all answered already changes nothing and answers them all there. A question named twice is AnalysisRefused (409) with the code ANSWERED, a question the analysis does not hold UNKNOWN_POINT, a choice it does not offer UNKNOWN_CHOICE; none of them changes anything. The person's words are written into the question's issues at the acceptance, so a line of them that carries a date refuses the whole block as TextDated (422), the first such line named: `item` is the question's key, `part` is `answer`, `line` counts from 1 in the words sent, and `text` is the line as sent. While the analysis is being accepted, the block is AnalysisRefused (409) with the code NOT_ACCEPTABLE. Answers the analysis with the questions left out. Answers NoAnalysis (404) for an analysis the project does not hold. Without the Matrix homeserver it answers AnalysisNeedsChat (403), and while the installation cannot be read InstallationUnreadable (503). */
@tag("plan")
@extension(
  "x-mcp",
  "false an analysis is made, answered and accepted by the person"
)
@returnsDoc("The analysis after the answers, with the questions answered already.")
@route("/projects/{project}/analyses/{analysis}/questions")
@post
@summary("Answer a block of an analysis's questions")
op answerAnalysisQuestions(
  ...Parameters.Project,
  ...Parameters.Analysis,
  @body body: AnalysisQuestionsRequest,
):
  | AnalysisAnswered
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.AnalysisNeedsChat
  | Responses.NoAnalysis
  | Responses.AnalysisConflict
  | Responses.TextDated
  | Responses.RecordUnavailable;

/** Accepts every point of the analysis not yet accepted or rejected, of the issues and across issues; while the analysis is being accepted it is refused as AnalysisRefused (409) with the code NOT_ACCEPTABLE. The points are judged together before anything is written, over the board as it would then be, with blockers taken out before blockers are added: where one cannot be applied the call is refused with NOT_ACCEPTABLE, one line in `parameters.reasons` for each such point with its issue and why, and nothing is written or accepted. The changes are then written as one save and form one new revision, told to every running agent as one notice. Where the tracker refuses the write of an issue, the points of the others stand and are kept as accepted, the refusal is answered, and accepting again writes only what is missing and makes no new issue twice. Answers the analysis. Answers NoAnalysis (404) for an analysis the project does not hold, AnalysisRefused (409) for one accepted or ended. Without the Matrix homeserver it answers AnalysisNeedsChat (403), and while the installation cannot be read InstallationUnreadable (503). */
@tag("plan")
@extension(
  "x-mcp",
  "false an analysis is made, answered and accepted by the person"
)
@returnsDoc("The analysis after the answers.")
@route("/projects/{project}/analyses/{analysis}/accept-all")
@post
@summary("Accept every open point of an analysis")
op acceptAllAnalysisPoints(...Parameters.Project, ...Parameters.Analysis):
  | Analysis
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.AnalysisNeedsChat
  | Responses.NoAnalysis
  | Responses.AnalysisConflict
  | Responses.SaveRefused
  | Responses.RecordUnavailable
  | Responses.Unreachable;

/** Accepts the analysis together with every point the person has not decided, which `undecided` names by its key; a point rejected stays rejected, whatever the accept takes along. Refused as AnalysisRefused (409) with the code NOT_ACCEPTABLE, naming each reason in `parameters.reasons`, while anything Analysis's `waiting` names holds it: an agent without a finished result to the current revision, a newest result that was refused, an open issue without an analysis that an agent was given, a blocking finding, or an open question to the person or between agents. Refused the same way, the reason naming how many, where a point is undecided that `undecided` does not name, or a key in it is no undecided point any more, so that a yes counts exactly the points the person was shown; read the analysis again and ask anew. Refused the same way too, one reason for each, where the board, read at the accept, holds a value Analysis's `changed` names or would name now and the request's `changed` does not name its key: nothing is written over that the person was not shown. Each issue's analysis as accepted is written into the issue's sections Plan, To be checked and, where the analysis gave one, Acceptance, with its size and estimate, each accepted proposal is applied, and each answered question is written as one line under the Operator decisions of each issue it names: the question, the choice taken and the person's words. Where the agent said which entry of the issue's Open questions its question settles, that entry goes, only while it still stands there word for word, and its words join the line where they differ from the question's; every other entry stays as it is, and a section left empty goes. All of that is first judged together, before anything is written, over the board as it would then be, with blockers taken out before blockers are added, and each text by the rules the board judges a text by: where a point cannot be applied, such as for a dated line or a circle of blockers, the accept is refused the same way, with one reason for each such point, naming its issue and why, with nothing written and no point accepted; the person may reject that point and accept again. Then all of it is written as one save. Where the tracker refuses the write of an issue, the points of the others stand, the reasons name the issue, the tracker's refusal and the issues written already, no issue moves, the agents run on and the analysis stays open; the next accept writes only what is missing and makes no new issue twice, also after a restart of the planner, which cuts an accept off the same way. While it is being accepted, getAnalysis and the event `analysis` answer the analysis as it stood before, but with `standing` RUNNING, `endable` false and `accepting` saying at which step it is; a second accept, an answer, a block of answers, accept-all, again and extend are refused with NOT_ACCEPTABLE, whose reason says that the analysis is being accepted. An end that comes meanwhile by a change of its draft's stories or the stop of its run is not refused but kept, and applied after the accept; endAnalysis is refused with NOT_ENDABLE; a result an agent hands in meanwhile is kept too, and applied where the accept failed. After the save the runs whose working state asked for the analysis move their issues on, as one group of moves to the rule's done state, each issue only while it still stands in that working state and its analysis was accepted: one somebody moved since stays where it is, its analysis written all the same, and one whose analysis the person rejected stays in the working state. An issue `notAnalyzed` names keeps its state too, also at the acceptance of a plan's draft. Moves that fail or are cut off by a stop leave the accept answered and the issues where they stand, and are tried again on the planner's next poll of the analyses and when the project is opened, an issue standing in the done state already being only recorded. Then every agent's task is stopped and the analysis's key stock ends; where Porelo does not answer for the stock, the accept stands and the planner's next polls end it. Answers the analysis. Answers NoAnalysis (404) for an analysis the project does not hold. Without the Matrix homeserver it answers AnalysisNeedsChat (403), and while the installation cannot be read InstallationUnreadable (503). */
@tag("plan")
@extension(
  "x-mcp",
  "false an analysis is made, answered and accepted by the person"
)
@returnsDoc("The analysis accepted.")
@route("/projects/{project}/analyses/{analysis}/accept")
@post
@summary("Accept an analysis")
op acceptAnalysis(
  ...Parameters.Project,
  ...Parameters.Analysis,
  @body body: AnalysisAcceptRequest,
):
  | Analysis
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.AnalysisNeedsChat
  | Responses.NoAnalysis
  | Responses.AnalysisConflict
  | Responses.SaveRefused
  | Responses.RecordUnavailable
  | Responses.Unreachable;

/** Starts every agent of the analysis anew at its current revision, in the same chat, with the agents, hours, tokens per issue and comment the Start of the story's work chose, else with the work rules' bounds read anew, and stops the tasks they replace once the new ones started; the person's answers stay and are handed to the new agents in their file answers.md. While the analysis's stock holds fewer keys left than the agents it answers AnalysisKeysNotReleased (409), its `parameters.release.tasksWanted` the unused keys the stock is to hold for them, those it holds already included, one for each agent, and starts nothing. An analysis not started, accepted or ended is AnalysisRefused (409), and one being accepted is too, with the code NOT_ACCEPTABLE. Answers the new tasks. Answers NoAnalysis (404) for an analysis the project does not hold. Without the Matrix homeserver it answers AnalysisNeedsChat (403), and while the installation cannot be read InstallationUnreadable (503). A Porelo that refuses the start of an agent is AnalysisStartRefused (409) with Porelo's refusal in `parameters.refusal`: the planner tries to stop each agent this call had started, one it cannot stop goes on, and the analysis stands as before. A Porelo that cannot be reached is PoreloUnreachable (503). */
@tag("plan")
@extension(
  "x-mcp",
  "false an analysis is made, answered and accepted by the person"
)
@returnsDoc("Each agent's new task.")
@route("/projects/{project}/analyses/{analysis}/again")
@post
@summary("Start an analysis's agents anew at its current revision")
op analyzeAgain(...Parameters.Project, ...Parameters.Analysis):
  | AnalysisStarted
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.AnalysisNeedsChat
  | Responses.NoAnalysis
  | Responses.AnalysisConflict
  | Responses.RecordUnavailable;

/** Extends the analysis a bound stopped: it runs `hours` from now (1 to 168) with a usage bound of `tokensPerIssue` times its issues, counted from its usage now, and every agent starts again at the current revision in the same chat with the person's answers. Hours or tokens out of range are refused as AnalysisRefused (409) with the code BOUNDS, and so is an Extend while the usage so far cannot be read. While the analysis's stock holds fewer keys left than the agents it answers AnalysisKeysNotReleased (409), its `parameters.release.tasksWanted` the unused keys the stock is to hold for them, those it holds already included, one for each agent, and starts nothing. An analysis no bound stopped is AnalysisRefused (409) with the code NOT_STOPPED, and one being accepted with NOT_ACCEPTABLE. Answers the new tasks. Answers NoAnalysis (404) for an analysis the project does not hold. Without the Matrix homeserver it answers AnalysisNeedsChat (403), and while the installation cannot be read InstallationUnreadable (503). A Porelo that refuses the start of an agent is AnalysisStartRefused (409) with Porelo's refusal in `parameters.refusal`: the planner tries to stop each agent this call had started, one it cannot stop goes on, and the analysis stands as before. A Porelo that cannot be reached is PoreloUnreachable (503). */
@tag("plan")
@extension(
  "x-mcp",
  "false an analysis is made, answered and accepted by the person"
)
@returnsDoc("Each agent's new task.")
@route("/projects/{project}/analyses/{analysis}/extend")
@post
@summary("Extend an analysis a bound stopped")
op extendAnalysis(
  ...Parameters.Project,
  ...Parameters.Analysis,
  @body body: AnalysisExtendRequest,
):
  | AnalysisStarted
  | Responses.WorkRefused
  | Responses.Unauthorized
  | Responses.AnalysisNeedsChat
  | Responses.NoAnalysis
  | Responses.AnalysisConflict
  | Responses.RecordUnavailable;

/** Ends the analysis the path names without accepting it, for one neither the run of a story nor the draft of a plan has, whether it is not started, running, stopped or ready; it takes no body. Every agent's task is stopped and the analysis's key stock ends; where Porelo does not answer for one of them, the end stands and the planner's next polls stop what is left. No issue is written or moved; a proposal the person accepted before stays on the board. The analysis answers as ENDED from then on, without `standing`, takes no more answers, and is no open analysis of the project and no need of the person any more. An end that comes while its agents are being started is kept and applied after it: the answer then still names the state before, and the event `analysis` tells the end. One that is not `endable` is AnalysisRefused (409) with the code NOT_ENDABLE and nothing changes: one of a run, which the stop of the story's work ends, one of a plan's draft, which ends with its draft, one being accepted, and one accepted or ended already. Answers the analysis. Answers NoAnalysis (404) for an analysis the project does not hold. Without the Matrix homeserver it answers AnalysisNeedsChat (403), and while the installation cannot be read InstallationUnreadable (503). */
@tag("plan")
@extension(
  "x-mcp",
  "false an analysis is made, answered and accepted by the person"
)
@returnsDoc("The analysis ended.")
@route("/projects/{project}/analyses/{analysis}/end")
@post
@summary("End an analysis without accepting it")
op endAnalysis(...Parameters.Project, ...Parameters.Analysis):
  | Analysis
  | Responses.InvalidName
  | Responses.Unauthorized
  | Responses.AnalysisNeedsChat
  | Responses.NoAnalysis
  | Responses.AnalysisConflict
  | Responses.RecordUnavailable;

namespace Responses {
  /** Asked over planner.sock; the body is empty. */
  model AskedByThePerson {
    @statusCode statusCode: 404;
  }
  /** A call over tasks.sock carries no one valid task's signature, carries an Authorization header or a Host other than localhost, or a call over either socket has a body larger than 1056672 bytes, but attachFile's, which answers AttachmentTooLarge; the body is empty. A task's signature that is well formed and in time, but whose key is no user certificate with one principal `task:<project>:<task>` of the project in the path (for GET /openapi, of any project), that Porelo does not certify for that project, or that Porelo cannot judge, answers the problem NotCertified instead, its reason Porelo's own on one line, or the planner's own words for why. */
  model Unauthorized {
    @statusCode statusCode: 401;

    /** Names the form of signature the planner expects, the task form. */
    @header("WWW-Authenticate")
    WWWAuthenticate?: "porelo-service-planner-task-request-1";

    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A task's call of an operation not marked `x-mcp: true`, or marked so with a path that names no project (NotForAgents), or marked `x-porelo-task` with `false`, answered before its body is read or its signature judged; only the person calls it. */
  model NotForAgents {
    @statusCode statusCode: 403;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: Problem;
  }
  /** OperationNotGranted(operation): Porelo says the calling task's grant, or what the project's file releases of the planner, does not allow the operation, named as this description names it; or the task's role holds the right `plan`, and the operation writes and does not need it; or the task is a plan's deputy the person switched off, and the operation writes. Judged for a task's call alone, after its signature and before any store is reached; the person's calls never answer it. */
  model BoardOperationNotGranted {
    @statusCode statusCode: 403;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** OperationNotGranted(operation): Porelo says the calling task's grant, or what the project's file releases of the planner, does not allow the operation, named as this description names it; or the task's role holds the right `plan`, and the operation writes and does not need it; or the task is a plan's deputy the person switched off, and the operation writes. Judged for a task's call alone, after its signature and before any store is reached; the person's calls never answer it. */
  model OperationNotGranted {
    @statusCode statusCode: 403;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** The level is none of ERROR, WARN, INFO and DEBUG (InvalidLevel); the level in force stays. */
  model InvalidLevel {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: Problem;
  }
  /** The planner does not run in the mock mode. */
  model NotInMockMode {
    @statusCode statusCode: 404;
  }
  /** The list is the one the caller's `If-None-Match` names; no body. */
  model ProjectsUnchanged {
    @statusCode statusCode: 304;

    /** The tag of the list. */
    @header(#{ name: "ETag" }) ETag?: string;
  }
  /** The list of projects while Porelo has not answered it once (ProjectsNotAnswered); the caller asks again. */
  model ProjectsNotAnswered {
    @statusCode statusCode: 503;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: Problem;
  }
  /** A project name, story id, issue id, plan id or query parameter was refused (InvalidName); its parameters name the project, unless the project's own name is the one refused. */
  model InvalidName {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The planner does not plan the project, as Porelo does not list it or another host carries it (NoSuchProject). */
  model NoSuchProject {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A local project's directory for its stories and issues was refused (ItemsDirectoryRefused): on PUT /projects/{project}/tracker/items with 400, the directory chosen or the body; with 409 on every call that reads or writes the project's stories and issues, among them GET /projects/{project}/events when the first read is refused before the stream starts, while the directory kept, or the default directory, can no longer be used. The planner never reads or writes the default directory in place of a kept one meanwhile. `detail` is exactly one of these phrases, never words of the system or a link's target: "The directory does not exist.", "The path is not a directory.", "The path is or passes through a symbolic link.", "The directory is not this account's alone.", "The path is not an absolute path in normal form.", "The path is longer than 4095 bytes in UTF-8.", "The body is not one JSON object of at most 8192 bytes with exactly the members directory and seen.", or "The kept choice of directory is not one the planner wrote.". `parameters.directory` names the directory only when it is an ItemsDirectory; a body refused, or a directory that is no ItemsDirectory, is refused without it. On the PUT, `parameters.project` names the project. */
  model ItemsDirectoryRefused {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The store could not be read: the workflow is missing (WorkflowMissing), the Git login was refused (CredentialRefused), the person's access to the forge's API is missing or lacks a right (NoForgeAccess, naming the forge's address and, where the forge names it, the right), or a repository could not be read (Unreadable). */
  model StoreRefused {
    @statusCode statusCode: 502;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** BoardLoading(project,read,total,since,from) while the planner reads the project's board whole and holds no board to answer from: at start while the adapter's cached board is read, after a refusal dropped the board, or before the first read ends. The read goes on behind the answer; the call answers the board once it ends. read counts the entries read so far, total the entries the last read held (absent when none was read before), since is when the read began, from the place read, such as GitHub. The planner answers it within a short bound, never after the whole read. A task's call may answer VerifierBusy instead, as that response says. While the Porelo-Vault the planner takes the forge token from is locked, a call that needs the tracker answers VaultLocked(project,retryAfter) instead, with the same seconds in its Retry-After header and in `parameters.retryAfter`; a read the board held in memory can answer is answered from it. */
  model BoardLoading {
    @statusCode statusCode: 503;

    /** The seconds to wait before asking again, sent with BoardLoading and VaultLocked. */
    @header("Retry-After") @minValue(1) RetryAfter?: integer;

    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A repository could not be reached (Unreachable). */
  model Unreachable {
    @statusCode statusCode: 504;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A write of a task may also answer TasksUnreadable while Porelo's list of tasks cannot be read and the planner has to know whether an assistant calls, since a plan of the project has one, or the call names a state only the person's assistant may: it names no parameter, nothing is written, and the call may be sent again. BoardLoading(project,read,total,since,from), with a Retry-After header in seconds, while the planner reads the project's board whole and holds none to answer from, as the response BoardLoading says; Busy(repository); or SavesUnavailable(project,reason,nothingSaved) when the tracker's own files, its queue of saves, the keys of the calls or the choice of directory, cannot be read or written. The reason says why in words: fixed words and, where a directory or file was refused, that path named relative to the home directory (~/...) or to the state directory ($XDG_STATE_HOME/...), never as an absolute path. `nothingSaved` true: nothing of the call was written to the tracker nor will be, and its `requestKey` is free, so the same call may be sent again with the same key; a read answers true. False: it may stand or still be written; the caller asks `getSave` by the key, or reads the items, before it sends anything again, and the same key never writes it twice. A task's call may answer VerifierBusy instead, as that response says. While the Porelo-Vault the planner takes the forge token from is locked, a call that needs the tracker answers VaultLocked(project,retryAfter) instead, with the same seconds in its Retry-After header and in `parameters.retryAfter`; a read the board held in memory can answer is answered from it. */
  model TrackerUnavailable {
    @statusCode statusCode: 503;

    /** The seconds to wait before asking again, sent with BoardLoading and VaultLocked. */
    @header("Retry-After") @minValue(1) RetryAfter?: integer;

    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The project is not known (NoSuchProject) or has no such issue (NoSuchIssue). */
  model NoSuchIssue {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** This planner's store saves no moves, adds no issues, saves no workers, saves no priorities, adds no stories, sets no issue's fields, story's issues, issue's blockers or item's title and text, writes no comment, takes no attachments, adds no issue made outside the project, saves no stage's result, reads no single item anew (every store but a tracker's, and the mock mode), cannot list completed stories with known close times, or offers no correction of the warning named, a repository's Labels by a store that holds no repository's labels among them; the mock mode previews and saves moves, saves workers, adds stories and takes the edits by hand, labels among them, into its in-memory board, but adds no issues, adds no issue made outside the project and saves no priorities (NotOffered). */
  model NotOffered {
    @statusCode statusCode: 501;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** InvalidName for an invalid project name, or InvalidAfter for a missing or invalid after day. */
  model InvalidDay {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** PageChanged when the store revision (and, for queryPlans, the work record's generation) differs from the cursor's; discard all pages and read again from the start. ItemsDirectoryRefused retains the directory refusal described by ItemsDirectoryRefused when the local store cannot be read. */
  model PageConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** Mandatory page metadata alone exceeds 60,000 JSON characters (PageTooLarge); for full story lists, use getOutline, whose entries are smaller. No incomplete or oversized metadata is returned. */
  model PageTooLarge {
    @statusCode statusCode: 422;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A target of the write changed since the version `seen` holds for it, on the tracker too where the store keeps one (ItemChanged, naming each such target and answering it as it stands, or gone), `seen` holds no version for a target (BasisIncomplete, naming each), or, for a new story, an issue a new story would take belongs to another story (IssueInStory, naming the issue, the story holding it - by its id on the board, by the tracker's id when the board does not hold it, or empty when neither is known - and the field of the request that named the issue). On a local project, also ItemsDirectoryRefused(directory) while the directory kept for its stories and issues, or its default directory, can no longer be used, as that response says. A call that writes a text also refuses a line it adds or changes that names who asked for it while the body does not carry `confirm: true` (TextNeedsConfirm, item and warnings, as the TextConflict response says). A `requestKey` given before with other content or by another caller is refused as RequestKeyReused, and nothing is written. */
  model EditConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** An idea is refused (IdeaRefused), with fixed words; what was sent is never repeated, but for a refused issue's repository: the first such fault names the project's repositories allowed and each later one refers to them, and each names the value sent only when it is a well-formed repository name (at most 100 of a-z, 0-9, '.', '_' and '-', starting with a letter or digit). The body is no new story - larger than 1056672 bytes, not JSON, not an object, a member missing or unknown, or seen no object of versions by item id - with one fault; or the idea breaks the idea format, at most 100 faults, each starting with the field it names (story, story.title, issues, issues[0].repository, existing, existing[0], counted from 0), an existing issue refused naming its id; or the store cannot write it, its words as the one fault, starting with the field that named the issue when it refuses one. A line of the story's or a new issue's title or text that carries a date is refused before anything is made (TextDated, item `new`, part, line and text, as the TextDated response says). */
  model IdeaRefused {
    @statusCode statusCode: 422;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The store could not save: the store could not be read or written (WorkflowMissing, CredentialRefused, NoForgeAccess, Unreadable). The mock mode answers PartlySaved, naming the repositories saved and the one that failed, for a move of its fixed story over two repositories. A move is written one issue after another, so it is not all or none when another changes one of its issues meanwhile at a place the move writes: it then answers PartlySaved, `issues` naming each issue that stands with its state (`id=state`, comma-joined) and `pushed` the repositories that hold them. LabelsNotKept (repository, item) when the tracker, read back after a write of labels, does not carry exactly the labels sent, in any case - the topic labels asked and the person's own -, as GitHub drops them without an error for an account that may not set them; what else the write saved stands. */
  model SaveRefused {
    @statusCode statusCode: 502;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** Another save or a fetch held the project longer than the planner waits (Busy). A write of a task may also answer TasksUnreadable while Porelo's list of tasks cannot be read and the planner has to know whether an assistant calls, since a plan of the project has one, or the call names a state only the person's assistant may: it names no parameter, nothing is written, and the call may be sent again. A task's call may answer VerifierBusy instead, as that response says. Busy(repository,until) instead tells a save the tracker turned away for its rate limit before writing any of it: the save waits in the planner's outbox and the planner sends it itself, on the board as it then stands, once `until` has passed, across a restart too; `until` is that time in UTC with seconds, the Retry-After header the whole seconds until then, rounded up and at least 1, and the detail names the time. The caller does not send that save again, and the held saves view does not offer it while it waits. In applyBoardChange's results it is that item's refusal, with the same parameters. Without `until`, Busy asks the caller to try again. SavesUnavailable(project,reason,nothingSaved) when the tracker's own files cannot be read or written, as the response TrackerUnavailable says. While the Porelo-Vault the planner takes the forge token from is locked, a call that needs the tracker answers VaultLocked(project,retryAfter) instead, with the same seconds in its Retry-After header and in `parameters.retryAfter`; a read the board held in memory can answer is answered from it. */
  model Busy {
    @statusCode statusCode: 503;

    /** The seconds to wait before asking again, sent with VaultLocked, and with a Busy that carries `until`, the seconds until then. */
    @header("Retry-After") @minValue(1) RetryAfter?: integer;

    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The project is not known (NoSuchProject) or has no such story (NoSuchStory). */
  model NoSuchStory {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** NoSuchProject(project), NoSuchIssue(issue) for an item the board does not hold, a story too, or NoSuchAttachment(item, attachment) when the item holds no attachment of that id, or the tracker no longer has the file. */
  model NoSuchAttachment {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** AttachmentRefused(reason): the call says no length, as it has no Content-Length or its body comes in chunks; the reason is `length`. Nothing was read or sent on. */
  model AttachmentLengthMissing {
    @statusCode statusCode: 411;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** AttachmentTooLarge(contentType, limit): the file is larger than the board takes of its type, or than 25000000 bytes whatever its type, and nothing was sent to the tracker; or a file to fetch is larger than the board answers. */
  model AttachmentTooLarge {
    @statusCode statusCode: 413;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** AttachmentTypeRefused(contentType, allowed): the board does not take the file's type, or it can be told neither from `type` nor from the name's ending; `allowed` names every type it takes. Nothing was sent to the tracker. */
  model AttachmentTypeRefused {
    @statusCode statusCode: 415;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** AttachmentRefused(reason), the reason `name` or `type` for a name or a type out of its rules, or `tracker` when the tracker refuses the file, its words in `detail`; or EditNotAllowed(item, field, reason, part, problem) when the text cannot take the entry: it would grow past what the tracker takes, its sections cannot be told apart for certain, or it holds two sections Attachments. */
  model AttachmentRefused {
    @statusCode statusCode: 422;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** AttachmentRefused(reason), the reason `tracker`: the tracker refuses to give the file, its words in `detail`. */
  model AttachmentNotGiven {
    @statusCode statusCode: 422;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** AttachmentInText(item, attachment) for an attachment whose `place` is TEXT, which stands in the person's own words: they take it out by editing the text; or EditNotAllowed(item, field, reason, part, problem) when the text's sections cannot be told apart for certain or it holds two sections Attachments. Nothing was written. */
  model AttachmentInText {
    @statusCode statusCode: 422;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** NoSuchProject(project), NoSuchStory(story) or NoSuchIssue(issue). */
  model NoSuchItem {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A change of an issue's fields, a story's issues, an issue's blockers or an item's title and text, or a comment, is refused, with fixed words; what was sent is never repeated. EditNotAllowed (item, field, reason) when the body is not that change - not one JSON object of its size, a member unknown, missing or of another kind, a value out of its bounds - or the change breaks the board: an issue or blocker named twice, a sub-issue of an issue hung into a story, a story the board shows only in part given a whole list, an issue blocking itself, blockers that lead back to the issue, a comment opening with the planner's own marker `<!-- porelo:` or a task's comment holding `<!--`, a title of more than one line, a part that would open a part of its own or leave a block open, a body grown past what the tracker takes, a body whose sections cannot be told apart, or an issue made outside the project the board could not show once added, with what to repair. A refused text names the part (part, its heading, or title), what is wrong in it (fault) and the line that holds it (found), the one line of what was sent such a refusal repeats, so the caller repairs that part. LabelNotAllowed (item, label) when labels names a name outside the topic labels; label is the name got when it is a well-formed LabelName, the one thing sent that a refusal repeats, and empty otherwise. MoveNotAllowed (item, from, to, reason) when the store cannot write it, with the store's words, such as an issue a story holds only under Also needs in its body taken out, an issue that has a parent on the tracker hung in, a call the tracker refused, named by its status alone, or a story that would be raised with an issue's priority or a joining issue and cannot be set, with the story's words. A call that writes a text also refuses a line it adds or changes that carries a date (TextDated, item, part, line and text, as the TextDated response says). */
  model EditRefused {
    @statusCode statusCode: 422;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** InvalidName for an invalid path id (only a checked project may be echoed); InvalidSettings for malformed JSON, an oversized body, path/body disagreement or an unknown target state, with a fixed detail; WorkNotAllowed for a missing or unsound rule, disallowed from or mode, altered proposal facts, invalid choices or limits, or bounds; NoAssistant for the person's assistant when no sound rule offers an agent for it, or its brief is too long, with reason; ProjectFileLacks(project,projectFileLines) when the project's file does not release its tools, naming the lines it lacks. WorkNotAllowed parameters are from, to and reason; to is always a known workflow state. InvalidSettings parameters contain detail. ReasonMissing(maker) when a deputy makes a write on the board that names no reason code; `maker` is the maker's kind. */
  model WorkRefused {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** A line the write adds or changes names who asked for it (TextNeedsConfirm), such as "at the request of" or "on behalf of Agent" followed by a name, and the body does not carry `confirm: true`: `item` names the item of the first such line, `new` for one not yet made, and `warnings` lists every such line as `<part> line <n>: <line>`, part and line as TextDated names them. Nothing is written or recorded; the same body sent again with `confirm: true` writes it. Also ItemsDirectoryRefused(directory) while the directory kept for a local project's stories and issues, or its default directory, can no longer be used, as that response says. A `requestKey` given before with other content or by another caller is refused as RequestKeyReused, and nothing is written. For an assistant started for a story, also ItemChanged when the story changed since the version `seen` holds for it, and BasisIncomplete when `seen` holds none for it; nothing is moved, recorded or started. */
  model TextConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A line the write adds or changes carries a date (TextDated): an ISO date such as 2026-11-26, or a day beside an English month's name such as November 26 or 26 Nov, outside code spans and fenced code blocks and not inside a longer token such as a file name, a path or CVE-2026-114938. A line the part held already is never checked, wherever it now stands; a title is checked as one line. `item` names the item, `new` for one not yet made; `part` names the part by its heading as the text writes it (Plan, What must be true), `title`, a section's own heading, `paragraph` for a loose paragraph, `words` for the first words to an assistant, or `answer` for the person's words to an analysis's question, whose key `item` then is; `line` is the line's number in the text sent, from 1; `text` is the line as sent. The first such line is named, and nothing is written or recorded. */
  model TextDated {
    @statusCode statusCode: 422;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** Busy(repository), WorkRecordUnavailable(project,reason) or ViewUnavailable(view,reason), for a view the planner cannot build now, as plan when the plan's record cannot be read. The record reason says why in words: fixed words and, where a directory or file was refused, that path named relative to the home directory (~/...) or to the state directory ($XDG_STATE_HOME/...), never as an absolute path, and never the record's content. A call that saves to the tracker may answer SavesUnavailable(project,reason, nothingSaved), as the response TrackerUnavailable says. A task's call may answer VerifierBusy instead, as that response says. While the Porelo-Vault the planner takes the forge token from is locked, a call that needs the tracker answers VaultLocked(project,retryAfter) instead, with the same seconds in its Retry-After header and in `parameters.retryAfter`; a read the board held in memory can answer is answered from it. While this computer's installation cannot be read, a plan route, and a call that would start a story's work run, answers InstallationUnreadable(reason) instead, naming why; the board still reads and moves. */
  model RecordUnavailable {
    @statusCode statusCode: 503;

    /** The seconds to wait before asking again, sent with VaultLocked. */
    @header("Retry-After") @minValue(1) RetryAfter?: integer;

    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** ItemChanged names the story when it changed since the version `seen` holds for it, with the story as it stands; BasisIncomplete names it when `seen` holds no version for it. WorkRunning names the checked story and an array of recorded active task names. RunChanged(story,reason) says in fixed words that the run a Start names in `replaces` or `passOver`, or the reason it passes over, is not the one standing, or that the run holds a reason a Start must pass over. ReworkNeedsFindings(issue) names the first issue of a rework from outside its reading that a Start sent without findings. PlanRunning(story,plan) names the running plan that holds the story, which a Start of no plan neither replaces nor joins until that plan ends. The story's version is checked first; a story's state alone never means work is running. On a local project, also ItemsDirectoryRefused(directory) while the directory kept for its stories and issues, or its default directory, can no longer be used, as that response says. */
  model WorkConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** BoardLoading(project,read,total,since,from), with a Retry-After header in seconds, while the planner reads the project's board whole and holds none to answer from, as the response BoardLoading says; otherwise as the response RecordUnavailable says: Busy(repository), WorkRecordUnavailable(project,reason) or ViewUnavailable(view,reason). A task's call may answer VerifierBusy instead, as that response says. While the Porelo-Vault the planner takes the forge token from is locked, a call that needs the tracker answers VaultLocked(project,retryAfter) instead, with the same seconds in its Retry-After header and in `parameters.retryAfter`; a read the board held in memory can answer is answered from it. */
  model BoardLoadingOrUnavailable {
    @statusCode statusCode: 503;

    /** The seconds to wait before asking again, sent with BoardLoading and VaultLocked. */
    @header("Retry-After") @minValue(1) RetryAfter?: integer;

    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** NoSuchProject(project), NoSuchStory(story), NoSuchIssue(issue), or TaskNotAnswered(task,offer) for an unknown, void or foreign offer. */
  model NoSuchWork {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** ItemChanged(changed[],items[]), BasisIncomplete(missing[]), PreviewChanged for the `move` of a stop, WorkRunning(story,tasks[]), ReadingNotStopped(issue), ReadingRoundChanged(issue,rounds), ReworkNeedsFindings(issue), TaskEventConflict(task,event,reason), RunChanged(story,reason) or, from `resaveWork`, SaveOfRun(save). Subjects are checked before echoing. On a local project, also ItemsDirectoryRefused(directory) while the directory kept for its stories and issues, or its default directory, can no longer be used, as that response says. */
  model RunConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** A task's call (NotForAgents), answered before its body is read, as NotForAgents says; or a Start into a working state whose rule asks for the story's analysis or estimate without the Matrix homeserver (AnalysisNeedsChat), as AnalysisNeedsChat says. */
  model StoryWorkForbidden {
    @statusCode statusCode: 403;
    @header("Content-Type") contentType: "application/problem+json";
    @body @oneOf body: Problem | AnalysisProblem;
  }
  /** The project is not known (NoSuchProject) or has no such story (NoSuchStory); or the story a Start into a working state whose rule asks for its analysis or estimate is no longer on the board when the analysis is made (NoStory, naming `story`). */
  model StoryWorkNotFound {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body @oneOf body: TrackerProblem | AnalysisProblem;
  }
  /** Any conflict WorkConflict names, as it says; or, for a Start into a working state whose rule asks for the story's analysis or estimate, AnalysisChanged: a story or issue changed since the versions the Start was judged on, each named in `parameters.reasons`; nothing is recorded. FunctionsNotOffered(project,functions) when this machine's Porelo does not offer every function the work needs, each missing one in `parameters.functions`: no issue moved, and no finding is written. ToolNotReleased(role,server,entry) when a role the work uses names a tool the project's file does not release: `entry` is what is not released, absent where the file does not list the server at all; `role` stands alone where Porelo could not judge the role's tools, the detail saying why; nothing is recorded or started. */
  model StoryWorkConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body @oneOf body: PlanProblem | AnalysisProblem;
  }
  /** A target changed since the version `seen` holds for it (ItemChanged), a target has no version in `seen` (BasisIncomplete), or the batch's preview, computed again, answers another digest than the one sent (PreviewChanged, naming nothing the window could send back). A preview, which carries no versions, answers none of these. On a local project, also ItemsDirectoryRefused(directory) while the directory kept for its stories and issues, or its default directory, can no longer be used, as that response says. A `requestKey` given before with other content or by another caller is refused as RequestKeyReused, and nothing is written. */
  model MoveConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The story the assistant is for cannot be moved into the pre-analysis (MoveNotAllowed, the reason in words): it has an issue not closed as not planned, stands in no state before the pre-analysis, or its project's workflow has no such state or its tracker no such option; nothing is moved, recorded or started. Or a line of the words carries a date (TextDated), as the response TextDated says. */
  model AssistantRefused {
    @statusCode statusCode: 422;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A move is refused: its state is entered only by work and the item is a story (EnteredOnlyByWork), is no waiting or closed state (StateNotAllowed), or the move is not allowed (MoveNotAllowed): it names no item or one twice, closes a parent over an open sub-issue, completes a story while an issue of it stands neither in Review nor closed (its reason naming each such issue with its state), a story's priority is set below the highest of its open issues (naming the issue) or a story that an issue's priority would raise cannot be set, the body cannot be read, or the item cannot be saved in its repository. */
  model MoveRefused {
    @statusCode statusCode: 422;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A target of the write changed since the version `seen` holds for it (ItemChanged, naming each such target and answering it as it stands, or gone), or `seen` holds no version for a target (BasisIncomplete, naming each). On a local project, also ItemsDirectoryRefused(directory) while the directory kept for its stories and issues, or its default directory, can no longer be used, as that response says. A new issue also refuses a line of its title or mustBeTrue that names who asked for it while the body does not carry `confirm: true` (TextNeedsConfirm, item `new` and warnings, as the TextConflict response says). A `requestKey` given before with other content or by another caller is refused as RequestKeyReused, and nothing is written. */
  model IssueConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The call's `requestKey` was given before with other content or by another caller (RequestKeyReused), or a local project's directory can no longer be used (ItemsDirectoryRefused), as that response says. Nothing is written. */
  model CommentConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A project name or story id was refused (InvalidName), or the body is no priority change (PriorityNotAllowed, naming the story): not one JSON object of at most 65536 bytes with exactly the members seen and priority, one of the priorities the board offers. What was sent is never repeated. */
  model PriorityRefused {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A target changed since the version `seen` holds for it (ItemChanged), a target has no version in `seen` (BasisIncomplete), or the correction's preview, computed again, answers another digest than the one sent (PreviewChanged). A preview, which carries no versions, answers none of these. On a local project, also ItemsDirectoryRefused(directory) while the directory kept for its stories and issues, or its default directory, can no longer be used, as that response says. A `requestKey` given before with other content or by another caller is refused as RequestKeyReused, and nothing is written. */
  model CorrectionConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A correction is refused (CorrectionRefused): the warning no longer stands on the item or the repository, another warning holds the item back (its words), the item's id names two items, the choice is none of those the correction offers - a Labels takes none -, the repository is none of the project's, or the correction is a Move, which /moves carries out. Its `item` names the story, the issue or the repository. A body that cannot be read is refused as a move's is (MoveNotAllowed, "The body is no correction."), and so is an item that cannot be saved in its repository: an offered correction is still refused so when its head cannot be edited, and nothing is written; a repository's label call its forge refuses, and a read of its labels anew the forge refuses, is refused so too, named by the forge's status alone. */
  model CorrectionRefused {
    @statusCode statusCode: 422;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A task's call names a closed state of the workflow, which the person sets, in the window; or a state behind a reading state, one later in the workflow's order than the first reading state, the state of a work rule whose role reads, which only the reading's answer or the person sets; or any state while the project's work rules are not read, so no reading state is known (PersonOnly). `item` names the item, empty for a new issue, and `to` the state refused. Refused before the move is judged, and nothing is saved. The person's assistant is refused only what the head of this contract keeps from it too. A task's call its grant does not allow answers OperationNotGranted(operation) instead, as that response says. */
  model PersonOnly {
    @statusCode statusCode: 403;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A new issue is refused (IssueNotAllowed): the body is no new issue or is larger than 1056672 bytes (field empty), or a field is out of bounds (field repository, title, mustBeTrue, size, worker, seen, proposedBy, priority, story, confirm or labels, a name outside the topic labels among them), or the store cannot write it in its repository, such as a repository whose issues give no prefix (field empty) or a body longer than the tracker takes (field mustBeTrue, final: the same text is refused again). A GitHub create's initial placement is refused before creation with StateNotAllowed for an unknown or closed state, or MoveNotAllowed for another move refusal; item is empty. A state the workflow lacks is refused with StateNotAllowed on every store before anything is created. What was sent is never repeated, but for a line of the title or mustBeTrue that carries a date, refused before anything is created (TextDated, item `new`, part, line and text, as the TextDated response says). */
  model IssueRefused {
    @statusCode statusCode: 422;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The project is not known (NoSuchProject), or the board does not offer the issue to add, or the tracker no longer holds it (NotUnlisted, naming the issue); an issue on the board or outside its workflow answers so too, and the window reads the board again. */
  model NotUnlisted {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A local project's directory for its stories and issues was refused (ItemsDirectoryRefused): on PUT /projects/{project}/tracker/items with 400, the directory chosen or the body; with 409 on every call that reads or writes the project's stories and issues, among them GET /projects/{project}/events when the first read is refused before the stream starts, while the directory kept, or the default directory, can no longer be used. The planner never reads or writes the default directory in place of a kept one meanwhile. `detail` is exactly one of these phrases, never words of the system or a link's target: "The directory does not exist.", "The path is not a directory.", "The path is or passes through a symbolic link.", "The directory is not this account's alone.", "The path is not an absolute path in normal form.", "The path is longer than 4095 bytes in UTF-8.", "The body is not one JSON object of at most 8192 bytes with exactly the members directory and seen.", or "The kept choice of directory is not one the planner wrote.". `parameters.directory` names the directory only when it is an ItemsDirectory; a body refused, or a directory that is no ItemsDirectory, is refused without it. On the PUT, `parameters.project` names the project. */
  model ItemsDirectoryRefused400 {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The project is not known (NoSuchProject), or its outbox holds no group of that id (NoSuchSave, naming it), as after another window dropped it or once a resend wrote it whole; the window reads the board again. */
  model NoSuchSave {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The group is not refused or held, because it runs or another window resent it (SaveNotHeld); on a resend, the group is one its maker settles (SaveSettledByMaker) or kept from another repository or branch (SaveFromElsewhere, naming that repository and, when there is one, its branch), or a target changed since the version the group was judged on (ItemChanged, naming each such target and answering it as it stands, or gone), or the group kept no version for a target (BasisIncomplete, naming each). SaveNotHeld, SaveSettledByMaker and SaveFromElsewhere name the group as `save`. */
  model SaveConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The project is not known (NoSuchProject), no save came under this id or key (NeverTaken), or the planner holds none and cannot tell whether one came (SaveNotTold). */
  model SaveNotHere {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The save was taken, ended and has left the newest 1000 the planner keeps. */
  model SaveNoLongerKept {
    @statusCode statusCode: 410;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** A task's call while Porelo verifies as many task calls as the planner lets it at once, four (VerifierBusy), answered at once, before its signature is judged, with `Retry-After: 1`; the person's calls never wait on it. Every operation open to tasks may answer it. */
  model VerifierBusy {
    @statusCode statusCode: 503;

    /** The seconds after which the call may be sent again. */
    @header("Retry-After") RetryAfter?: "1";

    @header("Content-Type") contentType: "application/problem+json";
    @body body: Problem;
  }
  /** QuerySyntax(position,expected,found) for a text outside the language, a bound of it or a word it does not take; QueryTooLong(characters,most); UnknownView(view,views); UnknownColumn(view,column,columns); WrongType(view,column,expected,position); InvalidName naming the part `next` for a cursor that is not this text's, or a project name that is not one; InvalidSettings(detail) for a body that is malformed JSON, no object, holds a member other than `text` and `after`, holds a `text` that is no non-empty string or an `after` that is neither a string nor null, or is larger than 65536 bytes (room for a text of 4000 code points escaped as surrogate pairs and a cursor), with the fixed detail `The query request is invalid.` in the problem's `detail` and in `parameters.detail`. `expected` is a list of words and `found` the offending token, at most 200 characters. */
  model QueryRefused {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** The call's `requestKey` was given before with other content or by another caller; nothing is written. */
  model RequestKeyReused {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: TrackerProblem;
  }
  /** PlansNeedHomeserver(project): the Matrix homeserver, which plans need, is not installed on this computer, or not completely; listPlans, which reads every project, names no project. A task's call of an operation only the person calls answers NotForAgents instead, as that response says. A task's call its grant does not allow answers OperationNotGranted(operation) instead, as that response says. */
  model PlansNeedHomeserver {
    @statusCode statusCode: 403;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** The project is not known (NoSuchProject), or it holds no plan of the id the path names (NoPlan): getPlan and getPlanEvents for a plan it does not hold, endPlan, setPlanInputs, previewPlan, renamePlan, switchDeputy, putVariant, removeVariant and takeVariant also for one that no longer runs, getVariants, getPlanReport and markPlanRead also for a draft, getDraft, putDraft, deleteDraft and releasePlan also for one that is no draft. A deleted draft is held by no path. The mock mode answers NoPlan to createDraft, as it keeps no draft. */
  model NoPlan {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** OperationNotGranted(operation) and PlansNeedHomeserver(project), as those responses say; or NeedsRight(right): the role of the calling task does not hold the right the operation needs, as `x-needs-right` names it. */
  model DeputyForbidden {
    @statusCode statusCode: 403;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** OperationNotGranted(operation) and PlansNeedHomeserver(project), as those responses say; or NeedsRight(right): the role of the calling task does not hold the right the operation needs, as `x-needs-right` names it. NotTheDeputys(issue,reason,answer): the answer does not fit the item, `reason` being what it asks for. PersonOnly(issue,reason): only the person answers this item. */
  model NeedForbidden {
    @statusCode statusCode: 403;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** As the response NoPlan says for a plan the project does not hold and for a draft; or NotThisPlan(plan): the calling task belongs to another plan, or to none. At changePlanInputs and splitStory over planner.sock the body is empty. */
  model NotOfThisPlan {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** As the response NoPlan says for a plan the project does not hold and for a draft; or NotThisPlan(plan): the calling task belongs to another plan, or to none. NoSuchNeed(issue): the issue is none of this plan's or asks nothing. */
  model NoSuchNeed {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** As the response NoPlan says for a plan the project does not hold and for a draft; or NotThisPlan(plan): the calling task belongs to another plan, or to none. NoSuchTask(task): no task of this plan at work has the name, or it is a deputy or an assistant. Over planner.sock the body is empty. */
  model NoSuchTask {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** PlanNotRunning(plan,state): the plan is HELD or ENDED; HELD also for every answer but LEAVE while the plan is over a usage bound of its own. ItemMoved(issue,state,maker,revision): `seen` is no longer how it stands; read again and decide anew. DeputyLimit(issue,answer,most): the answer was given for this issue in this plan as often as it may be, `most`. WorkRunning(story): a save of the issue's run or story is under way, so nothing is written; the same answer may be sent again once it ended. */
  model NeedConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** PlanNotRunning(plan,state): the plan is HELD or ENDED. ItemMoved(task,state,maker,revision): `seen` is no longer how it stands; read again and decide anew. ReportNotConfirmed(task,finding): the plan's watch does not see it. None of them stops the task. */
  model ReportConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** As the response RecordUnavailable says; at getPlanWork, answerNeedsYou, changePlanInputs and splitStory, which need the board, also BoardLoading, as the response BoardLoading says, with a Retry-After header in seconds; at a task's answerNeedsYou and at reportTask, changePlanInputs and splitStory, Busy(repository) too while the planner has not yet looked at the project's plans after its start and so cannot tell whether the plan is held, `repository` being the project's name, and the same call may be sent again; at splitStory, Busy(repository) also while another split of the plan is open, one of whose issues it is not known whether it stands; or TasksUnreadable: Porelo's list of tasks could not be read, so the planner cannot tell which task calls. It names no parameter, nothing is written, and the call may be sent again. */
  model DeputyUnavailable {
    @statusCode statusCode: 503;

    /** The seconds to wait before asking again, sent with BoardLoading and VaultLocked. */
    @header("Retry-After") @minValue(1) RetryAfter?: integer;

    @header("Content-Type") contentType: "application/problem+json";
    @body @oneOf body: TrackerProblem | PlanProblem;
  }
  /** InvalidName for an invalid project name or plan id; InvalidSettings(detail) for a body that is malformed JSON, lacks a member or holds another one, or whose `change` holds none or several; InvalidInput(project,detail,issue) for a blocker that makes issues wait for each other in a circle, the tracker's blockers counted in, or an issue wait for itself, `issue` being the one that would wait; InvalidInput(project,detail) for a field out of its bounds, such as more than 4 sub-agents, a reason that is no line of words or a `seen` above the plan's revision, judged before BoundReached; or InvalidInput(project,detail,lane) for a lane the plan does not know. */
  model PlanInputChangeRefused {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** InvalidName for an invalid project name, plan id or story id; InvalidSettings(detail) for a body that is malformed JSON, lacks a member or holds another one; InvalidInput(project,detail) for a field out of its bounds, a reason that is no line of words or a `seen` above the plan's revision. */
  model PlanSplitRefused {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** PlanNotRunning(plan,state): the plan is HELD, one over a usage bound of its own included, or ENDED. PlanChanged(project): an input, the scope or the plan's state changed after `seen`; read the plan again and decide anew. NotInPlan(plan,issue): the plan does not hold the issue, of a blocker's two the one that waits first. BoundReached(lane,most) for sub-agents and BoundReached(most) for the WIP limit: the person set less, `most`. */
  model PlanInputChangeConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** PlanNotRunning(plan,state): the plan is HELD, one over a usage bound of its own included, or ENDED. PlanChanged(project): an input, the scope or the plan's state changed after `seen`; read the plan again and decide anew. NotInPlan(plan,story): the plan does not hold the story, or the id is that of an issue of no story, which is not split. BoundReached(story,bound,used): with these issues the assistant would add more than the person allows for the story, or, with `story` alone, the person set no bound for it; nothing is made. */
  model PlanSplitConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** PlanChanged(project) when the plan's revision is not the one `seen` names; read the plan again and decide anew. */
  model PlanConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** RevisionGone(project,oldest) when the revision asked for is no longer kept; `parameters.oldest` names the oldest kept revision, from which a reader goes on. */
  model RevisionGone {
    @statusCode statusCode: 410;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** InvalidName for an invalid project name, plan id or a further story's id of no form; InvalidSettings(detail) for a body that is malformed JSON or holds another member, or for an end other than the plan's and more than 168 hours after now; InvalidInput(project,detail,story) naming in `story` an issue of the order the plan does not hold or one named twice, a story of the story bounds no issue of the plan is in, a further story of previewPlan that the board does not hold, or sub-agents above 4 for a lane. */
  model PlanInputRefused {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** InvalidName for an invalid project name or plan id; InvalidSettings(detail) for a body that is malformed JSON, lacks `name` or `seen`, or holds another member; InvalidInput(project,detail) for a name that is empty, only blanks, longer than 120 code points, or holds a control character, a line or paragraph separator or an unpaired surrogate. */
  model PlanNameRefused {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** InvalidName for an invalid project name or plan id; InvalidSettings(detail) for a body that is malformed JSON, lacks `revision` or holds another member; InvalidInput(project,detail) for a revision above the plan's. */
  model PlanReadRefused {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** As the response PlanInputRefused says for the inputs, and as PlanNameRefused says for `name` and `seen`; or VariantTooLarge(project,most) for a variant over 64 KiB, `most` the bytes one may have. */
  model PlanVariantRefused {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** As the response PlanNameRefused says; InvalidInput(project,detail) also for a variant whose end differs from the plan's and is not after now, and for a change too large for one event of the plan's log; InvalidSettings(detail) also for one whose end differs from the plan's and is more than 168 hours after now. */
  model PlanVariantTakeRefused {
    @statusCode statusCode: 400;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** As the response NoPlan says, or NoVariant(project) when the plan holds no variant of the name. */
  model NoVariant {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** PlanChanged(project) when the plan's revision is not the one `seen` names; read the plan again and decide anew. VariantLimit(project,most) when the plan already keeps as many variants as it may, `most`, and the name is none of theirs; remove one first. */
  model PlanVariantConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** PlanChanged(project) when the draft's revision is not the one `seen` names, DraftEmpty(project) for a draft that holds no issue, or DraftNotReady(project,checks) while a check of the draft is open, each check in `parameters.checks` as getDraft names it; read the draft again, settle its checks and release anew. DraftAnalysisNotAccepted(project,analysis,checks) while the draft's analysis, the only open check, is not accepted, or none could be made, which leaves `analysis` out, that check in `parameters.checks`. None of them changes anything, but that the release may have made the draft's missing analysis. ItemChanged(changed,items) when an issue of the draft changed on the tracker since the board was read, so its field Plan was not written; the draft stays a draft. HomeserverBeingRemoved(project) when the Matrix homeserver is being removed from this computer, so no draft is released. FunctionsNotOffered(project,functions) when this machine's Porelo does not offer every function the work needs, each missing one in `parameters.functions`: the draft stays a draft, and no mark is written. ToolNotReleased(role,server,entry) when a role the work uses names a tool the project's file does not release: `entry` is what is not released, absent where the file does not list the server at all; `role` stands alone where Porelo could not judge the role's tools, the detail saying why; nothing is recorded or started. */
  model DraftConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** MoveNotAllowed(item,from,to,reason) when the release cannot write the draft's mark in the text field Plan of an issue: `item` names the issue, and `reason` says that its field names another plan or holds a text that is no plan's mark, or that the project's board has no text field Plan, or that the project is kept in a local directory, which keeps no such field. The draft stays a draft and every mark the release wrote is cleared again; with no field Plan, no plan of the project can be released until the field is added to its board. */
  model PlanMarkRefused {
    @statusCode statusCode: 422;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: PlanProblem;
  }
  /** AnalysisNeedsChat(project): the Matrix homeserver, which carries an analysis's chat, is not installed on this computer, or not completely, so no analysis is made or started; the mock mode answers it to every analysis path. A task's call of an operation only the person calls answers NotForAgents instead. A task's call its grant does not allow answers OperationNotGranted(operation) instead, as that response says. */
  model AnalysisNeedsChat {
    @statusCode statusCode: 403;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: AnalysisProblem;
  }
  /** The project is not known (NoSuchProject), it holds no analysis of the id the path names (NoAnalysis), or a story makeAnalysis names is not on its board (NoStory, naming `story`). */
  model NoAnalysis {
    @statusCode statusCode: 404;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: AnalysisProblem;
  }
  /** AnalysisChanged: a story or issue changed since the person saw it, each named in `reasons`; nothing is made. AnalysisRefused: the answer does not fit where the analysis stands, `code` saying why (and `reasons` for NOT_ACCEPTABLE), ENDED for an analysis that was ended, by the person, by its run or by its draft, NOT_ENDABLE for one endAnalysis does not end; nothing changes, but for the issues an accept wrote before the board refused a later one, which `reasons` names. AnalysisKeysNotReleased: the analysis's key stock holds fewer keys left than the agents to start, `release` the values to release it with; no agent starts. AnalysisStartRefused(refusal): Porelo refused the start of an agent, and the planner stops those this call had started. ToolNotReleased(role,server,entry) when a role the work uses names a tool the project's file does not release: `entry` is what is not released, absent where the file does not list the server at all; `role` stands alone where Porelo could not judge the role's tools, the detail saying why; nothing is recorded or started. */
  model AnalysisConflict {
    @statusCode statusCode: 409;
    @header("Content-Type") contentType: "application/problem+json";
    @body body: AnalysisProblem;
  }
}

namespace Parameters {
  model PageLimit {
    /** Maximum top-level items on this page; the character bound may end it earlier. */
    @minValue(1)
    @maxValue(200)
    @query(#{ explode: true })
    limit?: int64 = 50;
  }
  model PageAfter {
    /** Opaque next cursor from the preceding page of this project and read, with the same filters or search words. Invalid cursors or changed selections answer InvalidName (400). For listStories, each page reads the board current at that page; a changed revision is accepted, and a cursor past the end answers an empty final page. Other reads answer PageChanged (409) on a changed revision, requiring a restart without after. The cursor is a continuation, not an authorization credential. */
    @minLength(1)
    @maxLength(4096)
    @query(#{ explode: true })
    after?: string;
  }
  model ReadState {
    /** Select these states; repeated values are alternatives, absent selects all. */
    @maxItems(200) @query(#{ explode: true }) state?: SelectedWord[];
  }
  model ReadPriority {
    /** Select these priorities; repeated values are alternatives, absent selects all. */
    @maxItems(200) @query(#{ explode: true }) priority?: SelectedWord[];
  }
  model ReadRepository {
    /** Select these repository names; repeated values are alternatives, absent selects all. */
    @maxItems(200) @query(#{ explode: true }) repository?: Name[];
  }
  model Project {
    /** The project's name. */
    @path project: Name;
  }
  model Analysis {
    /** The analysis's id, as makeAnalysis answered it. */
    @path analysis: AnalysisId;
  }
  model Plan {
    /** The plan's id, as getProjectPlans lists it. */
    @pattern("^[a-z0-9-]{1,64}$") @path plan: string;
  }
  model Story {
    /** The story's identifier. A character a path segment cannot carry, such as `#`, is percent-encoded in the path; the planner decodes the segment before it checks the id. */
    @path story: StoryId;
  }
  model Issue {
    /** The issue's identifier. A character a path segment cannot carry, such as `#`, is percent-encoded in the path; the planner decodes the segment before it checks the id. */
    @path issue: IssueId;
  }
  model Item {
    /** An issue's or a story's identifier. A character a path segment cannot carry, such as `#`, is percent-encoded in the path; the planner decodes the segment before it checks the id. */
    @path item: IssueId;
  }
  model Attachment {
    /** The attachment's id, as the item names it. */
    @path attachment: AttachmentId;
  }
  model ItemVersion {
    /** The version of the item the caller saw, as getIssue, getStory or a write answered it; the item is the call's one target, so it stands here in place of a `seen`. */
    @query(#{ explode: true }) version: Version;
  }
  model Save {
    /** The id of a save, as a queued move's answer, the board's `pendingSaves` or `GET /projects/{project}/saves` name it. */
    @path save: SaveId;
  }
  model SaveOrKey {
    /** The id of a save, as a queued move's answer, the board's `pendingSaves` or `GET /projects/{project}/saves` name it; to read a save's state its caller's `requestKey` is taken too. A save is dropped by its id alone. */
    @path save: string;
  }
}
