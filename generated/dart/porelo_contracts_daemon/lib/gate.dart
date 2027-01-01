/// The contract Gate 1.9.
///
/// The review of what tasks pushed, and the way of approved work into its checkout or to its forge.
library;

import 'package:porelo_contracts_wire/wire.dart';

import 'common.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart'
    show
        CheckImpossibleReason,
        CredentialHolder,
        CredentialInstance,
        GatePush,
        HostKey,
        Need,
        Place,
        PlaceUnreadableReason,
        SourcePush,
        SourcePushState,
        WorkPullRequest,
        WorkTarget,
        WorkTargetKind;

/// The contract's name, version, calls and errors.
abstract final class GateContract {
  static const name = 'Gate';
  static const major = 1, minor = 9;

  static const calls = [
    ContractCall('Adapters', '/Gate/Adapters'),
    ContractCall('Approve', '/Gate/Approve'),
    ContractCall('Arrivals', '/Gate/Arrivals'),
    ContractCall('BeginRun', '/Gate/BeginRun'),
    ContractCall('Comment', '/Gate/Comment'),
    ContractCall('Comments', '/Gate/Comments'),
    ContractCall('CredentialTryPush', '/Gate/CredentialTryPush'),
    ContractCall('DecideItem', '/Gate/DecideItem'),
    ContractCall('EditItem', '/Gate/EditItem'),
    ContractCall('HeldItemFile', '/Gate/HeldItemFile'),
    ContractCall('HeldItems', '/Gate/HeldItems'),
    ContractCall('Landed', '/Gate/Landed'),
    ContractCall('Pending', '/Gate/Pending'),
    ContractCall('PendingBundle', '/Gate/PendingBundle'),
    ContractCall('PullRequests', '/Gate/PullRequests'),
    ContractCall('PullRequestsPage', '/Gate/PullRequestsPage'),
    ContractCall('PushToCentral', '/Gate/PushToCentral', streams: Streams.asked),
    ContractCall('Reject', '/Gate/Reject'),
    ContractCall('Reply', '/Gate/Reply'),
    ContractCall('ResolveThread', '/Gate/ResolveThread'),
    ContractCall('Review', '/Gate/Review'),
    ContractCall('ReviewOpen', '/Gate/ReviewOpen'),
    ContractCall('ReviewPage', '/Gate/ReviewPage'),
    ContractCall('ReviewSummary', '/Gate/ReviewSummary'),
    ContractCall('SignedMergeMake', '/Gate/SignedMergeMake'),
    ContractCall('SignedMergePrepare', '/Gate/SignedMergePrepare'),
    ContractCall('VerifyCommitSignature', '/Gate/VerifyCommitSignature'),
    ContractCall('WatchPullRequests', '/Gate/WatchPullRequests', streams: Streams.asked),
  ];

  static const errors = [
    ListedError('AlreadyDecided', 409),
    ListedError('AlreadyUpstream', 409),
    ListedError('AnchorOutsideBlob', 422),
    ListedError('BranchCheckedOut', 409),
    ListedError('BranchExists', 409),
    ListedError('BranchMoved', 409),
    ListedError('BranchRefused', 422),
    ListedError('BranchRequired', 422),
    ListedError('BundleTooLarge', 403),
    ListedError('CentralPushRefused', 403),
    ListedError('CentralPushUncertain', 500),
    ListedError('CentralTokenRefused', 403),
    ListedError('CentralVaultShut', 503),
    ListedError('CheckImpossible', 503),
    ListedError('CommitNotNamed', 422),
    ListedError('CommitSignatureRefused', 403),
    ListedError('CursorRefused', 422),
    ListedError('DigestChanged', 409),
    ListedError('EcosystemsNotListed', 500),
    ListedError('Failed', 500),
    ListedError('FileNameRefused', 422),
    ListedError('FirstStartRefused', 403),
    ListedError('FixOutsideAnchor', 422),
    ListedError('HeadNotInGate', 409),
    ListedError('HostPullRequestsRefused', 403),
    ListedError('HostPushRefused', 403),
    ListedError('HostPushTokenUnavailable', 503),
    ListedError('IdReused', 409),
    ListedError('InvalidParameter', 422),
    ListedError('Lapsed', 409),
    ListedError('MergeConflict', 409),
    ListedError('MergeCredentialMissing', 409),
    ListedError('MergePushRefused', 403),
    ListedError('MergeTooLarge', 409),
    ListedError('MethodNotFound', 404),
    ListedError('MissingCentralToken', 409),
    ListedError('MissingHostForgeToken', 409),
    ListedError('MovedSinceReview', 409),
    ListedError('NewerPushWaits', 409),
    ListedError('NoAuthor', 409),
    ListedError('NoConversation', 404),
    ListedError('NoPullRequest', 404),
    ListedError('NoSigningKey', 409),
    ListedError('NoSuchDestination', 404),
    ListedError('NoSuchItem', 404),
    ListedError('NoSuchLog', 404),
    ListedError('NoSuchProject', 404),
    ListedError('NoSuchPullRequest', 404),
    ListedError('NoSuchPush', 404),
    ListedError('NoSuchTask', 404),
    ListedError('NoSuchThread', 404),
    ListedError('NotAPicture', 422),
    ListedError('NotARegularFile', 422),
    ListedError('NotAllowed', 403),
    ListedError('NotItsOwn', 403),
    ListedError('NotTheProjectsRepository', 403),
    ListedError('NotTheTasksPush', 403),
    ListedError('NothingToPush', 409),
    ListedError('OldSideFix', 422),
    ListedError('PictureTooLarge', 422),
    ListedError('PlaceUnreadable', 503),
    ListedError('PreparationGone', 404),
    ListedError('ProjectNotItsOwn', 403),
    ListedError('ProjectRequired', 422),
    ListedError('PullRequestsReadingGone', 404),
    ListedError('PushRefused', 403),
    ListedError('PushTooLarge', 403),
    ListedError('ReviewTooLarge', 403),
    ListedError('SigningFailed', 500),
    ListedError('SourcePushRefused', 403),
    ListedError('StreamRequired', 422),
    ListedError('TextRefused', 422),
    ListedError('TooLarge', 422),
    ListedError('UnknownForge', 404),
    ListedError('UnknownHostKey', 409),
    ListedError('UpstreamUnreadable', 503),
    ListedError('VaultLocked', 503),
  ];
}

