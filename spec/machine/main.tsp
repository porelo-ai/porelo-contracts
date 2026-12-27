import "@typespec/http";
import "@typespec/openapi";
import "../common/main.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;
using Porelo.Common;

/** This machine: its checks, its limits, its installation and its folders. */
@service(#{ title: "Machine" })
@info(#{ version: "1.3" })
@extension("x-porelo-contract", #{
    service: "machine",
    contract: "Machine",
    functions: #[
        #{ name: "Machine", mandatory: true, since: 0 },
    ],
})
namespace Porelo.Machine;

/** What every call of this contract may answer instead. */
alias Errors = CommonErrors | InstallationUnread | FolderRefused;

/** The request of Doctor. */
model DoctorRequest {}

/** The answer of Doctor. */
model DoctorAnswer {
    probes: Probe[];
    /**
     * False when anything is MISSING. Not a summary a client should re-derive: this is the same rule
     * the CLI exits non-zero on, so the two cannot come to different conclusions about one machine.
     *
     * DEGRADED and UNKNOWN leave this true. The machine runs tasks, and the probes say how well.
     */
    ready: boolean;
}

/**
 * Whether this machine can actually run a task.
 *
 * Every dependency below fails far from its cause - without nft a container comes up with no
 * ruleset, without nsenter a clearance decision cannot reach a running task - so today a person
 * learns about them by starting work and watching it behave strangely. This is the question they
 * cannot otherwise ask: is this machine able to do the thing I am about to ask of it.
 *
 * It runs external programs to find out, so it takes a moment and is not something to poll. It is
 * still a read: nothing here changes anything.
 */
@post
@route("/Machine/Doctor")
@extension("x-porelo-function", "Machine")
@extension("x-mcp", "false the machine's own paths, packages and probes are the person's to read")
op Doctor(@body request: DoctorRequest): DoctorAnswer | Errors;

/** One thing outside Porelo that a task depends on. */
model Probe {
    /** What is being reported, as an operator would name it. */
    name: string;
    /**
     * OK, DEGRADED, MISSING or UNKNOWN. UNKNOWN is its own state rather than the good case: a probe
     * that guesses well is indistinguishable from one that works.
     */
    state: string;
    /** What was found, in one line. */
    detail: string;
    /**
     * The single next action. "" only when the state is OK - a probe that fails and names nothing to
     * do about it cannot be constructed on this side, so an interface may render this without
     * checking whether it is there.
     */
    action: string;
}

/** The request of Node. */
model NodeRequest {}

/** The answer of Node. */
model NodeAnswer {
    /**
     * Stable across restarts, and unique to this node. Random, and derived from nothing: it says
     * only whether two connections lead to the same place.
     *
     * A node is an OS user with a daemon, not a machine, so two accounts on one host answer
     * differently here - which is the case a hostname gets wrong.
     */
    id: string;
    /**
     * The port, 1024 to 65535, the person's Matrix client signs in at (http://localhost:<port>), read at each
     * call from what the local installation set for this account's person. Absent when it set none, or set it
     * for another person.
     */
    matrixPort?: int64;
    /** Why a port that was set is not answered, naming its file. Absent otherwise; never beside matrixPort. */
    matrixPortRefused?: string;
}

/** Which node answers here. */
@post
@route("/Machine/Node")
@extension("x-porelo-function", "Machine")
@extension("x-mcp", "false the machine's identity, made on its first ask, is the person's")
op Node(@body request: NodeRequest): NodeAnswer | Errors;

/** The request of Process. */
model ProcessRequest {}

/** The answer of Process. */
model ProcessAnswer {
    /** Its process id; under systemd, the unit's MainPID. */
    pid: int64;
    /** Where /proc/self/exe points. Ends in " (deleted)" once the file it started from was replaced. */
    executable: string;
}

/**
 * The daemon's own process, as the kernel shows it to that process.
 *
 * The daemon holds the vault's reads and is therefore not dumpable: its entries under /proc/<pid>
 * belong to root, and its own user can no longer read where it runs from. This is how a client
 * learns which binary answers on the socket, for instance after an update.
 */
@post
@route("/Machine/Process")
@extension("x-porelo-function", "Machine")
@extension("x-mcp", "false the machine's own paths, packages and probes are the person's to read")
op Process(@body request: ProcessRequest): ProcessAnswer | Errors;

/** The request of Tighten. */
model TightenRequest {
    dryRun: boolean;
}

/** The answer of Tighten. */
model TightenAnswer {
    /** How many paths were found loose. */
    found: int64;
    /** Each path tightened, or to be in a dry run, parents first. */
    changes: TightenedPath[];
    /** Each path found loose and not changed, or that would not be. Never left out in silence. */
    left: LeftLoose[];
}

