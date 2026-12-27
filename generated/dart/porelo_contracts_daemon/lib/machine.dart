/// The contract Machine 1.3.
///
/// This machine: its checks, its limits, its installation and its folders.
library;

import 'package:porelo_contracts_wire/wire.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart' show CheckImpossibleReason, HostKey, PlaceUnreadableReason;

/// The contract's name, version, calls and errors.
abstract final class MachineContract {
  static const name = 'Machine';
  static const major = 1, minor = 3;

  static const calls = [
    ContractCall('AccountSettings', '/Machine/AccountSettings'),
    ContractCall('Checkout', '/Machine/Checkout'),
    ContractCall('Doctor', '/Machine/Doctor'),
    ContractCall('Folder', '/Machine/Folder'),
    ContractCall('Installation', '/Machine/Installation'),
    ContractCall('Limits', '/Machine/Limits'),
    ContractCall('McpMethods', '/Machine/McpMethods'),
    ContractCall('Node', '/Machine/Node'),
    ContractCall('Process', '/Machine/Process'),
    ContractCall('Tighten', '/Machine/Tighten'),
  ];

  static const errors = [
    ListedError('CheckImpossible', 503),
    ListedError('EcosystemsNotListed', 500),
    ListedError('Failed', 500),
    ListedError('FileNameRefused', 422),
    ListedError('FirstStartRefused', 403),
    ListedError('FolderRefused', 403),
    ListedError('InstallationUnread', 500),
    ListedError('InvalidParameter', 422),
    ListedError('MethodNotFound', 404),
    ListedError('NoConversation', 404),
    ListedError('NoPullRequest', 404),
    ListedError('NoSuchDestination', 404),
    ListedError('NoSuchLog', 404),
    ListedError('NoSuchProject', 404),
    ListedError('NoSuchPullRequest', 404),
    ListedError('NoSuchTask', 404),
    ListedError('NotAPicture', 422),
    ListedError('NotAllowed', 403),
    ListedError('NotItsOwn', 403),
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

/// Calls Machine. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class MachineClient {
  MachineClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// The person's own decisions about how long something holds, from the account's config.yml as porelod read it at its
  /// start: whole days, each 1 to 3650, never multiplied by a time factor.
  Future<AccountSettingsAnswer> accountSettings(AccountSettingsRequest request) =>
      _caller.once(MachineContract.name, 'AccountSettings', request.toJson(), AccountSettingsAnswer.fromJson);

  /// A checkout on this machine: the branch it is on, "" when it is on none, and the address of its remote origin
  /// without a credential, "" when it has none. Reads the disk alone and asks no remote address. A path that is not
  /// absolute answers InvalidParameter.
  Future<CheckoutAnswer> checkout(CheckoutRequest request) =>
      _caller.once(MachineContract.name, 'Checkout', request.toJson(), CheckoutAnswer.fromJson);

  /// Whether this machine can actually run a task.
  ///
  /// Every dependency below fails far from its cause - without nft a container comes up with no ruleset, without
  /// nsenter a clearance decision cannot reach a running task - so today a person learns about them by starting work
  /// and watching it behave strangely. This is the question they cannot otherwise ask: is this machine able to do the
  /// thing I am about to ask of it.
  ///
  /// It runs external programs to find out, so it takes a moment and is not something to poll. It is still a read:
  /// nothing here changes anything.
  Future<DoctorAnswer> doctor(DoctorRequest request) =>
      _caller.once(MachineContract.name, 'Doctor', request.toJson(), DoctorAnswer.fromJson);

  /// The folders in one folder of this machine, one level, with the account's own rights. Reads names alone, never what
  /// a file holds, and starts no program. Links to folders are among them.
  ///
  /// Without path it is the account's home. Sorted by name, case ignored, at most 1000 entries in one answer; next is
  /// the from of the entries after them, absent when there are none. Each call reads the folder anew. It takes as long
  /// as the file system does: a client sets its own limit. A path that is not absolute answers InvalidParameter.
  Future<FolderAnswer> folder(FolderRequest request) =>
      _caller.once(MachineContract.name, 'Folder', request.toJson(), FolderAnswer.fromJson);

  /// What this machine carries of Porelo: the installation's kind and each feature's state, with every holder of an
  /// installed feature. Where the installation's entry is installed (porelo-host-collection), it alone says how the
  /// features stand, asked with the account's own rights; without it they are read from the installation's records
  /// under /etc/porelo-host, for the filter from the package database and for gVisor from its own files. A read: it
  /// changes nothing. Refused with InstallationUnread when host.yml is there and cannot be read, is not root's alone,
  /// or names no kind the installation writes: never answered as minimal.
  Future<InstallationAnswer> installation(InstallationRequest request) =>
      _caller.once(MachineContract.name, 'Installation', request.toJson(), InstallationAnswer.fromJson);

  /// The four factors this machine's time limits follow, from limits: in the account's config.yml, as porelod read it
  /// at its start. A client passes line on unchanged as --limits to a Porelo program it starts, and applies the factors
  /// to its own limits; what it starts before it can ask uses the factors it last read from this machine, or all four
  /// at 1.0. Read once per connection.
  Future<LimitsAnswer> limits(LimitsRequest request) =>
      _caller.once(MachineContract.name, 'Limits', request.toJson(), LimitsAnswer.fromJson);

  /// The methods an MCP client is never offered as tools, whatever their marker says: Porelo's own hand-kept list,
  /// named one by one and never guessed from a name. Each name is a method's name without the contract, as a tool is
  /// named.
  ///
  /// Which methods a client may offer comes from each method's marker in this description, its x-mcp: true, or false
  /// and a reason. A client offers only methods marked true and refuses every one never names as well, so a fault on
  /// one side alone opens nothing; no method never names is marked true.
  Future<McpMethodsAnswer> mcpMethods(McpMethodsRequest request) =>
      _caller.once(MachineContract.name, 'McpMethods', request.toJson(), McpMethodsAnswer.fromJson);

  /// Which node answers here.
  Future<NodeAnswer> node(NodeRequest request) =>
      _caller.once(MachineContract.name, 'Node', request.toJson(), NodeAnswer.fromJson);

  /// The daemon's own process, as the kernel shows it to that process.
  ///
  /// The daemon holds the vault's reads and is therefore not dumpable: its entries under /proc/<pid> belong to root,
  /// and its own user can no longer read where it runs from. This is how a client learns which binary answers on the
  /// socket, for instance after an update.
  Future<ProcessAnswer> process(ProcessRequest request) =>
      _caller.once(MachineContract.name, 'Process', request.toJson(), ProcessAnswer.fromJson);

  /// What porelo tighten changes, or would: everything Porelo left under the data and state directories and
  /// ~/porelo/reviews that anyone but this account can read, write or enter. What a task reads through a mount, and
  /// what a build copies into an image, is open on purpose and never listed. A person decides this; nothing calls it
  /// for them.
  ///
  /// A dry run changes nothing and lists the same changes the run makes, except one the file system refuses only when
  /// asked, which the run then lists in left. Refused with Failed when a directory cannot be looked through.
  Future<TightenAnswer> tighten(TightenRequest request) =>
      _caller.once(MachineContract.name, 'Tighten', request.toJson(), TightenAnswer.fromJson);
}

/// The answer of AccountSettings.
final class AccountSettingsAnswer {
  const AccountSettingsAnswer({
    required this.certificateDays,
    required this.cardDays,
    required this.renewNoticeDays,
    required this.askedAboutDays,
    required this.keptDays,
    required this.checkouts,
  });