/// Calls Gate. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class GateClient {
  GateClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// Every adapter on this machine with its describe, Porelo's built-in git first, and the instances the readable
  /// project files name per service, so an interface can offer them when a credential is stored. Reads no vault and
  /// asks no forge: a describe is the adapter's own answer.
  Future<AdaptersAnswer> adapters(AdaptersRequest request) =>
      _caller.once(GateContract.name, 'Adapters', request.toJson(), AdaptersAnswer.fromJson);

  /// Brings a pending push to its target, PendingPush.target: into the checkout of 'default' its task was started in,
  /// to the central forge, or to each source. An upstream the request names wins over the target, and a branch it names
  /// over the target's; the starting branch gets the work only when it is named. Into a checkout nothing leaves the
  /// machine: the answer holds forwarded and branch, no pull request is opened, and the person pushes on. A branch
  /// checked out there is refused as BranchCheckedOut. On the host's own forge approval opens or reuses a pull request
  /// with the task's token, targeting the repository's default branch. If the API refuses, Failed says the push
  /// happened and why the forge refused; the approval stays pending for a retry.
  Future<ApproveAnswer> approve(ApproveRequest request) =>
      _caller.once(GateContract.name, 'Approve', request.toJson(), ApproveAnswer.fromJson);

  /// Reads the host's complete published arrival ledger directly, without sudo or a network request. project and
  /// repository name the host forge's copies; repository casing is folded to lowercase. A task's MCP endpoint holds
  /// project to the task's own project. Reads /etc/porelo-host/organization/arrivals/<project>/<repository>.jsonl, at
  /// most 16 MiB, only as a regular root-owned file with root-owned directory ancestors, no symlinks, and no
  /// group/other write permission on any component, as for published central state. Missing, unreadable, unsafe,
  /// oversized or malformed data is cannot-say, never an empty history. Historical judgements are returned unchanged;
  /// signatures are not verified again. These are pre-receive judgements, not proof that the forge updated its refs.
  Future<ArrivalsAnswer> arrivals(ArrivalsRequest request) =>
      _caller.once(GateContract.name, 'Arrivals', request.toJson(), ArrivalsAnswer.fromJson);

  /// Begins a task's run at the pull request its start recorded as its place, in this daemon, which keeps every task's
  /// current run: its head pinned, its whole conversation read and checked, and what passed handed to the task's
  /// mailbox. A start that is not the daemon's own asks this once the task's gate, recorded place and mailbox exist and
  /// before its agent runs, so its agent's first look finds the conversation. run is the run's number at that place,
  /// head the commit it is pinned to. A task whose recorded place is no pull request is InvalidParameter("task"); the
  /// refusals are Start's: NoSuchPullRequest, UnknownForge, NotTheTasksPush, PlaceUnreadable. Never offered on a task's
  /// socket.
  Future<BeginRunAnswer> beginRun(BeginRunRequest request) =>
      _caller.once(GateContract.name, 'BeginRun', request.toJson(), BeginRunAnswer.fromJson);

  /// Opens a comment thread on lines of a waiting push, as the owner account. Kept with the push and bound to the task
  /// container that pushed it, so a later task of the same name inherits no thread. Never offered through MCP: a task
  /// answers in a thread through its mailbox.
  Future<CommentAnswer> comment(CommentRequest request) =>
      _caller.once(GateContract.name, 'Comment', request.toJson(), CommentAnswer.fromJson);

  /// Every comment and reply of a waiting push, as SARIF in Porelo's profile, one page at a time, the oldest thread
  /// first. Each item names its producer by channel: the owner account, or a task. The property `porelo/weaker` is
  /// there only with a task's item and only as `true`: that task counts as weaker, as Task.weaker of TaskControl says.
  /// Absent, it says nothing.
  Future<CommentsAnswer> comments(CommentsRequest request) =>
      _caller.once(GateContract.name, 'Comments', request.toJson(), CommentsAnswer.fromJson);

  /// Tries one SSH identity without saving a credential or publishing work. Uses the existing mirror; it never
  /// initializes or fetches one. source is AGENT (fingerprint or public key id) or FILE (path).
  Future<CredentialTryPushAnswer> credentialTryPush(CredentialTryPushRequest request) =>
      _caller.once(GateContract.name, 'CredentialTryPush', request.toJson(), CredentialTryPushAnswer.fromJson);

  /// Decides one held item, if its content is still the one shown. release and refuse are for an outgoing item, pass
  /// and dismiss for an incoming one; another is InvalidParameter. A refusal carries no words for the task. The reply
  /// is empty; the item leaves HeldItems and Task.held. A released item returns to HeldItems with undelivered when it
  /// did not arrive. The task's next run is told nothing of a refuse of an item whose outcome is unknown: it reads at
  /// the place whether the item stands there. Never offered through MCP.
  Future<DecideItemAnswer> decideItem(DecideItemRequest request) =>
      _caller.once(GateContract.name, 'DecideItem', request.toJson(), DecideItemAnswer.fromJson);

  /// Changes the text of one held outgoing comment or reply, if its content is still the one shown. Only the text
  /// changes: path, side, lines, thread and suggestion stay. The item stays held, and its new digest makes a release
  /// with the earlier one fail as DigestChanged; undelivered stays until the item is released again or refused. The
  /// text is judged as the task's own was: TextRefused names the rule and never the text, TooLarge the limit. An
  /// incoming item, and a resolve, which has no text, is InvalidParameter. Refused as NoSuchItem, DigestChanged,
  /// AlreadyDecided or Lapsed as DecideItem is; whatever refuses it, nothing is changed. Never offered through MCP: the
  /// words that go out are the person's.
  Future<EditItemAnswer> editItem(EditItemRequest request) =>
      _caller.once(GateContract.name, 'EditItem', request.toJson(), EditItemAnswer.fromJson);

  /// The file a held comment is on, whole on both sides, each read at the comment's path. A side that cannot be shown
  /// says why, and the other is answered all the same. It answers for what HeldItems lists, the released items that did
  /// not arrive included; a lapsed item is refused as Lapsed, any other as AlreadyDecided, and an id the task never had
  /// as NoSuchItem. A reply and a resolve have no file and are InvalidParameter naming id. A mirror that is missing or
  /// cannot be read at all is PlaceUnreadable. Never offered through MCP.
  Future<HeldItemFileAnswer> heldItemFile(HeldItemFileRequest request) =>
      _caller.once(GateContract.name, 'HeldItemFile', request.toJson(), HeldItemFileAnswer.fromJson);

  /// The undecided held items and the released ones that did not arrive, oldest first, in pages. Never offered through
  /// MCP: the decision is the owner account's. A cursor is refused as CursorRefused.
  Future<HeldItemsAnswer> heldItems(HeldItemsRequest request) =>
      _caller.once(GateContract.name, 'HeldItems', request.toJson(), HeldItemsAnswer.fromJson);

  /// Clears pending work that was merged elsewhere and pushed, once the upstream's 'branch' holds its commit - fetched
  /// with this machine's own credential. Not rejected, which it was not: it went, just not through here. landed false
  /// changes nothing, and 'detail' says why: not on the branch yet, the upstream not reachable, no upstream configured.
  Future<LandedAnswer> landed(LandedRequest request) =>
      _caller.once(GateContract.name, 'Landed', request.toJson(), LandedAnswer.fromJson);

  /// What is waiting at a project's gate.
  ///
  /// The gate methods take a project NAME rather than a task, because a gate belongs to a project and one daemon serves
  /// every project the operator has.
  ///
  /// A NAME and not a path: a client cannot see this machine's filesystem and has no path to invent, and which project
  /// a call is about must not depend on a directory. The machine resolves it, and prefers the file it verified - so a
  /// call and a task cannot end up reading two different files.
  ///
  /// Each of them also takes 'repository', because a gate belongs to ONE REPOSITORY of that project: every repository
  /// has its own mirror, its own review branch and its own answer to "what is waiting for review". Omitting it means
  /// the project's own repository - the one the project file belongs to - which is the only default in this interface
  /// that is not Porelo picking between equals. Project.repositories lists the names.
  Future<PendingAnswer> pending(PendingRequest request) =>
      _caller.once(GateContract.name, 'Pending', request.toJson(), PendingAnswer.fromJson);

  /// Pending work as a git bundle, for a person who merges it on their own computer - signed with their own key - and
  /// pushes it: what is on the pending ref and on no branch in the mirror (the whole history when the mirror has no
  /// branch; the commit alone when a branch already holds it). Fetch it with 'git fetch <file> <ref>', <ref> being the
  /// one PendingPush.fetch names. Refused as BundleTooLarge above the limit, rather than sent: a reply is one message.
  /// The limit is that of SignedMergePrepare: 6242304 bytes, whose base64 fits one message of 8 MiB.
  Future<PendingBundleAnswer> pendingBundle(PendingBundleRequest request) =>
      _caller.once(GateContract.name, 'PendingBundle', request.toJson(), PendingBundleAnswer.fromJson);

  /// Reads open reviews the daemon account's person token can see in this project's carried repositories. Uses the
  /// person's credential at the host's forge (need review: read), whose instance comes from git_port in the checked
  /// root-owned forge settings. Takes an unplaced carried project once before reading, checking its signed project file
  /// as a start does. Missing mirror heads are fetched from their loopback copies into the reader's own state store.
  /// The person token reaches git only in its environment; redirects stay off and the gate mirror is never written.
  /// Every page of every carried repository is read, each asked with the cursor the one before gave, until a page gives
  /// none; a list past 100 pages is refused. The forge is asked through its adapter on the loopback. A bound is a
  /// refusal, never a truncated successful list. Each git maker query has a 10-second deadline and a 64 KiB output
  /// limit. A review fetch is shallow, with 20 seconds per git command. refused, present only when a repository was
  /// refused, names each; the other repositories still answer. A reply fits one message: when the rows do not,
  /// pullRequests and ended hold their first rows, paged says how many there are, and PullRequestsPage gives the rest
  /// of this same reading. Absent when every row is here.
  Future<PullRequestsAnswer> pullRequests(PullRequestsRequest request) =>
      _caller.once(GateContract.name, 'PullRequests', request.toJson(), PullRequestsAnswer.fromJson);

  /// The rest of a PullRequests reading or a WatchPullRequests snapshot that did not fit its reply, page by page:
  /// positions run through pullRequests and then ended, so putting the pages after the first reply gives each list
  /// whole, in its order, every row once. Each page fits one message.
  Future<PullRequestsPageAnswer> pullRequestsPage(PullRequestsPageRequest request) =>
      _caller.once(GateContract.name, 'PullRequestsPage', request.toJson(), PullRequestsPageAnswer.fromJson);

  /// The person's gathered release of approved host main, using the same flow as porelo host push. Omitted or empty
  /// repositories select all from the person's checked push configuration, in order. Finds the person's token for
  /// pushing at the central by need (git: push, holder person) in this account's vault; refreshes the person's
  /// credential at the host's forge through the existing checked sudo -n host issuer. Never prompts, reads a
  /// passphrase, opens askpass or adds a privilege. On a stream, progress contains only repository and stage: reading,
  /// pushing, pushed, up-to-date. Without one, only the final result is sent. The final reply lists confirmed pushed
  /// and unchanged repositories separately. NothingToPush means every selected main was already up to date. Stops on
  /// the first refusal. Error lists retain confirmed earlier completions; later repositories were not attempted.
  /// CentralPushUncertain means a started write may have completed: inspect before retry. A non-fast-forward brings
  /// central main to local central/main for a task merge and approval. Each Git process has a ten-minute deadline;
  /// streaming disconnect stops Git and later repositories. A one-shot caller may finish sending while still reading;
  /// its request is bounded by those deadlines. Issuance and transfer hold the account's forge-token lock, including
  /// against the CLI token issuer. No Git or issuer text, URL, credential or credential fragment is returned. Never
  /// offered through MCP: releasing to central is a person's judgment. The window offers this action; its button is a
  /// client concern.
  Future<PushToCentralAnswer> pushToCentral(PushToCentralRequest request) =>
      _caller.once(GateContract.name, 'PushToCentral', request.toJson(), PushToCentralAnswer.fromJson);

  /// As [pushToCentral], each answer as it comes.
  Stream<PushToCentralAnswer> pushToCentralStream(PushToCentralRequest request) =>
      _caller.stream(GateContract.name, 'PushToCentral', request.toJson(), PushToCentralAnswer.fromJson);

  /// Drops a pending push. The work stays in the mirror; only the request is gone.
  ///
  /// The task the work came from is told in its inbox, with the person's words when 'reason' gives them - an agent
  /// whose work silently vanished hands it over again. 'told' is false when no task of that name has a mailbox here any
  /// more. 'force' discards a push the upstream already has (PendingPush.alreadyUpstream); without it such a push is
  /// refused with AlreadyUpstream and nothing is discarded. 'endUnkept' says, as a sentence for a person, that the push
  /// was discarded but its end could not be kept for the task that pushed it; absent when the end was kept or there was
  /// none to keep.
  Future<RejectAnswer> reject(RejectRequest request) =>
      _caller.once(GateContract.name, 'Reject', request.toJson(), RejectAnswer.fromJson);

  /// Answers a thread of a waiting push, as the owner account; open or resolved, the thread keeps its state.
  Future<ReplyAnswer> reply(ReplyRequest request) =>
      _caller.once(GateContract.name, 'Reply', request.toJson(), ReplyAnswer.fromJson);

  /// Sets a thread of a waiting push resolved, or open again with reopen. Only the thread's state changes: it clears no
  /// finding, changes no approval and approves nothing.
  Future<ResolveThreadAnswer> resolveThread(ResolveThreadRequest request) =>
      _caller.once(GateContract.name, 'ResolveThread', request.toJson(), ResolveThreadAnswer.fromJson);

  /// What a pending push contains, so it can be judged before it is forwarded.
  Future<ReviewAnswer> review(ReviewRequest request) =>
      _caller.once(GateContract.name, 'Review', request.toJson(), ReviewAnswer.fromJson);

  /// What is open at a place for one task, and the place's decision, read anew from the gate's records and the forge's
  /// answer at each call; Porelo stores nothing for it and starts nothing. Every time is UTC, RFC 3339, in whole
  /// seconds. Never offered through MCP. 'porelo review open --json' answers the same. Refused as PlaceUnreadable,
  /// UnknownForge, NoPullRequest, for a pull request address the forge does not know as NoSuchPullRequest, and as
  /// HeadNotInGate for a pull request whose head the asking task's gate never forwarded; pullRequest or ownPullRequest
  /// without task is InvalidParameter.
  Future<ReviewOpenAnswer> reviewOpen(ReviewOpenRequest request) =>
      _caller.once(GateContract.name, 'ReviewOpen', request.toJson(), ReviewOpenAnswer.fromJson);

  /// The rest of a Review that did not fit its reply, page by page, for the commit that Review answered. Pages of files
  /// and commits are in Review's own order, so putting them together gives the list Review would have given whole. Each
  /// page fits one message.
  Future<ReviewPageAnswer> reviewPage(ReviewPageRequest request) =>
      _caller.once(GateContract.name, 'ReviewPage', request.toJson(), ReviewPageAnswer.fromJson);

  /// How much of a waiting push's review is still open, as the daemon counts it, for whoever decides the push. Never
  /// offered through MCP. Refused only as NoSuchPush or MovedSinceReview.
  Future<ReviewSummaryAnswer> reviewSummary(ReviewSummaryRequest request) =>
      _caller.once(GateContract.name, 'ReviewSummary', request.toJson(), ReviewSummaryAnswer.fromJson);

  /// Makes the prepared merge of exactly the two commits shown, signs it with the key chosen through the person's
  /// ssh-agent, checks the signature against that key alone and pushes it. It never forces: a branch that is no longer
  /// at branchCommit is refused as BranchMoved, before the merge is made or by the push. A commit, a branchCommit or a
  /// fingerprint that is not the preparation's is refused as InvalidParameter. A key that waits for a touch is waited
  /// for within a time limit of its own. The first call that names the preparation's own values uses it up, whatever it
  /// answers, so of two at the same time one is answered PreparationGone.
  Future<SignedMergeMakeAnswer> signedMergeMake(SignedMergeMakeRequest request) =>
      _caller.once(GateContract.name, 'SignedMergeMake', request.toJson(), SignedMergeMakeAnswer.fromJson);

  /// Prepares, on the person's own computer, the merge of work another machine holds, to be signed with a key that
  /// never leaves this one: fetches the branch with the person's own credential for the repository, checks that the
  /// bundle holds exactly the commit named, tries the merge and answers what it would be. Nothing is signed, pushed or
  /// written outside the daemon's own state. Nothing the bundle brings is run: no hook, no filter and no driver its
  /// attributes name. Where the person's organization names the project's repository, address must be it. A repository
  /// that cannot be reached or read is refused as UpstreamUnreadable, and work the branch already holds as
  /// AlreadyUpstream. A bundle or an answer that is too large is refused whole as MergeTooLarge; a bundle may have
  /// 6242304 bytes, the limit of PendingBundle.
  Future<SignedMergePrepareAnswer> signedMergePrepare(SignedMergePrepareRequest request) =>
      _caller.once(GateContract.name, 'SignedMergePrepare', request.toJson(), SignedMergePrepareAnswer.fromJson);

  /// Whether a git commit carries a valid SSH signature by a signer its caller allows, for the window to judge a commit
  /// before it pushes it. commit is the raw commit object, as `git cat-file commit` prints it, base64 (base64url taken
  /// too), at most 1 MiB decoded; its gpgsig header holds the signature, and the signature is checked over the object
  /// without that header, in SSH namespace "git", the only one a commit is signed in. allowedSigners are the lines of
  /// an allowed-signers file (`<principal> ssh-ed25519 <key>` and the forms ssh-keygen reads), at most 1000. The daemon
  /// reads no repository and no file of the person's: what it judges is what the caller sent. A commit that is no
  /// base64 or too large, or allowed signers beyond the bound, answer InvalidParameter. A verifier that does not run or
  /// answer in time is CheckImpossible(verifierFailed): nothing is known then, never a refusal. A window whose daemon
  /// answers MethodNotFound refuses the push rather than push unchecked.
  Future<VerifyCommitSignatureAnswer> verifyCommitSignature(VerifyCommitSignatureRequest request) =>
      _caller.once(GateContract.name, 'VerifyCommitSignature', request.toJson(), VerifyCommitSignatureAnswer.fromJson);

  /// Without a stream, one snapshot as PullRequests. On a stream, an initial snapshot (including empty), then changed
  /// snapshots, polling five seconds after each completed round; rounds never overlap. Takes the project once before
  /// the first round, never on subsequent rounds. pullRequests is the whole current open list. ended contains each
  /// previously observed review that was explicitly confirmed merged or closed, once per transition. Its terminal event
  /// ends that row, not this watch. Reviews opened and ended entirely between polls need not be observed. Absence
  /// alone, HTTP failure, lost access and missing maker objects never mean closed. A refused repository's earlier rows
  /// are kept, neither open nor ended, until it answers again; a named error ends the stream, and the client must treat
  /// its retained rows as stale and ask again. The stream ends only on a named error of this method's own;
  /// PullRequestsReadingGone is only ever an answer to PullRequestsPage. A snapshot that does not fit one message
  /// carries its first rows and paged, as PullRequests does: it is a reading of its own, kept as PullRequests readings
  /// are, whose rest PullRequestsPage gives while the watch goes on. A snapshot that fits carries no paged. A newer
  /// snapshot's reading may take an older one's place, so a client still paging an older snapshot drops it for the
  /// newer. None of PullRequests, PullRequestsPage and this method is offered to tasks through MCP: each spends or
  /// hands out what the person's forge identity read.
  Future<WatchPullRequestsAnswer> watchPullRequests(WatchPullRequestsRequest request) =>
      _caller.once(GateContract.name, 'WatchPullRequests', request.toJson(), WatchPullRequestsAnswer.fromJson);

  /// As [watchPullRequests], each answer as it comes.
  Stream<WatchPullRequestsAnswer> watchPullRequestsStream(WatchPullRequestsRequest request) =>
      _caller.stream(GateContract.name, 'WatchPullRequests', request.toJson(), WatchPullRequestsAnswer.fromJson);
}

/// One adapter as it describes itself, or why it was refused.
final class AdapterInfo {
  const AdapterInfo({
    required this.adapter,
    required this.builtIn,
    required this.services,
    required this.gitAddresses,
    required this.instances,
    this.refused,
  });

  factory AdapterInfo.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AdapterInfo(
      adapter: members.required('adapter', Members.text),
      builtIn: members.required('builtIn', Members.flag),
      services: members.required('services', Members.listOf(AdapterService.fromJson)),
      gitAddresses: members.required('gitAddresses', Members.listOf(Members.text)),
      instances: members.required('instances', Members.listOf(AdapterInstance.fromJson)),
      refused: members.optional('refused', Members.text),
    );
  }

  final String adapter;

  /// True only for Porelo's own adapter "git", which has no executable.
  final bool builtIn;

  /// Empty for a refused adapter.
  final List<AdapterService> services;

  /// The address forms under which its instances host git, each ending in "/"; "https://<host>/" stands for an
  /// instance's own host.
  final List<String> gitAddresses;

  final List<AdapterInstance> instances;

  /// The refusal's words, naming the adapter, where its describe was refused; absent otherwise.
  final String? refused;

  Map<String, Object?> toJson() => {
    'adapter': adapter,
    'builtIn': builtIn,
    'services': [for (final e1 in services) e1.toJson()],
    'gitAddresses': gitAddresses,
    'instances': [for (final e1 in instances) e1.toJson()],
    'refused': ?refused,
  };

  @override
  String toString() => 'AdapterInfo(adapter, builtIn, services, gitAddresses, instances, refused)';
}

/// One instance of an adapter's service that a readable project file names.
final class AdapterInstance {
  const AdapterInstance({
    required this.service,
    required this.address,
    required this.projects,
    this.comments,
    this.signIn,
    this.forgeName,
  });

  factory AdapterInstance.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AdapterInstance(
      service: members.required('service', Members.text),
      address: members.required('address', Members.text),
      projects: members.required('projects', Members.listOf(Members.text)),
      comments: members.optional('comments', Members.text),
      signIn: members.optional('signIn', Members.text),
      forgeName: members.optional('forgeName', Members.text),
    );
  }

  /// The service, as AdapterService names it.
  final String service;

  /// Scheme, host and port, ending in "/".
  final String address;

  /// The projects whose files name it, by name.
  final List<String> projects;

  /// How this project instance reads review comments; absent for another service.
  ///
  /// One of [AdapterInstanceComments], or a word this code does not know.
  final String? comments;

  /// Only where the review service serves sign-in: READY or NO_CLIENT_ID. Absent otherwise.
  final String? signIn;

  /// The name of the forge's product to show, as the adapter's describe gives it (displayName), and only where a git
  /// address of the adapter names the instance's host itself: an address form for any host says nothing about which
  /// product runs there. Absent otherwise; the host's name is then what can be shown.
  final String? forgeName;

  Map<String, Object?> toJson() => {
    'service': service,
    'address': address,
    'projects': projects,
    'comments': ?comments,
    'signIn': ?signIn,
    'forgeName': ?forgeName,
  };

  @override
  String toString() => 'AdapterInstance(service, address, projects, comments, signIn, forgeName)';
}

/// The known words; a later version may add one.
abstract final class AdapterInstanceComments {
  static const extended = 'EXTENDED';
  static const trusted = 'TRUSTED';

  static const values = [extended, trusted];
}

/// One service an adapter describes: it serves the contract of that name at that major version.
final class AdapterService {
  const AdapterService({
    required this.name,
    required this.contract,
    required this.version,
    this.minor,
    required this.functions,
    required this.credentialKinds,
  });

  factory AdapterService.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AdapterService(
      name: members.required('name', Members.text),
      contract: members.required('contract', Members.text),
      version: members.required('version', Members.whole),
      minor: members.optional('minor', Members.whole),
      functions: members.required('functions', Members.listOf(Members.text)),
      credentialKinds: members.required('credentialKinds', Members.listOf(Members.text)),
    );
  }

  /// Lower case: "review", "build", "git".
  final String name;

  /// The contract's name: "Review", "Build", "Git".
  final String contract;

  /// The contract's major.
  final int version;

  /// The contract's minor the adapter describes; absent for 0 and from a daemon before this field.
  final int? minor;

  /// The functions it serves, as the contract names them: review's read, open, comment, thread-open, thread-resolve,
  /// approve, merge, account; build's read-status, read-log; git's fetch, push, admin.
  final List<String> functions;

  /// The credential kinds it takes, lower case: token, ssh-key, basic, header, ...
  final List<String> credentialKinds;

  Map<String, Object?> toJson() => {
    'name': name,
    'contract': contract,
    'version': version,
    'minor': ?minor,
    'functions': functions,
    'credentialKinds': credentialKinds,
  };

  @override
  String toString() => 'AdapterService(name, contract, version, minor, functions, credentialKinds)';
}

