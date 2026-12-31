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
 * The agent service. The contract Adapter's Describe names the adapter and the functions it serves.
 * definition and build-command are mandatory; every other function is optional.
 * An implementation that failed while answering a call answers Failed.
 */
@service(#{ title: "Agent" })
@info(#{ version: "8.2" })
@extension("x-porelo-contract", #{
    service: "agent",
    contract: "Agent",
    functions: #[
        #{ name: "definition", mandatory: true, since: 0, calls: #["Definition"] },
        #{ name: "build-command", mandatory: true, since: 0, calls: #["BuildCommand"] },
        #{ name: "extract-credential", mandatory: false, since: 0, calls: #["ExtractCredential"] },
        #{ name: "find", mandatory: false, since: 0, calls: #["Find"] },
        #{ name: "container-setup", mandatory: false, since: 0, calls: #["ContainerSetup"] },
        #{ name: "format-log", mandatory: false, since: 0, calls: #["Format", "FormatLog"] },
        #{ name: "ended", mandatory: false, since: 0, calls: #["Ended"] },
        #{ name: "tool-events", mandatory: false, since: 0, calls: #["ToolEvents"] },
        #{ name: "image-layer", mandatory: false, since: 0, calls: #["ImageLayer"] },
        #{ name: "headless", mandatory: false, since: 0, calls: #["Headless"] },
        #{ name: "read-usage", mandatory: false, since: 0, calls: #["ReadUsage"] },
    ],
})
namespace Porelo.Agent;

/** What every call of this contract may answer instead. */
alias Errors = Common.InvalidParameter | Common.MethodNotFound | Common.StreamRequired | Common.Failed | NotSupported;

/** The request of Definition. */
model DefinitionRequest {}

/** The answer of Definition. */
model DefinitionAnswer {
    definition: Definition;
}

/** The definition's data, including resume support and session id locations. */
@post
@route("/Agent/Definition")
@operationId("Definition")
@extension("x-porelo-function", "definition")
op definition(@body request: DefinitionRequest): DefinitionAnswer | Errors;

/** The request of ExtractCredential. */
model ExtractCredentialRequest {
    configDirectory: string;
    provider?: string;
}

/** The answer of ExtractCredential. */
model ExtractCredentialAnswer {
    found: boolean;
    type?: string;
    secret?: string;
    attributes?: Record<string>;
    provider?: string;
}

/** extract-credential reads a sign-in from the supplied directory; no credential is found when found is false. */
@post
@route("/Agent/ExtractCredential")
@extension("x-porelo-function", "extract-credential")
op ExtractCredential(@body request: ExtractCredentialRequest): ExtractCredentialAnswer | Errors;

/** The request of Find. */
model FindRequest {
    configDirectory: string;
}

/** The answer of Find. */
model FindAnswer {
    @extension("x-porelo-unreadable", "leave-out")
    findings?: Finding[];
}

/** find reports what the agent recognizes on this machine, never a credential's value. */
@post
@route("/Agent/Find")
@extension("x-porelo-function", "find")
op Find(@body request: FindRequest): FindAnswer | Errors;

/** A file to place in the container. path is where; ownerOnly says whether only the task's user may read it. */
model ContainerFile {
    path: string;
    content: string;
    ownerOnly: boolean;
}

/**
 * An outside MCP server the task may reach through Porelo's gateway. Every server may have the same address: the token
 * alone tells the gateway which one is meant.
 */
model McpServer {
    /** The name the project file gives it, and the agent shows it by. */
    name: string;
    /** The gateway's address, an http or https URL. */
    address: string;
    /** The task's own token for this server, never the server's key. The agent sends it as Authorization: Bearer <token>. */
    token: string;
}

/** The request of ContainerSetup. */
model ContainerSetupRequest {
    token: string;
    credentialType: string;
    workspace: string;
    endpoint?: string;
    provider?: string;
    subagents?: int64;
    /** The outside MCP servers the agent's settings name; absent when there is none. A file that holds a token is ownerOnly. */
    mcpServers?: McpServer[];
}

/** The answer of ContainerSetup. */
model ContainerSetupAnswer {
    files: ContainerFile[];
}