  factory AccountSettingsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AccountSettingsAnswer(
      certificateDays: members.required('certificateDays', Members.whole),
      cardDays: members.required('cardDays', Members.whole),
      renewNoticeDays: members.required('renewNoticeDays', Members.whole),
      askedAboutDays: members.required('askedAboutDays', Members.whole),
      keptDays: members.required('keptDays', Members.whole),
      checkouts: members.required('checkouts', Members.text),
    );
  }

  /// How long the person's certification of a task holds (task.certificate_days, 7).
  final int certificateDays;

  /// How long a card holds from the day it is made (identity.card_days, 30).
  final int cardDays;

  /// How many days before its end a card is said to be due (identity.renew_notice_days, 7).
  final int renewNoticeDays;

  /// How long a sent message is asked about (messages.asked_about_days, 7).
  final int askedAboutDays;

  /// How long a task's run records are kept (records.kept_days, 30).
  final int keptDays;

  /// Where a new checkout is made when its start names no folder (checkouts.dir), an absolute path.
  final String checkouts;

  Map<String, Object?> toJson() => {
    'certificateDays': certificateDays,
    'cardDays': cardDays,
    'renewNoticeDays': renewNoticeDays,
    'askedAboutDays': askedAboutDays,
    'keptDays': keptDays,
    'checkouts': checkouts,
  };