/// The answer of Adapters.
final class AdaptersAnswer {
  const AdaptersAnswer({required this.adapters});

  factory AdaptersAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AdaptersAnswer(adapters: members.required('adapters', Members.listOf(AdapterInfo.fromJson)));
  }

  final List<AdapterInfo> adapters;

  Map<String, Object?> toJson() => {
    'adapters': [for (final e1 in adapters) e1.toJson()],
  };

  @override
  String toString() => 'AdaptersAnswer(adapters)';
}

/// The request of Adapters.
final class AdaptersRequest {
  const AdaptersRequest();

  factory AdaptersRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const AdaptersRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'AdaptersRequest()';
}

/// The answer of Approve.
final class ApproveAnswer {
  const ApproveAnswer({
    required this.forwarded,
    required this.branch,
    this.pullRequest,
    this.endUnkept,
    this.sources,
    this.outsideSources,
  });

  factory ApproveAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ApproveAnswer(
      forwarded: members.required('forwarded', Members.text),
      branch: members.required('branch', Members.text),
      pullRequest: members.optional('pullRequest', Members.text),
      endUnkept: members.optional('endUnkept', Members.text),
      sources: members.optional('sources', Members.listOf(SourcePush.fromJson)),
      outsideSources: members.optional('outsideSources', Members.listOf(Members.text)),
    );
  }

  /// The push's name.
  final String forwarded;

  /// The branch that holds the work now, at the forge or in the checkout.
  final String branch;

  /// Address of the new or reused pull request on the host's forge; absent elsewhere.
  final String? pullRequest;

  /// The push went, but its end could not be kept for the task that pushed it: a sentence for a person, saying so.
  /// Absent when the end was kept or there was none to keep.
  final String? endUnkept;

  /// For a task with sources: what each got, by directory. They get theirs before the checkout's own repository, and
  /// only once it would take the work: after MovedSinceReview no source got anything, and after BranchExists only where
  /// the branch was made while the sources got theirs. The checkout's own repository gets the work as forwarded and
  /// branch say; the checkout Porelo made at this task's start goes nowhere itself, and both are "". Absent in an
  /// offline project, where no source gets anything, and for work whose target is a checkout: its subtrees' directories
  /// go into it with the rest, and none of their repositories gets anything.
  final List<SourcePush>? sources;

  /// In the checkout Porelo made at this task's start, the changed files that lie in no source's directory, which no
  /// repository gets. Absent when there are none, and for work whose target is a checkout, which gets every file.
  final List<String>? outsideSources;

  Map<String, Object?> toJson() => {
    'forwarded': forwarded,
    'branch': branch,
    'pullRequest': ?pullRequest,
    'endUnkept': ?endUnkept,
    if (sources case final v1?) 'sources': [for (final e2 in v1) e2.toJson()],
    'outsideSources': ?outsideSources,
  };

  @override
  String toString() => 'ApproveAnswer(forwarded, branch, pullRequest, endUnkept, sources, outsideSources)';
}

/// The request of Approve.
final class ApproveRequest {
  const ApproveRequest({
    required this.project,
    this.upstream,
    this.repository,
    required this.name,
    this.branch,
    this.signed,
    this.commit,
  });

  factory ApproveRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ApproveRequest(
      project: members.required('project', Members.text),
      upstream: members.optional('upstream', Members.text),
      repository: members.optional('repository', Members.text),
      name: members.required('name', Members.text),
      branch: members.optional('branch', Members.text),
      signed: members.optional('signed', Members.flag),
      commit: members.optional('commit', Members.text),
    );
  }

  final String project;

  /// An address to bring the work to instead of its target (PendingPush.target). Absent: the target.
  final String? upstream;

  /// Which repository of the project. Default: the project's own.
  final String? repository;

  final String name;

  /// The branch the work goes to. Omitted or empty means the target's (PendingPush.target); BranchRequired when it has
  /// none because no branch is known. In a project with a branch block the task's must be recorded, and a named one
  /// must match its branch.pattern, or the answer is BranchRefused.
  final String? branch;

  /// Merge the work onto the branch as a commit signed with the signing key the daemon's user has configured in git
  /// (user.signingkey; gpg.format ssh for an ssh key), and push that, rather than pushing the work as it is. For what
  /// the project's configuration is made of - a machine's enrolment - which every machine accepts only signed with the
  /// project's key. The machine never holds the key; git signs. Refused as Failed when the merge cannot be made or
  /// comes out unsigned. From the daemon an ssh-agent is reached only if its socket is in the daemon's environment;
  /// 'porelo gate approve --signed' in a terminal always is. 'branch' and this are the checkout's own repository's
  /// alone: a source gets the branch its task's start recorded, as unsigned commits.
  final bool? signed;

  /// The full lowercase 40- or 64-digit commit the person reviewed, as Review.commit answers it. Optional on the wire
  /// for compatibility; omitted or blank is refused as CommitNotNamed. Refused as MovedSinceReview when the push has
  /// moved since, so what goes is what was read. A branch that holds work the commit did not grow from is never written
  /// over: refused as BranchMoved for a branch at the forge that existed before the task and for a pull request's, and
  /// as BranchExists for porelo/<task> and for a branch in a checkout. A lease replaces a head only when it is the last
  /// commit this gate forwarded for this task, and only on a branch Porelo made for it, the host's own forge included,
  /// or on the branch of the pull request the task works at or goes on in; never on any other branch that existed
  /// before.
  final String? commit;

  Map<String, Object?> toJson() => {
    'project': project,
    'upstream': ?upstream,
    'repository': ?repository,
    'name': name,
    'branch': ?branch,
    'signed': ?signed,
    'commit': ?commit,
  };

  @override
  String toString() => 'ApproveRequest(project, upstream, repository, name, branch, signed, commit)';
}

/// One row of a repository's arrival ledger, as the host wrote it.
final class Arrival {
  const Arrival({required this.verdict, required this.arrived, this.commit, this.ref, this.signer});

  factory Arrival.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Arrival(
      verdict: members.required('verdict', Members.text),
      arrived: members.required('arrived', Members.text),
      commit: members.optional('commit', Members.text),
      ref: members.optional('ref', Members.text),
      signer: members.optional('signer', ArrivalSigner.fromJson),
    );
  }

  /// accepted, migrated or armed; armed marks the installation of the hook.
  final String verdict;

  /// When it arrived, UTC.
  final String arrived;

  /// The commit, 40 or 64 lower-case hex digits; absent for armed.
  final String? commit;

  /// The ref it arrived at; of an accepted row alone, and absent there for a reader who may not see it.
  final String? ref;

  /// Who signed it; of an accepted row alone, and absent there for a reader who may not see it.
  final ArrivalSigner? signer;

  Map<String, Object?> toJson() => {
    'verdict': verdict,
    'arrived': arrived,
    'commit': ?commit,
    'ref': ?ref,
    'signer': ?signer?.toJson(),
  };

  @override
  String toString() => 'Arrival(verdict, arrived, commit, ref, signer)';
}

/// Who signed an accepted arrival.
final class ArrivalSigner {
  const ArrivalSigner({
    required this.kind,
    required this.fingerprint,
    required this.principal,
    required this.certificate,
    required this.signed_by,
  });

  factory ArrivalSigner.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ArrivalSigner(
      kind: members.required('kind', Members.text),
      fingerprint: members.required('fingerprint', Members.text),
      principal: members.nullable('principal', Members.text),
      certificate: members.nullable('certificate', Members.text),
      signed_by: members.nullable('signed_by', Members.text),
    );
  }

  /// person or task.
  final String kind;

  /// The signing key's fingerprint, SHA256:...
  final String fingerprint;

  /// The principal it was judged as; null when it has none.
  final String? principal;

  /// certificate or recorded; null when it has none.
  final String? certificate;

  /// The fingerprint of the key that certified it, SHA256:...; null when it has none.
  final String? signed_by;

  Map<String, Object?> toJson() => {
    'kind': kind,
    'fingerprint': fingerprint,
    'principal': principal,
    'certificate': certificate,
    'signed_by': signed_by,
  };

  @override
  String toString() => 'ArrivalSigner(kind, fingerprint, principal, certificate, signed_by)';
}

/// The answer of Arrivals.
final class ArrivalsAnswer {
  const ArrivalsAnswer({required this.state, this.why, required this.entries});

  factory ArrivalsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ArrivalsAnswer(
      state: members.required('state', Members.text),
      why: members.optional('why', Members.text),
      entries: members.required('entries', Members.listOf(Arrival.fromJson)),
    );
  }

  /// read or cannot-say. An armed repository without commits still has an armed row.
  final String state;

  /// host-file-unavailable for a missing/unreadable/unsafe file, host-answer-refused for malformed data or names.
  final String? why;

  /// Ledger order. Each row has verdict (accepted, migrated or armed) and arrived (UTC). accepted adds commit, ref and
  /// signer (kind, fingerprint, principal, certificate, signed_by); migrated adds commit; armed marks installation of
  /// the hook. Empty on cannot-say. An empty file is unavailable, never a successful empty history.
  final List<Arrival> entries;

  Map<String, Object?> toJson() => {
    'state': state,
    'why': ?why,
    'entries': [for (final e1 in entries) e1.toJson()],
  };

  @override
  String toString() => 'ArrivalsAnswer(state, why, entries)';
}

/// The request of Arrivals.
final class ArrivalsRequest {
  const ArrivalsRequest({required this.project, required this.repository});

  factory ArrivalsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ArrivalsRequest(
      project: members.required('project', Members.text),
      repository: members.required('repository', Members.text),
    );
  }

  final String project;

  final String repository;

  Map<String, Object?> toJson() => {'project': project, 'repository': repository};

  @override
  String toString() => 'ArrivalsRequest(project, repository)';
}

/// The answer of BeginRun.
final class BeginRunAnswer {
  const BeginRunAnswer({required this.run, required this.head});

  factory BeginRunAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return BeginRunAnswer(run: members.required('run', Members.whole), head: members.required('head', Members.text));
  }

  final int run;

  final String head;

  Map<String, Object?> toJson() => {'run': run, 'head': head};

  @override
  String toString() => 'BeginRunAnswer(run, head)';
}

/// The request of BeginRun.
final class BeginRunRequest {
  const BeginRunRequest({required this.task});

  factory BeginRunRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return BeginRunRequest(task: members.required('task', Members.text));
  }

  /// Container name.
  final String task;

  Map<String, Object?> toJson() => {'task': task};

  @override
  String toString() => 'BeginRunRequest(task)';
}

/// The answer of Comment.
final class CommentAnswer {
  const CommentAnswer({required this.guid, required this.thread});

  factory CommentAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CommentAnswer(
      guid: members.required('guid', Members.text),
      thread: members.required('thread', Members.text),
    );
  }

  /// The comment's own id, and the thread it opened.
  final String guid;

  final String thread;

  Map<String, Object?> toJson() => {'guid': guid, 'thread': thread};

  @override
  String toString() => 'CommentAnswer(guid, thread)';
}

/// The request of Comment.
final class CommentRequest {
  const CommentRequest({
    required this.project,
    required this.repository,
    required this.name,
    required this.commit,
    required this.path,
    required this.side,
    required this.startLine,
    required this.endLine,
    required this.text,
    this.replacement,
    this.id,
  });

  factory CommentRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CommentRequest(
      project: members.required('project', Members.text),
      repository: members.required('repository', Members.text),
      name: members.required('name', Members.text),
      commit: members.required('commit', Members.text),
      path: members.required('path', Members.text),
      side: members.required('side', Members.text),
      startLine: members.required('startLine', Members.whole),
      endLine: members.required('endLine', Members.whole),
      text: members.required('text', Members.text),
      replacement: members.optional('replacement', Members.text),
      id: members.optional('id', Members.text),
    );
  }

  final String project;

  /// Which repository of the project.
  final String repository;

  /// Ref name, from PendingPush.name.
  final String name;

  /// The full commit the caller reviewed, from Review.commit; a push that moved past it is refused as MovedSinceReview,
  /// since the lines would point into another change.
  final String commit;

  /// The file's path in the repository, as Review.files names it.
  final String path;

  /// old (the review's base) or new (the reviewed commit).
  final String side;

  /// The lines on that side, counted from 1, both ends included; endLine is never before startLine.
  final int startLine;

  final int endLine;

  /// What the comment says, as plain text.
  final String text;

  /// Lines proposed in place of startLine to endLine, on the new side only; "" proposes taking them out.
  final String? replacement;

  /// A retry id: the same id with the same comment answers the comment kept first, never a second one.
  final String? id;

  Map<String, Object?> toJson() => {
    'project': project,
    'repository': repository,
    'name': name,
    'commit': commit,
    'path': path,
    'side': side,
    'startLine': startLine,
    'endLine': endLine,
    'text': text,
    'replacement': ?replacement,
    'id': ?id,
  };

  @override
  String toString() =>
      'CommentRequest(project, repository, name, commit, path, side, startLine, endLine, text, replacement, id)';
}

/// The answer of Comments.
final class CommentsAnswer {
  const CommentsAnswer({required this.sarif, this.cursor});

  factory CommentsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CommentsAnswer(
      sarif: members.required('sarif', Members.text),
      cursor: members.optional('cursor', Members.text),
    );
  }

  /// The SARIF document of this page.
  final String sarif;

  /// Where the next page starts; absent after the last.
  final String? cursor;

  Map<String, Object?> toJson() => {'sarif': sarif, 'cursor': ?cursor};

  @override
  String toString() => 'CommentsAnswer(sarif, cursor)';
}

/// The request of Comments.
final class CommentsRequest {
  const CommentsRequest({required this.project, required this.repository, required this.name, this.cursor});

  factory CommentsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CommentsRequest(
      project: members.required('project', Members.text),
      repository: members.required('repository', Members.text),
      name: members.required('name', Members.text),
      cursor: members.optional('cursor', Members.text),
    );
  }

  final String project;

  final String repository;

  final String name;

  /// Where the page starts, from the last page's cursor; absent for the first.
  final String? cursor;

  Map<String, Object?> toJson() => {'project': project, 'repository': repository, 'name': name, 'cursor': ?cursor};

  @override
  String toString() => 'CommentsRequest(project, repository, name, cursor)';
}

/// The known words; a later version may add one.
abstract final class CommitSignatureRefusedReason {
  static const unsigned = 'unsigned';
  static const notASignature = 'notASignature';
  static const badSignature = 'badSignature';
  static const signerNotAllowed = 'signerNotAllowed';

  static const values = [unsigned, notASignature, badSignature, signerNotAllowed];
}

/// The answer of CredentialTryPush.
final class CredentialTryPushAnswer {
  const CredentialTryPushAnswer({required this.accepted, required this.fingerprint, required this.message});

