import "@typespec/http";
import "@typespec/openapi";
import "../common/errors.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

/**
 * The administration service: the writes Porelo makes at a forge instance beyond a review, with the
 * forge token (the person's or the project's): a repository's deploy keys and a repository created.
 * As in the contract Review: the token comes with each call over the owner-only socket, lent for that call alone;
 * api is the instance's address as the credential names it, never ""; a call whose api the adapter cannot place
 * answers Failed before any request. Every write is sent once; a write sent with no answer saying whether it was
 * made is WriteOutcomeUnknown, and Porelo reads before it sends again. No secret value, key or token appears in an
 * answer or an error. An adapter names this service, its version and the functions it serves in
 * the contract Adapter's Describe; this contract has no Describe of its own. Functions, each optional:
 * deploy-keys (DeployKeys, AddDeployKey, RemoveDeployKey), repository-create (CreateRepository). A call needing a
 * function the adapter does not serve answers NotSupported, before any request to the forge.
 * Where the adapter itself failed, it answers Failed, whose message says why, never the token.
 */
@service(#{ title: "Admin" })
@info(#{ version: "2.0" })
@extension("x-porelo-contract", #{
    service: "admin",
    contract: "Admin",
    functions: #[
        #{ name: "deploy-keys", mandatory: false, since: 0, calls: #["DeployKeys", "AddDeployKey", "RemoveDeployKey"] },
        #{ name: "repository-create", mandatory: false, since: 0, calls: #["CreateRepository"] },
    ],
})
namespace Porelo.Admin;

/** What every call of this contract may answer instead. */
alias Errors =
    | Common.InvalidParameter
    | Common.MethodNotFound
    | Common.Failed
    | RateLimited
    | CredentialRefused
    | NoSuchOrganization
    | NoSuchRepository
    | Unreachable
    | WriteOutcomeUnknown
    | NotSupported;

/** The request of DeployKeys. */
model DeployKeysRequest {
    api: string;
    token: string;
    repository: string;
}

/** The answer of DeployKeys. */
model DeployKeysAnswer {
    keys: DeployKey[];
}

/** A repository's deploy keys; every page is read, and a list the forge repeats or does not end is Failed. */
@post
@route("/Admin/DeployKeys")
@extension("x-porelo-function", "deploy-keys")
op DeployKeys(@body request: DeployKeysRequest): DeployKeysAnswer | Errors;

/** One deploy key of a repository. */
model DeployKey {
    id: string;
    title: string;
    key: string;
    readOnly: boolean;
}

/** The request of AddDeployKey. */
model AddDeployKeyRequest {
    api: string;
    token: string;
    repository: string;
    title: string;
    key: string;
    readOnly: boolean;
}

/** The answer of AddDeployKey. */
model AddDeployKeyAnswer {
    id: string;
    added: boolean;
}

/** Adds a deploy key; one with the same key already there is answered as it is, added false. */
@post
@route("/Admin/AddDeployKey")
@extension("x-porelo-function", "deploy-keys")
op AddDeployKey(@body request: AddDeployKeyRequest): AddDeployKeyAnswer | Errors;

/** The request of RemoveDeployKey. */
model RemoveDeployKeyRequest {
    api: string;
    token: string;
    repository: string;
    id: string;
}

/** The answer of RemoveDeployKey. */
model RemoveDeployKeyAnswer {}

/** Removes a deploy key by id; one already gone is done. */
@post
@route("/Admin/RemoveDeployKey")
@extension("x-porelo-function", "deploy-keys")
op RemoveDeployKey(@body request: RemoveDeployKeyRequest): { @body answer: RemoveDeployKeyAnswer } | Errors;

/** The request of CreateRepository. */
model CreateRepositoryRequest {
    api: string;
    token: string;
    organization: string;
    name: string;
    `private`: boolean;
}

/** The answer of CreateRepository. */
model CreateRepositoryAnswer {
    url: string;
    created: boolean;
}

/**
 * Creates a repository in an organization, or answers the one already there (created false): url its https address.
 * It is created empty, with no initial commit, and private as asked; its default branch is main where the forge takes
 * one at creation (Forgejo), and on GitHub the first pushed branch becomes the default.
 */
@post
@route("/Admin/CreateRepository")
@extension("x-porelo-function", "repository-create")
op CreateRepository(@body request: CreateRepositoryRequest): CreateRepositoryAnswer | Errors;

/** The forge limits how often it is asked; retryAfter is in seconds, 0 when it did not say. */
@error
@extension("x-porelo-kind", "unavailable")
model RateLimited {
    @statusCode _: 503;
    error: "RateLimited";
    parameters: {
        retryAfter: int64;
    };
}

/** The forge refused the token: expired, revoked, wrong, or without the scope it needs. */
@error
@extension("x-porelo-kind", "refused")
model CredentialRefused {
    @statusCode _: 403;
    error: "CredentialRefused";
    parameters: {};
}

/** The forge knows no organization of that name, or the token may not see it. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchOrganization {
    @statusCode _: 404;
    error: "NoSuchOrganization";
    parameters: {};
}

/** The forge knows no repository at that address, or the token may not see it. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchRepository {
    @statusCode _: 404;
    error: "NoSuchRepository";
    parameters: {};
}

/** The forge did not answer, or answered something that is not an answer. */
@error
@extension("x-porelo-kind", "unavailable")
model Unreachable {
    @statusCode _: 503;
    error: "Unreachable";
    parameters: {};
}

/** A write was sent and no answer says whether it was made. Porelo reads before it sends it again. */
@error
@extension("x-porelo-kind", "failed")
model WriteOutcomeUnknown {
    @statusCode _: 500;
    error: "WriteOutcomeUnknown";
    parameters: {};
}

/**
 * The adapter does not serve the function the call needs; function names it as Describe spells it. Nothing was
 * asked of the forge.
 */
@error
@extension("x-porelo-kind", "not-supported")
model NotSupported {
    @statusCode _: 501;
    error: "NotSupported";
    parameters: {
        function: string;
    };
}
