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

/** The conversations of a project, and the messages held for a person. */
@service(#{ title: "Messaging" })
@info(#{ version: "1.3" })
@extension("x-porelo-contract", #{
    service: "messaging",
    contract: "Messaging",
    functions: #[
        #{ name: "Messaging", mandatory: true, since: 0 },
    ],
})
namespace Porelo.Messaging;

/** What every call of this contract may answer instead. */
alias Errors =
    | CommonErrors
    | RoomMembersReadingGone
    | NoTransport
    | NoRoom
    | HomeserverUnreachable
    | MemberExists
    | ConversationRefused
    | NoSuchPeer;

/** Someone who has joined a conversation of a project. */
model MessageMember {
    /** The name join was given. */
    person: string;
    /** The account the transport made for them. */
    user: string;
}

/** The request of MessageKey. */
model MessageKeyRequest {}

/** The answer of MessageKey. */
model MessageKeyAnswer {
    principal: string;
    key: string;
    line: string;
    fingerprint: string;
}

/**
 * This machine's message key, for an interface that writes its machine-signers line into a project itself.
 * It signs no message any more: a task signs with its own certified key, and nothing reads machine-signers.
 */
@post
@route("/Messaging/MessageKey")
@extension("x-porelo-function", "Messaging")
@extension("x-mcp", "false the machine's message signing key, made on its first ask, is the person's")
op MessageKey(@body request: MessageKeyRequest): MessageKeyAnswer | Errors;

/** The request of Peers. */
model PeersRequest {
    /** Container name of the task. */
    task: string;
    /**
     * The project's name, as the other project methods take it. Its verified project.yml is where the peers are declared.
     * It must be the task's own project, whose decisions each peer is answered with; another is refused as
     * InvalidParameter naming project.
     */
    project: string;
}

/** The answer of Peers. */
model PeersAnswer {
    peers: TalkPeer[];
}

/**
 * The peers this task may address, and what a person decided about each: the project file's, and the
 * project's other running tasks when it has a conversation (address '<transport>:', trust vouched).
 *
 * Two things at once because they are read together: the project says who may be addressed, and
 * the mailbox says whether anything currently goes there. An interface that showed only the first
 * would show a peer as available while every message to it waits.
 */
@post
@route("/Messaging/Peers")
@extension("x-porelo-function", "Messaging")
@extension("x-mcp", true)
op Peers(@body request: PeersRequest): PeersAnswer | Errors;

/** A peer a task may address, and what a person decided about it. */
model TalkPeer {
    /** What a message addresses. */
    name: string;
    /** '<transport>:<rest>'. */
    address: string;
    /** 'vouched' or 'external'. It decides whether what arrives is checked again here. */
    trust: string;
    /** How many messages a day this task may exchange with it, each way. */
    perDay: int64;
    /**
     * How many went out to it in the last day, as the budget counts them: a rolling day, so
     * nothing is released by midnight arriving. The next one out is refused at perDay.
     */
    sentToday: int64;
    /** How many from it reached the agent in the last day, counted the same way. */
    receivedToday: int64;
    /**
     * 'prompt', 'allow', 'deny' or 'off' - clearance's four, with the same meanings. Set once in the
     * project's project.yml: 'mail.rules' for the project's own tasks, its conversation and everyone else,
     * or the peer's own 'mode'.
     */
    mode: string;
    /**
     * Whether a person holds everything for this peer, whatever the mode says. For the project: every
     * task of it, including tasks started later, sees the same.
     */
    held: boolean;
}

/** The request of Talk. */
model TalkRequest {}

/** The answer of Talk. */
model TalkAnswer {
    ...TalkEvent;
}

/** The events of Talk. */
@events
union TalkEvents {
    more: TalkAnswer,
    last: TalkAnswer,
}