  factory CredentialTryPushAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialTryPushAnswer(
      accepted: members.required('accepted', Members.flag),
      fingerprint: members.required('fingerprint', Members.text),
      message: members.required('message', Members.text),
    );
  }

  final bool accepted;

  final String fingerprint;

  final String message;

  Map<String, Object?> toJson() => {'accepted': accepted, 'fingerprint': fingerprint, 'message': message};

  @override
  String toString() => 'CredentialTryPushAnswer(accepted, fingerprint, message)';
}

/// The request of CredentialTryPush.
final class CredentialTryPushRequest {
  const CredentialTryPushRequest({
    required this.project,
    this.repository,
    required this.refspec,
    required this.source,
    required this.id,
  });

  factory CredentialTryPushRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialTryPushRequest(
      project: members.required('project', Members.text),
      repository: members.optional('repository', Members.text),
      refspec: members.required('refspec', Members.text),
      source: members.required('source', Members.text),
      id: members.required('id', Members.text),
    );
  }

  final String project;

  final String? repository;

  final String refspec;

  final String source;

  final String id;

  Map<String, Object?> toJson() => {
    'project': project,
    'repository': ?repository,
    'refspec': refspec,
    'source': source,
    'id': id,
  };

  @override
  String toString() => 'CredentialTryPushRequest(project, repository, refspec, source, id)';
}

/// The answer of DecideItem.
final class DecideItemAnswer {
  const DecideItemAnswer();

  factory DecideItemAnswer.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const DecideItemAnswer();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'DecideItemAnswer()';
}

/// The known words; a later version may add one.
abstract final class DecideItemDecision {
  static const release = 'release';
  static const refuse = 'refuse';
  static const pass = 'pass';
  static const dismiss = 'dismiss';

  static const values = [release, refuse, pass, dismiss];
}

/// The request of DecideItem.
final class DecideItemRequest {
  const DecideItemRequest({required this.task, required this.id, required this.digest, required this.decision});

  factory DecideItemRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DecideItemRequest(
      task: members.required('task', Members.text),
      id: members.required('id', Members.text),
      digest: members.required('digest', Members.text),
      decision: members.required('decision', Members.text),
    );
  }

  final String task;

  final String id;

  /// The digest the decider was shown.
  final String digest;

  /// One of [DecideItemDecision], or a word this code does not know.
  final String decision;

  Map<String, Object?> toJson() => {'task': task, 'id': id, 'digest': digest, 'decision': decision};

  @override
  String toString() => 'DecideItemRequest(task, id, digest, decision)';
}

/// Where a pushed file came from, when Porelo delivered its content into the task.
final class DeliveredOrigin {
  const DeliveredOrigin({
    required this.kind,
    required this.name,
    required this.by,
    required this.at,
    required this.sha256,
    this.from,
  });

  factory DeliveredOrigin.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DeliveredOrigin(
      kind: members.required('kind', Members.text),
      name: members.required('name', Members.text),
      by: members.required('by', Members.text),
      at: members.required('at', Members.text),
      sha256: members.required('sha256', Members.text),
      from: members.optional('from', Members.text),
    );
  }

  /// HAND_IN: a file handed into /porelo/files.
  final String kind;

  /// The delivered file's name.
  final String name;

  /// Who delivered it: an account, or "porelo".
  final String by;

  /// When, UTC.
  final String at;

  /// The delivered content's sha256, hex.
  final String sha256;

  /// The https address a fetched file came from, as the task's porelo-mcp said it, never checked. Absent for a file a
  /// person or Porelo handed in, never empty.
  final String? from;

  Map<String, Object?> toJson() => {'kind': kind, 'name': name, 'by': by, 'at': at, 'sha256': sha256, 'from': ?from};

  @override
  String toString() => 'DeliveredOrigin(kind, name, by, at, sha256, from)';
}

/// The answer of EditItem.
final class EditItemAnswer {
  const EditItemAnswer({required this.item});

  factory EditItemAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EditItemAnswer(item: members.required('item', HeldItem.fromJson));
  }

  /// The whole changed item, with its new digest.
  final HeldItem item;

  Map<String, Object?> toJson() => {'item': item.toJson()};

  @override
  String toString() => 'EditItemAnswer(item)';
}

/// The request of EditItem.
final class EditItemRequest {
  const EditItemRequest({required this.task, required this.id, required this.digest, required this.text});

  factory EditItemRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EditItemRequest(
      task: members.required('task', Members.text),
      id: members.required('id', Members.text),
      digest: members.required('digest', Members.text),
      text: members.required('text', Members.text),
    );
  }

  final String task;

  final String id;

  /// The digest the person was shown.
  final String digest;

  /// The new text, whole and unescaped.
  final String text;

  Map<String, Object?> toJson() => {'task': task, 'id': id, 'digest': digest, 'text': text};

  @override
  String toString() => 'EditItemRequest(task, id, digest, text)';
}

/// One review item held for the owner account's decision. Outgoing items come from a task's run and go to its place
/// once released; incoming items come from the place and reach the run once passed. Only undecided items are listed,
/// and released ones that did not arrive.
final class HeldItem {
  const HeldItem({
    required this.id,
    required this.task,
    required this.place,
    required this.direction,
    required this.destination,
    required this.operation,
    this.path,
    this.side,
    this.startLine,
    this.endLine,
    this.thread,
    this.suggestion,
    required this.commit,
    this.originalCommit,
    this.text,
    required this.digest,
    this.from,
    this.mark,
    this.edited,
    required this.at,
    required this.run,
    this.undelivered,
    this.runtime,
    this.lacks,
    this.weaker,
  });

  factory HeldItem.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldItem(
      id: members.required('id', Members.text),
      task: members.required('task', Members.text),
      place: members.required('place', Members.text),
      direction: members.required('direction', Members.text),
      destination: members.required('destination', Members.text),
      operation: members.required('operation', Members.text),
      path: members.optional('path', Members.text),
      side: members.optional('side', Members.text),
      startLine: members.optional('startLine', Members.whole),
      endLine: members.optional('endLine', Members.whole),
      thread: members.optional('thread', Members.text),
      suggestion: members.optional('suggestion', Members.text),
      commit: members.required('commit', Members.text),
      originalCommit: members.optional('originalCommit', Members.text),
      text: members.optional('text', Members.text),
      digest: members.required('digest', Members.text),
      from: members.optional('from', Members.text),
      mark: members.optional('mark', Members.text),
      edited: members.optional('edited', Members.flag),
      at: members.required('at', Members.text),
      run: members.required('run', Members.whole),
      undelivered: members.optional('undelivered', HeldItemUndelivered.fromJson),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
      weaker: members.optional('weaker', Members.flag),
    );
  }

  /// The hold's id, which DecideItem and EditItem name.
  final String id;

  /// The task whose run it belongs to.
  final String task;

  /// The place's name: a pull request's https address, or a gate push's "<repository>/<name>".
  final String place;

  /// One of [HeldItemDirection], or a word this code does not know.
  final String direction;

  /// Where it goes: for an outgoing item the place, for an incoming one the task's run.
  final String destination;

  /// What it does there: comment (opens a thread at a file's lines), reply (answers a thread) or resolve (marks a
  /// thread resolved; only a task's run sends one).
  ///
  /// One of [HeldItemOperation], or a word this code does not know.
  final String operation;

  /// A comment's file, repository-relative; absent for a reply.
  final String? path;

  /// A comment's side: old (the base's file) or new (the reviewed commit's); absent for a reply.
  ///
  /// One of [HeldItemSide], or a word this code does not know.
  final String? side;

  /// A comment's first and last line, inclusive, counted from 1; absent for a reply.
  final int? startLine;

  final int? endLine;

  /// The thread a reply answers or a resolve marks, by its id at the place; absent for a comment.
  final String? thread;

  /// A comment's proposed replacement of its lines, exact and unescaped; absent when it has none.
  final String? suggestion;

  /// The commit the run pinned, in full; the item is written against it, but where originalCommit names another.
  final String commit;

  /// The commit an incoming comment's path and lines are of, in full, when its thread is outdated: at commit, those
  /// lines may hold other code. Absent otherwise. HeldItemFile answers it as its commit.
  final String? originalCommit;

  /// The item's exact text, unescaped: what is released is exactly this; absent for a resolve, which says nothing.
  final String? text;

  /// SHA-256 of the item's content (operation, path, side, lines, thread, text, suggestion; for a resolve the place,
  /// the pinned commit and the thread) in lowercase hex, as Porelo computes it; DecideItem and EditItem name the digest
  /// they were shown, and a client never computes it.
  final String digest;

  /// The name of the forge account that wrote an incoming item, such as "octocat", which a client shows as "forge
  /// account octocat"; absent for an outgoing one.
  final String? from;

  /// Absent: the item came through a message its task signed with its certified key. unsigned: no certified key of the
  /// task signed it, as for a reviewer task off a host. Only an outgoing item carries it.
  ///
  /// One of [HeldItemMark], or a word this code does not know.
  final String? mark;

  /// Present only as true: a person changed the text, so it is not the task's own wording. No part of the digest, as
  /// mark is not, and mark stays as it was.
  final bool? edited;

  /// When it was held, UTC, RFC 3339, whole seconds.
  final String at;

  /// The run's number at its place for its task, from 1.
  final int run;

  /// Absent: the item waits for its first decision. Otherwise it was released and did not arrive.
  final HeldItemUndelivered? undelivered;

  /// As Task.runtime of TaskControl, as it stood when this item arrived. Absent on an incoming item; on an outgoing
  /// one, it is not known.
  final String? runtime;

  /// As Task.lacks of TaskControl, as it stood when this item arrived. Empty, it lacked none. Absent on an incoming
  /// item; on an outgoing one, nothing is known.
  final List<String>? lacks;

  /// As Task.weaker of TaskControl, as it stood when this item arrived. Absent on an incoming item, where it says
  /// nothing; absent on an outgoing one, it reads as true.
  final bool? weaker;

  Map<String, Object?> toJson() => {
    'id': id,
    'task': task,
    'place': place,
    'direction': direction,
    'destination': destination,
    'operation': operation,
    'path': ?path,
    'side': ?side,
    'startLine': ?startLine,
    'endLine': ?endLine,
    'thread': ?thread,
    'suggestion': ?suggestion,
    'commit': commit,
    'originalCommit': ?originalCommit,
    'text': ?text,
    'digest': digest,
    'from': ?from,
    'mark': ?mark,
    'edited': ?edited,
    'at': at,
    'run': run,
    'undelivered': ?undelivered?.toJson(),
    'runtime': ?runtime,
    'lacks': ?lacks,
    'weaker': ?weaker,
  };

  @override
  String toString() =>
      'HeldItem(id, task, place, direction, destination, operation, path, side, startLine, endLine, thread, suggestion, commit, originalCommit, text, digest, from, mark, edited, at, run, undelivered, runtime, lacks, weaker)';
}

/// The known words; a later version may add one.
abstract final class HeldItemDirection {
  static const outgoing = 'outgoing';
  static const incoming = 'incoming';

  static const values = [outgoing, incoming];
}

/// The answer of HeldItemFile.
final class HeldItemFileAnswer {
  const HeldItemFileAnswer({required this.commit, this.base, this.old, this.new_});

  factory HeldItemFileAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldItemFileAnswer(
      commit: members.required('commit', Members.text),
      base: members.optional('base', Members.text),
      old: members.optional('old', HeldItemFileSide.fromJson),
      new_: members.optional('new', HeldItemFileSide.fromJson),
    );
  }

  /// The commit new is read at, in full: HeldItem.originalCommit where the item has one, whose base is not known, else
  /// HeldItem.commit.
  final String commit;

  /// The commit old is read at, in full, as Porelo kept it when the item was held; named also when the mirror no longer
  /// holds it. Absent when there is none to compare with, and old is absent then too, or when it is not known, and old
  /// is withheld as commitGone.
  final String? base;

  /// The file at base. Absent only when it has none at the item's path, as for a file added or renamed, or without a
  /// base.
  final HeldItemFileSide? old;

  /// The file at commit. Absent only when it has none at the item's path, as for a file removed or renamed.
  final HeldItemFileSide? new_;

  Map<String, Object?> toJson() => {'commit': commit, 'base': ?base, 'old': ?old?.toJson(), 'new': ?new_?.toJson()};

  @override
  String toString() => 'HeldItemFileAnswer(commit, base, old, new)';
}

/// The request of HeldItemFile.
final class HeldItemFileRequest {
  const HeldItemFileRequest({required this.task, required this.id});

  factory HeldItemFileRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldItemFileRequest(task: members.required('task', Members.text), id: members.required('id', Members.text));
  }

  final String task;

  final String id;

  Map<String, Object?> toJson() => {'task': task, 'id': id};

  @override
  String toString() => 'HeldItemFileRequest(task, id)';
}

/// A held comment's file on one side: exactly one of content and withheld is there.
final class HeldItemFileSide {
  const HeldItemFileSide({this.content, this.withheld});

  factory HeldItemFileSide.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldItemFileSide(
      content: members.optional('content', Members.text),
      withheld: members.optional('withheld', Members.text),
    );
  }

  /// The whole file's bytes, standard base64, "" for an empty file. Nothing says their encoding, or that they are text.
  final String? content;

  /// tooLarge: above 1048576 bytes, or git's own limit of memory or time ended the reading, so it promises no size.
  /// notARegularFile: a link, a submodule or a directory, or a path whose parent is a link; none is followed.
  /// commitGone: the mirror no longer holds that side's commit, or, for old, the base is not known.
  ///
  /// One of [HeldItemFileWithheld], or a word this code does not know.
  final String? withheld;

  Map<String, Object?> toJson() => {'content': ?content, 'withheld': ?withheld};

  @override
  String toString() => 'HeldItemFileSide(content, withheld)';
}

/// The known words; a later version may add one.
abstract final class HeldItemFileWithheld {
  static const tooLarge = 'tooLarge';
  static const notARegularFile = 'notARegularFile';
  static const commitGone = 'commitGone';

  static const values = [tooLarge, notARegularFile, commitGone];
}

/// The known words; a later version may add one.
abstract final class HeldItemMark {
  static const unsigned = 'unsigned';

  static const values = [unsigned];
}

/// The known words; a later version may add one.
abstract final class HeldItemOperation {
  static const comment = 'comment';
  static const reply = 'reply';
  static const resolve = 'resolve';

  static const values = [comment, reply, resolve];
}

/// The known words; a later version may add one.
abstract final class HeldItemSide {
  static const old = 'old';
  static const new_ = 'new';

  static const values = [old, new_];
}

/// How the release of an outgoing item ended when it did not arrive at its place. Such an item does not lapse: it stays
/// in HeldItems over later runs until a person decides it, or until its task is removed.
final class HeldItemUndelivered {
  const HeldItemUndelivered({required this.outcome, this.reason});

  factory HeldItemUndelivered.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldItemUndelivered(
      outcome: members.required('outcome', Members.text),
      reason: members.optional('reason', Members.text),
    );
  }

  /// refused: it was not written, and may be released, edited or refused again. unknown: it was sent and no answer
  /// came, so it may stand at its place; release and EditItem are refused as AlreadyDecided, and refuse takes it off
  /// the list, while what may stand at the place stays there.
  ///
  /// One of [HeldItemUndeliveredOutcome], or a word this code does not know.
  final String outcome;

  /// Why, by rule; never the forge's own text. Always there for refused, absent for unknown. A text and no list of
  /// words: it begins with a rule's name, or is a whole sentence, and a client shows what it does not know as it
  /// stands. The names: NotInProfile, NoSuchPullRequest, NoSuchThread, CredentialRefused, Unreachable and any other
  /// refusal of the forge's adapter; MovedSinceReview, NoSuchPush, PlaceUnreachable, ResolveUnsupported,
  /// MissingForgeToken, ForgeAdapterMissing and any other reason why a place cannot be read; at a waiting push also
  /// TextRefused, TooLarge, AnchorOutsideBlob, NotARegularFile, FixOutsideAnchor, OldSideFix and IdReused. A name may
  /// be followed by ": " and a detail. Where the task lost a right, or its project no longer lets the item go at once,
  /// it is a whole sentence instead.
  final String? reason;

  Map<String, Object?> toJson() => {'outcome': outcome, 'reason': ?reason};

  @override
  String toString() => 'HeldItemUndelivered(outcome, reason)';
}

