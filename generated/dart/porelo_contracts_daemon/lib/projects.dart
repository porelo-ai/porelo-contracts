/// The contract Projects 2.1.
///
/// The projects of this machine and their repositories.
library;

import 'package:porelo_contracts_wire/wire.dart';

import 'common.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart'
    show
        CheckImpossibleReason,
        ClearedItem,
        CredentialHolder,
        CredentialInstance,
        Grant,
        HostKey,
        MachineDeployKey,
        MissingCredential,
        Need,
        PlaceUnreadableReason,
        Project,
        Repository,
        ResolvedLimits,
        SourceBuild,
        Subtree,
        SubtreeAddressFrom;

/// The contract's name, version, calls and errors.
abstract final class ProjectsContract {
  static const name = 'Projects';
  static const major = 2, minor = 1;

  static const calls = [
    ContractCall('AddToDefault', '/Projects/AddToDefault'),
    ContractCall('AllowSettings', '/Projects/AllowSettings'),
    ContractCall('Backups', '/Projects/Backups'),
    ContractCall('CheckProjectFile', '/Projects/CheckProjectFile'),
    ContractCall('Clear', '/Projects/Clear'),
    ContractCall('ConfirmFirstStart', '/Projects/ConfirmFirstStart'),
    ContractCall('DefaultRepositories', '/Projects/DefaultRepositories'),
    ContractCall('DeleteBackup', '/Projects/DeleteBackup'),
    ContractCall('DeployKey', '/Projects/DeployKey'),
    ContractCall('FirstStart', '/Projects/FirstStart'),
    ContractCall('ForgeRepositories', '/Projects/ForgeRepositories'),
    ContractCall('ForgeRepositoriesPage', '/Projects/ForgeRepositoriesPage'),
    ContractCall('ForgetSubtreeSource', '/Projects/ForgetSubtreeSource'),
    ContractCall('HostKeys', '/Projects/HostKeys'),
    ContractCall('KeepSubtreeSource', '/Projects/KeepSubtreeSource'),
    ContractCall('LeaveDefault', '/Projects/LeaveDefault'),
    ContractCall('NamedDefaultRepositories', '/Projects/NamedDefaultRepositories'),
    ContractCall('ProjectFileSchema', '/Projects/ProjectFileSchema'),
    ContractCall('ProposeProject', '/Projects/ProposeProject', streams: Streams.only),
    ContractCall('ProviderModels', '/Projects/ProviderModels'),
    ContractCall('Prune', '/Projects/Prune'),
    ContractCall('PullSubtrees', '/Projects/PullSubtrees', streams: Streams.asked),
    ContractCall('RemoveFromDefault', '/Projects/RemoveFromDefault'),
    ContractCall('RemoveProject', '/Projects/RemoveProject'),
    ContractCall('RepositoryBranches', '/Projects/RepositoryBranches'),
    ContractCall('RepositoryBranchesPage', '/Projects/RepositoryBranchesPage'),
    ContractCall('RestoreBackup', '/Projects/RestoreBackup'),
    ContractCall('Subtrees', '/Projects/Subtrees'),
    ContractCall('SyncUpstream', '/Projects/SyncUpstream'),
    ContractCall('TakeProject', '/Projects/TakeProject'),
    ContractCall('TakeProposal', '/Projects/TakeProposal'),
    ContractCall('TrustHostKey', '/Projects/TrustHostKey'),
    ContractCall('WatchProjects', '/Projects/WatchProjects', streams: Streams.asked),
  ];

  static const errors = [
    ListedError('CheckImpossible', 503),
    ListedError('CheckoutNotClean', 409),
    ListedError('DefaultRepositoryInUse', 409),
    ListedError('DeployKeyRefused', 409),
    ListedError('EcosystemsNotListed', 500),
    ListedError('Failed', 500),
    ListedError('FileNameRefused', 422),
    ListedError('FirstStartRefused', 403),
    ListedError('ForgeReadingGone', 404),
    ListedError('InvalidParameter', 422),
    ListedError('MethodNotFound', 404),
    ListedError('NoConversation', 404),
    ListedError('NoPullRequest', 404),
    ListedError('NoSuchCheckout', 404),
    ListedError('NoSuchDefaultRepository', 404),
    ListedError('NoSuchDestination', 404),
    ListedError('NoSuchLog', 404),
    ListedError('NoSuchProject', 404),
    ListedError('NoSuchPullRequest', 404),
    ListedError('NoSuchSubtree', 404),
    ListedError('NoSuchTask', 404),
    ListedError('NotAPicture', 422),
    ListedError('NotAllowed', 403),
    ListedError('NotItsOwn', 403),
    ListedError('NotProposable', 409),
    ListedError('NotThatSource', 422),
    ListedError('NotTheTasksPush', 403),
    ListedError('PictureTooLarge', 422),
    ListedError('PlaceUnreadable', 503),
    ListedError('ProjectNotItsOwn', 403),
    ListedError('ProjectRequired', 422),
    ListedError('StreamRequired', 422),
    ListedError('UnknownForge', 404),
    ListedError('UnknownHostKey', 409),
    ListedError('UpstreamUnreadable', 503),
    ListedError('VaultLocked', 503),
  ];
}