  @override
  String toString() =>
      'AccountSettingsAnswer(certificateDays, cardDays, renewNoticeDays, askedAboutDays, keptDays, checkouts)';
}

/// The request of AccountSettings.
final class AccountSettingsRequest {
  const AccountSettingsRequest();

  factory AccountSettingsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const AccountSettingsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'AccountSettingsRequest()';
}

/// The answer of Checkout.
final class CheckoutAnswer {
  const CheckoutAnswer({required this.path, required this.branch, required this.origin, required this.central});

  factory CheckoutAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CheckoutAnswer(
      path: members.required('path', Members.text),
      branch: members.required('branch', Members.text),
      origin: members.required('origin', Members.text),
      central: members.required('central', Members.text),
    );
  }

  final String path;

  final String branch;

  final String origin;

  /// Where an online task from this checkout would send its work: the central address the checkout's own files
  /// configure, else its origin, without a credential; "" when there is neither.
  final String central;

  Map<String, Object?> toJson() => {'path': path, 'branch': branch, 'origin': origin, 'central': central};

  @override
  String toString() => 'CheckoutAnswer(path, branch, origin, central)';
}

/// The request of Checkout.
final class CheckoutRequest {
  const CheckoutRequest({required this.path});

  factory CheckoutRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CheckoutRequest(path: members.required('path', Members.text));
  }

  final String path;

  Map<String, Object?> toJson() => {'path': path};

  @override
  String toString() => 'CheckoutRequest(path)';
}

/// The answer of Doctor.
final class DoctorAnswer {
  const DoctorAnswer({required this.probes, required this.ready});

  factory DoctorAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DoctorAnswer(
      probes: members.required('probes', Members.listOf(Probe.fromJson)),
      ready: members.required('ready', Members.flag),
    );
  }

  final List<Probe> probes;

  /// False when anything is MISSING. Not a summary a client should re-derive: this is the same rule the CLI exits
  /// non-zero on, so the two cannot come to different conclusions about one machine.
  ///
  /// DEGRADED and UNKNOWN leave this true. The machine runs tasks, and the probes say how well.
  final bool ready;

  Map<String, Object?> toJson() => {
    'probes': [for (final e1 in probes) e1.toJson()],
    'ready': ready,
  };

  @override
  String toString() => 'DoctorAnswer(probes, ready)';
}

/// The request of Doctor.
final class DoctorRequest {
  const DoctorRequest();

  factory DoctorRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const DoctorRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'DoctorRequest()';
}

/// One holder of a feature's lock. A holder that wrote no record has holder, since and why null and comm set; one that
/// has ended has user, start and comm null too.
final class FeatureHolder {
  const FeatureHolder({
    required this.holder,
    required this.user,
    required this.pid,
    required this.start,
    required this.since,
    required this.why,
    this.comm,
  });

  factory FeatureHolder.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return FeatureHolder(
      holder: members.nullable('holder', Members.text),
      user: members.nullable('user', Members.text),
      pid: members.required('pid', Members.whole),
      start: members.nullable('start', Members.whole),
      since: members.nullable('since', Members.text),
      why: members.nullable('why', Members.text),
      comm: members.given('comm', Members.text),
    );
  }

  final String? holder;

  final String? user;

  final int pid;

  final int? start;

  final String? since;

  final String? why;

  final Given<String>? comm;

  Map<String, Object?> toJson() => {
    'holder': holder,
    'user': user,
    'pid': pid,
    'start': start,
    'since': since,
    'why': why,
    if (comm case final v1?) 'comm': v1.value,
  };

  @override
  String toString() => 'FeatureHolder(holder, user, pid, start, since, why, comm)';
}

/// The answer of Folder.
final class FolderAnswer {
  const FolderAnswer({
    required this.path,
    this.parent,
    required this.home,
    required this.checkout,
    required this.entries,
    this.next,
  });

