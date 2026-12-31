/// The contract Agents 1.1.
///
/// The model providers, models, agents and ecosystems of this machine.
library;

import 'package:porelo_contracts_wire/wire.dart';

import 'common.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart' show AdapterServiceDescribed, CheckImpossibleReason, Git, HostKey, PlaceUnreadableReason;

/// The contract's name, version, calls and errors.
abstract final class AgentsContract {
  static const name = 'Agents';
  static const major = 1, minor = 1;

  static const calls = [
    ContractCall('AgentSignInStart', '/Agents/AgentSignInStart'),
    ContractCall('AgentSignInWait', '/Agents/AgentSignInWait'),
    ContractCall('AgentSignIns', '/Agents/AgentSignIns'),
    ContractCall('Ecosystems', '/Agents/Ecosystems'),
    ContractCall('Installable', '/Agents/Installable'),
    ContractCall('Models', '/Agents/Models'),
    ContractCall('Providers', '/Agents/Providers'),
  ];

  static const errors = [
    ListedError('CheckImpossible', 503),
    ListedError('EcosystemsNotListed', 500),
    ListedError('Failed', 500),
    ListedError('FileNameRefused', 422),
    ListedError('FirstStartRefused', 403),
    ListedError('InvalidParameter', 422),
    ListedError('MethodNotFound', 404),
    ListedError('ModelsFailed', 503),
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
    ListedError('SignInRefused', 403),
    ListedError('StreamRequired', 422),
    ListedError('UnknownForge', 404),
    ListedError('UnknownHostKey', 409),
    ListedError('UpstreamUnreadable', 503),
    ListedError('VaultLocked', 503),
  ];
}

