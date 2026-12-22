import "@typespec/http";
import "@typespec/openapi";
import "../common/main.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;
using Porelo.Common;

/** The certificates of tasks, and what is signed and checked with them. */
@service(#{ title: "TaskCertificates" })
@info(#{ version: "1.0" })
@extension("x-porelo-contract", #{
    service: "task-certificates",
    contract: "TaskCertificates",
    functions: #[
        #{ name: "TaskCertificates", mandatory: true, since: 0 },
    ],
})
namespace Porelo.TaskCertificates;

/** What every call of this contract may answer instead. */
alias Errors =
    | CommonErrors
    | StockCertificateRefused
    | NoSuchStart
    | ServiceNotSigned
    | TaskUncertified
    | CertificateEnded
    | SignatureRefused;

/** The request of SignFor. */
model SignForRequest {
    service: string;
    bytes: string;
}

/** The answer of SignFor. */
model SignForAnswer {
    signature: string;
    principal: string;
}

/**
 * Signs one request a task's porelo-mcp sends a service its project names in the project file's signed list, so that service
 * knows which task wrote. Served only on a task's own socket, and only while the project file's signed list names
 * a service; any other socket answers MethodNotFound and its description lacks the call. The task is the
 * socket's, never a parameter. service is checked first: one not shaped [a-z][a-z0-9-]*, at most 32 characters,
 * is InvalidParameter naming service, and one the project file's signed list does not name is ServiceNotSigned. bytes is the
 * standard base64 of the request form, at most 4096 bytes decoded, beginning with the label
 * porelo-service-<service>-task-request-1 and a zero byte, else InvalidParameter names bytes; porelod checks the
 * label and the size, never the fields after it. signature is the armored SSHSIG, as ssh-keygen -Y sign writes
 * it, in the namespace porelo-service-<service>, made with the task's key and naming its certificate, read from
 * the vault at each call; principal is task:<project>:<task>. TaskUncertified when the task has no key or
 * certificate, its certificate names another principal, or the vault is locked; CertificateEnded when the
 * certificate is no longer valid. Nothing is kept of the call.
 */
@post
@route("/TaskCertificates/SignFor")
@extension("x-porelo-function", "TaskCertificates")
@extension("x-mcp", "false porelo-mcp's own call to sign for a service, never an agent's tool")
op SignFor(@body request: SignForRequest): SignForAnswer | Errors;

/** The request of VerifySignature. */
model VerifySignatureRequest {
    service: string;
    project: string;
    bytes: string;
    signature: string;
}

/** The answer of VerifySignature. */
model VerifySignatureAnswer {
    /** task:<project>:<task>, the certificate's one principal. */
    principal: string;
    project: string;
    /** The task's name within the project. */
    task: string;
}

/**
 * Whose task signed a request to a service, for that service to know who wrote it: the signature verifies in the
 * namespace porelo-service-<service>, through a certificate naming exactly one task of the project, issued by a
 * person the organization lists for the project today, and valid now. service is one the project file's signed list
 * names; it names the namespace, and a caller never gives one. bytes is the request form, its label
 * porelo-service-<service>-task-request-1 and a zero byte first and at most 4096 bytes; signature is the SSH
 * signature over it, not armored. Both are base64, base64url taken too. A service or project name of another shape,
 * or a text that is no base64, answers InvalidParameter. Where the project's file is on this machine and the service is one the project file's signed list does not name, the answer is ServiceNotSigned, and a file found that cannot be read is CheckImpossible
 * (listingUnreadable); where no file is here the list is not consulted, the namespace already binding the service,
 * since SignFor signs only for a service the project lists, and the signature is judged as always, so a name that is
 * no project of the organization is SignatureRefused (projectNotListed). Answered on the person's own socket alone.
 */
@post
@route("/TaskCertificates/VerifySignature")
@extension("x-porelo-function", "TaskCertificates")
@extension("x-mcp", "false a service's check of who signed a request to it, never an agent's tool")
op VerifySignature(@body request: VerifySignatureRequest): VerifySignatureAnswer | Errors;

/** The request of Certify. */
model CertifyRequest {
    start: string;
    certificate?: string;
    refused?: string;
}

/** The answer of Certify. */
model CertifyAnswer {}

/**
 * Answers a start waiting for its certificate, with the certificate or with the words it ends with,
 * one of them. What comes back is checked as any other, and the start refuses what does not hold. A
 * start waits five minutes, or until its stream closes. An id no start waits by is NoSuchStart.
 */
