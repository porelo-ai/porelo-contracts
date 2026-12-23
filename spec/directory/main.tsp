import "@typespec/http";
import "@typespec/openapi";
import "../common/errors.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

/**
 * The directory service: what a forge adapter answers Porelo about the accounts, keys, organizations
 * and repositories of one forge instance. It reads only and changes nothing, so no forge format, address or scope
 * name is spelled in Porelo.
 * As in the contract Review: the token comes with each call over the owner-only socket, lent for that call alone,
 * and never appears in an answer or an error; api is the instance's address as the credential names it, never "";
 * a call whose api the adapter cannot place answers Failed before any request. An adapter names this service, its
 * version and the functions it serves in the contract Adapter's Describe; this contract has no Describe of its
 * own. Functions, each optional: profile (Profile), keys (Keys), membership (Membership), reach (Reach),
 * repositories (Repositories), installation (Installation), revision (Revision) and reachable
 * (Reachable). A call needing a function the adapter does not serve answers NotSupported, before any request to the
 * forge.
 * Where the adapter itself failed, it answers Failed, whose message says why, never the token.
 */
@service(#{ title: "Directory" })
@info(#{ version: "2.1" })
@extension("x-porelo-contract", #{
    service: "directory",
    contract: "Directory",
    functions: #[
        #{ name: "profile", mandatory: false, since: 0, calls: #["Profile"] },
        #{ name: "keys", mandatory: false, since: 0, calls: #["Keys"] },
        #{ name: "membership", mandatory: false, since: 0, calls: #["Membership"] },
        #{ name: "reach", mandatory: false, since: 0, calls: #["Reach"] },
        #{ name: "repositories", mandatory: false, since: 0, calls: #["Repositories"] },
        #{ name: "installation", mandatory: false, since: 0, calls: #["Installation"] },
        #{ name: "revision", mandatory: false, since: 0, calls: #["Revision"] },
        #{ name: "reachable", mandatory: false, since: 0, calls: #["Reachable"] },
        #{ name: "host-keys", mandatory: false, since: 1, calls: #["HostKeys"] },
    ],
})
namespace Porelo.Directory;

/** What every call of this contract may answer instead. */
alias Errors =
    | Common.InvalidParameter
    | Common.MethodNotFound
    | Common.Failed
    | RateLimited
    | CredentialRefused
    | NoSuchAccount
    | NoSuchOrganization
    | NoSuchRepository
    | Unreachable
    | NotSupported;

/** The request of Profile. */
model ProfileRequest {
    api: string;
    token?: string;
    login: string;
}

/** The answer of Profile. */
model ProfileAnswer {
    login: string;
    name?: string;
    email?: string;
}

/**
 * A person's public profile. With a token the adapter may ask the forge's API with it; a forge that answers without
 * one may be asked without it. Without one it reads what the instance shows without a token, and where it cannot
 * (such as a Forgejo profile) it answers CredentialRefused.
 * Absent fields are those the forge does not show.
 */
@post
@route("/Directory/Profile")
@extension("x-porelo-function", "profile")
op Profile(@body request: ProfileRequest): ProfileAnswer | Errors;

/**
 * What a key is for.
 *
 * One of `authentication`, `signing`.
 */
enum KeyKind {
    authentication,
    signing,
}

/** The request of Keys. */
model KeysRequest {
    api: string;
    token?: string;
    login: string;
    kind: KeyKind;
}

/** The answer of Keys. */
model KeysAnswer {
    keys: string[];
}

/**
 * A person's public SSH keys of one kind; only Ed25519 keys, each as "ssh-ed25519 <base64>". With a token the adapter
 * may ask the forge's API with it; a forge that answers without one may be asked without it. Without one it reads
 * what the instance shows without a token, and where it cannot it answers CredentialRefused.
 * authentication: the keys the person signs in with; signing: the keys the forge lists for commit signing. A forge
 * that lists no signing keys leaves kind signing out: such a call answers NotSupported("keys:signing").
 */
@post
@route("/Directory/Keys")
@extension("x-porelo-function", "keys")
op Keys(@body request: KeysRequest): KeysAnswer | Errors;

/** The request of HostKeys. */
model HostKeysRequest {
    api: string;
}

/** The answer of HostKeys. */
model HostKeysAnswer {
    keys: string[];
}

/**
 * The SSH host keys the forge publishes for the host its repositories are reached at over ssh, of every type, each as
 * "<type> <base64>", such as "ssh-ed25519 <base64>". It takes no token, since a forge publishes them openly, and asks
 * over https, never by ssh. An empty list means that the forge publishes none; keys that could not be read are an
 * error, never an empty list. An adapter whose forge publishes none leaves the function out.
 */
@post
@route("/Directory/HostKeys")
@extension("x-porelo-function", "host-keys")
@extension("x-porelo-since", 1)
op HostKeys(@body request: HostKeysRequest): HostKeysAnswer | Errors;

