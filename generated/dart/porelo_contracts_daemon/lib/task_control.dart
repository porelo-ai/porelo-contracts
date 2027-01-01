/// The contract TaskControl 1.18.
///
/// What tasks there are, how one starts, runs and ends, and what this daemon is.
///
/// The daemon's contracts are the interface between Porelo and anything with a user in front of it. This one stands
/// first among them: every daemon serves it, and `Info` names the others.
///
/// Everything is reached over one unix socket, owner-only, in Porelo's runtime directory
/// ($XDG_RUNTIME_DIR/porelo/porelod.sock). There is no port and no authentication of its own: the filesystem decides
/// who may connect, and a remote client forwards the socket over SSH rather than reaching a listener.
///
/// A call is an HTTP/1.1 POST with one JSON object, its answer is one JSON object. A call sent with `Accept:
/// text/event-stream` asks for a stream where the call has one: each answer but the last is the event `more`, the last
/// one the event `last`, and an error after the first event the event `error`. A stream that ends without `last` or
/// `error` is a broken call, never an end.
///
/// A member marked optional is genuinely absent, not empty. Everything else is always present - a string that has no
/// value arrives as "", because an interface has to render something.
///
/// Compatibility: NOT IN FORCE YET. Everything below describes what this interface promises once there is a release.
/// There is none: the version is a snapshot, there is no release tag, and the only clients are the daemon and the
/// interface in this same organization, changed together by the people writing them. Until that stops being true, a
/// call here may be renamed, removed or given a different meaning in place, and the interface is adapted in the same
/// breath - rather than raising a major version to carry a mistake nobody ever depended on.
///
/// What this exemption does NOT license: silently changing a call while a client still reads the old meaning. The rule
/// it replaces is "keep the old shape"; the rule it does not replace is "both sides agree, deliberately, and the change
/// is written down".
///
/// It ends at the first release, and the decision to release is the decision to freeze this. From then on the interface
/// only grows, exactly as described below, and a shape that turns out wrong costs a new major version instead of an
/// edit.
///
/// A fleet is not upgraded at once, so a client has to work against a daemon older than itself. Three things make that
/// possible, and a client should use all three.
///
/// 1. The major version of a contract is the promise. Within it a contract only ever grows: new calls, new optional
/// request members, new answer members, each raising the minor. Nothing that is here will be removed, renamed, given a
/// different type, or made to mean something else. A change that cannot be made that way raises the major. A client
/// reads each contract's version from `Info` and uses a contract whose major it understands. Version numbers are
/// compared for nothing else.
///
/// 2. Per feature, not per connection. Calling a call an older daemon does not have answers MethodNotFound. That is a
/// normal answer, not a fault: an interface disables that one feature and keeps everything else. The same goes for an
/// optional request member an older daemon ignores - it will behave as though it were not given, which is what its
/// default says it does.
///
/// 3. Unknown values must not be fatal. New answer members will appear in answers a client did not expect, and new
/// values will appear in lists of words it does not know - Outcome in particular will gain entries. A client MUST
/// ignore members it does not recognize and MUST render an unrecognized word rather than failing on it. This is part of
/// the contract: adding a word to an answer is not treated as a breaking change, so a client that cannot survive one
/// will break on a routine release.
///
/// `Info` also reports the daemon's own version, which is a build version and moves independently of the contracts'
/// versions. Show it, log it, and put it in a bug report - but do not gate features on it. What a daemon can do is
/// answered by 1 and 2 above, which stay true no matter how the product is numbered.
///
/// `GET /openapi` returns this description from the running daemon, with every contract it serves. A client that wants
/// certainty rather than assumption can read the contract off the thing it is talking to.
library;

import 'package:porelo_contracts_wire/wire.dart';

import 'common.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart'
    show
        AdapterServiceDescribed,
        AgentEnded,
        Asked,
        Authorization,
        Build,
        BuildJob,
        BuildRun,
        CheckImpossibleReason,
        CredentialHolder,
        CredentialInstance,
        EndOutcome,
        GatePush,
        Grant,
        GrantedNames,
        HandedFile,
        HeldRight,
        HostKey,
        Landed,
        MadeCheckout,
        MissingCredential,
        Need,
        ParameterValue,
        Place,
        PlaceUnreadableReason,
        Project,
        Repository,
        ResolvedLimits,
        Right,
        SourceBuild,
        SourcePush,
        SourcePushState,
        StartsHold,
        Subtree,
        SubtreeAddressFrom,
        TaskAfterRestart,
        TaskBuilt,
        TaskEnded,
        TaskResult,
        TaskSource,
        TaskWorkspace,
        ToolAccess,
        ToolGrant,
        WorkPullRequest,
        WorkTarget,
        WorkTargetKind;

/// The contract's name, version, calls and errors.
abstract final class TaskControlContract {
  static const name = 'TaskControl';
  static const major = 1, minor = 18;

  static const calls = [
    ContractCall('Agents', '/TaskControl/Agents'),
    ContractCall('CanStart', '/TaskControl/CanStart'),
    ContractCall('CheckoutPullRequests', '/TaskControl/CheckoutPullRequests'),
    ContractCall('CloseView', '/TaskControl/CloseView'),
    ContractCall('Describe', '/TaskControl/Describe'),
    ContractCall('Info', '/TaskControl/Info'),
    ContractCall('List', '/TaskControl/List'),
    ContractCall('Projects', '/TaskControl/Projects'),
    ContractCall('Remove', '/TaskControl/Remove'),
    ContractCall('Result', '/TaskControl/Result'),
    ContractCall('Screen', '/TaskControl/Screen'),
    ContractCall('Show', '/TaskControl/Show'),
    ContractCall('Start', '/TaskControl/Start', streams: Streams.asked),
    ContractCall('StartReview', '/TaskControl/StartReview', streams: Streams.asked),
    ContractCall('Stop', '/TaskControl/Stop'),
    ContractCall('StopStart', '/TaskControl/StopStart'),
    ContractCall('Tail', '/TaskControl/Tail', streams: Streams.asked),
    ContractCall('Watch', '/TaskControl/Watch', streams: Streams.asked),
  ];

  static const errors = [
    ListedError('AgentNotAllowed', 403),
    ListedError('AgentNotNamed', 422),
    ListedError('AlreadyStarting', 409),
    ListedError('BranchTaken', 409),
    ListedError('CallerKeyUsed', 409),
    ListedError('CheckImpossible', 503),
    ListedError('CheckoutRefused', 409),
    ListedError('ChildLimitReached', 409),
    ListedError('ContainerNameTaken', 409),
    ListedError('EarlierWorkWaits', 409),
    ListedError('EcosystemsNotListed', 500),
    ListedError('Failed', 500),
    ListedError('FileNameRefused', 422),
    ListedError('FirstStartRefused', 403),
    ListedError('ForgeCredentialRefused', 403),
    ListedError('ForgeRateLimited', 503),
    ListedError('HostDirectoryRefused', 403),
    ListedError('InvalidParameter', 422),
    ListedError('MadeWithAnother', 409),
    ListedError('MethodNotFound', 404),
    ListedError('NoAgent', 409),
    ListedError('NoCertifiedKey', 409),
    ListedError('NoConversation', 404),
    ListedError('NoPullRequest', 404),
    ListedError('NoResultNamed', 404),
    ListedError('NoSuchDestination', 404),
    ListedError('NoSuchLog', 404),
    ListedError('NoSuchProject', 404),
    ListedError('NoSuchPullRequest', 404),
    ListedError('NoSuchTask', 404),
    ListedError('NotACheckout', 422),
    ListedError('NotAPicture', 422),
    ListedError('NotAllowed', 403),
    ListedError('NotItsOwn', 403),
    ListedError('NotReleased', 409),
    ListedError('NotTheTasksPush', 403),
    ListedError('PageCursorRefused', 422),
    ListedError('ParameterNotAllowed', 403),
    ListedError('PictureTooLarge', 422),
    ListedError('PlaceUnreadable', 503),
    ListedError('ProjectNotItsOwn', 403),
    ListedError('ProjectRequired', 422),
    ListedError('PromptRequired', 422),
    ListedError('PullRequestEnded', 409),
    ListedError('ReviewKeepsClass', 409),
    ListedError('ReviewWorking', 409),
    ListedError('RightsChanged', 409),
    ListedError('RunTooLong', 403),
    ListedError('RunTooShort', 422),
    ListedError('SeveralReviews', 409),
    ListedError('SignInNeeded', 409),
    ListedError('SourcesRefused', 409),
    ListedError('StartRuleBroken', 403),
    ListedError('StartsHeld', 409),
    ListedError('StreamRequired', 422),
    ListedError('UnattendedOnly', 403),
    ListedError('UnknownForge', 404),
    ListedError('UnknownHostKey', 409),
    ListedError('UpstreamUnreadable', 503),
    ListedError('VaultLocked', 503),
    ListedError('ViewNotClosed', 503),
  ];
}

/// Calls TaskControl. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class TaskControlClient {
  TaskControlClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// Agent binaries installed on this machine. An agent is started only when its program is new or changed (path, size,
  /// modification time, inode or mode), so an unchanged machine is answered in milliseconds. One that would not start
  /// for a lasting reason is asked again only once its program changed; one that timed out or failed to start is asked
  /// again by the next call. A second program saying a name another has already is in 'failures'.
  Future<AgentsAnswer> agents(AgentsRequest request) =>
      _caller.once(TaskControlContract.name, 'Agents', request.toJson(), AgentsAnswer.fromJson);

  /// Whether work could start here, asked before anything is created.
  ///
  /// This exists because the only other way to find out was to start a task and read an exit code and a stream of
  /// prose. It takes the same choices Start takes and answers from the same code, so a check that says READY and a
  /// Start that refuses cannot disagree. A directory of the host is the exception: it is no choice here, and Start may
  /// refuse it after READY as HostDirectoryRefused.
  ///
  /// What it CANNOT tell you: whether the credential is still valid at the provider. It answers that something usable
  /// is stored under the name this run would look for, which is a different claim.
  Future<CanStartAnswer> canStart(CanStartRequest request) =>
      _caller.once(TaskControlContract.name, 'CanStart', request.toJson(), CanStartAnswer.fromJson);

  /// The pull requests open from a branch of a checkout's own repository, in pages. The forge is asked for every open
  /// one of the repository, and the branch's own are picked out, so a page may be empty and still name a further one:
  /// that none is open is known only once cursor is absent, and is an ordinary answer. One from a fork, or whose owner
  /// the forge does not say, is left out. Reads alone; the forge is asked with the person's credential.
  ///
  /// A forge this machine does not know is UnknownForge, a missing credential PlaceUnreadable with MissingForgeToken, a
  /// forge that does not answer PlaceUnreadable with Unreachable, and a shut vault VaultLocked.
  Future<CheckoutPullRequestsAnswer> checkoutPullRequests(CheckoutPullRequestsRequest request) => _caller.once(
    TaskControlContract.name,
    'CheckoutPullRequests',
    request.toJson(),
    CheckoutPullRequestsAnswer.fromJson,
  );

  /// Closes the open view of a task's virtual screen, whoever opened it. It ends the view alone, never the task or a
  /// program on its screen. A view that does not end in time is answered ViewNotClosed.
  Future<CloseViewAnswer> closeView(CloseViewRequest request) =>
      _caller.once(TaskControlContract.name, 'CloseView', request.toJson(), CloseViewAnswer.fromJson);

  /// What this daemon offers and what it protects a task with, in one answer. A method of the task core, every daemon
  /// answers it, one that offers nothing but the core too; on the person's own socket alone, never on a task's.
  ///
  /// functions names each function of this contract (as porelo-tasks-contract's parts list names them) whose every
  /// method this daemon answers on the person's own socket: SignFor and HandInFetched, which only a task's own socket
  /// carries, are not counted. A name says the methods are there, never that a call of them succeeds. A client that
  /// needs one method relies on its function's name and asks nothing else. HostDirectory has no method: its name says
  /// that Start takes the members marked with it and does what they say.
  ///
  /// protections names each protection this daemon keeps for a task of the standard runtime that runs here now, as one
  /// of these words: "keeps_work_over_stop": the work of a task is kept over a stop of its container, the files it
  /// wrote inside its workspace and outside it. "no_new_privileges": nothing in a task's container gains a privilege it
  /// did not start with. "capabilities_dropped": a task's container holds no capability beyond the few Porelo adds
  /// back. "private_network": a task's container has a network namespace of its own, where its firewall is loaded.
  /// "reaping_init": the first process of a task's container reaps every process orphaned in it. "memory_limit": a
  /// task's container is held to a memory limit. "processor_limit": a task's container is held to a processor limit.
  /// "process_limit": a task's container is held to a limit on its number of processes. "security_label": the processes
  /// of a task's container are confined by the machine's SELinux or AppArmor label: SELinux enforces and podman labels
  /// its containers, or Porelo's AppArmor profile is in force for this Porelo. Where neither holds, as for an account's
  /// own install under AppArmor, the word is not named; tasks start there too. "egress_enforced": the programs and
  /// hooks the network block needs, to load it and to change it, are there; each start proves the block in its own task
  /// and is refused where it does not hold. "credentials_outside": a task gets stand-ins worthless elsewhere, and the
  /// real credential stays outside its container. A property of this build's start, which has no other way to hand a
  /// task a credential: no probe reads it. "gate": what the git gate needs is there, so a task's work can be held for a
  /// person. The first eight are what the container runtime keeps; the last four Porelo reads or keeps itself. A word
  /// stands only where the probes it rests on (the same as porelo doctor's, without its proof; no container is started)
  /// answered OK within 10 seconds: one that is degraded, unknown, could not run or did not answer in time leaves its
  /// word out, and the call itself does not fail. Where a start is refused on every task, no word is named: a podman
  /// that fails 'podman version', answers a version that cannot be read or is below 5, or whose pause.pid names a
  /// process that does not run, which fails every podman call; OpenSSH or pasta too old; the hooks not registered; nft
  /// or nsenter missing, without which the hook that loads a task's firewall refuses its container; or a runtime that
  /// tells no process of its tasks. A word says what is kept when a task runs here now, never that the next start keeps
  /// it: each start still proves its own and is refused where it does not hold. One whole reading of the probes is
  /// answered again for 30 seconds from when it began, so a word may be that old; one that its 10 seconds cut answers
  /// its own call alone. The functions are read at each call. What one task has is in its own row: runtime names what
  /// it runs under, and lacks the protections it is without; a task started without a gate is marked there.
  ///
  /// Both lists are sets, in no order a client relies on. A word not named is a protection not there; a word a client
  /// does not know is shown and not relied on.
  Future<DescribeAnswer> describe(DescribeRequest request) =>
      _caller.once(TaskControlContract.name, 'Describe', request.toJson(), DescribeAnswer.fromJson);

  /// Who answers here, and which contracts it serves at which version. Answered at once, with no probe behind it; what
  /// the daemon offers and protects is Describe's to say.
  Future<InfoAnswer> info(InfoRequest request) =>
      _caller.once(TaskControlContract.name, 'Info', request.toJson(), InfoAnswer.fromJson);

  /// Every task on this machine, running or stopped.
  ///
  /// unrecognized names the containers named like a task that are not one: Porelo holds no container id for them (made
  /// before it recorded one, or by something else), so no method acts on them and none adopts them. A client shows them
  /// as what they are, never as tasks: removing one removes what is in it.
  ///
  /// startsHeld names what keeps the account's unattended starts back: a start that runs an agent with nobody attached
  /// is refused StartsHeld while one stands. Absent where it was not read; an empty list is none. restartedAt is when
  /// the host last started, ISO-8601 UTC, read once per porelod process; absent where it cannot be read. usageReached
  /// names each agent and provider whose usage limit an answer said is reached, for one of the account's credentials;
  /// an empty list is none, as a fresh account answers. Absent only when the account's records exist but cannot be
  /// read; a caller then takes every agent as reached. deputy says whether the account's deputy runs; NONE while the
  /// account has none. starts names every start under way, and every failed one while it is kept. A task's own socket
  /// never answers it.
  Future<ListAnswer> list(ListRequest request) =>
      _caller.once(TaskControlContract.name, 'List', request.toJson(), ListAnswer.fromJson);

  /// Every project this machine knows, one row each.
  ///
  /// A row whose file is "" can be started when carried is false and repositories is not empty: a project whose
  /// recorded file is gone or does not read lists no repository, and that tells the two apart.
  ///
  /// A field that belongs to a function this daemon does not offer, as Describe names them, is "", 0, false or absent,
  /// and that says nothing of the project. Each such field, with its function: Projects carried, host, hostState,
  /// hostWhy, hostTakingDone, hostTakingTotal, hostTakingSince, hostFileError, hostedHere, behind, behindMeasured,
  /// behindReason and behindDetail, and of each repository ahead, aheadMeasured, central, centralWhy, carriedHere,
  /// hostState, hostWhy, behind, behindMeasured, behindReason, behindDetail, keptHere and subtrees; Gate mirror and
  /// pending, also of each repository; TaskCare prepared and preparedState; Vault credentials; Egress each repository's
  /// egress.
  ///
  /// Every project this machine knows about, alphabetically.
  ///
  /// The list is assembled from what is durable: the gate mirrors, the tasks that exist, and the project files task
  /// starts have recorded. A project appears here once somebody has run a task with it - there is no registration step,
  /// because nobody would run one.
  ///
  /// This is the method that makes the gate reachable from an interface. Pending, Review, Approve, Reject and Start all
  /// take a project file path, and a client on another machine has no filesystem here to find one in.
  Future<ProjectsAnswer> projects(ProjectsRequest request) =>
      _caller.once(TaskControlContract.name, 'Projects', request.toJson(), ProjectsAnswer.fromJson);

  /// Removes a task: its container, its state, and the workspace inside it.
  ///
  /// Refuses rather than destroys, in three ways, and an interface should render each as a question rather than an
  /// error:
  ///
  /// STILL_RUNNING it is up. Stop it first, or pass force. HOLDS_WORK it holds commits that never reached the gate.
  /// 'work' says what. Ask again with rescue to push them into the mirror first, or force to discard them.
  /// NOTHING_KNOWS nothing could say what it holds, so nothing was removed.
  ///
  /// The record NOTHING_KNOWS rests on is written by Stop. Where that record lives decides whether this guard survives
  /// a restart of the machine; see the note on the runtime directory.
  Future<RemoveAnswer> remove(RemoveRequest request) =>
      _caller.once(TaskControlContract.name, 'Remove', request.toJson(), RemoveAnswer.fromJson);

  /// The file a task hands back, as the host took it, read from this machine's files alone: also after its container is
  /// gone and after the task was removed, until the next start of its name, which forgets it. The host takes the file
  /// at the task's end: at Done, at the end of a prompt run, when a listing finds its agent ended or its container
  /// stopped, and at its removal; with now also on this call, while the task runs or after it stopped, as long as its
  /// result folder is there. The file taken at Done is final for that run and is kept as it was. Every other take
  /// replaces an earlier file with a newer one, and a take that finds no usable file keeps the earlier one. content is
  /// the file's UTF-8 text, only when state is "handed". Before anything was taken this answers state "missing" with
  /// bytes 0. NoResultNamed for a task started without Start's result; NoSuchTask for a name no task holds and nothing
  /// was kept for.
  Future<ResultAnswer> result(ResultRequest request) =>
      _caller.once(TaskControlContract.name, 'Result', request.toJson(), ResultAnswer.fromJson);

  /// What a task's terminal session shows, read without attaching: for work in a terminal, which has no log to follow.
  /// A snapshot, not a stream; a client asks again.
  Future<ScreenAnswer> screen(ScreenRequest request) =>
      _caller.once(TaskControlContract.name, 'Screen', request.toJson(), ScreenAnswer.fromJson);

  /// The task shows its person a picture: a file in its /workspace. The daemon takes a copy out of the container, never
  /// following a link, keeps it only when its bytes are a PNG, JPEG, WebP, GIF or SVG within limits.shown_bytes, and
  /// numbers it in the task's own sequence. An SVG is parsed on the host and written anew from an allowlist: no script,
  /// event handler, foreignObject, style element, link, animation or reference outside the file; only the cleaned SVG
  /// is kept. On the task socket only, and there only when the project's mcp.methods includes Show: without it the
  /// socket does not carry the method (MethodNotFound). NotAllowed when the project's limits.shown is 0; task must be
  /// that socket's task, else NotItsOwn. Past limits.shown the oldest draft is pushed out. path is absolute under
  /// /workspace or relative to it; one that leaves it (.., a link) is FileNameRefused. NotAPicture names the kind seen:
  /// png, jpeg, webp or gif for one whose header states more than 16384 pixels a side or 100000000 in all, or whose
  /// bytes end with its header; "svg" for an SVG of an XML version other than 1.0, with a DOCTYPE, an entity, a
  /// processing instruction other than the XML declaration, more than 10,000 elements, a depth over 64, or one too
  /// costly to draw (use references adding more than 10,000 instances or leading back to themselves, a filter value
  /// past its bound, a side over 16,384 pixels). PictureTooLarge names the bound, also for an SVG whose cleaned bytes
  /// exceed it.
  Future<ShowAnswer> show(ShowRequest request) =>
      _caller.once(TaskControlContract.name, 'Show', request.toJson(), ShowAnswer.fromJson);

  /// Starts a task: creates one that is not there, or brings back one that is stopped.
  ///
  /// One verb, because the caller cannot know which case they are in - and pressing is not how somebody should find
  /// out. That is what startAction on the listing is for. A task that is already running is refused rather than started
  /// twice. One whose container is up but whose agent's run has ended is run again (action RERUN, answered only when
  /// the agent ran).
  ///
  /// Asked for a stream it sends lines as they happen; steps: true adds step-only answers. An interface should show
  /// them: building an image takes minutes, and showing nothing for that long is indistinguishable from having hung.
  /// Start answers when its start has ended, "now" given or not; meanwhile the task is in List and Watch with its phase
  /// set, and Tail reads the output.
  ///
  /// On a host, a start that creates a task first has the host follow central once ('porelo host follow') and is
  /// refused with exitCode 69, reason "central_behind", before anything is made unless the host's copy of the
  /// repository then holds central's main: a copy behind central that the follow could not move (a change of its
  /// workflows), one that diverged from it, or a standing that cannot be read. Its line names the way back. A task
  /// brought back is not asked, and neither is a guarded start from a checkout in 'default', which uses nothing of the
  /// host's copy. CanStart does not ask the host to follow and does not answer this.
  ///
  /// The task outlives this call and this connection either way. Closing the socket mid-build does not cancel it; List
  /// shows it afterwards.
  Future<StartAnswer> start(StartRequest request) =>
      _caller.once(TaskControlContract.name, 'Start', request.toJson(), StartAnswer.fromJson);

  /// As [start], each answer as it comes.
  Stream<StartAnswer> startStream(StartRequest request) =>
      _caller.stream(TaskControlContract.name, 'Start', request.toJson(), StartAnswer.fromJson);

  /// Has an agent review one open pull request of a checkout's repository, in a task of 'default'. The task of this
  /// checkout that reviews it already runs again; otherwise one is made, named review-<number> or the next free name
  /// after it. The checkout is added to 'default' when it is not in it yet.
  ///
  /// The review is guarded or online, as online says:
  /// - guarded: its comments wait for release, a change of code for approval. A new one has the rights reply,
  /// openThreads and push.
  /// - online: a comment signed with the task's key goes out at once, an unsigned one waits for release, and the agent
  /// may change no code. A new one has the rights reply and openThreads.
  ///
  /// A task that runs again keeps its rights and its class. It runs only when online names that class; otherwise it is
  /// ReviewKeepsClass, in both directions, and nothing was made.
  ///
  /// CanStart answers for a new review with the checkout, the pull request as place, the rights of its class, and
  /// online for an online one; for a guarded one that runs again with its name and without rights. It does not answer
  /// ReviewWorking, ReviewKeepsClass or SeveralReviews. An online review needs the person's key, a new one and one that
  /// runs again: without it CanStart answers SIGNING_KEY_MISSING with addKeyCommand, and the start ends with reason
  /// certification_refused before anything is made. CanStart refuses online beside the name of a task that is there, so
  /// for an online one that runs again it is asked as for a new one: SIGNING_KEY_MISSING then holds for it too, while
  /// any other answer is about a new review and says nothing sure of this one.
  ///
  /// It lasts as long as the agent's run and outlives this call, as a Start with a prompt does. Whatever refuses it
  /// before the start is an error, and nothing was made; what the start itself refuses is a final reply whose start
  /// carries reason and exitCode. A first start in the checkout is asked and confirmed before, by FirstStart and
  /// ConfirmFirstStart. One of another repository is PlaceUnreadable with NotInProject, one the forge does not know
  /// NoSuchPullRequest.
  ///
  /// A forge this machine does not know is UnknownForge, a missing credential PlaceUnreadable with MissingForgeToken, a
  /// forge that does not answer PlaceUnreadable with Unreachable, and a shut vault VaultLocked. Several tasks that
  /// review it are SeveralReviews, also while the agent of one works; ReviewWorking is for the only one.
  Future<StartReviewAnswer> startReview(StartReviewRequest request) =>
      _caller.once(TaskControlContract.name, 'StartReview', request.toJson(), StartReviewAnswer.fromJson);

  /// As [startReview], each answer as it comes.
  Stream<StartReviewAnswer> startReviewStream(StartReviewRequest request) =>
      _caller.stream(TaskControlContract.name, 'StartReview', request.toJson(), StartReviewAnswer.fromJson);

  /// Stops a task and the helpers Porelo started beside it.
  ///
  /// The container is stopped, NOT removed: its filesystem is the task's workspace, so removing it would throw away the
  /// agent's work. Removal is Remove's decision, and asking for it here is what purge used to do.
  ///
  /// On the way down it writes what the task holds, while that is still knowable - whoever removes it later cannot ask
  /// the container itself.
  Future<StopAnswer> stop(StopRequest request) =>
      _caller.once(TaskControlContract.name, 'Stop', request.toJson(), StopAnswer.fromJson);

  /// Ends a start under way, whoever began it, before its container exists and after.
  ///
  /// What the start made for a new task is taken away. A task that was there before, brought back or run again, is
  /// stopped and keeps its work. The call that began the start is answered with reason "start_stopped".
  ///
  /// Either the start is ended or it succeeds, never both: once its task is handed to its session or its run, this
  /// answers ALREADY_OVER and touches nothing, and Stop ends the task. Not served on a task's own socket, which answers
  /// MethodNotFound.
  Future<StopStartAnswer> stopStart(StopStartRequest request) =>
      _caller.once(TaskControlContract.name, 'StopStart', request.toJson(), StopStartAnswer.fromJson);

  /// Reads one of a task's log files, and asked for a stream follows it as it is written.
  ///
  /// The log name is checked against the files that are there rather than resolved as a path.
  Future<TailAnswer> tail(TailRequest request) =>
      _caller.once(TaskControlContract.name, 'Tail', request.toJson(), TailAnswer.fromJson);

  /// As [tail], each answer as it comes.
  Stream<TailAnswer> tailStream(TailRequest request) =>
      _caller.stream(TaskControlContract.name, 'Tail', request.toJson(), TailAnswer.fromJson);

  /// The same answer, again whenever it changes.
  ///
  /// Called without asking for a stream this answers once, exactly as List does, so a client that cannot stream is not
  /// locked out of the data.
  ///
  /// Asked for a stream it sends the whole list on every change and nothing in between. The age in state is
  /// deliberately not a change: it moves on its own, and a view that redrew for it would redraw every second forever.
  ///
  /// startsHeld, restartedAt, usageReached and deputy as List answers them; a hold set or lifted, a limit recorded,
  /// cleared or ended, a change of the deputy's state, one of a task's heldRevision and a view opened or ended are each
  /// a change. So is each change of a start, sent at most once a second for one start; a start that begins, fails or
  /// goes is always sent. On a task's own socket a change of a start alone sends nothing.
  Future<WatchAnswer> watch(WatchRequest request) =>
      _caller.once(TaskControlContract.name, 'Watch', request.toJson(), WatchAnswer.fromJson);

  /// As [watch], each answer as it comes.
  Stream<WatchAnswer> watchStream(WatchRequest request) =>
      _caller.stream(TaskControlContract.name, 'Watch', request.toJson(), WatchAnswer.fromJson);
}