  factory FolderAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return FolderAnswer(
      path: members.required('path', Members.text),
      parent: members.optional('parent', Members.text),
      home: members.required('home', Members.text),
      checkout: members.required('checkout', Members.flag),
      entries: members.required('entries', Members.listOf(FolderEntry.fromJson)),
      next: members.optional('next', Members.whole),
    );
  }

  /// The folder as it was named, without . and .. in it; a link in it stays.
  final String path;

  /// The folder above it, absent for the root.
  final String? parent;

  /// The account's home.
  final String home;

  /// Whether the folder is itself a checkout.
  final bool checkout;

  final List<FolderEntry> entries;

  final int? next;

  Map<String, Object?> toJson() => {
    'path': path,
    'parent': ?parent,
    'home': home,
    'checkout': checkout,
    'entries': [for (final e1 in entries) e1.toJson()],
    'next': ?next,
  };

  @override
  String toString() => 'FolderAnswer(path, parent, home, checkout, entries, next)';
}

/// One folder in a folder.
final class FolderEntry {
  const FolderEntry({
    required this.name,
    required this.path,
    required this.checkout,
    required this.link,
    required this.readable,
  });

  factory FolderEntry.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return FolderEntry(
      name: members.required('name', Members.text),
      path: members.required('path', Members.text),
      checkout: members.required('checkout', Members.flag),
      link: members.required('link', Members.flag),
      readable: members.required('readable', Members.flag),
    );
  }

  final String name;

  final String path;

  /// Whether it holds a .git, a worktree's file too. False when the account cannot open it.
  final bool checkout;

  /// Whether it is a link to a folder.
  final bool link;

  /// Whether the account can open it and list what is in it.
  final bool readable;

  Map<String, Object?> toJson() => {
    'name': name,
    'path': path,
    'checkout': checkout,
    'link': link,
    'readable': readable,
  };

  @override
  String toString() => 'FolderEntry(name, path, checkout, link, readable)';
}

/// The known words; a later version may add one.
abstract final class FolderReason {
  static const notThere = 'NOT_THERE';
  static const noFolder = 'NO_FOLDER';
  static const noAccess = 'NO_ACCESS';
  static const noCheckout = 'NO_CHECKOUT';

  static const values = [notThere, noFolder, noAccess, noCheckout];
}

/// The request of Folder.
final class FolderRequest {
  const FolderRequest({this.path, this.hidden, this.from});

  factory FolderRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return FolderRequest(
      path: members.optional('path', Members.text),
      hidden: members.optional('hidden', Members.flag),
      from: members.optional('from', Members.whole),
    );
  }

  final String? path;

  /// Whether folders whose name begins with a dot are listed too. Absent: they are not.
  final bool? hidden;

  final int? from;

  Map<String, Object?> toJson() => {'path': ?path, 'hidden': ?hidden, 'from': ?from};

  @override
  String toString() => 'FolderRequest(path, hidden, from)';
}

/// The answer of Installation.
final class InstallationAnswer {
  const InstallationAnswer({required this.kind, required this.features});

  factory InstallationAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return InstallationAnswer(
      kind: members.required('kind', Members.text),
      features: members.required('features', Members.listOf(InstalledFeature.fromJson)),
    );
  }

  /// minimal (no host.yml), local or host.
  final String kind;

  /// Each feature this Porelo knows once, in a fixed order: matrix, forge, kvm, vm-pool, filter and gvisor. A later
  /// Porelo may know more, and one from before knows fewer: pass over a name you do not know.
  final List<InstalledFeature> features;

  Map<String, Object?> toJson() => {
    'kind': kind,
    'features': [for (final e1 in features) e1.toJson()],
  };

  @override
  String toString() => 'InstallationAnswer(kind, features)';
}

/// The request of Installation.
final class InstallationRequest {
  const InstallationRequest();

  factory InstallationRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const InstallationRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'InstallationRequest()';
}

/// One feature of the installation.
final class InstalledFeature {
  const InstalledFeature({
    required this.name,
    required this.state,
    this.stopped,
    this.reason,
    required this.before,
    required this.missing,
    required this.holders,
  });