/** container-setup returns files to place before the agent runs; it writes nothing itself. */
@post
@route("/Agent/ContainerSetup")
@extension("x-porelo-function", "container-setup")
op ContainerSetup(@body request: ContainerSetupRequest): ContainerSetupAnswer | Errors;

/** The request of BuildCommand. */
model BuildCommandRequest {
    prompt: string;
    `model`?: string;
    maxTurns?: int64;
    resumeSession?: string;
    verbose?: boolean;
    machineReadable?: boolean;
    subagents?: int64;
}

/** The answer of BuildCommand. */
model BuildCommandAnswer {
    command: string[];
}

/** build-command assembles a sandboxed command for the requested run. */
@post
@route("/Agent/BuildCommand")
@extension("x-porelo-function", "build-command")
op BuildCommand(@body request: BuildCommandRequest): BuildCommandAnswer | Errors;

/** The request of Format. */
model FormatRequest {
    lines: string[];
}

/** The answer of Format. */
model FormatAnswer {
    lines: (string | null)[];
}

/** format-log covers both batch formatting and streaming a file. A null batch line is hidden. */
@post
@route("/Agent/Format")
@extension("x-porelo-function", "format-log")
op Format(@body request: FormatRequest): FormatAnswer | Errors;

/** The request of FormatLog. */
model FormatLogRequest {
    source: string;
}

/** The answer of FormatLog. */
model FormatLogAnswer {
    line?: string;
}

/** The events of FormatLog. */
@events
union FormatLogEvents {
    more: FormatLogAnswer,
    last: FormatLogAnswer,
}

/** Answers as a stream alone. Each event holds one shown line; an empty file answers no line. */
@post
@route("/Agent/FormatLog")
@extension("x-porelo-function", "format-log")
@extension("x-porelo-stream", "only")
op FormatLog(@body request: FormatLogRequest): FormatLogAnswer | SSEStream<FormatLogEvents> | Errors;

/** The request of Ended. */
model EndedRequest {
    line: string;
}

/** The answer of Ended. */
model EndedAnswer {
    @extension("x-porelo-unreadable", "leave-out")
    ended?: AgentEnd;
}

/** ended reads one line; an absent ended member means this line is not the end of a run. */
@post
@route("/Agent/Ended")
@extension("x-porelo-function", "ended")
op Ended(@body request: EndedRequest): EndedAnswer | Errors;

/** The request of ToolEvents. */
model ToolEventsRequest {
    lines: string[];
}

/** The answer of ToolEvents. */
model ToolEventsAnswer {
    @extension("x-porelo-unreadable", "leave-out")
    events?: ToolEvent[];
}

/** tool-events returns each event with the index of its line in the supplied batch. */
@post
@route("/Agent/ToolEvents")
@extension("x-porelo-function", "tool-events")
op ToolEvents(@body request: ToolEventsRequest): ToolEventsAnswer | Errors;

/** The request of ImageLayer. */
model ImageLayerRequest {}

/** The answer of ImageLayer. */
model ImageLayerAnswer {
    asRoot: string[];
    asAgent: string[];
}

/** image-layer returns the container-build fragments the agent contributes. */
@post
@route("/Agent/ImageLayer")
@extension("x-porelo-function", "image-layer")
op ImageLayer(@body request: ImageLayerRequest): ImageLayerAnswer | Errors;

/** The request of Headless. */
model HeadlessRequest {}

/** The answer of Headless. */
model HeadlessAnswer {
    promptFlag: string;
    modelFlag?: string;
    maxTurnsFlag?: string;
    verboseFlag?: string;
    outputFormatFlags: string[];
}

/** headless returns the command-line flags for a non-interactive run. */
@post
@route("/Agent/Headless")
@extension("x-porelo-function", "headless")
op Headless(@body request: HeadlessRequest): HeadlessAnswer | Errors;

/**
 * One answer's usage as the agent's provider reported it, read by the adapter from what porelo's proxy saw.
 * format: an opaque label of the answer's format, a name, which porelo writes as is. modelAsked: the model the
 * request named; modelAnswered: the one the answer named. The counts are left out when the answer does not carry
 * them or the reader cannot trust them. reported: the kinds of count this answer's format carries, each one of
 * "input", "cacheRead", "cacheWrite", "output", "reasoning". tools: each tool name called, with its call count.
 * reportedCost: a cost the answer reports, by its name, as decimal text. finishReason: the answer's own.
 * complete: the format's own end mark was seen. error: the answer holds an error event or object.
 * limitReached: true when the answer says the agent's usage limit for this credential is reached, told by the
 * answer's status, its declared headers and its error object, never by generated text; absent when it says nothing
 * of a limit, never false (Porelo clears a limit on a positive answer). limitResets: when the limit resets, ISO-8601
 * in UTC ending in Z, only with limitReached; absent when the provider names no time, as for a spent paid balance.
 */