/// Calls Agents. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class AgentsClient {
  AgentsClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// Starts an agent's own login on this machine, at most one per agent: one already running - started here or by
  /// 'porelo vault login' in a terminal - is answered instead, with started false.
  ///
  /// The login is no task. It runs detached, the agent's login in the foreground of the container's terminal under a
  /// holding process that offers no shell and keeps the container until what the login wrote is collected, on the
  /// machine's own network and with the credential being made inside it, so List, Watch and Screen never see it. A
  /// window attaches to it with 'attach', run ON THAT MACHINE in a terminal; closing that terminal ends only the
  /// watching, never the sign-in, which ends with the login or at its 30-minute limit. The container is removed when
  /// the login ends. What the login makes is stored with what opened the vault when it started, under the provider the
  /// agent's sign-in names.
  ///
  /// Returns once the container runs, which the first time includes building the login image; a second call while one
  /// is being prepared returns once that one runs. A login nobody finishes within 30 minutes is stopped and removed.
  Future<AgentSignInStartAnswer> agentSignInStart(AgentSignInStartRequest request) =>
      _caller.once(AgentsContract.name, 'AgentSignInStart', request.toJson(), AgentSignInStartAnswer.fromJson);

  /// Waits until an agent's sign-in ends, at most 30 minutes, and answers whether the vault holds its credential then -
  /// read from the vault, never from how the login exited. At once when none runs: after one that ended here, with its
  /// result; otherwise with what the vault holds.
  Future<AgentSignInWaitAnswer> agentSignInWait(AgentSignInWaitRequest request) =>
      _caller.once(AgentsContract.name, 'AgentSignInWait', request.toJson(), AgentSignInWaitAnswer.fromJson);

  /// Each installed agent's sign-in state, read from the vault once. A batch start asks this once and signs in each
  /// agent that is NOT_SIGNED_IN, one after another, before it starts its tasks.
  Future<AgentSignInsAnswer> agentSignIns(AgentSignInsRequest request) =>
      _caller.once(AgentsContract.name, 'AgentSignIns', request.toJson(), AgentSignInsAnswer.fromJson);

  /// The ecosystem adapters installed on this machine and, for a checkout, what each would place there at a first
  /// start, found as FirstStart finds them: the account's own directory first, then the packaged one, each asked Detect
  /// with the checkout's directory and the person's home. Nothing is looked up (no Resolve, so nothing reaches the
  /// network but an adapter's telemetry), and nothing is written, in the checkout or on the machine. A checkout of
  /// 'default' or of a placed project is asked alike. A checkout in no git repository, or not named by its absolute
  /// path, is FirstStartRefused with NOT_A_CHECKOUT.
  Future<EcosystemsAnswer> ecosystems(EcosystemsRequest request) =>
      _caller.once(AgentsContract.name, 'Ecosystems', request.toJson(), EcosystemsAnswer.fromJson);

  /// What this machine could install, from its own package source.
  ///
  /// Nobody maintains a list: every agent package declares 'Provides: porelo-agent' and every transport 'Provides:
  /// porelo-transport', so the repository is the catalogue and a package published today is offered today. The names
  /// here are always real packages, never the virtual one - a virtual package with several providers cannot be
  /// installed by its own name.
  ///
  /// The message filter is deliberately absent. It is not one of a kind to choose from: it is the one thing without
  /// which nothing leaves, and it is always installed.
  ///
  /// As fresh as the machine's last index refresh, which needs root and is not done here.
  Future<InstallableAnswer> installable(InstallableRequest request) =>
      _caller.once(AgentsContract.name, 'Installable', request.toJson(), InstallableAnswer.fromJson);

  /// The models a provider offers this machine, for a person to pick a start's model from.
  ///
  /// Asked of the provider with the credential the vault holds for it, at the path and in the shape its provider file's
  /// 'models' section names (a provider's paged list, another's with each model's efforts), never with a key a caller
  /// hands over. A provider list wins, including an empty one. Where it gives no list or the ask fails, the selected
  /// agent's declared models for this provider answer instead. Without either list, "none" has no models. A provider
  /// list is kept on this machine for an hour; a provider is asked at most once a minute, one read at a time, and
  /// within that minute its last answer or failure is given again. The agent's static list makes no request, needs no
  /// vault unlock, and is neither kept nor limited per minute; it is available with a shut vault. Read-only: it starts
  /// no task and changes no file.
  Future<ModelsAnswer> models(ModelsRequest request) =>
      _caller.once(AgentsContract.name, 'Models', request.toJson(), ModelsAnswer.fromJson);

  /// Which model providers this machine has, and which of them work could start against.
  ///
  /// The read half of authentication, and it carries no secret: names, kinds and whether something is stored, never a
  /// value.
  ///
  /// Cheap in the ordinary case. It consults the installed agents only when the vault holds a name that is not a
  /// provider's - the one situation where the key below can be an agent's name - so a vault written by a current Porelo
  /// costs nothing extra.
  Future<ProvidersAnswer> providers(ProvidersRequest request) =>
      _caller.once(AgentsContract.name, 'Providers', request.toJson(), ProvidersAnswer.fromJson);
}

/// One installed agent's sign-in on this machine.
final class AgentSignIn {
  const AgentSignIn({required this.agent, required this.state, this.running});

  factory AgentSignIn.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AgentSignIn(
      agent: members.required('agent', Members.text),
      state: members.required('state', Members.text),
      running: members.optional('running', Members.text),
    );
  }

  /// The agent, as Agents names it.
  final String agent;

  /// Whether the vault holds the credential of a provider the agent can use, as a start reads it: SIGNED_IN (of any of
  /// them), NOT_SIGNED_IN (of none), VAULT_LOCKED (shut: unknown until it is opened, never missing) or CANNOT_SAY (no
  /// provider of the agent can be judged).
  final String state;

  /// The container of its sign-in that runs now, from a window or a terminal; "" while one is being prepared and has no
  /// container yet. Absent when none runs.
  final String? running;

  Map<String, Object?> toJson() => {'agent': agent, 'state': state, 'running': ?running};

  @override
  String toString() => 'AgentSignIn(agent, state, running)';
}

