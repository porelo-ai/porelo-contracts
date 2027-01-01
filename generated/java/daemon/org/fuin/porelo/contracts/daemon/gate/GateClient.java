package org.fuin.porelo.contracts.daemon.gate;

import java.util.function.Predicate;
import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;
import org.jspecify.annotations.Nullable;

/**
 * Calls Gate.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record GateClient(HttpClient http) {

    /**
     * Every adapter on this machine with its describe, Porelo's built-in git first, and the
     * instances the readable project files name per service, so an interface can offer them when a
     * credential is stored. Reads no vault and asks no forge: a describe is the adapter's own
     * answer.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public AdaptersAnswer adapters(final AdaptersRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.ADAPTERS, request, AdaptersAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Brings a pending push to its target, PendingPush.target: into the checkout of 'default' its
     * task was started in, to the central forge, or to each source. An upstream the request names
     * wins over the target, and a branch it names over the target's; the starting branch gets the
     * work only when it is named. Into a checkout nothing leaves the machine: the answer holds
     * forwarded and branch, no pull request is opened, and the person pushes on. A branch checked
     * out there is refused as BranchCheckedOut. On the host's own forge approval opens or reuses a
     * pull request with the task's token, targeting the repository's default branch. If the API
     * refuses, Failed says the push happened and why the forge refused; the approval stays pending
     * for a retry.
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
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Reads the host's complete published arrival ledger directly, without sudo or a network
     * request. project and repository name the host forge's copies; repository casing is folded to
     * lowercase. A task's MCP endpoint holds project to the task's own project. Reads
     * /etc/porelo-host/organization/arrivals/&lt;project&gt;/&lt;repository&gt;.jsonl, at most 16
     * MiB, only as a regular root-owned file with root-owned directory ancestors, no symlinks, and
     * no group/other write permission on any component, as for published central state. Missing,
     * unreadable, unsafe, oversized or malformed data is cannot-say, never an empty history.
     * Historical judgements are returned unchanged; signatures are not verified again. These are
     * pre-receive judgements, not proof that the forge updated its refs.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ArrivalsAnswer arrivals(final ArrivalsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.ARRIVALS, request, ArrivalsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Begins a task's run at the pull request its start recorded as its place, in this daemon,
     * which keeps every task's current run: its head pinned, its whole conversation read and
     * checked, and what passed handed to the task's mailbox. A start that is not the daemon's own
     * asks this once the task's gate, recorded place and mailbox exist and before its agent runs,
     * so its agent's first look finds the conversation. run is the run's number at that place, head
     * the commit it is pinned to. A task whose recorded place is no pull request is
     * InvalidParameter("task"); the refusals are Start's: NoSuchPullRequest, UnknownForge,
     * NotTheTasksPush, PlaceUnreadable. Never offered on a task's socket.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public BeginRunAnswer beginRun(final BeginRunRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.BEGIN_RUN, request, BeginRunAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Opens a comment thread on lines of a waiting push, as the owner account. Kept with the push
     * and bound to the task container that pushed it, so a later task of the same name inherits no
     * thread. Never offered through MCP: a task answers in a thread through its mailbox.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CommentAnswer comment(final CommentRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.COMMENT, request, CommentAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Every comment and reply of a waiting push, as SARIF in Porelo's profile, one page at a time,
     * the oldest thread first. Each item names its producer by channel: the owner account, or a
     * task. The property `porelo/weaker` is there only with a task's item and only as `true`: that
     * task counts as weaker, as Task.weaker of TaskControl says. Absent, it says nothing.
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
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Tries one SSH identity without saving a credential or publishing work. Uses the existing
     * mirror; it never initializes or fetches one. source is AGENT (fingerprint or public key id)
     * or FILE (path).
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CredentialTryPushAnswer credentialTryPush(
            final CredentialTryPushRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.CREDENTIAL_TRY_PUSH,
                            request,
                            CredentialTryPushAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Decides one held item, if its content is still the one shown. release and refuse are for an
     * outgoing item, pass and dismiss for an incoming one; another is InvalidParameter. A refusal
     * carries no words for the task. The reply is empty; the item leaves HeldItems and Task.held. A
     * released item returns to HeldItems with undelivered when it did not arrive. The task's next
     * run is told nothing of a refuse of an item whose outcome is unknown: it reads at the place
     * whether the item stands there. Never offered through MCP.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public DecideItemAnswer decideItem(final DecideItemRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.DECIDE_ITEM, request, DecideItemAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Changes the text of one held outgoing comment or reply, if its content is still the one
     * shown. Only the text changes: path, side, lines, thread and suggestion stay. The item stays
     * held, and its new digest makes a release with the earlier one fail as DigestChanged;
     * undelivered stays until the item is released again or refused. The text is judged as the
     * task's own was: TextRefused names the rule and never the text, TooLarge the limit. An
     * incoming item, and a resolve, which has no text, is InvalidParameter. Refused as NoSuchItem,
     * DigestChanged, AlreadyDecided or Lapsed as DecideItem is; whatever refuses it, nothing is
     * changed. Never offered through MCP: the words that go out are the person's.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public EditItemAnswer editItem(final EditItemRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.EDIT_ITEM, request, EditItemAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * The file a held comment is on, whole on both sides, each read at the comment's path. A side
     * that cannot be shown says why, and the other is answered all the same. It answers for what
     * HeldItems lists, the released items that did not arrive included; a lapsed item is refused as
     * Lapsed, any other as AlreadyDecided, and an id the task never had as NoSuchItem. A reply and
     * a resolve have no file and are InvalidParameter naming id. A mirror that is missing or cannot
     * be read at all is PlaceUnreadable. Never offered through MCP.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HeldItemFileAnswer heldItemFile(final HeldItemFileRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.HELD_ITEM_FILE, request, HeldItemFileAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * The undecided held items and the released ones that did not arrive, oldest first, in pages.
     * Never offered through MCP: the decision is the owner account's. A cursor is refused as
     * CursorRefused.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HeldItemsAnswer heldItems(final HeldItemsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.HELD_ITEMS, request, HeldItemsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Clears pending work that was merged elsewhere and pushed, once the upstream's 'branch' holds
     * its commit - fetched with this machine's own credential. Not rejected, which it was not: it
     * went, just not through here. landed false changes nothing, and 'detail' says why: not on the
     * branch yet, the upstream not reachable, no upstream configured.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public LandedAnswer landed(final LandedRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.LANDED, request, LandedAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * What is waiting at a project's gate.
     *
     * <p>The gate methods take a project NAME rather than a task, because a gate belongs to a
     * project and one daemon serves every project the operator has.
     *
     * <p>A NAME and not a path: a client cannot see this machine's filesystem and has no path to
     * invent, and which project a call is about must not depend on a directory. The machine
     * resolves it, and prefers the file it verified - so a call and a task cannot end up reading
     * two different files.
     *
     * <p>Each of them also takes 'repository', because a gate belongs to ONE REPOSITORY of that
     * project: every repository has its own mirror, its own review branch and its own answer to
     * "what is waiting for review". Omitting it means the project's own repository - the one the
     * project file belongs to - which is the only default in this interface that is not Porelo
     * picking between equals. Project.repositories lists the names.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public PendingAnswer pending(final PendingRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.PENDING, request, PendingAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Pending work as a git bundle, for a person who merges it on their own computer - signed with
     * their own key - and pushes it: what is on the pending ref and on no branch in the mirror (the
     * whole history when the mirror has no branch; the commit alone when a branch already holds
     * it). Fetch it with 'git fetch &lt;file&gt; &lt;ref&gt;', &lt;ref&gt; being the one
     * PendingPush.fetch names. Refused as BundleTooLarge above the limit, rather than sent: a reply
     * is one message. The limit is that of SignedMergePrepare: 6242304 bytes, whose base64 fits one
     * message of 8 MiB.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public PendingBundleAnswer pendingBundle(
            final PendingBundleRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(Operation.PENDING_BUNDLE, request, PendingBundleAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Reads open reviews the daemon account's person token can see in this project's carried
     * repositories. Uses the person's credential at the host's forge (need review: read), whose
     * instance comes from git_port in the checked root-owned forge settings. Takes an unplaced
     * carried project once before reading, checking its signed project file as a start does.
     * Missing mirror heads are fetched from their loopback copies into the reader's own state
     * store. The person token reaches git only in its environment; redirects stay off and the gate
     * mirror is never written. Every page of every carried repository is read, each asked with the
     * cursor the one before gave, until a page gives none; a list past 100 pages is refused. The
     * forge is asked through its adapter on the loopback. A bound is a refusal, never a truncated
     * successful list. Each git maker query has a 10-second deadline and a 64 KiB output limit. A
     * review fetch is shallow, with 20 seconds per git command. refused, present only when a
     * repository was refused, names each; the other repositories still answer. A reply fits one
     * message: when the rows do not, pullRequests and ended hold their first rows, paged says how
     * many there are, and PullRequestsPage gives the rest of this same reading. Absent when every
     * row is here.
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
            throw GateErrors.typed(ex);
        }
    }

    /**
     * The rest of a PullRequests reading or a WatchPullRequests snapshot that did not fit its
     * reply, page by page: positions run through pullRequests and then ended, so putting the pages
     * after the first reply gives each list whole, in its order, every row once. Each page fits one
     * message.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public PullRequestsPageAnswer pullRequestsPage(
            final PullRequestsPageRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.PULL_REQUESTS_PAGE,
                            request,
                            PullRequestsPageAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * The person's gathered release of approved host main, using the same flow as porelo host push.
     * Omitted or empty repositories select all from the person's checked push configuration, in
     * order. Finds the person's token for pushing at the central by need (git: push, holder person)
     * in this account's vault; refreshes the person's credential at the host's forge through the
     * existing checked sudo -n host issuer. Never prompts, reads a passphrase, opens askpass or
     * adds a privilege. On a stream, progress contains only repository and stage: reading, pushing,
     * pushed, up-to-date. Without one, only the final result is sent. The final reply lists
     * confirmed pushed and unchanged repositories separately. NothingToPush means every selected
     * main was already up to date. Stops on the first refusal. Error lists retain confirmed earlier
     * completions; later repositories were not attempted. CentralPushUncertain means a started
     * write may have completed: inspect before retry. A non-fast-forward brings central main to
     * local central/main for a task merge and approval. Each Git process has a ten-minute deadline;
     * streaming disconnect stops Git and later repositories. A one-shot caller may finish sending
     * while still reading; its request is bounded by those deadlines. Issuance and transfer hold
     * the account's forge-token lock, including against the CLI token issuer. No Git or issuer
     * text, URL, credential or credential fragment is returned. Never offered through MCP:
     * releasing to central is a person's judgment. The window offers this action; its button is a
     * client concern.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public PushToCentralAnswer pushToCentral(
            final PushToCentralRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(Operation.PUSH_TO_CENTRAL, request, PushToCentralAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * The person's gathered release of approved host main, using the same flow as porelo host push.
     * Omitted or empty repositories select all from the person's checked push configuration, in
     * order. Finds the person's token for pushing at the central by need (git: push, holder person)
     * in this account's vault; refreshes the person's credential at the host's forge through the
     * existing checked sudo -n host issuer. Never prompts, reads a passphrase, opens askpass or
     * adds a privilege. On a stream, progress contains only repository and stage: reading, pushing,
     * pushed, up-to-date. Without one, only the final result is sent. The final reply lists
     * confirmed pushed and unchanged repositories separately. NothingToPush means every selected
     * main was already up to date. Stops on the first refusal. Error lists retain confirmed earlier
     * completions; later repositories were not attempted. CentralPushUncertain means a started
     * write may have completed: inspect before retry. A non-fast-forward brings central main to
     * local central/main for a task merge and approval. Each Git process has a ten-minute deadline;
     * streaming disconnect stops Git and later repositories. A one-shot caller may finish sending
     * while still reading; its request is bounded by those deadlines. Issuance and transfer hold
     * the account's forge-token lock, including against the CLI token issuer. No Git or issuer
     * text, URL, credential or credential fragment is returned. Never offered through MCP:
     * releasing to central is a person's judgment. The window offers this action; its button is a
     * client concern.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable PushToCentralAnswer pushToCentral(
            final PushToCentralRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<PushToCentralAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<PushToCentralAnswer> last =
                    http.stream(
                            Operation.PUSH_TO_CENTRAL,
                            request,
                            PushToCentralAnswer::read,
                            limits,
                            more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Drops a pending push. The work stays in the mirror; only the request is gone.
     *
     * <p>The task the work came from is told in its inbox, with the person's words when 'reason'
     * gives them - an agent whose work silently vanished hands it over again. 'told' is false when
     * no task of that name has a mailbox here any more. 'force' discards a push the upstream
     * already has (PendingPush.alreadyUpstream); without it such a push is refused with
     * AlreadyUpstream and nothing is discarded. 'endUnkept' says, as a sentence for a person, that
     * the push was discarded but its end could not be kept for the task that pushed it; absent when
     * the end was kept or there was none to keep.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public RejectAnswer reject(final RejectRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REJECT, request, RejectAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Answers a thread of a waiting push, as the owner account; open or resolved, the thread keeps
     * its state.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReplyAnswer reply(final ReplyRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REPLY, request, ReplyAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Sets a thread of a waiting push resolved, or open again with reopen. Only the thread's state
     * changes: it clears no finding, changes no approval and approves nothing.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ResolveThreadAnswer resolveThread(
            final ResolveThreadRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(Operation.RESOLVE_THREAD, request, ResolveThreadAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * What a pending push contains, so it can be judged before it is forwarded.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReviewAnswer review(final ReviewRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REVIEW, request, ReviewAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * What is open at a place for one task, and the place's decision, read anew from the gate's
     * records and the forge's answer at each call; Porelo stores nothing for it and starts nothing.
     * Every time is UTC, RFC 3339, in whole seconds. Never offered through MCP. 'porelo review open
     * --json' answers the same. Refused as PlaceUnreadable, UnknownForge, NoPullRequest, for a pull
     * request address the forge does not know as NoSuchPullRequest, and as HeadNotInGate for a pull
     * request whose head the asking task's gate never forwarded; pullRequest or ownPullRequest
     * without task is InvalidParameter.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReviewOpenAnswer reviewOpen(final ReviewOpenRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REVIEW_OPEN, request, ReviewOpenAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * The rest of a Review that did not fit its reply, page by page, for the commit that Review
     * answered. Pages of files and commits are in Review's own order, so putting them together
     * gives the list Review would have given whole. Each page fits one message.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReviewPageAnswer reviewPage(final ReviewPageRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REVIEW_PAGE, request, ReviewPageAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * How much of a waiting push's review is still open, as the daemon counts it, for whoever
     * decides the push. Never offered through MCP. Refused only as NoSuchPush or MovedSinceReview.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReviewSummaryAnswer reviewSummary(
            final ReviewSummaryRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(Operation.REVIEW_SUMMARY, request, ReviewSummaryAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Makes the prepared merge of exactly the two commits shown, signs it with the key chosen
     * through the person's ssh-agent, checks the signature against that key alone and pushes it. It
     * never forces: a branch that is no longer at branchCommit is refused as BranchMoved, before
     * the merge is made or by the push. A commit, a branchCommit or a fingerprint that is not the
     * preparation's is refused as InvalidParameter. A key that waits for a touch is waited for
     * within a time limit of its own. The first call that names the preparation's own values uses
     * it up, whatever it answers, so of two at the same time one is answered PreparationGone.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public SignedMergeMakeAnswer signedMergeMake(
            final SignedMergeMakeRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.SIGNED_MERGE_MAKE,
                            request,
                            SignedMergeMakeAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Prepares, on the person's own computer, the merge of work another machine holds, to be signed
     * with a key that never leaves this one: fetches the branch with the person's own credential
     * for the repository, checks that the bundle holds exactly the commit named, tries the merge
     * and answers what it would be. Nothing is signed, pushed or written outside the daemon's own
     * state. Nothing the bundle brings is run: no hook, no filter and no driver its attributes
     * name. Where the person's organization names the project's repository, address must be it. A
     * repository that cannot be reached or read is refused as UpstreamUnreadable, and work the
     * branch already holds as AlreadyUpstream. A bundle or an answer that is too large is refused
     * whole as MergeTooLarge; a bundle may have 6242304 bytes, the limit of PendingBundle.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public SignedMergePrepareAnswer signedMergePrepare(
            final SignedMergePrepareRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.SIGNED_MERGE_PREPARE,
                            request,
                            SignedMergePrepareAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Whether a git commit carries a valid SSH signature by a signer its caller allows, for the
     * window to judge a commit before it pushes it. commit is the raw commit object, as `git
     * cat-file commit` prints it, base64 (base64url taken too), at most 1 MiB decoded; its gpgsig
     * header holds the signature, and the signature is checked over the object without that header,
     * in SSH namespace "git", the only one a commit is signed in. allowedSigners are the lines of
     * an allowed-signers file (`&lt;principal&gt; ssh-ed25519 &lt;key&gt;` and the forms ssh-keygen
     * reads), at most 1000. The daemon reads no repository and no file of the person's: what it
     * judges is what the caller sent. A commit that is no base64 or too large, or allowed signers
     * beyond the bound, answer InvalidParameter. A verifier that does not run or answer in time is
     * CheckImpossible(verifierFailed): nothing is known then, never a refusal. A window whose
     * daemon answers MethodNotFound refuses the push rather than push unchecked.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public VerifyCommitSignatureAnswer verifyCommitSignature(
            final VerifyCommitSignatureRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.VERIFY_COMMIT_SIGNATURE,
                            request,
                            VerifyCommitSignatureAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Without a stream, one snapshot as PullRequests. On a stream, an initial snapshot (including
     * empty), then changed snapshots, polling five seconds after each completed round; rounds never
     * overlap. Takes the project once before the first round, never on subsequent rounds.
     * pullRequests is the whole current open list. ended contains each previously observed review
     * that was explicitly confirmed merged or closed, once per transition. Its terminal event ends
     * that row, not this watch. Reviews opened and ended entirely between polls need not be
     * observed. Absence alone, HTTP failure, lost access and missing maker objects never mean
     * closed. A refused repository's earlier rows are kept, neither open nor ended, until it
     * answers again; a named error ends the stream, and the client must treat its retained rows as
     * stale and ask again. The stream ends only on a named error of this method's own;
     * PullRequestsReadingGone is only ever an answer to PullRequestsPage. A snapshot that does not
     * fit one message carries its first rows and paged, as PullRequests does: it is a reading of
     * its own, kept as PullRequests readings are, whose rest PullRequestsPage gives while the watch
     * goes on. A snapshot that fits carries no paged. A newer snapshot's reading may take an older
     * one's place, so a client still paging an older snapshot drops it for the newer. None of
     * PullRequests, PullRequestsPage and this method is offered to tasks through MCP: each spends
     * or hands out what the person's forge identity read.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public WatchPullRequestsAnswer watchPullRequests(
            final WatchPullRequestsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.WATCH_PULL_REQUESTS,
                            request,
                            WatchPullRequestsAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }

    /**
     * Without a stream, one snapshot as PullRequests. On a stream, an initial snapshot (including
     * empty), then changed snapshots, polling five seconds after each completed round; rounds never
     * overlap. Takes the project once before the first round, never on subsequent rounds.
     * pullRequests is the whole current open list. ended contains each previously observed review
     * that was explicitly confirmed merged or closed, once per transition. Its terminal event ends
     * that row, not this watch. Reviews opened and ended entirely between polls need not be
     * observed. Absence alone, HTTP failure, lost access and missing maker objects never mean
     * closed. A refused repository's earlier rows are kept, neither open nor ended, until it
     * answers again; a named error ends the stream, and the client must treat its retained rows as
     * stale and ask again. The stream ends only on a named error of this method's own;
     * PullRequestsReadingGone is only ever an answer to PullRequestsPage. A snapshot that does not
     * fit one message carries its first rows and paged, as PullRequests does: it is a reading of
     * its own, kept as PullRequests readings are, whose rest PullRequestsPage gives while the watch
     * goes on. A snapshot that fits carries no paged. A newer snapshot's reading may take an older
     * one's place, so a client still paging an older snapshot drops it for the newer. None of
     * PullRequests, PullRequestsPage and this method is offered to tasks through MCP: each spends
     * or hands out what the person's forge identity read.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable WatchPullRequestsAnswer watchPullRequests(
            final WatchPullRequestsRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<WatchPullRequestsAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<WatchPullRequestsAnswer> last =
                    http.stream(
                            Operation.WATCH_PULL_REQUESTS,
                            request,
                            WatchPullRequestsAnswer::read,
                            limits,
                            more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw GateErrors.typed(ex);
        }
    }
}