/// Calls Projects. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class ProjectsClient {
  ProjectsClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// Adds a repository to 'default': by its address, named by hand or picked from a forge's list, or by a checkout on
  /// this machine. The same address or the same checkout again answers the entry already there. Refused with Failed for
  /// a name that is taken or is not a repository name, and with a checkout when the record of kept addresses cannot be
  /// read, with nothing added, or not written: the repository is then added, and the same call again takes over.
  Future<AddToDefaultAnswer> addToDefault(AddToDefaultRequest request) =>
      _caller.once(ProjectsContract.name, 'AddToDefault', request.toJson(), AddToDefaultAnswer.fromJson);

  /// A person's yes to the settings a SETTINGS_NOT_ALLOWED answer showed, for a repository of 'default', or of the
  /// project named, which CanStart was asked about. outcome is ALLOWED, after which CanStart answers READY for them, or
  /// CHANGED when porelo.yml moved since the hash was answered: nothing is allowed, and CanStart shows the new list. A
  /// name that is no repository of the project is CHANGED too, with nothing to allow.
  Future<AllowSettingsAnswer> allowSettings(AllowSettingsRequest request) =>
      _caller.once(ProjectsContract.name, 'AllowSettings', request.toJson(), AllowSettingsAnswer.fromJson);

  /// What backups have been taken of a project's mirror.
  ///
  /// A bundle is written wherever an operator names it, so nothing could work this out afterwards - this is read from a
  /// record written when each one was taken. An interface cannot offer to restore from a list it cannot read, which is
  /// what this is for.
  ///
  /// Newest first. Empty is an ordinary answer: a project nobody has backed up, or one backed up by a Porelo older than
  /// the record.
  Future<BackupsAnswer> backups(BackupsRequest request) =>
      _caller.once(ProjectsContract.name, 'Backups', request.toJson(), BackupsAnswer.fromJson);

  /// Checks a draft project.yml against this machine, before a person commits it. 'refused' is what Porelo refuses
  /// anywhere and blocks the commit; 'refusedHere' is what this machine's follow would refuse (an egress set it does
  /// not have); 'warnings' is what only this machine lacks, or a key a later Porelo may know.
  ///
  /// A section under 'mail.transports' is asked of that transport here, when it is installed and its describe lists
  /// 'settings': what it refuses anywhere comes back in 'refused', what it warns of in 'warnings', each beginning
  /// 'mail.transports.<scheme>: '. A transport that does not offer the check leaves its section open.
  Future<CheckProjectFileAnswer> checkProjectFile(CheckProjectFileRequest request) =>
      _caller.once(ProjectsContract.name, 'CheckProjectFile', request.toJson(), CheckProjectFileAnswer.fromJson);

  /// Clears a project from this machine, or with no project the whole account, in one step - 'porelo project clear' and
  /// 'porelo clear', from the same code.
  ///
  /// Per project: its tasks with their workspaces and mailboxes (refused originals included), its mirrors and image,
  /// its conversation through the transport's 'clear' and what this machine kept for it, and its deploy keys from the
  /// vault. The account: every project, the built-in project's tasks, then what each transport keeps for the account.
  /// The vault, the person's keys and the packages stay.
  ///
  /// What only a person's credentials can remove is answered, never attempted: the deploy keys at the forges (keys) and
  /// this machine's line in each project's machine-signers (signer). Run twice, the second answer has no items.
  Future<ClearAnswer> clear(ClearRequest request) =>
      _caller.once(ProjectsContract.name, 'Clear', request.toJson(), ClearAnswer.fromJson);

  /// A person's yes to the text a hash names: writes a new porelo.yml into the checkout, adds the checkout to 'default'
  /// and allows what its repository settings ask, so the following start asks nothing again. It takes no project.yml. A
  /// No has no call, and nothing is kept. The lookup FirstStart made answers the yes; one no longer kept is made anew,
  /// through proxy as FirstStart takes it, and a text that changed with it is MOVED_ON.
  Future<ConfirmFirstStartAnswer> confirmFirstStart(ConfirmFirstStartRequest request) =>
      _caller.once(ProjectsContract.name, 'ConfirmFirstStart', request.toJson(), ConfirmFirstStartAnswer.fromJson);

  /// The repositories of the project 'default': where every task runs whose start names no other project, also one in a
  /// checkout whose origin a project names. Every machine has 'default', its settings are Porelo's ('guarded' unless a
  /// start chooses online, nothing reachable beyond the agent's provider, blocked connections refused, no
  /// conversation), and it is never removed. A task is started in it with Start(project: "default", repository: <name>)
  /// like any other. Removing it, giving its tasks egress or a credential, and choosing another upstream are refused,
  /// naming a project repository as the way.
  Future<DefaultRepositoriesAnswer> defaultRepositories(DefaultRepositoriesRequest request) =>
      _caller.once(ProjectsContract.name, 'DefaultRepositories', request.toJson(), DefaultRepositoriesAnswer.fromJson);

  /// Removes one backup: the bundle file and the record of it.
  ///
  /// The bundle may be somebody's only copy of work that never reached the gate, so this takes the path rather than an
  /// index - a list that shifted between reading it and acting on it would otherwise delete a different backup than the
  /// one somebody chose.
  Future<DeleteBackupAnswer> deleteBackup(DeleteBackupRequest request) =>
      _caller.once(ProjectsContract.name, 'DeleteBackup', request.toJson(), DeleteBackupAnswer.fromJson);

  /// Retired: always answers DeployKeyRefused. Git uses the person's own ssh key for an ssh address, or a credential
  /// declared for the git instance and person at an HTTPS address.
  Future<DeployKeyAnswer> deployKey(DeployKeyRequest request) =>
      _caller.once(ProjectsContract.name, 'DeployKey', request.toJson(), DeployKeyAnswer.fromJson);

  /// What a first start in a checkout on this computer is to do, changing no checkout or project. outcome is ASK_NEW
  /// (nothing is configured and something was recognized), KNOWN (nothing to ask), NO_PLUGIN or NOTHING_RECOGNIZED.
  /// project is always 'default', and what would be written is a new porelo.yml; an existing porelo.yml is KNOWN, with
  /// its settings still checked by CanStart. A project.yml in the checkout is not looked at: a checkout that holds that
  /// alone is answered as one without a file, and a project counts only when a start names it. found, hosts and marked
  /// are for a person to read before a yes, and 'marked' names the hosts only the checkout names, in no curated set,
  /// for which a yes is not the default. file is the text that would be written, and hash names exactly that text and
  /// its filename. An interface then starts as usual, in 'default'. notes are remarks for a person to read, for any
  /// outcome, such as what an adapter read and could place nowhere. What went wrong is never among them: it stands in
  /// the failure of the tool it concerns, or else in failures, and in one of them alone. Notes, kinds, tools and
  /// failures are not part of what a hash names. Where a file would be made, each adapter first looks up what it read
  /// (Resolve), the one time an adapter opens a connection for its answer: the lines it fetched are in found, each
  /// 'image line' whole, and in the file and its hash. proxy holds the caller's HTTP_PROXY, HTTPS_PROXY, NO_PROXY and
  /// their lower-case forms, as its environment has them; only these names are read, and only an adapter's process gets
  /// them. They never appear in an answer, a note or a log. Without proxy, an adapter looks up with none. fileName
  /// names the file a yes writes, "porelo.yml", or is "" when none would be written.
  Future<FirstStartAnswer> firstStart(FirstStartRequest request) =>
      _caller.once(ProjectsContract.name, 'FirstStart', request.toJson(), FirstStartAnswer.fromJson);

  /// Every repository the person's forge credentials on this machine reach, by instance and full name, each instance
  /// read through its adapter. An instance that cannot answer is named in refused, and the others still answer.
  ///
  /// A reading is kept for ten minutes. reading names the whole of it, and given again with another search it is
  /// searched without asking a forge; one no longer kept answers ForgeReadingGone, and the caller asks without it. When
  /// the rows do not fit one message, repositories holds the first and paged says how ForgeRepositoriesPage gives the
  /// rest.
  Future<ForgeRepositoriesAnswer> forgeRepositories(ForgeRepositoriesRequest request) =>
      _caller.once(ProjectsContract.name, 'ForgeRepositories', request.toJson(), ForgeRepositoriesAnswer.fromJson);

  /// The rest of a ForgeRepositories answer, page by page, in its order.
  Future<ForgeRepositoriesPageAnswer> forgeRepositoriesPage(ForgeRepositoriesPageRequest request) => _caller.once(
    ProjectsContract.name,
    'ForgeRepositoriesPage',
    request.toJson(),
    ForgeRepositoriesPageAnswer.fromJson,
  );

  /// Forgets what KeepSubtreeSource kept for one directory; forgotten is false when nothing was.
  Future<ForgetSubtreeSourceAnswer> forgetSubtreeSource(ForgetSubtreeSourceRequest request) =>
      _caller.once(ProjectsContract.name, 'ForgetSubtreeSource', request.toJson(), ForgetSubtreeSourceAnswer.fromJson);

  /// What a host offers, so a person can compare it with what they were told.
  ///
  /// Shown, never recorded: recording is TrustHostKey, which takes the fingerprint back. Accepting a host key on first
  /// use would be easier and is exactly what an interception looks like, so this machine refuses to decide it -
  /// attended or not, because a timer that learns a host at three in the morning has answered the question this refuses
  /// to answer.
  Future<HostKeysAnswer> hostKeys(HostKeysRequest request) =>
      _caller.once(ProjectsContract.name, 'HostKeys', request.toJson(), HostKeysAnswer.fromJson);

  /// Keeps where one subtree of a checkout comes from, on this machine and never in the repository: its address, its
  /// branch and, where the project's builds do not read it, its build source. Replaces what was kept for it. Answers
  /// the subtree as Subtrees then reads it.
  Future<KeepSubtreeSourceAnswer> keepSubtreeSource(KeepSubtreeSourceRequest request) =>
      _caller.once(ProjectsContract.name, 'KeepSubtreeSource', request.toJson(), KeepSubtreeSourceAnswer.fromJson);

  /// Takes a repository out of 'default' on the person's word, through the same removal RemoveFromDefault and 'porelo
  /// project default remove' make: its mirror, and anything waiting in it, stays, and this machine's deploy key for it
  /// is forgotten and answered in 'keys'. Refused with DefaultRepositoryInUse while a task of 'default' works on it,
  /// and with NoSuchDefaultRepository for a name 'default' does not have; either way nothing is removed.
  Future<LeaveDefaultAnswer> leaveDefault(LeaveDefaultRequest request) =>
      _caller.once(ProjectsContract.name, 'LeaveDefault', request.toJson(), LeaveDefaultAnswer.fromJson);

  /// The repositories of 'default' that a project of the organization names: the project that names the checkout's
  /// origin (or the address) and its key for the repository there. For a person to know: a start in such a checkout
  /// stays in 'default', and only one that names the project goes into it. Empty when the organization names none of
  /// them.
  Future<NamedDefaultRepositoriesAnswer> namedDefaultRepositories(NamedDefaultRepositoriesRequest request) =>
      _caller.once(
        ProjectsContract.name,
        'NamedDefaultRepositories',
        request.toJson(),
        NamedDefaultRepositoriesAnswer.fromJson,
      );

  /// The keys a project file may hold in each section, as this machine's Porelo knows them - for an editor built from
  /// what the machine would accept. 'sections' maps a section ("" is the top level; 'mail.peers.<peer>' and
  /// 'repositories.<repository>' stand for each named one) to its keys; 'open' names what Porelo does not check - the
  /// project's own names and each transport's settings. 'keys' describes every key in 'sections', so a form a person
  /// new to Porelo can fill is built from Porelo's own words.
  Future<ProjectFileSchemaAnswer> projectFileSchema(ProjectFileSchemaRequest request) =>
      _caller.once(ProjectsContract.name, 'ProjectFileSchema', request.toJson(), ProjectFileSchemaAnswer.fromJson);

  /// Asks every installed ecosystem adapter what it recognizes in a repository of 'default' and merges the answers into
  /// a project.yml draft, as 'porelo project init' does: one implementation, two renderings. Streamed: one reply per
  /// adapter as it answers, carrying 'adapter', then a last reply carrying 'proposal'; asked for no stream it is
  /// refused with StreamRequired. Nothing is written and nothing is recorded - TakeProposal records the person's
  /// answer. Only a repository of 'default' added from a checkout on this machine is read, as the person sees it; any
  /// other is refused with NotProposable and stays UNASKED. A credential is named by its id alone: no reply carries a
  /// value. An older daemon answers MethodNotFound, which a client reads as "this machine cannot propose".
  Stream<ProposeProjectAnswer> proposeProjectStream(ProposeProjectRequest request) =>
      _caller.stream(ProjectsContract.name, 'ProposeProject', request.toJson(), ProposeProjectAnswer.fromJson);

  /// The model a start on the project would run on for each provider this machine knows, when the start names none: the
  /// repository's porelo.yml's for that provider, else project.yml's (providers.<provider>.model), else the agent's own
  /// default. So New work shows it before starting. A file that does not read, or names a provider this machine does
  /// not know, is Failed, as Start refuses it.
  Future<ProviderModelsAnswer> providerModels(ProviderModelsRequest request) =>
      _caller.once(ProjectsContract.name, 'ProviderModels', request.toJson(), ProviderModelsAnswer.fromJson);

  /// Shows what nothing on this machine owns any more, and removes it with apply - what 'porelo prune' does. Orphaned
  /// means only: a project with no running task and no readable project file, with its mirrors, image, build context
  /// and stopped tasks; what is kept for a task whose container is gone; and images, build contexts, records and vault
  /// entries named after a project that exists nowhere. A running task and a placed project are never in it.
  ///
  /// What holds work nobody has looked at - a push nobody reviewed, a stopped task's workspace, a message waiting for a
  /// person - is in 'keeps', saying what in 'holds', and stays unless includingWork. Without apply nothing is removed
  /// and 'removes' is what would go.
  Future<PruneAnswer> prune(PruneRequest request) =>
      _caller.once(ProjectsContract.name, 'Prune', request.toJson(), PruneAnswer.fromJson);

  /// Brings the named directories up to their sources' branches with git subtree pull --squash, in the checkout on this
  /// machine. Each commit's message names the directory and the commit alone, never what the source's own commits say.
  /// On a stream one reply for each directory's change of state; without one, the last directory's end alone. A
  /// directory that fails leaves the checkout as it was before it, and the rest are still pulled.
  Future<PullSubtreesAnswer> pullSubtrees(PullSubtreesRequest request) =>
      _caller.once(ProjectsContract.name, 'PullSubtrees', request.toJson(), PullSubtreesAnswer.fromJson);

  /// As [pullSubtrees], each answer as it comes.
  Stream<PullSubtreesAnswer> pullSubtreesStream(PullSubtreesRequest request) =>
      _caller.stream(ProjectsContract.name, 'PullSubtrees', request.toJson(), PullSubtreesAnswer.fromJson);

  /// Takes a repository out of 'default'. Its mirror, and anything waiting in it, stays. 'removed' is false when
  /// 'default' has no repository of that name. This machine's deploy key for it is forgotten and answered in 'keys', as
  /// RemoveProject answers them, so it is removed at the forge too. The addresses kept for its subtrees are forgotten,
  /// those AddToDefault took over included; what is kept for the checkout they came from stays, unless that checkout is
  /// the repository's upstream itself.
  Future<RemoveFromDefaultAnswer> removeFromDefault(RemoveFromDefaultRequest request) =>
      _caller.once(ProjectsContract.name, 'RemoveFromDefault', request.toJson(), RemoveFromDefaultAnswer.fromJson);

  /// Removes a project of this machine alone: a file a person wrote, and what Porelo built for it.
  ///
  /// It deletes, so it refuses first: a mirror may hold pushes nobody has reviewed and tasks may still be up. A project
  /// of the organization and 'default' are refused with NotAllowed, and a name this machine does not list with
  /// NoSuchProject.
  Future<RemoveProjectAnswer> removeProject(RemoveProjectRequest request) =>
      _caller.once(ProjectsContract.name, 'RemoveProject', request.toJson(), RemoveProjectAnswer.fromJson);

  /// The branches of one repository, as its address answers git, with the person's credential for it and never through
  /// a forge's API. Exactly one of address and project with repository is given, else InvalidParameter. search, reading
  /// and paged as in ForgeRepositories. An empty repository answers no branches. Refused as UnknownHostKey and
  /// UpstreamUnreadable.
  Future<RepositoryBranchesAnswer> repositoryBranches(RepositoryBranchesRequest request) =>
      _caller.once(ProjectsContract.name, 'RepositoryBranches', request.toJson(), RepositoryBranchesAnswer.fromJson);

  /// The rest of a RepositoryBranches answer, page by page, in its order.
  Future<RepositoryBranchesPageAnswer> repositoryBranchesPage(RepositoryBranchesPageRequest request) => _caller.once(
    ProjectsContract.name,
    'RepositoryBranchesPage',
    request.toJson(),
    RepositoryBranchesPageAnswer.fromJson,
  );

  /// Restores a project's mirror from a bundle.
  ///
  /// Refuses when the mirror holds pushes nobody has reviewed, and names them. Those exist ONLY in the mirror - not on
  /// the upstream, not in a workspace, not in the bundle being restored - so overwriting one destroys the only copy.
  /// Same outcome name as DeleteProject and Stop, for the same situation.
  Future<RestoreBackupAnswer> restoreBackup(RestoreBackupRequest request) =>
      _caller.once(ProjectsContract.name, 'RestoreBackup', request.toJson(), RestoreBackupAnswer.fromJson);

  /// The subtrees of a checkout, from the git-subtree lines of its history, by directory, each with its address, its
  /// branch and whether it was squashed. Exactly one of checkout, a path on this machine, and project with repository
  /// is given, else InvalidParameter. Asks each address kept or made whether its branch moved, never one only
  /// suggested, whose movedWhy says so; writes nothing. submodules names the submodules at the checkout's HEAD, which
  /// refuse a start beside a subtree. origin is the checkout's own address without a credential, "" when it has none or
  /// when a credential in it cannot be told apart, and branch the one checked out, "" when none is.
  Future<SubtreesAnswer> subtrees(SubtreesRequest request) =>
      _caller.once(ProjectsContract.name, 'Subtrees', request.toJson(), SubtreesAnswer.fromJson);

  /// Measures one repository's distance from its upstream, now.
  ///
  /// Its own operation on purpose. The distance is otherwise measured on a timer and read from a record, because
  /// measuring reaches the network - and a listing that fetched would make the queue cost what a listing must not. So
  /// this cannot be a flag on a read; it is something somebody asked for.
  ///
  /// It goes through the same measurement the timer uses and writes the same record, so a triggered fetch and a timed
  /// one cannot disagree about how far behind a project is, and Projects shows whichever ran last without being told.
  Future<SyncUpstreamAnswer> syncUpstream(SyncUpstreamRequest request) =>
      _caller.once(ProjectsContract.name, 'SyncUpstream', request.toJson(), SyncUpstreamAnswer.fromJson);

  /// Brings the file of a project Project.carried names, as a start would. For a person's act, never for a list: it
  /// fetches once, and on a host replaces the person's forge token.
  ///
  /// A refusal is an answer: file is "", reason is the contract's word, and words say it to a person. On success reason
  /// and words are "". A name this machine does not carry for this person is reason "not-carried" and writes nothing.
  Future<TakeProjectAnswer> takeProject(TakeProjectRequest request) =>
      _caller.once(ProjectsContract.name, 'TakeProject', request.toJson(), TakeProjectAnswer.fromJson);

  /// Records the person's answer to a proposal for a repository of 'default': ASKED, whichever the choice, so no
  /// interface asks again. TOOLS and TOOLS_AND_DRAFT ask the adapters again and write the tools they found as the
  /// checkout's .porelo.yml, with a line in its .git/info/exclude so no tracked file changes, or for a repository added
  /// by address, read from its mirror's export, under $XDG_CONFIG_HOME/porelo/projects/default/<repository>/; nothing
  /// is written when they found none, and a .porelo.yml that is there is never written over (NotProposable, reason
  /// configured). TOOLS_AND_DRAFT also answers the project.yml draft, which the person files themselves. Nothing is
  /// recorded when any of it fails. Refused as ProposeProject is, and the repository then stays UNASKED.
  Future<TakeProposalAnswer> takeProposal(TakeProposalRequest request) =>
      _caller.once(ProjectsContract.name, 'TakeProposal', request.toJson(), TakeProposalAnswer.fromJson);

  /// Records ONE key for a host: the one a person confirmed.
  ///
  /// The fingerprint comes from them, not from here. The host is asked again and the key is recorded only if it still
  /// offers that one - which is what stops a key that arrived between being shown and being confirmed from being the
  /// one written down.
  Future<TrustHostKeyAnswer> trustHostKey(TrustHostKeyRequest request) =>
      _caller.once(ProjectsContract.name, 'TrustHostKey', request.toJson(), TrustHostKeyAnswer.fromJson);

  /// The same answer, again whenever it changes.
  ///
  /// Called without asking for a stream this answers once, exactly as Projects does, so a client that cannot stream is
  /// not locked out of the data.
  ///
  /// Asked for a stream it sends the whole list on every change and nothing in between. Unlike Watch there is no age to
  /// exclude: every field here is a count, a state or a recorded moment, and "behindMeasured" moving IS a change - the
  /// age an interface draws beside the number resets with it.
  ///
  /// Slower than Watch on purpose. A scan runs the container runtime and reads the gate's refs for every project, and
  /// what it answers changes on human timescales: a project created, a push arriving at the gate, an environment
  /// prepared. The one place where latency costs something real is Prompts, where a question expires; work waiting at
  /// the gate has no deadline.
  Future<WatchProjectsAnswer> watchProjects(WatchProjectsRequest request) =>
      _caller.once(ProjectsContract.name, 'WatchProjects', request.toJson(), WatchProjectsAnswer.fromJson);

  /// As [watchProjects], each answer as it comes.
  Stream<WatchProjectsAnswer> watchProjectsStream(WatchProjectsRequest request) =>
      _caller.stream(ProjectsContract.name, 'WatchProjects', request.toJson(), WatchProjectsAnswer.fromJson);
}