/**
 * Every mailbox on this machine, as it moves. Streaming only, as Prompts is.
 *
 * The events come from each task's record, which is written as things happen. There is no second
 * copy of the conversation to disagree with it, and an entry never carries what a message said -
 * a stream that quoted refused messages would be a second copy of exactly what was refused.
 *
 * Live only: it says what happens from the moment a client listens, and replays nothing. What is
 * already waiting for a person when a client starts is Held.
 */
@post
@route("/Messaging/Talk")
@extension("x-porelo-function", "Messaging")
@extension("x-porelo-stream", "only")
@extension("x-mcp", "false the window's live feed of a conversation")
op Talk(@body request: TalkRequest): TalkAnswer | SSEStream<TalkEvents> | Errors;

/** The request of Held. */
model HeldRequest {
    /** Container name of one task, or absent for every task on this machine. */
    task?: string;
}

/** The answer of Held. */
model HeldAnswer {
    messages: HeldMessage[];
}

/**
 * Every message a person may be asked to decide about, as it stands now - for an interface that
 * starts after a message was held, which the live stream alone would show as "nothing needs you".
 *
 * Found exactly as ReadHeld and Release find a message, so the list, the reading and the decision
 * cannot disagree. Without what the messages say: reading one is a person's deliberate act, through
 * ReadHeld. held, refused-by-filter and refused-by-porelo wait for a decision; refused-by-person and unchecked are
 * listed because they are still there, and neither can be sent.
 */
@post
@route("/Messaging/Held")
@extension("x-porelo-function", "Messaging")
@extension("x-mcp", true)
op Held(@body request: HeldRequest): HeldAnswer | Errors;

/**
 * What holds a message for a person:
 *
 * - `filter`: the filter found something. The standing says what came of it: with refused-by-filter the filter
 *   stopped the message on its way out, with held it only reported that it would have, in either direction, or
 *   refused it on its way in. It goes before the other two, and stands also when the filter's answer is no longer
 *   there.
 * - `every-message`: a message on its way out, to a receiver for whom a person releases every message.
 * - `outside`: a message on its way in, which comes from outside this machine and is not trusted here, where
 *   `filter` does not apply.
 *
 * "" for a message that waits for another reason, and for one that waits for nobody. Another reason is for instance a
 * limit reached, a message going out that no key signed, or one coming in whose sender is trusted here while the
 * filter is missing, stopped or could not read it. An open list: with "" or a word a reader does not know, it shows
 * the explanations and offers what the standing allows.
 */
