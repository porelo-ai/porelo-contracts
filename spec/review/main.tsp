import "@typespec/http";
import "@typespec/openapi";
import "../common/errors.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

/**
 * The review service: what a forge adapter answers Porelo about one pull request's review: its facts,
 * the open pull request from a branch, its whole conversation one page at a time, a pull request opened, one released
 * result written, one thread resolved, an approval and a merge, a repository's pull requests one page at a time, one
 * closed and a repository forked. Nothing of a forge's own
 * format crosses: a conversation and a submission are review profile 2 documents. No method reaches a verdict; the
 * adapter reads what the forge says and writes what Porelo released, and decides nothing.
 * The token comes with each call over the owner-only socket, lent for that call alone; an adapter keeps no secret of
 * its own, never logs the token and never puts it in an error. An adapter names this service, its version and the
 * functions it serves in the contract Adapter's Describe; this contract has no Describe of its own, and one
 * adapter executable serves it beside the contract Build on one socket. Functions: read (PullRequest,
 * PullRequestOf, Comments; mandatory), account (Account), sign-in (SignIn), open (OpenPullRequest), comment (Post
 * answering a thread), thread-open (Post
 * opening a thread), thread-resolve (Resolve), approve (Approve), merge (Merge), list (PullRequests), close (Close)
 * and fork (Fork), each optional. A call needing a
 * function the adapter does not serve answers NotSupported, before any request to the forge.
 * api is the instance's address as the credential names it (such as https://github.com/, or https://host/prefix/ for a
 * forge below a path), never ""; the adapter derives its REST base from it (api.github.com for https://github.com/,
 * /api/v3 for a GitHub Enterprise Server, /api/v1 for Forgejo), and a call whose api it cannot place answers Failed
 * before any request, so a token never reaches a host other than its instance's. A call whose upstream lies on another
 * host than api's, or, where either is plain http, at another scheme or port, answers Failed before any request, for
 * the same reason. A review address (url, repository) is https, or plain http only on the machine's own forge at
 * http://127.0.0.1:<port>, the literal address with a port of 1 to 65535 and no leading zero; localhost, [::1], no
 * port, a user, a query or a fragment are refused as any address that is not https. Porelo binds eight calls,
 * PullRequest, PullRequestOf, Comments, Post, Resolve, Approve, Merge and Close, to api's origin: an api that is
 * neither https nor http://127.0.0.1:<port> is refused before the token goes out, a url asked or an address answered
 * at another scheme, host or port is refused, and so is an upstream of PullRequestOf as above. The caller lends a token
 * for a loopback address only at the port the host's forge file names, while that forge is held. Fork stays https
 * only.
 * Where the adapter itself failed, it answers Failed, whose message says why, never the token.
 */
@service(#{ title: "Review" })
@info(#{ version: "3.1" })
@extension("x-porelo-contract", #{
    service: "review",
    contract: "Review",
    functions: #[
        #{ name: "read", mandatory: true, since: 0, calls: #["PullRequest", "PullRequestOf", "Comments"] },
        #{ name: "open", mandatory: false, since: 0, calls: #["OpenPullRequest"] },
        #{ name: "comment", mandatory: false, since: 0, calls: #["Post"] },
        #{ name: "thread-open", mandatory: false, since: 0, calls: #["Post"] },
        #{ name: "thread-resolve", mandatory: false, since: 0, calls: #["Resolve"] },
        #{ name: "approve", mandatory: false, since: 0, calls: #["Approve"] },
        #{ name: "merge", mandatory: false, since: 0, calls: #["Merge"] },
        #{ name: "account", mandatory: false, since: 0, calls: #["Account"] },
        #{ name: "sign-in", mandatory: false, since: 0, calls: #["SignIn"] },
        #{ name: "list", mandatory: false, since: 0, calls: #["PullRequests"] },
        #{ name: "close", mandatory: false, since: 0, calls: #["Close"] },
        #{ name: "fork", mandatory: false, since: 0, calls: #["Fork"] },
    ],
})
namespace Porelo.Review;

/** What every call of this contract may answer instead. */
alias Errors =
    | Common.InvalidParameter
    | Common.MethodNotFound
    | Common.Failed
    | RateLimited
    | CredentialRefused
    | NoAccount
    | NoSuchPullRequest
    | NoSuchThread
    | NoSuchRepository
    | Unreachable
    | WriteOutcomeUnknown
    | NotSupported
    | HeadMoved
    | NotInProfile;

/**
 * How a sign-in reaches the forge: by a code shown on the person's machine, or through the browser.
 *
 * One of `device`, `browser`.
 */
enum SignInKind {
    device,
    browser,
}

/** The request of SignIn. */
model SignInRequest {
    api: string;
    clientId?: string;
}

