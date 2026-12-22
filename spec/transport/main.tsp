import "@typespec/http";
import "@typespec/openapi";
import "../common/describe.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

/**
 * A transport: a program on the host that carries signed messages between Porelo installations and may keep the
 * conversation they stand in. Porelo finds it as an installed adapter whose describe offers the service `transport`,
 * runs it with a verb and reads the one JSON object it prints. It is served over no socket, so this contract has no
 * calls: it holds the documents, and doc/transport.md the command lines, the standard input and the exit codes.
 *
 * No member is a closed list: a word the reader does not know is passed over. A value of another type than the one
 * written here refuses the document, naming the member.
 */
@service(#{ title: "Transport" })
@info(#{ version: "1.0" })
@extension("x-porelo-contract",
    #{
        service: "transport",
        contract: "Transport",
        functions: #[
            #{ name: "send", mandatory: true, since: 0, calls: #[] },
            #{ name: "poll", mandatory: false, since: 0, calls: #[] },
            #{ name: "receipt", mandatory: false, since: 0, calls: #[] },
            #{ name: "read", mandatory: false, since: 0, calls: #[] },
            #{ name: "setup", mandatory: false, since: 0, calls: #[] },
            #{ name: "enroll", mandatory: false, since: 0, calls: #[] },
            #{ name: "retire", mandatory: false, since: 0, calls: #[] },
            #{ name: "close", mandatory: false, since: 0, calls: #[] },
            #{ name: "join", mandatory: false, since: 0, calls: #[] },
            #{ name: "part", mandatory: false, since: 0, calls: #[] },
            #{ name: "members", mandatory: false, since: 0, calls: #[] },
            #{ name: "clear", mandatory: false, since: 0, calls: #[] },
            #{ name: "settings", mandatory: false, since: 0, calls: #[] },
            #{ name: "admit", mandatory: false, since: 0, calls: #[] },
            #{ name: "dismiss", mandatory: false, since: 0, calls: #[] }
        ],
    }
)
namespace Porelo.Transport;

/** A credential the transport is given or borrows. An entry without a name, or without lent, lends nothing. */
model Credential {
    /**
     * The variable's name, `[A-Z][A-Z0-9_]*`. One that is borrowed begins, after `PORELO_`, with the transport's name
     * and `_`, in any case.
     */
    name?: string;

    /** How it reaches a verb where the transport does not take its secrets on its standard input: "env". */
    as?: string;

    /** The verbs it is borrowed for from the person's vault; "setup" and "enroll" alone are ever lent to. */
    lent?: string[];
}

/** A socket the transport serves on. */
model Socket {
    /** A lower-case word of at most 32 letters, digits and hyphens, each role once. */
    role: string;

    /** The socket's absolute path, in normal form. */
    path: string;
}

/**
 * How the transport is kept: the arguments that run each command, 1 to 16 of them, with the literal `<dir>` for the
 * directory. Porelo runs neither.
 */
model Keeps {
    backup?: string[];
    restore?: string[];
}

/**
 * What `describe` prints. poll, confirms and lifecycle agree with the functions the service names: poll requires
 * the function poll, a confirms of "receipt" the function receipt, one of "read" both receipt and read, and every
 * lifecycle verb is a function. A description that says otherwise is refused.
 */
model DescribeAnswer {
    /** The program's name, which is the name of its directory. */
    adapter: string;

    /** One service, `transport`, of the contract `Transport`; it names at least one credential kind. */
    services: Common.Service[];

    /**
     * One line of at most 80 characters naming what `setup` waits on, for example "the room's homeserver", shown
     * before the transport is run.
     */
    waitsOn?: string;

    /** Whether `poll` is worth calling at all; absent, it is not polled. */
    poll?: boolean;

    /** How far the transport can confirm a message: "handover", "receipt" or "read". */
    confirms?: string;

    /** The most bytes of a message it carries. */
    `max_bytes`?: int64;

    /** Whether `send` takes `--shown`, the file with the line a person is shown for a message. */
    shown?: boolean;

    /** Whether `poll` takes `--persons` and hands over what people say in the conversation as well. */
    persons?: boolean;

    /** Whether `poll` takes `--wait`, so that the server may hold its answer open until something arrives. */
    waits?: boolean;

    /** Whether `send` takes `--mention`, the account of the task or person the message is for. */
    mention?: boolean;

    /** Whether `enroll` takes `--display`, the nickname a task is shown under. */
    display?: boolean;

    /**
     * Whether the transport keeps the conversations of one project apart, each named by `--conversation`. Absent or
     * false, a start that names a conversation is refused before anything is made.
     */
    conversations?: boolean;

    /**
     * "input" when the transport takes its secrets on its standard input; only then is it ever lent a person's
     * credential. Otherwise it gets them as environment variables.
     */
    secrets?: string;

    /** The credentials it is given and those it borrows. */
    credentials?: Credential[];

    /** The hosts it claims. */
    hosts?: string[];

    /**
     * The facts it proves about a message from something the host cannot see afterwards, such as "owner"; empty for a
     * transport that only carries bytes. A message handed over without a claimed fact is held; evidence of a fact
     * nobody claims is ignored.
     */
    attests?: string[];

    /** The lifecycle verbs it offers; a verb it does not list is never run. */
    lifecycle?: string[];

    /** The options it takes beyond those every transport does: "login", "persons". */
    takes?: string[];

    /** The sockets it serves on, at most 16. */
    sockets?: Socket[];

    keeps?: Keeps;
}

/**
 * What a transport that says `"secrets": "input"` is handed on its standard input, which is closed after it. A
 * member the verb is given nothing for is left out, and with neither nothing is written.
 */
