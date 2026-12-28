/// The contract Setup 1.1.
///
/// What porelo's setup script says and writes: what a run changed, what is on a machine, what stands before Porelo is
/// taken off, and the record of what was added to the machine. The script is run as root by a person, by the setup of a
/// server and by the window. It is served over no socket, so this contract has no calls: it holds the documents, and
/// doc/setup.md the command line, the exit codes and the rules of the record.
///
/// Every document is one JSON object on one line. In the answers a kind or a part the reader does not know is shown by
/// its name, never dropped. A line of the record has one exact form, and one in another form is refused.
library;

import 'package:porelo_contracts_wire/wire.dart';

export 'package:porelo_contracts_wire/wire.dart';

/// The contract's name, version, calls.
abstract final class SetupContract {
  static const name = 'Setup';
  static const major = 1, minor = 1;

  static const calls = <ContractCall>[];
}

/// A line of the record: an account that was made.
final class AddedAccount {
  const AddedAccount({required this.v, required this.by, required this.kind, required this.name, required this.uid});

  factory AddedAccount.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AddedAccount(
      v: members.required('v', Members.whole),
      by: members.required('by', Members.text),
      kind: members.required('kind', Members.text),
      name: members.required('name', Members.text),
      uid: members.required('uid', Members.whole),
    );
  }

  final int v;

  /// One of [Writer], or a word this code does not know.
  final String by;

  /// One of [AddedAccountKind], or a word this code does not know.
  final String kind;

  final String name;

  /// The uid the script chose for it. An account of this name with another uid is not the one it made.
  final int uid;

  Map<String, Object?> toJson() => {'v': v, 'by': by, 'kind': kind, 'name': name, 'uid': uid};

  @override
  String toString() => 'AddedAccount(v, by, kind, name, uid)';
}

/// The known words; a later version may add one.
abstract final class AddedAccountKind {
  static const account = 'account';

  static const values = [account];
}

/// A line of the record: the firewall that was closed.
final class AddedFirewall {
  const AddedFirewall({required this.v, required this.by, required this.kind, required this.path, required this.unit});

  factory AddedFirewall.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AddedFirewall(
      v: members.required('v', Members.whole),
      by: members.required('by', Members.text),
      kind: members.required('kind', Members.text),
      path: members.required('path', Members.text),
      unit: members.required('unit', Members.text),
    );
  }

  final int v;

  /// One of [Writer], or a word this code does not know.
  final String by;

  /// One of [AddedFirewallKind], or a word this code does not know.
  final String kind;

  /// The absolute path of the writer's own rule file.
  final String path;

  /// The writer's own unit that loads it.
  final String unit;

  Map<String, Object?> toJson() => {'v': v, 'by': by, 'kind': kind, 'path': path, 'unit': unit};

  @override
  String toString() => 'AddedFirewall(v, by, kind, path, unit)';
}

/// The known words; a later version may add one.
abstract final class AddedFirewallKind {
  static const firewall = 'firewall';

  static const values = [firewall];
}

/// A line of the record: a group that was made.
final class AddedGroup {
  const AddedGroup({required this.v, required this.by, required this.kind, required this.name});

  factory AddedGroup.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AddedGroup(
      v: members.required('v', Members.whole),
      by: members.required('by', Members.text),
      kind: members.required('kind', Members.text),
      name: members.required('name', Members.text),
    );
  }

  final int v;

  /// One of [Writer], or a word this code does not know.
  final String by;

  /// One of [AddedGroupKind], or a word this code does not know.
  final String kind;

  final String name;

  Map<String, Object?> toJson() => {'v': v, 'by': by, 'kind': kind, 'name': name};

  @override
  String toString() => 'AddedGroup(v, by, kind, name)';
}

/// The known words; a later version may add one.
abstract final class AddedGroupKind {
  static const group = 'group';

  static const values = [group];
}

/// A line of the record: linger, which was switched on for an account.
final class AddedLinger {
  const AddedLinger({required this.v, required this.by, required this.kind, required this.account});