@post
@route("/TaskCertificates/Certify")
@extension("x-porelo-function", "TaskCertificates")
@extension("x-mcp", "false the person's own decision about a start or a project")
op Certify(@body request: CertifyRequest): { @body answer: CertifyAnswer } | Errors;

/**
 * A key of a stock: the task name Porelo chose for it (ahead-<8 hex>), its principal
 * task:<project>:<name>, its public key in OpenSSH form, and the key id its certificate carries,
 * porelo task <name> by <login>, as every certificate of a task does and a host checks.
 */
model StockKey {
    name: string;
    principal: string;
    key: string;
    key_id: string;
}

/**
 * What the keys of one KeyStock call are released for, signed into each key's certificate as its
 * release\@porelo extension. work is what is started, in the words the person read, such as
 * plan "Round 13", at most 300 characters and no control,
 * format or separator character, or empty; Porelo shows it and never compares it. repositories are the
 * keys the project file gives the repositories its tasks may work on, compared exactly, none twice; a
 * repository renamed later is no longer covered. wholeProject lets the released tasks also read every
 * repository of the project; it never lets a task work on a repository outside repositories.
 * repositories may be empty only with wholeProject.
 */
model StockRelease {
    work: string;
    repositories: string[];
    wholeProject: boolean;
}

/**
 * A certified key left in a stock, by the task name it will give, the end of its certificate,
 * ISO-8601 UTC, and the release its certificate carries, absent for a key certified before releases,
 * which starts a task in any repository of the project until it ends.
 */
model StockLeftKey {
    name: string;
    until: string;
    release?: StockRelease;
}

/** The request of KeyStock. */
model KeyStockRequest {
    project: string;
    purpose: string;
    count: int64;
    until: string;
    release: StockRelease;
}

/** The answer of KeyStock. */
model KeyStockAnswer {
    wanted: StockKey[];
    left: int64;
    certifiers: string[];
}

/**
 * The person's own agent fills a stock of task keys for one project and one purpose. purpose is the
 * caller's opaque text, 1 to 200 characters without control characters (else
 * InvalidParameter, in every stock method); Porelo reads no structure from it and keeps
 * one stock per project and purpose. release is what the keys are wanted for; one that cannot be signed
 * in (a repository name of another shape or named twice, work too long or holding a forbidden character,
 * no repository without wholeProject) is InvalidParameter naming release. Only the
 * unused certified keys whose own release covers this one count, beside the keys not certified yet:
 * a key covers it when its repositories hold each of release's, and wholeProject too when release asks
 * it; work is not compared, and a key certified before releases covers every release. Makes keys on
 * this machine up to count and answers in wanted those that lack a certificate, as many as count still
 * needs; left counts the certified keys left that cover release. A higher count later adds keys, the
 * same count adds none; until (ISO-8601 UTC) holds for the keys made by this call only. Certifying starts
 * nothing. The private halves lie in the person's vault: VaultLocked while it is locked. Never over a
 * task's endpoint or an MCP client. certifiers are the keys that may certify the project's keys, as a
 * start's CertificateAsk gives them, once for the whole answer; empty for the default project, which its
 * starter's key certifies. Each certificate's key id is its key's key_id.
 */
@post
@route("/TaskCertificates/KeyStock")
@extension("x-porelo-function", "TaskCertificates")
@extension("x-mcp", "false the person's own certificates for tasks not yet started")
op KeyStock(@body request: KeyStockRequest): KeyStockAnswer | Errors;

/** The request of CertifyStock. */
model CertifyStockRequest {
    project: string;
    purpose: string;
    certificates: string[];
}

/** The answer of CertifyStock. */
model CertifyStockAnswer {
    left: int64;
}

/**
 * Takes back the certificates for the keys KeyStock wanted, one OpenSSH certificate each. Each is
 * checked as a start checks one: this key, exactly its principal, valid now, ending no later than its
 * key's until and at most task.certificate_days away, signed by a certifier of the project, and carrying
 * a release\@porelo extension that reads, for exactly this purpose; one that does not hold - one with no
 * release among them - is refused StockCertificateRefused and none of the call is kept. left counts the
 * certified keys of the whole stock, whatever they are released for, those whose certificate or release
 * does not read among them, while StockLeft lists only the readable ones. VaultLocked while the vault is
 * locked.
 */