/// The answer of AgentSignInStart.
final class AgentSignInStartAnswer {
  const AgentSignInStartAnswer({required this.container, required this.started, required this.attach});

  factory AgentSignInStartAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AgentSignInStartAnswer(
      container: members.required('container', Members.text),
      started: members.required('started', Members.flag),
      attach: members.required('attach', Members.listOf(Members.text)),
    );
  }

  /// The login container, to attach to.
  final String container;

  /// Whether this call started it.
  final bool started;

  /// What to run on that machine to attach to the login.
  final List<String> attach;

  Map<String, Object?> toJson() => {'container': container, 'started': started, 'attach': attach};

  @override
  String toString() => 'AgentSignInStartAnswer(container, started, attach)';
}

/// The request of AgentSignInStart.
final class AgentSignInStartRequest {
  const AgentSignInStartRequest({required this.agent, this.force, this.remote});

  factory AgentSignInStartRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AgentSignInStartRequest(
      agent: members.required('agent', Members.text),
      force: members.optional('force', Members.flag),
      remote: members.optional('remote', Members.flag),
    );
  }

  /// The agent, as Agents names it.
  final String agent;

  /// Signs in although this machine's own agent directory holds an API key. Without it that is SignInRefused with
  /// ALREADY_SIGNED_IN, so the window offers ImportCredential first. A subscription sign-in there does not stop the
  /// login, since it is never copied.
  final bool? force;

  /// Whether the person reaches this machine from another one. A LOOPBACK sign-in is then refused with
  /// LOOPBACK_OVER_SSH: its redirect to this machine cannot reach their browser.
  final bool? remote;

  Map<String, Object?> toJson() => {'agent': agent, 'force': ?force, 'remote': ?remote};

  @override
  String toString() => 'AgentSignInStartRequest(agent, force, remote)';
}

/// The answer of AgentSignInWait.
final class AgentSignInWaitAnswer {
  const AgentSignInWaitAnswer({required this.stored, required this.reason});

  factory AgentSignInWaitAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AgentSignInWaitAnswer(
      stored: members.required('stored', Members.flag),
      reason: members.required('reason', Members.text),
    );
  }

  /// Whether the vault holds the agent's credential now.
  final bool stored;

  /// Why not: the sign-in's outcome (NOTHING_TO_COLLECT, FAILED, NO_PROVIDER, ...), VAULT_LOCKED, NOT_SIGNED_IN,
  /// CANNOT_SAY, NONE_RUNNING or TIMED_OUT; "" when stored.
  final String reason;

  Map<String, Object?> toJson() => {'stored': stored, 'reason': reason};

  @override
  String toString() => 'AgentSignInWaitAnswer(stored, reason)';
}

/// The request of AgentSignInWait.
final class AgentSignInWaitRequest {
  const AgentSignInWaitRequest({required this.agent});

  factory AgentSignInWaitRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AgentSignInWaitRequest(agent: members.required('agent', Members.text));
  }

  final String agent;

  Map<String, Object?> toJson() => {'agent': agent};

  @override
  String toString() => 'AgentSignInWaitRequest(agent)';
}

/// The answer of AgentSignIns.
final class AgentSignInsAnswer {
  const AgentSignInsAnswer({required this.signIns});

  factory AgentSignInsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AgentSignInsAnswer(signIns: members.required('signIns', Members.listOf(AgentSignIn.fromJson)));
  }

  final List<AgentSignIn> signIns;

  Map<String, Object?> toJson() => {
    'signIns': [for (final e1 in signIns) e1.toJson()],
  };

  @override
  String toString() => 'AgentSignInsAnswer(signIns)';
}

/// The request of AgentSignIns.
final class AgentSignInsRequest {
  const AgentSignInsRequest();