/** The answer of SignIn. */
model SignInAnswer {
    kind: SignInKind;
    authorizationUrl: string;
    tokenUrl: string;
    clientId?: string;
    scopes: string;
}

/**
 * How the instance grants a token to a person's sign-in; optional function sign-in. It is asked before any token
 * exists,
 * so it takes none. kind is device (a code shown on the person's machine and typed in any browser, RFC 8628) or browser
 * (the browser is sent to the forge and comes back to the machine's loopback). authorizationUrl is the device
 * authorization address or the browser authorization address, tokenUrl the address where the grant becomes a token and
 * a
 * token is renewed, scopes those the services need, separated by spaces. clientId is the client's public id: an adapter
 * answers the clientId it was given, which Porelo reads from the person's settings for the instance; given none, an
 * adapter that ships a client of its own for that instance answers it, and any other answers none. A client secret
 * never crosses.
 * authorizationUrl and tokenUrl lie at the instance's own host (over its scheme, and its port where it names one);
 * Porelo
 * refuses a grant that sends the person elsewhere.
 */
@post
@route("/Review/SignIn")
@extension("x-porelo-function", "sign-in")
op SignIn(@body request: SignInRequest): SignInAnswer | Errors;

/** The request of Account. */
model AccountRequest {
    api: string;
    token: string;
}

/** The answer of Account. */
model AccountAnswer {
    id: string;
    login: string;
}

/**
 * The account the lent token stands for at the instance. Optional function account, called only when described.
 * A token the forge takes but shows no account for, such as an app's installation token, is answered NoAccount.
 */
@post
@route("/Review/Account")
@extension("x-porelo-function", "account")
op Account(@body request: AccountRequest): AccountAnswer | Errors;

/**
 * How a pull request stands.
 *
 * One of `open`, `merged`, `closed`.
 */
enum PullRequestState {
    open,
    merged,
    closed,
}

/** The request of PullRequest. */
model PullRequestRequest {
    api: string;
    token: string;
    url: string;
}

/** The answer of PullRequest. */
model PullRequestAnswer {
    repository: string;
    head: string;
    base: string;
    mergeBase: string;
    state: PullRequestState;
    approved: boolean;
    mergeCommit?: string;
    mergedHead?: string;
    decidedAt?: string;
    account?: ForgeAccount;
    author?: string;
    authorId?: string;
    branch?: string;
    sourceOwner?: string;
    baseBranch?: string;
    openedAt?: string;
    /** The pull request's number, as PullRequestRow has it; absent from an adapter that serves an older minor. */
    number?: int64;
}

/**
 * A pull request's facts, by its review address. head is the commit reviewed, for a merged one the head that merged;
 * base the base branch's commit and mergeBase the merge base of the two, each a full commit id. mergeCommit and
 * mergedHead (the branch the merge commit went onto) are given exactly when merged. decidedAt is when the forge
 * merged or closed it, an RFC 3339 time in UTC ending in Z (the forge's merged_at for merged, its closed_at for
 * closed), given exactly when merged or closed. approved is the forge's observed verdict at head, read only, never
 * one this adapter reaches. repository is the review address of the repository the head is read from, at api's scheme
 * and port. account is the forge account the given token stands for (for GitHub what GET /user answers), absent only
 * when the forge does not say. The opening fields are absent only where the forge does not say: author the login of
 * the account
 * that opened it, authorId that account's id at the forge (for GitHub and Forgejo its numeric id as a decimal string),
 * branch the head branch's name, sourceOwner the owner of the repository the head branch lies in (absent in a list
 * row whose fork is gone; PullRequest of such a pull request answers Failed), baseBranch the base branch's name,
 * openedAt when it was opened, an RFC 3339 time in UTC ending in Z.
 */
@post
@route("/Review/PullRequest")
@extension("x-porelo-function", "read")
op PullRequest(@body request: PullRequestRequest): PullRequestAnswer | Errors;

/**
 * An account at the forge, bounded as review profile 2 bounds porelo/forgeAccountId and porelo/forgeAccountName:
 * id is the forge's id of the account, which a renamed account keeps, 1 to 64 characters (for GitHub its numeric id
 * as a decimal string); login its name as shown, 1 to 256 characters. Neither holds a control character.
 */
model ForgeAccount {
    id: string;
    login: string;
}

/** The request of PullRequestOf. */
model PullRequestOfRequest {
    api: string;
    token: string;
    upstream: string;
    branch: string;
    from?: string;
}

/** The answer of PullRequestOf. */
model PullRequestOfAnswer {
    url?: string;
    /** The pull request's number; absent where url is absent, and from an adapter that serves an older minor. */
    number?: int64;
}

/**
 * The open pull request into the repository upstream names, as the project file names it, from a branch of the
 * repository the account from owns; from absent, a branch of upstream itself. It matches the owner and the branch
 * together, never the branch alone. Absent when none is open. Read only: it opens none.
 */