@extension("x-porelo-words", #["filter", "every-message", "outside"])
scalar HeldCause extends string;

/**
 * One explanation why a message waits. A reader shows the texts as they stand and words none of its own; a summary
 * that several of them share it shows once.
 */
model HeldExplanation {
    /** The filter's rule, as Finding.ruleId of the contract Filter; "" for an explanation of Porelo's. */
    ruleId: string;
    /** One short sentence, never with a part of the message: the finding's own summary, unchanged, or Porelo's. */
    summary: string;
    /** The explanation in full: the finding's own reason, unchanged, or Porelo's. */
    reason: string;
}

/** One message a person may be asked to decide about. */
model HeldMessage {
    /** Container name of the task whose mailbox holds it. */
    task: string;
    /** held, refused-by-filter, refused-by-porelo, refused-by-person or unchecked. */
    standing: string;
    /** The file, as ReadHeld and Release take it. */
    message: string;
    /** The message id, or "" when none could be read. */
    id: string;
    /** ROLE_USER when a person wrote it, ROLE_AGENT when a task did, or "". */
    role: string;
    /** The peer it was going to or came from, or "". */
    peer: string;
    /** question, answer, status, review-request or handover, or "". */
    kind: string;
    /** When this host first recorded it, RFC 3339, or "". */
    at: string;
    /** Why it is held; where the cause is filter, the filter's whole answer, unchanged, while it is still there. */
    reason: string;
    /** What holds it, or "". */
    cause: HeldCause;
    /**
     * Why it waits, for a person. Where the cause is filter, one for each finding of the filter's that has a
     * summary, in the order found, the same ruleId and summary once; the others, as for a known test value, stand only
     * in the reason. Where no finding has one or the filter's answer is no longer there, a single one of Porelo's says
     * so. For any other cause it is a single one of Porelo's. Empty only when the message waits for nobody or was not
     * found.
     */
    explanations: HeldExplanation[];
    /**
     * "out" when this task was sending it, "in" when it was reaching this task - an external peer's
     * message is held on its way in, before any agent sees it. "" for a message held before the
     * record kept directions.
     */
    direction: string;
    /**
     * This machine's verdict on its sender when it held it, as TalkEvent.mark: "unsigned", "unverified" or "".
     * Shown with the release action; never read from the message. Absent from a daemon before this field.
     * An open set: today "unsigned", "unverified" or "". A reader shows a value it does not know as given, never as
     * trusted.
     */
    mark?: string;
    /**
     * As Task.runtime of TaskControl, for the sending task, from this machine's own record of it, never from the message,
     * as it stood when this host first recorded the message. Absent for a sender that is no task of this machine, and where nothing was recorded.
     */
    runtime?: string;
    /**
     * As Task.lacks of TaskControl, for the sending task, as runtime. Empty, it lacked none; absent, nothing is known
     * here.
     */
    lacks?: string[];
    /**
     * Whether the sending task counts as weaker, as Task.weaker of TaskControl says, from the same record, as it stood when this host first recorded the message.
     * True where that record does not say its runtime or what it lacks. Absent for a sender that is no task of this
     * machine: not known here.
     */
    weaker?: boolean;
}

/** The request of Say. */
model SayRequest {
    /** Container name of the task. */
    task: string;
    /** Who it is addressed to. */
    peer: string;
    /** question, answer, status, review-request or handover. Empty means question. */
    kind: string;
    /** What it says. */
    text: string;
    /** The conversation it belongs to, or empty for a new one. */
    `context`?: string;
}

/** The answer of Say. */
model SayAnswer {
    /** The file written into the outbox. */
    message: string;
    /** WRITTEN. Not 'sent': the next pass decides that. */
    outcome: string;
}

/**
 * Writes a person's own message into a conversation.
 *
 * It lands in the outbox and goes out through the filter like any other message: a person is not a
 * reason to skip the check. What differs is the role, which says a person wrote it.
 *
 * NoSuchPeer when the project has no conversation and no peer of that name - nothing would carry it.
 */
@post
@route("/Messaging/Say")
@extension("x-porelo-function", "Messaging")
@extension("x-mcp", "false a person's own words, written with the person's role")
op Say(@body request: SayRequest): SayAnswer | Errors;

/** The request of Tell. */
model TellRequest {
    /** Container name of the task. */
    task: string;
    /** What the person says. */
    text: string;
}

/** The answer of Tell. */
model TellAnswer {
    /** The file written into the task's inbox. */
    message: string;
}

/**
 * Puts a person's own words straight into a task's inbox, where its agent reads - to the task itself, where
 * Say speaks for a person to a peer. It carries role ROLE_USER and metadata from "person"; it never leaves the
 * machine, so it is neither signed nor filtered.
 */
@post
@route("/Messaging/Tell")
@extension("x-porelo-function", "Messaging")
@extension("x-mcp", "false a person's own words, written with the person's role")
op Tell(@body request: TellRequest): TellAnswer | Errors;

/** The request of ReadHeld. */
model ReadHeldRequest {
    /** Container name of the task. */
    task: string;
    /** Message id or file name, as Talk, Release and 'porelo talk held' take it. */
    id: string;
}

/** The answer of ReadHeld. */
model ReadHeldAnswer {
    /** FOUND, NO_SUCH_MESSAGE or AMBIGUOUS. */
    outcome: string;
    /**
     * held, refused-by-filter, refused-by-porelo, refused-by-person or unchecked, or "". What Release can do with it follows
     * from this: held, refused-by-filter and refused-by-porelo can be sent, the other two never.
     */
    standing: string;
    /** The file, or "". */
    message: string;
    /** The message id, or "". */
    id: string;
    /** ROLE_USER when a person wrote it, ROLE_AGENT when a task did, or "". */
    role: string;
    /** The peer it was going to or came from, or "". */
    peer: string;
    /** question, answer, status, review-request or handover, or "". */
    kind: string;
    /** When this host first recorded it, RFC 3339, or "". */
    at: string;
    /**
     * Its parts, in order, exactly as written: render them as text and never interpret them - no
     * markup, no link resolved, nothing fetched. A part that is not text is named by its media type.
     */
    text: string[];
    /** Why it is held; where the cause is filter, the filter's whole answer, unchanged, while it is still there. */
    reason: string;
    /** What holds it, or "". */
    cause: HeldCause;
    /**
     * Why it waits, for a person. Where the cause is filter, one for each finding of the filter's that has a
     * summary, in the order found, the same ruleId and summary once; the others, as for a known test value, stand only
     * in the reason. Where no finding has one or the filter's answer is no longer there, a single one of Porelo's says
     * so. For any other cause it is a single one of Porelo's. Empty only when the message waits for nobody or was not
     * found.
     */
    explanations: HeldExplanation[];
    /**
     * "out" when this task was sending it, "in" when it was reaching this task - an external peer's
     * message is held on its way in, before any agent sees it. "" for a message held before the
     * record kept directions.
     */
    direction: string;
    /**
     * This machine's verdict on its sender when it held it, as TalkEvent.mark: "unsigned", "unverified" or "".
     * Shown with the release action; never read from the message. Absent from a daemon before this field.
     * An open set: today "unsigned", "unverified" or "". A reader shows a value it does not know as given, never as
     * trusted.
     */
    mark?: string;
}

/**
 * Reads one message a person is asked to decide about, in full, so they decide about what it says
 * rather than releasing it unread: a held one, one the filter refused, or one it could not check.
 *
 * Looked up exactly as Release looks it up. A refused message holds what was refused, secrets
 * included, and is shown to the person asking - at the operator's word, so a person can still decide
 * to deliver it. It is never in the stream or the record, which stay without content.
 */
@post
@route("/Messaging/ReadHeld")
@extension("x-porelo-function", "Messaging")
@extension("x-mcp", "false hands out a refused message's text")
op ReadHeld(@body request: ReadHeldRequest): ReadHeldAnswer | Errors;

/** The request of Release. */
model ReleaseRequest {
    /** Container name of the task. */
    task: string;
    /** Message id or file name, as Talk and 'porelo talk held' show it. */
    id: string;
    /** Whether to refuse it for good. The sender is told. */
    refuse?: boolean;
    /** With refuse: why, in the person's words. The sender is told them with the refusal. */
    reason?: string;
}

/** The answer of Release. */
model ReleaseAnswer {
    /** RELEASED, REFUSED, DELIVERED_DESPITE_FILTER, NOT_DELIVERABLE, NO_SUCH_MESSAGE or AMBIGUOUS. */
    outcome: string;
    /** The file it acted on, or "". */
    message: string;
    /** The message id, or "". */
    id: string;
    /**
     * Why, in a sentence a person reads: for NOT_DELIVERABLE, and for a message held on its way in
     * that RELEASED gave to this task. "" otherwise. Not a contract; code is.
     */
    detail: string;
    /** Which case, for NOT_DELIVERABLE only; absent for every other outcome. */
    code?: NotDeliverable;
}

/**
 * Releases one held message, or refuses it for good - or, for one the filter refused, delivers it
 * after all, or keeps it refused as a person's decision.
 *
 * Released or refused, never edited: what the record shows a task said has to be what the task
 * said. A refused message delivered after all goes straight to its transport, never through the
 * filter's accepted directory, and the record says it went despite the filter. An external peer's
 * own filter checks it again. What a person refused for good, and what the filter could not check,
 * is never sent.
 */
@post
@route("/Messaging/Release")
@extension("x-porelo-function", "Messaging")
@extension("x-mcp", "false the person's own judgement")
op Release(@body request: ReleaseRequest): ReleaseAnswer | Errors;

/**
 * Why a release cannot go, beside Release's detail sentence, so a client says what to do for each
 * case without matching on the sentence. A client MUST render a value it does not know rather than
 * failing on it; this enumeration may gain entries.
 *
 * - `NOT_IN_CONVERSATION`: Held from a task that is not enrolled in its conversation on the transport. Starting the task again
 *   enrols it; then the release goes.
 * - `REFUSED_BEFORE`: A person refused it for good, and the sender was told. Nothing sends it; the task writes anew.
 * - `UNCHECKED`: The filter could not check it at all, so nobody here can say what a peer would read. Nothing
 *   sends it; the task writes anew.
 * - `NO_ADDRESSEE`: The filter refused it, and it addresses nobody this host can send to. The task writes it anew
 *   to a peer.
 * - `PEER_NOT_ALLOWED`: The filter refused it, and the project may not address its peer. The project file names the
 *   peers a task may address.
 * - `SIGNATURE_MISSING`: The filter refused it, and the signature the host made when it took the message in is not
 *   beside it, so it is not sent. The task writes it anew.
 */
@extension("x-porelo-words", #[
    "NOT_IN_CONVERSATION", "REFUSED_BEFORE", "UNCHECKED", "NO_ADDRESSEE", "PEER_NOT_ALLOWED", "SIGNATURE_MISSING",
])
scalar NotDeliverable extends string;