model Usage {
    format: string;
    modelAsked?: string;
    modelAnswered?: string;
    input?: int64;
    cacheRead?: int64;
    cacheWrite?: int64;
    output?: int64;
    reasoning?: int64;
    reported: string[];
    tools: Record<int64>;
    reportedCost: Record<string>;
    finishReason?: string;
    complete: boolean;
    error: boolean;
    limitReached?: boolean;
    limitResets?: string;
}

/** The request of ReadUsage. */
model ReadUsageRequest {
    target: string;
    request: string;
    stream: boolean;
    events: string[];
    status: int64;
    headers: Record<string>;
}

/** The answer of ReadUsage. */
model ReadUsageAnswer {
    usage?: Usage;
}

/**
 * read-usage reads one answer's usage. target: the request's path and query. request: the request body as sent
 * upstream, after any rewrite, its content coding undone, as UTF-8 text. stream: whether the answer was an event
 * stream. events: the stream's event blocks in order, each with its event: and data: lines as received and
 * without its closing blank line, or one element holding the whole body of an answer not streamed. usage is
 * absent when the answer is none the adapter reads. status: the answer's HTTP status as the provider sent it (a 429
 * stays 429 where Porelo withheld the body). headers: the answer's response headers the definition's usage section
 * names, by lower case name; a declared header the answer did not carry is absent, and no other header is passed.
 */
@post
@route("/Agent/ReadUsage")
@extension("x-porelo-function", "read-usage")
op ReadUsage(@body request: ReadUsageRequest): ReadUsageAnswer | Errors;

/** A function omitted from the describe is refused before calling the implementation. */
@error
@extension("x-porelo-kind", "not-supported")
model NotSupported {
    @statusCode _: 501;
    error: "NotSupported";
    parameters: {
        function: string;
    };
}