/// The known words; a later version may add one.
abstract final class Activity {
  static const done = 'DONE';
  static const dead = 'DEAD';
  static const waiting = 'WAITING';
  static const working = 'WORKING';
  static const idle = 'IDLE';
  static const atRest = 'AT_REST';
  static const ended = 'ENDED';
  static const unknown = 'UNKNOWN';

  static const values = [done, dead, waiting, working, idle, atRest, ended, unknown];
}

/// An agent binary installed on this machine.
final class Agent {
  const Agent({
    required this.name,
    required this.label,
    required this.binary,
    required this.version,
    required this.from,
    required this.services,
    required this.found,
    required this.foundProvider,
    required this.foundPaths,
    this.foundVia,
    this.efforts,
    this.modelFlag,
    required this.canLogIn,
    required this.loginCommand,
    required this.loginArguments,
    required this.loginDocumentation,
    this.loginFlow,
    required this.allowedDomains,
    required this.refusedDomains,
    required this.artifacts,
    required this.commitsAs,
  });

  factory Agent.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Agent(
      name: members.required('name', Members.text),
      label: members.required('label', Members.text),
      binary: members.required('binary', Members.text),
      version: members.required('version', Members.text),
      from: members.required('from', Members.text),
      services: members.required('services', Members.listOf(AdapterServiceDescribed.fromJson)),
      found: members.required('found', Members.text),
      foundProvider: members.required('foundProvider', Members.text),
      foundPaths: members.required('foundPaths', Members.listOf(Members.text)),
      foundVia: members.optional('foundVia', Members.text),
      efforts: members.optional('efforts', Members.listOf(Members.text)),
      modelFlag: members.optional('modelFlag', Members.text),
      canLogIn: members.required('canLogIn', Members.flag),
      loginCommand: members.required('loginCommand', Members.listOf(Members.text)),
      loginArguments: members.required('loginArguments', Members.listOf(Members.text)),
      loginDocumentation: members.required('loginDocumentation', Members.text),
      loginFlow: members.optional('loginFlow', Members.text),
      allowedDomains: members.required('allowedDomains', Members.listOf(Members.text)),
      refusedDomains: members.required('refusedDomains', Members.listOf(Members.text)),
      artifacts: members.required('artifacts', Members.listOf(InstallArtifact.fromJson)),
      commitsAs: members.required('commitsAs', GitIdentity.fromJson),
    );
  }

  /// Name the binary calls itself by, which is what Start takes.
  final String name;

  /// Human-readable name.
  final String label;

  /// The command it runs inside the container.
  final String binary;

  /// The build this agent pins, from its own manifest, or "" when it pins none. NOT what the binary answers if asked
  /// its version: nothing here executes it to find out, so two machines showing the same value are running the same
  /// declared build.
  final String version;

  /// Where the binary was found.
  final String from;

  /// The services its describe names, each with its contract, version and functions.
  final List<AdapterServiceDescribed> services;

  /// What the agent finds of itself on this machine, and presence only: SIGNED_IN, NOT_SIGNED_IN or CANNOT_SAY, which
  /// an agent built before it can be asked answers and is never not signed in. It and the fields after it are as the
  /// reading before this call found them: the daemon reads them when the agent's program is new or changed and again in
  /// the background after an answer, at most once in 10 seconds (under the polling factor), so a sign-in shows within
  /// about 10 seconds and one call.
  final String found;

  /// The provider it was found signed in to, or "".
  final String foundProvider;

  /// The paths found, its command on this account's PATH included.
  final List<String> foundPaths;

  /// How it was found SIGNED_IN where not by sign-in files of its own: "vault" when the vault holds the credential a
  /// start of it takes, for foundProvider, as the start judges it. Absent when its own sign-in files were found. A shut
  /// vault is CANNOT_SAY, never NOT_SIGNED_IN. A client starting this agent passes foundProvider as the start's
  /// provider: it may not be the default.
  final String? foundVia;

  /// The reasoning efforts this agent takes, in its definition's order, as Start's effort takes them. Empty for an
  /// agent whose definition declares none: it takes no effort. An older daemon omits it, and a client takes that as
  /// empty.
  final List<String>? efforts;

  /// The flag its definition declares for a model, which Start's model is passed with. Absent for an agent that takes
  /// no model: Start refuses a model for it, so a client orders none.
  final String? modelFlag;

  /// How this agent logs itself in, as arguments to its own binary, and where that is described.
  ///
  /// Declared by the agent, never guessed here: some agents open a browser and some print a link and a code, and only
  /// the second kind works on a machine somebody reaches over ssh. A client runs loginCommand in a TERMINAL on that
  /// machine: the login runs in a container of its own, and what it makes goes into the vault.
  ///
  /// canLogIn is false for most agents: one whose credential is an API key has nothing to log in to, and the manifest
  /// saying nothing is how it says so.
  final bool canLogIn;

  /// What to run ON THAT MACHINE, in a terminal, to log this agent in. Empty when it cannot.
  ///
  /// Answered rather than composed by a client: a client that spells out 'porelo vault login <agent>' is right until
  /// the day that verb moves, and then every client is wrong at once.
  final List<String> loginCommand;

  /// What that command will run inside its throwaway container - the agent's own binary and whatever it declared. Shown
  /// so a person can see what they are about to start; running it is loginCommand's business, not a client's.
  final List<String> loginArguments;

  /// Where that login is described, or "". Worth reading BEFORE running one on a remote machine.
  final String loginDocumentation;

  /// How its sign-in works: "paste-code", "device-code" or "loopback". Absent when the definition names none. A
  /// loopback sign-in is refused over SSH, before its container starts.
  final String? loginFlow;

  /// Hosts this agent needs, added to a task's egress on top of the project's own.
  final List<String> allowedDomains;

  /// Hosts this agent declares and is deliberately NOT given. Not the same as absent from allowedDomains: these were
  /// asked for and refused on purpose, which is worth showing beside what was granted rather than leaving as a silence.
  final List<String> refusedDomains;

  /// What this agent fetches when its image is built, each with the digest that pins it. Empty is a real state and not
  /// a gap: an agent that writes its tool into the image fetches nothing, so it has a pinned version and no digest at
  /// all.
  final List<InstallArtifact> artifacts;

  /// The identity this agent's commits carry, from its own manifest. This is what tells a person looking at a commit
  /// whether an agent or a person wrote it, and it is what the pre-push guard on an operator's own checkout matches on.
  final GitIdentity commitsAs;

  Map<String, Object?> toJson() => {
    'name': name,
    'label': label,
    'binary': binary,
    'version': version,
    'from': from,
    'services': [for (final e1 in services) e1.toJson()],
    'found': found,
    'foundProvider': foundProvider,
    'foundPaths': foundPaths,
    'foundVia': ?foundVia,
    'efforts': ?efforts,
    'modelFlag': ?modelFlag,
    'canLogIn': canLogIn,
    'loginCommand': loginCommand,
    'loginArguments': loginArguments,
    'loginDocumentation': loginDocumentation,
    'loginFlow': ?loginFlow,
    'allowedDomains': allowedDomains,
    'refusedDomains': refusedDomains,
    'artifacts': [for (final e1 in artifacts) e1.toJson()],
    'commitsAs': commitsAs.toJson(),
  };

  @override
  String toString() =>
      'Agent(name, label, binary, version, from, services, found, foundProvider, foundPaths, foundVia, efforts, modelFlag, canLogIn, loginCommand, loginArguments, loginDocumentation, loginFlow, allowedDomains, refusedDomains, artifacts, commitsAs)';
}

/// The answer of Agents.
final class AgentsAnswer {
  const AgentsAnswer({required this.agents, required this.failures, required this.shadowed});

  factory AgentsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AgentsAnswer(
      agents: members.required('agents', Members.listOf(Agent.fromJson)),
      failures: members.required('failures', Members.mapOf(Members.text)),
      shadowed: members.required('shadowed', Members.listOf(ShadowedAgent.fromJson)),
    );
  }

  /// One entry per agent NAME, never two: they are held by name, so a name appears once whatever is installed. A second
  /// binary claiming a name already taken does not appear here at all - it lands in 'failures'.
  final List<Agent> agents;

  /// Binaries that are installed and could not be asked what they are, by file name. An agent that fails to describe
  /// itself is unusable, and leaving it out would read as not installed. A name collision is NOT here: nothing is
  /// broken in that case, one copy runs.
  final Map<String, String> failures;

  /// Binaries that are installed and never run. Two causes, one consequence: an earlier location holds the same file
  /// name, or another binary claimed the same declared name first. Neither has an Agent entry to carry a flag, which is
  /// why this is a list rather than a field on one.
  final List<ShadowedAgent> shadowed;

  Map<String, Object?> toJson() => {
    'agents': [for (final e1 in agents) e1.toJson()],
    'failures': failures,
    'shadowed': [for (final e1 in shadowed) e1.toJson()],
  };

  @override
  String toString() => 'AgentsAnswer(agents, failures, shadowed)';
}

/// The request of Agents.
final class AgentsRequest {
  const AgentsRequest();

  factory AgentsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const AgentsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'AgentsRequest()';
}

/// The answer of CanStart.
final class CanStartAnswer {
  const CanStartAnswer({
    required this.ready,
    required this.missing,
    required this.outcome,
    required this.agent,
    required this.provider,
    required this.credential,
    required this.storeCommand,
    required this.importCommand,
    required this.agentSource,
    required this.agentFoundIn,
    required this.signedIn,
    required this.loginCommand,
    required this.detail,
    required this.host,
    required this.hostKeys,
    required this.settingsToAllow,
    required this.settingsHash,
    required this.file,
    required this.commit,
    required this.sources,
    this.checkoutReason,
    this.target,
    this.missingForgeCredential,
    required this.addKeyCommand,
    this.runtimeNotice,
  });

  factory CanStartAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CanStartAnswer(
      ready: members.required('ready', Members.flag),
      missing: members.required('missing', Members.listOf(MissingCredential.fromJson)),
      outcome: members.required('outcome', Members.text),
      agent: members.required('agent', Members.text),
      provider: members.required('provider', Members.text),
      credential: members.required('credential', Members.text),
      storeCommand: members.required('storeCommand', Members.listOf(Members.text)),
      importCommand: members.required('importCommand', Members.listOf(Members.text)),
      agentSource: members.required('agentSource', Members.text),
      agentFoundIn: members.required('agentFoundIn', Members.text),
      signedIn: members.required('signedIn', Members.listOf(Members.text)),
      loginCommand: members.required('loginCommand', Members.listOf(Members.text)),
      detail: members.required('detail', Members.text),
      host: members.required('host', Members.text),
      hostKeys: members.required('hostKeys', Members.listOf(HostKey.fromJson)),
      settingsToAllow: members.required('settingsToAllow', Members.listOf(SettingToAllow.fromJson)),
      settingsHash: members.required('settingsHash', Members.text),
      file: members.required('file', Members.text),
      commit: members.required('commit', Members.text),
      sources: members.required('sources', Members.listOf(SourceCheck.fromJson)),
      checkoutReason: members.optional('checkoutReason', Members.text),
      target: members.optional('target', WorkTarget.fromJson),
      missingForgeCredential: members.optional('missingForgeCredential', MissingForgeCredential.fromJson),
      addKeyCommand: members.required('addKeyCommand', Members.listOf(Members.text)),
      runtimeNotice: members.optional('runtimeNotice', RuntimeNotice.fromJson),
    );
  }

  /// Whether work could start. True exactly when outcome is READY, so branch on whichever suits - but never infer the
  /// ACTION from this alone: three different things somebody has to do all arrive as false.
  final bool ready;

  /// Credentials missing for optional services beside the agent; these do not hold the start back. Empty off a host,
  /// with no project, or before the check gets this far. A shut vault answers VAULT_LOCKED with missing empty. Each
  /// entry here has afterStore "ask-again".
  final List<MissingCredential> missing;

  /// One of [StartOutcome], or a word this code does not know.
  final String outcome;

  /// The agent this was answered for. "" when none was settled.
  final String agent;

  /// The provider serving it. "" when the agent is not brokered, or none was settled.
  final String provider;

  /// The vault key this run would look for. "" when the question never got that far.
  ///
  /// The name ACTUALLY looked for, not the one that ought to apply: a vault written before credentials were keyed by
  /// provider still answers under the agent's own name, so this can be either. Render this, not a name of your own
  /// composing - otherwise the sentence on screen names a key that would be right in a vault the person does not have.
  final String credential;

  /// What to run ON THAT MACHINE to store it, as arguments, with CREDENTIAL_MISSING. Empty otherwise. Answered here
  /// rather than joined together from Providers() by a client: it is a string this already builds, and a second place
  /// that builds it is a second place it can drift.
  final List<String> storeCommand;

  /// What to run ON THAT MACHINE to copy the API key the agent already holds into the vault, as arguments, with
  /// CREDENTIAL_MISSING. Empty otherwise, also for an agent found signed in with a subscription, whose sign-in is never
  /// copied: the person signs in for Porelo instead. Offer it before storeCommand, since nothing has to be retyped.
  final List<String> importCommand;

  /// Where the agent was named: FLAG, PROJECT (the repository's own agent in the project file), SIGNED_IN (the one
  /// agent found signed in) or ONLY_ONE. "" when none was settled. Show an unknown one as it comes.
  final String agentSource;

  /// Where its sign-in was found, an absolute path on that machine. "" when none was.
  final String agentFoundIn;

  /// With SEVERAL_AGENTS: the agents found signed in, for a choice to put first. No client reads detail for them.
  final List<String> signedIn;

  /// What to run ON THAT MACHINE to sign the agent in, as arguments. Empty where there is nothing to run.
  final List<String> loginCommand;

  /// Prose for a person, always set. Never parsed.
  final String detail;

  /// With UNKNOWN_HOST_KEY: the host, spelled exactly as TrustHostKey wants it - with its port off port 22. ""
  /// otherwise.
  final String host;

  /// With UNKNOWN_HOST_KEY: what that host offers right now. Empty otherwise.
  final List<HostKey> hostKeys;

  /// With SETTINGS_NOT_ALLOWED: what is to be allowed, in the order porelo.yml writes it. Empty otherwise.
  final List<SettingToAllow> settingsToAllow;

  /// With SETTINGS_NOT_ALLOWED: the SHA-256, hex, over settingsToAllow exactly as answered; what AllowSettings takes.
  /// "" otherwise.
  final String settingsHash;

  /// With SETTINGS_UNSIGNED: the file, relative to the repository ("porelo.yml"). "" otherwise.
  final String file;

  /// With SETTINGS_UNSIGNED: the commit that changed it unsigned, full hash. "" otherwise.
  final String commit;

  /// One check for each source: for a call with sources, one entry for each of them in the call's order, two that share
  /// a directory included; otherwise one for each subtree of the repository's checkout and, beside subtrees, for each
  /// submodule, by directory. Empty for a guarded start in a checkout, whose subtrees' repositories get nothing, for a
  /// start on one repository without subtrees, and where the question never got that far. Nothing is fetched or made,
  /// so a chosen repository's submodule is found by Start alone.
  final List<SourceCheck> sources;

  /// With CHECKOUT_REFUSED.
  ///
  /// One of [CheckoutReason], or a word this code does not know.
  final String? checkoutReason;

  /// Where the task's work would go. Set as soon as the repository is settled, whatever the outcome; absent before, for
  /// noGate, readOnly and allRepositories, and in an offline project.
  final WorkTarget? target;

  /// With FORGE_CREDENTIAL_MISSING.
  final MissingForgeCredential? missingForgeCredential;

  /// With SIGNING_KEY_MISSING: what to run ON THAT MACHINE to add a key, as arguments. Empty otherwise.
  final List<String> addKeyCommand;

  /// There only for a start whose task would count as weaker, while this account was not yet told what a task of this
  /// runtime lacks. The daemon that runs the tasks keeps what was said, for each runtime with the set of protections it
  /// lacks; another set is said again. A client shows it and passes its id with the start, and a start that goes ahead
  /// records it. A start without it goes ahead too and leaves the notice to be said. The command line gives the notice
  /// itself.
  final RuntimeNotice? runtimeNotice;

  Map<String, Object?> toJson() => {
    'ready': ready,
    'missing': [for (final e1 in missing) e1.toJson()],
    'outcome': outcome,
    'agent': agent,
    'provider': provider,
    'credential': credential,
    'storeCommand': storeCommand,
    'importCommand': importCommand,
    'agentSource': agentSource,
    'agentFoundIn': agentFoundIn,
    'signedIn': signedIn,
    'loginCommand': loginCommand,
    'detail': detail,
    'host': host,
    'hostKeys': [for (final e1 in hostKeys) e1.toJson()],
    'settingsToAllow': [for (final e1 in settingsToAllow) e1.toJson()],
    'settingsHash': settingsHash,
    'file': file,
    'commit': commit,
    'sources': [for (final e1 in sources) e1.toJson()],
    'checkoutReason': ?checkoutReason,
    'target': ?target?.toJson(),
    'missingForgeCredential': ?missingForgeCredential?.toJson(),
    'addKeyCommand': addKeyCommand,
    'runtimeNotice': ?runtimeNotice?.toJson(),
  };

  @override
  String toString() =>
      'CanStartAnswer(ready, missing, outcome, agent, provider, credential, storeCommand, importCommand, agentSource, agentFoundIn, signedIn, loginCommand, detail, host, hostKeys, settingsToAllow, settingsHash, file, commit, sources, checkoutReason, target, missingForgeCredential, addKeyCommand, runtimeNotice)';
}

/// The request of CanStart.
///
/// Its members belong to the functions they belong to in StartRequest, and are refused alike; with several, the first
/// in the order here.
final class CanStartRequest {
  const CanStartRequest({
    this.project,
    this.repository,
    this.noGate,
    this.allRepositories,
    this.readOnly,
    this.given,
    this.effort,
    this.task,
    this.short,
    this.noAgent,
    this.agent,
    this.provider,
    this.credentialType,
    this.credentials,
    this.parameters,
    this.branch,
    this.online,
    this.from,
    this.fromLanded,
    this.goesOnIn,
    this.upstream,
    this.rights,
    this.toolGrants,
    this.readLanded,
    this.projectServices,
    this.place,
    this.sources,
    this.checkout,
  });