  factory InstalledFeature.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return InstalledFeature(
      name: members.required('name', Members.text),
      state: members.required('state', Members.text),
      stopped: members.optional('stopped', Members.text),
      reason: members.optional('reason', Members.text),
      before: members.required('before', Members.flag),
      missing: members.required('missing', Members.listOf(Members.text)),
      holders: members.required('holders', Members.listOf(FeatureHolder.fromJson)),
    );
  }

  final String name;

  /// installed all of it is there (before says whether Porelo set it up) absent not there: never installed, or its
  /// removal ended installing a run that holds the installation lock is installing it removing a run that holds the
  /// installation lock is taking it out partial part of it is there: a run stopped halfway (stopped says where), or,
  /// without stopped, Porelo set nothing up there yet, the filter's package is not wholly installed, or gVisor's
  /// release is older than this Porelo accepts unread it cannot be known: the entry failed, a record, the holders or
  /// the package database could not be read, or gVisor's files could not or are not root's alone (reason says why);
  /// never taken for absent
  final String state;

  /// For partial after a run that stopped halfway: installing or removing, what the stopped run was doing.
  final String? stopped;

  /// For unread: why, naming what could not be read.
  final String? reason;

  /// Whether every part of it stood on this machine before Porelo, which then takes nothing of it out. Always false
  /// where no entry is installed.
  final bool before;

  /// For partial: the parts that are not there, in words to show; empty for every other state.
  final List<String> missing;

  /// Every process that holds the feature's lock, as porelo feature holders --json gives them; empty unless installed.
  final List<FeatureHolder> holders;

  Map<String, Object?> toJson() => {
    'name': name,
    'state': state,
    'stopped': ?stopped,
    'reason': ?reason,
    'before': before,
    'missing': missing,
    'holders': [for (final e1 in holders) e1.toJson()],
  };

  @override
  String toString() => 'InstalledFeature(name, state, stopped, reason, before, missing, holders)';
}

/// One path tighten did not change.
final class LeftLoose {
  const LeftLoose({required this.path, required this.reason});

  factory LeftLoose.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LeftLoose(path: members.required('path', Members.text), reason: members.required('reason', Members.text));
  }

  final String path;

  /// LINK it is a link by now, and changing it would follow the link REFUSED another uid owns it, or the file system
  /// refused GONE it went away after it was found, which leaves nothing to read
  final String reason;

  Map<String, Object?> toJson() => {'path': path, 'reason': reason};

  @override
  String toString() => 'LeftLoose(path, reason)';
}

/// The answer of Limits.
final class LimitsAnswer {
  const LimitsAnswer({
    required this.line,
    required this.services,
    required this.machines,
    required this.polling,
    required this.retries,
  });

  factory LimitsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LimitsAnswer(
      line: members.required('line', Members.text),
      services: members.required('services', Members.fraction),
      machines: members.required('machines', Members.fraction),
      polling: members.required('polling', Members.fraction),
      retries: members.required('retries', Members.fraction),
    );
  }

  /// The limits line, all four in the order services, machines, polling, retries, each with at least one digit after
  /// its dot: services=1.0,machines=1.0,polling=1.0,retries=1.0
  final String line;

  final double services;

  final double machines;

  final double polling;

  final double retries;

  Map<String, Object?> toJson() => {
    'line': line,
    'services': services,
    'machines': machines,
    'polling': polling,
    'retries': retries,
  };

  @override
  String toString() => 'LimitsAnswer(line, services, machines, polling, retries)';
}

/// The request of Limits.
final class LimitsRequest {
  const LimitsRequest();

  factory LimitsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const LimitsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'LimitsRequest()';
}

/// The answer of McpMethods.
final class McpMethodsAnswer {
  const McpMethodsAnswer({required this.never});

  factory McpMethodsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return McpMethodsAnswer(never: members.required('never', Members.listOf(Members.text)));
  }

  final List<String> never;

  Map<String, Object?> toJson() => {'never': never};

  @override
  String toString() => 'McpMethodsAnswer(never)';
}

/// The request of McpMethods.
final class McpMethodsRequest {
  const McpMethodsRequest();

  factory McpMethodsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const McpMethodsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'McpMethodsRequest()';
}

/// The answer of Node.
final class NodeAnswer {
  const NodeAnswer({required this.id, this.matrixPort, this.matrixPortRefused});