/** The request of Moderate. */
model ModerateRequest {
    /**
     * A task of the conversation the decision is for. Absent, it is for the project's tasks that take part in
     * no conversation.
     */
    task?: string;
    /**
     * The project's name, as the other project methods take it. Its verified project.yml decides whether unread work may leave.
     */
    project: string;
    /** The peer to decide about. */
    name: string;
    /** Whether to hold everything for it, or absent to leave that as it is. */
    held?: boolean;
    /** Refused when given: a mode is set in project.yml. Accepted so an older client is told why. */
    mode?: string;
}

/** The answer of Moderate. */
model ModerateAnswer {
    name: string;
    mode: string;
    held: boolean;
}

/**
 * Holds a peer or releases it, in one conversation of the project: for every task of it, including tasks
 * started later, and for no task of another conversation.
 *
 * A mode is not set here: the project's project.yml sets it once, for every task, and a 'mode' given
 * here fails with a message that says where.
 */
@post
@route("/Messaging/Moderate")
@extension("x-porelo-function", "Messaging")
@extension("x-mcp", "false holding or releasing a peer's messages is the person's")
op Moderate(@body request: ModerateRequest): ModerateAnswer | Errors;

/** The request of JoinMessages. */
model JoinMessagesRequest {
    project: string;
    /** The conversation, as the starts of its tasks named it. */
    conversation: string;
    /** Whom the account is for, as MessageMembers lists them. */
    person: string;
}