  factory AgentSignInsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const AgentSignInsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'AgentSignInsRequest()';
}

/// An installed ecosystem adapter, as its executable describes itself.
final class Ecosystem {
  const Ecosystem({required this.name, required this.executable, this.adapter, this.services, this.git, this.refusal});

  factory Ecosystem.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Ecosystem(
      name: members.required('name', Members.text),
      executable: members.required('executable', Members.text),
      adapter: members.optional('adapter', Members.text),
      services: members.optional('services', Members.listOf(AdapterServiceDescribed.fromJson)),
      git: members.optional('git', Git.fromJson),
      refusal: members.optional('refusal', Members.text),
    );
  }

  /// Its executable's file name, which is the ecosystem it serves.
  final String name;

  /// Where it is installed.
  final String executable;

  /// What it calls itself in its describe, which names the ecosystem it serves. Absent when it is refused.
  final String? adapter;

  /// The services its describe names, each with its contract, version and functions. Absent when it is refused.
  final List<AdapterServiceDescribed>? services;

  /// Where it hosts git, when it does. Absent otherwise.
  final Git? git;

  /// Why it cannot be used, in words. Absent when it can.
  final String? refusal;

  Map<String, Object?> toJson() => {
    'name': name,
    'executable': executable,
    'adapter': ?adapter,
    if (services case final v1?) 'services': [for (final e2 in v1) e2.toJson()],
    'git': ?git?.toJson(),
    'refusal': ?refusal,
  };

  @override
  String toString() => 'Ecosystem(name, executable, adapter, services, git, refusal)';
}

/// A settings file an adapter would have placed in a task: its path, relative to the task user's home, and whether only
/// that user may read it. Never what it holds, which may be a credential.
final class EcosystemFile {
  const EcosystemFile({required this.path, required this.ownerOnly});

  factory EcosystemFile.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EcosystemFile(
      path: members.required('path', Members.text),
      ownerOnly: members.required('ownerOnly', Members.flag),
    );
  }

  final String path;

  final bool ownerOnly;

  Map<String, Object?> toJson() => {'path': path, 'ownerOnly': ownerOnly};

  @override
  String toString() => 'EcosystemFile(path, ownerOnly)';
}

/// One value an adapter recognized, as the contract Ecosystem's Finding has it.
final class EcosystemFinding {
  const EcosystemFinding({
    required this.part,
    required this.key,
    required this.value,
    required this.file,
    required this.line,
    required this.origin,
    required this.unknown,
    required this.note,
  });

  factory EcosystemFinding.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EcosystemFinding(
      part: members.required('part', Members.text),
      key: members.required('key', Members.text),
      value: members.required('value', Members.text),
      file: members.required('file', Members.text),
      line: members.required('line', Members.whole),
      origin: members.required('origin', Members.text),
      unknown: members.required('unknown', Members.flag),
      note: members.required('note', Members.text),
    );
  }

  /// TOOLS, RULES or VIEW.
  final String part;

  final String key;

  final String value;

  /// Where it is set; "" with line 0 when it comes from no file.
  final String file;

  final int line;

  /// YOURS, CHECKOUT or MACHINE: who wrote it.
  final String origin;

  /// Whether it is set where it cannot be read without running something.
  final bool unknown;

  final String note;

  Map<String, Object?> toJson() => {
    'part': part,
    'key': key,
    'value': value,
    'file': file,
    'line': line,
    'origin': origin,
    'unknown': unknown,
    'note': note,
  };

  @override
  String toString() => 'EcosystemFinding(part, key, value, file, line, origin, unknown, note)';
}

/// What one adapter answers for a checkout. Every text an adapter wrote is made printable.
final class EcosystemPlacing {
  const EcosystemPlacing({
    required this.ecosystem,
    required this.outcome,
    required this.findings,
    required this.unplaced,
    required this.files,
    required this.note,
  });