  factory CanStartRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CanStartRequest(
      project: members.optional('project', Members.text),
      repository: members.optional('repository', Members.text),
      noGate: members.optional('noGate', Members.flag),
      allRepositories: members.optional('allRepositories', Members.flag),
      readOnly: members.optional('readOnly', Members.flag),
      given: members.optional('given', Members.mapOf(Members.text)),
      effort: members.optional('effort', Members.text),
      task: members.optional('task', Members.text),
      short: members.optional('short', Members.text),
      noAgent: members.optional('noAgent', Members.flag),
      agent: members.optional('agent', Members.text),
      provider: members.optional('provider', Members.text),
      credentialType: members.optional('credentialType', Members.text),
      credentials: members.optional('credentials', Members.mapOf(Members.text)),
      parameters: members.optional('parameters', Members.mapOf(ParameterValue.fromJson)),
      branch: members.optional('branch', Members.text),
      online: members.optional('online', Members.flag),
      from: members.optional('from', Members.text),
      fromLanded: members.optional('fromLanded', LandedBase.fromJson),
      goesOnIn: members.optional('goesOnIn', Members.text),
      upstream: members.optional('upstream', Members.text),
      rights: members.optional('rights', Members.listOf(Members.text)),
      toolGrants: members.optional('toolGrants', Members.listOf(ToolGrant.fromJson)),
      readLanded: members.optional('readLanded', Members.listOf(Members.text)),
      projectServices: members.optional('projectServices', Members.flag),
      place: members.optional('place', Place.fromJson),
      sources: members.optional('sources', Members.listOf(ChosenSource.fromJson)),
      checkout: members.optional('checkout', NewCheckout.fromJson),
    );
  }

  /// The function each member belongs to, by its name on the wire; one not here belongs to the contract's own.
  static const functions = {
    'allRepositories': 'Projects',
    'readOnly': 'Projects',
    'given': 'TaskFiles',
    'credentialType': 'Vault',
    'credentials': 'Vault',
    'parameters': 'Projects',
    'branch': 'Gate',
    'online': 'Gate',
    'from': 'Gate',
    'fromLanded': 'Gate',
    'goesOnIn': 'Gate',
    'upstream': 'Gate',
    'readLanded': 'Gate',
    'projectServices': 'Projects',
    'place': 'Gate',
    'sources': 'Projects',
    'checkout': 'Projects',
  };

  /// Project NAME, as Start takes it. Omitted, no project is checked - which is how an interface asks about the machine
  /// before a project has been chosen. A name this machine does not have is an ANSWER here (NO_PROJECT_FILE, naming
  /// what it does have), not an error.
  final String? project;

  /// Which of the project's repositories the task would be for, exactly as Start takes it. Omitted with a project
  /// given, the answer is NO_REPOSITORY_CHOSEN - because that is what Start would do. Pass noGate when the run would
  /// have no gate: such a run needs none, and one named is still refused as Start refuses it, before anything about its
  /// agent.
  final String? repository;

  /// Whether the run would have no workspace and no git gate, as Start takes it. On a daemon without Gate, a question
  /// without it is refused as Start is.
  final bool? noGate;

  /// Whether the run would read every repository of the project, as Start takes it. Answered from the options alone:
  /// beside repository, noGate or branch it is ALL_REPOSITORIES_REFUSED; otherwise no repository needs naming, and the
  /// rest is answered as for a run without a gate. Whether each repository can be read is not asked here, since that
  /// reaches every upstream: Start names each one it cannot read, and refuses when it can read none.
  final bool? allRepositories;

  /// Whether the run would read its one repository, as Start takes it. Beside allRepositories, noGate or branch, from
  /// or upstream it is READ_ONLY_REFUSED; otherwise the repository is named as for any start (else
  /// NO_REPOSITORY_CHOSEN), and the rest is answered as for a run on it without a gate.
  final bool? readOnly;

  /// The files Start would be given, as it takes them; checked by the same rule, GIVEN_REFUSED otherwise. Their text is
  /// not kept.
  final Map<String, String>? given;

  /// The effort Start would be given, as it takes it; one the agent does not list is EFFORT_REFUSED.
  final String? effort;

  /// The task name Start would be given. Omitted, no name is checked. The length rule needs the project, so without one
  /// only the characters are.
  final String? task;

  /// Optional container spelling: [a-z][a-z0-9-]*, at most 16 characters, no underscore or porelo- prefix. Recorded at
  /// creation, alongside the project's short spelling; an existing task keeps its name. Container creation currently
  /// retains the legacy name.
  final String? short;

  /// Whether the run would have no agent, as Start takes it. No agent, provider, sign-in or model is then asked for,
  /// and agent and provider of the answer are "", as is credential but with UNKNOWN_DESTINATION, where it names the
  /// entry. A model the project file names for a provider this machine does not know is still UNKNOWN_PROVIDER, and
  /// everything else is checked as for any start. With it, agent, provider, credentialType, effort, a non-empty
  /// credentials and a non-empty rights are refused as InvalidParameter naming the member, where Start answers exitCode
  /// 64. A credential nobody has granted does not hold such a start back, since it is a shell. Omitted means false.
  final bool? noAgent;

  /// Agent to run. Omitted, the agent the project file names for the repository, else the only one installed.
  final String? agent;

  /// Provider to route through. Omitted, the one Start would take.
  final String? provider;

  /// Overrides the stored credential kind for this question, as Start takes it.
  final String? credentialType;

  /// The credentials the run would add, as Start takes them. Each the project or the run names must be for a
  /// destination declared here, or the answer is UNKNOWN_DESTINATION.
  final Map<String, String>? credentials;

  /// The values Start would be handed, as it takes them. One the project's declaration does not allow is
  /// PARAMETER_REFUSED.
  final Map<String, ParameterValue>? parameters;

  /// The task's branch at the forge, named outright, as Start takes it. Omitted, the one Start would settle. One its
  /// pattern refuses is BRANCH_REFUSED.
  final String? branch;

  /// Whether the task would be online, as Start takes it. One that cannot be is ONLINE_REFUSED, and beside goesOnIn it
  /// is PULL_REQUEST_REFUSED.
  final bool? online;

  /// The explicit starting branch, as Start takes it; only checked, nothing started.
  final String? from;

  /// The landed work the run would start on, as Start takes it; only checked, nothing started. One Start would refuse
  /// is LANDED_REFUSED.
  final LandedBase? fromLanded;

  /// The open pull request the run would go on in, as Start takes it; read at its forge, nothing started. One Start
  /// would refuse is PULL_REQUEST_REFUSED; a forge that cannot be read is the same error as at Start.
  final String? goesOnIn;

  /// The upstream override, as Start takes it; only checked, nothing started.
  final String? upstream;

  /// The run's rights, as Start takes them, push at a pull request in 'default' among them; refused by the same errors.
  ///
  /// One of [Right], or a word this code does not know.
  final List<String>? rights;

  /// What the run may call of the project's services and outside MCP servers, as Start takes it; absent and empty mean
  /// what they mean there: absent takes everything the project file releases, or through a task's own endpoint the
  /// grant of the task that asks, at another task's unreviewed work nothing, and an empty list grants nothing. Refused
  /// by the same errors, serverNotListed and toolNotReleased before the repository, the agent or its credential is
  /// looked at. Without a project it is not judged.
  final List<ToolGrant>? toolGrants;

  /// The tasks whose landed work the run would read, as Start takes them.
  final List<String>? readLanded;

  /// Whether the run would get the project's services, as Start takes it; refused by the same errors.
  final bool? projectServices;

  /// Where the run would work, as Start takes it; refused by the same errors.
  final Place? place;

  /// The sources and the new checkout, as Start takes them; only checked, nothing made.
  final List<ChosenSource>? sources;

  final NewCheckout? checkout;

  Map<String, Object?> toJson() => {
    'project': ?project,
    'repository': ?repository,
    'noGate': ?noGate,
    'allRepositories': ?allRepositories,
    'readOnly': ?readOnly,
    'given': ?given,
    'effort': ?effort,
    'task': ?task,
    'short': ?short,
    'noAgent': ?noAgent,
    'agent': ?agent,
    'provider': ?provider,
    'credentialType': ?credentialType,
    'credentials': ?credentials,
    if (parameters case final v1?) 'parameters': {for (final e2 in v1.entries) e2.key: e2.value.toJson()},
    'branch': ?branch,
    'online': ?online,
    'from': ?from,
    'fromLanded': ?fromLanded?.toJson(),
    'goesOnIn': ?goesOnIn,
    'upstream': ?upstream,
    'rights': ?rights,
    if (toolGrants case final v1?) 'toolGrants': [for (final e2 in v1) e2.toJson()],
    'readLanded': ?readLanded,
    'projectServices': ?projectServices,
    'place': ?place?.toJson(),
    if (sources case final v1?) 'sources': [for (final e2 in v1) e2.toJson()],
    'checkout': ?checkout?.toJson(),
  };

  @override
  String toString() =>
      'CanStartRequest(project, repository, noGate, allRepositories, readOnly, given, effort, task, short, noAgent, agent, provider, credentialType, credentials, parameters, branch, online, from, fromLanded, goesOnIn, upstream, rights, toolGrants, readLanded, projectServices, place, sources, checkout)';
}

/// What a start asks a person's computer to certify: the key of the one principal, until the end.
final class CertificateAsk {
  const CertificateAsk({
    required this.start,
    required this.key,
    required this.principal,
    required this.key_id,
    required this.valid_before,
    required this.certifiers,
  });

  factory CertificateAsk.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CertificateAsk(
      start: members.required('start', Members.text),
      key: members.required('key', Members.text),
      principal: members.required('principal', Members.text),
      key_id: members.required('key_id', Members.text),
      valid_before: members.required('valid_before', Members.text),
      certifiers: members.required('certifiers', Members.listOf(Members.text)),
    );
  }

  /// The id of this one wait, for Certify.
  final String start;

  /// The task's public key, ssh-ed25519 AAAA...
  final String key;

  /// The one principal the certificate names, task:<project>:<task>.
  final String principal;

  /// The certificate's key id.
  final String key_id;

  /// When it ends, ISO-8601 in UTC.
  final String valid_before;

  /// The keys that may certify, as TaskCertificates says whose they are; empty for a task with no project, which its
  /// starter's key certifies.
  final List<String> certifiers;

  Map<String, Object?> toJson() => {
    'start': start,
    'key': key,
    'principal': principal,
    'key_id': key_id,
    'valid_before': valid_before,
    'certifiers': certifiers,
  };

  @override
  String toString() => 'CertificateAsk(start, key, principal, key_id, valid_before, certifiers)';
}

/// One open pull request from a branch of a checkout's repository.
final class CheckoutPullRequest {
  const CheckoutPullRequest({
    required this.number,
    required this.url,
    required this.title,
    this.target,
    this.task,
    required this.working,
  });

  factory CheckoutPullRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CheckoutPullRequest(
      number: members.required('number', Members.whole),
      url: members.required('url', Members.text),
      title: members.required('title', Members.text),
      target: members.optional('target', Members.text),
      task: members.optional('task', Members.text),
      working: members.required('working', Members.flag),
    );
  }

  /// Its number at the forge.
  final int number;

  /// Its https address, which StartReview takes.
  final String url;

  /// Its title as the forge has it; may be "".
  final String title;

  /// The branch it goes into; absent where the forge does not say.
  final String? target;

  /// The task of this checkout that reviews it, such as "review-128"; absent when none does. Where several do, the one
  /// whose agent works now, else the newest; StartReview then answers SeveralReviews.
  final String? task;

  /// Whether the agent of task works now, so that StartReview is refused; false without task.
  final bool working;

  Map<String, Object?> toJson() => {
    'number': number,
    'url': url,
    'title': title,
    'target': ?target,
    'task': ?task,
    'working': working,
  };

  @override
  String toString() => 'CheckoutPullRequest(number, url, title, target, task, working)';
}

/// The answer of CheckoutPullRequests.
final class CheckoutPullRequestsAnswer {
  const CheckoutPullRequestsAnswer({required this.pullRequests, this.cursor});

  factory CheckoutPullRequestsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CheckoutPullRequestsAnswer(
      pullRequests: members.required('pullRequests', Members.listOf(CheckoutPullRequest.fromJson)),
      cursor: members.optional('cursor', Members.text),
    );
  }

  /// Newest first, as the forge gives them; may be empty although cursor names a further page.
  final List<CheckoutPullRequest> pullRequests;

  /// The next page's cursor; absent on the last page.
  final String? cursor;

  Map<String, Object?> toJson() => {
    'pullRequests': [for (final e1 in pullRequests) e1.toJson()],
    'cursor': ?cursor,
  };

  @override
  String toString() => 'CheckoutPullRequestsAnswer(pullRequests, cursor)';
}

/// The request of CheckoutPullRequests.
final class CheckoutPullRequestsRequest {
  const CheckoutPullRequestsRequest({required this.checkout, required this.branch, this.cursor});

  factory CheckoutPullRequestsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CheckoutPullRequestsRequest(
      checkout: members.required('checkout', Members.text),
      branch: members.required('branch', Members.text),
      cursor: members.optional('cursor', Members.text),
    );
  }

  /// The checkout's path on this machine; one that is not absolute is InvalidParameter.
  final String checkout;

  /// The branch the pull requests are open from; "" is InvalidParameter.
  final String branch;

  /// From the previous answer's cursor; absent for the first page.
  final String? cursor;

  Map<String, Object?> toJson() => {'checkout': checkout, 'branch': branch, 'cursor': ?cursor};

  @override
  String toString() => 'CheckoutPullRequestsRequest(checkout, branch, cursor)';
}

/// The known words; a later version may add one.
abstract final class CheckoutReason {
  static const folderMissing = 'FOLDER_MISSING';
  static const notWritable = 'NOT_WRITABLE';
  static const nameTaken = 'NAME_TAKEN';
  static const nameRefused = 'NAME_REFUSED';

  static const values = [folderMissing, notWritable, nameTaken, nameRefused];
}

/// A task can work on several repositories at once, each a directory of its checkout added with git subtree and
/// --squash. A source is one such repository, its directory its prefix in the checkout, with no slash at its end.
///
/// One repository chosen for a new checkout: where it comes from and which branch is added.
final class ChosenSource {
  const ChosenSource({required this.address, this.branch, this.directory});

  factory ChosenSource.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ChosenSource(
      address: members.required('address', Members.text),
      branch: members.optional('branch', Members.text),
      directory: members.optional('directory', Members.text),
    );
  }

  /// Its https or ssh address, as the forge or project.yml gives it; for a project's repository its name in the project
  /// instead, with project set on the call.
  final String address;

  /// The branch that is added. Absent: the repository's default branch.
  final String? branch;

  /// Its directory in the checkout, one path component. Absent: the repository's name after its address. Two sources
  /// that would share one, case ignored, are each refused as DIRECTORY_TAKEN.
  final String? directory;

  Map<String, Object?> toJson() => {'address': address, 'branch': ?branch, 'directory': ?directory};

  @override
  String toString() => 'ChosenSource(address, branch, directory)';
}

/// The answer of CloseView.
final class CloseViewAnswer {
  const CloseViewAnswer({required this.closed});

  factory CloseViewAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CloseViewAnswer(closed: members.required('closed', Members.flag));
  }

  /// True when a view was open and is closed; false when none was open or the task has none.
  final bool closed;

  Map<String, Object?> toJson() => {'closed': closed};

  @override
  String toString() => 'CloseViewAnswer(closed)';
}

/// The request of CloseView.
final class CloseViewRequest {
  const CloseViewRequest({required this.task});

  factory CloseViewRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CloseViewRequest(task: members.required('task', Members.text));
  }

  /// Container name.
  final String task;

  Map<String, Object?> toJson() => {'task': task};

  @override
  String toString() => 'CloseViewRequest(task)';
}

/// A contract the daemon serves.
final class ContractVersion {
  const ContractVersion({required this.contract, required this.version});

  factory ContractVersion.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ContractVersion(
      contract: members.required('contract', Members.text),
      version: members.required('version', Members.text),
    );
  }

  /// Its name, as the paths of its calls begin: TaskControl.
  final String contract;

  /// Its version, MAJOR.MINOR.
  final String version;

  Map<String, Object?> toJson() => {'contract': contract, 'version': version};

  @override
  String toString() => 'ContractVersion(contract, version)';
}

/// The account's deputy. state is NONE (the account has none), LIVE (its task runs) or DOWN (it has one and its task
/// does not run); task names the deputy's task where state is LIVE or DOWN.
final class Deputy {
  const Deputy({required this.state, this.task});

  factory Deputy.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Deputy(state: members.required('state', Members.text), task: members.optional('task', Members.text));
  }

  final String state;

  final String? task;

  Map<String, Object?> toJson() => {'state': state, 'task': ?task};

  @override
  String toString() => 'Deputy(state, task)';
}

/// The answer of Describe.
final class DescribeAnswer {
  const DescribeAnswer({required this.functions, required this.protections});

  factory DescribeAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DescribeAnswer(
      functions: members.required('functions', Members.listOf(Members.text)),
      protections: members.required('protections', Members.listOf(Members.text)),
    );
  }

  final List<String> functions;

  /// One of [Protection], or a word this code does not know.
  final List<String> protections;

  Map<String, Object?> toJson() => {'functions': functions, 'protections': protections};

  @override
  String toString() => 'DescribeAnswer(functions, protections)';
}

/// The request of Describe.
final class DescribeRequest {
  const DescribeRequest();

  factory DescribeRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const DescribeRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'DescribeRequest()';
}

/// The known words; a later version may add one.
abstract final class ForgeNeed {
  static const fetch = 'FETCH';
  static const push = 'PUSH';
  static const review = 'REVIEW';

  static const values = [fetch, push, review];
}

/// How an agent signs its work.
final class GitIdentity {
  const GitIdentity({required this.name, required this.email});

  factory GitIdentity.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return GitIdentity(name: members.required('name', Members.text), email: members.required('email', Members.text));
  }

  /// Author name on its commits.
  final String name;

  /// Author address on its commits.
  final String email;

  Map<String, Object?> toJson() => {'name': name, 'email': email};

  @override
  String toString() => 'GitIdentity(name, email)';
}

/// A helper of a task that ended for want of memory.
final class HelperEnded {
  const HelperEnded({required this.name, required this.endedBy});

  factory HelperEnded.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HelperEnded(
      name: members.required('name', Members.text),
      endedBy: members.required('endedBy', Members.text),
    );
  }

  /// One of [HelperName], or a word this code does not know.
  final String name;

  /// One of [HelperEndedBy], or a word this code does not know.
  final String endedBy;

  Map<String, Object?> toJson() => {'name': name, 'endedBy': endedBy};

  @override
  String toString() => 'HelperEnded(name, endedBy)';
}

/// The known words; a later version may add one.
abstract final class HelperEndedBy {
  static const helperMemoryLimit = 'helper_memory_limit';
  static const personMemoryLimit = 'person_memory_limit';
  static const machineMemory = 'machine_memory';
  static const memory = 'memory';

  static const values = [helperMemoryLimit, personMemoryLimit, machineMemory, memory];
}

/// The known words; a later version may add one.
abstract final class HelperName {
  static const gate = 'gate';
  static const broker = 'broker';
  static const repository = 'repository';
  static const clearance = 'clearance';
  static const mcp = 'mcp';
  static const egress = 'egress';

  static const values = [gate, broker, repository, clearance, mcp, egress];
}

/// The known words; a later version may add one.
abstract final class HostDirectoryReason {
  static const notAccepted = 'NOT_ACCEPTED';
  static const notThere = 'NOT_THERE';
  static const noFolder = 'NO_FOLDER';
  static const keptClosed = 'KEPT_CLOSED';
  static const noAccessLists = 'NO_ACCESS_LISTS';
  static const replaced = 'REPLACED';

  static const values = [notAccepted, notThere, noFolder, keptClosed, noAccessLists, replaced];
}

/// The answer of Info.
final class InfoAnswer {
  const InfoAnswer({
    required this.vendor,
    required this.product,
    required this.version,
    required this.url,
    required this.contracts,
  });

  factory InfoAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return InfoAnswer(
      vendor: members.required('vendor', Members.text),
      product: members.required('product', Members.text),
      version: members.required('version', Members.text),
      url: members.required('url', Members.text),
      contracts: members.required('contracts', Members.listOf(ContractVersion.fromJson)),
    );
  }

  final String vendor;

  final String product;

  /// The daemon's own version, a build version that moves independently of the contracts' versions. Show it, log it and
  /// put it in a bug report, but do not gate features on it.
  final String version;

  final String url;

  /// Every contract this daemon serves.
  final List<ContractVersion> contracts;

  Map<String, Object?> toJson() => {
    'vendor': vendor,
    'product': product,
    'version': version,
    'url': url,
    'contracts': [for (final e1 in contracts) e1.toJson()],
  };

  @override
  String toString() => 'InfoAnswer(vendor, product, version, url, contracts)';
}

/// The request of Info.
final class InfoRequest {
  const InfoRequest();

  factory InfoRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const InfoRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'InfoRequest()';
}

/// One file an agent fetches while its image is built.
final class InstallArtifact {
  const InstallArtifact({
    required this.url,
    required this.sha256,
    required this.target,
    required this.unverified,
    required this.reason,
    this.owner,
  });

  factory InstallArtifact.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return InstallArtifact(
      url: members.required('url', Members.text),
      sha256: members.required('sha256', Members.text),
      target: members.required('target', Members.text),
      unverified: members.required('unverified', Members.flag),
      reason: members.required('reason', Members.text),
      owner: members.optional('owner', Members.text),
    );
  }

  /// Where it is fetched from.
  final String url;

  /// Expected SHA-256, or "" when there is none - in which case 'unverified' says whether that is deliberate.
  final String sha256;

  /// Absolute path it is installed at.
  final String target;

  /// Whether it is knowingly unverifiable. An artifact with no digest and no reason is a mistake; one with a reason is
  /// a decision somebody made and can be shown as such.
  final bool unverified;

  /// Why it cannot be verified. "" unless 'unverified'.
  final String reason;

  /// Who installs it: "root", before the agent's root steps, or "agent", as the agent's user. Absent, from a daemon
  /// older than the field, means "agent".
  final String? owner;

  Map<String, Object?> toJson() => {
    'url': url,
    'sha256': sha256,
    'target': target,
    'unverified': unverified,
    'reason': reason,
    'owner': ?owner,
  };

  @override
  String toString() => 'InstallArtifact(url, sha256, target, unverified, reason, owner)';
}

/// Work another task of the same project landed in the same repository, for a new task to start on.
final class LandedBase {
  const LandedBase({required this.task, this.branch, this.commit});

  factory LandedBase.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LandedBase(
      task: members.required('task', Members.text),
      branch: members.optional('branch', Members.text),
      commit: members.optional('commit', Members.text),
    );
  }

  /// The task whose landed work it is, by its name.
  final String task;

  /// The branch it landed on, as Landed.branch gives it. Needed only when the task landed on several.
  final String? branch;

  /// The full commit the caller expects there, as Landed.commit gives it. When the landed work is another commit by
  /// then, the start is refused with reason "landed_moved" and nothing is made. Absent, it starts on what is there.
  final String? commit;

  Map<String, Object?> toJson() => {'task': task, 'branch': ?branch, 'commit': ?commit};

  @override
  String toString() => 'LandedBase(task, branch, commit)';
}

/// The answer of List.
final class ListAnswer {
  const ListAnswer({
    required this.tasks,
    required this.unrecognized,
    this.startsHeld,
    this.restartedAt,
    this.usageReached,
    this.deputy,
    this.starts,
  });

  factory ListAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ListAnswer(
      tasks: members.required('tasks', Members.listOf(Task.fromJson)),
      unrecognized: members.required('unrecognized', Members.listOf(Members.text)),
      startsHeld: members.optional('startsHeld', Members.listOf(StartsHold.fromJson)),
      restartedAt: members.optional('restartedAt', Members.text),
      usageReached: members.optional('usageReached', Members.listOf(UsageLimit.fromJson)),
      deputy: members.optional('deputy', Deputy.fromJson),
      starts: members.optional('starts', Members.listOf(RunningStart.fromJson)),
    );
  }

  final List<Task> tasks;

  final List<String> unrecognized;

  final List<StartsHold>? startsHeld;

  final String? restartedAt;

  final List<UsageLimit>? usageReached;

  final Deputy? deputy;

  /// The starts under way and the failed ones, as RunningStart says; an empty list is none. Absent from a daemon older
  /// than 1.14, and always on a task's own socket.
  final List<RunningStart>? starts;

  Map<String, Object?> toJson() => {
    'tasks': [for (final e1 in tasks) e1.toJson()],
    'unrecognized': unrecognized,
    if (startsHeld case final v1?) 'startsHeld': [for (final e2 in v1) e2.toJson()],
    'restartedAt': ?restartedAt,
    if (usageReached case final v1?) 'usageReached': [for (final e2 in v1) e2.toJson()],
    'deputy': ?deputy?.toJson(),
    if (starts case final v1?) 'starts': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() => 'ListAnswer(tasks, unrecognized, startsHeld, restartedAt, usageReached, deputy, starts)';
}

/// The request of List.
final class ListRequest {
  const ListRequest();

  factory ListRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const ListRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'ListRequest()';
}

/// The forge credential a start would need and this machine does not have.
final class MissingForgeCredential {
  const MissingForgeCredential({required this.need, required this.address, required this.command});

  factory MissingForgeCredential.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MissingForgeCredential(
      need: members.required('need', Members.text),
      address: members.required('address', Members.text),
      command: members.required('command', Members.listOf(Members.text)),
    );
  }

  /// One of [ForgeNeed], or a word this code does not know.
  final String need;

  /// The forge's address, without a credential.
  final String address;

  /// The one command to run ON THAT MACHINE, as arguments; never a secret among them.
  final List<String> command;

  Map<String, Object?> toJson() => {'need': need, 'address': address, 'command': command};

  @override
  String toString() => 'MissingForgeCredential(need, address, command)';
}

