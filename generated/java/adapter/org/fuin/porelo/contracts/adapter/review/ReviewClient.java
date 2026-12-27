package org.fuin.porelo.contracts.adapter.review;

import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;

/**
 * Calls Review.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record ReviewClient(HttpClient http) {

    /**
     * The account the lent token stands for at the instance. Optional function account, called only
     * when described. A token the forge takes but shows no account for, such as an app's
     * installation token, is answered NoAccount.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public AccountAnswer account(final AccountRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.ACCOUNT, request, AccountAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }

    /**
     * Approves the pull request at head, as the account the token stands for; head is the full
     * commit id approved, and a pull request whose head has moved is HeadMoved, approving nothing.
     * An approval already given at head is done.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ApproveAnswer approve(final ApproveRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.APPROVE, request, ApproveAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }

    /**
     * Closes a pull request without merging it; optional function close. comment, when given, is
     * posted on the pull request as the token's account before it is closed; it passes the text
     * rules of Post's messages: UTF-8, at most 65,536 characters (Unicode scalar values). One
     * already closed or merged is done and gets no comment. A call made again after
     * WriteOutcomeUnknown posts no second comment: the adapter skips one its account already posted
     * there with the same text. A lost answer, whether to the comment or to the close after it, is
     * WriteOutcomeUnknown, and Porelo reads the pull request before it closes it again.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CloseAnswer close(final CloseRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.CLOSE, request, CloseAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }

    /**
     * One page of a pull request's whole conversation: document is one profile 2 document of
     * porelo/documentKind page, which states its own completeness, at most 100 results and 1 MiB.
     * cursor is absent for the first page; the answer's cursor is absent after the last one. Every
     * item of a thread whose lines changed since it was written carries porelo/outdated and, in
     * porelo/originalRevisionId, the commit it was written against; its lines and its side are
     * those it was written on.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CommentsAnswer comments(final CommentsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.COMMENTS, request, CommentsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }

    /**
     * Forks the repository upstream names into the account the token stands for, or answers the
     * fork already there; optional function fork. repository is the fork's https address, forked
     * whether this call made it. GitHub answers a fork before its contents are there; the adapter
     * waits until its default branch reads or answers Failed. A lost answer is WriteOutcomeUnknown.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ForkAnswer fork(final ForkRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.FORK, request, ForkAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }

    /**
     * Merges the pull request at head into its base, as the forge's default merge does, as the
     * account the token stands for; a pull request whose head has moved is HeadMoved, merging
     * nothing. mergeCommit is the commit the base points at after it; a pull request already merged
     * at head answers its merge commit.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public MergeAnswer merge(final MergeRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.MERGE, request, MergeAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }

    /**
     * Opens a pull request into the default branch of the repository upstream names, from a branch
     * of the repository the account from owns (its fork of upstream; absent, upstream itself), or
     * answers the one already open from that owner's branch, matched by owner and branch together,
     * never by the branch alone: url is its https address, opened whether this call opened it.
     * Absent, the title is the subject of the branch's newest commit. body is its description,
     * absent for none; it passes the text rules of Post's messages: UTF-8, at most 65,536
     * characters (Unicode scalar values). A call cut off after the forge opened it finds it open
     * the next time.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public OpenPullRequestAnswer openPullRequest(
            final OpenPullRequestRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.OPEN_PULL_REQUEST,
                            request,
                            OpenPullRequestAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }

    /**
     * Writes one released result: document is one profile 2 submission of exactly one result. opens
     * says which function the call needs: true, a new thread (thread-open); false, an answer in a
     * thread (comment). An adapter that does not serve that function answers NotSupported with it,
     * before any request. A document that disagrees with opens (a result naming porelo/replyTo with
     * opens true, or none with opens false) is refused NotInProfile naming that field, before any
     * request; Porelo never sends one. The document is UTF-8 and at most 1 MiB as a whole, and each
     * message it carries holds at most 65,536 characters (Unicode scalar values). thread is the
     * thread answered, or the id of the new thread's root. A thread id is the forge's native id as
     * a decimal string; for GitHub its root comment's REST id.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public PostAnswer post(final PostRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.POST, request, PostAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }

    /**
     * A pull request's facts, by its review address. head is the commit reviewed, for a merged one
     * the head that merged; base the base branch's commit and mergeBase the merge base of the two,
     * each a full commit id. mergeCommit and mergedHead (the branch the merge commit went onto) are
     * given exactly when merged. decidedAt is when the forge merged or closed it, an RFC 3339 time
     * in UTC ending in Z (the forge's merged_at for merged, its closed_at for closed), given
     * exactly when merged or closed. approved is the forge's observed verdict at head, read only,
     * never one this adapter reaches. repository is the review address of the repository the head
     * is read from, at api's scheme and port. account is the forge account the given token stands
     * for (for GitHub what GET /user answers), absent only when the forge does not say. The opening
     * fields are absent only where the forge does not say: author the login of the account that
     * opened it, authorId that account's id at the forge (for GitHub and Forgejo its numeric id as
     * a decimal string), branch the head branch's name, sourceOwner the owner of the repository the
     * head branch lies in (absent in a list row whose fork is gone; PullRequest of such a pull
     * request answers Failed), baseBranch the base branch's name, openedAt when it was opened, an
     * RFC 3339 time in UTC ending in Z.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public PullRequestAnswer pullRequest(final PullRequestRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.PULL_REQUEST, request, PullRequestAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }

    /**
     * The open pull request into the repository upstream names, as the project file names it, from
     * a branch of the repository the account from owns; from absent, a branch of upstream itself.
     * It matches the owner and the branch together, never the branch alone. Absent when none is
     * open. Read only: it opens none.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public PullRequestOfAnswer pullRequestOf(
            final PullRequestOfRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(Operation.PULL_REQUEST_OF, request, PullRequestOfAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }

    /**
     * One page of a repository's pull requests in one state, newest first; author absent lists
     * every author's. Optional function list. cursor is absent for the first page; the answer's
     * cursor is absent after the last one.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public PullRequestsAnswer pullRequests(final PullRequestsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.PULL_REQUESTS, request, PullRequestsAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }

    /**
     * Marks one thread of the pull request resolved, as the account the token stands for. thread is
     * the thread's id as Comments and Post give it. A thread the forge already shows resolved is
     * answered as done, so a second call for the same thread changes nothing. A thread the pull
     * request does not hold is NoSuchThread.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ResolveAnswer resolve(final ResolveRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.RESOLVE, request, ResolveAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }

    /**
     * How the instance grants a token to a person's sign-in; optional function sign-in. It is asked
     * before any token exists, so it takes none. kind is device (a code shown on the person's
     * machine and typed in any browser, RFC 8628) or browser (the browser is sent to the forge and
     * comes back to the machine's loopback). authorizationUrl is the device authorization address
     * or the browser authorization address, tokenUrl the address where the grant becomes a token
     * and a token is renewed, scopes those the services need, separated by spaces. clientId is the
     * client's public id: an adapter answers the clientId it was given, which Porelo reads from the
     * person's settings for the instance; given none, an adapter that ships a client of its own for
     * that instance answers it, and any other answers none. A client secret never crosses.
     * authorizationUrl and tokenUrl lie at the instance's own host (over its scheme, and its port
     * where it names one); Porelo refuses a grant that sends the person elsewhere.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public SignInAnswer signIn(final SignInRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.SIGN_IN, request, SignInAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw ReviewErrors.typed(ex);
        }
    }
}