@post
@route("/Review/PullRequestOf")
@extension("x-porelo-function", "read")
op PullRequestOf(@body request: PullRequestOfRequest): PullRequestOfAnswer | Errors;

/** The request of OpenPullRequest. */
model OpenPullRequestRequest {
    api: string;
    token: string;
    upstream: string;
    branch: string;
    title?: string;
    from?: string;
    body?: string;
}

/** The answer of OpenPullRequest. */
model OpenPullRequestAnswer {
    url: string;
    opened: boolean;
    /** The pull request's number, opened now or found open; absent from an adapter that serves an older minor. */
    number?: int64;
}

/**
 * Opens a pull request into the default branch of the repository upstream names, from a branch of the repository
 * the account from owns (its fork of upstream; absent, upstream itself), or answers the one already open from that
 * owner's branch, matched by owner and branch together, never by the branch alone: url is its https address, opened
 * whether this call opened it. Absent, the title is the subject of the branch's newest commit. body is its
 * description, absent for none; it passes the text rules of Post's messages: UTF-8, at most 65,536 characters
 * (Unicode scalar values). A call cut off after the forge opened it finds it open the next time.
 */
@post
@route("/Review/OpenPullRequest")
@extension("x-porelo-function", "open")
op OpenPullRequest(@body request: OpenPullRequestRequest): OpenPullRequestAnswer | Errors;

/** The request of Comments. */
model CommentsRequest {
    api: string;
    token: string;
    url: string;
    cursor?: string;
}

/** The answer of Comments. */
model CommentsAnswer {
    document: string;
    cursor?: string;
}

/**
 * One page of a pull request's whole conversation: document is one profile 2 document of porelo/documentKind page,
 * which states its own completeness, at most 100 results and 1 MiB. cursor is absent for the first page; the answer's
 * cursor is absent after the last one. Every item of a thread whose lines changed since it was written carries
 * porelo/outdated and, in porelo/originalRevisionId, the commit it was written against; its lines and its side are
 * those it was written on.
 */
@post
@route("/Review/Comments")
@extension("x-porelo-function", "read")
op Comments(@body request: CommentsRequest): CommentsAnswer | Errors;

/** The request of Post. */
model PostRequest {
    api: string;
    token: string;
    url: string;
    document: string;
    opens: boolean;
}

/** The answer of Post. */
model PostAnswer {
    thread: string;
}

/**
 * Writes one released result: document is one profile 2 submission of exactly one result. opens says which function
 * the call needs: true, a new thread (thread-open); false, an answer in a thread (comment). An adapter that does not
 * serve that function answers NotSupported with it, before any request. A document that disagrees with opens (a result
 * naming porelo/replyTo with opens true, or none with opens false) is refused NotInProfile naming that field, before
 * any request; Porelo never sends one. The document is UTF-8 and at most 1 MiB as a whole, and each message it
 * carries holds at most 65,536 characters (Unicode scalar values). thread is the thread answered, or the id of
 * the new thread's root. A thread id is the forge's native id as a decimal string; for GitHub its root comment's REST
 * id.
 */
@post
@route("/Review/Post")
@extension("x-porelo-function", "comment")
op Post(@body request: PostRequest): PostAnswer | Errors;

/** The request of Resolve. */
model ResolveRequest {
    api: string;
    token: string;
    url: string;
    thread: string;
}

/** The answer of Resolve. */
model ResolveAnswer {}

/**
 * Marks one thread of the pull request resolved, as the account the token stands for. thread is the thread's id as
 * Comments and Post give it. A thread the forge already shows resolved is answered as done, so a second call for
 * the same thread changes nothing. A thread the pull request does not hold is NoSuchThread.
 */
@post
@route("/Review/Resolve")
@extension("x-porelo-function", "thread-resolve")
op Resolve(@body request: ResolveRequest): { @body answer: ResolveAnswer } | Errors;

/** The request of Approve. */
model ApproveRequest {
    api: string;
    token: string;
    url: string;
    head: string;
}

/** The answer of Approve. */
model ApproveAnswer {}

/**
 * Approves the pull request at head, as the account the token stands for; head is the full commit id approved, and a
 * pull request whose head has moved is HeadMoved, approving nothing. An approval already given at head is done.
 */
@post
@route("/Review/Approve")
@extension("x-porelo-function", "approve")
op Approve(@body request: ApproveRequest): { @body answer: ApproveAnswer } | Errors;

/** The request of Merge. */
model MergeRequest {
    api: string;
    token: string;
    url: string;
    head: string;
}

/** The answer of Merge. */
model MergeAnswer {
    mergeCommit: string;
}