/// The known words; a later version may add one.
abstract final class Mode {
  static const shell = 'SHELL';
  static const agent = 'AGENT';
  static const unattended = 'UNATTENDED';

  static const values = [shell, agent, unattended];
}

/// The directory of the host a person had mounted into a task, or that there is none.
final class MountedDirectory {
  const MountedDirectory({required this.path, this.place, this.accepted});

  factory MountedDirectory.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MountedDirectory(
      path: members.required('path', Members.text),
      place: members.optional('place', Members.text),
      accepted: members.optional('accepted', Members.text),
    );
  }

  /// Its absolute path on the machine the task runs on; "" when the task has none.
  final String path;

  /// Where it stands in the task, an absolute path in its container. Absent when the task has none.
  final String? place;

  /// UTC, when the person accepted the reminder. Absent when the task has none.
  final String? accepted;

  Map<String, Object?> toJson() => {'path': path, 'place': ?place, 'accepted': ?accepted};

  @override
  String toString() => 'MountedDirectory(path, place, accepted)';
}

/// Where a new checkout is made.
final class NewCheckout {
  const NewCheckout({this.folder, required this.name});

  factory NewCheckout.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return NewCheckout(folder: members.optional('folder', Members.text), name: members.required('name', Members.text));
  }

  /// An existing directory on the machine. Absent: the machine's place for checkouts (AccountSettings.checkouts).
  final String? folder;

  /// The checkout's directory in it, which also names its repository: lowercase letters, digits and inner hyphens.
  final String name;

  Map<String, Object?> toJson() => {'folder': ?folder, 'name': name};

  @override
  String toString() => 'NewCheckout(folder, name)';
}

/// The known words; a later version may add one.
abstract final class Outcome {
  static const notATask = 'NOT_A_TASK';
  static const nothingToStop = 'NOTHING_TO_STOP';
  static const stopped = 'STOPPED';
  static const holdsWork = 'HOLDS_WORK';
  static const nothingKnows = 'NOTHING_KNOWS';
  static const rescueNeedsItRunning = 'RESCUE_NEEDS_IT_RUNNING';
  static const rescueFailed = 'RESCUE_FAILED';
  static const removed = 'REMOVED';
  static const stillRunning = 'STILL_RUNNING';

  static const values = [
    notATask,
    nothingToStop,
    stopped,
    holdsWork,
    nothingKnows,
    rescueNeedsItRunning,
    rescueFailed,
    removed,
    stillRunning,
  ];
}

/// The answer of Projects.
final class ProjectsAnswer {
  const ProjectsAnswer({required this.projects});

  factory ProjectsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProjectsAnswer(projects: members.required('projects', Members.listOf(Project.fromJson)));
  }

  final List<Project> projects;

  Map<String, Object?> toJson() => {
    'projects': [for (final e1 in projects) e1.toJson()],
  };

  @override
  String toString() => 'ProjectsAnswer(projects)';
}

/// The request of Projects.
final class ProjectsRequest {
  const ProjectsRequest();

  factory ProjectsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const ProjectsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'ProjectsRequest()';
}

/// The known words; a later version may add one.
abstract final class Protection {
  static const keepsWorkOverStop = 'keeps_work_over_stop';
  static const noNewPrivileges = 'no_new_privileges';
  static const capabilitiesDropped = 'capabilities_dropped';
  static const privateNetwork = 'private_network';
  static const reapingInit = 'reaping_init';
  static const memoryLimit = 'memory_limit';
  static const processorLimit = 'processor_limit';
  static const processLimit = 'process_limit';
  static const securityLabel = 'security_label';
  static const egressEnforced = 'egress_enforced';
  static const credentialsOutside = 'credentials_outside';
  static const gate = 'gate';

  static const values = [
    keepsWorkOverStop,
    noNewPrivileges,
    capabilitiesDropped,
    privateNetwork,
    reapingInit,
    memoryLimit,
    processorLimit,
    processLimit,
    securityLabel,
    egressEnforced,
    credentialsOutside,
    gate,
  ];
}

/// The answer of Remove.
final class RemoveAnswer {
  const RemoveAnswer({
    required this.outcome,
    required this.work,
    required this.rescuedRef,
    required this.removed,
    required this.detail,
    this.discarded,
  });

  factory RemoveAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RemoveAnswer(
      outcome: members.required('outcome', Members.text),
      work: members.required('work', Members.text),
      rescuedRef: members.required('rescuedRef', Members.text),
      removed: members.required('removed', Members.flag),
      detail: members.required('detail', Members.text),
      discarded: members.optional('discarded', Members.whole),
    );
  }

  /// One of [Outcome], or a word this code does not know.
  final String outcome;

  /// What it held, when that is why it was refused. "" otherwise.
  final String work;

  /// Where rescued work was put. "" when none was.
  final String rescuedRef;

  /// Whether the container was removed.
  final bool removed;

  /// Why, in words, for an outcome that needs one. "" otherwise.
  final String detail;

  /// How many paths the container had that its image did not - what the agent installed inside it, which is destroyed
  /// with the container and has nowhere to arrive, unlike the workspace. Counted only when it was removed, and zero
  /// otherwise. Show it beside the removal: nothing else records that any of it existed. Absent when it was removed but
  /// the runtime could not count them: the number is unknown, never zero.
  final int? discarded;

  Map<String, Object?> toJson() => {
    'outcome': outcome,
    'work': work,
    'rescuedRef': rescuedRef,
    'removed': removed,
    'detail': detail,
    'discarded': ?discarded,
  };

  @override
  String toString() => 'RemoveAnswer(outcome, work, rescuedRef, removed, detail, discarded)';
}

/// The request of Remove.
final class RemoveRequest {
  const RemoveRequest({required this.task, this.rescue, this.force});

  factory RemoveRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RemoveRequest(
      task: members.required('task', Members.text),
      rescue: members.optional('rescue', Members.flag),
      force: members.optional('force', Members.flag),
    );
  }

  /// Container name.
  final String task;

  /// Push what it holds into the gate's mirror before removing it.
  final bool? rescue;

  /// Remove it anyway: stops it if it is running, and discards work that never reached the gate. One flag for both
  /// refusals, deliberately - it is the "I mean it" answer, and splitting it would invite passing whichever one happens
  /// to unblock this run without reading the other.
  final bool? force;

  Map<String, Object?> toJson() => {'task': task, 'rescue': ?rescue, 'force': ?force};

  @override
  String toString() => 'RemoveRequest(task, rescue, force)';
}

/// The answer of Result.
final class ResultAnswer {
  const ResultAnswer({
    required this.name,
    required this.state,
    required this.bytes,
    this.content,
    this.takenAt,
    this.found,
  });

  factory ResultAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ResultAnswer(
      name: members.required('name', Members.text),
      state: members.required('state', Members.text),
      bytes: members.required('bytes', Members.whole),
      content: members.optional('content', Members.text),
      takenAt: members.optional('takenAt', Members.text),
      found: members.optional('found', Members.text),
    );
  }

  final String name;

  final String state;

  final int bytes;

  final String? content;

  /// When the answered file was taken, RFC 3339 in UTC. It moves only when a take finds other bytes than the file kept,
  /// so asking again with now for the same file answers the same time. Absent before anything was taken.
  final String? takenAt;

  /// Only with now: what this take found when it found no usable file while an earlier one is answered: "missing",
  /// "too-large" or "unreadable". Absent when the answer is this take's own file or nothing was handed before.
  final String? found;

  Map<String, Object?> toJson() => {
    'name': name,
    'state': state,
    'bytes': bytes,
    'content': ?content,
    'takenAt': ?takenAt,
    'found': ?found,
  };

  @override
  String toString() => 'ResultAnswer(name, state, bytes, content, takenAt, found)';
}

/// The request of Result.
final class ResultRequest {
  const ResultRequest({required this.task, this.now});

  factory ResultRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ResultRequest(task: members.required('task', Members.text), now: members.optional('now', Members.flag));
  }

  final String task;

  /// Take the file now before answering, as at an end that is not Done. Absent or false answers what was taken.
  final bool? now;

  Map<String, Object?> toJson() => {'task': task, 'now': ?now};

  @override
  String toString() => 'ResultRequest(task, now)';
}

/// One start, whoever began it: a client, the planner, a task or the command line. It is here from the moment its
/// arguments are accepted; a dry run is not.
///
/// It has succeeded when its task is handed to its session or its run, whether the call of Start has returned or not.
/// It then goes, and never before its task is in tasks. One that was stopped goes too. One that failed stays until a
/// start of the same project is accepted that names the same task or the same callerKey, "" never matching, at most 24
/// hours after it failed, and through a restart of the daemon. One whose process is gone before it ended, such as a
/// start inside a daemon that was stopped, is FAILED.
///
/// Its task can be in tasks at the same time: while it is brought back, once its container exists, and after a failure
/// that kept it. container is then the task's name.
final class RunningStart {
  const RunningStart({
    required this.id,
    required this.project,
    required this.task,
    required this.display,
    required this.agent,
    required this.mode,
    required this.callerKey,
    this.container,
    required this.startedAt,
    required this.state,
    this.step,
    this.done,
    this.of,
    required this.progress,
    this.secondsLeft,
    this.reason,
    this.detail,
    this.refusal,
  });

  factory RunningStart.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RunningStart(
      id: members.required('id', Members.text),
      project: members.required('project', Members.text),
      task: members.required('task', Members.text),
      display: members.required('display', Members.text),
      agent: members.required('agent', Members.text),
      mode: members.required('mode', Members.text),
      callerKey: members.required('callerKey', Members.text),
      container: members.optional('container', Members.text),
      startedAt: members.required('startedAt', Members.text),
      state: members.required('state', Members.text),
      step: members.optional('step', StartStep.fromJson),
      done: members.optional('done', Members.whole),
      of: members.optional('of', Members.whole),
      progress: members.required('progress', Members.fraction),
      secondsLeft: members.optional('secondsLeft', Members.whole),
      reason: members.optional('reason', Members.text),
      detail: members.optional('detail', Members.listOf(Members.text)),
      refusal: members.optional('refusal', StartRefusal.fromJson),
    );
  }

  /// Names this start to StopStart. Opaque, and never given to another start.
  final String id;

  /// Project the task belongs to, or "" when it has none.
  final String project;

  /// Task name within the project.
  final String task;

  /// What a client shows for the task, as Task.display.
  final String display;

  /// The agent it starts, by the name Agents reports; "" when it has none or none is settled yet.
  final String agent;

  /// SHELL, AGENT or UNATTENDED, as Task.mode.
  final String mode;

  /// The key Start's callerKey gave, as given; "" when the start was given none.
  final String callerKey;

  /// The task's container, by the name every other call takes. Absent while it does not exist, also once it is removed.
  final String? container;

  /// When the start began, ISO-8601 in UTC.
  final String startedAt;

  /// One of [RunningStartState], or a word this code does not know.
  final String state;

  /// The step it is at; for FAILED the one that failed, with its cause. Absent where the first had not begun.
  final StartStep? step;

  /// How many of the repositories are fetched, and of how many. Both only while repositories are fetched.
  final int? done;

  final int? of;

  /// How much of the start is done, from 0 to 1. It never goes back, and it moves only when something is really done,
  /// never by a clock.
  final double progress;

  /// How many seconds are probably left, by the earlier starts on this machine. Absent where none was measured, and for
  /// FAILED.
  final int? secondsLeft;

  /// Always with FAILED, else absent: why, the word StartAnswer.reason has; "start_failed" where the start had none.
  final String? reason;

  /// Always with FAILED, else absent: the lines that say why, for a person.
  final List<String>? detail;

  /// With FAILED, where the start was refused with a named error; absent where it was not, as from the command line.
  final StartRefusal? refusal;

  Map<String, Object?> toJson() => {
    'id': id,
    'project': project,
    'task': task,
    'display': display,
    'agent': agent,
    'mode': mode,
    'callerKey': callerKey,
    'container': ?container,
    'startedAt': startedAt,
    'state': state,
    'step': ?step?.toJson(),
    'done': ?done,
    'of': ?of,
    'progress': progress,
    'secondsLeft': ?secondsLeft,
    'reason': ?reason,
    'detail': ?detail,
    'refusal': ?refusal?.toJson(),
  };

  @override
  String toString() =>
      'RunningStart(id, project, task, display, agent, mode, callerKey, container, startedAt, state, step, done, of, progress, secondsLeft, reason, detail, refusal)';
}

/// The known words; a later version may add one.
abstract final class RunningStartState {
  static const starting = 'STARTING';
  static const failed = 'FAILED';

  static const values = [starting, failed];
}

/// What a person is told once before the first task that lacks these protections under this runtime.
final class RuntimeNotice {
  const RuntimeNotice({required this.runtime, required this.lacks, required this.id});

  factory RuntimeNotice.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RuntimeNotice(
      runtime: members.required('runtime', Members.text),
      lacks: members.required('lacks', Members.listOf(Members.text)),
      id: members.required('id', Members.text),
    );
  }

  /// As Task.runtime, for the task this start would make.
  ///
  /// One of [TaskRuntime], or a word this code does not know.
  final String runtime;

  /// As Task.lacks, for the task this start would make.
  ///
  /// One of [Protection], or a word this code does not know.
  final List<String> lacks;

  /// What StartRequest.runtimeNoticeShown takes. Given by the daemon, never made by a client.
  final String id;

  Map<String, Object?> toJson() => {'runtime': runtime, 'lacks': lacks, 'id': id};

  @override
  String toString() => 'RuntimeNotice(runtime, lacks, id)';
}

/// The answer of Screen.
final class ScreenAnswer {
  const ScreenAnswer({required this.lines, required this.live, this.end, required this.of});

  factory ScreenAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ScreenAnswer(
      lines: members.required('lines', Members.listOf(Members.text)),
      live: members.required('live', Members.flag),
      end: members.optional('end', Members.whole),
      of: members.required('of', Members.text),
    );
  }

  /// The last lines of history and screen, a wrapped line joined into one, the blank screen below them left out.
  final List<String> lines;

  /// Whether the task has a terminal session: false for unattended work or a session that ended, and then lines is
  /// empty.
  final bool live;

  /// Byte position of the end of porelod's recording of the session's output: the first before for ScreenBefore. Absent
  /// when porelod keeps no recording of this session.
  final int? end;

  /// What end is a position in: an opaque name of this recording, from the session's start. A new session's recording
  /// has another; a client passes it on to ScreenBefore. "" without a recording.
  final String of;

  Map<String, Object?> toJson() => {'lines': lines, 'live': live, 'end': ?end, 'of': of};

  @override
  String toString() => 'ScreenAnswer(lines, live, end, of)';
}

/// The request of Screen.
final class ScreenRequest {
  const ScreenRequest({required this.task, this.last, this.escapes});

  factory ScreenRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ScreenRequest(
      task: members.required('task', Members.text),
      last: members.optional('last', Members.whole),
      escapes: members.optional('escapes', Members.flag),
    );
  }

  /// Container name.
  final String task;

  /// How many of its last lines, at most the 10 000 a session keeps. 20 when absent.
  final int? last;

  /// Keep the colour and attribute escapes, for a client that draws them. Plain text when absent.
  final bool? escapes;

  Map<String, Object?> toJson() => {'task': task, 'last': ?last, 'escapes': ?escapes};

  @override
  String toString() => 'ScreenRequest(task, last, escapes)';
}

/// The known words; a later version may add one.
abstract final class ScreenState {
  static const waiting = 'WAITING';
  static const notWaiting = 'NOT_WAITING';
  static const undeclared = 'UNDECLARED';
  static const unseen = 'UNSEEN';

  static const values = [waiting, notWaiting, undeclared, unseen];
}

/// One setting a repository's porelo.yml asks for that this machine has not allowed.
final class SettingToAllow {
  const SettingToAllow({required this.key, required this.value, required this.was, required this.removed});

  factory SettingToAllow.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SettingToAllow(
      key: members.required('key', Members.text),
      value: members.required('value', Members.text),
      was: members.required('was', Members.text),
      removed: members.required('removed', Members.flag),
    );
  }

  /// Where it is, as a dotted path; a list entry as path[entry]: "egress.domains[repo.example.org]".
  final String key;

  /// What it would be, as text to show. "" with removed.
  final String value;

  /// What it was when last allowed, or what the project sets; "" when it is new.
  final String was;

  /// Whether porelo.yml takes it away (null, "!entry" or "!*").
  final bool removed;

  Map<String, Object?> toJson() => {'key': key, 'value': value, 'was': was, 'removed': removed};

  @override
  String toString() => 'SettingToAllow(key, value, was, removed)';
}

/// An installed agent binary that never runs: either an earlier location holds one of the same file name, or another
/// binary claimed the same declared name first.
final class ShadowedAgent {
  const ShadowedAgent({required this.path, required this.usedInstead});

  factory ShadowedAgent.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ShadowedAgent(
      path: members.required('path', Members.text),
      usedInstead: members.required('usedInstead', Members.text),
    );
  }

  /// The binary that is installed and not in use.
  final String path;

  /// The one that runs instead. Locations are searched most specific first - the operator's own directory, then the
  /// packaged one - so this is a rule and not an accident of scan order.
  final String usedInstead;

  Map<String, Object?> toJson() => {'path': path, 'usedInstead': usedInstead};

  @override
  String toString() => 'ShadowedAgent(path, usedInstead)';
}

/// The answer of Show.
final class ShowAnswer {
  const ShowAnswer({required this.number});

  factory ShowAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ShowAnswer(number: members.required('number', Members.whole));
  }

  final int number;

  Map<String, Object?> toJson() => {'number': number};

  @override
  String toString() => 'ShowAnswer(number)';
}

/// The request of Show.
final class ShowRequest {
  const ShowRequest({required this.task, required this.path});

  factory ShowRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ShowRequest(task: members.required('task', Members.text), path: members.required('path', Members.text));
  }

  final String task;

  final String path;

  Map<String, Object?> toJson() => {'task': task, 'path': path};

  @override
  String toString() => 'ShowRequest(task, path)';
}

/// What CanStart found of one source.
final class SourceCheck {
  const SourceCheck({
    required this.directory,
    this.address,
    this.branch,
    required this.outcome,
    this.pushChecked,
    required this.detail,
    this.missing,
    this.host,
    this.hostKeys,
  });

  factory SourceCheck.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SourceCheck(
      directory: members.required('directory', Members.text),
      address: members.optional('address', Members.text),
      branch: members.optional('branch', Members.text),
      outcome: members.required('outcome', Members.text),
      pushChecked: members.optional('pushChecked', Members.flag),
      detail: members.required('detail', Members.text),
      missing: members.optional('missing', MissingCredential.fromJson),
      host: members.optional('host', Members.text),
      hostKeys: members.optional('hostKeys', Members.listOf(HostKey.fromJson)),
    );
  }

  /// As it would be in the checkout; with DIRECTORY_TAKEN more than one check names the same.
  final String directory;

  final String? address;

  final String? branch;

  /// One of [SourceOutcome], or a word this code does not know.
  final String outcome;

  /// With READY: whether the source was asked if it takes the task's branch. false where it could not be (a plain git
  /// remote, a local path): the start goes on, a client warns, and a refusal shows at the release. Absent otherwise.
  final bool? pushChecked;

  /// For a person, always set, never a secret.
  final String detail;

  /// With CREDENTIAL_MISSING.
  final MissingCredential? missing;

  /// With UNKNOWN_HOST_KEY: the host as TrustHostKey wants it, and what it offers now.
  final String? host;

  final List<HostKey>? hostKeys;

  Map<String, Object?> toJson() => {
    'directory': directory,
    'address': ?address,
    'branch': ?branch,
    'outcome': outcome,
    'pushChecked': ?pushChecked,
    'detail': detail,
    'missing': ?missing?.toJson(),
    'host': ?host,
    if (hostKeys case final v1?) 'hostKeys': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() => 'SourceCheck(directory, address, branch, outcome, pushChecked, detail, missing, host, hostKeys)';
}

/// The known words; a later version may add one.
abstract final class SourceOutcome {
  static const ready = 'READY';
  static const submodule = 'SUBMODULE';
  static const notSquashed = 'NOT_SQUASHED';
  static const addressUnknown = 'ADDRESS_UNKNOWN';
  static const addressUnconfirmed = 'ADDRESS_UNCONFIRMED';
  static const pushRefused = 'PUSH_REFUSED';
  static const branchTaken = 'BRANCH_TAKEN';
  static const unknownBranch = 'UNKNOWN_BRANCH';
  static const directoryTaken = 'DIRECTORY_TAKEN';
  static const notAllowed = 'NOT_ALLOWED';
  static const notOnBase = 'NOT_ON_BASE';
  static const unknownHostKey = 'UNKNOWN_HOST_KEY';
  static const unreadable = 'UNREADABLE';
  static const credentialMissing = 'CREDENTIAL_MISSING';

  static const values = [
    ready,
    submodule,
    notSquashed,
    addressUnknown,
    addressUnconfirmed,
    pushRefused,
    branchTaken,
    unknownBranch,
    directoryTaken,
    notAllowed,
    notOnBase,
    unknownHostKey,
    unreadable,
    credentialMissing,
  ];
}

/// The known words; a later version may add one.
abstract final class StartAction {
  static const create = 'CREATE';
  static const resume = 'RESUME';
  static const running = 'RUNNING';
  static const needsVault = 'NEEDS_VAULT';
  static const supersededName = 'SUPERSEDED_NAME';
  static const predatesRestart = 'PREDATES_RESTART';
  static const notReady = 'NOT_READY';
  static const rerun = 'RERUN';

  static const values = [create, resume, running, needsVault, supersededName, predatesRestart, notReady, rerun];
}

/// The answer of Start.
final class StartAnswer {
  const StartAnswer({
    this.line,
    this.step,
    this.certify,
    this.steps,
    this.container,
    this.baseBranch,
    this.baseSource,
    this.baseCommit,
    this.baseBehind,
    this.baseBehindWhy,
    this.exitCode,
    this.reason,
    this.givenRefused,
    this.nameNote,
    this.output,
    this.action,
    this.helpersStarted,
    this.helpersRecorded,
    this.problems,
    this.imageDrift,
    this.runLine,
    this.result,
    this.resultKind,
    this.resultCut,
    this.checkoutMade,
    this.sources,
  });