/**
 * What porelo tighten changes, or would: everything Porelo left under the data and state
 * directories and ~/porelo/reviews that anyone but this account can read, write or enter. What a
 * task reads through a mount, and what a build copies into an image, is open on purpose and never
 * listed. A person decides this; nothing calls it for them.
 *
 * A dry run changes nothing and lists the same changes the run makes, except one the file system
 * refuses only when asked, which the run then lists in left. Refused with Failed when a directory
 * cannot be looked through.
 */
@post
@route("/Machine/Tighten")
@extension("x-porelo-function", "Machine")
@extension("x-mcp", "false a person decides this; nothing calls it for them")
op Tighten(@body request: TightenRequest): TightenAnswer | Errors;

/** One path and its mode before and after, as rw-r--r--. */
model TightenedPath {
    path: string;
    from: string;
    to: string;
}

/** One path tighten did not change. */
model LeftLoose {
    path: string;
    /**
     * LINK      it is a link by now, and changing it would follow the link
     * REFUSED   another uid owns it, or the file system refused
     * GONE      it went away after it was found, which leaves nothing to read
     */
    reason: string;
}

/** The request of Limits. */
model LimitsRequest {}

/** The answer of Limits. */
model LimitsAnswer {
    /**
     * The limits line, all four in the order services, machines, polling, retries, each with at least
     * one digit after its dot: services=1.0,machines=1.0,polling=1.0,retries=1.0
     */
    line: string;
    services: float64;
    machines: float64;
    polling: float64;
    retries: float64;
}

/**
 * The four factors this machine's time limits follow, from limits: in the account's config.yml, as
 * porelod read it at its start. A client passes line on unchanged as --limits to a Porelo program it
 * starts, and applies the factors to its own limits; what it starts before it can ask uses the factors
 * it last read from this machine, or all four at 1.0. Read once per connection.
 */
@post
@route("/Machine/Limits")
@extension("x-porelo-function", "Machine")
@extension("x-mcp", true)
op Limits(@body request: LimitsRequest): LimitsAnswer | Errors;

/** The request of AccountSettings. */
model AccountSettingsRequest {}

/** The answer of AccountSettings. */
model AccountSettingsAnswer {
    /** How long the person's certification of a task holds (task.certificate_days, 7). */
    certificateDays: int64;
    /** How long a card holds from the day it is made (identity.card_days, 30). */
    cardDays: int64;
    /** How many days before its end a card is said to be due (identity.renew_notice_days, 7). */
    renewNoticeDays: int64;
    /** How long a sent message is asked about (messages.asked_about_days, 7). */
    askedAboutDays: int64;
    /** How long a task's run records are kept (records.kept_days, 30). */
    keptDays: int64;
    /** Where a new checkout is made when its start names no folder (checkouts.dir), an absolute path. */
    checkouts: string;
}

/**
 * The person's own decisions about how long something holds, from the account's config.yml as porelod
 * read it at its start: whole days, each 1 to 3650, never multiplied by a time factor.
 */
@post
@route("/Machine/AccountSettings")
@extension("x-porelo-function", "Machine")
@extension("x-mcp", true)
op AccountSettings(@body request: AccountSettingsRequest): AccountSettingsAnswer | Errors;

/** The request of McpMethods. */
model McpMethodsRequest {}

/** The answer of McpMethods. */
model McpMethodsAnswer {
    `never`: string[];
}

/**
 * The methods an MCP client is never offered as tools, whatever their marker says: Porelo's own
 * hand-kept list, named one by one and never guessed from a name. Each name is a method's name
 * without the contract, as a tool is named.
 *
 * Which methods a client may offer comes from each method's marker in this description, its x-mcp:
 * true, or false and a reason. A client offers only methods marked true and
 * refuses every one never names as well, so a fault on one side alone opens nothing; no method never
 * names is marked true.
 */
@post
@route("/Machine/McpMethods")
@extension("x-porelo-function", "Machine")
@extension("x-mcp", true)
op McpMethods(@body request: McpMethodsRequest): McpMethodsAnswer | Errors;

/** The request of Installation. */
model InstallationRequest {}

/** The answer of Installation. */
model InstallationAnswer {
    /** minimal (no host.yml), local or host. */
    kind: string;
    /**
     * Each feature this Porelo knows once, in a fixed order: matrix, forge, kvm, vm-pool, filter and gvisor. A later
     * Porelo may know more, and one from before knows fewer: pass over a name you do not know.
     */
    features: InstalledFeature[];
}

/**
 * What this machine carries of Porelo: the installation's kind and each feature's state, with every
 * holder of an installed feature. Where the installation's entry is installed (porelo-host-collection),
 * it alone says how the features stand, asked with the account's own rights; without it they are read
 * from the installation's records under /etc/porelo-host, for the filter from the package database and for
 * gVisor from its own files. A read: it changes nothing. Refused with
 * InstallationUnread when host.yml is there and cannot be read, is not root's alone, or names no kind
 * the installation writes: never answered as minimal.
 */