  factory EcosystemPlacing.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EcosystemPlacing(
      ecosystem: members.required('ecosystem', Members.text),
      outcome: members.required('outcome', Members.text),
      findings: members.required('findings', Members.listOf(EcosystemFinding.fromJson)),
      unplaced: members.required('unplaced', Members.listOf(EcosystemUnplaced.fromJson)),
      files: members.required('files', Members.listOf(EcosystemFile.fromJson)),
      note: members.required('note', Members.text),
    );
  }

  /// The adapter's name, as in Ecosystem.
  final String ecosystem;

  /// DETECTED (it recognized something), NOT_RECOGNIZED (nothing of its tool is there), UNREADABLE (a file it needs
  /// cannot be read; note says which) or FAILED (it did not answer, or answered no detection).
  final String outcome;

  /// What it recognized, as it goes into a first start's draft. Empty unless DETECTED.
  final List<EcosystemFinding> findings;

  /// What it read and can place in no part, with its words. Empty unless DETECTED.
  final List<EcosystemUnplaced> unplaced;

  /// The settings files a first start places from it in a task. Empty today: a first start asks no adapter's Configure.
  final List<EcosystemFile> files;

  /// What a first start says of an UNREADABLE or FAILED adapter, or "".
  final String note;

  Map<String, Object?> toJson() => {
    'ecosystem': ecosystem,
    'outcome': outcome,
    'findings': [for (final e1 in findings) e1.toJson()],
    'unplaced': [for (final e1 in unplaced) e1.toJson()],
    'files': [for (final e1 in files) e1.toJson()],
    'note': note,
  };

  @override
  String toString() => 'EcosystemPlacing(ecosystem, outcome, findings, unplaced, files, note)';
}

/// Something an adapter read and can place in no part.
final class EcosystemUnplaced {
  const EcosystemUnplaced({required this.file, required this.line, required this.note});

  factory EcosystemUnplaced.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EcosystemUnplaced(
      file: members.required('file', Members.text),
      line: members.required('line', Members.whole),
      note: members.required('note', Members.text),
    );
  }

  final String file;

  final int line;

  final String note;

  Map<String, Object?> toJson() => {'file': file, 'line': line, 'note': note};

  @override
  String toString() => 'EcosystemUnplaced(file, line, note)';
}

/// The answer of Ecosystems.
final class EcosystemsAnswer {
  const EcosystemsAnswer({required this.ecosystems, this.placing});

  factory EcosystemsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EcosystemsAnswer(
      ecosystems: members.required('ecosystems', Members.listOf(Ecosystem.fromJson)),
      placing: members.optional('placing', Members.listOf(EcosystemPlacing.fromJson)),
    );
  }

  /// Every installed adapter by name, one refused included, which is never asked about a checkout.
  final List<Ecosystem> ecosystems;

  /// With a checkout: one entry per adapter that is not refused, in the order a first start asks them. Absent without.
  final List<EcosystemPlacing>? placing;

  Map<String, Object?> toJson() => {
    'ecosystems': [for (final e1 in ecosystems) e1.toJson()],
    if (placing case final v1?) 'placing': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() => 'EcosystemsAnswer(ecosystems, placing)';
}

/// The request of Ecosystems.
final class EcosystemsRequest {
  const EcosystemsRequest({this.checkout});

  factory EcosystemsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EcosystemsRequest(checkout: members.optional('checkout', Members.text));
  }

  /// The checkout to ask about, by its absolute path. Without it only the adapters are listed.
  final String? checkout;

  Map<String, Object?> toJson() => {'checkout': ?checkout};

  @override
  String toString() => 'EcosystemsRequest(checkout)';
}

/// One package this machine could install.
final class Installable {
  const Installable({
    required this.name,
    required this.kind,
    required this.description,
    required this.installed,
    required this.version,
  });