/// The answer of AddToDefault.
final class AddToDefaultAnswer {
  const AddToDefaultAnswer({required this.repository});

  factory AddToDefaultAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AddToDefaultAnswer(repository: members.required('repository', DefaultRepository.fromJson));
  }

  /// The entry, new or already there; never looked for by the address that was sent.
  final DefaultRepository repository;

  Map<String, Object?> toJson() => {'repository': repository.toJson()};

  @override
  String toString() => 'AddToDefaultAnswer(repository)';
}

/// The request of AddToDefault: exactly one of upstream and checkout; both or neither is InvalidParameter.
final class AddToDefaultRequest {
  const AddToDefaultRequest({this.upstream, this.name, this.checkout});

  factory AddToDefaultRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AddToDefaultRequest(
      upstream: members.optional('upstream', Members.text),
      name: members.optional('name', Members.text),
      checkout: members.optional('checkout', Members.text),
    );
  }

  /// An address its history comes from and its approved work goes to: ssh or https, or a path on this machine.
  final String? upstream;

  /// What to call it. Default: after its address.
  final String? name;

  /// A checkout on this machine to enter: an absolute path in it. The entry is the one a start in that checkout makes
  /// on the command line: source is CHECKOUT, upstream and checkout are the checkout's top folder, and remote is its
  /// origin without a credential, "" when it has none. What KeepSubtreeSource kept for its subtrees, or Porelo made it
  /// with, is then kept for the repository in 'default' too, so a start there does not ask for it again - also for an
  /// entry already there. A directory the entry has an address for stays as it is, and an address only suggested is
  /// never taken over. Refused, with nothing added or kept, as NoSuchCheckout when the path is in no checkout, and as
  /// InvalidParameter naming checkout when the checkout holds no commit yet. A call made before CanStart lets its
  /// answer count what is taken over.
  final String? checkout;

  Map<String, Object?> toJson() => {'upstream': ?upstream, 'name': ?name, 'checkout': ?checkout};

  @override
  String toString() => 'AddToDefaultRequest(upstream, name, checkout)';
}

/// The answer of AllowSettings.
final class AllowSettingsAnswer {
  const AllowSettingsAnswer({required this.outcome});

  factory AllowSettingsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AllowSettingsAnswer(outcome: members.required('outcome', Members.text));
  }

  final String outcome;

  Map<String, Object?> toJson() => {'outcome': outcome};

  @override
  String toString() => 'AllowSettingsAnswer(outcome)';
}

/// The request of AllowSettings.
final class AllowSettingsRequest {
  const AllowSettingsRequest({required this.repository, required this.hash, this.project});

  factory AllowSettingsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AllowSettingsRequest(
      repository: members.required('repository', Members.text),
      hash: members.required('hash', Members.text),
      project: members.optional('project', Members.text),
    );
  }

  final String repository;

  final String hash;

  final String? project;

  Map<String, Object?> toJson() => {'repository': repository, 'hash': hash, 'project': ?project};

  @override
  String toString() => 'AllowSettingsRequest(repository, hash, project)';
}

/// One backup of a repository's mirror.
final class Backup {
  const Backup({
    required this.taken,
    required this.bundle,
    required this.refs,
    required this.present,
    required this.bytes,
  });

  factory Backup.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Backup(
      taken: members.required('taken', Members.text),
      bundle: members.required('bundle', Members.text),
      refs: members.required('refs', Members.whole),
      present: members.required('present', Members.flag),
      bytes: members.required('bytes', Members.whole),
    );
  }

  /// When it was written, ISO-8601.
  final String taken;

  /// Absolute path on the daemon's machine.
  final String bundle;

  /// How many pushes were waiting for review when it was taken. What a restore would bring back.
  final int refs;

  /// Whether that file is still there. A record is not the bundle: the file can be moved, deleted or replaced
  /// afterwards and nothing here would know, so an absent one is shown rather than quietly dropped - somebody moved it,
  /// and that is worth seeing.
  final bool present;

  /// Its size now, or 0 when it is gone. Not what it was when taken: this is read from disk, and claiming a size for a
  /// file that is not there would be inventing one.
  final int bytes;

  Map<String, Object?> toJson() => {'taken': taken, 'bundle': bundle, 'refs': refs, 'present': present, 'bytes': bytes};

  @override
  String toString() => 'Backup(taken, bundle, refs, present, bytes)';
}

/// The answer of Backups.
final class BackupsAnswer {
  const BackupsAnswer({required this.backups});

  factory BackupsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return BackupsAnswer(backups: members.required('backups', Members.listOf(Backup.fromJson)));
  }

  final List<Backup> backups;

  Map<String, Object?> toJson() => {
    'backups': [for (final e1 in backups) e1.toJson()],
  };

  @override
  String toString() => 'BackupsAnswer(backups)';
}

/// The request of Backups.
final class BackupsRequest {
  const BackupsRequest({required this.project, this.repository});

  factory BackupsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return BackupsRequest(
      project: members.required('project', Members.text),
      repository: members.optional('repository', Members.text),
    );
  }

  /// Project NAME, as Projects.name gives it.
  final String project;

  /// Which of the project's repositories the backups are of. Default: the project's own.
  ///
  /// A bundle belongs to ONE repository's mirror. Asking without this and restoring what comes back into a different
  /// repository would write one history over another's.
  final String? repository;

  Map<String, Object?> toJson() => {'project': project, 'repository': ?repository};

  @override
  String toString() => 'BackupsRequest(project, repository)';
}

/// One branch and the commit it names.
final class BranchRow {
  const BranchRow({required this.name, required this.commit});

  factory BranchRow.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return BranchRow(name: members.required('name', Members.text), commit: members.required('commit', Members.text));
  }

  final String name;

  final String commit;

  Map<String, Object?> toJson() => {'name': name, 'commit': commit};

  @override
  String toString() => 'BranchRow(name, commit)';
}

/// The answer of CheckProjectFile.
final class CheckProjectFileAnswer {
  const CheckProjectFileAnswer({required this.refused, required this.refusedHere, required this.warnings});

  factory CheckProjectFileAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CheckProjectFileAnswer(
      refused: members.required('refused', Members.listOf(Members.text)),
      refusedHere: members.required('refusedHere', Members.listOf(Members.text)),
      warnings: members.required('warnings', Members.listOf(Members.text)),
    );
  }

  final List<String> refused;

  final List<String> refusedHere;

  final List<String> warnings;

  Map<String, Object?> toJson() => {'refused': refused, 'refusedHere': refusedHere, 'warnings': warnings};

  @override
  String toString() => 'CheckProjectFileAnswer(refused, refusedHere, warnings)';
}

/// The request of CheckProjectFile.
final class CheckProjectFileRequest {
  const CheckProjectFileRequest({required this.text});

  factory CheckProjectFileRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CheckProjectFileRequest(text: members.required('text', Members.text));
  }

  final String text;

  Map<String, Object?> toJson() => {'text': text};

  @override
  String toString() => 'CheckProjectFileRequest(text)';
}

/// The answer of Clear.
final class ClearAnswer {
  const ClearAnswer({required this.items, required this.keys, required this.signer, required this.refused});

  factory ClearAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ClearAnswer(
      items: members.required('items', Members.listOf(ClearedItem.fromJson)),
      keys: members.required('keys', Members.listOf(MachineDeployKey.fromJson)),
      signer: members.required('signer', Members.text),
      refused: members.required('refused', Members.flag),
    );
  }

  /// Each thing, in the order it was handled.
  final List<ClearedItem> items;

  /// The deploy keys this machine had at forges, for a person to remove there by title and fingerprint.
  final List<MachineDeployKey> keys;

  /// This machine's machine-signers line, for a person to take out of each project that lists it; "" when it has no
  /// message key.
  final String signer;

  /// Whether it stopped before removing anything: work nobody reviewed, or a running task. force clears it.
  final bool refused;

  Map<String, Object?> toJson() => {
    'items': [for (final e1 in items) e1.toJson()],
    'keys': [for (final e1 in keys) e1.toJson()],
    'signer': signer,
    'refused': refused,
  };

  @override
  String toString() => 'ClearAnswer(items, keys, signer, refused)';
}

/// The request of Clear.
final class ClearRequest {
  const ClearRequest({this.project, this.dryRun, this.force});

  factory ClearRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ClearRequest(
      project: members.optional('project', Members.text),
      dryRun: members.optional('dryRun', Members.flag),
      force: members.optional('force', Members.flag),
    );
  }

  /// The project, or empty for the whole account.
  final String? project;

  /// Says what would go, and removes nothing.
  final bool? dryRun;

  /// Clears work nobody reviewed and running tasks too. That work is destroyed.
  final bool? force;

  Map<String, Object?> toJson() => {'project': ?project, 'dryRun': ?dryRun, 'force': ?force};

  @override
  String toString() => 'ClearRequest(project, dryRun, force)';
}

/// The answer of ConfirmFirstStart.
final class ConfirmFirstStartAnswer {
  const ConfirmFirstStartAnswer({required this.project});

  factory ConfirmFirstStartAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ConfirmFirstStartAnswer(project: members.required('project', Members.text));
  }

  final String project;

  Map<String, Object?> toJson() => {'project': project};

  @override
  String toString() => 'ConfirmFirstStartAnswer(project)';
}

/// The request of ConfirmFirstStart.
final class ConfirmFirstStartRequest {
  const ConfirmFirstStartRequest({required this.checkout, required this.hash, this.proxy});

  factory ConfirmFirstStartRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ConfirmFirstStartRequest(
      checkout: members.required('checkout', Members.text),
      hash: members.required('hash', Members.text),
      proxy: members.optional('proxy', Members.mapOf(Members.text)),
    );
  }

  final String checkout;

  final String hash;

  final Map<String, String>? proxy;

  Map<String, Object?> toJson() => {'checkout': checkout, 'hash': hash, 'proxy': ?proxy};

  @override
  String toString() => 'ConfirmFirstStartRequest(checkout, hash, proxy)';
}

/// The answer of DefaultRepositories.
final class DefaultRepositoriesAnswer {
  const DefaultRepositoriesAnswer({required this.repositories});

  factory DefaultRepositoriesAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DefaultRepositoriesAnswer(
      repositories: members.required('repositories', Members.listOf(DefaultRepository.fromJson)),
    );
  }

  final List<DefaultRepository> repositories;

  Map<String, Object?> toJson() => {
    'repositories': [for (final e1 in repositories) e1.toJson()],
  };

  @override
  String toString() => 'DefaultRepositoriesAnswer(repositories)';
}