/** The answer of JoinMessages. */
model JoinMessagesAnswer {
    transport: string;
    login: Record<string>;
    shown: string;
}

/**
 * Lets a person into one conversation of a project with an account made for them; a person who has joined already is
 * MemberExists. Answered once: the login is in this reply and nowhere else, never kept.
 *
 * 'login' is built from the transport's answer: homeserver, user and room, and port when the homeserver is on this
 * machine's loopback - a client elsewhere then forwards that port (ssh -L port:127.0.0.1:port) before its client
 * reaches the server. 'shown' is what a terminal prints, and the only place a password appears.
 */
@post
@route("/Messaging/JoinMessages")
@extension("x-porelo-function", "Messaging")
@extension("x-mcp", "false who is in a conversation is the person's")
op JoinMessages(@body request: JoinMessagesRequest): JoinMessagesAnswer | Errors;

/** The request of MessageMembers. */
model MessageMembersRequest {
    project: string;
    /** The conversation, as the starts of its tasks named it. */
    conversation: string;
}

/** The answer of MessageMembers. */
model MessageMembersAnswer {
    members: MessageMember[];
}

/** Who has joined one conversation of a project, by the name join was given. */
@post
@route("/Messaging/MessageMembers")
@extension("x-porelo-function", "Messaging")
@extension("x-mcp", "false who is in a conversation is the person's")
op MessageMembers(@body request: MessageMembersRequest): MessageMembersAnswer | Errors;