  factory AddedLinger.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AddedLinger(
      v: members.required('v', Members.whole),
      by: members.required('by', Members.text),
      kind: members.required('kind', Members.text),
      account: members.required('account', Members.text),
    );
  }

  final int v;

  /// One of [Writer], or a word this code does not know.
  final String by;

  /// One of [AddedLingerKind], or a word this code does not know.
  final String kind;

  final String account;

  Map<String, Object?> toJson() => {'v': v, 'by': by, 'kind': kind, 'account': account};

  @override
  String toString() => 'AddedLinger(v, by, kind, account)';
}

/// The known words; a later version may add one.
abstract final class AddedLingerKind {
  static const linger = 'linger';

  static const values = [linger];
}

/// A line of the record: an account that was put into a group.
final class AddedMember {
  const AddedMember({
    required this.v,
    required this.by,
    required this.kind,
    required this.group,
    required this.account,
  });

  factory AddedMember.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AddedMember(
      v: members.required('v', Members.whole),
      by: members.required('by', Members.text),
      kind: members.required('kind', Members.text),
      group: members.required('group', Members.text),
      account: members.required('account', Members.text),
    );
  }

  final int v;

  /// One of [Writer], or a word this code does not know.
  final String by;

  /// One of [AddedMemberKind], or a word this code does not know.
  final String kind;

  final String group;

  final String account;

  Map<String, Object?> toJson() => {'v': v, 'by': by, 'kind': kind, 'group': group, 'account': account};

  @override
  String toString() => 'AddedMember(v, by, kind, group, account)';
}

/// The known words; a later version may add one.
abstract final class AddedMemberKind {
  static const member = 'member';

  static const values = [member];
}

/// A line of the record: a package that was not installed before, a dependency included.
final class AddedPackage {
  const AddedPackage({required this.v, required this.by, required this.kind, required this.name});

  factory AddedPackage.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AddedPackage(
      v: members.required('v', Members.whole),
      by: members.required('by', Members.text),
      kind: members.required('kind', Members.text),
      name: members.required('name', Members.text),
    );
  }

  final int v;

  /// One of [Writer], or a word this code does not know.
  final String by;

  /// One of [AddedPackageKind], or a word this code does not know.
  final String kind;

  final String name;

  Map<String, Object?> toJson() => {'v': v, 'by': by, 'kind': kind, 'name': name};

  @override
  String toString() => 'AddedPackage(v, by, kind, name)';
}

/// The known words; a later version may add one.
abstract final class AddedPackageKind {
  static const package = 'package';

  static const values = [package];
}

/// A line of the record: one file of the package source, its list or its key.
final class AddedSource {
  const AddedSource({required this.v, required this.by, required this.kind, required this.path});

  factory AddedSource.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AddedSource(
      v: members.required('v', Members.whole),
      by: members.required('by', Members.text),
      kind: members.required('kind', Members.text),
      path: members.required('path', Members.text),
    );
  }

  final int v;

  /// One of [Writer], or a word this code does not know.
  final String by;

  /// One of [AddedSourceKind], or a word this code does not know.
  final String kind;

  /// The file's absolute path.
  final String path;

  Map<String, Object?> toJson() => {'v': v, 'by': by, 'kind': kind, 'path': path};

  @override
  String toString() => 'AddedSource(v, by, kind, path)';
}

/// The known words; a later version may add one.
abstract final class AddedSourceKind {
  static const source = 'source';

  static const values = [source];
}

/// A line of the record: the machine's SSH settings, which hold for every account.
final class AddedSsh {
  const AddedSsh({
    required this.v,
    required this.by,
    required this.kind,
    required this.path,
    required this.passwords,
    required this.root,
  });

  factory AddedSsh.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AddedSsh(
      v: members.required('v', Members.whole),
      by: members.required('by', Members.text),
      kind: members.required('kind', Members.text),
      path: members.required('path', Members.text),
      passwords: members.required('passwords', Members.text),
      root: members.required('root', Members.text),
    );
  }

  final int v;

  /// One of [Writer], or a word this code does not know.
  final String by;

  /// One of [AddedSshKind], or a word this code does not know.
  final String kind;

  /// The absolute path of the writer's own drop-in.
  final String path;

  /// What `sshd -T` said before for passwordauthentication; for a person to read.
  final String passwords;

  /// What `sshd -T` said before for permitrootlogin, such as prohibit-password or without-password; for a person to
  /// read.
  final String root;

  Map<String, Object?> toJson() => {'v': v, 'by': by, 'kind': kind, 'path': path, 'passwords': passwords, 'root': root};

  @override
  String toString() => 'AddedSsh(v, by, kind, path, passwords, root)';
}

