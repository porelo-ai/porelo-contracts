import "@typespec/http";
import "@typespec/openapi";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

/**
 * What porelo's setup script says and writes: what a run changed, what is on a machine, what stands before Porelo is taken off, and the
 * record of what was added to the machine. The script is run as root by a person, by the setup of a server and by the
 * window. It is served over no socket, so this contract has no calls: it holds the documents, and doc/setup.md the
 * command line, the exit codes and the rules of the record.
 *
 * Every document is one JSON object on one line. In the answers a kind or a part the reader does not know is shown by its name,
 * never dropped. A line of the record has one exact form, and one in another form is refused.
 */
@service(#{ title: "Setup" })
@info(#{ version: "1.1" })
@extension("x-porelo-contract", #{
    service: "setup",
    contract: "Setup",
    functions: #[
        #{ name: "set-up", mandatory: true, since: 0, calls: #[] },
        #{ name: "inspect", mandatory: true, since: 0, calls: #[] },
        #{ name: "take-off", mandatory: true, since: 0, calls: #[] },
        #{ name: "record", mandatory: true, since: 0, calls: #[] },
    ],
})
namespace Porelo.Setup;

/** The version of a document's form: 1. */
@minValue(1)
@maxValue(1)
scalar FormVersion extends int64;

/** What a run that sets a machine up changed, as --json prints it; with --show, what it would change. */
model SetUpAnswer {
    v: FormVersion;
    /** Whether anything was changed. */
    changed: boolean;
    /** The names of what was changed, each once; empty where nothing was. */
    parts: ChangedPart[];
}

