import "@typespec/http";
import "@typespec/openapi";
import "../common/errors.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

/**
 * What an ecosystem adapter answers: what it recognizes of its tool in a directory, the exact versions of what that
 * asks, and the settings files that tool needs in a task. An adapter looks something up over the network in Resolve
 * alone and nowhere else, never runs the project's code, and holds no credential. The one other connection it may open,
 * in any call, is to the telemetry's collector, the one its environment names or else the one on this machine: it sends
 * telemetry there and nothing else, and that widens nothing of what it may look up. Every field is required and of its
 * declared type, an int being whole: an answer with one missing or of another type is refused, never read as empty or
 * false.
 *
 * The build-tool service is described by the contract Adapter's Describe.
 * detect and configure are mandatory functions; resolve, offered-credentials and offered-secret are optional.
 */
@service(#{ title: "Ecosystem" })
@info(#{ version: "5.0" })
@extension("x-porelo-contract", #{
    service: "build-tool",
    contract: "Ecosystem",
    functions: #[
        #{ name: "detect", mandatory: true, since: 0, calls: #["Detect"] },
        #{ name: "configure", mandatory: true, since: 0, calls: #["Configure"] },
        #{ name: "resolve", mandatory: false, since: 0, calls: #["Resolve"] },
        #{ name: "offered-credentials", mandatory: false, since: 0, calls: #["OfferedCredentials"] },
        #{ name: "offered-secret", mandatory: false, since: 0, calls: #["OfferedSecret"] },
    ],
})
namespace Porelo.Ecosystem;

/** What every call of this contract may answer instead. */
alias Errors =
    | Common.InvalidParameter
    | Common.MethodNotFound
    | Common.Failed
    | NotRecognized
    | Unreadable
    | NotSupported
    | OfferGone;

/**
 * What a value belongs to.
 *
 * One of `TOOLS`, `RULES`.
 */
enum FindingPart {
    TOOLS,
    RULES,
}

/**
 * Who wrote a value.
 *
 * One of `YOURS`, `CHECKOUT`, `MACHINE`.
 */
enum Origin {
    YOURS,
    CHECKOUT,
    MACHINE,
}

/**
 * One value an adapter recognized. part says what it belongs to; file and line where it is set, line 0 when the file
 * has
 * no line for it. origin says who wrote it: YOURS the person, file relative to the home; CHECKOUT the checkout, file
 * relative to the directory; MACHINE neither, such as a parent in a local repository or the tool's built-in default,
 * file
 * relative to the home, absolute when it lies outside the home, or "" with line 0 when the value comes from no file.
 * Only
 * MACHINE may have no file or an absolute one, and no file holds "..". unknown says
 * the key is set where it cannot be read without running something; value is then "", and refused otherwise. A
 * credential is named by its id only: never its value.
 */
model Finding {
    part: FindingPart;
    key: string;
    value: string;
    file: string;
    line: int64;
    origin: Origin;
    `unknown`: boolean;
    note: string;
}

/**
 * Something an adapter read and can place in no part: where it is, and what it is. A file that keeps the adapter from
 * trusting what it read of the checkout is reported here, naming that file, with a note. Never a credential's value.
 */
model Unplaced {
    file: string;
    line: int64;
    note: string;
}

/** The request of Detect. */
model DetectRequest {
    directory: string;
    home: string;
}

/** The answer of Detect. */
model DetectAnswer {
    findings: Finding[];
    unplaced: Unplaced[];
}

/**
 * What the adapter recognizes of its tool in a directory, and in the files of the home the person's own settings are
 * in.
 * It reads them and writes nothing.
 */
@post
@route("/Ecosystem/Detect")
@extension("x-porelo-function", "detect")
op Detect(@body request: DetectRequest): DetectAnswer | Errors;

/** The request of Resolve. */
model ResolveRequest {
    directory: string;
    home: string;
    findings: Finding[];
}

/** The answer of Resolve. */
model ResolveAnswer {
    findings: Finding[];
}

/**
 * Looks up, once, what Detect read: called only when a project file is made, never for a start with a file. findings
 * are
 * this adapter's own Detect findings for the directory and home, and no other adapter's. The answer replaces them
 * whole.
 * Two kinds of key are placed by their prefix alone: run.<name>, Containerfile lines for the image, RUN, ARG and ENV
 * only
 * and a COPY from an image pinned by its digest, joined in the order of the names; and env.<NAME>, a variable's value
 * for the image. A name Porelo sets in every task,
 * PATH among them, is refused. This is the one method that may open a connection for its answer: the adapter is started
 * for it with HTTP_PROXY, HTTPS_PROXY, NO_PROXY and their lower-case forms where the person has them set, beside the
 * telemetry settings it has for every call, OTEL_EXPORTER_OTLP_ENDPOINT and OTEL_SDK_DISABLED where they are set, and
 * nothing else. It keeps each request within 5 seconds, and Porelo waits 20 seconds for the whole answer; a value it
 * cannot look up in time is unknown. A proxy setting never goes into an answer. An adapter that does not serve resolve
 * answers NotSupported("resolve") without calling its implementation.
 */
@post
@route("/Ecosystem/Resolve")
@extension("x-porelo-function", "resolve")
op Resolve(@body request: ResolveRequest): ResolveAnswer | Errors;

/** A repository a task's tool reaches: its name and its URL inside the task. */
model Repository {
    name: string;
    url: string;
}

/**
 * A settings file for the task. path is relative to the task user's home: names joined by single slashes, none blank,
 * "." or "..", with no quote, backslash or control character. ownerOnly says whether only that user may read it.
 */
model File {
    path: string;
    content: string;
    ownerOnly: boolean;
}