/**
 * How a person stands in an organization.
 *
 * One of `owner`, `member`, `none`.
 */
enum MembershipRole {
    owner,
    member,
    none,
}

/** The request of Membership. */
model MembershipRequest {
    api: string;
    token: string;
    organization: string;
    login?: string;
}

/** The answer of Membership. */
model MembershipAnswer {
    role: MembershipRole;
}

/** How a person stands in an organization. login absent asks for the account the token stands for. */
@post
@route("/Directory/Membership")
@extension("x-porelo-function", "membership")
op Membership(@body request: MembershipRequest): MembershipAnswer | Errors;

/** The request of Reach. */
model ReachRequest {
    api: string;
    token: string;
    organization: string;
    repository: string;
}

/** The answer of Reach. */
model ReachAnswer {
    reach: TokenReach[];
}

/**
 * How far the token reaches for each thing a move asks of it in an organization, changing nothing; one entry per
 * need, in the order members, administration, contents, workflows. permission is the forge's own name for it,
 * for display only. A refusal for want of the permission is missing; a rate limit or a single sign-on refusal is
 * unknown. The adapter decides which read answers each need.
 */
@post
@route("/Directory/Reach")
@extension("x-porelo-function", "reach")
op Reach(@body request: ReachRequest): ReachAnswer | Errors;

/**
 * A thing a move asks of the token.
 *
 * One of `members`, `administration`, `contents`, `workflows`.
 */
enum ReachNeed {
    members,
    administration,
    contents,
    workflows,
}

/**
 * Whether the token has the permission.
 *
 * One of `ready`, `missing`, `unknown`.
 */
enum ReachState {
    ready,
    missing,
    `unknown`,
}

/** How far the token reaches for one need. */
model TokenReach {
    need: ReachNeed;
    permission: string;
    state: ReachState;
}

/** The request of Repositories. */
model RepositoriesRequest {
    api: string;
    token: string;
    organization: string;
    cursor?: string;
}

/** The answer of Repositories. */
model RepositoriesAnswer {
    repositories: Repository[];
    cursor?: string;
}

/**
 * One page of an organization's repositories; cursor absent for the first page, absent in the answer after the
 * last. originalUrl is the address a mirror was made from, absent for one that is no mirror.
 */
@post
@route("/Directory/Repositories")
@extension("x-porelo-function", "repositories")
op Repositories(@body request: RepositoriesRequest): RepositoriesAnswer | Errors;

/** One repository of an organization. */
model Repository {
    name: string;
    originalUrl?: string;
}

/** The request of Installation. */
model InstallationRequest {
    api: string;
    token: string;
}

/** The answer of Installation. */
model InstallationAnswer {
    seesRepositories: boolean;
}

/**
 * Whether an installation token sees at least one repository; GitHub only (a forge without installations leaves
 * the function out).
 */
@post
@route("/Directory/Installation")
@extension("x-porelo-function", "installation")
op Installation(@body request: InstallationRequest): InstallationAnswer | Errors;

/** The request of Revision. */
model RevisionRequest {
    api: string;
    token: string;
    repository: string;
}

/** The answer of Revision. */
model RevisionAnswer {
    commit?: string;
}

/**
 * The newest commit of a repository's default branch, a full commit id; absent for an empty repository. repository
 * is the repository's https or ssh address.
 */
@post
@route("/Directory/Revision")
@extension("x-porelo-function", "revision")
op Revision(@body request: RevisionRequest): RevisionAnswer | Errors;

/** The request of Reachable. */
model ReachableRequest {
    api: string;
    token: string;
    search?: string;
    cursor?: string;
}

/** The answer of Reachable. */
model ReachableAnswer {
    repositories: ReachableRepository[];
    cursor?: string;
}

/**
 * One page of the repositories the token's account reaches, its own and those of others and of organizations alike;
 * cursor absent for the first page, absent in the answer after the last one. search keeps the repositories whose
 * fullName holds it, case ignored. The adapter applies it to each page the forge answered, so a page may hold fewer
 * rows or none and still carry a cursor: only an absent cursor ends the listing. A cursor the adapter did not give
 * answers Failed before any request.
 */
@post
@route("/Directory/Reachable")
@extension("x-porelo-function", "reachable")
op Reachable(@body request: ReachableRequest): ReachableAnswer | Errors;

/**
 * fullName is owner and name as the forge spells them; ssh is absent where the forge gives no such address.
 * defaultBranch is absent where the forge says the repository is empty; a forge may name one for an empty repository
 * too, so a present one need not exist. push is whether the token may push there, absent where the forge did not say.
 */
model ReachableRepository {
    fullName: string;
    https: string;
    ssh?: string;
    defaultBranch?: string;
    `private`: boolean;
    push?: boolean;
}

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

/** The forge knows no account of that login, or the token may not see it. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchAccount {
    @statusCode _: 404;
    error: "NoSuchAccount";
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