/** The request of RoomMembers. */
model RoomMembersRequest {
    project: string;
    /** The conversation, as the starts of its tasks named it. */
    conversation: string;
}

/** The answer of RoomMembers. */
model RoomMembersAnswer {
    room: string;
    members: RoomMember[];
    paged?: RoomMembersPaged;
}

/**
 * Reads the room of one conversation through its transport without setting it up or changing membership.
 * An existing empty room returns members: []; no configured or set-up room is NoRoom.
 * NoTransport means no installed transport offers members. HomeserverUnreachable is exit 75;
 * missing settings or secrets (78) and malformed answers (76) are ConversationRefused.
 * This operator-facing query is never offered through a task's MCP socket.
 * A transport's answer may hold 16 MiB, a reply one of 8 MiB: when the members do not fit,
 * members holds the first of them, paged says how many there are, and RoomMembersPage gives the rest of
 * this same reading. Absent when every member is here.
 */
@post
@route("/Messaging/RoomMembers")
@extension("x-porelo-function", "Messaging")
@extension("x-mcp", "false a host-credentialed query that returns unfiltered server names for the operator")
op RoomMembers(@body request: RoomMembersRequest): RoomMembersAnswer | Errors;

/** How much of a RoomMembers reading there is when its reply holds only the first members. */
model RoomMembersPaged {
    /**
     * Names the reading, which the daemon keeps ten minutes for RoomMembersPage: 32 lowercase hexadecimal
     * digits.
     */
    reading: string;
    /** How many members the reading holds. */
    members: int64;
    /** Where the next page starts, as RoomMembersPage.from. */
    next: int64;
}

/** The request of RoomMembersPage. */
model RoomMembersPageRequest {
    project: string;
    /** RoomMembers.paged.reading. */
    reading: string;
    /**
     * paged.next, or a page's next. A position at or past the reading's last member, or below 0, answers
     * InvalidParameter naming from.
     */
    from: int64;
}

/** The answer of RoomMembersPage. */
model RoomMembersPageAnswer {
    members: RoomMember[];
    /** Where the next page starts; absent when this page ends the reading. */
    next?: int64;
}

/**
 * The rest of a RoomMembers reading that did not fit its reply, page by page: putting the pages after the
 * first reply gives the members whole, in their order, each once. Each page fits one message. Never
 * offered through a task's MCP socket, as RoomMembers is not.
 */
@post
@route("/Messaging/RoomMembersPage")
@extension("x-porelo-function", "Messaging")
@extension("x-mcp", "false a host-credentialed query that returns unfiltered server names for the operator")
op RoomMembersPage(@body request: RoomMembersPageRequest): RoomMembersPageAnswer | Errors;

/**
 * The reading is not kept: ten minutes have passed since RoomMembers answered it, newer readings took its
 * place (the daemon keeps the 16 newest, at most 64 MiB of them together), the daemon started again, or it
 * is no reading of this project. The client asks RoomMembers again.
 */
@error
@extension("x-porelo-kind", "unknown")
model RoomMembersReadingGone {
    @statusCode _: 404;
    error: "RoomMembersReadingGone";
    parameters: {
        project: string;
        reading: string;
    };
}