  factory Installable.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Installable(
      name: members.required('name', Members.text),
      kind: members.required('kind', Members.text),
      description: members.required('description', Members.text),
      installed: members.required('installed', Members.flag),
      version: members.required('version', Members.text),
    );
  }

  /// The real package name, which is what may be installed.
  final String name;

  /// 'agent', 'transport' or 'homeserver'. What a person chooses between - the virtual package name that this was read
  /// from ('porelo-agent', 'porelo-transport', 'porelo-homeserver') is the mechanism and is not returned. A homeserver
  /// is what a transport's conversation runs on when the project names none of its own; offer it beside the transport
  /// that needs it.
  final String kind;

  /// One line, from the package itself.
  final String description;

  /// Whether it is on this machine now.
  final bool installed;

  /// What is installed, or what the repository offers. "" when neither is known.
  final String version;

  Map<String, Object?> toJson() => {
    'name': name,
    'kind': kind,
    'description': description,
    'installed': installed,
    'version': version,
  };

  @override
  String toString() => 'Installable(name, kind, description, installed, version)';
}

/// The answer of Installable.
final class InstallableAnswer {
  const InstallableAnswer({required this.packages});

  factory InstallableAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return InstallableAnswer(packages: members.required('packages', Members.listOf(Installable.fromJson)));
  }

  final List<Installable> packages;

  Map<String, Object?> toJson() => {
    'packages': [for (final e1 in packages) e1.toJson()],
  };

  @override
  String toString() => 'InstallableAnswer(packages)';
}

/// The request of Installable.
final class InstallableRequest {
  const InstallableRequest();

  factory InstallableRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const InstallableRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'InstallableRequest()';
}

/// One model a provider or the selected agent offers.
final class Model {
  const Model({required this.id, required this.label, this.efforts});

  factory Model.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Model(
      id: members.required('id', Members.text),
      label: members.required('label', Members.text),
      efforts: members.optional('efforts', Members.listOf(Members.text)),
    );
  }

  /// The id Start's model takes.
  final String id;

  /// What a person is shown: the provider's name for it (the id where it names none), or the agent's declared name when
  /// from is "agent".
  final String label;

  /// The reasoning efforts the provider says the model takes, where it says; absent where it does not. Always absent
  /// for an agent list; a client then offers the agent's efforts.
  final List<String>? efforts;

  Map<String, Object?> toJson() => {'id': id, 'label': label, 'efforts': ?efforts};

  @override
  String toString() => 'Model(id, label, efforts)';
}

/// The answer of Models.
final class ModelsAnswer {
  const ModelsAnswer({required this.models, required this.from, required this.readAt});

  factory ModelsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ModelsAnswer(
      models: members.required('models', Members.listOf(Model.fromJson)),
      from: members.required('from', Members.text),
      readAt: members.required('readAt', Members.text),
    );
  }

  final List<Model> models;

  /// "provider" when the provider's list answered, "agent" for the selected agent's declared list for this provider,
  /// "none" when neither gives a list (then models is empty, and a client offers the model as text). A failed ask stays
  /// ModelsFailed when no matching agent list exists.
  final String from;

  /// ISO-8601 time the list was read, or the static agent list was answered.
  final String readAt;

  Map<String, Object?> toJson() => {
    'models': [for (final e1 in models) e1.toJson()],
    'from': from,
    'readAt': readAt,
  };

  @override
  String toString() => 'ModelsAnswer(models, from, readAt)';
}

/// The request of Models.
final class ModelsRequest {
  const ModelsRequest({required this.provider, this.agent, this.fresh});