/// The request of DefaultRepositories.
final class DefaultRepositoriesRequest {
  const DefaultRepositoriesRequest();

  factory DefaultRepositoriesRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const DefaultRepositoriesRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'DefaultRepositoriesRequest()';
}

/// One repository of 'default'.
final class DefaultRepository {
  const DefaultRepository({
    required this.name,
    required this.upstream,
    required this.checkout,
    required this.source,
    required this.remote,
    required this.claimedBy,
    required this.proposal,
  });

  factory DefaultRepository.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DefaultRepository(
      name: members.required('name', Members.text),
      upstream: members.required('upstream', Members.text),
      checkout: members.required('checkout', Members.text),
      source: members.required('source', Members.text),
      remote: members.required('remote', Members.text),
      claimedBy: members.required('claimedBy', Members.text),
      proposal: members.required('proposal', Members.text),
    );
  }

  /// What Start's 'repository' takes.
  final String name;

  /// Where its approved work goes.
  final String upstream;

  /// The checkout on this machine it was added from, whose own files give its settings; "" when it was added by
  /// address.
  final String checkout;

  /// Where its history comes from and its approved work goes, one place both ways: CHECKOUT (the checkout it was
  /// started in, whose remote the person pulls and pushes themselves; upstream is then that checkout's path) or REMOTE
  /// (an address). The entry an online task from a checkout works on is REMOTE too: upstream is then the central
  /// address, and checkout still names the checkout whose own files give its settings.
  final String source;

  /// The checkout's origin when it was added from one, shown only and never reached; else the address.
  final String remote;

  /// The placed project that names the same repository, or "". It changes nothing here: a task goes into that project
  /// only when its start names it.
  final String claimedBy;

  /// Whether a proposal is still to be offered for it: UNASKED (never answered), ASKED (TakeProposal took the person's
  /// answer, whichever it was) or CONFIGURED (a porelo.yml or .porelo.yml in its checkout, or a project of the
  /// organization naming it). CONFIGURED is worked out from what is there each time it is asked, never recorded, so no
  /// client derives whether to ask. An older daemon sends no such field.
  final String proposal;

  Map<String, Object?> toJson() => {
    'name': name,
    'upstream': upstream,
    'checkout': checkout,
    'source': source,
    'remote': remote,
    'claimedBy': claimedBy,
    'proposal': proposal,
  };

  @override
  String toString() => 'DefaultRepository(name, upstream, checkout, source, remote, claimedBy, proposal)';
}

/// The answer of DeleteBackup.
final class DeleteBackupAnswer {
  const DeleteBackupAnswer({
    required this.outcome,
    required this.fileRemoved,
    required this.refs,
    required this.detail,
  });

  factory DeleteBackupAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DeleteBackupAnswer(
      outcome: members.required('outcome', Members.text),
      fileRemoved: members.required('fileRemoved', Members.flag),
      refs: members.required('refs', Members.whole),
      detail: members.required('detail', Members.text),
    );
  }

  /// DELETED, PREVIEWED, NO_SUCH_BACKUP or FAILED.
  final String outcome;

  /// Whether the file itself was there to remove. False with DELETED means the record was cleared for a bundle somebody
  /// had already moved - which is a tidy-up, not a loss.
  final bool fileRemoved;

  /// How many pushes it held, from the record. What a person is giving up.
  final int refs;

  final String detail;

  Map<String, Object?> toJson() => {'outcome': outcome, 'fileRemoved': fileRemoved, 'refs': refs, 'detail': detail};

  @override
  String toString() => 'DeleteBackupAnswer(outcome, fileRemoved, refs, detail)';
}

/// The request of DeleteBackup.
final class DeleteBackupRequest {
  const DeleteBackupRequest({required this.project, required this.bundle, this.dryRun});

  factory DeleteBackupRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DeleteBackupRequest(
      project: members.required('project', Members.text),
      bundle: members.required('bundle', Members.text),
      dryRun: members.optional('dryRun', Members.flag),
    );
  }

  /// Project NAME, as Projects.name gives it.
  final String project;

  /// Absolute path, exactly as Backups reported it.
  final String bundle;

  /// Reports what would go, having removed nothing.
  final bool? dryRun;

  Map<String, Object?> toJson() => {'project': project, 'bundle': bundle, 'dryRun': ?dryRun};

  @override
  String toString() => 'DeleteBackupRequest(project, bundle, dryRun)';
}

/// The known words; a later version may add one.
abstract final class DeleteOutcome {
  static const deleted = 'DELETED';
  static const previewed = 'PREVIEWED';
  static const holdsWork = 'HOLDS_WORK';
  static const tasksRunning = 'TASKS_RUNNING';
  static const noSuchProject = 'NO_SUCH_PROJECT';
  static const failed = 'FAILED';

  static const values = [deleted, previewed, holdsWork, tasksRunning, noSuchProject, failed];
}

/// The answer of DeployKey.
final class DeployKeyAnswer {
  const DeployKeyAnswer({required this.key});

  factory DeployKeyAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DeployKeyAnswer(key: members.required('key', MachineDeployKey.fromJson));
  }

  final MachineDeployKey key;

  Map<String, Object?> toJson() => {'key': key.toJson()};

  @override
  String toString() => 'DeployKeyAnswer(key)';
}

/// The request of DeployKey.
final class DeployKeyRequest {
  const DeployKeyRequest({required this.project, this.repository, this.readOnly, this.new_, this.upstream});

  factory DeployKeyRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DeployKeyRequest(
      project: members.required('project', Members.text),
      repository: members.optional('repository', Members.text),
      readOnly: members.optional('readOnly', Members.flag),
      new_: members.optional('new', Members.flag),
      upstream: members.optional('upstream', Members.text),
    );
  }

  final String project;

  /// Default: the project's own.
  final String? repository;

  /// Retained for compatibility; ignored.
  final bool? readOnly;

  /// Retained for compatibility; ignored.
  final bool? new_;

  /// The repository's address, used to name its host when the project is unknown.
  final String? upstream;

  Map<String, Object?> toJson() => {
    'project': project,
    'repository': ?repository,
    'readOnly': ?readOnly,
    'new': ?new_,
    'upstream': ?upstream,
  };

  @override
  String toString() => 'DeployKeyRequest(project, repository, readOnly, new, upstream)';
}

/// A key two adapters gave different values for.
final class Disagreement {
  const Disagreement({required this.key, required this.values});

  factory Disagreement.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Disagreement(
      key: members.required('key', Members.text),
      values: members.required('values', Members.listOf(ProposedValue.fromJson)),
    );
  }

  final String key;

  /// Every value given for it, with its adapter.
  final List<ProposedValue> values;

  Map<String, Object?> toJson() => {
    'key': key,
    'values': [for (final e1 in values) e1.toJson()],
  };

  @override
  String toString() => 'Disagreement(key, values)';
}

/// A package, a tool or another setting a first start found, and the file it was read from. Where something is set and
/// could not be read without running something, value starts with "unknown: " and says why.
final class Finding {
  const Finding({required this.what, required this.value, required this.source, required this.note});

  factory Finding.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Finding(
      what: members.required('what', Members.text),
      value: members.required('value', Members.text),
      source: members.required('source', Members.text),
      note: members.required('note', Members.text),
    );
  }

  final String what;

  final String value;

  final String source;

  final String note;

  Map<String, Object?> toJson() => {'what': what, 'value': value, 'source': source, 'note': note};

  @override
  String toString() => 'Finding(what, value, source, note)';
}

/// The answer of FirstStart.
final class FirstStartAnswer {
  const FirstStartAnswer({
    required this.outcome,
    required this.found,
    required this.hosts,
    required this.marked,
    required this.file,
    required this.fileName,
    required this.project,
    required this.hash,
    required this.notes,
    required this.kinds,
    required this.tools,
    required this.failures,
  });

  factory FirstStartAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return FirstStartAnswer(
      outcome: members.required('outcome', Members.text),
      found: members.required('found', Members.listOf(Finding.fromJson)),
      hosts: members.required('hosts', Members.listOf(Members.text)),
      marked: members.required('marked', Members.listOf(Members.text)),
      file: members.required('file', Members.text),
      fileName: members.required('fileName', Members.text),
      project: members.required('project', Members.text),
      hash: members.required('hash', Members.text),
      notes: members.required('notes', Members.listOf(Members.text)),
      kinds: members.required('kinds', Members.listOf(ProjectKind.fromJson)),
      tools: members.required('tools', Members.listOf(FirstStartTool.fromJson)),
      failures: members.required('failures', Members.listOf(Members.text)),
    );
  }

  final String outcome;

  final List<Finding> found;

  final List<String> hosts;

  final List<String> marked;

  final String file;

  final String fileName;

  final String project;

  final String hash;

  final List<String> notes;

  /// The kinds of project recognized, each key once, in the order the adapters are asked; empty when none was.
  final List<ProjectKind> kinds;

  /// Every adapter's tools in that order. Those equal in key, version and failure are one entry, with the asks of all.
  final List<FirstStartTool> tools;

  /// What went wrong and belongs to no tool, for a person to read, for any outcome: an adapter that is not used, failed
  /// or could not read, a lookup that failed, a file that could not be read, a value that is not taken.
  final List<String> failures;

  Map<String, Object?> toJson() => {
    'outcome': outcome,
    'found': [for (final e1 in found) e1.toJson()],
    'hosts': hosts,
    'marked': marked,
    'file': file,
    'fileName': fileName,
    'project': project,
    'hash': hash,
    'notes': notes,
    'kinds': [for (final e1 in kinds) e1.toJson()],
    'tools': [for (final e1 in tools) e1.toJson()],
    'failures': failures,
  };

  @override
  String toString() =>
      'FirstStartAnswer(outcome, found, hosts, marked, file, fileName, project, hash, notes, kinds, tools, failures)';
}

/// One place that asks for a tool, and what it asks.
final class FirstStartAsk {
  const FirstStartAsk({required this.value, required this.source});

  factory FirstStartAsk.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return FirstStartAsk(
      value: members.required('value', Members.text),
      source: members.required('source', Members.text),
    );
  }

  /// The version or range the place asks for.
  final String value;

  /// Where, as in Finding.
  final String source;

  Map<String, Object?> toJson() => {'value': value, 'source': source};

  @override
  String toString() => 'FirstStartAsk(value, source)';
}

/// The request of FirstStart.
final class FirstStartRequest {
  const FirstStartRequest({required this.checkout, this.proxy});

  factory FirstStartRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return FirstStartRequest(
      checkout: members.required('checkout', Members.text),
      proxy: members.optional('proxy', Members.mapOf(Members.text)),
    );
  }

  final String checkout;

  final Map<String, String>? proxy;

  Map<String, Object?> toJson() => {'checkout': checkout, 'proxy': ?proxy};

  @override
  String toString() => 'FirstStartRequest(checkout, proxy)';
}

/// A tool the project needs in a task. failure alone says whether something is wrong, and version alone which version
/// the task gets; an unknown version is no failure by itself. Without a failure the tool is there as asked, set up or
/// fetched by the project's own wrapper: with a version that one, without one in a version nobody chose and nothing
/// asked for, as the npm inside Node's archive. With a failure and a version it is there, otherwise than asked. With a
/// failure and no version it is not there, or may not be what was asked; the text says which.
final class FirstStartTool {
  const FirstStartTool({required this.key, required this.name, this.version, this.failure, required this.asks});

  factory FirstStartTool.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return FirstStartTool(
      key: members.required('key', Members.text),
      name: members.required('name', Members.text),
      version: members.optional('version', Members.text),
      failure: members.optional('failure', Members.text),
      asks: members.required('asks', Members.listOf(FirstStartAsk.fromJson)),
    );
  }

  /// For programs, an open list of words, as the contract Ecosystem's Tool has it.
  ///
  /// One of [FirstStartToolKey], or a word this code does not know.
  final String key;

  /// For a person: "Node".
  final String name;

  /// The version a task gets, as a person calls it: "25" for Java, "26.15.1" for Node. Absent when none is known.
  final String? version;

  /// Why it is not set up, or why what was asked may not be met, for a person to read. Absent when nothing is wrong.
  final String? failure;

  /// What the project asks of it, one entry for each place that asks; empty when none does.
  final List<FirstStartAsk> asks;

  Map<String, Object?> toJson() => {
    'key': key,
    'name': name,
    'version': ?version,
    'failure': ?failure,
    'asks': [for (final e1 in asks) e1.toJson()],
  };

  @override
  String toString() => 'FirstStartTool(key, name, version, failure, asks)';
}