/** The request of Configure. */
model ConfigureRequest {
    repositories: Repository[];
    extension?: Record<unknown>;
}

/** The answer of Configure. */
model ConfigureAnswer {
    files: File[];
}

/**
 * The files the tool's settings need so that it reaches these repositories. Given no directory, since nothing reads a
 * task's workspace from the host, it answers whenever a repository is declared, and it writes nothing itself.
 * extension is what the project keeps for this adapter alone, unread by Porelo and absent when it keeps nothing: plain
 * JSON values, at most 16384 bytes as compact JSON and 8 levels deep. It never widens what a task reaches.
 * A number may arrive as a decimal (3 as 3.0); a setting that needs exact digits is text.
 */
@post
@route("/Ecosystem/Configure")
@extension("x-porelo-function", "configure")
op Configure(@body request: ConfigureRequest): ConfigureAnswer | Errors;

/**
 * Whose files name an address.
 *
 * One of `YOURS`, `MACHINE`, `CHECKOUT`.
 */
enum AddressOrigin {
    YOURS,
    MACHINE,
    CHECKOUT,
}

/**
 * How a credential is given to the server.
 *
 * One of `basic`, `header`.
 */
enum OfferKind {
    basic,
    header,
}

/**
 * Whose settings hold a credential.
 *
 * One of `YOURS`, `MACHINE`.
 */
enum SettingsOrigin {
    YOURS,
    MACHINE,
}

/**
 * A credential the tool's own settings hold for a repository or a mirror, offered to Porelo to store as a record at
 * that
 * address and path. id is the tool's own name for it, such as a Maven server id, from which Porelo makes its credential
 * id; several offers may share an id at different addresses, one server serving several repositories with its one
 * secret. address is the repository's or mirror's address with the path below its manager: https, or http on this
 * machine's loopback. addressFrom says whose files name that address itself: YOURS the person's, MACHINE the
 * machine's, or
 * CHECKOUT the checkout's, such as a pom repository whose id matches a server in the person's settings; Porelo offers
 * nothing at an address only the checkout names, since a checkout may name any. kind is basic, with its login in login
 * and header "", or header, with the name of the header in
 * header and login "". file is the settings file that holds it, relative to the home, and line its line, 0 without one;
 * origin is YOURS, the person's own settings, or MACHINE, the machine's, whose file may be "" with line 0 or absolute.
 * typed says the person types the secret: the tool keeps it encrypted with a password only the person knows, or takes
 * it
 * from the environment, so OfferedSecret has none to give. Never the secret.
 */
model Offer {
    id: string;
    address: string;
    addressFrom: AddressOrigin;
    kind: OfferKind;
    login: string;
    header: string;
    file: string;
    line: int64;
    origin: SettingsOrigin;
    typed: boolean;
}

/**
 * A credential the settings hold that is not offered, and why, so the person sees what was left out: reason is in the
 * adapter's words and never what the settings hold. file, line and origin are as for Offer.
 */
model NotOffered {
    id: string;
    reason: string;
    file: string;
    line: int64;
    origin: SettingsOrigin;
}

/** The request of OfferedCredentials. */
model OfferedCredentialsRequest {
    directory: string;
    home: string;
}

/** The answer of OfferedCredentials. */
model OfferedCredentialsAnswer {
    offers: Offer[];
    notOffered: NotOffered[];
}

/**
 * The credentials the tool's own settings hold for repositories and mirrors, asked when a project file is made. It
 * reads the files of the directory and the home, writes nothing, opens no connection but the telemetry's and answers no
 * secret. An adapter that does not serve offered-credentials answers NotSupported("offered-credentials") without
 * calling its implementation.
 */
@post
@route("/Ecosystem/OfferedCredentials")
@extension("x-porelo-function", "offered-credentials")
op OfferedCredentials(@body request: OfferedCredentialsRequest): OfferedCredentialsAnswer | Errors;

/** The request of OfferedSecret. */
model OfferedSecretRequest {
    directory: string;
    home: string;
    id: string;
}

/** The answer of OfferedSecret. */
model OfferedSecretAnswer {
    value: string;
}

/**
 * The plain secret of one server id, asked only after the person confirmed an offer of that id, once for the id however
 * many offers share it, and answered by it for every one: a basic credential's password alone, a header credential's
 * value. Porelo writes it to the vault at once, once for each record; it is never shown, logged or put on a command
 * line. An id that is gone from the settings, that is typed, or that has no plain secret is answered OfferGone. An
 * adapter that does not serve offered-secret answers NotSupported("offered-secret").
 */
@post
@route("/Ecosystem/OfferedSecret")
@extension("x-porelo-function", "offered-secret")
op OfferedSecret(@body request: OfferedSecretRequest): OfferedSecretAnswer | Errors;

/** The directory holds nothing of this adapter's tool. */
@error
@extension("x-porelo-kind", "unknown")
model NotRecognized {
    @statusCode _: 404;
    error: "NotRecognized";
    parameters: {};
}

/** A file it needs cannot be read: detail says which and why, never what the file holds. */
@error
@extension("x-porelo-kind", "failed")
model Unreadable {
    @statusCode _: 500;
    error: "Unreadable";
    parameters: {
        detail: string;
    };
}

/** A function the adapter's describe does not name, or its implementation does not support. */
@error
@extension("x-porelo-kind", "not-supported")
model NotSupported {
    @statusCode _: 501;
    error: "NotSupported";
    parameters: {
        function: string;
    };
}

/**
 * The offer's secret cannot be given: its id is no longer in the settings, or the person types it, or the settings hold
 * no plain secret for it.
 */
@error
@extension("x-porelo-kind", "unknown")
model OfferGone {
    @statusCode _: 404;
    error: "OfferGone";
    parameters: {
        id: string;
    };
}