@post
@route("/Machine/Installation")
@extension("x-porelo-function", "Machine")
@extension("x-mcp", "false the machine's own paths, packages and probes are the person's to read")
op Installation(@body request: InstallationRequest): InstallationAnswer | Errors;

/** One feature of the installation. */
model InstalledFeature {
    name: string;
    /**
     * installed   all of it is there (before says whether Porelo set it up)
     * absent      not there: never installed, or its removal ended
     * installing  a run that holds the installation lock is installing it
     * removing    a run that holds the installation lock is taking it out
     * partial     part of it is there: a run stopped halfway (stopped says where), or, without stopped,
     *             Porelo set nothing up there yet, the filter's package is not wholly installed, or gVisor's
     *             release is older than this Porelo accepts
     * unread      it cannot be known: the entry failed, a record, the holders or the package database could
     *             not be read, or gVisor's files could not or are not root's alone (reason says why); never
     *             taken for absent
     */
    state: string;
    /** For partial after a run that stopped halfway: installing or removing, what the stopped run was doing. */
    stopped?: string;
    /** For unread: why, naming what could not be read. */
    reason?: string;
    /**
     * Whether every part of it stood on this machine before Porelo, which then takes nothing of it out.
     * Always false where no entry is installed.
     */
    before: boolean;
    /** For partial: the parts that are not there, in words to show; empty for every other state. */
    missing: string[];
    /**
     * Every process that holds the feature's lock, as porelo feature holders --json gives them; empty
     * unless installed.
     */
    holders: FeatureHolder[];
}

/**
 * One holder of a feature's lock. A holder that wrote no record has holder, since and why null and
 * comm set; one that has ended has user, start and comm null too.
 */
model FeatureHolder {
    holder: string | null;
    user: string | null;
    pid: int64;
    start: int64 | null;
    since: string | null;
    why: string | null;
    comm?: string | null;
}

/** The installation's kind cannot be read; nothing is answered. */
@error
@extension("x-porelo-kind", "failed")
model InstallationUnread {
    @statusCode _: 500;
    error: "InstallationUnread";
    parameters: {
        reason: string;
    };
}

/** The request of Folder. */
model FolderRequest {
    path?: string;
    /** Whether folders whose name begins with a dot are listed too. Absent: they are not. */
    hidden?: boolean;
    from?: int64;
}

/** The answer of Folder. */
model FolderAnswer {
    /** The folder as it was named, without . and .. in it; a link in it stays. */
    path: string;
    /** The folder above it, absent for the root. */
    parent?: string;
    /** The account's home. */
    home: string;
    /** Whether the folder is itself a checkout. */
    checkout: boolean;
    entries: FolderEntry[];
    next?: int64;
}

/**
 * The folders in one folder of this machine, one level, with the account's own rights. Reads names alone, never what
 * a file holds, and starts no program. Links to folders are among them.
 *
 * Without path it is the account's home. Sorted by name, case ignored, at most 1000 entries in one answer; next is
 * the from of the entries after them, absent when there are none. Each call reads the folder anew. It takes as long
 * as the file system does: a client sets its own limit. A path that is not absolute answers InvalidParameter.
 */
@post
@route("/Machine/Folder")
@extension("x-porelo-function", "Machine")
@extension("x-mcp", "false the folders of the person's account are the person's to look through")
op Folder(@body request: FolderRequest): FolderAnswer | Errors;

/** One folder in a folder. */
model FolderEntry {
    name: string;
    path: string;
    /** Whether it holds a .git, a worktree's file too. False when the account cannot open it. */
    checkout: boolean;
    /** Whether it is a link to a folder. */
    link: boolean;
    /** Whether the account can open it and list what is in it. */
    readable: boolean;
}

/** The request of Checkout. */
model CheckoutRequest {
    path: string;
}

/** The answer of Checkout. */
model CheckoutAnswer {
    path: string;
    branch: string;
    origin: string;
    /**
     * Where an online task from this checkout would send its work: the central address the checkout's own files configure,
     * else its origin, without a credential; "" when there is neither.
     */
    central: string;
}

/**
 * A checkout on this machine: the branch it is on, "" when it is on none, and the address of its remote origin without
 * a credential, "" when it has none. Reads the disk alone and asks no remote address. A path that is not absolute answers InvalidParameter.
 */
@post
@route("/Machine/Checkout")
@extension("x-porelo-function", "Machine")
@extension("x-mcp", "false a checkout on the person's disk is the person's to read")
op Checkout(@body request: CheckoutRequest): CheckoutAnswer | Errors;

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