  factory StartAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StartAnswer(
      line: members.optional('line', Members.text),
      step: members.optional('step', StartStep.fromJson),
      certify: members.optional('certify', CertificateAsk.fromJson),
      steps: members.optional('steps', Members.listOf(StartStep.fromJson)),
      container: members.optional('container', Members.text),
      baseBranch: members.optional('baseBranch', Members.text),
      baseSource: members.optional('baseSource', Members.text),
      baseCommit: members.optional('baseCommit', Members.text),
      baseBehind: members.optional('baseBehind', Members.whole),
      baseBehindWhy: members.optional('baseBehindWhy', Members.text),
      exitCode: members.optional('exitCode', Members.whole),
      reason: members.optional('reason', Members.text),
      givenRefused: members.optional('givenRefused', Members.text),
      nameNote: members.optional('nameNote', Members.text),
      output: members.optional('output', Members.listOf(Members.text)),
      action: members.optional('action', Members.text),
      helpersStarted: members.optional('helpersStarted', Members.whole),
      helpersRecorded: members.optional('helpersRecorded', Members.whole),
      problems: members.optional('problems', Members.listOf(Members.text)),
      imageDrift: members.optional('imageDrift', Members.text),
      runLine: members.optional('runLine', Members.text),
      result: members.optional('result', Members.text),
      resultKind: members.optional('resultKind', Members.text),
      resultCut: members.optional('resultCut', Members.flag),
      checkoutMade: members.optional('checkoutMade', MadeCheckout.fromJson),
      sources: members.optional('sources', Members.listOf(Subtree.fromJson)),
    );
  }

  /// One line of output. Set on every continuing reply unless steps: true was requested.
  final String? line;

  /// One step, on a streamed reply only with steps: true. A reply carries line or step, never both.
  final StartStep? step;

  /// What a certify: true start asks the person's computer to sign. Answer it by Certify. A reply carrying it carries
  /// nothing else.
  final CertificateAsk? certify;

  /// Every step, on the final reply when not streamed. Absent when streamed.
  final List<StartStep>? steps;

  /// Container name of the started task. Set on the final reply, and only then.
  final String? container;

  /// Starting branch and source, once settled; independent of the task forge branch.
  final String? baseBranch;

  /// CHECKOUT, FROM, PROJECT or DEFAULT; LANDED for a start with fromLanded, whose baseBranch is the branch the work
  /// landed on; PULL_REQUEST for one with goesOnIn, whose baseBranch is the pull request's branch.
  final String? baseSource;

  /// The full commit the task really started from, on the final reply of a start that made a task with a gate, with
  /// fromLanded or without. Absent where there is none, as in a repository that holds no commit yet.
  final String? baseCommit;

  /// With baseCommit on a start with fromLanded: how many commits the upstream's main branch holds that the landed work
  /// lacks, asked of the upstream at this start. 0 says it lacks none. Nothing is refused or merged for it.
  final int? baseBehind;

  /// Why baseBehind is not known, in words: the upstream could not be asked, or the project is offline. Set in its
  /// place.
  final String? baseBehindWhy;

  /// What the launch returned. 0 is success. Set on the final reply.
  final int? exitCode;

  /// Why the start ended without a task, or without bringing back the task it named, as one word; set on the final
  /// reply of such a start and absent otherwise. It names the cause; action names what an interface may offer for it,
  /// and the typed errors stay as they are. Each word comes with one exit code, but "organization_refused", which comes
  /// with the organization's own: "wrong_use" (64): the options, names or values given cannot go together or are not
  /// allowed. "not_set_up" (69): this machine is not set up for tasks yet. "project_refused" (2): the project file
  /// cannot be read, or the project refuses the start. "central_behind" (69): a new task on a host needs central's
  /// newest main, and this copy is behind. "settings_refused" (64): the repository's own settings or its image cannot
  /// be used. "agent_refused" (2): the agent or provider asked for cannot run this start. "machine_unsupported" (69):
  /// podman, OpenSSH or the commit hooks are below what a task needs, or the runtime the project asks for cannot run a
  /// task here, as RUNTIME_UNAVAILABLE says; the output names it. "tool_settings_refused" (69): the tool repositories
  /// cannot be matched to a credential or set up. "name_taken" (64): another task already holds the container's name.
  /// "caller_key_used" (65): a task of the project has or had the caller's key, and none is made. "no_certified_key"
  /// (69): the project's stock holds no certified key of the start's purpose, and none is made. "not_released" (69):
  /// the stock's keys of the start's purpose are released for other repositories, and none is made.
  /// "leftover_not_deleted" (70): what an earlier start left under the name could not be deleted. "vault_locked" (69):
  /// the vault is shut and the start needs it open. "vault_needed" (77): the vault is shut and the task's messages or
  /// shell are not allowed without it. "sign_in_needed" (69): the agent's provider needs a sign-in first.
  /// "task_running" (65): the task is running, or its agent's run still goes. "task_kept_as_made" (64): the task was
  /// made another way than this start asks, and stays so. "task_of_another_project" (64): the task belongs to another
  /// project than the one named. "parts_broken" (64): what the task may do, as it recorded it, breaks a rule of
  /// Porelo's own. "rights_changed" (69): this start's parts or place are not the ones the task recorded.
  /// "last_run_not_kept" (70): what the task's last run left could not be kept. "last_run_just_ended" (75): the task's
  /// last run ended just now and how cannot be read yet. "run_place_not_reached" (69): the task's workspace could not
  /// be moved to where its run begins. "starts_held" (75): the account's unattended starts are held after a restart of
  /// the host; nothing was made. "memory_short" (75): too little of the memory the host gives each person is free for
  /// one more task, or for one brought back; nothing was made, and a later try can succeed. "task_predates_restart"
  /// (69): the machine restarted since the task ran, and it cannot come back. "helpers_not_up" (70): the task's helpers
  /// did not all come up. "online_refused" (64): the task cannot be online, as ONLINE_REFUSED says; nothing was made.
  /// "credential_refused" (69): a credential the task needs is missing, cannot be lent, or goes nowhere.
  /// "host_never_met" (69): this machine has never met the host the repository is at. "upstream_unreadable" (69): the
  /// repository's upstream cannot be read, and no mirror stands in. "agent_missing" (69): no agent is installed to
  /// attach to or to run the prompt. "agent_unavailable" (69): the task's agent cannot be chosen, asked or built.
  /// "sources_refused" (65): a repository of the task's checkout cannot take part; SourcesRefused says which and why.
  /// "checkout_refused" (64): the new checkout cannot be made at that place. "branch_taken" (64): another task of this
  /// machine works on the task's branch, or an online task may not take it, as BranchTaken says. "earlier_work" (65):
  /// earlier work under the task's name waits at its gate. "landed_moved" (65): the landed work fromLanded names is
  /// another commit than the one it pins; nothing was made. "pull_request_ended" (65): the pull request goesOnIn names
  /// is merged or closed; nothing was made. "pull_request_moved" (65): the branch of the pull request goesOnIn names is
  /// not at the head its forge answered; nothing was made. "secrets_found" (65): what the task would be given holds a
  /// secret. "gate_not_open" (69): the task needs its gate, and the gate did not open. "conversations_unreachable"
  /// (69): the task cannot take part in the conversation its start names. "nothing_to_read" (69): no repository the
  /// task was to read could be read. "host_refused" (65): the Porelo host refused the task. "host_unreachable" (69):
  /// the Porelo host's helper could not be run. "certification_refused" (65): the task would run without a certificate,
  /// and that is not allowed; for an online task also that the person's ssh agent holds no Ed25519 key, as
  /// SIGNING_KEY_MISSING says. "certificates_refused" (70): the certificates the task is handed cannot be read or
  /// placed. "broker_down" (70): the credential broker the task asked for did not come up. "mcp_missing" (69): the
  /// task's MCP endpoint needs something this machine does not have or reach. "mcp_failed" (70): the task's MCP
  /// endpoint did not come up. "profile_not_kept" (70): the session end chosen for the task cannot be recorded.
  /// "command_failed" (70): a command the start ran failed. "setup_failed" (70): a file or helper the task needs could
  /// not be set up. "start_failed" (70): the start failed for a reason no other word names. "no_prompt" (2): the task
  /// was started without a prompt, so its agent has nothing to run. "binary_refused" (70): the agent's binary in the
  /// task cannot be trusted or checked. "run_not_begun" (70): the run could not begin. "effort_gone" (64): the task was
  /// started with an effort its agent no longer takes. "container_gone" (69): the task's container is gone, so there is
  /// nothing to bring back. "network_block_open" (69): a probe from inside the task, as its agent's user, reached what
  /// the network block must keep out; no agent's session came up, and the output names what was reached.
  /// "network_block_unreadable" (69): a probe from inside the task could not show the network block holding; no agent's
  /// session came up, and the output says why. "egress_rules_differ" (70): the egress rules loaded in the task are not
  /// the ones Porelo prepared, or could not be compared with them; the task was stopped and kept, no agent's session
  /// came up, and the output names each difference. 'porelo doctor' checks the machine, and the task's hooks.log holds
  /// the same lines. "record_unreadable" (69): the task's record or the runtime's listing of it could not be read.
  /// "given_withheld" (65): the message filter withheld a given file; givenRefused names it. "given_unscreened" (69): a
  /// given file could not be screened: the filter could not judge it or could not be reached; givenRefused names it.
  /// "filter_being_taken_out" (75): the message filter is being taken out of this installation; nothing was made.
  /// "forge_being_taken_out" (75): this host's forge is being taken out; nothing was made. "gvisor_being_taken_out"
  /// (75): gVisor, which the project asks for, is being taken out of this machine; nothing was made.
  /// "conversation_being_taken_out" (75): a part of the installation the task's conversation needs is being taken out,
  /// so the task was not enrolled in it. "organization_refused" (64, 65, 66, 69, 70 or 78): the organization's project
  /// refused the start; the output names the organization's word. The command line's start also ends with these four,
  /// which this method never answers: "task_not_chosen" (75): the checkout already has tasks of the project and nobody
  /// said which to go into. "host_answer_unreadable" (69): a start on a host did not answer one started or refusal
  /// object alone. "host_not_certified" (65): the host asked for a certificate this machine does not give.
  /// "host_key_mismatch" (77): the host showed another ssh host key than the organization's card of it pins.
  /// "start_stopped" (70): StopStart ended the start. A client shows a word it does not know by itself; this list may
  /// grow.
  final String? reason;

  /// The name of the given file a screened start was refused for, on the final reply of a start whose reason is
  /// given_withheld or given_unscreened; absent otherwise. Never anything the file holds.
  final String? givenRefused;

  /// Set on the final reply when a start without task took the repository's name followed by a number because the name
  /// itself was held: "name my-first is held by the task my-first; this task is my-first-2". The holder is "the task
  /// <name>", "a container of that name" or "a start reserving it". Absent when the first name was free or the start
  /// named its task.
  final String? nameNote;

  /// Everything that was printed, for a caller that did not ask to stream. Empty when it did.
  final List<String>? output;

  /// What it did, or the refusal it answered with. Set on the final reply: CREATE, RESUME or RERUN for what it did;
  /// RUNNING, NEEDS_VAULT or PREDATES_RESTART for a refusal.
  ///
  /// A refusal is an ordinary reply, not an error, and carries container and exitCode like any other - the exit code is
  /// the refusal's. NEEDS_VAULT in particular arrives this way, so an interface can offer to unlock the vault rather
  /// than report a failure.
  ///
  /// One of [StartAction], or a word this code does not know.
  final String? action;

  /// How many recorded helpers were started, and how many the task is recorded as having had. Fewer started than
  /// recorded is a partial start and an interface should say so. Absent when the task was created rather than resumed -
  /// 0 of 0 would claim an answer to a question nobody asked.
  final int? helpersStarted;

  final int? helpersRecorded;

  /// What went wrong per helper, for the ones that did not come back.
  final List<String>? problems;

  /// Set when the image the container was built from has changed since it was created.
  final String? imageDrift;

  /// One line the run itself wrote, as its agent shows it, on a streamed reply while this start's own run goes on: a
  /// start given a prompt, or one that runs an UNATTENDED task's agent again from its inbox without one (action RESUME
  /// or RERUN). Apart from line, which is Porelo's own. A caller that reads too slowly loses lines rather than holding
  /// the run; a last runLine then says how many, and Logs has them all.
  final String? runLine;

  /// What this start's own run answered, on the final reply of a start that ran its agent, streamed or not - given a
  /// prompt, or an UNATTENDED task's run from its inbox without one: the record its agent declares as its last message,
  /// or else the run's last lines. At most 16 KiB of UTF-8, cut at a code point. Absent when this call ran nothing: a
  /// refusal, a task found running, or a task that is not UNATTENDED brought back without a prompt.
  final String? result;

  /// ANSWER for the agent's own answer, LAST_LINES for the run's last lines in its stead.
  final String? resultKind;

  /// Whether result was cut to fit.
  final bool? resultCut;

  /// The checkout this start made, on the final reply.
  final MadeCheckout? checkoutMade;

  /// The sources the task works on, on the final reply; absent for a task on one repository without subtrees.
  final List<Subtree>? sources;

  Map<String, Object?> toJson() => {
    'line': ?line,
    'step': ?step?.toJson(),
    'certify': ?certify?.toJson(),
    if (steps case final v1?) 'steps': [for (final e2 in v1) e2.toJson()],
    'container': ?container,
    'baseBranch': ?baseBranch,
    'baseSource': ?baseSource,
    'baseCommit': ?baseCommit,
    'baseBehind': ?baseBehind,
    'baseBehindWhy': ?baseBehindWhy,
    'exitCode': ?exitCode,
    'reason': ?reason,
    'givenRefused': ?givenRefused,
    'nameNote': ?nameNote,
    'output': ?output,
    'action': ?action,
    'helpersStarted': ?helpersStarted,
    'helpersRecorded': ?helpersRecorded,
    'problems': ?problems,
    'imageDrift': ?imageDrift,
    'runLine': ?runLine,
    'result': ?result,
    'resultKind': ?resultKind,
    'resultCut': ?resultCut,
    'checkoutMade': ?checkoutMade?.toJson(),
    if (sources case final v1?) 'sources': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() =>
      'StartAnswer(line, step, certify, steps, container, baseBranch, baseSource, baseCommit, baseBehind, baseBehindWhy, exitCode, reason, givenRefused, nameNote, output, action, helpersStarted, helpersRecorded, problems, imageDrift, runLine, result, resultKind, resultCut, checkoutMade, sources)';
}

/// The known words; a later version may add one.
abstract final class StartOutcome {
  static const ready = 'READY';
  static const noProjectFile = 'NO_PROJECT_FILE';
  static const badTaskName = 'BAD_TASK_NAME';
  static const parameterRefused = 'PARAMETER_REFUSED';
  static const branchRefused = 'BRANCH_REFUSED';
  static const noRepositoryChosen = 'NO_REPOSITORY_CHOSEN';
  static const unknownRepository = 'UNKNOWN_REPOSITORY';
  static const unknownHostKey = 'UNKNOWN_HOST_KEY';
  static const upstreamKeyRefused = 'UPSTREAM_KEY_REFUSED';
  static const upstreamNotFound = 'UPSTREAM_NOT_FOUND';
  static const upstreamUnreachable = 'UPSTREAM_UNREACHABLE';
  static const upstreamUnreadable = 'UPSTREAM_UNREADABLE';
  static const noAgent = 'NO_AGENT';
  static const unknownAgent = 'UNKNOWN_AGENT';
  static const severalAgents = 'SEVERAL_AGENTS';
  static const noProviderChosen = 'NO_PROVIDER_CHOSEN';
  static const unknownProvider = 'UNKNOWN_PROVIDER';
  static const wrongDialect = 'WRONG_DIALECT';
  static const unknownToAgent = 'UNKNOWN_TO_AGENT';
  static const vaultLocked = 'VAULT_LOCKED';
  static const credentialMissing = 'CREDENTIAL_MISSING';
  static const credentialUnusable = 'CREDENTIAL_UNUSABLE';
  static const unknownDestination = 'UNKNOWN_DESTINATION';
  static const authorizationNeeded = 'AUTHORIZATION_NEEDED';
  static const hostServicesNeedAGate = 'HOST_SERVICES_NEED_A_GATE';
  static const allRepositoriesRefused = 'ALL_REPOSITORIES_REFUSED';
  static const readOnlyRefused = 'READ_ONLY_REFUSED';
  static const landedRefused = 'LANDED_REFUSED';
  static const pullRequestRefused = 'PULL_REQUEST_REFUSED';
  static const givenRefused = 'GIVEN_REFUSED';
  static const effortRefused = 'EFFORT_REFUSED';
  static const subagentsRefused = 'SUBAGENTS_REFUSED';
  static const modelRefused = 'MODEL_REFUSED';
  static const settingsNotAllowed = 'SETTINGS_NOT_ALLOWED';
  static const settingsUnsigned = 'SETTINGS_UNSIGNED';
  static const hostUnread = 'HOST_UNREAD';
  static const sourcesRefused = 'SOURCES_REFUSED';
  static const checkoutRefused = 'CHECKOUT_REFUSED';
  static const memoryShort = 'MEMORY_SHORT';
  static const runtimeUnavailable = 'RUNTIME_UNAVAILABLE';
  static const onlineRefused = 'ONLINE_REFUSED';
  static const forgeCredentialMissing = 'FORGE_CREDENTIAL_MISSING';
  static const signingKeyMissing = 'SIGNING_KEY_MISSING';

  static const values = [
    ready,
    noProjectFile,
    badTaskName,
    parameterRefused,
    branchRefused,
    noRepositoryChosen,
    unknownRepository,
    unknownHostKey,
    upstreamKeyRefused,
    upstreamNotFound,
    upstreamUnreachable,
    upstreamUnreadable,
    noAgent,
    unknownAgent,
    severalAgents,
    noProviderChosen,
    unknownProvider,
    wrongDialect,
    unknownToAgent,
    vaultLocked,
    credentialMissing,
    credentialUnusable,
    unknownDestination,
    authorizationNeeded,
    hostServicesNeedAGate,
    allRepositoriesRefused,
    readOnlyRefused,
    landedRefused,
    pullRequestRefused,
    givenRefused,
    effortRefused,
    subagentsRefused,
    modelRefused,
    settingsNotAllowed,
    settingsUnsigned,
    hostUnread,
    sourcesRefused,
    checkoutRefused,
    memoryShort,
    runtimeUnavailable,
    onlineRefused,
    forgeCredentialMissing,
    signingKeyMissing,
  ];
}

/// The named error of this contract a start was refused with, as the call that started it was answered.
final class StartRefusal {
  const StartRefusal({required this.name, required this.parameters});

  factory StartRefusal.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StartRefusal(
      name: members.required('name', Members.text),
      parameters: members.required('parameters', Members.object),
    );
  }

  /// The error's name, such as CallerKeyUsed.
  final String name;

  /// The error's parameters, as the error has them.
  final Map<String, Object?> parameters;

  Map<String, Object?> toJson() => {'name': name, 'parameters': parameters};

  @override
  String toString() => 'StartRefusal(name, parameters)';
}

/// The request of Start.
///
/// A member marked x-porelo-function belongs to that function, one without the mark to TaskControl. A daemon that does
/// not offer the function, as Describe tells, refuses the member as InvalidParameter naming it, before anything is read
/// or made; with several, the first in this order. Left out, null or false it asks for nothing; any other value does,
/// an empty list too. A task's own socket judges by the functions of the person's, not by the calls it is cut to.
final class StartRequest {
  const StartRequest({
    this.task,
    this.short,
    this.display,
    this.project,
    this.agent,
    this.provider,
    this.credentialType,
    this.waitForSignIn,
    this.stopOnExit,
    this.endWithAgent,
    this.tokenHours,
    this.upstream,
    this.repository,
    this.credentials,
    this.parameters,
    this.branch,
    this.online,
    this.from,
    this.fromLanded,
    this.goesOnIn,
    this.noGate,
    this.allRepositories,
    this.readOnly,
    this.result,
    this.given,
    this.screenGiven,
    this.dryRun,
    this.clearance,
    this.rm,
    this.now,
    this.mode,
    this.noAgent,
    this.prompt,
    this.openSession,
    this.model,
    this.effort,
    this.maxTurns,
    this.subagents,
    this.minutes,
    this.callerKey,
    this.certifiedAhead,
    this.certificateMeantToEnd,
    this.conversation,
    this.certify,
    this.steps,
    this.rights,
    this.toolGrants,
    this.readLanded,
    this.projectServices,
    this.place,
    this.sources,
    this.checkout,
    this.hostDirectory,
    this.hostDirectoryAccepted,
    this.runtimeNoticeShown,
  });