/// The known words; a later version may add one.
abstract final class HeldItemUndeliveredOutcome {
  static const refused = 'refused';
  static const unknown = 'unknown';

  static const values = [refused, unknown];
}

/// The answer of HeldItems.
final class HeldItemsAnswer {
  const HeldItemsAnswer({required this.items, this.cursor, this.unreadable});

  factory HeldItemsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldItemsAnswer(
      items: members.required('items', Members.listOf(HeldItem.fromJson)),
      cursor: members.optional('cursor', Members.text),
      unreadable: members.optional('unreadable', Members.listOf(Members.text)),
    );
  }

  final List<HeldItem> items;

  /// The next page's cursor; absent on the last page.
  final String? cursor;

  /// Without a task: each entry of the hold store whose journal cannot be read, or that is no task's, by name; its
  /// items are left out and every other task's listed. Absent when every journal was read.
  final List<String>? unreadable;

  Map<String, Object?> toJson() => {
    'items': [for (final e1 in items) e1.toJson()],
    'cursor': ?cursor,
    'unreadable': ?unreadable,
  };

  @override
  String toString() => 'HeldItemsAnswer(items, cursor, unreadable)';
}

/// The request of HeldItems.
final class HeldItemsRequest {
  const HeldItemsRequest({this.task, this.cursor});

  factory HeldItemsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldItemsRequest(
      task: members.optional('task', Members.text),
      cursor: members.optional('cursor', Members.text),
    );
  }

  /// A task's name; absent lists every task's items on this machine.
  final String? task;

  /// From a previous answer's cursor; absent for the first page.
  final String? cursor;

  Map<String, Object?> toJson() => {'task': ?task, 'cursor': ?cursor};

  @override
  String toString() => 'HeldItemsRequest(task, cursor)';
}

/// A host forge review, observed with this account's person token.
final class HostPullRequest {
  const HostPullRequest({
    required this.repository,
    required this.number,
    required this.title,
    required this.head,
    required this.author,
    required this.committer,
    required this.trailers,
    required this.state,
  });

  factory HostPullRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostPullRequest(
      repository: members.required('repository', Members.text),
      number: members.required('number', Members.whole),
      title: members.required('title', Members.text),
      head: members.required('head', Members.text),
      author: members.required('author', Members.text),
      committer: members.required('committer', Members.text),
      trailers: members.required('trailers', Members.listOf(Members.text)),
      state: members.required('state', Members.text),
    );
  }

  /// The repository key in project.yml, not the forge's display name.
  final String repository;

  final int number;

  /// Outside text for plain-text display: controls and line separators removed, at most 1000 code points.
  final String title;

  /// A full 40- or 64-digit lowercase hexadecimal commit id.
  final String head;

  /// Makers of exactly head, read from the local mirror or the head fetched from the host's forge into Porelo's own
  /// store, never from the forge's user fields. Author, committer and each trailer are shown text cut to 1000 code
  /// points.
  final String author;

  final String committer;

  /// At most 50 Assisted-by, Co-Authored-By and Porelo-Gate trailers, unfolded by git.
  ///
  /// `Porelo-Gate: none` is on each commit made in a task without a gate, written by the commit hook of the program
  /// that runs the task. It is a notice, not proof: whoever takes the work out can remove it.
  final List<String> trailers;

  /// open, merged or closed. These are observations, not signature or approval judgments.
  final String state;

  Map<String, Object?> toJson() => {
    'repository': repository,
    'number': number,
    'title': title,
    'head': head,
    'author': author,
    'committer': committer,
    'trailers': trailers,
    'state': state,
  };

  @override
  String toString() => 'HostPullRequest(repository, number, title, head, author, committer, trailers, state)';
}

/// A carried repository whose reviews could not be read this round while the others' were.
final class HostPullRequestRefusal {
  const HostPullRequestRefusal({
    required this.repository,
    required this.reason,
    this.status,
    this.path,
    required this.message,
  });

  factory HostPullRequestRefusal.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostPullRequestRefusal(
      repository: members.required('repository', Members.text),
      reason: members.required('reason', Members.text),
      status: members.optional('status', Members.whole),
      path: members.optional('path', Members.text),
      message: members.required('message', Members.text),
    );
  }

  /// The repository key in project.yml.
  final String repository;

  /// forge-access (the forge says its copy is not there for the person: not made yet or the person is not admitted),
  /// forge (the forge or its adapter did not answer), forge-answer (the answer cannot be taken, or a review is found in
  /// neither ended list), or not-carried (an earlier row of a repository the host no longer carries).
  final String reason;

  /// The forge's HTTP status; always absent, since the forge is asked through its adapter, which gives none.
  final int? status;

  /// The path asked; always absent for the same reason.
  final String? path;

  /// Porelo's words with what to do; never the forge's words, an address or the token.
  final String message;

  Map<String, Object?> toJson() => {
    'repository': repository,
    'reason': reason,
    'status': ?status,
    'path': ?path,
    'message': message,
  };

  @override
  String toString() => 'HostPullRequestRefusal(repository, reason, status, path, message)';
}

/// The answer of Landed.
final class LandedAnswer {
  const LandedAnswer({required this.landed, required this.commit, required this.detail, this.endUnkept});

  factory LandedAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LandedAnswer(
      landed: members.required('landed', Members.flag),
      commit: members.required('commit', Members.text),
      detail: members.required('detail', Members.text),
      endUnkept: members.optional('endUnkept', Members.text),
    );
  }

  final bool landed;

  final String commit;

  final String detail;

  /// It landed, but the push's end could not be kept for the task that pushed it: a sentence for a person, saying so.
  /// Absent when the end was kept, there was none to keep, or it did not land.
  final String? endUnkept;

  Map<String, Object?> toJson() => {'landed': landed, 'commit': commit, 'detail': detail, 'endUnkept': ?endUnkept};

  @override
  String toString() => 'LandedAnswer(landed, commit, detail, endUnkept)';
}

/// The request of Landed.
final class LandedRequest {
  const LandedRequest({
    required this.project,
    this.upstream,
    this.repository,
    required this.name,
    required this.branch,
  });

  factory LandedRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LandedRequest(
      project: members.required('project', Members.text),
      upstream: members.optional('upstream', Members.text),
      repository: members.optional('repository', Members.text),
      name: members.required('name', Members.text),
      branch: members.required('branch', Members.text),
    );
  }

  final String project;

  final String? upstream;

  /// Which repository of the project. Default: the project's own.
  final String? repository;

  final String name;

  /// The upstream branch it was merged onto. Required.
  final String branch;

  Map<String, Object?> toJson() => {
    'project': project,
    'upstream': ?upstream,
    'repository': ?repository,
    'name': name,
    'branch': branch,
  };

  @override
  String toString() => 'LandedRequest(project, upstream, repository, name, branch)';
}

/// An open thread, as ReviewOpen counts it.
final class OpenPoint {
  const OpenPoint({required this.thread, this.path, this.line, required this.lastBy, required this.lastAt});

  factory OpenPoint.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return OpenPoint(
      thread: members.required('thread', Members.text),
      path: members.optional('path', Members.text),
      line: members.optional('line', Members.whole),
      lastBy: members.required('lastBy', Members.text),
      lastAt: members.required('lastAt', Members.text),
    );
  }

  final String thread;

  /// The file the thread is on; absent for a thread on the whole push.
  final String? path;

  /// The thread's first line on that file; absent with path.
  final int? line;

  /// Who wrote the thread's last item: "owner account", "task <id>", or the forge's login; a task's item no certified
  /// key signed reads "task <id>, unsigned".
  final String lastBy;

  /// When the thread's last item was written. An item written before items carried a time reads as the time its push
  /// started waiting.
  final String lastAt;

  Map<String, Object?> toJson() => {'thread': thread, 'path': ?path, 'line': ?line, 'lastBy': lastBy, 'lastAt': lastAt};

  @override
  String toString() => 'OpenPoint(thread, path, line, lastBy, lastAt)';
}

/// The answer of Pending.
final class PendingAnswer {
  const PendingAnswer({required this.mirror, required this.mode, required this.seededFrom, required this.pending});

  factory PendingAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PendingAnswer(
      mirror: members.required('mirror', Members.text),
      mode: members.required('mode', Members.text),
      seededFrom: members.required('seededFrom', Members.text),
      pending: members.required('pending', Members.listOf(PendingPush.fromJson)),
    );
  }

  /// Path to the bare mirror the agent pushes into.
  final String mirror;

  /// offline, gatekeeping or online.
  final String mode;

  /// Where the mirror was seeded from, or "" when it was not.
  final String seededFrom;

  final List<PendingPush> pending;

  Map<String, Object?> toJson() => {
    'mirror': mirror,
    'mode': mode,
    'seededFrom': seededFrom,
    'pending': [for (final e1 in pending) e1.toJson()],
  };

  @override
  String toString() => 'PendingAnswer(mirror, mode, seededFrom, pending)';
}

/// The answer of PendingBundle.
final class PendingBundleAnswer {
  const PendingBundleAnswer({required this.bundle, required this.bytes});

  factory PendingBundleAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PendingBundleAnswer(
      bundle: members.required('bundle', Members.text),
      bytes: members.required('bytes', Members.whole),
    );
  }

  /// The bundle, base64.
  final String bundle;

  final int bytes;

  Map<String, Object?> toJson() => {'bundle': bundle, 'bytes': bytes};

  @override
  String toString() => 'PendingBundleAnswer(bundle, bytes)';
}

/// The request of PendingBundle.
final class PendingBundleRequest {
  const PendingBundleRequest({required this.project, this.upstream, this.repository, required this.name, this.branch});

  factory PendingBundleRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PendingBundleRequest(
      project: members.required('project', Members.text),
      upstream: members.optional('upstream', Members.text),
      repository: members.optional('repository', Members.text),
      name: members.required('name', Members.text),
      branch: members.optional('branch', Members.text),
    );
  }

  final String project;

  final String? upstream;

  /// Which repository of the project. Default: the project's own.
  final String? repository;

  final String name;

  /// No longer used: the bundle leaves out what any branch in the mirror holds, whatever branch it is merged onto.
  final String? branch;

  Map<String, Object?> toJson() => {
    'project': project,
    'upstream': ?upstream,
    'repository': ?repository,
    'name': name,
    'branch': ?branch,
  };

  @override
  String toString() => 'PendingBundleRequest(project, upstream, repository, name, branch)';
}

/// A push waiting at the gate for a decision.
final class PendingPush {
  const PendingPush({
    required this.name,
    required this.commit,
    required this.subject,
    required this.waiting,
    required this.at,
    required this.fetch,
    this.alreadyUpstream,
    this.author,
    this.committer,
    this.trailers,
    this.message,
    this.arrival,
    this.target,
    this.runtime,
    this.lacks,
    this.weaker = true,
  });

  factory PendingPush.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PendingPush(
      name: members.required('name', Members.text),
      commit: members.required('commit', Members.text),
      subject: members.required('subject', Members.text),
      waiting: members.required('waiting', Members.text),
      at: members.required('at', Members.text),
      fetch: members.required('fetch', Members.text),
      alreadyUpstream: members.optional('alreadyUpstream', Members.flag),
      author: members.optional('author', Members.text),
      committer: members.optional('committer', Members.text),
      trailers: members.optional('trailers', Members.listOf(Members.text)),
      message: members.optional('message', Members.text),
      arrival: members.optional('arrival', Members.text),
      target: members.optional('target', WorkTarget.fromJson),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
      weaker: members.optional('weaker', Members.flag) ?? true,
    );
  }

  /// What Review, Approve and Reject take: the task's name for its own push, "<task>-rescued" for work rescued from it.
  /// The first lies in the mirror under refs/porelo/incoming/<task>, the second under refs/porelo/rescued/<task>. Take
  /// the ref from fetch, never put together from the name.
  final String name;

  final String commit;

  /// First line of the commit message.
  final String subject;

  /// How long it has been waiting, as words: "4 minutes".
  final String waiting;

  /// When it arrived, ISO-8601.
  final String at;

  /// The `git fetch` that brings this push into a person's own clone of the repository, over their ssh, as "git fetch
  /// ssh://<user>@<host><mirror> refs/porelo/incoming/<name>:refs/remotes/porelo/<name>"; for rescued work,
  /// "<task>-rescued", from refs/porelo/rescued/<task>. The host is this machine's own name; a client that reached it
  /// by another may put that one in. Reading only: the work is the agent's and not reviewed - say to open it in the
  /// IDE's safe mode, and never to build or test it outside a container.
  final String fetch;

  /// Whether the upstream already has this work: somebody pushed it there by hand, past the gate, as the last
  /// measurement of the upstream found. Reject refuses it without 'force'. Absent from a daemon before this field.
  final bool? alreadyUpstream;

  /// Who made the head commit, "name <email>" as git has them, and its message's trailer lines, unfolded, as git reads
  /// them ("Assisted-by: ..."). Shown as they come, never judged here. Absent from a daemon before these fields, for a
  /// ref that is not a commit, and when the ref has moved past `commit`. Each is cut at 1000 code points, and at most
  /// 50 trailers are given.
  final String? author;

  final String? committer;

  final List<String>? trailers;

  /// The head commit's whole message, cut at 16384 code points: a Co-Authored-By outside git's trailer block is in no
  /// trailer line, and is here. Absent where author is, and when git's answer could not be matched to the commit.
  final String? message;

  /// What the gate decided when this commit arrived, as the account's event log records it: "accepted" when the task's
  /// certificate judged it, "accepted, unsigned" when the task has none and nothing could judge it. A checker's
  /// verdict, never the task's word. Absent when no arrival of this commit is recorded, and from a daemon before this
  /// field. Text for a person, shown and not parsed: today "accepted" or "accepted, unsigned", and an open set.
  final String? arrival;

  /// Where Approve brings this work when its request names neither an upstream nor a branch: the target recorded at the
  /// task's start, or for work without a record the one its repository's entry gives. Absent in an offline project
  /// alone.
  final WorkTarget? target;

  /// As Task.runtime of TaskControl, as it stood when this push arrived. Absent, it is not known.
  final String? runtime;

  /// As Task.lacks of TaskControl, as it stood when this push arrived. Empty, it lacked none; absent, nothing is known.
  final List<String>? lacks;

  /// As Task.weaker of TaskControl, as it stood when this push arrived. Absent, it reads as true.
  final bool weaker;

  Map<String, Object?> toJson() => {
    'name': name,
    'commit': commit,
    'subject': subject,
    'waiting': waiting,
    'at': at,
    'fetch': fetch,
    'alreadyUpstream': ?alreadyUpstream,
    'author': ?author,
    'committer': ?committer,
    'trailers': ?trailers,
    'message': ?message,
    'arrival': ?arrival,
    'target': ?target?.toJson(),
    'runtime': ?runtime,
    'lacks': ?lacks,
    'weaker': weaker,
  };

  @override
  String toString() =>
      'PendingPush(name, commit, subject, waiting, at, fetch, alreadyUpstream, author, committer, trailers, message, arrival, target, runtime, lacks, weaker)';
}