/// The known words; a later version may add one.
abstract final class AddedSshKind {
  static const ssh = 'ssh';

  static const values = [ssh];
}

/// A line of the record: one range of subordinate ids in one of the two files.
final class AddedSubids {
  const AddedSubids({
    required this.v,
    required this.by,
    required this.kind,
    required this.account,
    required this.ids,
    required this.from,
    required this.count,
  });

  factory AddedSubids.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AddedSubids(
      v: members.required('v', Members.whole),
      by: members.required('by', Members.text),
      kind: members.required('kind', Members.text),
      account: members.required('account', Members.text),
      ids: members.required('ids', Members.text),
      from: members.required('from', Members.whole),
      count: members.required('count', Members.whole),
    );
  }

  final int v;

  /// One of [Writer], or a word this code does not know.
  final String by;

  /// One of [AddedSubidsKind], or a word this code does not know.
  final String kind;

  final String account;

  /// uid for /etc/subuid, gid for /etc/subgid.
  ///
  /// One of [IdFile], or a word this code does not know.
  final String ids;

  final int from;

  final int count;

  Map<String, Object?> toJson() => {
    'v': v,
    'by': by,
    'kind': kind,
    'account': account,
    'ids': ids,
    'from': from,
    'count': count,
  };

  @override
  String toString() => 'AddedSubids(v, by, kind, account, ids, from, count)';
}

/// The known words; a later version may add one.
abstract final class AddedSubidsKind {
  static const subids = 'subids';

  static const values = [subids];
}

/// One thing that blocks the taking off. Which members it has, its kind says.
final class Blocking {
  const Blocking({required this.kind, this.account, this.project, this.task, this.name, this.count, this.part});

  factory Blocking.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Blocking(
      kind: members.required('kind', Members.text),
      account: members.optional('account', Members.text),
      project: members.optional('project', Members.text),
      task: members.optional('task', Members.text),
      name: members.optional('name', Members.text),
      count: members.optional('count', Members.whole),
      part: members.optional('part', Members.text),
    );
  }

  /// - task: a task runs; `account`, `name`.
  /// - commits: commits wait for a release; `account`, `project`, `task`, `count`.
  /// - unpushed: commits in a checkout were never pushed; `account`, `project`, `count`.
  /// - used: another account still uses Porelo, and --only-account was not given; `account`.
  /// - membership: a person is still a member on an organization's server, other than as its host administrator alone;
  /// `account`.
  /// - project: a project's work is not at its central forge; `name`.
  /// - feature: somebody still holds a feature of the server; `name`.
  /// - login: an account that stays, named in `name`, cannot log in with a key, so nobody could reach the server
  /// afterwards.
  /// - session: the taking off was started from a login of an account that goes, and would end itself; `account`.
  /// - unanswered: a part could not say what it holds; `part`.
  ///
  /// One of [BlockingKind], or a word this code does not know.
  final String kind;

  final String? account;

  final String? project;

  final String? task;

  /// The name of the task, the project, the feature or the account that cannot log in.
  final String? name;

  /// How many commits; absent where that is not known, or where what waits is no commit.
  final int? count;

  /// Who did not answer: `porelo-host`, or `account:` and the account's name.
  final String? part;

  Map<String, Object?> toJson() => {
    'kind': kind,
    'account': ?account,
    'project': ?project,
    'task': ?task,
    'name': ?name,
    'count': ?count,
    'part': ?part,
  };

  @override
  String toString() => 'Blocking(kind, account, project, task, name, count, part)';
}