  factory StartRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StartRequest(
      task: members.optional('task', Members.text),
      short: members.optional('short', Members.text),
      display: members.optional('display', Members.text),
      project: members.optional('project', Members.text),
      agent: members.optional('agent', Members.text),
      provider: members.optional('provider', Members.text),
      credentialType: members.optional('credentialType', Members.text),
      waitForSignIn: members.optional('waitForSignIn', Members.flag),
      stopOnExit: members.optional('stopOnExit', Members.flag),
      endWithAgent: members.optional('endWithAgent', Members.flag),
      tokenHours: members.optional('tokenHours', Members.whole),
      upstream: members.optional('upstream', Members.text),
      repository: members.optional('repository', Members.text),
      credentials: members.optional('credentials', Members.mapOf(Members.text)),
      parameters: members.optional('parameters', Members.mapOf(ParameterValue.fromJson)),
      branch: members.optional('branch', Members.text),
      online: members.optional('online', Members.flag),
      from: members.optional('from', Members.text),
      fromLanded: members.optional('fromLanded', LandedBase.fromJson),
      goesOnIn: members.optional('goesOnIn', Members.text),
      noGate: members.optional('noGate', Members.flag),
      allRepositories: members.optional('allRepositories', Members.flag),
      readOnly: members.optional('readOnly', Members.flag),
      result: members.optional('result', Members.text),
      given: members.optional('given', Members.mapOf(Members.text)),
      screenGiven: members.optional('screenGiven', Members.flag),
      dryRun: members.optional('dryRun', Members.flag),
      clearance: members.optional('clearance', Members.text),
      rm: members.optional('rm', Members.flag),
      now: members.optional('now', Members.flag),
      mode: members.optional('mode', Members.text),
      noAgent: members.optional('noAgent', Members.flag),
      prompt: members.optional('prompt', Members.text),
      openSession: members.optional('openSession', Members.flag),
      model: members.optional('model', Members.text),
      effort: members.optional('effort', Members.text),
      maxTurns: members.optional('maxTurns', Members.whole),
      subagents: members.optional('subagents', Members.whole),
      minutes: members.optional('minutes', Members.whole),
      callerKey: members.optional('callerKey', Members.text),
      certifiedAhead: members.optional('certifiedAhead', Members.text),
      certificateMeantToEnd: members.optional('certificateMeantToEnd', Members.flag),
      conversation: members.optional('conversation', Members.text),
      certify: members.optional('certify', Members.flag),
      steps: members.optional('steps', Members.flag),
      rights: members.optional('rights', Members.listOf(Members.text)),
      toolGrants: members.optional('toolGrants', Members.listOf(ToolGrant.fromJson)),
      readLanded: members.optional('readLanded', Members.listOf(Members.text)),
      projectServices: members.optional('projectServices', Members.flag),
      place: members.optional('place', Place.fromJson),
      sources: members.optional('sources', Members.listOf(ChosenSource.fromJson)),
      checkout: members.optional('checkout', NewCheckout.fromJson),
      hostDirectory: members.optional('hostDirectory', Members.text),
      hostDirectoryAccepted: members.optional('hostDirectoryAccepted', Members.flag),
      runtimeNoticeShown: members.optional('runtimeNoticeShown', Members.text),
    );
  }

  /// The function each member belongs to, by its name on the wire; one not here belongs to the contract's own.
  static const functions = {
    'credentialType': 'Vault',
    'waitForSignIn': 'Agents',
    'tokenHours': 'Gate',
    'upstream': 'Gate',
    'credentials': 'Vault',
    'parameters': 'Projects',
    'branch': 'Gate',
    'online': 'Gate',
    'from': 'Gate',
    'fromLanded': 'Gate',
    'goesOnIn': 'Gate',
    'allRepositories': 'Projects',
    'readOnly': 'Projects',
    'given': 'TaskFiles',
    'screenGiven': 'Messaging',
    'clearance': 'Egress',
    'certifiedAhead': 'TaskCertificates',
    'certificateMeantToEnd': 'TaskCertificates',
    'conversation': 'Messaging',
    'certify': 'TaskCertificates',
    'readLanded': 'Gate',
    'projectServices': 'Projects',
    'place': 'Gate',
    'sources': 'Projects',
    'checkout': 'Projects',
    'hostDirectory': 'HostDirectory',
    'hostDirectoryAccepted': 'HostDirectory',
  };

  /// Task name within the project. Omitted, the repository's name, or the next free one (my-first-2), never an existing
  /// task's.
  final String? task;

  /// Optional container spelling: [a-z][a-z0-9-]*, at most 16 characters, no underscore or porelo- prefix. Recorded at
  /// creation, alongside the project's short spelling; an existing task keeps its name. Container creation currently
  /// retains the legacy name.
  final String? short;

  /// The name a person is shown for the task, given back as display by its row and by its running start. One line of 1
  /// to 100 characters, counted as code points, without control characters and without the separators U+2028 and
  /// U+2029. Any other is refused as InvalidParameter naming display, before anything is made, in a dry run too; it is
  /// never cut. It need not be unique, no call takes it, and no name, key, certificate or right comes from it. A start
  /// that brings back a task keeps the one the task has, or none. Default: none. Not offered through a task's MCP
  /// start.
  final String? display;

  /// Project NAME, as Projects.name gives it. REQUIRED - there is no default directory any more.
  final String? project;

  /// Agent to run, by the name Agents reports. Default: the agent the project file names for the repository
  /// (Repository.agent), else the one found signed in on this machine, else the only one installed, or an error naming
  /// them all when that does not decide.
  final String? agent;

  /// Provider to route through; one named here is never replaced. Default, the same whether the agent is named or not:
  /// the agent's own declared default when the vault holds its credential, else a provider the agent can use whose
  /// credential the vault holds, else the declared default, or an error when it declares none. A project file may name
  /// a repository's agent, never a provider.
  final String? provider;

  /// Overrides the stored credential kind for this run.
  final String? credentialType;

  /// Waits on this agent's running sign-in when its selected model credential is missing. The wait has its own
  /// 30-minute limit, independent of minutes. Afterwards the vault is re-checked for exactly the credential this start
  /// needs. A sign-in for another provider, or one that stored nothing, leaves SignInNeeded; a locked vault answers
  /// VaultLocked. Missing other credentials (forge, builds, other grants) never cause this wait. Omitted or false
  /// refuses immediately. Not offered through a task's MCP start.
  final bool? waitForSignIn;

  /// Stops and keeps the task when its session's shell exits normally. Omitted means false. A detach or interrupt keeps
  /// it running. Refused with exitCode 64 beside rm. A start that cannot record either choice ends with exitCode 70 and
  /// nothing started. Not offered through a task's MCP start.
  final bool? stopOnExit;

  /// Ends the session when its agent ends, with no shell left, and stops and keeps the task. Implies stopOnExit.
  /// Omitted means false. Refused with exitCode 64 unless mode is AGENT; an omitted mode is SHELL, or UNATTENDED with a
  /// prompt. Not offered through a task's MCP start.
  final bool? endWithAgent;

  /// Lifetime of the gate token. Default: 8.
  final int? tokenHours;

  /// Upstream to gate against. Default: the project's own.
  final String? upstream;

  /// Which of the project's repositories this task works on. REQUIRED, and there is no default.
  ///
  /// A project is a unit of work over one or more repositories, and a task works on exactly one of them. The project's
  /// own repository - where project.yml and what the project is run by live - is one of the choices, and is how an
  /// agent gets a task for planning. Project.repositories lists what to offer, its own first.
  ///
  /// Not defaulted even when a project has exactly one. A default would be paid for later and somewhere else: a project
  /// that grew a second repository would silently change what an existing call does. Omitting it is refused, and the
  /// refusal names what there is to choose from.
  final String? repository;

  /// Credentials this task holds beyond the agent's own and the project's: a vault entry's name to the destination or
  /// provider it is for. They add to the project's and cannot point one of its elsewhere. Each reaches the task as
  /// PORELO_TOKEN_<ENTRY> and PORELO_URL_<ENTRY>, a token worthless anywhere else.
  final Map<String, String>? credentials;

  /// Values for what project.yml declares under 'parameters:', by name. Each is checked against its declaration before
  /// anything is made, a declared default fills one left out, and the task records each with the origin the client
  /// gives ("client" when it gives none). Refused when a value is not allowed, names nothing declared, or a required
  /// one is missing: CanStart answers PARAMETER_REFUSED. A task brought back keeps the values it was made with and
  /// refuses new ones. A parameter declared with list: true takes 1 to 16 values; any other exactly one. The task sees
  /// a list parameter as one variable whose values are joined by a newline, in their order, and its guide names one
  /// line per value.
  final Map<String, ParameterValue>? parameters;

  /// The task's branch at the forge, named outright: what an online task's push arrives as, and where a guarded task's
  /// approval goes by default in a project with a branch block. Omitted, project.yml's branch.template makes it
  /// (porelo/<task> without one), but for an online start from a checkout: that takes the branch the checkout is on,
  /// unless it is on none or on the repository's default branch. It must match branch.pattern; CanStart answers
  /// BRANCH_REFUSED for one that does not. Settled at the start and kept: a task brought back keeps it.
  final String? branch;

  /// Makes this one task online: what it pushes, and each comment it signed with its certified key, goes on to the
  /// central forge at once, with no approval; a comment no certified key signed is held all the same. The forge is the
  /// one the checkout's own files configure, else the checkout's origin; CanStart's target names it before anything is
  /// made. Absent or false the task is guarded, in 'default'; a project's file decides for its own tasks. Its class is
  /// recorded: a task brought back keeps it and refuses online beside its name. What cannot be online is refused with
  /// reason "online_refused", as ONLINE_REFUSED says. Not offered through a task's MCP start.
  final bool? online;

  /// Starting branch; a remote caller supplies its local checkout branch explicitly. Otherwise base_branch in
  /// project.yml, then the repository default. A resume keeps its base.
  final String? from;

  /// Starts on work another task of this project landed in the same repository, in place of a branch. Only a landed
  /// record is taken: work still waiting at the gate, a free commit, or a task that landed nothing in this repository
  /// is refused with exitCode 64 before anything is made, and so is fromLanded beside from, upstream, noGate,
  /// allRepositories, readOnly, sources or a place at another task's work. The task named is readable as if it stood in
  /// readLanded, so its later work can be fetched. The gate keeps the base for the task's life, whatever becomes of the
  /// task named, and its review shows its own commits against it. A resume keeps its base and takes no new one. Not
  /// offered through a task's MCP start.
  final LandedBase? fromLanded;

  /// Goes on in an open pull request of this task's repository whose own task is gone, by its address as
  /// Place.pullRequest takes one: the task works on that pull request's branch, starts from its head, and what it
  /// passes on goes to that same branch, so no second pull request is made. Checked before anything is made: one that
  /// is merged or closed is refused with reason "pull_request_ended", one whose branch no longer stands at the head its
  /// forge answered with "pull_request_moved", and one whose branch a task of this machine still holds, a stopped one
  /// included, with "branch_taken". One of another repository, from a fork, whose forge does not say its branch or that
  /// branch's owner, on the repository's default branch, or on a branch branch.pattern does not match is refused with
  /// exitCode 64. So are every pull request of a repository made of subtrees, whose sources have branches of their own,
  /// and goesOnIn in 'default' or beside online, from, fromLanded, branch, upstream, noGate, allRepositories, readOnly,
  /// sources, checkout or a place at another task's work. An address that is none is InvalidParameter; a forge that is
  /// not known or cannot be read is UnknownForge, NoSuchPullRequest or PlaceUnreadable, as for a place. A task brought
  /// back keeps its branch and takes no new one. Not offered through a task's MCP start.
  final String? goesOnIn;

  /// Runs with no workspace and no git gate: the agent gets an empty directory and can commit nowhere. On a daemon that
  /// does not offer Gate, a start without it is refused as InvalidParameter naming noGate, unless it is readOnly or
  /// allRepositories, which have no gate.
  final bool? noGate;

  /// Gives the task every repository of the project to read, the project's own among them, instead of one to work on:
  /// each at its main as this machine takes it, under /workspace/<repository>/, read only and without .git, and never
  /// what tasks pushed for review. No gate and no push target; its end asks nothing about work: without rm it is
  /// stopped and kept, with its Result, until it is removed; with rm it is removed. Its agent, image and egress are the
  /// project's own repository's, which is the task's 'repository'. A repository that cannot be read is named among the
  /// output lines and left out; none readable refuses the start (exitCode 69). Refused with exitCode 64 beside
  /// repository, branch, from, noGate or upstream. Unnamed, the task is named "all", or the next free one. Not offered
  /// through a task's MCP start. An existing task is brought back only as the kind it was made: allRepositories for a
  /// task on one repository, or repository or noGate for one that reads them all, is refused with exitCode 64. A prompt
  /// run ends it the same way, whatever its exit.
  final bool? allRepositories;

  /// Gives the task its one repository to read instead of to work on: that repository alone, at its main as this
  /// machine takes it, under /workspace/<repository>/, read only and without .git, and never what tasks pushed for
  /// review. Its agent, image and egress are that repository's, as for a task that works on it; 'repository' names it
  /// and is required as it is without readOnly. No gate and no push target; its end asks nothing about work: without rm
  /// it is stopped and kept, with its Result, until it is removed; with rm it is removed. The repository not readable
  /// here refuses the start (exitCode 69). Refused with exitCode 64 beside allRepositories, branch, from, noGate or
  /// upstream ("--read-only works on one repository read only and with no gate, so it takes no <options>"). An existing
  /// task is brought back only as the kind it was made: readOnly for a task made otherwise, or allRepositories or
  /// noGate for one made readOnly, is refused with exitCode 64. Not offered through a task's MCP start.
  final bool? readOnly;

  /// The name of the one file the task hands back at its end: a file name, no directory, at most 255 bytes of UTF-8, no
  /// control character, never "." or "..". The task finds /run/porelo/result/ writable, and is told the name in its
  /// guide. At its end the host takes the file from there, at most 1 MiB of UTF-8 text, and keeps it on this machine
  /// until the next start of the name; Result answers it, and Task.result and AgentEnded.result say what was taken. A
  /// name that is no file's is refused with exitCode 64 before anything is made. A task brought back keeps the name it
  /// was made with: another is refused with exitCode 64.
  final String? result;

  /// Files the task is given to read, file name to UTF-8 text. Each name as 'result' takes one: a file name, no
  /// directory, at most 255 bytes of UTF-8, no control character, never "." or "..". At most 16 files, each at most 1
  /// MiB of UTF-8, and all of them together, written as JSON, under 8 MiB less 64 KiB, which is left for the rest of
  /// the Start: a caller keeps the prompt, parameters and credentials within it. Otherwise refused with exitCode 64
  /// before anything is made ("--given: <why>"), in dryRun too. The host keeps them where only its account reads them
  /// and mounts them read only at /run/porelo/given/, and the task's guide names them as the current text, newer than
  /// any copy under /workspace/. Porelo itself never reads what they hold; screenGiven says whether the message filter
  /// does. A task brought back keeps the files it was made with, and a start that brings it back with given is refused
  /// with exitCode 64; a new task of the name has only its own. Not offered through a task's MCP start.
  final Map<String, String>? given;

  /// Whether each file of given is screened by the message filter before anything is made. Absent means true. Screened,
  /// a file the filter withholds stops the start with reason "given_withheld" (exitCode 65), and one it cannot judge,
  /// or a filter that cannot be reached, with reason "given_unscreened" (exitCode 69); either reply carries
  /// givenRefused, the file's name, and its line names the file alone, never what it holds. Screened in dryRun too.
  /// false hands every file over unread. Without given it changes nothing and is accepted. Not offered through a task's
  /// MCP start.
  final bool? screenGiven;

  /// Does everything up to starting the container, then stops and reports. Nothing is created.
  final bool? dryRun;

  /// What to do with a blocked connection: prompt, allow, deny or off. Default: "prompt".
  final String? clearance;

  /// Removes the container when the session ends. Default: false.
  ///
  /// REPLACES 'keep', whose default was the other way round: the command a person reaches for first removed what it had
  /// just made, which is how an operator lost a task by typing the obvious thing. Keeping is the safe default; throwing
  /// away is the deliberate one.
  final bool? rm;

  /// Unused: accepted and ignored, so a client that sends it keeps working. Start answers when its start has ended
  /// either way.
  final bool? now;

  /// How somebody is meant to be involved, recorded on the task and answered by List and Watch. Default: UNATTENDED
  /// when a prompt is given, SHELL otherwise - so a caller that gives a prompt need not repeat itself, and one that
  /// gives neither gets the honest answer for a container nobody is attached to.
  ///
  /// One of [Mode], or a word this code does not know.
  final String? mode;

  /// Starts the task with no agent and no right: no agent is selected, no agent files, provider credential, provider
  /// proxy or phantom token are made, and the task has no MCP endpoint, whatever the project file says. At another
  /// task's waiting push it gets the project's services (egress, repository broker, host services) and no credential.
  /// Recorded on the task (Task.noAgent); no agent can ever be started in it, which is refused as NoAgent. With it,
  /// agent, provider, credentialType, prompt, model, effort, subagents, maxTurns, result, tokenHours, credentials,
  /// waiting for a sign-in, ending the session with its agent, a non-empty rights and a mode other than SHELL are
  /// refused with exitCode 64 before anything is made; rights is then none. Omitted means false. Not offered through a
  /// task's MCP start.
  final bool? noAgent;

  /// What an unattended task is asked to do. Recorded on the task and kept after it finishes.
  ///
  /// Giving one makes this call RUN the agent, not merely start the container: the call lasts as long as the run does,
  /// and on a stream the agent's own output arrives as it is produced. The exit code in the reply is then the agent's.
  /// Without a prompt the container comes up and the call returns, as it always did. With mode AGENT the prompt runs
  /// nothing: the call returns once the task stands, and the agent's attended session, when it first starts, takes the
  /// prompt as its first turn and then waits for the person. An agent that cannot take one is refused with 64.
  final String? prompt;

  /// Starts a new attended task's agent session at once, with nobody attached, in the task's own screen, as a first
  /// attach would: the prompt is its first turn, no time limit applies, and the session stays up for a person to attach
  /// to and for Tell to wake. The call answers once the session stands; a session that cannot be started (its agent's
  /// binary refused, its effort no longer taken, the screen not started) ends it with that reason, the task kept
  /// running and the prompt kept for the next attach. Taken only with mode AGENT: true with any other mode, an omitted
  /// one included, is refused with exitCode 64 before anything is made. A task that exists is brought back without it.
  /// Omitted means false.
  final bool? openSession;

  /// Model to ask the agent for, one word. Omitted, the repository's porelo.yml's for the task's provider, else
  /// project.yml's (providers.<provider>.model), else the agent's own default. A model for an agent that declares no
  /// model flag, a model that is not one word, and through a task's MCP endpoint one its mcp.agents does not allow,
  /// whichever file named it, are refused with exitCode 2 before anything is made. A task brought back keeps the model
  /// it was made with. A client leaves this out to take the default when the person did not choose a model. Sending
  /// even that same model explicitly records modelFrom as "start", rather than its file's source.
  final String? model;

  /// Reasoning effort to start the agent with: one of the values its Agent entry lists in efforts, handed to it as its
  /// definition says. Absent, nothing is passed and the agent runs on its own; "no effort" has no other spelling. A
  /// value the agent does not list, or any for an agent that lists none, is refused with exitCode 64 before anything is
  /// made. A task brought back keeps the effort it was made with: the same is taken, another is refused with exitCode
  /// 64. A client marks a proposed effort only where the chosen agent lists it.
  final String? effort;

  /// Turn limit, when the agent declares one. Only for a run: an attended task's session has none.
  final int? maxTurns;

  /// The most subagents the agent may run at the same time inside the task; 0 for none. Default: the project file's
  /// limits.subagents, else 0. A number the agent's definition says it cannot enforce is refused with exitCode 64
  /// before anything is made, and so is anything but a whole number from 0 to 2147483647 (a fraction, a string, a
  /// boolean); CanStart answers SUBAGENTS_REFUSED for the project file's number. A task brought back keeps its number
  /// and hands it to its agent again: the same number is taken, another is refused with exitCode 64.
  final int? subagents;

  /// How long the agent may run, in minutes. Default: 30. On expiry Porelo stops the task as a stop does, ending its
  /// agent in the container, and keeps what it produced - the exit code is 124, the log holds what it managed to say,
  /// and List's agentEnded says limit: true. The limit holds when porelod restarts during the run: at its start and
  /// once a minute, porelod ends a run whose minutes passed while no process waited on it any more. Only for a run: an
  /// attended task's session lasts as long as the person keeps it. Anything but a whole number from 1 to 2147483647 (0,
  /// a negative number, a fraction, a string, a boolean) is refused with exitCode 64 before anything is made, in the
  /// command line's words; only an absent one takes the default.
  final int? minutes;

  /// A key of the caller's own, kept with the task from its creation and given back on its row by List and Watch as
  /// callerKey, so a caller that restarts finds every task it started. Opaque to porelo: it is never shown as a
  /// caption, Label never changes it, and a start that brings back an existing task keeps the key that task was created
  /// with. At most 200 characters and no control characters, else InvalidParameter. Default: none.
  ///
  /// A key names one task for ever: per project, a start with a key that a task has or had, running, ended or removed
  /// (as long as the project's records are kept), makes nothing and is refused CallerKeyUsed naming that task. A start
  /// that brings that same task back by its name keeps its key and is never refused for it. A start that made nothing
  /// frees its key. The key proves nothing about its caller, and a task's endpoint cannot give one
  /// (ParameterNotAllowed).
  final String? callerKey;

  /// The purpose of a key the person certified ahead (KeyStock, CertifyStock): the start takes the oldest key of
  /// exactly this purpose from the project's stock whose release covers the start, that key names the task, and the
  /// task starts certified with no ssh agent asked, attended or not, with a workspace or without one. A start with
  /// allRepositories needs a key released for the whole project; every other start, with a workspace, readOnly or
  /// noGate, a key whose repositories hold the repository the start is settled on, by its key in the project file (the
  /// project's own for noGate naming none); a key certified before releases covers every start until it ends. It needs
  /// callerKey and no task name. The stock is looked at first: with keys left and none released for the start, it is
  /// refused NotReleased; with no key left, or only ones other starts took, NoCertifiedKey. Both make nothing, reserve
  /// no name, spend no key and leave the caller's key unclaimed. A key found, the caller key is claimed before it is
  /// drawn, so a start refused CallerKeyUsed draws nothing. A start refused before its container gives its key back;
  /// after that the key is spent. A task's endpoint cannot give it (ParameterNotAllowed). Default: none, and the start
  /// certifies as before.
  final String? certifiedAhead;

  /// Says that the task's work is meant to end with the time its key was released for, as an analysis's is; its row
  /// says so in certificateMeantToEnd. It changes no certificate, no end and no right. true without certifiedAhead is
  /// refused as InvalidParameter naming certificateMeantToEnd, before anything is made, since such a task has no
  /// released time. Omitted means false. Not offered through a task's MCP start.
  final bool? certificateMeantToEnd;

  /// The conversation of its project the task is put into, [a-z][a-z0-9-]{0,47}: any other name is refused with
  /// exitCode 64 before anything is made. Kept with the task: one brought back keeps it, and naming another is refused
  /// with exitCode 64. Absent, the task is in none. Not offered through a task's MCP start.
  final String? conversation;

  /// Asks the person's own computer for the task's certificate, on a stream only: one continuing reply may carry
  /// certify, answered by Certify on another connection. An interface sends it for a machine that is not its own, as a
  /// host starts no task uncertified and holds no person's agent. A start in default on a machine that is no host asks
  /// nothing, as nothing there needs a certificate.
  final bool? certify;

  /// Streams each step as its own reply, carrying step and no line. Default false: the stream is lines only, as before.
  final bool? steps;

  /// The rights the run holds, actions and judgments in one list. Absent takes the default set, push and reply, for own
  /// work alone; with readOnly, allRepositories or noGate absent is the empty set, and push named there is refused as
  /// StartRuleBroken with the rule pushWithoutOwnWork. An empty list is a start holding no right and never becomes the
  /// default set. A start from a checkout in 'default' at a pull request may name push, whoever wrote it. Guarded, its
  /// commits go into the checkout, on the target's branch, once approved, also for a pull request from a fork. Online,
  /// they go to the pull request's branch at once, only over the head the task started from or what this gate put
  /// there; one from a fork, from the repository's default branch, or whose branch the forge does not say, is then
  /// refused as StartRuleBroken with the rule foreignWorkLeadsOut. Every other limit of a task at another's work stays:
  /// no project services, no added credentials, no tool grants and no clearance of allow or off. Anywhere else at
  /// another's work, in a named project too, push is refused with that rule. A start whose place is another task's work
  /// has no default: absent there is refused as StartRuleBroken with the rule foreignWorkNamesNoRights. A list that
  /// breaks one of Porelo's own start rules is refused as StartRuleBroken before anything is made. A task brought back
  /// keeps its recorded parts when the start names none; one naming other parts is refused as RightsChanged.
  ///
  /// One of [Right], or a word this code does not know.
  final List<String>? rights;

  /// What the task may call of the services the project file lists as signed and of the outside MCP servers it names.
  /// Absent takes everything the project file releases, as it stands at the start; at a start through a task's own
  /// endpoint absent takes the grant of the task that starts, so that task need not know its own. An empty list grants
  /// nothing, in both cases, and never becomes either. At another task's unreviewed work absent grants nothing, and a
  /// list that is not empty is refused as StartRuleBroken with the rule foreignWorkLeadsOut. What was taken is
  /// recorded: a file that releases more later gives a task no more, one that releases less takes it away. A service or
  /// server the file does not list is refused as StartRuleBroken with the rule serverNotListed, an entry the file does
  /// not release with toolNotReleased, and one beyond the starting task's own grant with exceedsParent. A service named
  /// twice, or a pattern that is no regular expression, is InvalidParameter naming toolGrants. A task brought back
  /// keeps its recorded grant when the start names none; one naming another is refused as RightsChanged. A daemon whose
  /// TaskControl is older than 1.3 does not judge it: ask Info before relying on it.
  final List<ToolGrant>? toolGrants;

  /// Tasks of the same project whose reviewed work this one may read, once it landed: its clone fetches each one's
  /// landed refs as refs/remotes/origin/landed/<task>/<branch>, read only. Work still waiting at the gate is shown only
  /// to a task whose place is exactly that push, never through this list. Absent and empty both read none, though an
  /// empty list still asks for Gate. A name that is not a plain task name is refused with InvalidParameter.
  final List<String>? readLanded;

  /// Whether the task gets the project's services: its credentials, package repositories, host services and egress, as
  /// one switch. Absent is true for own work, read only and no workspace. At another task's work it is always off, and
  /// true there is refused as StartRuleBroken with the rule foreignWorkLeadsOut.
  final bool? projectServices;

  /// Where the run works. Absent means the task's own gate push. A gate push or pull request of another task of the
  /// same project makes the run's workspace that task's work, frozen at its head and read only; no field of its own
  /// names that kind. In 'default' a start from a checkout takes a pull request of its origin's repository, whose head
  /// is fetched from the forge, never from the checkout; there the right push lets the task commit on top. One of
  /// another repository, or any for a checkout without an origin, is refused before a credential is used. A pull
  /// request the forge does not know as NoSuchPullRequest; a place that cannot be read as PlaceUnreadable. A further
  /// run at the same place is a further Start of the same task: there is no round or sequence. A task that is running
  /// answers as it does without a place.
  final Place? place;

  /// The repositories of a new checkout, from the person's forges (project "default") or from the project's own. Each
  /// is added with git subtree add --squash, in this order; the task then starts in that checkout as in one on disk. No
  /// remote and no address of a source is left in it. Refused with exitCode 64 beside repository, upstream,
  /// allRepositories, readOnly, noGate or from, and for a task that exists: continuing a task never changes its
  /// sources. Not offered through a task's MCP start.
  final List<ChosenSource>? sources;

  /// Where the new checkout is made; required with sources and refused with exitCode 64 without. A start that fails
  /// before its task is made removes the checkout and leaves the folder as it was. Not offered through a task's MCP
  /// start.
  final NewCheckout? checkout;

  /// A directory of the machine the task runs on, by its absolute path, to be mounted into the task at
  /// /porelo/exchange: the task and the person both read, change and delete what is in it. Porelo adds entries to the
  /// directory's access list for it and never changes its owner; Remove takes them away again, unless another task
  /// still uses the directory, and leaves everything in it. What is judged, changed and mounted is one and the same
  /// directory, links in its path resolved, and the start is refused where that is not certain. A path that is not
  /// absolute, an empty one too, is InvalidParameter naming hostDirectory. One that cannot be mounted, or whose
  /// reminder was not accepted, is HostDirectoryRefused, before anything is made or changed. With dryRun it is judged
  /// the same way, and nothing is changed, the access list neither.
  ///
  /// Porelo keeps it with the task, outside what the task can reach: a start that brings the task back leaves both
  /// members out, mounts the same directory again and needs no new reminder; one that names either for a task that
  /// exists is InvalidParameter naming it. Send it only to a daemon whose Describe names HostDirectory, since one older
  /// than its members may pass over them. Default: none. Not offered through a task's MCP start, and refused at a start
  /// asked on a task's own socket.
  final String? hostDirectory;

  /// True says that the person was reminded, for this directory of this machine and this start, and goes on: that it is
  /// potentially insecure, since the task can read, change and delete everything in it, a program it leaves there runs
  /// as the person when they use it, and Porelo changes the directory's access list. Left out or false beside
  /// hostDirectory, the start is HostDirectoryRefused with NOT_ACCEPTED. Without hostDirectory it changes nothing.
  /// Never set by a client on its own. Not offered through a task's MCP start.
  final bool? hostDirectoryAccepted;

  /// The id of the CanStartAnswer.runtimeNotice the person was shown. A start that goes ahead records that notice as
  /// said; an id that is not the one of this start's own notice records nothing and refuses nothing. Omitted, the start
  /// goes ahead too, and the notice is left to be said.
  final String? runtimeNoticeShown;

  Map<String, Object?> toJson() => {
    'task': ?task,
    'short': ?short,
    'display': ?display,
    'project': ?project,
    'agent': ?agent,
    'provider': ?provider,
    'credentialType': ?credentialType,
    'waitForSignIn': ?waitForSignIn,
    'stopOnExit': ?stopOnExit,
    'endWithAgent': ?endWithAgent,
    'tokenHours': ?tokenHours,
    'upstream': ?upstream,
    'repository': ?repository,
    'credentials': ?credentials,
    if (parameters case final v1?) 'parameters': {for (final e2 in v1.entries) e2.key: e2.value.toJson()},
    'branch': ?branch,
    'online': ?online,
    'from': ?from,
    'fromLanded': ?fromLanded?.toJson(),
    'goesOnIn': ?goesOnIn,
    'noGate': ?noGate,
    'allRepositories': ?allRepositories,
    'readOnly': ?readOnly,
    'result': ?result,
    'given': ?given,
    'screenGiven': ?screenGiven,
    'dryRun': ?dryRun,
    'clearance': ?clearance,
    'rm': ?rm,
    'now': ?now,
    'mode': ?mode,
    'noAgent': ?noAgent,
    'prompt': ?prompt,
    'openSession': ?openSession,
    'model': ?model,
    'effort': ?effort,
    'maxTurns': ?maxTurns,
    'subagents': ?subagents,
    'minutes': ?minutes,
    'callerKey': ?callerKey,
    'certifiedAhead': ?certifiedAhead,
    'certificateMeantToEnd': ?certificateMeantToEnd,
    'conversation': ?conversation,
    'certify': ?certify,
    'steps': ?steps,
    'rights': ?rights,
    if (toolGrants case final v1?) 'toolGrants': [for (final e2 in v1) e2.toJson()],
    'readLanded': ?readLanded,
    'projectServices': ?projectServices,
    'place': ?place?.toJson(),
    if (sources case final v1?) 'sources': [for (final e2 in v1) e2.toJson()],
    'checkout': ?checkout?.toJson(),
    'hostDirectory': ?hostDirectory,
    'hostDirectoryAccepted': ?hostDirectoryAccepted,
    'runtimeNoticeShown': ?runtimeNoticeShown,
  };

  @override
  String toString() =>
      'StartRequest(task, short, display, project, agent, provider, credentialType, waitForSignIn, stopOnExit, endWithAgent, tokenHours, upstream, repository, credentials, parameters, branch, online, from, fromLanded, goesOnIn, noGate, allRepositories, readOnly, result, given, screenGiven, dryRun, clearance, rm, now, mode, noAgent, prompt, openSession, model, effort, maxTurns, subagents, minutes, callerKey, certifiedAhead, certificateMeantToEnd, conversation, certify, steps, rights, toolGrants, readLanded, projectServices, place, sources, checkout, hostDirectory, hostDirectoryAccepted, runtimeNoticeShown)';
}