/** Everything about an agent that is data rather than behavior. A member that is absent declares nothing. */
model Definition {
    /** Short name, and the key an operator types. */
    name: string;
    /** Human-readable label. */
    label: string;
    /** Executable the agent is invoked as inside the container. */
    binary: string;
    /** Author its commits are attributed to. */
    gitIdentity: GitIdentity;
    /** How its command line is assembled for a non-interactive run. */
    headless: HeadlessFlags;
    /** Whether a previous session can be continued; absent, it cannot. */
    supportsResume?: boolean;
    /** Flag that continues a session. */
    resumeFlag?: string;
    /**
     * How its attended session takes an opening text: "" as its last argument, any other value a flag the text follows.
     * Absent, only an agent whose headless prompt is positional takes one, positionally.
     */
    openingFlag?: string;
    /** Credential type to environment variable, with "_default" as the fallback key. */
    tokenEnvironment?: Record<string>;
    /** Directories shipped in the agent's own package, copied into the image. */
    packaged?: PackagedTree[];
    /**
     * Which providers the agent can drive and how it must be pointed at one; absent when it cannot be redirected and
     * must
     * be given its credential directly.
     */
    provider?: Provider;
    /** Domains the agent needs to resolve and reach. */
    allowedDomains?: string[];
    /**
     * Domains the agent is known to ask for and is deliberately not given: telemetry and crash reporting. Each is
     * refused
     * even under an allowed parent.
     */
    refusedDomains?: string[];
    /** Where the agent keeps its credentials. */
    configDirectory?: string;
    /** What runs the agent's own login. */
    loginArguments?: string[];
    /** Where that login is described, so a person can read what it does before it does it. */
    loginDocumentation?: string;
    /** How its sign-in reaches the person authorizing it. */
    loginFlow?: LoginFlow;
    /** What its adapter can enforce of the subagents a task allows it; absent means "off". */
    subagents?: SubagentLimit;
    /** Arguments that turn off the agent's own permission prompts. */
    sandboxedArguments?: string[];
    /**
     * How the agent takes standing instructions from a file, with "{file}" where the file goes; empty when it declares
     * no
     * way.
     */
    instructionArguments?: string[];
    /**
     * The command that prints the trailer lines its commits carry. It is run as given, with the commit message file's
     * path
     * appended; the first element is an absolute path inside the task container, and no argument holds a control
     * character.
     */
    commitTrailerArguments?: string[];
    /**
     * Its model menu, by provider, used when the provider gives no list for the stored credential. Never empty, and no
     * list
     * in it is; a provider's name is a lower-case letter or digit and at most 30 more of them or hyphens.
     */
    models?: Record<Model[]>;
    /** How it takes a reasoning effort, and which values. */
    effort?: Effort;
    /** What its screen shows at rest at its prompt; absent, it is never woken by typing. */
    atRest?: AtRest;
    /**
     * The command that hands the agent a line of Porelo's directly, so that nothing is typed into its console: program
     * and arguments, exactly one element being "{line}", where the line goes. The first is an absolute path inside the
     * task container, and no element holds a control character. It is run in the task's container as the agent's user.
     * Exit code 0 says that the line was handed over, not that the agent read it; any other says that it was not, and
     * then the line is tried again later and never typed instead. A line may be handed over twice, when a try ended
     * without an answer. Absent when the agent has no such way, and then the line is typed into its console where atRest
     * allows it.
     */
    wakeCommand?: string[];
    /** The OAuth apps it signs in to providers with; empty when it signs in to none. */
    grants?: Grant[];
    /**
     * Text on the screen that means the agent is at work and asks nothing: one line, as the agent prints it. Absent
     * when it
     * has no stable text for that.
     */
    readyMarker?: string;
    /** How many seconds reaching it may take; absent for the checker's default. Read only beside readyMarker. */
    readyWithinSeconds?: int64;
    /**
     * What waiting for a person looks like in its own output; absent when it does not say, and then nobody claims it
     * does
     * not wait.
     */
    waiting?: Waiting;
    /**
     * Where it names the session it runs; absent when it does not, and then a task that comes back starts a fresh
     * session.
     */
    sessionIds?: SessionIds;
    /** Version of the agent's program this definition installs; absent when it installs nothing. */
    version?: string;
    /** Files the image build fetches, each pinned and verified. */
    artifacts?: InstallArtifact[];
    /** Container build fragments run as root. */
    installAsRoot?: string[];
    /** Container build fragments run as the agent user. */
    installAsAgent?: string[];
    /**
     * Which requests are observed for usage and the rewrites that ask a stream for it; absent, no request is observed
     * and
     * every usage is unknown.
     */
    usage?: UsageDeclaration;
}

/** The author an agent's commits are attributed to. Neither is blank. */
model GitIdentity {
    name: string;
    email: string;
}

/** How an agent's command line is assembled for a non-interactive run, each member the agent's own spelling. */
model HeadlessFlags {
    /** Flag introducing the prompt, for example "-p"; "" or absent when the agent takes the prompt positionally. */
    promptFlag?: string;
    /** Flag selecting a model. */
    modelFlag?: string;
    /** Flag limiting turns. */
    maxTurnsFlag?: string;
    /** Flag enabling verbose output. */
    verboseFlag?: string;
    /** Flags selecting a machine-readable output format. */
    outputFormatFlags?: string[];
}

/** A directory an agent ships inside its own package, copied into the image rather than downloaded. */
model PackagedTree {
    /**
     * Path on the host, installed there by the agent's own package: absolute, or relative to the directory the agent's
     * binary is in, never with "..". A directory, or a .tar.gz of one.
     */
    source: string;
    /** Absolute path inside the image, of letters, digits, ".", "_", "-", "+" and "/". */
    target: string;
}