/// The known words; a later version may add one.
abstract final class BlockingKind {
  static const task = 'task';
  static const commits = 'commits';
  static const unpushed = 'unpushed';
  static const used = 'used';
  static const membership = 'membership';
  static const project = 'project';
  static const feature = 'feature';
  static const login = 'login';
  static const session = 'session';
  static const unanswered = 'unanswered';

  static const values = [task, commits, unpushed, used, membership, project, feature, login, session, unanswered];
}

/// The known words; a later version may add one.
abstract final class ChangedPart {
  static const packages = 'packages';
  static const key = 'key';
  static const source = 'source';
  static const porelo = 'porelo';
  static const filter = 'filter';
  static const with_ = 'with';
  static const gvisor = 'gvisor';
  static const account = 'account';
  static const linger = 'linger';
  static const subids = 'subids';
  static const betweenUsers = 'between-users';
  static const drop = 'drop';
  static const firewall = 'firewall';
  static const ssh = 'ssh';

  static const values = [
    packages,
    key,
    source,
    porelo,
    filter,
    with_,
    gvisor,
    account,
    linger,
    subids,
    betweenUsers,
    drop,
    firewall,
    ssh,
  ];
}

/// One thing that is removed. Which members it has, its kind says.
final class Going {
  const Going({required this.kind, this.name, this.group, this.account});

  factory Going.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Going(
      kind: members.required('kind', Members.text),
      name: members.optional('name', Members.text),
      group: members.optional('group', Members.text),
      account: members.optional('account', Members.text),
    );
  }

  /// - package: `name`.
  /// - source: the package source with its key, once; no member.
  /// - linger: `account`.
  /// - subids: the subordinate ids of an account, once for both files; `account`.
  /// - group: `name`.
  /// - member: an account's place in a group; `group`, `account`.
  /// - feature: `name`, one of setup, telemetry, matrix, forge, kvm, vm-pool, filter and gvisor, or a later one.
  ///
  /// One of [GoingKind], or a word this code does not know.
  final String kind;

  final String? name;

  final String? group;

  final String? account;

  Map<String, Object?> toJson() => {'kind': kind, 'name': ?name, 'group': ?group, 'account': ?account};

  @override
  String toString() => 'Going(kind, name, group, account)';
}

/// The known words; a later version may add one.
abstract final class GoingKind {
  static const package = 'package';
  static const source = 'source';
  static const linger = 'linger';
  static const subids = 'subids';
  static const group = 'group';
  static const member = 'member';
  static const feature = 'feature';

  static const values = [package, source, linger, subids, group, member, feature];
}

/// The known words; a later version may add one.
abstract final class IdFile {
  static const uid = 'uid';
  static const gid = 'gid';

  static const values = [uid, gid];
}

/// What is on a machine, as --inspect prints it. What cannot be read is left out, and never told as absent.
final class InspectAnswer {
  const InspectAnswer({
    required this.v,
    required this.system,
    required this.supported,
    required this.systemd,
    this.processors,
    this.memory,
    this.freeDisk,
    this.porelo,
    this.accounts,
  });

  factory InspectAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return InspectAnswer(
      v: members.required('v', Members.whole),
      system: members.required('system', OperatingSystem.fromJson),
      supported: members.required('supported', Members.flag),
      systemd: members.required('systemd', Members.flag),
      processors: members.optional('processors', Members.whole),
      memory: members.optional('memory', Members.whole),
      freeDisk: members.optional('freeDisk', Members.whole),
      porelo: members.optional('porelo', InstalledPorelo.fromJson),
      accounts: members.optional('accounts', Members.listOf(SetUpAccount.fromJson)),
    );
  }

  final int v;

  final OperatingSystem system;

  /// Whether Porelo can be set up on this system.
  final bool supported;

  /// Whether systemd is the running init.
  final bool systemd;

  /// How many processors it has.
  final int? processors;

  /// Its memory in bytes.
  final int? memory;

  /// The free disk in bytes where the accounts' homes lie.
  final int? freeDisk;

  /// The Porelo installed; absent where none is, or where the package manager could not be asked.
  final InstalledPorelo? porelo;

  /// The accounts Porelo runs for; empty where it runs for none. Absent where they cannot be read whole, which is never
  /// read as none.
  final List<SetUpAccount>? accounts;

  Map<String, Object?> toJson() => {
    'v': v,
    'system': system.toJson(),
    'supported': supported,
    'systemd': systemd,
    'processors': ?processors,
    'memory': ?memory,
    'freeDisk': ?freeDisk,
    'porelo': ?porelo?.toJson(),
    if (accounts case final v1?) 'accounts': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() => 'InspectAnswer(v, system, supported, systemd, processors, memory, freeDisk, porelo, accounts)';
}