/// The request of Pending.
final class PendingRequest {
  const PendingRequest({required this.project, this.upstream, this.repository});

  factory PendingRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PendingRequest(
      project: members.required('project', Members.text),
      upstream: members.optional('upstream', Members.text),
      repository: members.optional('repository', Members.text),
    );
  }

  /// Project NAME, as Projects.name gives it.
  final String project;

  /// Upstream to gate against. Default: the project's own.
  final String? upstream;

  /// Which repository of the project. Default: the project's own.
  final String? repository;

  Map<String, Object?> toJson() => {'project': project, 'upstream': ?upstream, 'repository': ?repository};

  @override
  String toString() => 'PendingRequest(project, upstream, repository)';
}

/// The answer of PullRequests.
final class PullRequestsAnswer {
  const PullRequestsAnswer({required this.pullRequests, required this.ended, this.refused, this.paged});

  factory PullRequestsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PullRequestsAnswer(
      pullRequests: members.required('pullRequests', Members.listOf(HostPullRequest.fromJson)),
      ended: members.required('ended', Members.listOf(HostPullRequest.fromJson)),
      refused: members.optional('refused', Members.listOf(HostPullRequestRefusal.fromJson)),
      paged: members.optional('paged', PullRequestsPaged.fromJson),
    );
  }

  final List<HostPullRequest> pullRequests;

  final List<HostPullRequest> ended;

  final List<HostPullRequestRefusal>? refused;

  final PullRequestsPaged? paged;

  Map<String, Object?> toJson() => {
    'pullRequests': [for (final e1 in pullRequests) e1.toJson()],
    'ended': [for (final e1 in ended) e1.toJson()],
    if (refused case final v1?) 'refused': [for (final e2 in v1) e2.toJson()],
    'paged': ?paged?.toJson(),
  };

  @override
  String toString() => 'PullRequestsAnswer(pullRequests, ended, refused, paged)';
}

/// The answer of PullRequestsPage.
final class PullRequestsPageAnswer {
  const PullRequestsPageAnswer({required this.pullRequests, required this.ended, this.next});

  factory PullRequestsPageAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PullRequestsPageAnswer(
      pullRequests: members.required('pullRequests', Members.listOf(HostPullRequest.fromJson)),
      ended: members.required('ended', Members.listOf(HostPullRequest.fromJson)),
      next: members.optional('next', Members.whole),
    );
  }

  final List<HostPullRequest> pullRequests;

  final List<HostPullRequest> ended;

  /// Where the next page starts; absent when this page ends the reading.
  final int? next;

  Map<String, Object?> toJson() => {
    'pullRequests': [for (final e1 in pullRequests) e1.toJson()],
    'ended': [for (final e1 in ended) e1.toJson()],
    'next': ?next,
  };

  @override
  String toString() => 'PullRequestsPageAnswer(pullRequests, ended, next)';
}

/// The request of PullRequestsPage.
final class PullRequestsPageRequest {
  const PullRequestsPageRequest({required this.project, required this.reading, required this.from});

  factory PullRequestsPageRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PullRequestsPageRequest(
      project: members.required('project', Members.text),
      reading: members.required('reading', Members.text),
      from: members.required('from', Members.whole),
    );
  }

  final String project;

  /// PullRequests.paged.reading or WatchPullRequests.paged.reading.
  final String reading;

  /// paged.next, or a page's next. A position at or past the reading's last row, or below 0, answers InvalidParameter
  /// naming from.
  final int from;

  Map<String, Object?> toJson() => {'project': project, 'reading': reading, 'from': from};

  @override
  String toString() => 'PullRequestsPageRequest(project, reading, from)';
}

/// How much of a PullRequests reading or a WatchPullRequests snapshot there is when its reply holds only the first
/// rows.
final class PullRequestsPaged {
  const PullRequestsPaged({required this.reading, required this.pullRequests, required this.ended, required this.next});

  factory PullRequestsPaged.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PullRequestsPaged(
      reading: members.required('reading', Members.text),
      pullRequests: members.required('pullRequests', Members.whole),
      ended: members.required('ended', Members.whole),
      next: members.required('next', Members.whole),
    );
  }

  /// Names the reading, which the daemon keeps ten minutes for PullRequestsPage: 32 lowercase hexadecimal digits.
  final String reading;

  /// How many rows the reading holds in pullRequests and in ended.
  final int pullRequests;

  final int ended;

  /// Where the next page starts, as PullRequestsPage.from.
  final int next;

  Map<String, Object?> toJson() => {'reading': reading, 'pullRequests': pullRequests, 'ended': ended, 'next': next};

  @override
  String toString() => 'PullRequestsPaged(reading, pullRequests, ended, next)';
}

/// The request of PullRequests.
final class PullRequestsRequest {
  const PullRequestsRequest({required this.project});

  factory PullRequestsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PullRequestsRequest(project: members.required('project', Members.text));
  }

  final String project;

  Map<String, Object?> toJson() => {'project': project};

  @override
  String toString() => 'PullRequestsRequest(project)';
}

/// The answer of PushToCentral.
final class PushToCentralAnswer {
  const PushToCentralAnswer({this.repository, this.stage, this.pushed, this.upToDate});

  factory PushToCentralAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PushToCentralAnswer(
      repository: members.optional('repository', Members.text),
      stage: members.optional('stage', Members.text),
      pushed: members.optional('pushed', Members.listOf(Members.text)),
      upToDate: members.optional('upToDate', Members.listOf(Members.text)),
    );
  }

  final String? repository;

  final String? stage;

  final List<String>? pushed;

  final List<String>? upToDate;

  Map<String, Object?> toJson() => {
    'repository': ?repository,
    'stage': ?stage,
    'pushed': ?pushed,
    'upToDate': ?upToDate,
  };

  @override
  String toString() => 'PushToCentralAnswer(repository, stage, pushed, upToDate)';
}

/// The request of PushToCentral.
final class PushToCentralRequest {
  const PushToCentralRequest({required this.project, this.repositories});

  factory PushToCentralRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PushToCentralRequest(
      project: members.required('project', Members.text),
      repositories: members.optional('repositories', Members.listOf(Members.text)),
    );
  }

  final String project;

  final List<String>? repositories;

  Map<String, Object?> toJson() => {'project': project, 'repositories': ?repositories};

  @override
  String toString() => 'PushToCentralRequest(project, repositories)';
}

/// The answer of Reject.
final class RejectAnswer {
  const RejectAnswer({required this.rejected, required this.told, this.endUnkept});

  factory RejectAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RejectAnswer(
      rejected: members.required('rejected', Members.text),
      told: members.required('told', Members.flag),
      endUnkept: members.optional('endUnkept', Members.text),
    );
  }

  final String rejected;

  final bool told;

  final String? endUnkept;

  Map<String, Object?> toJson() => {'rejected': rejected, 'told': told, 'endUnkept': ?endUnkept};

  @override
  String toString() => 'RejectAnswer(rejected, told, endUnkept)';
}

/// The request of Reject.
final class RejectRequest {
  const RejectRequest({
    required this.project,
    this.upstream,
    this.repository,
    required this.name,
    required this.reviewed,
    this.reason,
    this.force,
  });

  factory RejectRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RejectRequest(
      project: members.required('project', Members.text),
      upstream: members.optional('upstream', Members.text),
      repository: members.optional('repository', Members.text),
      name: members.required('name', Members.text),
      reviewed: members.required('reviewed', Members.text),
      reason: members.optional('reason', Members.text),
      force: members.optional('force', Members.flag),
    );
  }

  final String project;

  final String? upstream;

  final String? repository;

  final String name;

  /// The full lowercase 40- or 64-digit commit the person reviewed, as Review.commit answers it. Only it is discarded:
  /// refused as NewerPushWaits when the push is no longer that commit, so what goes is what was read.
  final String reviewed;

  final String? reason;

  final bool? force;

  Map<String, Object?> toJson() => {
    'project': project,
    'upstream': ?upstream,
    'repository': ?repository,
    'name': name,
    'reviewed': reviewed,
    'reason': ?reason,
    'force': ?force,
  };

  @override
  String toString() => 'RejectRequest(project, upstream, repository, name, reviewed, reason, force)';
}

/// The answer of Reply.
final class ReplyAnswer {
  const ReplyAnswer({required this.guid, required this.thread});

  factory ReplyAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReplyAnswer(guid: members.required('guid', Members.text), thread: members.required('thread', Members.text));
  }

  final String guid;

  final String thread;

  Map<String, Object?> toJson() => {'guid': guid, 'thread': thread};

  @override
  String toString() => 'ReplyAnswer(guid, thread)';
}

/// The request of Reply.
final class ReplyRequest {
  const ReplyRequest({
    required this.project,
    required this.repository,
    required this.name,
    required this.commit,
    required this.thread,
    required this.text,
    this.id,
  });

  factory ReplyRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReplyRequest(
      project: members.required('project', Members.text),
      repository: members.required('repository', Members.text),
      name: members.required('name', Members.text),
      commit: members.required('commit', Members.text),
      thread: members.required('thread', Members.text),
      text: members.required('text', Members.text),
      id: members.optional('id', Members.text),
    );
  }

  final String project;

  final String repository;

  final String name;

  /// The full commit the caller reviewed; refused as MovedSinceReview when the push moved past it.
  final String commit;

  /// The thread's id, as Comment or Comments gave it.
  final String thread;

  final String text;

  /// A retry id, as for Comment.
  final String? id;

  Map<String, Object?> toJson() => {
    'project': project,
    'repository': repository,
    'name': name,
    'commit': commit,
    'thread': thread,
    'text': text,
    'id': ?id,
  };

  @override
  String toString() => 'ReplyRequest(project, repository, name, commit, thread, text, id)';
}

/// The answer of ResolveThread.
final class ResolveThreadAnswer {
  const ResolveThreadAnswer({required this.thread, required this.state});

  factory ResolveThreadAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ResolveThreadAnswer(
      thread: members.required('thread', Members.text),
      state: members.required('state', Members.text),
    );
  }

  final String thread;

  /// open or resolved.
  final String state;

  Map<String, Object?> toJson() => {'thread': thread, 'state': state};

  @override
  String toString() => 'ResolveThreadAnswer(thread, state)';
}

/// The request of ResolveThread.
final class ResolveThreadRequest {
  const ResolveThreadRequest({
    required this.project,
    required this.repository,
    required this.name,
    required this.thread,
    this.reopen,
  });

  factory ResolveThreadRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ResolveThreadRequest(
      project: members.required('project', Members.text),
      repository: members.required('repository', Members.text),
      name: members.required('name', Members.text),
      thread: members.required('thread', Members.text),
      reopen: members.optional('reopen', Members.flag),
    );
  }

  final String project;

  final String repository;

  final String name;

  final String thread;

  /// Opens the thread again instead. Default: false.
  final bool? reopen;

  Map<String, Object?> toJson() => {
    'project': project,
    'repository': repository,
    'name': name,
    'thread': thread,
    'reopen': ?reopen,
  };

  @override
  String toString() => 'ResolveThreadRequest(project, repository, name, thread, reopen)';
}

/// The answer of Review.
final class ReviewAnswer {
  const ReviewAnswer({
    this.commit,
    required this.base,
    this.baseBranch,
    required this.diff,
    required this.log,
    this.commits,
    required this.files,
    this.asked,
    this.arrival,
    this.cut,
    this.paged,
    this.warnings,
    this.outsideSources,
    this.runtime,
    this.lacks,
    this.weaker = true,
  });

  factory ReviewAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewAnswer(
      commit: members.optional('commit', Members.text),
      base: members.required('base', Members.text),
      baseBranch: members.optional('baseBranch', Members.text),
      diff: members.required('diff', Members.text),
      log: members.required('log', Members.text),
      commits: members.optional('commits', Members.listOf(ReviewCommit.fromJson)),
      files: members.required('files', Members.listOf(ReviewFile.fromJson)),
      asked: members.optional('asked', Members.text),
      arrival: members.optional('arrival', Members.text),
      cut: members.optional('cut', ReviewCut.fromJson),
      paged: members.optional('paged', ReviewPaged.fromJson),
      warnings: members.optional('warnings', Members.listOf(Members.text)),
      outsideSources: members.optional('outsideSources', Members.listOf(Members.text)),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
      weaker: members.optional('weaker', Members.flag) ?? true,
    );
  }

  /// The full commit whose evidence is returned, for Approve.commit. Absent from older daemons.
  final String? commit;

  /// The full commit the review was read against, "" for the whole history to commit: what ReviewPage.against takes. It
  /// is the commit that the request's against, or its default, stood for when the review was read, so it can lie
  /// outside commit's history. diff and files start where the two last met, or at base itself where they never met; log
  /// and commits hold what base lacks.
  ///
  /// A client that needs the files' old side fetches baseBranch from the mirror and looks for base in its history. It
  /// need not be there: the branch can have been rewritten since, and a start on landed work, on a pull request or on
  /// another task's branch has a base no branch need hold. For such a start alone the mirror has
  /// refs/porelo/base/<task>, <task> being name, or for rescued work the task it was rescued from. It stays while the
  /// push waits or its rescued work is kept, also after the task was removed; a new task of the same name takes it over
  /// once the earlier one's work landed. It holds the commit the task started on, which need not be base: compare the
  /// two, and where base is in neither place, say so rather than compare with another commit.
  final String base;

  /// The short name of the branch base was read from, "main" and not "refs/heads/main"; for a start on landed work, on
  /// a pull request or on another task's branch, the branch its start recorded. It never says that the task started
  /// there: a task without a recorded start is read against the branch the mirror's HEAD names.
  ///
  /// Absent where the request named against, where base is "", and for a task without a recorded start whose mirror's
  /// HEAD names no branch or a task's own. Given in every other case.
  final String? baseBranch;

  /// Unified diff, in the order of files: the dangerous first, reformatting and generated files last.
  final String diff;

  /// Commit log over the same range: every commit it lists is in diff and files.
  final String log;

  /// The same commits, newest first, each with who made it. Absent from a daemon before this field.
  final List<ReviewCommit>? commits;

  /// What the push changes, ranked; the diff shows them in this order.
  final List<ReviewFile> files;

  /// What the task that pushed this was asked, to show before the files - never compared with them. "" when it was
  /// started without an instruction; absent when the task is gone from this machine.
  final String? asked;

  /// What the gate decided when the waiting commit arrived, as PendingPush.arrival says it. Absent when no arrival of
  /// it is recorded, and from a daemon before this field. Text for a person, shown and not parsed: today "accepted" or
  /// "accepted, unsigned", and an open set.
  final String? arrival;

  /// Present when diff is not the whole patch: the reply would not fit one message. diff then ends at a file boundary
  /// and never holds part of a file. files, their ranks and log stay whole; the ranking was made from the whole change.
  /// Absent when diff is whole, and from a daemon before this field.
  final ReviewCut? cut;

  /// Present when files, commits, log or diff holds only its first page; ReviewPage gives the rest. Absent when all of
  /// it is here.
  final ReviewPaged? paged;

  /// Lines of text for a person, one for each: an installed forge adapter gave no usable describe, so what it declares
  /// (the CI files it names) did not take part in the ranking; or the task started on landed work nobody accepted,
  /// which diff and log leave out, naming its commit. Absent when there is none to say.
  final List<String>? warnings;

  /// In a checkout Porelo made, the changed files that lie in no source's directory, which no repository gets. Absent
  /// when there are none.
  final List<String>? outsideSources;

  /// As Task.runtime of TaskControl, as it stood when this push arrived. Absent, it is not known.
  final String? runtime;

  /// As Task.lacks of TaskControl, as it stood when this push arrived. Empty, it lacked none; absent, nothing is known.
  final List<String>? lacks;

  /// As Task.weaker of TaskControl, as it stood when this push arrived. Absent, it reads as true.
  final bool weaker;

  Map<String, Object?> toJson() => {
    'commit': ?commit,
    'base': base,
    'baseBranch': ?baseBranch,
    'diff': diff,
    'log': log,
    if (commits case final v1?) 'commits': [for (final e2 in v1) e2.toJson()],
    'files': [for (final e1 in files) e1.toJson()],
    'asked': ?asked,
    'arrival': ?arrival,
    'cut': ?cut?.toJson(),
    'paged': ?paged?.toJson(),
    'warnings': ?warnings,
    'outsideSources': ?outsideSources,
    'runtime': ?runtime,
    'lacks': ?lacks,
    'weaker': weaker,
  };

  @override
  String toString() =>
      'ReviewAnswer(commit, base, baseBranch, diff, log, commits, files, asked, arrival, cut, paged, warnings, outsideSources, runtime, lacks, weaker)';
}