model Input {
    /** What this machine says to the transport, for a lifecycle verb; empty when it says nothing. */
    settings?: Record<unknown>;

    /** Every secret Porelo kept for the verb, the whole map the transport printed, key for key. */
    secrets?: Record<string>;
}

/** What `setup` prints. */
model SetupAnswer {
    /**
     * Whether this machine is in the conversation. False means a person still has to let its account in, and no task
     * starts until it is true; absent means true.
     */
    admitted?: boolean;

    /** The account's secrets, kept for the lifecycle verbs. */
    account?: Record<string>;

    /** The conversation's secrets, which `poll` reads and Porelo's own answers are sent with. */
    secrets?: Record<string>;

    /** What a peer's address stands for, handed to `send` as `--to`. */
    conversation?: string;

    /**
     * Every host the project's messages reach, in the transport's own word: a name or an address, its port optional,
     * or the absolute path of a Unix socket.
     */
    reaches?: string[];

    /** The person's login this account goes by there. */
    login?: string;

    /** This machine's account there, as the server names it. */
    address?: string;

    /** The conversation as a person names it. */
    room?: string;

    /** Why this machine is not admitted, as a person reads it, where the cause lasts. */
    refused?: string;
}

/** What `enroll` prints. */
model EnrollAnswer {
    /** The task's secrets, which its `send`, `read` and `receipt` read. */
    secrets?: Record<string>;

    /** How the task is named in the conversation; `receipt --by` takes it. */
    address?: string;

    /** Whether a stop of the task takes it out of its room, as `retire` does; absent means it does not. */
    leaves?: boolean;
}

/** What `retire` prints: an empty object. */
model RetireAnswer {}

/** Where a person signs in to read the conversation. */
model Where {
    homeserver: string;

    /** Whether that server listens on this machine's loopback; absent means it does not. */
    loopback?: boolean;

    /** The port, 1 to 65535; given when loopback is true, and the answer is refused without it then. */
    port?: int64;
}

/** What `join` prints, answered once and never kept. */
model JoinAnswer {
    where: Where;

    /** The account made for the person, not blank. */
    user: string;

    /** The room, not blank. */
    room: string;

    /** What the person is told on the command line, in the transport's own words. */
    shown?: string;
}

/** What `part` prints: an empty object when nothing remained to be removed. */
model PartAnswer {
    /** The account taken out. */
    removed?: string;
}

/** Something `clear` left where it is. */
model Kept {
    what: string;
    why: string;
}

/** What `clear` prints. */
model ClearAnswer {
    /** What it ended. */
    removed?: string[];

    /** What stays, each with the reason. */
    kept?: Kept[];
}

/** One member of a conversation. No text of it holds a control character. */
model Member {
    /** The member's account, at most 1024 characters, each once. */
    id: string;

    /** The name shown, at most 256 characters. */
    shown: string;

    /** "join" or "invite". */
    state: string;

    /** "task", "person", "helper" or "other". */
    kind: string;

    /** For a task alone, and always then: the name `enroll` was given, at most 64 characters, each once. */
    task?: string;

    /** For a task of a transport that takes "login", and always then: the login it belongs to. */
    login?: string;
}

/** What `members` prints: every member, however many. */
model MembersAnswer {
    /** The room, at most 1024 characters; absent only while there are no members, as before `setup`. */
    room?: string;

    members: Member[];
}

/** What `close` prints. */
model CloseAnswer {
    /** The room that is closed. */
    closed?: string;
}

/** What `settings` prints: every finding at once. */
model SettingsAnswer {
    /** Why the settings are refused, one text for each finding; empty when they are not. */
    refused?: string[];

    /** What a person should know of settings that are taken. */
    warnings?: string[];

    /**
     * The server the settings point at, equal for equal servers: 1 to 128 characters, no control character. Porelo
     * keeps the account `setup` made for each instance apart.
     */
    instance?: string;

    /**
     * The installation feature the conversation needs, `[a-z][a-z0-9-]{0,31}`; absent when it needs none that can be
     * taken out alone.
     */
    feature?: string;

    /**
     * Each credential the transport borrows, by the name its describe gives, to the instance it is borrowed at:
     * `https://<host>/`, or plain `http` on this machine's loopback.
     */
    lent?: Record<string>;

    /** The instance a person's access token is held at. */
    person?: string;
}

/** What `send` prints. */
model SendAnswer {
    /** What `receipt` and `read` name the message by. */
    reference?: string;
}

/** What `receipt` prints. */
model ReceiptAnswer {
    /** "read", "delivered" or "unknown". */
    state?: string;

    /** When it was read, where the transport knows. */
    at?: string;
}

/**
 * What `poll` writes for a person's words, one file each. A message a task sent arrives as it was sent and is not
 * described here.
 */
model PersonsWords {
    /** The account that wrote it. */
    sender: string;

    /** The person's login on this host, only for a sender who is a person's own account on the project's server. */
    account?: string;

    /** The accounts mentioned; empty or absent, every task of the conversation reads it. */
    to?: string[];

    /** The words. */
    body: string;

    /** True when only the room's helper accounts are named: then no task reads it, and Porelo answers it itself. */
    helpers?: boolean;

    /** True when the line is headed for every agent in the room. */
    all?: boolean;

    /** The event's id; the message Porelo makes of it is named after it, so a line read twice stays one message. */
    eventId?: string;

    /** The event it answers. */
    replyTo?: string;

    /** When it was written, an instant in UTC. */
    at?: string;

    /** Whether it was said in a direct chat; Porelo reads none, so anything but false refuses the file. */
    direct?: boolean;

    /** By which way it came: "room", or absent. Any other way refuses the file. */
    via?: string;
}