/** Transport claims for display, never authority to deliver a message or act on a task. */
model RoomMember {
    /** The account's id in the room. */
    id: string;
    /** The name the room shows for it. */
    shown: string;
    /** join or invite. */
    state: string;
    /** task, person, helper or other. An other member is never taken as a task. */
    kind: string;
    /**
     * Present only for a task recorded on this machine as belonging to the requested project.
     * Only this account's own task members are included.
     */
    task?: string;
}

/** No installed transport serves this for the project. */
@error
@extension("x-porelo-kind", "unknown")
model NoTransport {
    @statusCode _: 404;
    error: "NoTransport";
    parameters: {
        project: string;
        transport: string;
    };
}

/** The project's conversation has no room configured or set up. */
@error
@extension("x-porelo-kind", "unknown")
model NoRoom {
    @statusCode _: 404;
    error: "NoRoom";
    parameters: {
        project: string;
    };
}

/** The conversation's homeserver does not answer; 'message' and 'code' are the transport's. */
@error
@extension("x-porelo-kind", "unavailable")
model HomeserverUnreachable {
    @statusCode _: 503;
    error: "HomeserverUnreachable";
    parameters: {
        project: string;
        transport: string;
        message: string;
        code: int64;
    };
}

/** The person has joined already. */
@error
@extension("x-porelo-kind", "conflict")
model MemberExists {
    @statusCode _: 409;
    error: "MemberExists";
    parameters: {
        person: string;
        user: string;
    };
}

/**
 * The transport refused; message is its own words, code its exit code (75 temporary, 77 refused, 78
 * configuration missing).
 */
@error
@extension("x-porelo-kind", "refused")
model ConversationRefused {
    @statusCode _: 403;
    error: "ConversationRefused";
    parameters: {
        message: string;
        code: int64;
    };
}

/**
 * A person's message to a name nothing would carry it to: the project has no conversation and no
 * peer of that name. detail says what to change.
 */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchPeer {
    @statusCode _: 404;
    error: "NoSuchPeer";
    parameters: {
        peer: string;
        detail: string;
    };
}

/** What happened to one message of a task's mailbox. */
model TalkEvent {
    /** Container name of the task whose mailbox this is about. */
    task: string;
    /** When it happened, RFC 3339. */
    at: string;
    /**
     * taken, queued, sent, deferred, held, delivered, duplicate, refused (by a person), overridden
     * (delivered by a person although the filter refused it) or read (what the task sent was read where it
     * went, as a transport that confirms reading says; detail gives when).
     */
    event: string;
    /** The message's file name. */
    message: string;
    /** Its message id, or "" when none could be read. */
    id: string;
    /** The peer it was going to or came from, or "". */
    peer: string;
    /** Why, for the events that have a why. "" otherwise. */
    detail: string;
    /**
     * This machine's own verdict on who sent it: "unsigned" when no certified key of a task signed it - one
     * that arrived without a believed signature, or one its own task had no key to sign - "unverified" when
     * its key is believed and nothing here verified the sending task's project, "" otherwise. Read from what
     * the pass checked, never from the message; a sender that leaves a mark out is not certified by that.
     * Absent from a daemon before this field.
     * An open set: today "unsigned", "unverified" or "". A reader shows a value it does not know as given, never as
     * trusted.
     */
    mark?: string;
    /**
     * As Task.runtime of TaskControl, for the sending task, from this machine's own record of it, never from the message,
     * as it stood at this event. Absent for a sender that is no task of this machine, and where nothing was recorded.
     */
    runtime?: string;
    /**
     * As Task.lacks of TaskControl, for the sending task, as runtime. Empty, it lacked none; absent, nothing is known
     * here.
     */
    lacks?: string[];
    /**
     * Whether the sending task counts as weaker, as Task.weaker of TaskControl says, from the same record, as it stood at this event.
     * True where that record does not say its runtime or what it lacks. Absent for a sender that is no task of this
     * machine: not known here.
     */
    weaker?: boolean;
}