/// One commit of a pending push, with who made it.
final class ReviewCommit {
  const ReviewCommit({
    required this.commit,
    required this.subject,
    required this.author,
    required this.committer,
    required this.trailers,
    required this.message,
  });

  factory ReviewCommit.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewCommit(
      commit: members.required('commit', Members.text),
      subject: members.required('subject', Members.text),
      author: members.required('author', Members.text),
      committer: members.required('committer', Members.text),
      trailers: members.required('trailers', Members.listOf(Members.text)),
      message: members.required('message', Members.text),
    );
  }

  /// In full.
  final String commit;

  /// First line of the message.
  final String subject;

  /// "name <email>", as git has them.
  final String author;

  final String committer;

  /// The message's trailer lines, unfolded, as git reads them; empty when it has none. Subject, author, committer and
  /// each trailer are cut at 1000 code points, and at most 50 trailers are given.
  final List<String> trailers;

  /// The whole message, cut at 16384 code points; "" when git's answer could not be matched to each commit.
  final String message;

  Map<String, Object?> toJson() => {
    'commit': commit,
    'subject': subject,
    'author': author,
    'committer': committer,
    'trailers': trailers,
    'message': message,
  };

  @override
  String toString() => 'ReviewCommit(commit, subject, author, committer, trailers, message)';
}

/// Where a Review's diff was cut to fit one message.
final class ReviewCut {
  const ReviewCut({required this.shownFiles, required this.omittedFiles, required this.omitted, required this.command});

  factory ReviewCut.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewCut(
      shownFiles: members.required('shownFiles', Members.whole),
      omittedFiles: members.required('omittedFiles', Members.whole),
      omitted: members.required('omitted', Members.listOf(Members.text)),
      command: members.required('command', Members.listOf(Members.text)),
    );
  }

  /// Files whose patch is in diff, and files whose patch is not.
  final int shownFiles;

  final int omittedFiles;

  /// The omitted files' paths, in the diff's order: each is in Review.files with its rank.
  final List<String> omitted;

  /// The command that prints the whole review, patch included, on the daemon's machine.
  final List<String> command;

  Map<String, Object?> toJson() => {
    'shownFiles': shownFiles,
    'omittedFiles': omittedFiles,
    'omitted': omitted,
    'command': command,
  };

  @override
  String toString() => 'ReviewCut(shownFiles, omittedFiles, omitted, command)';
}

/// One file a pending push changes, as a person should meet it in a review.
///
/// Ranked by consequence, not by suspicion: nothing here detects anything. DANGEROUS is a fixed list of kinds Porelo
/// ships - a CI definition, a build script, a dependency manifest or lockfile, something that runs on checkout or when
/// the repository is opened, a file made executable, a symbolic link - and is named however small the change. GENERATED
/// and REFORMATTING are what is almost never the finding; they are moved to the end, never hidden, and a dangerous file
/// is never either.
final class ReviewFile {
  const ReviewFile({
    required this.path,
    required this.status,
    required this.added,
    required this.removed,
    this.addedIgnoringLineEndings,
    this.removedIgnoringLineEndings,
    required this.rank,
    required this.reason,
    this.origin,
  });

  factory ReviewFile.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewFile(
      path: members.required('path', Members.text),
      status: members.required('status', Members.text),
      added: members.required('added', Members.whole),
      removed: members.required('removed', Members.whole),
      addedIgnoringLineEndings: members.optional('addedIgnoringLineEndings', Members.whole),
      removedIgnoringLineEndings: members.optional('removedIgnoringLineEndings', Members.whole),
      rank: members.required('rank', Members.text),
      reason: members.required('reason', Members.text),
      origin: members.optional('origin', DeliveredOrigin.fromJson),
    );
  }

  /// Its path in the repository, after the change. A rename is a removal and an addition.
  final String path;

  /// A, M, D or T, as git reports it.
  final String status;

  /// Lines added and removed; -1 for a binary file.
  final int added;

  final int removed;

  /// Counts over the same range, with git's --ignore-space-at-eol; -1 for binary files. Absent from older daemons. This
  /// also ignores trailing spaces, not only CRLF changes.
  final int? addedIgnoringLineEndings;

  final int? removedIgnoringLineEndings;

  /// DANGEROUS, ORDINARY, GENERATED or REFORMATTING - the order to read them in.
  final String rank;

  /// Why it has that rank, in words; "" for an ORDINARY file.
  final String reason;

  /// The delivery this file came in through: its content at the push is exactly a file Porelo handed into the task, at
  /// any path. Absent for the agent's own work, and from older daemons.
  final DeliveredOrigin? origin;

  Map<String, Object?> toJson() => {
    'path': path,
    'status': status,
    'added': added,
    'removed': removed,
    'addedIgnoringLineEndings': ?addedIgnoringLineEndings,
    'removedIgnoringLineEndings': ?removedIgnoringLineEndings,
    'rank': rank,
    'reason': reason,
    'origin': ?origin?.toJson(),
  };

  @override
  String toString() =>
      'ReviewFile(path, status, added, removed, addedIgnoringLineEndings, removedIgnoringLineEndings, rank, reason, origin)';
}

/// The answer of ReviewOpen.
final class ReviewOpenAnswer {
  const ReviewOpenAnswer({
    this.pullRequest,
    this.head,
    required this.decision,
    this.rejectedBy,
    this.mergedCommit,
    this.mergedHead,
    this.decisionSince,
    required this.points,
    required this.findings,
    required this.held,
    required this.complete,
    this.reason,
    required this.version,
  });

  factory ReviewOpenAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewOpenAnswer(
      pullRequest: members.optional('pullRequest', Members.text),
      head: members.optional('head', Members.text),
      decision: members.required('decision', Members.text),
      rejectedBy: members.optional('rejectedBy', Members.text),
      mergedCommit: members.optional('mergedCommit', Members.text),
      mergedHead: members.optional('mergedHead', Members.text),
      decisionSince: members.optional('decisionSince', Members.text),
      points: members.required('points', Members.listOf(OpenPoint.fromJson)),
      findings: members.required('findings', Members.whole),
      held: members.required('held', Members.whole),
      complete: members.required('complete', Members.flag),
      reason: members.optional('reason', Members.text),
      version: members.required('version', Members.text),
    );
  }

  /// The address of the pull request the answer is about, as Place.pullRequest takes it: asked again by it, a pull
  /// request no longer open from the task's branch still answers MERGED or CLOSED. Absent at a gate push.
  final String? pullRequest;

  /// The commit reviewed at the place: at the gate the push's waiting head, on a pull request its head, for a MERGED
  /// one the head that merged. Absent when nothing stands there any more.
  final String? head;

  /// At the gate: OPEN while the push waits, RETURNED after a Reject that carried open threads, REJECTED after one that
  /// carried none, APPROVED when Approve forwarded it, LANDED when Landed found it merged elsewhere. On a pull request:
  /// OPEN, APPROVED (an approving review stands), MERGED, CLOSED (unmerged).
  ///
  /// One of [ReviewOpenDecision], or a word this code does not know.
  final String decision;

  /// The task that rejected the push, by its name: set exactly when decision is RETURNED or REJECTED and a task holding
  /// the right reject made it, with decisionSince the time it did. Absent when the owner account rejected, and for
  /// every other decision. The event log's rejected entry names the same task in its detail.
  final String? rejectedBy;

  /// The forwarded commit at the gate, the merge commit on a pull request; absent until one exists.
  final String? mergedCommit;

  /// The branch that commit went onto, at both places, such as "main"; absent with mergedCommit.
  final String? mergedHead;

  /// When the current decision began: at the gate when the push started waiting or when its Reject, Approve or Landed
  /// was recorded; on a pull request when it was merged or closed, and absent while it is OPEN or APPROVED, since the
  /// forge does not say when its head was pushed. Absent also when complete is false for a missing time.
  final String? decisionSince;

  /// Open threads whose last item is not the asking task's: at a gate push not written by that task, on a pull request
  /// not by the forge instance's account. Resolved threads and held items are none.
  final List<OpenPoint> points;

  /// Findings no one answered, counted apart from points.
  final int findings;

  /// Review items held back from the run at this place, the released ones that did not arrive included.
  final int held;

  /// False when part of the answer could not be read; reason then says which part.
  final bool complete;

  /// Why complete is false; absent when complete. TimeMissing: a forge answered no time for an item. JournalUnreadable:
  /// the review journal could not be read, so findings is 0. On a pull request also RateLimited (the forge asked to
  /// wait before every page was read), PagePartial (a page was cut short) and PageRefused (a page broke the review
  /// profile and was not read).
  final String? reason;

  /// A digest of this answer; equal versions are equal answers.
  final String version;

  Map<String, Object?> toJson() => {
    'pullRequest': ?pullRequest,
    'head': ?head,
    'decision': decision,
    'rejectedBy': ?rejectedBy,
    'mergedCommit': ?mergedCommit,
    'mergedHead': ?mergedHead,
    'decisionSince': ?decisionSince,
    'points': [for (final e1 in points) e1.toJson()],
    'findings': findings,
    'held': held,
    'complete': complete,
    'reason': ?reason,
    'version': version,
  };

  @override
  String toString() =>
      'ReviewOpenAnswer(pullRequest, head, decision, rejectedBy, mergedCommit, mergedHead, decisionSince, points, findings, held, complete, reason, version)';
}

/// The known words; a later version may add one.
abstract final class ReviewOpenDecision {
  static const open = 'OPEN';
  static const returned = 'RETURNED';
  static const rejected = 'REJECTED';
  static const landed = 'LANDED';
  static const approved = 'APPROVED';
  static const merged = 'MERGED';
  static const closed = 'CLOSED';

  static const values = [open, returned, rejected, landed, approved, merged, closed];
}

/// The request of ReviewOpen.
final class ReviewOpenRequest {
  const ReviewOpenRequest({required this.project, required this.place, this.task});

  factory ReviewOpenRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewOpenRequest(
      project: members.required('project', Members.text),
      place: members.required('place', Place.fromJson),
      task: members.optional('task', Members.text),
    );
  }

  final String project;

  final Place place;

  /// The task whose run asks; required for pullRequest and ownPullRequest, whose side and held items are its. Absent at
  /// a gate push it is the task that pushed. The answer follows that task's recorded parts.
  final String? task;

  Map<String, Object?> toJson() => {'project': project, 'place': place.toJson(), 'task': ?task};

  @override
  String toString() => 'ReviewOpenRequest(project, place, task)';
}

/// The answer of ReviewPage.
final class ReviewPageAnswer {
  const ReviewPageAnswer({this.files, this.commits, this.text, this.next});

  factory ReviewPageAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewPageAnswer(
      files: members.optional('files', Members.listOf(ReviewFile.fromJson)),
      commits: members.optional('commits', Members.listOf(ReviewCommit.fromJson)),
      text: members.optional('text', Members.text),
      next: members.optional('next', Members.whole),
    );
  }

  /// The one that matches part; the others absent.
  final List<ReviewFile>? files;

  final List<ReviewCommit>? commits;

  final String? text;

  /// Where this part's next page starts; absent when this page ends it.
  final int? next;

  Map<String, Object?> toJson() => {
    if (files case final v1?) 'files': [for (final e2 in v1) e2.toJson()],
    if (commits case final v1?) 'commits': [for (final e2 in v1) e2.toJson()],
    'text': ?text,
    'next': ?next,
  };

  @override
  String toString() => 'ReviewPageAnswer(files, commits, text, next)';
}

/// The request of ReviewPage.
final class ReviewPageRequest {
  const ReviewPageRequest({
    required this.project,
    this.upstream,
    this.repository,
    required this.name,
    required this.commit,
    required this.against,
    required this.ignoreLineEndings,
    required this.part,
    required this.from,
  });

  factory ReviewPageRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewPageRequest(
      project: members.required('project', Members.text),
      upstream: members.optional('upstream', Members.text),
      repository: members.optional('repository', Members.text),
      name: members.required('name', Members.text),
      commit: members.required('commit', Members.text),
      against: members.required('against', Members.text),
      ignoreLineEndings: members.required('ignoreLineEndings', Members.flag),
      part: members.required('part', Members.text),
      from: members.required('from', Members.whole),
    );
  }

  final String project;

  final String? upstream;

  final String? repository;

  final String name;

  /// Review.commit; refused as MovedSinceReview when the push has moved since, so every page is of one commit.
  final String commit;

  /// Review.base: log and commits are of <against>..<commit>, diff and files of <against>...<commit>, or of the two as
  /// they stand where they never met; all of the whole history to commit when "". Never a default resolved again, so a
  /// base that moved since Review cannot change the pages; anything but "" or a full commit is refused as
  /// InvalidParameter naming against.
  final String against;

  /// As Review was asked with it.
  final bool ignoreLineEndings;

  /// "files", "commits", "log" or "diff"; another is refused as InvalidParameter naming part.
  final String part;

  /// Where this page starts: Review.paged's next for the part, or a page's next. A position the daemon did not give -
  /// past the part's end, or not at the start of an entry, a line, or for diff a file - is refused as InvalidParameter
  /// naming from.
  final int from;

  Map<String, Object?> toJson() => {
    'project': project,
    'upstream': ?upstream,
    'repository': ?repository,
    'name': name,
    'commit': commit,
    'against': against,
    'ignoreLineEndings': ignoreLineEndings,
    'part': part,
    'from': from,
  };

  @override
  String toString() =>
      'ReviewPageRequest(project, upstream, repository, name, commit, against, ignoreLineEndings, part, from)';
}

/// How much of a Review there is when a part of it holds only its first page; ReviewPage gives the rest.
final class ReviewPaged {
  const ReviewPaged({
    required this.files,
    required this.commits,
    required this.logBytes,
    required this.diffBytes,
    this.filesNext,
    this.commitsNext,
    this.logNext,
    this.diffNext,
    required this.base,
  });