/// The known words; a later version may add one.
abstract final class FirstStartToolKey {
  static const node = 'node';
  static const npm = 'npm';
  static const pnpm = 'pnpm';
  static const yarn = 'yarn';
  static const nub = 'nub';
  static const bun = 'bun';
  static const packageManager = 'package-manager';
  static const java = 'java';
  static const graalvm = 'graalvm';
  static const maven = 'maven';
  static const shfmt = 'shfmt';
  static const gradle = 'gradle';
  static const python = 'python';
  static const uv = 'uv';
  static const flutter = 'flutter';
  static const dart = 'dart';

  static const values = [
    node,
    npm,
    pnpm,
    yarn,
    nub,
    bun,
    packageManager,
    java,
    graalvm,
    maven,
    shfmt,
    gradle,
    python,
    uv,
    flutter,
    dart,
  ];
}

/// How much of an answer there is when its reply holds only the first rows.
final class ForgePaged {
  const ForgePaged({required this.reading, required this.total, required this.next});

  factory ForgePaged.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ForgePaged(
      reading: members.required('reading', Members.text),
      total: members.required('total', Members.whole),
      next: members.required('next', Members.whole),
    );
  }

  /// What the Page call takes: these rows, a search already applied. Not the answer's own reading.
  final String reading;

  final int total;

  /// Where the next page starts, as the Page call's from.
  final int next;

  Map<String, Object?> toJson() => {'reading': reading, 'total': total, 'next': next};

  @override
  String toString() => 'ForgePaged(reading, total, next)';
}

/// An instance that could not answer, and why.
final class ForgeRefusal {
  const ForgeRefusal({required this.instance, required this.reason, required this.detail, this.missing});

  factory ForgeRefusal.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ForgeRefusal(
      instance: members.required('instance', Members.text),
      reason: members.required('reason', Members.text),
      detail: members.required('detail', Members.text),
      missing: members.optional('missing', MissingCredential.fromJson),
    );
  }

  final String instance;

  /// no-credential, vault-locked, credential-refused (renew it), not-supported (its adapter lists no repositories),
  /// rate-limited, unreachable, forge-answer (it could not be read) or bounds (more than 100 pages, never cut short).
  /// Show an unknown one by detail.
  final String reason;

  final String detail;

  /// With no-credential.
  final MissingCredential? missing;

  Map<String, Object?> toJson() => {
    'instance': instance,
    'reason': reason,
    'detail': detail,
    'missing': ?missing?.toJson(),
  };

  @override
  String toString() => 'ForgeRefusal(instance, reason, detail, missing)';
}

/// The answer of ForgeRepositories.
final class ForgeRepositoriesAnswer {
  const ForgeRepositoriesAnswer({required this.repositories, required this.refused, required this.reading, this.paged});

  factory ForgeRepositoriesAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ForgeRepositoriesAnswer(
      repositories: members.required('repositories', Members.listOf(ForgeRepository.fromJson)),
      refused: members.required('refused', Members.listOf(ForgeRefusal.fromJson)),
      reading: members.required('reading', Members.text),
      paged: members.optional('paged', ForgePaged.fromJson),
    );
  }

  final List<ForgeRepository> repositories;

  final List<ForgeRefusal> refused;

  final String reading;

  final ForgePaged? paged;

  Map<String, Object?> toJson() => {
    'repositories': [for (final e1 in repositories) e1.toJson()],
    'refused': [for (final e1 in refused) e1.toJson()],
    'reading': reading,
    'paged': ?paged?.toJson(),
  };

  @override
  String toString() => 'ForgeRepositoriesAnswer(repositories, refused, reading, paged)';
}

/// The answer of ForgeRepositoriesPage.
final class ForgeRepositoriesPageAnswer {
  const ForgeRepositoriesPageAnswer({required this.repositories, this.next});

  factory ForgeRepositoriesPageAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ForgeRepositoriesPageAnswer(
      repositories: members.required('repositories', Members.listOf(ForgeRepository.fromJson)),
      next: members.optional('next', Members.whole),
    );
  }

  final List<ForgeRepository> repositories;

  final int? next;

  Map<String, Object?> toJson() => {
    'repositories': [for (final e1 in repositories) e1.toJson()],
    'next': ?next,
  };

  @override
  String toString() => 'ForgeRepositoriesPageAnswer(repositories, next)';
}

/// The request of ForgeRepositoriesPage.
final class ForgeRepositoriesPageRequest {
  const ForgeRepositoriesPageRequest({required this.reading, required this.from});

  factory ForgeRepositoriesPageRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ForgeRepositoriesPageRequest(
      reading: members.required('reading', Members.text),
      from: members.required('from', Members.whole),
    );
  }

  final String reading;

  final int from;

  Map<String, Object?> toJson() => {'reading': reading, 'from': from};

  @override
  String toString() => 'ForgeRepositoriesPageRequest(reading, from)';
}

/// The request of ForgeRepositories.
final class ForgeRepositoriesRequest {
  const ForgeRepositoriesRequest({this.instance, this.search, this.reading});

  factory ForgeRepositoriesRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ForgeRepositoriesRequest(
      instance: members.optional('instance', Members.text),
      search: members.optional('search', Members.text),
      reading: members.optional('reading', Members.text),
    );
  }

  /// One instance alone, as AdapterInstance.address spells it. Ignored with reading.
  final String? instance;

  /// Keeps the repositories whose full name holds it, case ignored.
  final String? search;

  final String? reading;

  Map<String, Object?> toJson() => {'instance': ?instance, 'search': ?search, 'reading': ?reading};

  @override
  String toString() => 'ForgeRepositoriesRequest(instance, search, reading)';
}

/// One repository a forge credential of the person reaches.
final class ForgeRepository {
  const ForgeRepository({
    required this.instance,
    required this.adapter,
    required this.fullName,
    required this.https,
    this.ssh,
    this.defaultBranch,
    required this.private,
    this.push,
  });

  factory ForgeRepository.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ForgeRepository(
      instance: members.required('instance', Members.text),
      adapter: members.required('adapter', Members.text),
      fullName: members.required('fullName', Members.text),
      https: members.required('https', Members.text),
      ssh: members.optional('ssh', Members.text),
      defaultBranch: members.optional('defaultBranch', Members.text),
      private: members.required('private', Members.flag),
      push: members.optional('push', Members.flag),
    );
  }

  /// As AdapterInstance.address spells it, and the adapter that read it.
  final String instance;

  final String adapter;

  /// Owner and name, as the forge spells them.
  final String fullName;

  /// What ChosenSource.address takes; ssh absent where the forge gives none.
  final String https;

  final String? ssh;

  /// Absent where the forge says the repository is empty. One that is present need not exist: RepositoryBranches
  /// answering no branches is what shows an empty repository.
  final String? defaultBranch;

  final bool private;

  /// Whether the credential may push there; absent where the forge did not say.
  final bool? push;

  Map<String, Object?> toJson() => {
    'instance': instance,
    'adapter': adapter,
    'fullName': fullName,
    'https': https,
    'ssh': ?ssh,
    'defaultBranch': ?defaultBranch,
    'private': private,
    'push': ?push,
  };

  @override
  String toString() => 'ForgeRepository(instance, adapter, fullName, https, ssh, defaultBranch, private, push)';
}

/// The answer of ForgetSubtreeSource.
final class ForgetSubtreeSourceAnswer {
  const ForgetSubtreeSourceAnswer({required this.forgotten});

  factory ForgetSubtreeSourceAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ForgetSubtreeSourceAnswer(forgotten: members.required('forgotten', Members.flag));
  }

  final bool forgotten;

  Map<String, Object?> toJson() => {'forgotten': forgotten};

  @override
  String toString() => 'ForgetSubtreeSourceAnswer(forgotten)';
}

/// The request of ForgetSubtreeSource.
final class ForgetSubtreeSourceRequest {
  const ForgetSubtreeSourceRequest({this.checkout, this.project, this.repository, required this.directory});

  factory ForgetSubtreeSourceRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ForgetSubtreeSourceRequest(
      checkout: members.optional('checkout', Members.text),
      project: members.optional('project', Members.text),
      repository: members.optional('repository', Members.text),
      directory: members.required('directory', Members.text),
    );
  }

  final String? checkout;

  final String? project;

  final String? repository;

  final String directory;

  Map<String, Object?> toJson() => {
    'checkout': ?checkout,
    'project': ?project,
    'repository': ?repository,
    'directory': directory,
  };

  @override
  String toString() => 'ForgetSubtreeSourceRequest(checkout, project, repository, directory)';
}

/// The answer of HostKeys.
final class HostKeysAnswer {
  const HostKeysAnswer({required this.host, required this.known, required this.keys});

  factory HostKeysAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostKeysAnswer(
      host: members.required('host', Members.text),
      known: members.required('known', Members.flag),
      keys: members.required('keys', Members.listOf(HostKey.fromJson)),
    );
  }

  final String host;

  /// Whether this machine already remembers a key for it.
  final bool known;

  final List<HostKey> keys;

  Map<String, Object?> toJson() => {
    'host': host,
    'known': known,
    'keys': [for (final e1 in keys) e1.toJson()],
  };

  @override
  String toString() => 'HostKeysAnswer(host, known, keys)';
}

/// The request of HostKeys.
final class HostKeysRequest {
  const HostKeysRequest({required this.host});

  factory HostKeysRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostKeysRequest(host: members.required('host', Members.text));
  }

  /// The host on its port, as a person types it: 'forge.example.org', and off port 22 'forge.example.org:7999' or
  /// '[2001:db8::1]:7999' - ssh remembers a host on another port as another host. A port of 22 written out is the same
  /// as none. Answered in that form.
  final String host;

  Map<String, Object?> toJson() => {'host': host};

  @override
  String toString() => 'HostKeysRequest(host)';
}

/// The answer of KeepSubtreeSource.
final class KeepSubtreeSourceAnswer {
  const KeepSubtreeSourceAnswer({required this.subtree});

  factory KeepSubtreeSourceAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return KeepSubtreeSourceAnswer(subtree: members.required('subtree', Subtree.fromJson));
  }

  final Subtree subtree;

  Map<String, Object?> toJson() => {'subtree': subtree.toJson()};

  @override
  String toString() => 'KeepSubtreeSourceAnswer(subtree)';
}

/// The request of KeepSubtreeSource.
final class KeepSubtreeSourceRequest {
  const KeepSubtreeSourceRequest({
    this.checkout,
    this.project,
    this.repository,
    required this.directory,
    required this.address,
    this.branch,
    this.build,
  });

  factory KeepSubtreeSourceRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return KeepSubtreeSourceRequest(
      checkout: members.optional('checkout', Members.text),
      project: members.optional('project', Members.text),
      repository: members.optional('repository', Members.text),
      directory: members.required('directory', Members.text),
      address: members.required('address', Members.text),
      branch: members.optional('branch', Members.text),
      build: members.optional('build', SourceBuild.fromJson),
    );
  }

  final String? checkout;

  final String? project;

  final String? repository;

  final String directory;

  /// Read with the person's credential for its own host; refused as NotThatSource unless it holds the subtree's split
  /// commit.
  final String address;

  /// Absent: the address's default branch.
  final String? branch;

  final SourceBuild? build;

  Map<String, Object?> toJson() => {
    'checkout': ?checkout,
    'project': ?project,
    'repository': ?repository,
    'directory': directory,
    'address': address,
    'branch': ?branch,
    'build': ?build?.toJson(),
  };

  @override
  String toString() => 'KeepSubtreeSourceRequest(checkout, project, repository, directory, address, branch, build)';
}

/// The answer of LeaveDefault.
final class LeaveDefaultAnswer {
  const LeaveDefaultAnswer({required this.removed, required this.keys});

  factory LeaveDefaultAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LeaveDefaultAnswer(
      removed: members.required('removed', DefaultRepository.fromJson),
      keys: members.required('keys', Members.listOf(MachineDeployKey.fromJson)),
    );
  }

  final DefaultRepository removed;

  final List<MachineDeployKey> keys;

  Map<String, Object?> toJson() => {
    'removed': removed.toJson(),
    'keys': [for (final e1 in keys) e1.toJson()],
  };

  @override
  String toString() => 'LeaveDefaultAnswer(removed, keys)';
}

/// The request of LeaveDefault.
final class LeaveDefaultRequest {
  const LeaveDefaultRequest({required this.name});

  factory LeaveDefaultRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LeaveDefaultRequest(name: members.required('name', Members.text));
  }

  /// The repository's name in 'default', as NamedDefaultRepositories gives it.
  final String name;

  Map<String, Object?> toJson() => {'name': name};

  @override
  String toString() => 'LeaveDefaultRequest(name)';
}