@post
@route("/TaskCertificates/CertifyStock")
@extension("x-porelo-function", "TaskCertificates")
@extension("x-mcp", "false the person's own certificates for tasks not yet started")
op CertifyStock(@body request: CertifyStockRequest): CertifyStockAnswer | Errors;

/** The request of EndStock. */
model EndStockRequest {
    project: string;
    purpose: string;
}

/** The answer of EndStock. */
model EndStockAnswer {}

/**
 * Drops the keys of the stock not yet drawn. A key a start has drawn belongs to its task and keeps its
 * certificate until its own end, so ending right after a start that drew is safe.
 */
@post
@route("/TaskCertificates/EndStock")
@extension("x-porelo-function", "TaskCertificates")
@extension("x-mcp", "false the person's own certificates for tasks not yet started")
op EndStock(@body request: EndStockRequest): { @body answer: EndStockAnswer } | Errors;

/** The request of StockLeft. */
model StockLeftRequest {
    project: string;
    purpose: string;
}

/** The answer of StockLeft. */
model StockLeftAnswer {
    left: StockLeftKey[];
}

/**
 * The certified keys left in the stock, the end of each and what it is released for, read from its
 * certificate; a key past its end is dropped and counts as missing at the next KeyStock, and one whose
 * certificate or release does not read starts nothing and is not listed. Makes none and needs no open
 * vault.
 */
@post
@route("/TaskCertificates/StockLeft")
@extension("x-porelo-function", "TaskCertificates")
@extension("x-mcp", "false the person's own certificates for tasks not yet started")
op StockLeft(@body request: StockLeftRequest): StockLeftAnswer | Errors;

/** CertifyStock refused a certificate; name is the stock key's task name, reason says which check failed. */
@error
@extension("x-porelo-kind", "invalid")
model StockCertificateRefused {
    @statusCode _: 422;
    error: "StockCertificateRefused";
    parameters: {
        name: string;
        reason: string;
    };
}

/** No start waits by this id. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchStart {
    @statusCode _: 404;
    error: "NoSuchStart";
    parameters: {
        start: string;
    };
}

/**
 * The service named is not one the project file's signed list names, so no task of the project signs for it and no
 * signature for it is judged. 'service' is the name as the call gave it.
 */
@error
@extension("x-porelo-kind", "refused")
model ServiceNotSigned {
    @statusCode _: 403;
    error: "ServiceNotSigned";
    parameters: {
        service: string;
    };
}

/**
 * SignFor found no certified key of the task's own: none kept, the vault locked, or a certificate
 * naming another principal. 'reason' says which, never a key.
 */
@error
@extension("x-porelo-kind", "refused")
model TaskUncertified {
    @statusCode _: 403;
    error: "TaskUncertified";
    parameters: {
        reason: string;
    };
}

/** SignFor's task holds a certificate that is no longer valid; 'ended' is its end, ISO-8601 UTC. */
@error
@extension("x-porelo-kind", "refused")
model CertificateEnded {
    @statusCode _: 403;
    error: "CertificateEnded";
    parameters: {
        principal: string;
        ended: string;
    };
}

/**
 * Why a request's signature was refused.
 *
 * One of `notARequest`, `notASignature`, `notCertified`, `wrongPrincipal`, `notValidNow`, `certifierNotListed`,
 * `projectNotListed`, `noPersonListed`, `notVerified`.
 */
@extension("x-porelo-words", #[
    "notARequest", "notASignature", "notCertified", "wrongPrincipal", "notValidNow", "certifierNotListed",
    "projectNotListed", "noPersonListed", "notVerified",
])
scalar SignatureRefusedReason extends string;

/**
 * VerifySignature judged and refused: nothing was verified. 'detail' is for a person.
 * notARequest: the bytes are no request form. notASignature: no SSH signature. notCertified: not made through a
 * certificate. wrongPrincipal: the certificate names not exactly one task of the project. notValidNow: the certificate
 * has ended or not begun. certifierNotListed: its signer is not listed for the project today. projectNotListed: the
 * organization lists no such project. noPersonListed: it lists no person's key for it. notVerified: ssh-keygen does not
 * verify it.
 */
@error
@extension("x-porelo-kind", "refused")
model SignatureRefused {
    @statusCode _: 403;
    error: "SignatureRefused";
    parameters: {
        reason: SignatureRefusedReason;
        detail: string;
    };
}