  factory ReviewPaged.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewPaged(
      files: members.required('files', Members.whole),
      commits: members.required('commits', Members.whole),
      logBytes: members.required('logBytes', Members.whole),
      diffBytes: members.required('diffBytes', Members.whole),
      filesNext: members.optional('filesNext', Members.whole),
      commitsNext: members.optional('commitsNext', Members.whole),
      logNext: members.optional('logNext', Members.whole),
      diffNext: members.optional('diffNext', Members.whole),
      base: members.required('base', Members.text),
    );
  }

  /// Each part's whole size: entries for files and commits, UTF-8 bytes for log and diff.
  final int files;

  final int commits;

  final int logBytes;

  final int diffBytes;

  /// Each part's next page, as ReviewPage.from; absent where Review already holds all of that part.
  final int? filesNext;

  final int? commitsNext;

  final int? logNext;

  final int? diffNext;

  /// Review.base, the same commit.
  final String base;

  Map<String, Object?> toJson() => {
    'files': files,
    'commits': commits,
    'logBytes': logBytes,
    'diffBytes': diffBytes,
    'filesNext': ?filesNext,
    'commitsNext': ?commitsNext,
    'logNext': ?logNext,
    'diffNext': ?diffNext,
    'base': base,
  };

  @override
  String toString() =>
      'ReviewPaged(files, commits, logBytes, diffBytes, filesNext, commitsNext, logNext, diffNext, base)';
}

/// The request of Review.
final class ReviewRequest {
  const ReviewRequest({
    required this.project,
    this.upstream,
    this.repository,
    required this.name,
    this.against,
    this.ignoreLineEndings,
  });

  factory ReviewRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewRequest(
      project: members.required('project', Members.text),
      upstream: members.optional('upstream', Members.text),
      repository: members.optional('repository', Members.text),
      name: members.required('name', Members.text),
      against: members.optional('against', Members.text),
      ignoreLineEndings: members.optional('ignoreLineEndings', Members.flag),
    );
  }

  final String project;

  final String? upstream;

  /// Which repository of the project. Default: the project's own.
  final String? repository;

  /// Ref name, from PendingPush.name.
  final String name;

  /// What to diff against. Default: the task's recorded starting branch as the mirror holds it now, or for a start on
  /// landed work, on a pull request or on another task's branch the commit kept for it in refs/porelo/base/<task>; the
  /// mirror's HEAD for older tasks; with none in the mirror, the whole history to the commit. A named ref or commit the
  /// mirror does not hold is refused as Failed, never taken as no base.
  final String? against;

  /// Ignore whitespace at line endings in the diff (git --ignore-space-at-eol). Default: false. Counts, file ranking
  /// and log are unchanged by this switch.
  final bool? ignoreLineEndings;

  Map<String, Object?> toJson() => {
    'project': project,
    'upstream': ?upstream,
    'repository': ?repository,
    'name': name,
    'against': ?against,
    'ignoreLineEndings': ?ignoreLineEndings,
  };

  @override
  String toString() => 'ReviewRequest(project, upstream, repository, name, against, ignoreLineEndings)';
}

/// One run that reviewed a push.
final class ReviewRun {
  const ReviewRun({required this.name, required this.completeness, required this.findings});

  factory ReviewRun.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewRun(
      name: members.required('name', Members.text),
      completeness: members.required('completeness', Members.text),
      findings: members.required('findings', Members.whole),
    );
  }

  final String name;

  /// How completely it reviewed: complete, partial, failed or unknown.
  final String completeness;

  /// How many findings it gave.
  final int findings;

  Map<String, Object?> toJson() => {'name': name, 'completeness': completeness, 'findings': findings};

  @override
  String toString() => 'ReviewRun(name, completeness, findings)';
}

/// The answer of ReviewSummary.
final class ReviewSummaryAnswer {
  const ReviewSummaryAnswer({required this.openFindings, required this.openThreads, required this.runs});

  factory ReviewSummaryAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewSummaryAnswer(
      openFindings: members.required('openFindings', Members.whole),
      openThreads: members.required('openThreads', Members.whole),
      runs: members.required('runs', Members.listOf(ReviewRun.fromJson)),
    );
  }

  /// Findings not yet answered.
  final int openFindings;

  /// Threads still open; a resolved thread is not counted.
  final int openThreads;

  /// Each run that reviewed the push; empty when none did, never a run made up.
  final List<ReviewRun> runs;

  Map<String, Object?> toJson() => {
    'openFindings': openFindings,
    'openThreads': openThreads,
    'runs': [for (final e1 in runs) e1.toJson()],
  };

  @override
  String toString() => 'ReviewSummaryAnswer(openFindings, openThreads, runs)';
}

/// The request of ReviewSummary.
final class ReviewSummaryRequest {
  const ReviewSummaryRequest({
    required this.project,
    required this.repository,
    required this.name,
    required this.commit,
  });

  factory ReviewSummaryRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReviewSummaryRequest(
      project: members.required('project', Members.text),
      repository: members.required('repository', Members.text),
      name: members.required('name', Members.text),
      commit: members.required('commit', Members.text),
    );
  }

  final String project;

  final String repository;

  /// Ref name, from PendingPush.name.
  final String name;

  /// The full commit the caller reviewed; refused as MovedSinceReview when the push moved past it, so the counts are of
  /// the commit that was read.
  final String commit;

  Map<String, Object?> toJson() => {'project': project, 'repository': repository, 'name': name, 'commit': commit};

  @override
  String toString() => 'ReviewSummaryRequest(project, repository, name, commit)';
}

/// The answer of SignedMergeMake: the merge stands on the branch.
final class SignedMergeMakeAnswer {
  const SignedMergeMakeAnswer({required this.merge, required this.branch});

  factory SignedMergeMakeAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SignedMergeMakeAnswer(
      merge: members.required('merge', Members.text),
      branch: members.required('branch', Members.text),
    );
  }

  /// The full commit of the merge.
  final String merge;

  final String branch;

  Map<String, Object?> toJson() => {'merge': merge, 'branch': branch};

  @override
  String toString() => 'SignedMergeMakeAnswer(merge, branch)';
}

/// The request of SignedMergeMake: what the person was shown, and the key they chose.
final class SignedMergeMakeRequest {
  const SignedMergeMakeRequest({
    required this.preparation,
    required this.commit,
    required this.branchCommit,
    required this.fingerprint,
  });

  factory SignedMergeMakeRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SignedMergeMakeRequest(
      preparation: members.required('preparation', Members.text),
      commit: members.required('commit', Members.text),
      branchCommit: members.required('branchCommit', Members.text),
      fingerprint: members.required('fingerprint', Members.text),
    );
  }

  /// As SignedMergePrepare answered it.
  final String preparation;

  /// SignedMergePrepareAnswer.commit, as shown to the person.
  final String commit;

  /// SignedMergePrepareAnswer.branchCommit, as shown to the person.
  final String branchCommit;

  /// The chosen key's fingerprint, one of those the preparation answered.
  final String fingerprint;

  Map<String, Object?> toJson() => {
    'preparation': preparation,
    'commit': commit,
    'branchCommit': branchCommit,
    'fingerprint': fingerprint,
  };

  @override
  String toString() => 'SignedMergeMakeRequest(preparation, commit, branchCommit, fingerprint)';
}

/// The answer of SignedMergePrepare: everything the person signs, before it is made.
final class SignedMergePrepareAnswer {
  const SignedMergePrepareAnswer({
    required this.preparation,
    required this.address,
    required this.branch,
    required this.branchCommit,
    required this.commit,
    required this.commits,
    required this.files,
    required this.diff,
    required this.message,
    required this.keys,
  });

  factory SignedMergePrepareAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SignedMergePrepareAnswer(
      preparation: members.required('preparation', Members.text),
      address: members.required('address', Members.text),
      branch: members.required('branch', Members.text),
      branchCommit: members.required('branchCommit', Members.text),
      commit: members.required('commit', Members.text),
      commits: members.required('commits', Members.listOf(ReviewCommit.fromJson)),
      files: members.required('files', Members.listOf(ReviewFile.fromJson)),
      diff: members.required('diff', Members.text),
      message: members.required('message', Members.text),
      keys: members.required('keys', Members.listOf(SigningKey.fromJson)),
    );
  }

  /// The preparation, for SignedMergeMake: for one use, and 30 minutes at most.
  final String preparation;

  /// The repository the merge goes to, to be shown to the person always.
  final String address;

  /// The branch it goes onto, the default branch by its name.
  final String branch;

  /// The full commit the branch stands at: the merge's first parent.
  final String branchCommit;

  /// The full commit that is merged: the merge's second parent.
  final String commit;

  /// Every commit the merge brings onto the branch: those of commit that branchCommit does not hold.
  final List<ReviewCommit> commits;

  /// Every file the merge changes against branchCommit, in the order of diff.
  final List<ReviewFile> files;

  /// The whole unified diff from branchCommit to the merge as it will be made; never a part of it. What the work's own
  /// attributes say of a file hides nothing of it, and no difference in white space is left out. A file whose content
  /// is binary is named as binary without its content, as Review.diff names one.
  final String diff;

  /// The merge's message, as it will be signed.
  final String message;

  /// The keys the merge can be signed with, at least one.
  final List<SigningKey> keys;

  Map<String, Object?> toJson() => {
    'preparation': preparation,
    'address': address,
    'branch': branch,
    'branchCommit': branchCommit,
    'commit': commit,
    'commits': [for (final e1 in commits) e1.toJson()],
    'files': [for (final e1 in files) e1.toJson()],
    'diff': diff,
    'message': message,
    'keys': [for (final e1 in keys) e1.toJson()],
  };

  @override
  String toString() =>
      'SignedMergePrepareAnswer(preparation, address, branch, branchCommit, commit, commits, files, diff, message, keys)';
}

/// The request of SignedMergePrepare.
final class SignedMergePrepareRequest {
  const SignedMergePrepareRequest({
    required this.project,
    required this.name,
    required this.commit,
    required this.bundle,
    required this.address,
    this.branch,
  });

  factory SignedMergePrepareRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SignedMergePrepareRequest(
      project: members.required('project', Members.text),
      name: members.required('name', Members.text),
      commit: members.required('commit', Members.text),
      bundle: members.required('bundle', Members.text),
      address: members.required('address', Members.text),
      branch: members.optional('branch', Members.text),
    );
  }

  /// The project the work belongs to, by the name the person's computer knows it by.
  final String project;

  /// The push's name, as PendingBundle took it.
  final String name;

  /// The full commit the person reviewed, as Review.commit answers it. The bundle must hold exactly it as its head,
  /// otherwise MovedSinceReview.
  final String commit;

  /// The bundle, base64, as PendingBundle of the machine that holds the work answered it. One that cannot be read, or
  /// that rests on a commit the repository does not hold, is refused as InvalidParameter naming bundle.
  final String bundle;

  /// The https address of the repository the merge goes to, without a user, query or fragment; any other form is
  /// refused as InvalidParameter before anything is asked.
  final String address;

  /// The branch to merge onto, by its name as git takes one, never a refspec, otherwise InvalidParameter. Absent: the
  /// repository's default branch. One the repository does not have is refused as UpstreamUnreadable NOT_FOUND.
  final String? branch;

  Map<String, Object?> toJson() => {
    'project': project,
    'name': name,
    'commit': commit,
    'bundle': bundle,
    'address': address,
    'branch': ?branch,
  };

  @override
  String toString() => 'SignedMergePrepareRequest(project, name, commit, bundle, address, branch)';
}

/// A key the person's ssh-agent serves that can sign the merge.
final class SigningKey {
  const SigningKey({required this.type, required this.fingerprint, required this.comment, required this.configured});

  factory SigningKey.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SigningKey(
      type: members.required('type', Members.text),
      fingerprint: members.required('fingerprint', Members.text),
      comment: members.required('comment', Members.text),
      configured: members.required('configured', Members.flag),
    );
  }

  /// The algorithm, as ssh names it.
  final String type;

  /// SHA256:... - the form ssh itself prints.
  final String fingerprint;

  /// The key's comment, as the agent gives it; "" for none. Text for a person, never what a key is chosen by.
  final String comment;

  /// True for the one the person's git is configured to sign with.
  final bool configured;

  Map<String, Object?> toJson() => {
    'type': type,
    'fingerprint': fingerprint,
    'comment': comment,
    'configured': configured,
  };

  @override
  String toString() => 'SigningKey(type, fingerprint, comment, configured)';
}

/// The answer of VerifyCommitSignature.
final class VerifyCommitSignatureAnswer {
  const VerifyCommitSignatureAnswer({required this.fingerprint, required this.principal});

  factory VerifyCommitSignatureAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return VerifyCommitSignatureAnswer(
      fingerprint: members.required('fingerprint', Members.text),
      principal: members.required('principal', Members.text),
    );
  }

  /// The signing key's fingerprint, "SHA256:" and unpadded base64, as ssh-keygen prints it.
  final String fingerprint;

  /// The principal of the allowed-signers line whose key signed it.
  final String principal;

  Map<String, Object?> toJson() => {'fingerprint': fingerprint, 'principal': principal};

  @override
  String toString() => 'VerifyCommitSignatureAnswer(fingerprint, principal)';
}

/// The request of VerifyCommitSignature.
final class VerifyCommitSignatureRequest {
  const VerifyCommitSignatureRequest({required this.commit, required this.allowedSigners});

  factory VerifyCommitSignatureRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return VerifyCommitSignatureRequest(
      commit: members.required('commit', Members.text),
      allowedSigners: members.required('allowedSigners', Members.listOf(Members.text)),
    );
  }

  final String commit;

  final List<String> allowedSigners;

  Map<String, Object?> toJson() => {'commit': commit, 'allowedSigners': allowedSigners};

  @override
  String toString() => 'VerifyCommitSignatureRequest(commit, allowedSigners)';
}

/// The answer of WatchPullRequests.
final class WatchPullRequestsAnswer {
  const WatchPullRequestsAnswer({required this.pullRequests, required this.ended, this.refused, this.paged});

  factory WatchPullRequestsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WatchPullRequestsAnswer(
      pullRequests: members.required('pullRequests', Members.listOf(HostPullRequest.fromJson)),
      ended: members.required('ended', Members.listOf(HostPullRequest.fromJson)),
      refused: members.optional('refused', Members.listOf(HostPullRequestRefusal.fromJson)),
      paged: members.optional('paged', PullRequestsPaged.fromJson),
    );
  }

  final List<HostPullRequest> pullRequests;

  final List<HostPullRequest> ended;

  final List<HostPullRequestRefusal>? refused;

  final PullRequestsPaged? paged;

  Map<String, Object?> toJson() => {
    'pullRequests': [for (final e1 in pullRequests) e1.toJson()],
    'ended': [for (final e1 in ended) e1.toJson()],
    if (refused case final v1?) 'refused': [for (final e2 in v1) e2.toJson()],
    'paged': ?paged?.toJson(),
  };

  @override
  String toString() => 'WatchPullRequestsAnswer(pullRequests, ended, refused, paged)';
}

/// The request of WatchPullRequests.
final class WatchPullRequestsRequest {
  const WatchPullRequestsRequest({required this.project});

  factory WatchPullRequestsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WatchPullRequestsRequest(project: members.required('project', Members.text));
  }

  final String project;

  Map<String, Object?> toJson() => {'project': project};

  @override
  String toString() => 'WatchPullRequestsRequest(project)';
}