/** What an agent says about the providers it can drive. */
model Provider {
    /**
     * Wire format the agent speaks, or "native" when it speaks whatever the provider's own is. Absent, the agent is
     * read as
     * one that cannot be redirected.
     */
    dialect?: string;
    /** Provider used when the operator names none; absent when one must be chosen. */
    default?: string;
    /** What the agent is able to address the proxy as; absent means "socket". */
    endpoint?: ProviderEndpoint;
    /** Variable naming the unix socket. */
    socketEnvironment?: string;
    /** Variable naming the endpoint URL. */
    baseUrlEnvironment?: string;
    /**
     * Whether the agent adds the dialect's path to its base URL itself, so that the variable is given the address
     * alone.
     * True needs baseUrlEnvironment.
     */
    addsPath?: boolean;
    /** Other wire formats the agent speaks, in preference order after dialect, by name. */
    dialects?: Record<Dialect>;
    /**
     * The providers a "native" agent recognizes by name; only such an agent lists any. Empty or absent when it does not
     * say, and is paired with every provider.
     */
    knows?: string[];
}

/**
 * What an agent can be pointed at: a unix socket path in an environment variable, or an http address.
 *
 * One of `socket`, `url`.
 */
enum ProviderEndpoint {
    socket,
    url,
}

/** How the agent addresses one further wire format it speaks. */
model Dialect {
    /** Variable naming the endpoint URL, not blank and named for no other dialect. */
    baseUrlEnvironment: string;
    /** Whether the agent adds the dialect's path to its base URL itself. */
    addsPath?: boolean;
}

/**
 * How an agent's sign-in reaches the person authorizing it.
 *
 * - `paste-code`: The person pastes the returned authorization code into the sign-in.
 * - `device-code`: The person authorizes a device code in a browser.
 * - `loopback`: The browser redirects to a listener on the same machine.
 */
enum LoginFlow {
    `paste-code`,
    `device-code`,
    loopback,
}

/**
 * What an agent's adapter can enforce of the subagents a task allows its agent.
 *
 * - `off`: The adapter can switch its agent's subagents off and bound nothing else: only 0 is held.
 * - `count`: The adapter bounds how many subagents its agent runs at the same time: any count is held.
 */
enum SubagentLimit {
    off,
    count,
}

/** One model an agent offers. */
model Model {
    /** What a start's model takes. */
    id: string;
    /** What the person sees. */
    name: string;
}

/** How an agent takes a reasoning effort, and which values. Both members are given, or neither. */
model Effort {
    /** What is added to the agent's command, with "{effort}" where the value goes. */
    arguments?: string[];
    /** The values it takes, in its own order, each one short lower-case word. */
    values?: string[];
}

/**
 * What an agent's screen shows when it has finished a turn and waits for the next, at its prompt. At least one of the
 * two
 * lists holds something.
 */
model AtRest {
    /** What must all be on the screen. */
    shows?: string[];
    /** What must none be on it. */
    lacks?: string[];
}

/** The OAuth app an agent signs in to a provider with, as the agent itself does without Porelo. */
model Grant {
    /** The provider the grant is for, by its name. */
    provider: string;
    /** The client id by host of the provider's device authorization URL, "*" for any other; at least one. */
    hosts: Record<string>;
    /** Whose app it is, as the agent's source says; shown to the person. */
    owner?: string;
}

/** What waiting for a person looks like in the agent's own output. Literals, never expressions. */
model Waiting {
    /** What the attached agent's screen shows while it waits for the person; any one matching means waiting. */
    screen?: ScreenRule[];
    /**
     * What shows that the screen is not the agent's own, a pager or a transcript viewer open over it. Any one matching
     * means
     * the screen says nothing about the agent.
     */
    notItsScreen?: ScreenRule[];
    /** Where a finished unattended run's last message is in its machine-readable output. */
    lastMessage?: LastMessage;
}

/** One text looked for on a screen. */
model ScreenRule {
    /** The text, one line, matched without regard to case. */
    contains: string;
    /** How many of the last non-empty lines it is looked for in; absent for the whole screen. */
    inLastLines?: int64;
    /** What the agent is waiting for, as a person reads it. */
    for?: string;
}

/** Where the last message is in a run's machine-readable output. */
model LastMessage {
    /**
     * The fields that mark the record, each a dotted path of at most four segments, and the values they must have, at
     * least
     * one: a string, a boolean or a number, each matching only its own type. They describe a line of the agent's own
     * log.
     */
    `record`: Record<unknown>;
    /** The field holding the message, a dotted path too, or with part the list of parts. */
    text: string;
    /** Which parts of a list are text; absent when the field holds text. */
    part?: MessagePart;
}