  factory ModelsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ModelsRequest(
      provider: members.required('provider', Members.text),
      agent: members.optional('agent', Members.text),
      fresh: members.optional('fresh', Members.flag),
    );
  }

  /// The provider, by the name Providers reports.
  final String provider;

  /// The agent the task would run, by Agents' name. Its declared models for this provider are used where the provider
  /// gives no list or the ask fails. Unknown is InvalidParameter; absent asks only the provider. An undeclared provider
  /// is ModelsFailed even if the agent names models for it.
  final String? agent;

  /// Asks the provider now rather than answering what was kept, unless it was asked within the last minute. Not honored
  /// from a task's MCP socket, which is answered what was kept.
  final bool? fresh;

  Map<String, Object?> toJson() => {'provider': provider, 'agent': ?agent, 'fresh': ?fresh};

  @override
  String toString() => 'ModelsRequest(provider, agent, fresh)';
}

/// One model provider of this machine.
final class Provider {
  const Provider({
    required this.name,
    required this.label,
    required this.upstream,
    required this.dialects,
    required this.authenticated,
    required this.credentialType,
    required this.credentialName,
    required this.storeCommand,
  });

  factory Provider.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Provider(
      name: members.required('name', Members.text),
      label: members.required('label', Members.text),
      upstream: members.required('upstream', Members.text),
      dialects: members.required('dialects', Members.listOf(Members.text)),
      authenticated: members.required('authenticated', Members.flag),
      credentialType: members.required('credentialType', Members.text),
      credentialName: members.required('credentialName', Members.text),
      storeCommand: members.required('storeCommand', Members.text),
    );
  }

  /// Short name, as an agent names it and as 'vault put' takes it.
  final String name;

  /// Human-readable label.
  final String label;

  /// Where requests are forwarded to.
  final String upstream;

  /// Wire formats it serves, the provider's own first.
  final List<String> dialects;

  /// Whether the vault holds a credential for it. MEANINGLESS unless 'readable' - render it only beside that.
  final bool authenticated;

  /// The kind stored: "api-key", "oauth", or "" when none is stored or none was recorded.
  final String credentialType;

  /// The name a credential for this provider is stored under. Usually the provider's own name - but a vault written
  /// before credentials were keyed by provider answers under the AGENT's name, and that key stays in use so upgrading
  /// does not stop anyone authenticating.
  ///
  /// Computed here because a client cannot: intersecting "providers" with "stored names" reports a missing credential
  /// for precisely the vault that has one, since the fallback key is invisible from outside.
  final String credentialName;

  /// The exact line to run at the machine to store one, ready to render verbatim. Always with the provider's name, even
  /// when 'credentialName' is still an agent's: that is where it belongs, and a task finds it there first. A
  /// subscription token rather than an API key needs '--type oauth' on the end - they go in different headers, and
  /// sending one as the other fails as an authentication error that looks like a wrong key.
  final String storeCommand;

  Map<String, Object?> toJson() => {
    'name': name,
    'label': label,
    'upstream': upstream,
    'dialects': dialects,
    'authenticated': authenticated,
    'credentialType': credentialType,
    'credentialName': credentialName,
    'storeCommand': storeCommand,
  };

  @override
  String toString() =>
      'Provider(name, label, upstream, dialects, authenticated, credentialType, credentialName, storeCommand)';
}

/// The answer of Providers.
final class ProvidersAnswer {
  const ProvidersAnswer({required this.providers, required this.readable});

  factory ProvidersAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProvidersAnswer(
      providers: members.required('providers', Members.listOf(Provider.fromJson)),
      readable: members.required('readable', Members.flag),
    );
  }

  final List<Provider> providers;

  /// Whether the vault could be read at all. False means locked or undecryptable, and then 'authenticated' below is
  /// unknown rather than false - the same distinction Credentials draws, for the same reason: "we cannot tell you until
  /// you unlock it" and "there is none" send a person to different places.
  final bool readable;

  Map<String, Object?> toJson() => {
    'providers': [for (final e1 in providers) e1.toJson()],
    'readable': readable,
  };

  @override
  String toString() => 'ProvidersAnswer(providers, readable)';
}

/// The request of Providers.
final class ProvidersRequest {
  const ProvidersRequest();

  factory ProvidersRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const ProvidersRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'ProvidersRequest()';
}