/** A part of the machine a run changed. */
@extension("x-porelo-words", #["packages", "key", "source", "porelo", "filter", "with", "gvisor", "account", "linger", "subids", "between-users", "drop", "firewall", "ssh"])
scalar ChangedPart extends string;

/** What is on a machine, as --inspect prints it. What cannot be read is left out, and never told as absent. */
model InspectAnswer {
    v: FormVersion;
    system: OperatingSystem;
    /** Whether Porelo can be set up on this system. */
    supported: boolean;
    /** Whether systemd is the running init. */
    systemd: boolean;
    /** How many processors it has. */
    processors?: int64;
    /** Its memory in bytes. */
    memory?: int64;
    /** The free disk in bytes where the accounts' homes lie. */
    freeDisk?: int64;
    /** The Porelo installed; absent where none is, or where the package manager could not be asked. */
    porelo?: InstalledPorelo;
    /**
     * The accounts Porelo runs for; empty where it runs for none. Absent where they cannot be read whole, which is never
     * read as none.
     */
    accounts?: SetUpAccount[];
}

/** The operating system, from /etc/os-release. */
model OperatingSystem {
    /** Its ID, such as "debian". */
    id: string;
    /** Its VERSION_ID, such as "13"; absent where the system names none. */
    version?: string;
    /** Its PRETTY_NAME, for a person. */
    name: string;
    /** The processor's architecture as `uname -m` says it, such as "x86_64". */
    processor: string;
}

/** The Porelo installed on the machine. */
model InstalledPorelo {
    /** The version of its package. */
    version: string;
}

/** An account Porelo runs for. */
model SetUpAccount {
    name: string;
    /** Whether its vault is set up; absent where that cannot be read, which is never read as no. */
    vault?: boolean;
}

/**
 * What stands before Porelo is taken off, as --take-off --show prints it and --take-off where it does not go on. The five
 * lists are always there, each empty where it has nothing to say.
 */
model TakeOffAnswer {
    v: FormVersion;
    /** What blocks the taking off; while it holds anything, nothing is changed. */
    blocks: Blocking[];
    /** What is lost for good. */
    lost: Losing[];
    /** What is removed from the machine. */
    goes: Going[];
    /** What stays on the machine, and why. */
    stays: Staying[];
    /** What is undone only when it is asked for, and can be undone now. */
    undo: Undoable[];
}

/** What --undo names. */
@extension("x-porelo-words", #["firewall", "ssh"])
scalar Undoable extends string;

/** One thing that blocks the taking off. Which members it has, its kind says. */
model Blocking {
    /**
     * - task: a task runs; `account`, `name`.
     * - commits: commits wait for a release; `account`, `project`, `task`, `count`.
     * - unpushed: commits in a checkout were never pushed; `account`, `project`, `count`.
     * - used: another account still uses Porelo, and --only-account was not given; `account`.
     * - membership: a person is still a member on an organization's server, other than as its host administrator alone;
     *   `account`.
     * - project: a project's work is not at its central forge; `name`.
     * - feature: somebody still holds a feature of the server; `name`.
     * - login: an account that stays, named in `name`, cannot log in with a key, so nobody could reach the server
     *   afterwards.
     * - session: the taking off was started from a login of an account that goes, and would end itself; `account`.
     * - unanswered: a part could not say what it holds; `part`.
     */
    @extension("x-porelo-words", #["task", "commits", "unpushed", "used", "membership", "project", "feature", "login", "session", "unanswered"])
    kind: string;
    account?: string;
    project?: string;
    task?: string;
    /** The name of the task, the project, the feature or the account that cannot log in. */
    name?: string;
    /** How many commits; absent where that is not known, or where what waits is no commit. */
    count?: int64;
    /** Who did not answer: `porelo-host`, or `account:` and the account's name. */
    part?: string;
}

/** One thing that is lost for good. Which members it has, its kind says. */
model Losing {
    /**
     * - vault, settings, projects, tasks: Porelo's data in an account, tasks being what they said and printed; `account`.
     * - account: an account Porelo made, with everything in it; `name`.
     * - forge, homeserver, vms, telemetry: the data of a server's feature; no member.
     */
    @extension("x-porelo-words", #["vault", "settings", "projects", "tasks", "account", "forge", "homeserver", "vms", "telemetry"])
    kind: string;
    account?: string;
    name?: string;
}

/** One thing that is removed. Which members it has, its kind says. */
model Going {
    /**
     * - package: `name`.
     * - source: the package source with its key, once; no member.
     * - linger: `account`.
     * - subids: the subordinate ids of an account, once for both files; `account`.
     * - group: `name`.
     * - member: an account's place in a group; `group`, `account`.
     * - feature: `name`, one of setup, telemetry, matrix, forge, kvm, vm-pool, filter and gvisor, or a later one.
     */
    @extension("x-porelo-words", #["package", "source", "linger", "subids", "group", "member", "feature"])
    kind: string;
    name?: string;
    group?: string;
    account?: string;
}

/** One thing that stays. Which members it has, its kind says. */
model Staying {
    /**
     * - account: the account of a service, such as porelo-forge; `name`.
     * - every other kind: as Going has it.
     */
    @extension("x-porelo-words", #["package", "source", "linger", "subids", "group", "member", "feature", "account"])
    kind: string;
    name?: string;
    group?: string;
    account?: string;
    /**
     * before: it was there before Porelo. unrecorded: it was set up before there was a record, so nobody can say whose it
     * is. used: something that stays still uses it.
     */
    @extension("x-porelo-words", #["before", "unrecorded", "used"])
    why: string;
}

/** Who wrote a line of the record, and undoes what it names. */
enum Writer {
    /** The setup script. */
    script: "porelo-setup",
    /** The setup of a server. */
    host: "porelo-host",
}

/** A text of the record: a fixed set of characters, so that a line is read and written without a JSON parser. */
@pattern("^[A-Za-z0-9._+:@~/-]+$")
scalar PlainText extends string;

/** The uid of an account that was made. */
@minValue(1)
@maxValue(4294967294)
scalar UserId extends int64;

/** The first of a range of subordinate ids, or how many it has. */
@minValue(1)
@maxValue(4294967295)
scalar SubordinateIds extends int64;

/** A line of the record: a package that was not installed before, a dependency included. */
model AddedPackage {
    v: FormVersion;
    by: Writer;
    kind: "package";
    name: PlainText;
}

/** A line of the record: one file of the package source, its list or its key. */
model AddedSource {
    v: FormVersion;
    by: Writer;
    kind: "source";
    /** The file's absolute path. */
    path: PlainText;
}

/** A line of the record: an account that was made. */
model AddedAccount {
    v: FormVersion;
    by: Writer;
    kind: "account";
    name: PlainText;
    /** The uid the script chose for it. An account of this name with another uid is not the one it made. */
    uid: UserId;
}

/** A line of the record: linger, which was switched on for an account. */
model AddedLinger {
    v: FormVersion;
    by: Writer;
    kind: "linger";
    account: PlainText;
}

/** A line of the record: one range of subordinate ids in one of the two files. */
model AddedSubids {
    v: FormVersion;
    by: Writer;
    kind: "subids";
    account: PlainText;
    /** uid for /etc/subuid, gid for /etc/subgid. */
    ids: IdFile;
    from: SubordinateIds;
    count: SubordinateIds;
}

/** Which file a range of subordinate ids stands in. */
enum IdFile {
    uid,
    gid,
}

/** A line of the record: the firewall that was closed. */
model AddedFirewall {
    v: FormVersion;
    by: Writer;
    kind: "firewall";
    /** The absolute path of the writer's own rule file. */
    path: PlainText;
    /** The writer's own unit that loads it. */
    unit: PlainText;
}

/** A line of the record: the machine's SSH settings, which hold for every account. */
model AddedSsh {
    v: FormVersion;
    by: Writer;
    kind: "ssh";
    /** The absolute path of the writer's own drop-in. */
    path: PlainText;
    /** What `sshd -T` said before for passwordauthentication; for a person to read. */
    passwords: PlainText;
    /** What `sshd -T` said before for permitrootlogin, such as prohibit-password or without-password; for a person to read. */
    root: PlainText;
}

/** A line of the record: a group that was made. */
model AddedGroup {
    v: FormVersion;
    by: Writer;
    kind: "group";
    name: PlainText;
}

/** A line of the record: an account that was put into a group. */
model AddedMember {
    v: FormVersion;
    by: Writer;
    kind: "member";
    group: PlainText;
    account: PlainText;
}