/// This machine's message key, as a project's machine-signers names it.
final class MachineKey {
  const MachineKey({required this.principal, required this.key, required this.line, required this.fingerprint});

  factory MachineKey.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MachineKey(
      principal: members.required('principal', Members.text),
      key: members.required('key', Members.text),
      line: members.required('line', Members.text),
      fingerprint: members.required('fingerprint', Members.text),
    );
  }

  /// 'porelo@<host>'.
  final String principal;

  /// 'ssh-ed25519 AAAA...'.
  final String key;

  /// The machine-signers line: principal and key.
  final String line;

  final String fingerprint;

  Map<String, Object?> toJson() => {'principal': principal, 'key': key, 'line': line, 'fingerprint': fingerprint};

  @override
  String toString() => 'MachineKey(principal, key, line, fingerprint)';
}

/// The answer of NamedDefaultRepositories.
final class NamedDefaultRepositoriesAnswer {
  const NamedDefaultRepositoriesAnswer({required this.repositories});

  factory NamedDefaultRepositoriesAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return NamedDefaultRepositoriesAnswer(
      repositories: members.required('repositories', Members.listOf(NamedDefaultRepository.fromJson)),
    );
  }

  final List<NamedDefaultRepository> repositories;

  Map<String, Object?> toJson() => {
    'repositories': [for (final e1 in repositories) e1.toJson()],
  };

  @override
  String toString() => 'NamedDefaultRepositoriesAnswer(repositories)';
}

/// The request of NamedDefaultRepositories.
final class NamedDefaultRepositoriesRequest {
  const NamedDefaultRepositoriesRequest();

  factory NamedDefaultRepositoriesRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const NamedDefaultRepositoriesRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'NamedDefaultRepositoriesRequest()';
}

/// A repository of 'default' that a project of the organization names.
final class NamedDefaultRepository {
  const NamedDefaultRepository({
    required this.name,
    required this.upstream,
    required this.project,
    required this.projectRepository,
    required this.removal,
  });

  factory NamedDefaultRepository.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return NamedDefaultRepository(
      name: members.required('name', Members.text),
      upstream: members.required('upstream', Members.text),
      project: members.required('project', Members.text),
      projectRepository: members.required('projectRepository', Members.text),
      removal: members.required('removal', Members.text),
    );
  }

  /// Its name in 'default', what LeaveDefault takes.
  final String name;

  /// Where its history comes from and its approved work goes in 'default'.
  final String upstream;

  /// The organization's project that names it.
  final String project;

  /// The repository's key in that project, what Start's 'repository' takes there.
  final String projectRepository;

  /// The command that takes it out of 'default' at a terminal.
  final String removal;

  Map<String, Object?> toJson() => {
    'name': name,
    'upstream': upstream,
    'project': project,
    'projectRepository': projectRepository,
    'removal': removal,
  };

  @override
  String toString() => 'NamedDefaultRepository(name, upstream, project, projectRepository, removal)';
}

/// Something wrong with one answer.
final class Problem {
  const Problem({required this.field, required this.what, required this.fatal});

  factory Problem.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Problem(
      field: members.required('field', Members.text),
      what: members.required('what', Members.text),
      fatal: members.required('fatal', Members.flag),
    );
  }

  /// Which answer, named as the call named it.
  final String field;

  final String what;

  /// Whether it stops the project being created. A non-fatal one is worth showing and not worth blocking on - a base
  /// image that is not on the machine yet will simply be pulled.
  final bool fatal;

  Map<String, Object?> toJson() => {'field': field, 'what': what, 'fatal': fatal};

  @override
  String toString() => 'Problem(field, what, fatal)';
}

/// One key a project file may hold, described.
final class ProjectFileKey {
  const ProjectFileKey({
    required this.section,
    required this.name,
    required this.describe,
    required this.type,
    required this.values,
    required this.default_,
    required this.required,
  });

  factory ProjectFileKey.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProjectFileKey(
      section: members.required('section', Members.text),
      name: members.required('name', Members.text),
      describe: members.required('describe', Members.text),
      type: members.required('type', Members.text),
      values: members.required('values', Members.listOf(Members.text)),
      default_: members.required('default', Members.text),
      required: members.required('required', Members.flag),
    );
  }

  /// Where it sits, as in 'sections': "" for the top level, 'mail.peers.<peer>' and 'repositories.<repository>' for
  /// each named one.
  final String section;

  final String name;

  /// What it means, in one sentence.
  final String describe;

  /// string, boolean, integer, list or map.
  final String type;

  /// The values it takes when they are a fixed set, such as security_class's; empty otherwise.
  final List<String> values;

  /// What it is when the file does not say, spelt as the file would; "" for nothing.
  final String default_;

  /// Whether a project file without it is refused.
  final bool required;

  Map<String, Object?> toJson() => {
    'section': section,
    'name': name,
    'describe': describe,
    'type': type,
    'values': values,
    'default': default_,
    'required': required,
  };

  @override
  String toString() => 'ProjectFileKey(section, name, describe, type, values, default, required)';
}

/// The answer of ProjectFileSchema.
final class ProjectFileSchemaAnswer {
  const ProjectFileSchemaAnswer({required this.sections, required this.open, required this.keys});

  factory ProjectFileSchemaAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProjectFileSchemaAnswer(
      sections: members.required('sections', Members.mapOf(Members.listOf(Members.text))),
      open: members.required('open', Members.listOf(Members.text)),
      keys: members.required('keys', Members.listOf(ProjectFileKey.fromJson)),
    );
  }

  final Map<String, List<String>> sections;

  final List<String> open;

  final List<ProjectFileKey> keys;

  Map<String, Object?> toJson() => {
    'sections': sections,
    'open': open,
    'keys': [for (final e1 in keys) e1.toJson()],
  };

  @override
  String toString() => 'ProjectFileSchemaAnswer(sections, open, keys)';
}

/// The request of ProjectFileSchema.
final class ProjectFileSchemaRequest {
  const ProjectFileSchemaRequest();

  factory ProjectFileSchemaRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const ProjectFileSchemaRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'ProjectFileSchemaRequest()';
}

/// A kind of project a first start recognized.
final class ProjectKind {
  const ProjectKind({required this.key, required this.name});

  factory ProjectKind.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProjectKind(key: members.required('key', Members.text), name: members.required('name', Members.text));
  }

  /// For programs, an open list of words.
  ///
  /// One of [ProjectKindKey], or a word this code does not know.
  final String key;

  /// For a person, without the word project: "Node".
  final String name;

  Map<String, Object?> toJson() => {'key': key, 'name': name};

  @override
  String toString() => 'ProjectKind(key, name)';
}

/// The known words; a later version may add one.
abstract final class ProjectKindKey {
  static const node = 'node';
  static const java = 'java';
  static const python = 'python';
  static const flutter = 'flutter';
  static const dart = 'dart';

  static const values = [node, java, python, flutter, dart];
}

/// What the adapters' answers make together.
final class Proposal {
  const Proposal({
    required this.repository,
    this.upstream,
    required this.draft,
    required this.values,
    required this.disagreements,
    required this.unplaced,
    required this.notPlaced,
    required this.refused,
    required this.notes,
  });

  factory Proposal.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Proposal(
      repository: members.required('repository', Members.text),
      upstream: members.optional('upstream', Members.text),
      draft: members.required('draft', Members.text),
      values: members.required('values', Members.listOf(ProposedValue.fromJson)),
      disagreements: members.required('disagreements', Members.listOf(Disagreement.fromJson)),
      unplaced: members.required('unplaced', Members.listOf(ProposalUnplaced.fromJson)),
      notPlaced: members.required('notPlaced', Members.listOf(ProposedValue.fromJson)),
      refused: members.required('refused', Members.listOf(Members.text)),
      notes: members.required('notes', Members.listOf(Members.text)),
    );
  }

  /// The repository's name in the draft.
  final String repository;

  /// Where a task of the drafted project takes it from, or absent when the checkout names no address that can be kept.
  final String? upstream;

  /// The project.yml draft, as it would be written: read back through the project file's reader before it is answered.
  final String draft;

  /// Every value an adapter found, but a credential.
  final List<ProposedValue> values;

  /// Keys two adapters gave different values for; left out of the draft. Never a value of the part VIEW: there `true`
  /// wins and stands in the draft.
  final List<Disagreement> disagreements;

  /// What an adapter read and could place nowhere.
  final List<ProposalUnplaced> unplaced;

  /// Values found but left out of the draft: unknown, or running into another.
  final List<ProposedValue> notPlaced;

  /// Why a value was refused from the draft, one sentence each.
  final List<String> refused;

  /// What an adapter could not look up, where what it read stands; one sentence each.
  final List<String> notes;

  Map<String, Object?> toJson() => {
    'repository': repository,
    'upstream': ?upstream,
    'draft': draft,
    'values': [for (final e1 in values) e1.toJson()],
    'disagreements': [for (final e1 in disagreements) e1.toJson()],
    'unplaced': [for (final e1 in unplaced) e1.toJson()],
    'notPlaced': [for (final e1 in notPlaced) e1.toJson()],
    'refused': refused,
    'notes': notes,
  };

  @override
  String toString() =>
      'Proposal(repository, upstream, draft, values, disagreements, unplaced, notPlaced, refused, notes)';
}

/// One ecosystem adapter's answer to ProposeProject.
final class ProposalAdapter {
  const ProposalAdapter({required this.name, required this.state, required this.why});

  factory ProposalAdapter.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProposalAdapter(
      name: members.required('name', Members.text),
      state: members.required('state', Members.text),
      why: members.required('why', Members.text),
    );
  }

  /// Its name, as Ecosystems lists it.
  final String name;

  /// recognized; refused (it could not be started or asked); or its own refusal as its contract names it, NotRecognized
  /// or Unreadable.
  final String state;

  /// Why, for any state but recognized; else "".
  final String why;

  Map<String, Object?> toJson() => {'name': name, 'state': state, 'why': why};

  @override
  String toString() => 'ProposalAdapter(name, state, why)';
}

/// What an adapter read and could place nowhere.
final class ProposalUnplaced {
  const ProposalUnplaced({required this.file, required this.line, required this.note, required this.adapter});

  factory ProposalUnplaced.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProposalUnplaced(
      file: members.required('file', Members.text),
      line: members.required('line', Members.whole),
      note: members.required('note', Members.text),
      adapter: members.required('adapter', Members.text),
    );
  }

  final String file;

  final int line;

  final String note;

  final String adapter;

  Map<String, Object?> toJson() => {'file': file, 'line': line, 'note': note, 'adapter': adapter};

  @override
  String toString() => 'ProposalUnplaced(file, line, note, adapter)';
}

/// The answer of ProposeProject.
final class ProposeProjectAnswer {
  const ProposeProjectAnswer({this.adapter, this.proposal});

  factory ProposeProjectAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProposeProjectAnswer(
      adapter: members.optional('adapter', ProposalAdapter.fromJson),
      proposal: members.optional('proposal', Proposal.fromJson),
    );
  }

  /// One adapter's answer, in every reply but the last.
  final ProposalAdapter? adapter;

  /// The merged proposal, in the last reply alone.
  final Proposal? proposal;

  Map<String, Object?> toJson() => {'adapter': ?adapter?.toJson(), 'proposal': ?proposal?.toJson()};

  @override
  String toString() => 'ProposeProjectAnswer(adapter, proposal)';
}

/// The request of ProposeProject.
final class ProposeProjectRequest {
  const ProposeProjectRequest({required this.project, required this.repository});

  factory ProposeProjectRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProposeProjectRequest(
      project: members.required('project', Members.text),
      repository: members.required('repository', Members.text),
    );
  }

  /// The project: "default" alone.
  final String project;

  /// The repository's name in 'default', as DefaultRepositories gives it.
  final String repository;

  Map<String, Object?> toJson() => {'project': project, 'repository': repository};

  @override
  String toString() => 'ProposeProjectRequest(project, repository)';
}

/// One value an adapter found.
final class ProposedValue {
  const ProposedValue({
    required this.part,
    required this.key,
    required this.value,
    required this.file,
    required this.line,
    required this.origin,
    required this.unknown,
    required this.note,
    required this.adapter,
  });