/** Which parts of a message's list are text. */
model MessagePart {
    /** The fields a text part has, as in the record of a last message. */
    `record`: Record<unknown>;
    /** The field of a part holding its text. */
    text: string;
}

/**
 * Where an agent names the session it is running. A record and its key are given together, directory and suffix too,
 * and
 * at least one of the two pairs is.
 */
model SessionIds {
    /**
     * The record an unattended run names its session in: fields, each a dotted path of at most four segments, and the
     * values they must have. They describe a line of the agent's own log.
     */
    `record`?: Record<unknown>;
    /** The field of that record holding the id, a dotted path too. */
    key?: string;
    /** Where an attached agent keeps its session files, absolute or relative to its home directory. */
    directory?: string;
    /**
     * What a session file's name ends in; the rest of the name is the id, and the newest such file names the session.
     */
    suffix?: string;
    /** The record a session file names its session in, when it differs from a run's; given only with directory. */
    fileRecord?: Record<unknown>;
    /** The field of that record holding the id. */
    fileKey?: string;
}

/** One file an agent's image build fetches from the network. */
model InstallArtifact {
    /** Where to fetch it, an https address. */
    url: string;
    /** Expected digest; absent only when unverified. */
    sha256?: string;
    /** Absolute path to install it at. */
    target: string;
    /** Octal file mode, for example "0755". */
    mode: string;
    /** Whether this artifact is knowingly unverifiable. */
    unverified?: boolean;
    /** Why it is unverifiable, one line; required when unverified. */
    reason?: string;
    /** The license the publisher declares for this release: an SPDX id or, where it gives none, the name it uses. */
    license?: string;
    /** Who the build step that installs it runs as; absent means "agent". */
    owner?: ArtifactOwner;
}

/**
 * Who installs a file.
 *
 * - `root`: Installed as root, before the fragments run as root, so one of them can unpack it.
 * - `agent`: Installed as the agent's user, before the fragments run as that user.
 */
enum ArtifactOwner {
    root,
    agent,
}

/** Which requests are observed and read whole, and the rewrites that ask a stream for its usage. */
model UsageDeclaration {
    /**
     * Path suffixes, compared with the request target's path, its query left out; each starts with "/" or ":", none
     * twice.
     */
    paths: string[];
    /** The rewrites; each names one of paths. */
    rewrite?: UsageRewrite[];
    /** The response headers ReadUsage receives, by name. A name that can carry a credential or a session is refused. */
    headers?: string[];
}

/**
 * Sets JSON members of a POST request's object body before it goes upstream. The request is left as it came when its
 * body
 * is no JSON object, is over the bound, or already holds every value set.
 */
model UsageRewrite {
    /** The path suffix it applies to; one of the declaration's paths. */
    pathSuffix: string;
    /** Whether it applies only to a body whose stream is true. */
    whenStream?: boolean;
    /**
     * The members to set, by dot-separated path of object keys, with their values, which may be any JSON value but
     * null; a
     * missing object on the path is created. At least one. They are written into a provider's request.
     */
    set: Record<unknown>;
}

/** One thing an agent finds of itself on this machine. Presence only, never a credential's value. */
model Finding {
    /** What was found. */
    what: FindingWhat;
    /** Absolute path it was found at, at most 4096 bytes, with no ".." and no control character. */
    path?: string;
    /** For a sign-in, its state; absent or not readable means the agent cannot say. */
    @extension("x-porelo-unreadable", "leave-out")
    signedIn?: SignedIn;
    /**
     * For a sign-in, whether the agent's own extraction can read this route. Porelo takes over an API key alone,
     * whatever this says: for a subscription the person signs in for Porelo instead.
     */
    @extension("x-porelo-unreadable", "leave-out")
    importable?: boolean;
    /** For a sign-in, a provider of this agent's definition where known. */
    @extension("x-porelo-unreadable", "leave-out")
    provider?: string;
    /** For a sign-in, its kind where known. */
    @extension("x-porelo-unreadable", "leave-out")
    kind?: SignInKind;
}

/**
 * What a finding says.
 *
 * - `configuration`: The tool's configuration is there.
 * - `sign-in`: One way of being signed in, or its absence.
 */
enum FindingWhat {
    configuration,
    `sign-in`,
}