/**
 * Merges the pull request at head into its base, as the forge's default merge does, as the account the token stands
 * for; a pull request whose head has moved is HeadMoved, merging nothing. mergeCommit is the commit the base points at
 * after it; a pull request already merged at head answers its merge commit.
 */
@post
@route("/Review/Merge")
@extension("x-porelo-function", "merge")
op Merge(@body request: MergeRequest): MergeAnswer | Errors;

/** The request of PullRequests. */
model PullRequestsRequest {
    api: string;
    token: string;
    upstream: string;
    state: PullRequestState;
    author?: string;
    cursor?: string;
}

/** The answer of PullRequests. */
model PullRequestsAnswer {
    pullRequests: PullRequestRow[];
    cursor?: string;
}

/**
 * One page of a repository's pull requests in one state, newest first; author absent lists every author's. Optional
 * function list. cursor is absent for the first page; the answer's cursor is absent after the last one.
 */
@post
@route("/Review/PullRequests")
@extension("x-porelo-function", "list")
op PullRequests(@body request: PullRequestsRequest): PullRequestsAnswer | Errors;

/**
 * url is https, or http at exactly the scheme, host and port of an api that is itself http on the loopback (127.0.0.1,
 * [::1] or localhost, with a port); an https api never accepts an http url, and an http api elsewhere is refused before
 * any call. head is the full commit id of the pull request's head. author, authorId, branch, sourceOwner, baseBranch
 * and
 * openedAt are as PullRequest answers them, absent only where the forge does not say.
 */
model PullRequestRow {
    url: string;
    number: int64;
    title: string;
    head: string;
    state: PullRequestState;
    author?: string;
    authorId?: string;
    branch?: string;
    sourceOwner?: string;
    baseBranch?: string;
    openedAt?: string;
}

/** The request of Close. */
model CloseRequest {
    api: string;
    token: string;
    url: string;
    comment?: string;
}

/** The answer of Close. */
model CloseAnswer {}

/**
 * Closes a pull request without merging it; optional function close. comment, when given, is posted on the pull
 * request as the token's account before it is closed; it passes the text rules of Post's messages: UTF-8, at most
 * 65,536 characters (Unicode scalar values). One already closed or merged is done and gets no comment. A call made
 * again after WriteOutcomeUnknown posts
 * no second comment: the adapter skips one its account already posted there with the same text. A lost answer,
 * whether to the comment or to the close after it, is WriteOutcomeUnknown, and Porelo reads the pull request before it
 * closes it again.
 */
@post
@route("/Review/Close")
@extension("x-porelo-function", "close")
op Close(@body request: CloseRequest): { @body answer: CloseAnswer } | Errors;

/** The request of Fork. */
model ForkRequest {
    api: string;
    token: string;
    upstream: string;
}

/** The answer of Fork. */
model ForkAnswer {
    repository: string;
    forked: boolean;
}

/**
 * Forks the repository upstream names into the account the token stands for, or answers the fork already there;
 * optional function fork. repository is the fork's https address, forked whether this call made it. GitHub answers a
 * fork before its contents are there; the adapter waits until its default branch reads or answers Failed. A lost
 * answer is WriteOutcomeUnknown.
 */
@post
@route("/Review/Fork")
@extension("x-porelo-function", "fork")
op Fork(@body request: ForkRequest): ForkAnswer | Errors;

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

/** The forge took the token but shows no account for it. */
@error
@extension("x-porelo-kind", "unknown")
model NoAccount {
    @statusCode _: 404;
    error: "NoAccount";
    parameters: {};
}

/** The forge knows no pull request at that address, or the token may not see it. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchPullRequest {
    @statusCode _: 404;
    error: "NoSuchPullRequest";
    parameters: {};
}

/** A submission answers a thread the pull request does not hold. */
@error
@extension("x-porelo-kind", "unknown")
model NoSuchThread {
    @statusCode _: 404;
    error: "NoSuchThread";
    parameters: {};
}

/** PullRequests or Fork names a repository the forge does not know, or the token may not see. */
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
 * A Post or Resolve was sent and no answer says whether it was written. Porelo never sends a Post again. It
 * sends a Resolve again only after the pull request's conversation, read anew, still shows the thread open.
 */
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

/** The pull request's head is no longer the commit the call names; nothing was written. */
@error
@extension("x-porelo-kind", "conflict")
model HeadMoved {
    @statusCode _: 409;
    error: "HeadMoved";
    parameters: {
        head: string;
    };
}

/**
 * What the forge holds or was asked to write is something profile 2 cannot carry, such as a general or a file
 * comment; field names the first point of it.
 */
@error
@extension("x-porelo-kind", "invalid")
model NotInProfile {
    @statusCode _: 422;
    error: "NotInProfile";
    parameters: {
        field: string;
    };
}