  factory ProposedValue.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProposedValue(
      part: members.required('part', Members.text),
      key: members.required('key', Members.text),
      value: members.required('value', Members.text),
      file: members.required('file', Members.text),
      line: members.required('line', Members.whole),
      origin: members.required('origin', Members.text),
      unknown: members.required('unknown', Members.flag),
      note: members.required('note', Members.text),
      adapter: members.required('adapter', Members.text),
    );
  }

  /// TOOLS, RULES or VIEW.
  final String part;

  final String key;

  /// "" when unknown.
  final String value;

  /// Where it was read, relative to the checkout or the person's home; "" for the machine's own.
  final String file;

  /// Its line there, 0 when the file says it as a whole.
  final int line;

  /// YOURS (the account porelod runs as), CHECKOUT or MACHINE.
  final String origin;

  /// The adapter knows the key and could not read its value.
  final bool unknown;

  /// What the adapter says of it, or "".
  final String note;

  /// The adapter that found it.
  final String adapter;

  Map<String, Object?> toJson() => {
    'part': part,
    'key': key,
    'value': value,
    'file': file,
    'line': line,
    'origin': origin,
    'unknown': unknown,
    'note': note,
    'adapter': adapter,
  };

  @override
  String toString() => 'ProposedValue(part, key, value, file, line, origin, unknown, note, adapter)';
}

/// One provider's model, as a start that names none settles it.
final class ProviderModel {
  const ProviderModel({required this.provider, required this.model, required this.label, required this.from});

  factory ProviderModel.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProviderModel(
      provider: members.required('provider', Members.text),
      model: members.required('model', Members.text),
      label: members.required('label', Members.text),
      from: members.required('from', Members.text),
    );
  }

  /// The provider, by the name Providers reports.
  final String provider;

  /// The model's id. "" when nothing names one, and the agent runs on its own default.
  final String model;

  /// What a person is shown for it, as the file that named it gives it. "" when it gives none: a repository's model
  /// takes no label from project.yml's.
  final String label;

  /// "repository", "project", or "agent" when nothing names one.
  final String from;

  Map<String, Object?> toJson() => {'provider': provider, 'model': model, 'label': label, 'from': from};

  @override
  String toString() => 'ProviderModel(provider, model, label, from)';
}

/// The answer of ProviderModels.
final class ProviderModelsAnswer {
  const ProviderModelsAnswer({required this.models});

  factory ProviderModelsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProviderModelsAnswer(models: members.required('models', Members.listOf(ProviderModel.fromJson)));
  }

  final List<ProviderModel> models;

  Map<String, Object?> toJson() => {
    'models': [for (final e1 in models) e1.toJson()],
  };

  @override
  String toString() => 'ProviderModelsAnswer(models)';
}

/// The request of ProviderModels.
final class ProviderModelsRequest {
  const ProviderModelsRequest({required this.project, this.repository});

  factory ProviderModelsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProviderModelsRequest(
      project: members.required('project', Members.text),
      repository: members.optional('repository', Members.text),
    );
  }

  /// Project NAME, as Start takes it.
  final String project;

  /// The repository the task would be for, as Start takes it. Omitted, project.yml alone answers.
  final String? repository;

  Map<String, Object?> toJson() => {'project': project, 'repository': ?repository};

  @override
  String toString() => 'ProviderModelsRequest(project, repository)';
}

/// The answer of Prune.
final class PruneAnswer {
  const PruneAnswer({required this.applied, required this.removes, required this.keeps, required this.unchecked});

  factory PruneAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PruneAnswer(
      applied: members.required('applied', Members.flag),
      removes: members.required('removes', Members.listOf(PrunedThing.fromJson)),
      keeps: members.required('keeps', Members.listOf(PrunedThing.fromJson)),
      unchecked: members.required('unchecked', Members.listOf(Members.text)),
    );
  }

  final bool applied;

  final List<PrunedThing> removes;

  final List<PrunedThing> keeps;

  /// What could not be looked at, and why: a locked vault, for one.
  final List<String> unchecked;

  Map<String, Object?> toJson() => {
    'applied': applied,
    'removes': [for (final e1 in removes) e1.toJson()],
    'keeps': [for (final e1 in keeps) e1.toJson()],
    'unchecked': unchecked,
  };

  @override
  String toString() => 'PruneAnswer(applied, removes, keeps, unchecked)';
}

/// The request of Prune.
final class PruneRequest {
  const PruneRequest({this.apply, this.includingWork});

  factory PruneRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PruneRequest(
      apply: members.optional('apply', Members.flag),
      includingWork: members.optional('includingWork', Members.flag),
    );
  }

  /// Remove what is found. Without it nothing is removed.
  final bool? apply;

  /// Remove what holds work nobody has looked at too.
  final bool? includingWork;

  Map<String, Object?> toJson() => {'apply': ?apply, 'includingWork': ?includingWork};

  @override
  String toString() => 'PruneRequest(apply, includingWork)';
}

/// One thing Prune found.
final class PrunedThing {
  const PrunedThing({required this.kind, required this.name, required this.what, required this.holds});

  factory PrunedThing.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PrunedThing(
      kind: members.required('kind', Members.text),
      name: members.required('name', Members.text),
      what: members.required('what', Members.listOf(Members.text)),
      holds: members.required('holds', Members.text),
    );
  }

  /// PROJECT, TASK, IMAGE, BUILD, RECORD, VAULT or SOCKET.
  final String kind;

  /// A project, a container, an image, a path or a vault entry.
  final String name;

  /// What of it goes, as a person recognises it.
  final List<String> what;

  /// What it holds that nobody has looked at, or why it was not removed; "" for what goes.
  final String holds;

  Map<String, Object?> toJson() => {'kind': kind, 'name': name, 'what': what, 'holds': holds};

  @override
  String toString() => 'PrunedThing(kind, name, what, holds)';
}

/// The answer of PullSubtrees.
final class PullSubtreesAnswer {
  const PullSubtreesAnswer({this.directory, this.state, this.detail, this.commit});

  factory PullSubtreesAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PullSubtreesAnswer(
      directory: members.optional('directory', Members.text),
      state: members.optional('state', Members.text),
      detail: members.optional('detail', Members.text),
      commit: members.optional('commit', Members.text),
    );
  }

  final String? directory;

  /// One of [PullSubtreesState], or a word this code does not know.
  final String? state;

  final String? detail;

  final String? commit;

  Map<String, Object?> toJson() => {'directory': ?directory, 'state': ?state, 'detail': ?detail, 'commit': ?commit};

  @override
  String toString() => 'PullSubtreesAnswer(directory, state, detail, commit)';
}

/// The request of PullSubtrees.
final class PullSubtreesRequest {
  const PullSubtreesRequest({this.checkout, this.project, this.repository, required this.directories});

  factory PullSubtreesRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PullSubtreesRequest(
      checkout: members.optional('checkout', Members.text),
      project: members.optional('project', Members.text),
      repository: members.optional('repository', Members.text),
      directories: members.required('directories', Members.listOf(Members.text)),
    );
  }

  final String? checkout;

  final String? project;

  final String? repository;

  final List<String> directories;

  Map<String, Object?> toJson() => {
    'checkout': ?checkout,
    'project': ?project,
    'repository': ?repository,
    'directories': directories,
  };

  @override
  String toString() => 'PullSubtreesRequest(checkout, project, repository, directories)';
}

/// The known words; a later version may add one.
abstract final class PullSubtreesState {
  static const pulling = 'pulling';
  static const pulled = 'pulled';
  static const unchanged = 'unchanged';
  static const failed = 'failed';

  static const values = [pulling, pulled, unchanged, failed];
}

/// One thing a project deletion removes.
final class Removal {
  const Removal({required this.kind, required this.what});

  factory Removal.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Removal(kind: members.required('kind', Members.text), what: members.required('what', Members.text));
  }

  /// MIRROR, IMAGE, BUILD, REGISTRY, UPSTREAM_RECORD or TASK.
  final String kind;

  /// The thing itself - a path, an image name, a container name - as a person would recognise it.
  final String what;

  Map<String, Object?> toJson() => {'kind': kind, 'what': what};

  @override
  String toString() => 'Removal(kind, what)';
}

/// The answer of RemoveFromDefault.
final class RemoveFromDefaultAnswer {
  const RemoveFromDefaultAnswer({required this.removed, required this.keys});

  factory RemoveFromDefaultAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RemoveFromDefaultAnswer(
      removed: members.required('removed', Members.flag),
      keys: members.required('keys', Members.listOf(MachineDeployKey.fromJson)),
    );
  }

  final bool removed;

  final List<MachineDeployKey> keys;

  Map<String, Object?> toJson() => {
    'removed': removed,
    'keys': [for (final e1 in keys) e1.toJson()],
  };

  @override
  String toString() => 'RemoveFromDefaultAnswer(removed, keys)';
}

/// The request of RemoveFromDefault.
final class RemoveFromDefaultRequest {
  const RemoveFromDefaultRequest({required this.name});

  factory RemoveFromDefaultRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RemoveFromDefaultRequest(name: members.required('name', Members.text));
  }

  /// The repository's name in 'default'.
  final String name;

  Map<String, Object?> toJson() => {'name': name};

  @override
  String toString() => 'RemoveFromDefaultRequest(name)';
}

/// The answer of RemoveProject.
final class RemoveProjectAnswer {
  const RemoveProjectAnswer({
    required this.outcome,
    required this.unreviewed,
    required this.running,
    required this.removes,
    required this.keeps,
    required this.detail,
    required this.keys,
    required this.signer,
  });

  factory RemoveProjectAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RemoveProjectAnswer(
      outcome: members.required('outcome', Members.text),
      unreviewed: members.required('unreviewed', Members.listOf(Members.text)),
      running: members.required('running', Members.listOf(Members.text)),
      removes: members.required('removes', Members.listOf(Removal.fromJson)),
      keeps: members.required('keeps', Members.listOf(Members.text)),
      detail: members.required('detail', Members.text),
      keys: members.required('keys', Members.listOf(MachineDeployKey.fromJson)),
      signer: members.required('signer', MachineKey.fromJson),
    );
  }

  /// DELETED, PREVIEWED, HOLDS_WORK, TASKS_RUNNING or FAILED.
  final String outcome;

  /// Refs nobody reviewed, with HOLDS_WORK and with force - it is what force destroys.
  final List<String> unreviewed;

  /// Tasks that are up, with TASKS_RUNNING.
  final List<String> running;

  /// What goes: the mirrors, the task image, the build directory, the registry entry, the recorded distance, the
  /// project's file and every task. Filled for a REFUSAL too, so the cost stands beside the reason.
  final List<Removal> removes;

  /// What is deliberately NOT touched - the real upstream above all. Named so a confirmation never lists the operator's
  /// own things among the casualties.
  final List<String> keeps;

  final String detail;

  /// This machine's deploy keys for the project, which it forgot with it: remove each at the forge by its title and
  /// fingerprint - that is what grants access. Empty with a refusal and a preview.
  final List<MachineDeployKey> keys;

  /// This machine's message key, whose line the project's machine-signers should lose.
  final MachineKey signer;

  Map<String, Object?> toJson() => {
    'outcome': outcome,
    'unreviewed': unreviewed,
    'running': running,
    'removes': [for (final e1 in removes) e1.toJson()],
    'keeps': keeps,
    'detail': detail,
    'keys': [for (final e1 in keys) e1.toJson()],
    'signer': signer.toJson(),
  };

  @override
  String toString() => 'RemoveProjectAnswer(outcome, unreviewed, running, removes, keeps, detail, keys, signer)';
}

/// The request of RemoveProject.
final class RemoveProjectRequest {
  const RemoveProjectRequest({required this.name, this.dryRun, this.force});

  factory RemoveProjectRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RemoveProjectRequest(
      name: members.required('name', Members.text),
      dryRun: members.optional('dryRun', Members.flag),
      force: members.optional('force', Members.flag),
    );
  }

  final String name;

  /// Says what would go, and removes nothing.
  final bool? dryRun;

  /// Removes it although work is waiting for review. That work is destroyed.
  final bool? force;

  Map<String, Object?> toJson() => {'name': name, 'dryRun': ?dryRun, 'force': ?force};

  @override
  String toString() => 'RemoveProjectRequest(name, dryRun, force)';
}

/// The answer of RepositoryBranches.
final class RepositoryBranchesAnswer {
  const RepositoryBranchesAnswer({required this.branches, this.defaultBranch, required this.reading, this.paged});

  factory RepositoryBranchesAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RepositoryBranchesAnswer(
      branches: members.required('branches', Members.listOf(BranchRow.fromJson)),
      defaultBranch: members.optional('defaultBranch', Members.text),
      reading: members.required('reading', Members.text),
      paged: members.optional('paged', ForgePaged.fromJson),
    );
  }

  final List<BranchRow> branches;

  final String? defaultBranch;

  final String reading;

  final ForgePaged? paged;

  Map<String, Object?> toJson() => {
    'branches': [for (final e1 in branches) e1.toJson()],
    'defaultBranch': ?defaultBranch,
    'reading': reading,
    'paged': ?paged?.toJson(),
  };

  @override
  String toString() => 'RepositoryBranchesAnswer(branches, defaultBranch, reading, paged)';
}