  factory NodeAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return NodeAnswer(
      id: members.required('id', Members.text),
      matrixPort: members.optional('matrixPort', Members.whole),
      matrixPortRefused: members.optional('matrixPortRefused', Members.text),
    );
  }

  /// Stable across restarts, and unique to this node. Random, and derived from nothing: it says only whether two
  /// connections lead to the same place.
  ///
  /// A node is an OS user with a daemon, not a machine, so two accounts on one host answer differently here - which is
  /// the case a hostname gets wrong.
  final String id;

  /// The port, 1024 to 65535, the person's Matrix client signs in at (http://localhost:<port>), read at each call from
  /// what the local installation set for this account's person. Absent when it set none, or set it for another person.
  final int? matrixPort;

  /// Why a port that was set is not answered, naming its file. Absent otherwise; never beside matrixPort.
  final String? matrixPortRefused;

  Map<String, Object?> toJson() => {'id': id, 'matrixPort': ?matrixPort, 'matrixPortRefused': ?matrixPortRefused};

  @override
  String toString() => 'NodeAnswer(id, matrixPort, matrixPortRefused)';
}

/// The request of Node.
final class NodeRequest {
  const NodeRequest();

  factory NodeRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const NodeRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'NodeRequest()';
}

/// One thing outside Porelo that a task depends on.
final class Probe {
  const Probe({required this.name, required this.state, required this.detail, required this.action});

  factory Probe.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Probe(
      name: members.required('name', Members.text),
      state: members.required('state', Members.text),
      detail: members.required('detail', Members.text),
      action: members.required('action', Members.text),
    );
  }

  /// What is being reported, as an operator would name it.
  final String name;

  /// OK, DEGRADED, MISSING or UNKNOWN. UNKNOWN is its own state rather than the good case: a probe that guesses well is
  /// indistinguishable from one that works.
  final String state;

  /// What was found, in one line.
  final String detail;

  /// The single next action. "" only when the state is OK - a probe that fails and names nothing to do about it cannot
  /// be constructed on this side, so an interface may render this without checking whether it is there.
  final String action;

  Map<String, Object?> toJson() => {'name': name, 'state': state, 'detail': detail, 'action': action};

  @override
  String toString() => 'Probe(name, state, detail, action)';
}

/// The answer of Process.
final class ProcessAnswer {
  const ProcessAnswer({required this.pid, required this.executable});

  factory ProcessAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProcessAnswer(
      pid: members.required('pid', Members.whole),
      executable: members.required('executable', Members.text),
    );
  }

  /// Its process id; under systemd, the unit's MainPID.
  final int pid;

  /// Where /proc/self/exe points. Ends in " (deleted)" once the file it started from was replaced.
  final String executable;

  Map<String, Object?> toJson() => {'pid': pid, 'executable': executable};

  @override
  String toString() => 'ProcessAnswer(pid, executable)';
}

/// The request of Process.
final class ProcessRequest {
  const ProcessRequest();

  factory ProcessRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const ProcessRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'ProcessRequest()';
}

/// The answer of Tighten.
final class TightenAnswer {
  const TightenAnswer({required this.found, required this.changes, required this.left});

  factory TightenAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TightenAnswer(
      found: members.required('found', Members.whole),
      changes: members.required('changes', Members.listOf(TightenedPath.fromJson)),
      left: members.required('left', Members.listOf(LeftLoose.fromJson)),
    );
  }

  /// How many paths were found loose.
  final int found;

  /// Each path tightened, or to be in a dry run, parents first.
  final List<TightenedPath> changes;

  /// Each path found loose and not changed, or that would not be. Never left out in silence.
  final List<LeftLoose> left;

  Map<String, Object?> toJson() => {
    'found': found,
    'changes': [for (final e1 in changes) e1.toJson()],
    'left': [for (final e1 in left) e1.toJson()],
  };

  @override
  String toString() => 'TightenAnswer(found, changes, left)';
}

/// The request of Tighten.
final class TightenRequest {
  const TightenRequest({required this.dryRun});

  factory TightenRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TightenRequest(dryRun: members.required('dryRun', Members.flag));
  }

  final bool dryRun;

  Map<String, Object?> toJson() => {'dryRun': dryRun};

  @override
  String toString() => 'TightenRequest(dryRun)';
}

/// One path and its mode before and after, as rw-r--r--.
final class TightenedPath {
  const TightenedPath({required this.path, required this.from, required this.to});

  factory TightenedPath.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TightenedPath(
      path: members.required('path', Members.text),
      from: members.required('from', Members.text),
      to: members.required('to', Members.text),
    );
  }

  final String path;

  final String from;

  final String to;

  Map<String, Object?> toJson() => {'path': path, 'from': from, 'to': to};

  @override
  String toString() => 'TightenedPath(path, from, to)';
}