/// The answer of StartReview.
final class StartReviewAnswer {
  const StartReviewAnswer({required this.task, required this.start});

  factory StartReviewAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StartReviewAnswer(
      task: members.required('task', Members.text),
      start: members.required('start', StartAnswer.fromJson),
    );
  }

  /// The review's task, on every reply.
  final String task;

  /// What Start answers with steps: true.
  final StartAnswer start;

  Map<String, Object?> toJson() => {'task': task, 'start': start.toJson()};

  @override
  String toString() => 'StartReviewAnswer(task, start)';
}

/// The request of StartReview.
final class StartReviewRequest {
  const StartReviewRequest({
    required this.checkout,
    required this.url,
    this.agent,
    this.text,
    this.certify,
    this.online,
  });

  factory StartReviewRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StartReviewRequest(
      checkout: members.required('checkout', Members.text),
      url: members.required('url', Members.text),
      agent: members.optional('agent', Members.text),
      text: members.optional('text', Members.text),
      certify: members.optional('certify', Members.flag),
      online: members.optional('online', Members.flag),
    );
  }

  /// The checkout's path on this machine; one that is not absolute is InvalidParameter.
  final String checkout;

  /// The pull request's address, exactly as CheckoutPullRequest.url gave it.
  final String url;

  /// The agent that reviews, by the name Agents reports. May be left out where one is installed; left out where several
  /// are, it is AgentNotNamed.
  final String? agent;

  /// What the person adds to the prompt every review is given.
  final String? text;

  /// As Start's certify: asks the person's own computer for the task's certificate, on a stream only.
  final bool? certify;

  /// Whether the review is online; absent or false is guarded, also where the task that reviews the pull request is
  /// online. A task that runs again keeps its class, so one that is online is named with true every time; the other
  /// class is ReviewKeepsClass.
  final bool? online;

  Map<String, Object?> toJson() => {
    'checkout': checkout,
    'url': url,
    'agent': ?agent,
    'text': ?text,
    'certify': ?certify,
    'online': ?online,
  };

  @override
  String toString() => 'StartReviewRequest(checkout, url, agent, text, certify, online)';
}

/// One step of a start, as the start takes it. The interface shows text, waitingOn and cause, and writes none of its
/// own.
final class StartStep {
  const StartStep({
    required this.step,
    required this.state,
    required this.text,
    required this.waitingOn,
    required this.cause,
    this.container,
    this.directory,
  });

  factory StartStep.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StartStep(
      step: members.required('step', Members.text),
      state: members.required('state', Members.text),
      text: members.required('text', Members.text),
      waitingOn: members.required('waitingOn', Members.text),
      cause: members.required('cause', Members.text),
      container: members.optional('container', Members.text),
      directory: members.optional('directory', Members.text),
    );
  }

  /// Stable name: CHECKOUT, SOURCE, CHECKS, CREDENTIALS, WORKSPACE, CONVERSATION, IMAGE, CONTAINER, HELPERS or AGENT. A
  /// later release may add one; show an unknown one by its text.
  final String step;

  /// STARTED, WAITING, DONE or FAILED. An unknown one is shown by its text.
  final String state;

  /// One English sentence, such as "Joining the conversation on chat".
  final String text;

  /// What it waits on, such as "the room's homeserver"; "" when it waits on nothing outside Porelo.
  final String waitingOn;

  /// FAILED only: the dependency's last error line, at most 300 characters; "" otherwise.
  final String cause;

  /// The task's container, on every step once it exists (HELPERS, AGENT); absent before. A client that stops reading
  /// Start at AGENT STARTED follows the task by it: the run goes on without it.
  final String? container;

  /// On CHECKOUT, the source being fetched and added: one STARTED, then one DONE or FAILED for each. Absent otherwise.
  final String? directory;

  Map<String, Object?> toJson() => {
    'step': step,
    'state': state,
    'text': text,
    'waitingOn': waitingOn,
    'cause': cause,
    'container': ?container,
    'directory': ?directory,
  };

  @override
  String toString() => 'StartStep(step, state, text, waitingOn, cause, container, directory)';
}

/// The answer of Stop.
final class StopAnswer {
  const StopAnswer({required this.outcome, required this.helpers, required this.surviving, required this.detail});

  factory StopAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StopAnswer(
      outcome: members.required('outcome', Members.text),
      helpers: members.required('helpers', Members.whole),
      surviving: members.required('surviving', Members.listOf(Members.text)),
      detail: members.required('detail', Members.text),
    );
  }

  /// One of [Outcome], or a word this code does not know.
  final String outcome;

  /// How many helper processes were stopped.
  final int helpers;

  /// The names of what is still alive afterwards: helpers and the container. Worth showing when it is not empty.
  final List<String> surviving;

  /// Why, in words, for an outcome that needs one. "" otherwise.
  final String detail;

  Map<String, Object?> toJson() => {'outcome': outcome, 'helpers': helpers, 'surviving': surviving, 'detail': detail};

  @override
  String toString() => 'StopAnswer(outcome, helpers, surviving, detail)';
}

/// The request of Stop.
final class StopRequest {
  const StopRequest({required this.task});

  factory StopRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StopRequest(task: members.required('task', Members.text));
  }

  /// Container name.
  final String task;

  Map<String, Object?> toJson() => {'task': task};

  @override
  String toString() => 'StopRequest(task)';
}

/// The answer of StopStart.
final class StopStartAnswer {
  const StopStartAnswer({required this.outcome, required this.detail});

  factory StopStartAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StopStartAnswer(
      outcome: members.required('outcome', Members.text),
      detail: members.required('detail', Members.text),
    );
  }

  /// One of [StopStartOutcome], or a word this code does not know.
  final String outcome;

  /// Why, in words, for NOT_STOPPED; "" otherwise.
  final String detail;

  Map<String, Object?> toJson() => {'outcome': outcome, 'detail': detail};

  @override
  String toString() => 'StopStartAnswer(outcome, detail)';
}

/// The known words; a later version may add one.
abstract final class StopStartOutcome {
  static const stopped = 'STOPPED';
  static const alreadyOver = 'ALREADY_OVER';
  static const notStopped = 'NOT_STOPPED';

  static const values = [stopped, alreadyOver, notStopped];
}

/// The request of StopStart.
final class StopStartRequest {
  const StopStartRequest({required this.id});

  factory StopStartRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StopStartRequest(id: members.required('id', Members.text));
  }

  /// The start, by its id in List or Watch.
  final String id;

  Map<String, Object?> toJson() => {'id': id};

  @override
  String toString() => 'StopStartRequest(id)';
}

/// The answer of Tail.
final class TailAnswer {
  const TailAnswer({required this.lines, required this.offset, required this.of});

  factory TailAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TailAnswer(
      lines: members.required('lines', Members.listOf(Members.text)),
      offset: members.required('offset', Members.whole),
      of: members.required('of', Members.text),
    );
  }

  /// As they go on the wire, escaped and formatted, the lines of one reply fit one message: the lines that do not are
  /// the next reply's, and one line too long alone comes cut to its first part.
  final List<String> lines;

  /// Byte position in the log where this reply's first line starts, so a client can later ask for what lies before it.
  final int offset;

  /// What offset is a position in: an opaque name of this log, from its file key and creation time. A new run's log,
  /// made anew in its place, has another; a client passes it on to LogBefore.
  final String of;

  Map<String, Object?> toJson() => {'lines': lines, 'offset': offset, 'of': of};

  @override
  String toString() => 'TailAnswer(lines, offset, of)';
}

/// The request of Tail.
final class TailRequest {
  const TailRequest({required this.task, required this.log, this.last, this.formatted});

  factory TailRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TailRequest(
      task: members.required('task', Members.text),
      log: members.required('log', Members.text),
      last: members.optional('last', Members.whole),
      formatted: members.optional('formatted', Members.flag),
    );
  }

  /// Container name.
  final String task;

  /// File name within the task's state directory, ending in .log. Not a path.
  final String log;

  /// Start this many lines before the end instead of at the first line; then follow. A long log is never sent whole for
  /// a client that shows its end.
  final int? last;

  /// Through the task's agent: each line as the agent shows it, the lines it hides left out. As they are when the task
  /// has no agent here, or its agent formats nothing.
  final bool? formatted;

  Map<String, Object?> toJson() => {'task': task, 'log': log, 'last': ?last, 'formatted': ?formatted};

  @override
  String toString() => 'TailRequest(task, log, last, formatted)';
}

/// One task on this machine, running or not.
///
/// A task is a container plus the helpers Porelo started beside it. Both halves matter: a container that is up with no
/// helpers has lost its gate or its clearance watcher, and is not the same thing as a healthy task.
final class Task {
  const Task({
    required this.name,
    required this.project,
    required this.repository,
    required this.commit,
    required this.securityClass,
    this.runtime,
    this.lacks,
    this.weaker = true,
    required this.state,
    required this.running,
    required this.helpers,
    required this.agent,
    required this.provider,
    required this.model,
    required this.modelLabel,
    required this.modelFrom,
    this.effort,
    this.conversation,
    required this.mode,
    required this.noAgent,
    required this.prompt,
    required this.branch,
    required this.forgeBranch,
    required this.minutes,
    required this.landed,
    required this.certified,
    required this.certifiedUntil,
    required this.certificateMeantToEnd,
    this.verified,
    required this.since,
    required this.activity,
    required this.lastWrote,
    required this.inboxWaiting,
    this.agentEnded,
    this.endedBy,
    this.helpersEnded,
    this.ended,
    this.result,
    required this.reports,
    required this.workspace,
    required this.waitingFor,
    required this.clearance,
    required this.label,
    required this.callerKey,
    this.afterRestart,
    this.afterRestartWhy,
    this.recordUpdatedAt,
    required this.waiting,
    required this.task,
    required this.short,
    required this.named,
    required this.display,
    required this.startAction,
    required this.startDetail,
    required this.phase,
    required this.screen,
    required this.screenWaitingFor,
    required this.screenUnproven,
    required this.lastMessage,
    required this.asked,
    required this.askedFrom,
    required this.session,
    required this.sessionContinued,
    required this.credentials,
    required this.grants,
    required this.parameters,
    required this.run,
    required this.handInLimit,
    required this.takeOutLimit,
    this.hostDirectory,
    required this.files,
    required this.builds,
    required this.buildReader,
    required this.buildProblem,
    this.buildsCredential,
    required this.rights,
    required this.toolGrants,
    required this.readLanded,
    required this.projectServices,
    this.place,
    this.pullRequestNumber,
    this.held,
    this.heldRevision,
    required this.sources,
    this.built,
    this.checkoutMade,
    this.view,
  });