/**
 * The state of a sign-in.
 *
 * - `SIGNED_IN`: Signed in.
 * - `NOT_SIGNED_IN`: Not signed in, or a file that cannot be used.
 * - `CANNOT_SAY`: The agent cannot tell, which is never the same as not signed in.
 */
enum SignedIn {
    SIGNED_IN,
    NOT_SIGNED_IN,
    CANNOT_SAY,
}

/**
 * The kind of a sign-in.
 *
 * - `SUBSCRIPTION`: A subscription.
 * - `API_KEY`: An API key.
 */
enum SignInKind {
    SUBSCRIPTION,
    API_KEY,
}

/** How an agent's run ended, as the agent reads its own last event. */
model AgentEnd {
    /** Whether the prompt was answered to its end. */
    finished: boolean;
    /** Empty when finished; otherwise the text as the agent or its provider gave it. Absent means empty. */
    @extension("x-porelo-unreadable", "leave-out")
    error?: string;
    /** Whose the error is: "provider" or "agent"; absent means "agent". */
    @extension("x-porelo-unreadable", "leave-out")
    source?: string;
    /** The provider's HTTP status, when the provider refused. */
    status?: int64;
}

/**
 * One moment of one tool call, as an agent reads it out of a line of its output. A start is joined to its end by id,
 * and a
 * background job's start and end by jobId.
 */
model ToolEvent {
    /** The index of the line it came from in the batch asked, from 0 up. */
    line: int64;
    /** The call's id, the same at its start and its end. */
    id: string;
    /** Whether the call starts or ends here. */
    phase: ToolPhase;
    /** The agent's own name for the tool; absent means "". */
    @extension("x-porelo-unreadable", "leave-out")
    tool?: string;
    /** What kind of tool it is; absent or not readable means "other". */
    @extension("x-porelo-unreadable", "leave-out")
    kind?: ToolKind;
    /**
     * A shell call's whole command line as the stream gives it, unmasked: Porelo masks it before anything is stored.
     */
    @extension("x-porelo-unreadable", "leave-out")
    command?: string;
    /** Whether the call runs in the background, its end then the end of its job; absent means it does not. */
    @extension("x-porelo-unreadable", "leave-out")
    background?: boolean;
    /** The background job's id, joining its start and its end. */
    @extension("x-porelo-unreadable", "leave-out")
    jobId?: string;
    /** The stream's own time of this moment, ISO-8601; absent for Porelo to stamp the line's arrival. */
    @extension("x-porelo-unreadable", "leave-out")
    at?: string;
    /** For a sub-agent's start, the name the sub-agent was given, such as the id of the issue it works on. */
    @extension("x-porelo-unreadable", "leave-out")
    name?: string;
    /** The id of the sub-agent call this call ran under; absent for one outside any sub-agent. */
    @extension("x-porelo-unreadable", "leave-out")
    parent?: string;
    /** For an end, how long the call took in milliseconds as the stream says, from 0 up. */
    durationMs?: int64;
    /** For a sub-agent's end, the tokens the sub-agent spent as the stream says. */
    usage?: TokenCounts;
}

/**
 * Whether a call starts or ends.
 *
 * - `START`: The call starts, or its background job does.
 * - `END`: The call ends, or, for one in the background, its job does.
 */
enum ToolPhase {
    START,
    END,
}

/**
 * What kind of tool a call is of.
 *
 * - `shell`: Runs a command line.
 * - `edit`: Writes or changes a file.
 * - `read`: Reads a file.
 * - `search`: Searches files or their contents.
 * - `web`: Fetches from or searches the web.
 * - `sub-agent`: Hands work to a sub-agent.
 * - `mcp`: Calls a tool of an MCP server.
 * - `other`: Any other, or one the agent cannot tell.
 */
enum ToolKind {
    shell,
    edit,
    read,
    search,
    web,
    `sub-agent`,
    mcp,
    other,
}

/**
 * The tokens a sub-agent spent, each from 0 up and left out where the stream says not: never zero for an unknown count.
 */
model TokenCounts {
    /** Input tokens. */
    input?: int64;
    /** Tokens read from the cache. */
    cacheRead?: int64;
    /** Tokens written to the cache. */
    cacheWrite?: int64;
    /** Output tokens, its reasoning among them. */
    output?: int64;
    /** The part of the output that is reasoning. */
    reasoning?: int64;
}