/// The Porelo installed on the machine.
final class InstalledPorelo {
  const InstalledPorelo({required this.version});

  factory InstalledPorelo.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return InstalledPorelo(version: members.required('version', Members.text));
  }

  /// The version of its package.
  final String version;

  Map<String, Object?> toJson() => {'version': version};

  @override
  String toString() => 'InstalledPorelo(version)';
}

/// One thing that is lost for good. Which members it has, its kind says.
final class Losing {
  const Losing({required this.kind, this.account, this.name});

  factory Losing.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Losing(
      kind: members.required('kind', Members.text),
      account: members.optional('account', Members.text),
      name: members.optional('name', Members.text),
    );
  }

  /// - vault, settings, projects, tasks: Porelo's data in an account, tasks being what they said and printed;
  /// `account`.
  /// - account: an account Porelo made, with everything in it; `name`.
  /// - forge, homeserver, vms, telemetry: the data of a server's feature; no member.
  ///
  /// One of [LosingKind], or a word this code does not know.
  final String kind;

  final String? account;

  final String? name;

  Map<String, Object?> toJson() => {'kind': kind, 'account': ?account, 'name': ?name};

  @override
  String toString() => 'Losing(kind, account, name)';
}

/// The known words; a later version may add one.
abstract final class LosingKind {
  static const vault = 'vault';
  static const settings = 'settings';
  static const projects = 'projects';
  static const tasks = 'tasks';
  static const account = 'account';
  static const forge = 'forge';
  static const homeserver = 'homeserver';
  static const vms = 'vms';
  static const telemetry = 'telemetry';

  static const values = [vault, settings, projects, tasks, account, forge, homeserver, vms, telemetry];
}

/// The operating system, from /etc/os-release.
final class OperatingSystem {
  const OperatingSystem({required this.id, this.version, required this.name, required this.processor});

  factory OperatingSystem.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return OperatingSystem(
      id: members.required('id', Members.text),
      version: members.optional('version', Members.text),
      name: members.required('name', Members.text),
      processor: members.required('processor', Members.text),
    );
  }

  /// Its ID, such as "debian".
  final String id;

  /// Its VERSION_ID, such as "13"; absent where the system names none.
  final String? version;

  /// Its PRETTY_NAME, for a person.
  final String name;

  /// The processor's architecture as `uname -m` says it, such as "x86_64".
  final String processor;

  Map<String, Object?> toJson() => {'id': id, 'version': ?version, 'name': name, 'processor': processor};

  @override
  String toString() => 'OperatingSystem(id, version, name, processor)';
}

/// An account Porelo runs for.
final class SetUpAccount {
  const SetUpAccount({required this.name, this.vault});

  factory SetUpAccount.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SetUpAccount(name: members.required('name', Members.text), vault: members.optional('vault', Members.flag));
  }

  final String name;

  /// Whether its vault is set up; absent where that cannot be read, which is never read as no.
  final bool? vault;

  Map<String, Object?> toJson() => {'name': name, 'vault': ?vault};

  @override
  String toString() => 'SetUpAccount(name, vault)';
}

/// What a run that sets a machine up changed, as --json prints it; with --show, what it would change.
final class SetUpAnswer {
  const SetUpAnswer({required this.v, required this.changed, required this.parts});