  factory Task.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Task(
      name: members.required('name', Members.text),
      project: members.required('project', Members.text),
      repository: members.required('repository', Members.text),
      commit: members.required('commit', Members.text),
      securityClass: members.required('securityClass', Members.text),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
      weaker: members.optional('weaker', Members.flag) ?? true,
      state: members.required('state', Members.text),
      running: members.required('running', Members.flag),
      helpers: members.required('helpers', Members.whole),
      agent: members.required('agent', Members.text),
      provider: members.required('provider', Members.text),
      model: members.required('model', Members.text),
      modelLabel: members.required('modelLabel', Members.text),
      modelFrom: members.required('modelFrom', Members.text),
      effort: members.optional('effort', Members.text),
      conversation: members.optional('conversation', Members.text),
      mode: members.required('mode', Members.text),
      noAgent: members.required('noAgent', Members.flag),
      prompt: members.required('prompt', Members.text),
      branch: members.required('branch', Members.text),
      forgeBranch: members.required('forgeBranch', Members.text),
      minutes: members.required('minutes', Members.whole),
      landed: members.required('landed', Members.listOf(Landed.fromJson)),
      certified: members.required('certified', Members.flag),
      certifiedUntil: members.required('certifiedUntil', Members.text),
      certificateMeantToEnd: members.required('certificateMeantToEnd', Members.flag),
      verified: members.optional('verified', Members.flag),
      since: members.required('since', Members.text),
      activity: members.required('activity', Members.text),
      lastWrote: members.required('lastWrote', Members.text),
      inboxWaiting: members.required('inboxWaiting', Members.whole),
      agentEnded: members.optional('agentEnded', AgentEnded.fromJson),
      endedBy: members.optional('endedBy', Members.text),
      helpersEnded: members.optional('helpersEnded', Members.listOf(HelperEnded.fromJson)),
      ended: members.optional('ended', TaskEnded.fromJson),
      result: members.optional('result', TaskResult.fromJson),
      reports: members.required('reports', Members.whole),
      workspace: members.required('workspace', Members.text),
      waitingFor: members.required('waitingFor', Members.text),
      clearance: members.required('clearance', Members.text),
      label: members.required('label', Members.text),
      callerKey: members.required('callerKey', Members.text),
      afterRestart: members.optional('afterRestart', Members.text),
      afterRestartWhy: members.optional('afterRestartWhy', Members.text),
      recordUpdatedAt: members.optional('recordUpdatedAt', Members.text),
      waiting: members.required('waiting', Members.whole),
      task: members.required('task', Members.text),
      short: members.required('short', Members.text),
      named: members.required('named', Members.text),
      display: members.required('display', Members.text),
      startAction: members.required('startAction', Members.text),
      startDetail: members.required('startDetail', Members.text),
      phase: members.required('phase', Members.text),
      screen: members.required('screen', Members.text),
      screenWaitingFor: members.required('screenWaitingFor', Members.text),
      screenUnproven: members.required('screenUnproven', Members.flag),
      lastMessage: members.required('lastMessage', Members.text),
      asked: members.required('asked', Members.text),
      askedFrom: members.required('askedFrom', Members.text),
      session: members.required('session', Members.text),
      sessionContinued: members.required('sessionContinued', Members.flag),
      credentials: members.required('credentials', Members.mapOf(Members.text)),
      grants: members.required('grants', Members.mapOf(Authorization.fromJson)),
      parameters: members.required('parameters', Members.mapOf(ParameterValue.fromJson)),
      run: members.required('run', Members.text),
      handInLimit: members.required('handInLimit', Members.whole),
      takeOutLimit: members.required('takeOutLimit', Members.whole),
      hostDirectory: members.optional('hostDirectory', MountedDirectory.fromJson),
      files: members.required('files', Members.listOf(HandedFile.fromJson)),
      builds: members.required('builds', Members.listOf(Build.fromJson)),
      buildReader: members.required('buildReader', Members.text),
      buildProblem: members.required('buildProblem', Members.text),
      buildsCredential: members.optional('buildsCredential', MissingCredential.fromJson),
      rights: members.required('rights', Members.listOf(Members.text)),
      toolGrants: members.required('toolGrants', Members.listOf(ToolGrant.fromJson)),
      readLanded: members.required('readLanded', Members.listOf(Members.text)),
      projectServices: members.required('projectServices', Members.flag),
      place: members.optional('place', Place.fromJson),
      pullRequestNumber: members.optional('pullRequestNumber', Members.whole),
      held: members.optional('held', Members.whole),
      heldRevision: members.optional('heldRevision', Members.text),
      sources: members.required('sources', Members.listOf(TaskSource.fromJson)),
      built: members.optional('built', Members.text),
      checkoutMade: members.optional('checkoutMade', MadeCheckout.fromJson),
      view: members.optional('view', TaskView.fromJson),
    );
  }

  /// Container name, which is what every other method takes as its task parameter.
  final String name;

  /// Project the task belongs to, or "" when nothing recorded it.
  final String project;

  /// Which of the project's repositories this task works on.
  ///
  /// "" for a container created before repositories existed. That is a task on the project's own repository - the only
  /// one there was - and is to be rendered as such, NOT as "unknown".
  ///
  /// A task works on exactly one repository, fixed when the task was created. Carry it over when offering to start a
  /// stopped task again, and pass it back as Start's 'repository'.
  final String repository;

  /// The commit this task's configuration was verified at, or "" when nothing verified it.
  ///
  /// A task of an organization's project runs against the file its start judged, and that file moves on. "What was this
  /// task actually running under" is asked after something went wrong, so it is kept with the task rather than read
  /// back out of the project.
  final String commit;

  /// offline, guarded or online - or "" when nothing recorded it.
  final String securityClass;

  /// The runtime its container runs under. Absent, nothing recorded it: the runtime is not known, and the task counts
  /// as weaker.
  ///
  /// One of [TaskRuntime], or a word this code does not know.
  final String? runtime;

  /// The protections this task does not have, in the words Describe explains, as its last start recorded them: not what
  /// the machine keeps now. It is there whenever runtime is, for every runtime: a standard task that no security label
  /// confines names security_label. Empty, the task lacks none. Absent, nothing is known, which is never read as
  /// lacking none. gate is named where the task has work to hand on and no gate holds it. A task with none to hand on,
  /// as workspace says (none, readOnly, allRepositories), does not name it.
  ///
  /// One of [Protection], or a word this code does not know.
  final List<String>? lacks;

  /// Whether this task runs with less protection than Porelo's own. True when its runtime or what it lacks is not
  /// known, or when it lacks egress_enforced, credentials_outside or gate; false otherwise, also where only
  /// security_label is missing. The daemon says it, and a client keeps no rule of its own. Absent, it reads as true.
  final bool weaker;

  /// "done" when activity is DONE; otherwise the container runtime's own words, such as "Up 4 minutes" or "Exited (143)
  /// 2 seconds ago". Use activity for the work and running for the container; a running container can hold completed
  /// work. Other free text is not parsed.
  final String state;

  /// Whether the runtime says it is up.
  final bool running;

  /// How many recorded helper processes are alive.
  final int helpers;

  /// Agent running in it, by the name Agents reports. "" when it has none, or when the task was started by a Porelo
  /// that did not record it.
  final String agent;

  /// The model provider its agent was brokered to, by the name Providers reports. "" when it was brokered to none, or
  /// when the task was started by a Porelo that did not record it.
  final String provider;

  /// The model its agent runs on, as its start settled it: the start's own, else the repository's porelo.yml's for its
  /// provider, else project.yml's. "" for the agent's own default. A task brought back keeps it.
  final String model;

  /// What a person is shown for the model, as the file that named it gives it. "" when it gives none, and for a model
  /// the start named.
  final String modelLabel;

  /// Where the model came from: "start", "repository", "project", or "agent" when nothing named one and the agent runs
  /// on its own default. A task started before it was recorded reads "start" where it has a model and "agent" where it
  /// has none. "" when nothing recorded the task.
  final String modelFrom;

  /// The reasoning effort its agent was started with, as Start took it: one of the agent's efforts. Absent when the
  /// start named none, and the agent runs on its own. A task brought back keeps it.
  final String? effort;

  /// The conversation of its project it takes part in, as its start named it, kept through a restart and a bring-back.
  /// Absent for a standalone task, which no peer and no person reaches through a chat.
  final String? conversation;

  /// How somebody is meant to be involved: SHELL, AGENT or UNATTENDED, spelled as Mode spells them. A string rather
  /// than the Mode type because it has a fourth state the type does not: "" for a task started before this field
  /// existed, where nothing recorded one and inventing an answer would be worse than admitting there is none.
  final String mode;

  /// Whether the task was started without an agent (Start.noAgent): its agent is "" and its mode SHELL, and no agent
  /// can be started in it.
  final bool noAgent;

  /// What an unattended task was asked to do, or the first turn an attended task was started with. Kept after it has
  /// finished, because "what was this asked to do" is a question people have about a task that is over. "" for a shell,
  /// and for an attended task started without one.
  final String prompt;

  /// Ref its work goes to, such as refs/porelo/incoming/shell. "" when it has no gate.
  final String branch;

  /// The branch its work carries beyond the gate, as its start settled it (Start's branch): what an online task's push
  /// arrives as at the forge, and where a guarded task's approval goes by default in a project with a branch block.
  /// porelo/<task> for a task started before it was recorded; "" when it has no gate.
  final String forgeBranch;

  /// The time limit in minutes its last unattended run was given (Start's minutes, default 30). 0 for an attended
  /// session, which has none, and for a task whose run predates this field.
  final int minutes;

  /// Where its reviewed work landed, one entry per branch, readable by a task started with readLanded naming it. []
  /// while its work waits at the gate, where only a task started at exactly that push (Start's place.gatePush) sees it,
  /// and for a task that never landed anything.
  final List<Landed> landed;

  /// Whether its commits are signed by a key of its own, certified at its start by a key that certifies the project's
  /// tasks, as TaskCertificates says, and judged at its gate when they arrive. false for a task whose starter's agent
  /// held no such key, and for every task started before this field existed.
  final bool certified;

  /// When its current certificate ends, ISO-8601 in UTC, renewed by 'porelo task certify'. "" when it has none, or for
  /// a task started before this field existed.
  final String certifiedUntil;

  /// Whether its work is meant to end with its current certificate, at certifiedUntil, so that nobody need be asked to
  /// renew it. true only where its start said so with certificateMeantToEnd and that certificate is still the one its
  /// key was released with; false once it was certified anew, and for every other task. A key certified ahead does not
  /// make it true: such a task can still be at work when its certificate ends.
  final bool certificateMeantToEnd;

  /// Whether the file of its project was verified: false where nothing verified it (commit is ""), true for the project
  /// default, which has no file to verify. With certified it is the task's mark, shown wherever the task is: certified
  /// false is "unsigned", verified false is "unverified". Absent from a daemon before this field, which is never read
  /// as true.
  final bool? verified;

  /// When the container's current state began, ISO-8601: a running task since it started, a stopped one since it
  /// exited. "" when the runtime could not say - a container that was created and never started has no honest answer.
  /// This is what "idle for forty minutes" is arithmetic on; state is not.
  final String since;

  /// What the work is doing. A recorded done declaration applies only to stopped or IDLE work; WORKING, WAITING,
  /// AT_REST, UNKNOWN and ENDED keep their meaning. The declaration stays until a start.
  ///
  /// One of [Activity], or a word this code does not know.
  final String activity;

  /// Last modification time of task.log, as an ISO-8601 instant; "" without a readable log. Ask Tail(last: 1) for the
  /// last line when showing it. This timestamp alone does not change Watch.
  final String lastWrote;

  /// Number of .json files in the host-side inbox/new, 0 without a readable mailbox. Reported for running, ended and
  /// stopped tasks alike; a change does change Watch.
  final int inboxWaiting;

  /// How its agent's run ended: while activity is ENDED, and for a stopped task whose container stopped with its run
  /// (activity DEAD). Absent while it runs, and for an agent that does not read its own end.
  final AgentEnded? agentEnded;

  /// What ended the task's last run, where Porelo knows it was none of the agent's doing; for an attended task, what
  /// ended its agent's session. Absent, nothing is known, which never says that memory was not the reason. It stands
  /// until the task's next run begins, and through a restart of porelod.
  ///
  /// agentEnded.error, where the task has an agentEnded, says the same in words for a person; endedBy is for a client
  /// that acts on it. An end at the time limit has no word here: agentEnded.limit says it, and stays false for an end
  /// by memory.
  ///
  /// One of [TaskEndedBy], or a word this code does not know.
  final String? endedBy;

  /// The recorded helpers that are not running and whose end Porelo knows to be for want of memory, in the order they
  /// are recorded in. Absent, never empty, when nothing is known, which never says that every helper is well or that
  /// memory was not the reason. An entry goes once its helper runs again, and all go with the task's next start; a
  /// stopped task keeps them. The helper that follows the builds is never among them: buildProblem says in words that
  /// it ended while the task runs.
  final List<HelperEnded>? helpersEnded;

  /// The task's declaration, else FAILED when agentEnded.finished is false, else absent. A declaration from before
  /// outcomes reads as DONE with why "" and the mark's modification time. This does not change activity: only a
  /// declared DONE can give stopped or IDLE work activity DONE.
  final TaskEnded? ended;

  /// What was taken of the file it hands back, the same as agentEnded.result, and also for a task whose agent did not
  /// end on its own: after Done, a stop or a prompt run. Absent for a task started without Start's result, and while
  /// nothing was taken.
  final TaskResult? result;

  /// The sequence number of the task's last report, 0 before its first; it changes when a report arrives, so Watch
  /// sends the row again. Reports answers the reports themselves.
  final int reports;

  /// The kind of workspace Porelo recorded for the task, so a reader derives nothing: own (its own branch and a gate),
  /// foreign (another task's push or pull request, frozen; read only but for push at a pull request in 'default'),
  /// readOnly (one repository under /workspace/ read only, no gate), allRepositories (every repository read only, no
  /// gate) or none (an empty directory, no gate).
  ///
  /// One of [TaskWorkspace], or a word this code does not know.
  final String workspace;

  /// What it is waiting to be told: a clearance question, or review while its work is on the gate's waiting list. A
  /// passed online push supplies no review reason. "" for a stopped task.
  final String waitingFor;

  /// What this task does with a blocked connection: "prompt", "allow", "deny" or "off" - the value Start was given. ""
  /// when nothing recorded it, which is every task started before this field existed.
  ///
  /// "off" is the one to mark wherever the task appears: nobody is asked, while the firewall stays loaded and still
  /// closes every address nobody allowed. It is a state somebody chose, and an interface that shows it like any other
  /// run is hiding the choice.
  final String clearance;

  /// A changeable caption somebody gave this task. "" when nobody has, which is every task by default and is a normal
  /// state rather than a gap.
  ///
  /// BESIDE the name, never instead of it: 'name' is what every other method takes and what somebody types into porelo
  /// at the machine, so a row that showed only this would make the interface and the command line disagree about what a
  /// thing is called. Absent and empty are deliberately the same state.
  final String label;

  /// The key Start's callerKey gave this task, as given; "" when its start was given none. The caller's own and opaque
  /// to porelo: never shown as a caption, never changed by Label, kept by a resume and through a restart of the caller,
  /// the daemon and the machine, and carried by a task whose start failed once its container was made.
  final String callerKey;

  /// What became of the task after a restart of the host took it down; absent for a task no restart took. HELD:
  /// interrupted, waiting for the person's Go on (LiftStartsHold). WAITING: Go on was given and it waits for something
  /// named in afterRestartWhy (the vault's unlock, another hold). BACK: brought back by Go on, its session continued.
  /// NOT_BACK: it cannot come back by itself, afterRestartWhy says why; the person's own start is the way. PERSON: a
  /// task a person drove, which waits for the person to open it. Kept through a restart of porelod.
  ///
  /// One of [TaskAfterRestart], or a word this code does not know.
  final String? afterRestart;

  /// Why a task is WAITING or NOT_BACK, in words for the person; absent otherwise.
  final String? afterRestartWhy;

  /// When its work record was last written, as TaskRecord.updatedAt, so Watch sends the row again once a run's end, a
  /// stop or a removal is in the record. Absent without a record, and where the record cannot be read.
  final String? recordUpdatedAt;

  /// Whether this task's own work is on the gate's waiting list, using its recorded class. 1 when its recorded ref
  /// waits for review, 0 otherwise. An online task's ordinary push passes on at once. Rescued refs remain in the gate's
  /// queue; a name suffix alone does not link a task.
  ///
  /// Answered here rather than left to a join, because there is no join to make: 'name' is a CONTAINER name
  /// (porelo-<project>_<task>, or porelo_<task> in project porelo, for a new task, the older forms for one made
  /// before), PendingPush.name is a TASK name, and several containers over time share one ref. Anything lined up from
  /// the two would be right for at most one of them and silently wrong for the rest.
  final int waiting;

  /// Name within the project, which is what Start takes. 'name' is the container it produced.
  ///
  /// Carried rather than derived: an interface must not cut a prefix off 'name' to get it, because the two are related
  /// only by a rule Porelo owns and may change - it changed in this release. "" for a container from before this field
  /// existed, where nothing recorded one.
  final String task;

  /// The same name within the project, under the name the rows of other clients read; "" as for task.
  final String short;

  /// The name the task's start was given by the person or the task that started it; "" when the start took its name
  /// from the repository, numbered it, or was made before this field existed.
  final String named;

  /// What a client shows for the task: the display its start was given, else named, else short, else the container
  /// name. Never what a method takes - that is name - and two tasks, also of one project, can show the same one.
  final String display;

  /// What Start would do to this task, without doing it.
  ///
  /// One of [StartAction], or a word this code does not know.
  final String startAction;

  /// Which refusal, when startAction is one: the StartOutcome value for NOT_READY, the task a SUPERSEDED_NAME belonged
  /// to, free text otherwise. For RESUME, "" - or, for a task the machine's restart took down, "the machine restarted;
  /// starting it brings it back whole", so an interface can say why it is down without reading a boot log. For one
  /// started with a prompt and left to run, "the machine's restart interrupted its run; it stays stopped with its
  /// session kept, and its next start continues it": nothing starts it on its own. "" otherwise.
  final String startDetail;

  /// What this task is doing that takes minutes and has no other visible sign, such as "building". "" when it is in
  /// none.
  ///
  /// Here rather than only in Start's stream, because a stream is seen only by the call that started it. A window
  /// opened a minute later, or a second machine watching the same daemon, would otherwise see a task with nothing
  /// behind it. The output itself is read with Tail.
  final String phase;

  /// Whether the agent's own screen shows it waiting for a person - DERIVED from a rule the agent's package declares,
  /// read from the screen tmux draws in an attached task. Never observed, and kept apart from activity and waitingFor,
  /// which are: render it as a reading, not a fact.
  ///
  /// WAITING a declared rule matched NOT_WAITING the agent declares rules and none matched - quiet is not waiting
  /// UNDECLARED the agent declares nothing for its screen, so nothing can be said. Not NOT_WAITING: "this agent cannot
  /// tell us" is honest, "not waiting" would not be UNSEEN nothing here can see its screen: not attached, not running,
  /// or a pager is over it
  ///
  /// One of [ScreenState], or a word this code does not know.
  final String screen;

  /// What it waits for, when the rule that matched says. "" otherwise.
  final String screenWaitingFor;

  /// The agent declares rules, its screen has been read for a day, and none has ever matched: more likely a declaration
  /// its current version no longer fits than an agent that never waits.
  final bool screenUnproven;

  /// What its last unattended run said last, from the run's own records, where the agent declares which record that is.
  /// Observed, not derived. "" when it does not say, or said nothing yet. The run's next start replaces it.
  final String lastMessage;

  /// Whether that last message put something to the person. DERIVED, and three-valued on purpose: CANNOT_SAY is what
  /// every agent answers until one can declare that it stopped to ask - a run that ended with a question looks exactly
  /// like one that finished.
  ///
  /// One of [Asked], or a word this code does not know.
  final String asked;

  /// Where asked came from: "declared" for a rule the agent declares, "" for none.
  final String askedFrom;

  /// The session its agent was running, recorded where the agent declares how to name one - from an unattended run's
  /// records, or an attached agent's own session files when the task stops. Starting the task again continues it, and
  /// says so. "" when none is recorded: the next start is a fresh session. An identifier, not a credential; gone when
  /// the task is removed.
  final String session;

  /// Whether the task's last start, an unattended run's or an attached one's, continued a recorded session: false for a
  /// fresh one, an agent that names no session, or a task not started since.
  final bool sessionContinued;

  /// What this task was given beyond its agent's own credential, from the project and its run: a vault entry's name to
  /// the destination it is for. Names only, never a token.
  final Map<String, String> credentials;

  /// For each of those credentials a person granted: who and when, as it stood when the task started - the person this
  /// task acts as. Empty when none is a grant.
  final Map<String, Authorization> grants;

  /// The values it was started with, by the name project.yml declares under 'parameters:', each with where it came
  /// from. Fixed for the task's life, as its environment is. Empty when it was started with none.
  final Map<String, ParameterValue> parameters;

  /// The container this task is: the id Porelo recorded when it was created. A task's name is the next free one in its
  /// project, so after a remove a later task can carry the same name; HandIns tells their records apart by this. "" for
  /// a task with none recorded.
  final String run;

  /// The bytes one file handed to this task may have: the project's limits.hand_in when it started (64 MiB unless the
  /// project file says otherwise), fixed for the task's life like its other limits. A client refuses a larger file
  /// before reading it; HandIn refuses it too, as FileTooLarge.
  final int handInLimit;

  /// The bytes one file taken out of this task may have: the project's limits.take_out when the task was made (64 MiB
  /// unless the project file says otherwise, and for a task made before the setting), fixed for the task's life. A
  /// client refuses a larger file before it asks for a part; TakeOut refuses it too, as FileTooLarge.
  final int takeOutLimit;

  /// The directory of the host that is mounted into this task. An empty path says that the task has none. Absent, the
  /// daemon cannot say: the task's record cannot be read, or the daemon is older than 1.16. From a daemon that offers
  /// HostDirectory, a client about to remove a task and make it anew takes absent as not known, never as none, and
  /// removes nothing. A daemon that does not offer it mounts none.
  final MountedDirectory? hostDirectory;

  /// What is in /porelo/files now, as this run was handed it, oldest first. Empty when nothing was.
  final List<HandedFile> files;

  /// What the builds of this run's pushes did, the newest push first, each with its newest verdict. Empty outside an
  /// online project that names a forge under builds, and before the first push. A helper on the host follows every
  /// commit the task pushes; the task asks for nothing and holds no forge credential.
  final List<Build> builds;

  /// The forge whose builds of this task's pushes are followed, as the project names it under builds.forge ("forge-a");
  /// "" when the project names none, or the task is not online. With builds empty and buildProblem empty, it means no
  /// push yet.
  final String buildReader;

  /// Why the named reader does not follow them: not installed, would not start, speaks another version of the build
  /// protocol, the task's launch stopped before the helper that follows them, or that helper ended while the task runs.
  /// "" while it follows them, and when buildReader is "". What goes wrong while it follows - a rate limit, a refused
  /// credential, the vault shut - is each Build's detail instead.
  final String buildProblem;

  /// Set when this start follows no builds because the host's configured vault entry is absent. The sentence remains in
  /// buildProblem; afterStore is "restart", even once the entry is stored.
  final MissingCredential? buildsCredential;

  /// The rights the task's start recorded, written out: a start that named none shows the default set at own work and
  /// [] for a task that only reads or has no workspace.
  ///
  /// One of [HeldRight], or a word this code does not know.
  final List<String> rights;

  /// What the task may call of the services and outside MCP servers of its project, as its start recorded it, written
  /// out: a start that named none shows what it took. [] for a task that may call nothing.
  final List<ToolGrant> toolGrants;

  /// The tasks whose landed work it reads, as its start recorded them; [] for none.
  final List<String> readLanded;

  /// Whether it has the project's services, as its start recorded it.
  final bool projectServices;

  /// Where the task's current or last run works, as Start's place took it. A start that named none works at the task's
  /// own gate push, which is then given here. Absent for a task without a gate.
  final Place? place;

  /// The number of the pull request place names, as its forge's adapter answered it. Absent for any other place, and
  /// where the adapter did not say it.
  final int? pullRequestNumber;

  /// How many of the task's items, over its runs and places, wait for the owner account's decision: as many as
  /// HeldItems of Gate lists for it, the released ones that did not arrive included. Absent while the task's hold
  /// journal cannot be read; the daemon's log and `porelo doctor` name it.
  final int? held;

  /// Changes with every change of what HeldItems of Gate lists for this task: an item added, decided, edited, lapsed,
  /// or released and come back, also when it comes back as it was; it never returns to an earlier value. It may change
  /// while the list stays the same, as when an item is being sent. Opaque: a client compares it for equality alone and
  /// reads HeldItems again when it differs. Absent when held is.
  final String? heldRevision;

  /// The repositories its checkout holds as subtrees, by directory, as its start recorded them. Empty for a task on one
  /// repository without subtrees, whose builds are in builds alone.
  final List<TaskSource> sources;

  /// Whether the work counts as built, over the pushed sources and the checkout's own repository where it has builds:
  /// success only once each one's newest verdict is, failure when any is failure or cancelled, else pending. A source
  /// without changes is left out, and one whose builds nothing can read, whose buildProblem says why; one the newest
  /// work did not reach is pending. Absent for a task without sources, before the first release, and where no build is
  /// followed.
  ///
  /// One of [TaskBuilt], or a word this code does not know.
  final String? built;

  /// The checkout, when Porelo made it.
  final MadeCheckout? checkoutMade;

  /// The view of the task's virtual screen. Absent: the task has none.
  final TaskView? view;

  Map<String, Object?> toJson() => {
    'name': name,
    'project': project,
    'repository': repository,
    'commit': commit,
    'securityClass': securityClass,
    'runtime': ?runtime,
    'lacks': ?lacks,
    'weaker': weaker,
    'state': state,
    'running': running,
    'helpers': helpers,
    'agent': agent,
    'provider': provider,
    'model': model,
    'modelLabel': modelLabel,
    'modelFrom': modelFrom,
    'effort': ?effort,
    'conversation': ?conversation,
    'mode': mode,
    'noAgent': noAgent,
    'prompt': prompt,
    'branch': branch,
    'forgeBranch': forgeBranch,
    'minutes': minutes,
    'landed': [for (final e1 in landed) e1.toJson()],
    'certified': certified,
    'certifiedUntil': certifiedUntil,
    'certificateMeantToEnd': certificateMeantToEnd,
    'verified': ?verified,
    'since': since,
    'activity': activity,
    'lastWrote': lastWrote,
    'inboxWaiting': inboxWaiting,
    'agentEnded': ?agentEnded?.toJson(),
    'endedBy': ?endedBy,
    if (helpersEnded case final v1?) 'helpersEnded': [for (final e2 in v1) e2.toJson()],
    'ended': ?ended?.toJson(),
    'result': ?result?.toJson(),
    'reports': reports,
    'workspace': workspace,
    'waitingFor': waitingFor,
    'clearance': clearance,
    'label': label,
    'callerKey': callerKey,
    'afterRestart': ?afterRestart,
    'afterRestartWhy': ?afterRestartWhy,
    'recordUpdatedAt': ?recordUpdatedAt,
    'waiting': waiting,
    'task': task,
    'short': short,
    'named': named,
    'display': display,
    'startAction': startAction,
    'startDetail': startDetail,
    'phase': phase,
    'screen': screen,
    'screenWaitingFor': screenWaitingFor,
    'screenUnproven': screenUnproven,
    'lastMessage': lastMessage,
    'asked': asked,
    'askedFrom': askedFrom,
    'session': session,
    'sessionContinued': sessionContinued,
    'credentials': credentials,
    'grants': {for (final e1 in grants.entries) e1.key: e1.value.toJson()},
    'parameters': {for (final e1 in parameters.entries) e1.key: e1.value.toJson()},
    'run': run,
    'handInLimit': handInLimit,
    'takeOutLimit': takeOutLimit,
    'hostDirectory': ?hostDirectory?.toJson(),
    'files': [for (final e1 in files) e1.toJson()],
    'builds': [for (final e1 in builds) e1.toJson()],
    'buildReader': buildReader,
    'buildProblem': buildProblem,
    'buildsCredential': ?buildsCredential?.toJson(),
    'rights': rights,
    'toolGrants': [for (final e1 in toolGrants) e1.toJson()],
    'readLanded': readLanded,
    'projectServices': projectServices,
    'place': ?place?.toJson(),
    'pullRequestNumber': ?pullRequestNumber,
    'held': ?held,
    'heldRevision': ?heldRevision,
    'sources': [for (final e1 in sources) e1.toJson()],
    'built': ?built,
    'checkoutMade': ?checkoutMade?.toJson(),
    'view': ?view?.toJson(),
  };

  @override
  String toString() =>
      'Task(name, project, repository, commit, securityClass, runtime, lacks, weaker, state, running, helpers, agent, provider, model, modelLabel, modelFrom, effort, conversation, mode, noAgent, prompt, branch, forgeBranch, minutes, landed, certified, certifiedUntil, certificateMeantToEnd, verified, since, activity, lastWrote, inboxWaiting, agentEnded, endedBy, helpersEnded, ended, result, reports, workspace, waitingFor, clearance, label, callerKey, afterRestart, afterRestartWhy, recordUpdatedAt, waiting, task, short, named, display, startAction, startDetail, phase, screen, screenWaitingFor, screenUnproven, lastMessage, asked, askedFrom, session, sessionContinued, credentials, grants, parameters, run, handInLimit, takeOutLimit, hostDirectory, files, builds, buildReader, buildProblem, buildsCredential, rights, toolGrants, readLanded, projectServices, place, pullRequestNumber, held, heldRevision, sources, built, checkoutMade, view)';
}

/// The known words; a later version may add one.
abstract final class TaskEndedBy {
  static const memoryLimit = 'memory_limit';
  static const personMemoryLimit = 'person_memory_limit';
  static const machineMemory = 'machine_memory';

  static const values = [memoryLimit, personMemoryLimit, machineMemory];
}

/// The known words; a later version may add one.
abstract final class TaskRuntime {
  static const standard = 'standard';
  static const gvisor = 'gvisor';

  static const values = [standard, gvisor];
}

/// The view of a task's virtual screen, which a person opens with a command on the task's machine and no call opens.
final class TaskView {
  const TaskView({required this.open});

  factory TaskView.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskView(open: members.required('open', Members.flag));
  }

  /// Whether a view is open, whoever opened it and wherever: what holds now, never what was recorded, so it is right
  /// after a killed command and after a restart of the daemon too.
  final bool open;

  Map<String, Object?> toJson() => {'open': open};

  @override
  String toString() => 'TaskView(open)';
}

/// An agent's usage limit, reached for one of the account's credentials with a provider. agent and provider are their
/// names; since is when an answer first said so, until when the provider said it resets, both ISO-8601 UTC. until is
/// absent where the provider named no time (a spent paid balance among them): the entry then ends after a fixed hour,
/// and the next answer that is still limited records it again. Cleared by a positive answer of the same agent,
/// provider, credential and model.
final class UsageLimit {
  const UsageLimit({required this.agent, required this.provider, required this.since, this.until});

  factory UsageLimit.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return UsageLimit(
      agent: members.required('agent', Members.text),
      provider: members.required('provider', Members.text),
      since: members.required('since', Members.text),
      until: members.optional('until', Members.text),
    );
  }

  final String agent;

  final String provider;

  final String since;

  final String? until;

  Map<String, Object?> toJson() => {'agent': agent, 'provider': provider, 'since': since, 'until': ?until};

  @override
  String toString() => 'UsageLimit(agent, provider, since, until)';
}

/// The answer of Watch.
final class WatchAnswer {
  const WatchAnswer({
    required this.tasks,
    required this.unrecognized,
    this.startsHeld,
    this.restartedAt,
    this.usageReached,
    this.deputy,
    this.starts,
  });

  factory WatchAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WatchAnswer(
      tasks: members.required('tasks', Members.listOf(Task.fromJson)),
      unrecognized: members.required('unrecognized', Members.listOf(Members.text)),
      startsHeld: members.optional('startsHeld', Members.listOf(StartsHold.fromJson)),
      restartedAt: members.optional('restartedAt', Members.text),
      usageReached: members.optional('usageReached', Members.listOf(UsageLimit.fromJson)),
      deputy: members.optional('deputy', Deputy.fromJson),
      starts: members.optional('starts', Members.listOf(RunningStart.fromJson)),
    );
  }

  final List<Task> tasks;

  final List<String> unrecognized;

  final List<StartsHold>? startsHeld;

  final String? restartedAt;

  final List<UsageLimit>? usageReached;

  final Deputy? deputy;

  /// The starts under way and the failed ones, as RunningStart says; an empty list is none. Absent from a daemon older
  /// than 1.14, and always on a task's own socket.
  final List<RunningStart>? starts;

  Map<String, Object?> toJson() => {
    'tasks': [for (final e1 in tasks) e1.toJson()],
    'unrecognized': unrecognized,
    if (startsHeld case final v1?) 'startsHeld': [for (final e2 in v1) e2.toJson()],
    'restartedAt': ?restartedAt,
    if (usageReached case final v1?) 'usageReached': [for (final e2 in v1) e2.toJson()],
    'deputy': ?deputy?.toJson(),
    if (starts case final v1?) 'starts': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() => 'WatchAnswer(tasks, unrecognized, startsHeld, restartedAt, usageReached, deputy, starts)';
}

/// The request of Watch.
final class WatchRequest {
  const WatchRequest();

  factory WatchRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const WatchRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'WatchRequest()';
}