/// The answer of RepositoryBranchesPage.
final class RepositoryBranchesPageAnswer {
  const RepositoryBranchesPageAnswer({required this.branches, this.next});

  factory RepositoryBranchesPageAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RepositoryBranchesPageAnswer(
      branches: members.required('branches', Members.listOf(BranchRow.fromJson)),
      next: members.optional('next', Members.whole),
    );
  }

  final List<BranchRow> branches;

  final int? next;

  Map<String, Object?> toJson() => {
    'branches': [for (final e1 in branches) e1.toJson()],
    'next': ?next,
  };

  @override
  String toString() => 'RepositoryBranchesPageAnswer(branches, next)';
}

/// The request of RepositoryBranchesPage.
final class RepositoryBranchesPageRequest {
  const RepositoryBranchesPageRequest({required this.reading, required this.from});

  factory RepositoryBranchesPageRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RepositoryBranchesPageRequest(
      reading: members.required('reading', Members.text),
      from: members.required('from', Members.whole),
    );
  }

  final String reading;

  final int from;

  Map<String, Object?> toJson() => {'reading': reading, 'from': from};

  @override
  String toString() => 'RepositoryBranchesPageRequest(reading, from)';
}

/// The request of RepositoryBranches.
final class RepositoryBranchesRequest {
  const RepositoryBranchesRequest({this.address, this.project, this.repository, this.search, this.reading});

  factory RepositoryBranchesRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RepositoryBranchesRequest(
      address: members.optional('address', Members.text),
      project: members.optional('project', Members.text),
      repository: members.optional('repository', Members.text),
      search: members.optional('search', Members.text),
      reading: members.optional('reading', Members.text),
    );
  }

  final String? address;

  final String? project;

  final String? repository;

  final String? search;

  final String? reading;

  Map<String, Object?> toJson() => {
    'address': ?address,
    'project': ?project,
    'repository': ?repository,
    'search': ?search,
    'reading': ?reading,
  };

  @override
  String toString() => 'RepositoryBranchesRequest(address, project, repository, search, reading)';
}

/// The answer of RestoreBackup.
final class RestoreBackupAnswer {
  const RestoreBackupAnswer({
    required this.outcome,
    required this.mirror,
    required this.unreviewed,
    required this.detail,
  });

  factory RestoreBackupAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RestoreBackupAnswer(
      outcome: members.required('outcome', Members.text),
      mirror: members.required('mirror', Members.text),
      unreviewed: members.required('unreviewed', Members.listOf(Members.text)),
      detail: members.required('detail', Members.text),
    );
  }

  /// RESTORED, PREVIEWED, HOLDS_WORK, NO_SUCH_PROJECT, NO_SUCH_BACKUP or FAILED.
  final String outcome;

  /// The mirror that would be written, or was.
  final String mirror;

  /// Refs nobody reviewed. Non-empty with HOLDS_WORK, and also under force - it is what force destroys, so it is worth
  /// showing afterwards as well as before.
  final List<String> unreviewed;

  final String detail;

  Map<String, Object?> toJson() => {'outcome': outcome, 'mirror': mirror, 'unreviewed': unreviewed, 'detail': detail};

  @override
  String toString() => 'RestoreBackupAnswer(outcome, mirror, unreviewed, detail)';
}

/// The request of RestoreBackup.
final class RestoreBackupRequest {
  const RestoreBackupRequest({required this.project, this.repository, required this.bundle, this.dryRun, this.force});

  factory RestoreBackupRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RestoreBackupRequest(
      project: members.required('project', Members.text),
      repository: members.optional('repository', Members.text),
      bundle: members.required('bundle', Members.text),
      dryRun: members.optional('dryRun', Members.flag),
      force: members.optional('force', Members.flag),
    );
  }

  /// Project NAME, as Projects.name gives it.
  final String project;

  /// Which of the project's repositories to restore INTO. Default: the project's own.
  ///
  /// This writes over a mirror, and the pushes it destroys exist only there - so a bundle taken of one repository
  /// restored into another destroys the only copy of work that was never its. Pass the repository the bundle came from,
  /// as Backups was asked for it.
  final String? repository;

  /// Absolute path of the bundle, as Backups reports it.
  final String bundle;

  /// Says what would happen and changes nothing.
  final bool? dryRun;

  /// Proceeds although unreviewed work would be destroyed.
  final bool? force;

  Map<String, Object?> toJson() => {
    'project': project,
    'repository': ?repository,
    'bundle': bundle,
    'dryRun': ?dryRun,
    'force': ?force,
  };

  @override
  String toString() => 'RestoreBackupRequest(project, repository, bundle, dryRun, force)';
}

/// The answer of Subtrees.
final class SubtreesAnswer {
  const SubtreesAnswer({required this.subtrees, required this.submodules, required this.origin, required this.branch});

  factory SubtreesAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SubtreesAnswer(
      subtrees: members.required('subtrees', Members.listOf(Subtree.fromJson)),
      submodules: members.required('submodules', Members.listOf(Members.text)),
      origin: members.required('origin', Members.text),
      branch: members.required('branch', Members.text),
    );
  }

  final List<Subtree> subtrees;

  final List<String> submodules;

  final String origin;

  final String branch;

  Map<String, Object?> toJson() => {
    'subtrees': [for (final e1 in subtrees) e1.toJson()],
    'submodules': submodules,
    'origin': origin,
    'branch': branch,
  };

  @override
  String toString() => 'SubtreesAnswer(subtrees, submodules, origin, branch)';
}

/// The request of Subtrees.
final class SubtreesRequest {
  const SubtreesRequest({this.checkout, this.project, this.repository});

  factory SubtreesRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SubtreesRequest(
      checkout: members.optional('checkout', Members.text),
      project: members.optional('project', Members.text),
      repository: members.optional('repository', Members.text),
    );
  }

  final String? checkout;

  final String? project;

  final String? repository;

  Map<String, Object?> toJson() => {'checkout': ?checkout, 'project': ?project, 'repository': ?repository};

  @override
  String toString() => 'SubtreesRequest(checkout, project, repository)';
}

/// The answer of SyncUpstream.
final class SyncUpstreamAnswer {
  const SyncUpstreamAnswer({
    required this.outcome,
    required this.behind,
    required this.measured,
    required this.reason,
    required this.detail,
  });

  factory SyncUpstreamAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SyncUpstreamAnswer(
      outcome: members.required('outcome', Members.text),
      behind: members.required('behind', Members.whole),
      measured: members.required('measured', Members.flag),
      reason: members.required('reason', Members.text),
      detail: members.required('detail', Members.text),
    );
  }

  /// MEASURED, NO_SUCH_PROJECT, NO_MIRROR, UNREADABLE or FAILED.
  ///
  /// NO_SUCH_PROJECT also answers a repository the project does not have; 'detail' says which.
  ///
  /// NO_MIRROR is ordinary: a project that has never used the gate has nothing to measure against.
  final String outcome;

  /// Commits the upstream has that this repository's mirror does not. MEANINGLESS unless 'measured'.
  final int behind;

  /// Whether the number above means anything. False for a repository with no upstream, and for one this machine could
  /// not reach.
  final bool measured;

  /// What the measurement itself reported: MEASURED, NEVER_CHECKED, NO_UPSTREAM, OFFLINE or FAILED.
  final String reason;

  final String detail;

  Map<String, Object?> toJson() => {
    'outcome': outcome,
    'behind': behind,
    'measured': measured,
    'reason': reason,
    'detail': detail,
  };

  @override
  String toString() => 'SyncUpstreamAnswer(outcome, behind, measured, reason, detail)';
}

/// The request of SyncUpstream.
final class SyncUpstreamRequest {
  const SyncUpstreamRequest({required this.project, this.repository});

  factory SyncUpstreamRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SyncUpstreamRequest(
      project: members.required('project', Members.text),
      repository: members.optional('repository', Members.text),
    );
  }

  /// Project NAME, as Projects.name gives it.
  final String project;

  /// Which of the project's repositories to measure. Default: the project's own.
  ///
  /// Each has its own mirror and its own upstream, so a project's distance was never one number once it had a second
  /// repository. Measuring one and showing it against all of them would be a number that is right about one repository.
  final String? repository;

  Map<String, Object?> toJson() => {'project': project, 'repository': ?repository};

  @override
  String toString() => 'SyncUpstreamRequest(project, repository)';
}

/// The answer of TakeProject.
final class TakeProjectAnswer {
  const TakeProjectAnswer({required this.file, required this.reason, required this.words});

  factory TakeProjectAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TakeProjectAnswer(
      file: members.required('file', Members.text),
      reason: members.required('reason', Members.text),
      words: members.required('words', Members.text),
    );
  }

  final String file;

  final String reason;

  final String words;

  Map<String, Object?> toJson() => {'file': file, 'reason': reason, 'words': words};

  @override
  String toString() => 'TakeProjectAnswer(file, reason, words)';
}

/// The request of TakeProject.
final class TakeProjectRequest {
  const TakeProjectRequest({required this.project});

  factory TakeProjectRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TakeProjectRequest(project: members.required('project', Members.text));
  }

  final String project;

  Map<String, Object?> toJson() => {'project': project};

  @override
  String toString() => 'TakeProjectRequest(project)';
}

/// The answer of TakeProposal.
final class TakeProposalAnswer {
  const TakeProposalAnswer({required this.repository, this.draft});

  factory TakeProposalAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TakeProposalAnswer(
      repository: members.required('repository', DefaultRepository.fromJson),
      draft: members.optional('draft', Members.text),
    );
  }

  /// The repository as it is now.
  final DefaultRepository repository;

  /// The project.yml draft, under TOOLS_AND_DRAFT alone.
  final String? draft;

  Map<String, Object?> toJson() => {'repository': repository.toJson(), 'draft': ?draft};

  @override
  String toString() => 'TakeProposalAnswer(repository, draft)';
}

/// The request of TakeProposal.
final class TakeProposalRequest {
  const TakeProposalRequest({required this.project, required this.repository, required this.choice});

  factory TakeProposalRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TakeProposalRequest(
      project: members.required('project', Members.text),
      repository: members.required('repository', Members.text),
      choice: members.required('choice', Members.text),
    );
  }

  /// The project: "default" alone.
  final String project;

  /// The repository's name in 'default'.
  final String repository;

  /// TOOLS, TOOLS_AND_DRAFT or NONE.
  final String choice;

  Map<String, Object?> toJson() => {'project': project, 'repository': repository, 'choice': choice};

  @override
  String toString() => 'TakeProposalRequest(project, repository, choice)';
}

/// The answer of TrustHostKey.
final class TrustHostKeyAnswer {
  const TrustHostKeyAnswer({
    required this.recorded,
    required this.type,
    required this.fingerprint,
    required this.detail,
  });

  factory TrustHostKeyAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TrustHostKeyAnswer(
      recorded: members.required('recorded', Members.flag),
      type: members.required('type', Members.text),
      fingerprint: members.required('fingerprint', Members.text),
      detail: members.required('detail', Members.text),
    );
  }

  final bool recorded;

  final String type;

  final String fingerprint;

  final String detail;

  Map<String, Object?> toJson() => {'recorded': recorded, 'type': type, 'fingerprint': fingerprint, 'detail': detail};

  @override
  String toString() => 'TrustHostKeyAnswer(recorded, type, fingerprint, detail)';
}

/// The request of TrustHostKey.
final class TrustHostKeyRequest {
  const TrustHostKeyRequest({required this.host, required this.fingerprint});

  factory TrustHostKeyRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TrustHostKeyRequest(
      host: members.required('host', Members.text),
      fingerprint: members.required('fingerprint', Members.text),
    );
  }

  /// As HostKeys takes it: with its port off port 22.
  final String host;

  /// SHA256:..., exactly as HostKeys gave it.
  final String fingerprint;

  Map<String, Object?> toJson() => {'host': host, 'fingerprint': fingerprint};

  @override
  String toString() => 'TrustHostKeyRequest(host, fingerprint)';
}

/// The answer of WatchProjects.
final class WatchProjectsAnswer {
  const WatchProjectsAnswer({required this.projects});

  factory WatchProjectsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WatchProjectsAnswer(projects: members.required('projects', Members.listOf(Project.fromJson)));
  }

  final List<Project> projects;

  Map<String, Object?> toJson() => {
    'projects': [for (final e1 in projects) e1.toJson()],
  };

  @override
  String toString() => 'WatchProjectsAnswer(projects)';
}

/// The request of WatchProjects.
final class WatchProjectsRequest {
  const WatchProjectsRequest();

  factory WatchProjectsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const WatchProjectsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'WatchProjectsRequest()';
}