  factory SetUpAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SetUpAnswer(
      v: members.required('v', Members.whole),
      changed: members.required('changed', Members.flag),
      parts: members.required('parts', Members.listOf(Members.text)),
    );
  }

  final int v;

  /// Whether anything was changed.
  final bool changed;

  /// The names of what was changed, each once; empty where nothing was.
  ///
  /// One of [ChangedPart], or a word this code does not know.
  final List<String> parts;

  Map<String, Object?> toJson() => {'v': v, 'changed': changed, 'parts': parts};

  @override
  String toString() => 'SetUpAnswer(v, changed, parts)';
}

/// One thing that stays. Which members it has, its kind says.
final class Staying {
  const Staying({required this.kind, this.name, this.group, this.account, required this.why});

  factory Staying.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Staying(
      kind: members.required('kind', Members.text),
      name: members.optional('name', Members.text),
      group: members.optional('group', Members.text),
      account: members.optional('account', Members.text),
      why: members.required('why', Members.text),
    );
  }

  /// - account: the account of a service, such as porelo-forge; `name`.
  /// - every other kind: as Going has it.
  ///
  /// One of [StayingKind], or a word this code does not know.
  final String kind;

  final String? name;

  final String? group;

  final String? account;

  /// before: it was there before Porelo. unrecorded: it was set up before there was a record, so nobody can say whose
  /// it is. used: something that stays still uses it.
  ///
  /// One of [StayingWhy], or a word this code does not know.
  final String why;

  Map<String, Object?> toJson() => {'kind': kind, 'name': ?name, 'group': ?group, 'account': ?account, 'why': why};

  @override
  String toString() => 'Staying(kind, name, group, account, why)';
}

/// The known words; a later version may add one.
abstract final class StayingKind {
  static const package = 'package';
  static const source = 'source';
  static const linger = 'linger';
  static const subids = 'subids';
  static const group = 'group';
  static const member = 'member';
  static const feature = 'feature';
  static const account = 'account';

  static const values = [package, source, linger, subids, group, member, feature, account];
}

/// The known words; a later version may add one.
abstract final class StayingWhy {
  static const before = 'before';
  static const unrecorded = 'unrecorded';
  static const used = 'used';

  static const values = [before, unrecorded, used];
}

/// What stands before Porelo is taken off, as --take-off --show prints it and --take-off where it does not go on. The
/// five lists are always there, each empty where it has nothing to say.
final class TakeOffAnswer {
  const TakeOffAnswer({
    required this.v,
    required this.blocks,
    required this.lost,
    required this.goes,
    required this.stays,
    required this.undo,
  });

  factory TakeOffAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TakeOffAnswer(
      v: members.required('v', Members.whole),
      blocks: members.required('blocks', Members.listOf(Blocking.fromJson)),
      lost: members.required('lost', Members.listOf(Losing.fromJson)),
      goes: members.required('goes', Members.listOf(Going.fromJson)),
      stays: members.required('stays', Members.listOf(Staying.fromJson)),
      undo: members.required('undo', Members.listOf(Members.text)),
    );
  }

  final int v;

  /// What blocks the taking off; while it holds anything, nothing is changed.
  final List<Blocking> blocks;

  /// What is lost for good.
  final List<Losing> lost;

  /// What is removed from the machine.
  final List<Going> goes;

  /// What stays on the machine, and why.
  final List<Staying> stays;

  /// What is undone only when it is asked for, and can be undone now.
  ///
  /// One of [Undoable], or a word this code does not know.
  final List<String> undo;

  Map<String, Object?> toJson() => {
    'v': v,
    'blocks': [for (final e1 in blocks) e1.toJson()],
    'lost': [for (final e1 in lost) e1.toJson()],
    'goes': [for (final e1 in goes) e1.toJson()],
    'stays': [for (final e1 in stays) e1.toJson()],
    'undo': undo,
  };

  @override
  String toString() => 'TakeOffAnswer(v, blocks, lost, goes, stays, undo)';
}

/// The known words; a later version may add one.
abstract final class Undoable {
  static const firewall = 'firewall';
  static const ssh = 'ssh';

  static const values = [firewall, ssh];
}

/// The known words; a later version may add one.
abstract final class Writer {
  static const poreloSetup = 'porelo-setup';
  static const poreloHost = 'porelo-host';

  static const values = [poreloSetup, poreloHost];
}
