/// The contract Egress 1.1.
///
/// What a task may reach, and the questions about what it may not.
library;

import 'package:porelo_contracts_wire/wire.dart';

import 'common.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart' show CheckImpossibleReason, HostKey, PlaceUnreadableReason, RemovedSetting;

/// The contract's name, version, calls and errors.
abstract final class EgressContract {
  static const name = 'Egress';
  static const major = 1, minor = 1;

  static const calls = [
    ContractCall('Decide', '/Egress/Decide'),
    ContractCall('Egress', '/Egress/Egress'),
    ContractCall('NarrowTask', '/Egress/NarrowTask'),
    ContractCall('Prompts', '/Egress/Prompts', streams: Streams.only),
    ContractCall('Reach', '/Egress/Reach'),
    ContractCall('SetClearance', '/Egress/SetClearance'),
    ContractCall('SetEgress', '/Egress/SetEgress'),
    ContractCall('Sets', '/Egress/Sets'),
    ContractCall('WidenTask', '/Egress/WidenTask'),
  ];

  static const errors = [
    ListedError('CheckImpossible', 503),
    ListedError('EcosystemsNotListed', 500),
    ListedError('Failed', 500),
    ListedError('FileNameRefused', 422),
    ListedError('FirstStartRefused', 403),
    ListedError('InvalidParameter', 422),
    ListedError('MethodNotFound', 404),
    ListedError('NoClearance', 409),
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
    ListedError('ScopeRequired', 422),
    ListedError('StreamRequired', 422),
    ListedError('UnknownForge', 404),
    ListedError('UnknownHostKey', 409),
    ListedError('UpstreamUnreadable', 503),
    ListedError('VaultLocked', 503),
  ];
}

/// Calls Egress. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class EgressClient {
  EgressClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// Answers one prompt.
  ///
  /// A task that is not running has no watcher to tell, and that is refused rather than accepted and dropped: an answer
  /// that goes nowhere leaves the operator believing they unblocked something.
  Future<DecideAnswer> decide(DecideRequest request) =>
      _caller.once(EgressContract.name, 'Decide', request.toJson(), DecideAnswer.fromJson);

  /// What a project may reach, and who granted each host.
  ///
  /// The agent's own hosts and its provider's are included, because what an operator wants to know is what a task will
  /// reach and half of it is not in the project file. Which agent that is follows the same rule a run does: the one
  /// named, the repository's, or the only one installed.
  Future<EgressAnswer> egress(EgressRequest request) =>
      _caller.once(EgressContract.name, 'Egress', request.toJson(), EgressAnswer.fromJson);

  /// Takes names back from a running task, and optionally says what to write into its project file.
  ///
  /// THIS STOPS NEW CONNECTIONS AND NOT THE ONES ALREADY RUNNING. The name stops resolving and its recorded addresses
  /// come out of the firewall, so nothing new can be reached - but the ruleset accepts established traffic without
  /// consulting the set again, so a transfer in progress runs to its end. Do not render this as "the host is now
  /// unreachable": it is not, yet. If a transfer has to stop, stopping the task is what does that.
  ///
  /// The addresses removed are the ones recorded when each grant was applied, never the answer to resolving the name
  /// again now - a CDN or round-robin answers the daemon and the container differently, and the addresses that differ
  /// are exactly the ones that would be left open.
  ///
  /// 'scope' is required, exactly as for WidenTask. Narrowing only the run when somebody meant the project too leaves
  /// the next task starting with the host still open.
  Future<NarrowTaskAnswer> narrowTask(NarrowTaskRequest request) =>
      _caller.once(EgressContract.name, 'NarrowTask', request.toJson(), NarrowTaskAnswer.fromJson);

  /// Blocked connections from every running task, as they happen.
  ///
  /// Streaming only: answering this once would look like it worked and then deliver nothing ever again, so a call that
  /// asks for no stream is refused.
  ///
  /// One subscription covers every task, including tasks started after the call - an interface does not discover and
  /// connect to each task's own socket.
  Stream<PromptsAnswer> promptsStream(PromptsRequest request) =>
      _caller.stream(EgressContract.name, 'Prompts', request.toJson(), PromptsAnswer.fromJson);

  /// What a task on this machine can reach, hold, spend and produce, and what bounds each.
  ///
  /// The rows are the page "How far a task can get", in its order: its tables' rows, then the paths it says are not
  /// bounded. A test holds the two together, so an interface showing this shows what an operator reading the page is
  /// told.
  ///
  /// With a task, every row is answered for that task: the names its run was granted and not taken back, what its
  /// clearance mode does with an undeclared reach, and an authority it was handed.
  Future<ReachAnswer> reach(ReachRequest request) =>
      _caller.once(EgressContract.name, 'Reach', request.toJson(), ReachAnswer.fromJson);

  /// Turns enforcement on or off on a task that is already running.
  ///
  /// Deliberately not WidenTask with a special value. Those grant and withdraw names, and that the firewall stays
  /// loaded is what they mean; folding "stop asking about anything" into them would make one method mean two unrelated
  /// things, and the quiet one would be the dangerous one.
  ///
  /// What it cannot undo: turning enforcement off does not recall a connection that was already refused - the packet
  /// was dropped and nothing retries it - and turning it back on does not recall anything waved through while it was
  /// off. The ruleset is loaded throughout, so this never opens a destination by itself; what changes is whether a
  /// blocked connection produces a question.
  Future<SetClearanceAnswer> setClearance(SetClearanceRequest request) =>
      _caller.once(EgressContract.name, 'SetClearance', request.toJson(), SetClearanceAnswer.fromJson);

  /// Says what a change to what a project may reach would do, and the egress section a person writes for it.
  ///
  /// The highest-consequence change in the product, so it answers in hosts rather than in set names: a set is a name
  /// for several hosts and whoever adds one is entitled to see them. Porelo changes no project file: with dryRun the
  /// answer is PREVIEWED and entry holds the egress section as the file must read, checked in the whole file by the
  /// reader that would read it later. Without dryRun a change is refused with Failed, whose message names the file and
  /// holds the same section.
  ///
  /// Nothing here applies to a task that is already running: a container's ruleset and resolver are built when it
  /// starts.
  Future<SetEgressAnswer> setEgress(SetEgressRequest request) =>
      _caller.once(EgressContract.name, 'SetEgress', request.toJson(), SetEgressAnswer.fromJson);

  /// The curated egress sets installed on this machine.
  ///
  /// What a chooser offers, so nobody has to author a host list. Scanned from a directory each time it is asked, so a
  /// set an operator dropped in appears without anything being rebuilt - and theirs wins over a packaged one of the
  /// same name, which is why the locations are given in the order they are searched.
  ///
  /// Not every set can be complete: os-packages-fedora reaches mirrors named by a mirrorlist, which differ by region
  /// and by day, so hosts beyond the list arrive as clearance prompts. An interface should not present it as equivalent
  /// to the others.
  Future<SetsAnswer> sets(SetsRequest request) =>
      _caller.once(EgressContract.name, 'Sets', request.toJson(), SetsAnswer.fromJson);

  /// Gives a task that is already running somewhere new to reach.
  ///
  /// The alternative is to stop the run and start another one, which throws away a workspace, a gate token, commits
  /// that never reached the gate and an agent halfway through something - to add one host. This changes it in place:
  /// the resolver is told without being restarted, and the name is recorded so the clearance watcher lets it through
  /// without asking anybody.
  ///
  /// Names only. A set is a name for several hosts and granting one would be the same operation repeated.
  ///
  /// **The attempt that was already refused is not retried.** The packet was dropped; whether the agent tries again is
  /// the agent's business. An interface may say the host is now reachable and must not say that the request which just
  /// failed will now succeed.
  Future<WidenTaskAnswer> widenTask(WidenTaskRequest request) =>
      _caller.once(EgressContract.name, 'WidenTask', request.toJson(), WidenTaskAnswer.fromJson);
}

/// The answer of Decide.
final class DecideAnswer {
  const DecideAnswer({required this.ok, this.reason});

  factory DecideAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DecideAnswer(ok: members.required('ok', Members.flag), reason: members.optional('reason', Members.text));
  }

  /// Whether the answer was taken. False when the task's watcher took nothing from it.
  final bool ok;

  /// Why the answer was not taken, as one line of display text. Present only with ok false; its wording is free and may
  /// change, so a client shows it and never matches on it.
  final String? reason;

  Map<String, Object?> toJson() => {'ok': ok, 'reason': ?reason};

  @override
  String toString() => 'DecideAnswer(ok, reason)';
}

/// The request of Decide.
final class DecideRequest {
  const DecideRequest({required this.task, required this.key, required this.address, this.allow});

  factory DecideRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DecideRequest(
      task: members.required('task', Members.text),
      key: members.required('key', Members.text),
      address: members.required('address', Members.text),
      allow: members.optional('allow', Members.flag),
    );
  }

  /// Container name, from Prompt.task.
  final String task;

  /// From Prompt.key, unchanged.
  final String key;

  /// From Prompt.destination.
  final String address;

  /// Whether to let it through.
  final bool? allow;

  Map<String, Object?> toJson() => {'task': task, 'key': key, 'address': address, 'allow': ?allow};

  @override
  String toString() => 'DecideRequest(task, key, address, allow)';
}

/// The answer of Egress.
final class EgressAnswer {
  const EgressAnswer({required this.hosts, required this.refused, required this.removed});

  factory EgressAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EgressAnswer(
      hosts: members.required('hosts', Members.listOf(EgressHost.fromJson)),
      refused: members.required('refused', Members.listOf(Members.text)),
      removed: members.required('removed', Members.listOf(RemovedSetting.fromJson)),
    );
  }

  final List<EgressHost> hosts;

  /// Hosts an agent declares it asks for and is deliberately not given. Distinguishable from a host nobody added, which
  /// is the distinction the firewall itself cannot make.
  final List<String> refused;

  /// What the repository's porelo.yml or the person's .porelo.yml beside it took away, in 'default', each with the file
  /// that did: from the project's egress or from what the checked-in file added. Empty outside 'default' and without a
  /// repository.
  final List<RemovedSetting> removed;

  Map<String, Object?> toJson() => {
    'hosts': [for (final e1 in hosts) e1.toJson()],
    'refused': refused,
    'removed': [for (final e1 in removed) e1.toJson()],
  };

  @override
  String toString() => 'EgressAnswer(hosts, refused, removed)';
}

/// A host a task may reach, and who granted it.
final class EgressHost {
  const EgressHost({required this.host, required this.origin});

  factory EgressHost.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EgressHost(host: members.required('host', Members.text), origin: members.required('origin', Members.text));
  }

  final String host;

  /// "agent <name>", "provider <name>", "set <name>", "project", "upstream", or, with a repository's own settings's
  /// step (2), "porelo.yml of <repository>" and "the local override". The first grant wins, so a host in both a set and
  /// an agent's list is reported as the agent's.
  final String origin;

  Map<String, Object?> toJson() => {'host': host, 'origin': origin};

  @override
  String toString() => 'EgressHost(host, origin)';
}

/// The known words; a later version may add one.
abstract final class EgressOutcome {
  static const changed = 'CHANGED';
  static const previewed = 'PREVIEWED';
  static const noChange = 'NO_CHANGE';
  static const noSuchSet = 'NO_SUCH_SET';
  static const refusedByClass = 'REFUSED_BY_CLASS';
  static const unreadable = 'UNREADABLE';
  static const notWritten = 'NOT_WRITTEN';

  static const values = [changed, previewed, noChange, noSuchSet, refusedByClass, unreadable, notWritten];
}

/// The request of Egress.
final class EgressRequest {
  const EgressRequest({required this.project, this.repository, this.agent});

  factory EgressRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EgressRequest(
      project: members.required('project', Members.text),
      repository: members.optional('repository', Members.text),
      agent: members.optional('agent', Members.text),
    );
  }

  /// Project NAME, as Projects.name gives it.
  final String project;

  /// Which of its repositories to answer for. Default: the project's own.
  ///
  /// What a task may reach is the project's alone, so every repository answers the same; one the file does not name is
  /// refused. Each host says what granted it, in EgressHost.origin.
  final String? repository;

  /// Agent whose grants to include. Default: the agent the project file names for the repository, else the only one
  /// installed.
  final String? agent;

  Map<String, Object?> toJson() => {'project': project, 'repository': ?repository, 'agent': ?agent};

  @override
  String toString() => 'EgressRequest(project, repository, agent)';
}

/// A curated group of hosts a project can opt into by name.
final class EgressSet {
  const EgressSet({required this.name, required this.label, required this.domains});

  factory EgressSet.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EgressSet(
      name: members.required('name', Members.text),
      label: members.required('label', Members.text),
      domains: members.required('domains', Members.listOf(Members.text)),
    );
  }

  /// What a project writes in its egress.sets list, and what SetEgress takes.
  final String name;

  /// Human-readable name, for a listing.
  final String label;

  /// The hosts it grants, in the order the file declares them.
  final List<String> domains;

  Map<String, Object?> toJson() => {'name': name, 'label': label, 'domains': domains};

  @override
  String toString() => 'EgressSet(name, label, domains)';
}

/// The answer of NarrowTask.
final class NarrowTaskAnswer {
  const NarrowTaskAnswer({
    required this.outcome,
    required this.closes,
    required this.addresses,
    required this.persisted,
    required this.detail,
  });

  factory NarrowTaskAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return NarrowTaskAnswer(
      outcome: members.required('outcome', Members.text),
      closes: members.required('closes', Members.listOf(Members.text)),
      addresses: members.required('addresses', Members.whole),
      persisted: members.required('persisted', Members.flag),
      detail: members.required('detail', Members.text),
    );
  }

  /// NARROWED taken back from the run; with RUN_AND_PROJECT detail says what to write PREVIEWED what it would take
  /// back, having changed nothing NO_CHANGE none of these names is granted to this run NOT_RUNNING no such task, or it
  /// is not up NO_PROJECT_FILE the RUN was narrowed and no section can be said; NOT a failure FAILED the run could not
  /// be narrowed; detail says why
  ///
  /// One of [WidenOutcome], or a word this code does not know.
  final String outcome;

  /// Names taken back, in the order they were asked for.
  final List<String> closes;

  /// How many addresses came out of the firewall. Zero with a non-empty 'closes' is a real state: the name was granted
  /// and the container never reached it, so nothing was in the set.
  final int addresses;

  /// Always false: Porelo changes no project file. With RUN_AND_PROJECT, detail holds what to write.
  final bool persisted;

  /// Why it was refused or what went wrong. "" otherwise.
  final String detail;

  Map<String, Object?> toJson() => {
    'outcome': outcome,
    'closes': closes,
    'addresses': addresses,
    'persisted': persisted,
    'detail': detail,
  };

  @override
  String toString() => 'NarrowTaskAnswer(outcome, closes, addresses, persisted, detail)';
}

/// The request of NarrowTask.
final class NarrowTaskRequest {
  const NarrowTaskRequest({required this.task, required this.domains, required this.scope, this.dryRun});

  factory NarrowTaskRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return NarrowTaskRequest(
      task: members.required('task', Members.text),
      domains: members.required('domains', Members.listOf(Members.text)),
      scope: members.required('scope', Members.text),
      dryRun: members.optional('dryRun', Members.flag),
    );
  }

  /// Task name, as List reports it.
  final String task;

  /// Names to take back. Anything not currently granted to this run is ignored, not an error.
  final List<String> domains;

  /// RUN or RUN_AND_PROJECT. Required; there is no default.
  ///
  /// One of [Scope], or a word this code does not know.
  final String scope;

  /// Reports what it would take back, having changed nothing.
  final bool? dryRun;

  Map<String, Object?> toJson() => {'task': task, 'domains': domains, 'scope': scope, 'dryRun': ?dryRun};

  @override
  String toString() => 'NarrowTaskRequest(task, domains, scope, dryRun)';
}

/// A connection a task tried to make and was stopped for.
///
/// This is the one event with a deadline. The task is blocked while it waits, and the watcher gives up after its own
/// timeout - so an interface that shows these must show them as they arrive, which is why Prompts is a stream and not a
/// poll.
///
/// The answer comes back on the same stream: the same destination again, with verdict set. An interface should match it
/// to the question by task and key rather than showing it twice.
final class Prompt {
  const Prompt({
    required this.task,
    required this.key,
    required this.destination,
    this.address,
    required this.protocol,
    required this.port,
    this.name,
    this.shown,
    this.project,
    this.source,
    required this.at,
    required this.prefix,
    required this.deadline,
    this.verdict,
    this.missed,
  });

  factory Prompt.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Prompt(
      task: members.required('task', Members.text),
      key: members.required('key', Members.text),
      destination: members.required('destination', Members.text),
      address: members.optional('address', Members.text),
      protocol: members.required('protocol', Members.text),
      port: members.required('port', Members.whole),
      name: members.optional('name', Members.text),
      shown: members.optional('shown', Members.text),
      project: members.optional('project', Members.text),
      source: members.optional('source', Members.text),
      at: members.required('at', Members.text),
      prefix: members.required('prefix', Members.text),
      deadline: members.required('deadline', Members.text),
      verdict: members.optional('verdict', Members.text),
      missed: members.optional('missed', Members.whole),
    );
  }

  /// Container name, for routing the answer back to the right task.
  final String task;

  /// Pass this to Decide unchanged. It is derived from the other fields, but the derivation is the daemon's and a
  /// client that rebuilt it would answer a prompt that does not exist.
  final String key;

  /// Host or address the task asked for.
  final String destination;

  /// The address the decision is about. Absent where the connection was reported without it.
  final String? address;

  /// tcp or udp.
  final String protocol;

  final int port;

  /// On a question: the name the resolver answered the address for, "" when it answered none.
  final String? name;

  /// What to show a person: the name with the address, or the address, each with its port.
  final String? shown;

  /// The task's project.
  final String? project;

  /// On an event carrying a verdict: where the decision came from, as Clearance names it.
  final String? source;

  /// When it was blocked, ISO-8601 - and on an event carrying a verdict, when it was decided. "" on a question reported
  /// through Clearance, as 'prefix' and 'deadline' are. The two are the same field because they are the same event
  /// twice; keep the question's own value if you want the block time of an answered prompt.
  final String at;

  /// Where in the ruleset it was stopped, for an operator who needs to know which rule fired. Empty on an event
  /// carrying a verdict: nothing decided it a second time.
  final String prefix;

  /// When the watcher gives up, ISO-8601, on an open question. "" when it never will, and "" on an event carrying a
  /// verdict - nothing is waiting any more.
  ///
  /// A moment rather than a length, and computed where the timeout lives: an interface showing "three minutes left"
  /// would otherwise be doing arithmetic on a number nobody sent it. It is measured from when the question was asked
  /// rather than from "at", because "at" is when the connection was blocked and a reader that has fallen behind would
  /// publish a deadline already in the past.
  ///
  /// It belongs to the question, not to the packet. A dropped connection is retried, so the same destination arrives
  /// again while one question is open - "at" moves with each, the deadline does not. Recomputing it per event would
  /// hand a countdown a fresh minute every retry and it would never visibly run out.
  final String deadline;

  /// A destination is announced as open at most once. Its connection is retried and the watcher sees every retry, but a
  /// key it has already answered is not published again - so a client that took a settled question off screen never has
  /// it put back with buttons under it.
  ///
  /// Absent while the question is open. Once it is settled the same destination arrives again carrying "allow", "deny"
  /// or "timeout", and that is the only way an interface learns that a prompt ran out: nothing will ask about it again,
  /// so a question that simply stops arriving is indistinguishable from one still waiting for its operator.
  ///
  /// "withdrawn" ends a question without deciding it: a withdrawal of the destination's name came first, so an allow
  /// for it applied nothing. Its next retry is asked about again.
  final String? verdict;

  /// How many events were dropped since the previous one on this stream, because it was read more slowly than they
  /// arrived. Absent when none were.
  ///
  /// A dropped question is not asked again, so its task stays blocked until its deadline with nothing on screen. A
  /// client that sees this should tell its operator that questions may be waiting unseen, rather than go on as if it
  /// had seen everything.
  final int? missed;

  Map<String, Object?> toJson() => {
    'task': task,
    'key': key,
    'destination': destination,
    'address': ?address,
    'protocol': protocol,
    'port': port,
    'name': ?name,
    'shown': ?shown,
    'project': ?project,
    'source': ?source,
    'at': at,
    'prefix': prefix,
    'deadline': deadline,
    'verdict': ?verdict,
    'missed': ?missed,
  };

  @override
  String toString() =>
      'Prompt(task, key, destination, address, protocol, port, name, shown, project, source, at, prefix, deadline, verdict, missed)';
}

/// The answer of Prompts.
final class PromptsAnswer {
  const PromptsAnswer({
    required this.task,
    required this.key,
    required this.destination,
    this.address,
    required this.protocol,
    required this.port,
    this.name,
    this.shown,
    this.project,
    this.source,
    required this.at,
    required this.prefix,
    required this.deadline,
    this.verdict,
    this.missed,
  });

  factory PromptsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PromptsAnswer(
      task: members.required('task', Members.text),
      key: members.required('key', Members.text),
      destination: members.required('destination', Members.text),
      address: members.optional('address', Members.text),
      protocol: members.required('protocol', Members.text),
      port: members.required('port', Members.whole),
      name: members.optional('name', Members.text),
      shown: members.optional('shown', Members.text),
      project: members.optional('project', Members.text),
      source: members.optional('source', Members.text),
      at: members.required('at', Members.text),
      prefix: members.required('prefix', Members.text),
      deadline: members.required('deadline', Members.text),
      verdict: members.optional('verdict', Members.text),
      missed: members.optional('missed', Members.whole),
    );
  }

  /// Container name, for routing the answer back to the right task.
  final String task;

  /// Pass this to Decide unchanged. It is derived from the other fields, but the derivation is the daemon's and a
  /// client that rebuilt it would answer a prompt that does not exist.
  final String key;

  /// Host or address the task asked for.
  final String destination;

  /// The address the decision is about. Absent where the connection was reported without it.
  final String? address;

  /// tcp or udp.
  final String protocol;

  final int port;

  /// On a question: the name the resolver answered the address for, "" when it answered none.
  final String? name;

  /// What to show a person: the name with the address, or the address, each with its port.
  final String? shown;

  /// The task's project.
  final String? project;

  /// On an event carrying a verdict: where the decision came from, as Clearance names it.
  final String? source;

  /// When it was blocked, ISO-8601 - and on an event carrying a verdict, when it was decided. "" on a question reported
  /// through Clearance, as 'prefix' and 'deadline' are. The two are the same field because they are the same event
  /// twice; keep the question's own value if you want the block time of an answered prompt.
  final String at;

  /// Where in the ruleset it was stopped, for an operator who needs to know which rule fired. Empty on an event
  /// carrying a verdict: nothing decided it a second time.
  final String prefix;

  /// When the watcher gives up, ISO-8601, on an open question. "" when it never will, and "" on an event carrying a
  /// verdict - nothing is waiting any more.
  ///
  /// A moment rather than a length, and computed where the timeout lives: an interface showing "three minutes left"
  /// would otherwise be doing arithmetic on a number nobody sent it. It is measured from when the question was asked
  /// rather than from "at", because "at" is when the connection was blocked and a reader that has fallen behind would
  /// publish a deadline already in the past.
  ///
  /// It belongs to the question, not to the packet. A dropped connection is retried, so the same destination arrives
  /// again while one question is open - "at" moves with each, the deadline does not. Recomputing it per event would
  /// hand a countdown a fresh minute every retry and it would never visibly run out.
  final String deadline;

  /// A destination is announced as open at most once. Its connection is retried and the watcher sees every retry, but a
  /// key it has already answered is not published again - so a client that took a settled question off screen never has
  /// it put back with buttons under it.
  ///
  /// Absent while the question is open. Once it is settled the same destination arrives again carrying "allow", "deny"
  /// or "timeout", and that is the only way an interface learns that a prompt ran out: nothing will ask about it again,
  /// so a question that simply stops arriving is indistinguishable from one still waiting for its operator.
  ///
  /// "withdrawn" ends a question without deciding it: a withdrawal of the destination's name came first, so an allow
  /// for it applied nothing. Its next retry is asked about again.
  final String? verdict;

  /// How many events were dropped since the previous one on this stream, because it was read more slowly than they
  /// arrived. Absent when none were.
  ///
  /// A dropped question is not asked again, so its task stays blocked until its deadline with nothing on screen. A
  /// client that sees this should tell its operator that questions may be waiting unseen, rather than go on as if it
  /// had seen everything.
  final int? missed;

  Map<String, Object?> toJson() => {
    'task': task,
    'key': key,
    'destination': destination,
    'address': ?address,
    'protocol': protocol,
    'port': port,
    'name': ?name,
    'shown': ?shown,
    'project': ?project,
    'source': ?source,
    'at': at,
    'prefix': prefix,
    'deadline': deadline,
    'verdict': ?verdict,
    'missed': ?missed,
  };

  @override
  String toString() =>
      'PromptsAnswer(task, key, destination, address, protocol, port, name, shown, project, source, at, prefix, deadline, verdict, missed)';
}

/// The request of Prompts.
final class PromptsRequest {
  const PromptsRequest();

  factory PromptsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const PromptsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'PromptsRequest()';
}

/// The answer of Reach.
final class ReachAnswer {
  const ReachAnswer({required this.rows});

  factory ReachAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReachAnswer(rows: members.required('rows', Members.listOf(ReachRow.fromJson)));
  }

  final List<ReachRow> rows;

  Map<String, Object?> toJson() => {
    'rows': [for (final e1 in rows) e1.toJson()],
  };

  @override
  String toString() => 'ReachAnswer(rows)';
}

/// The known words; a later version may add one.
abstract final class ReachKind {
  static const control = 'CONTROL';
  static const accidentCatcher = 'ACCIDENT_CATCHER';
  static const notBounded = 'NOT_BOUNDED';

  static const values = [control, accidentCatcher, notBounded];
}

/// The known words; a later version may add one.
abstract final class ReachPart {
  static const reach = 'REACH';
  static const hold = 'HOLD';
  static const spend = 'SPEND';
  static const produce = 'PRODUCE';

  static const values = [reach, hold, spend, produce];
}

/// The request of Reach.
final class ReachRequest {
  const ReachRequest({this.task});

  factory ReachRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReachRequest(task: members.optional('task', Members.text));
  }

  /// Container name, from Task.name. Default: this machine, for no task in particular. A task that does not exist is
  /// NoSuchTask.
  final String? task;

  Map<String, Object?> toJson() => {'task': ?task};

  @override
  String toString() => 'ReachRequest(task)';
}

/// One thing a task can reach, hold, spend or produce, and what bounds it.
final class ReachRow {
  const ReachRow({
    required this.part,
    required this.subject,
    required this.bound,
    required this.kind,
    this.machine,
    this.task,
  });

  factory ReachRow.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReachRow(
      part: members.required('part', Members.text),
      subject: members.required('subject', Members.text),
      bound: members.required('bound', Members.text),
      kind: members.required('kind', Members.text),
      machine: members.optional('machine', Members.text),
      task: members.optional('task', Members.text),
    );
  }

  /// One of [ReachPart], or a word this code does not know.
  final String part;

  /// What is bounded, as the page "How far a task can get" names it. Markdown.
  final String subject;

  /// The bound, in the page's words, with every number read off the code that enforces it. Markdown.
  final String bound;

  /// One of [ReachKind], or a word this code does not know.
  final String kind;

  /// What this machine's own setting adds to the bound. Absent where nothing on the machine decides.
  final String? machine;

  /// With a task asked about, its own bound where its run was widened or narrowed, or its clearance mode answers
  /// differently. Absent where the task has the machine's bound.
  final String? task;

  Map<String, Object?> toJson() => {
    'part': part,
    'subject': subject,
    'bound': bound,
    'kind': kind,
    'machine': ?machine,
    'task': ?task,
  };

  @override
  String toString() => 'ReachRow(part, subject, bound, kind, machine, task)';
}

/// The known words; a later version may add one.
abstract final class Scope {
  static const run = 'RUN';
  static const runAndProject = 'RUN_AND_PROJECT';

  static const values = [run, runAndProject];
}

/// The answer of SetClearance.
final class SetClearanceAnswer {
  const SetClearanceAnswer({required this.outcome, required this.was, required this.now, required this.detail});

  factory SetClearanceAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SetClearanceAnswer(
      outcome: members.required('outcome', Members.text),
      was: members.required('was', Members.text),
      now: members.required('now', Members.text),
      detail: members.required('detail', Members.text),
    );
  }

  /// CHANGED, UNCHANGED, PREVIEWED, NO_SUCH_TASK, NOT_RUNNING, UNKNOWN_MODE, NOT_RECORDED or FAILED.
  ///
  /// UNCHANGED is not a failure: it was already in that mode and nothing was restarted, which is worth saying rather
  /// than reporting a change that did not happen.
  final String outcome;

  /// The mode before. "" for a task started before this was recorded.
  final String was;

  /// The mode after. "" when nothing changed.
  final String now;

  final String detail;

  Map<String, Object?> toJson() => {'outcome': outcome, 'was': was, 'now': now, 'detail': detail};

  @override
  String toString() => 'SetClearanceAnswer(outcome, was, now, detail)';
}

/// The request of SetClearance.
final class SetClearanceRequest {
  const SetClearanceRequest({required this.task, required this.mode, this.dryRun});

  factory SetClearanceRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SetClearanceRequest(
      task: members.required('task', Members.text),
      mode: members.required('mode', Members.text),
      dryRun: members.optional('dryRun', Members.flag),
    );
  }

  final String task;

  /// prompt, allow, deny or off.
  final String mode;

  /// Says what would happen and changes nothing.
  final bool? dryRun;

  Map<String, Object?> toJson() => {'task': task, 'mode': mode, 'dryRun': ?dryRun};

  @override
  String toString() => 'SetClearanceRequest(task, mode, dryRun)';
}

/// The answer of SetEgress.
final class SetEgressAnswer {
  const SetEgressAnswer({
    required this.outcome,
    required this.opens,
    required this.closes,
    required this.cost,
    required this.detail,
    this.entry,
  });

  factory SetEgressAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SetEgressAnswer(
      outcome: members.required('outcome', Members.text),
      opens: members.required('opens', Members.listOf(EgressHost.fromJson)),
      closes: members.required('closes', Members.listOf(EgressHost.fromJson)),
      cost: members.required('cost', Members.text),
      detail: members.required('detail', Members.text),
      entry: members.optional('entry', Members.text),
    );
  }

  /// One of [EgressOutcome], or a word this code does not know.
  final String outcome;

  /// Hosts the change adds, with the origin that grants each. In the order they were granted.
  final List<EgressHost> opens;

  /// Hosts it takes away.
  final List<EgressHost> closes;

  /// What reaching a forge costs a guarded project, when this change opens one and the project did not already reach
  /// one. "" otherwise - said once, when it becomes true.
  final String cost;

  /// Why it was refused. "" when nothing went wrong.
  final String detail;

  /// With PREVIEWED, the egress section as the project file must read for the change, YAML in the file's own form,
  /// which a person writes. Absent otherwise.
  final String? entry;

  Map<String, Object?> toJson() => {
    'outcome': outcome,
    'opens': [for (final e1 in opens) e1.toJson()],
    'closes': [for (final e1 in closes) e1.toJson()],
    'cost': cost,
    'detail': detail,
    'entry': ?entry,
  };

  @override
  String toString() => 'SetEgressAnswer(outcome, opens, closes, cost, detail, entry)';
}

/// The request of SetEgress.
final class SetEgressRequest {
  const SetEgressRequest({
    required this.project,
    this.repository,
    this.addSets,
    this.removeSets,
    this.addDomains,
    this.removeDomains,
    this.dryRun,
  });

  factory SetEgressRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SetEgressRequest(
      project: members.required('project', Members.text),
      repository: members.optional('repository', Members.text),
      addSets: members.optional('addSets', Members.listOf(Members.text)),
      removeSets: members.optional('removeSets', Members.listOf(Members.text)),
      addDomains: members.optional('addDomains', Members.listOf(Members.text)),
      removeDomains: members.optional('removeDomains', Members.listOf(Members.text)),
      dryRun: members.optional('dryRun', Members.flag),
    );
  }

  /// Project NAME, as Projects.name gives it.
  final String project;

  /// Which of the project's repositories the change is asked for. Default: the project's own.
  ///
  /// What a task may reach is the project's alone, so the section is the project's egress whichever repository is
  /// named; one the file does not name is refused.
  final String? repository;

  /// Curated sets to declare. A set this machine does not have is refused.
  final List<String>? addSets;

  final List<String>? removeSets;

  /// Hosts to declare directly, for a mirror no set covers.
  final List<String>? addDomains;

  final List<String>? removeDomains;

  /// Answer PREVIEWED with entry rather than refusing; nothing is written either way.
  final bool? dryRun;

  Map<String, Object?> toJson() => {
    'project': project,
    'repository': ?repository,
    'addSets': ?addSets,
    'removeSets': ?removeSets,
    'addDomains': ?addDomains,
    'removeDomains': ?removeDomains,
    'dryRun': ?dryRun,
  };

  @override
  String toString() => 'SetEgressRequest(project, repository, addSets, removeSets, addDomains, removeDomains, dryRun)';
}

/// The answer of Sets.
final class SetsAnswer {
  const SetsAnswer({required this.sets, required this.locations});

  factory SetsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SetsAnswer(
      sets: members.required('sets', Members.listOf(EgressSet.fromJson)),
      locations: members.required('locations', Members.listOf(Members.text)),
    );
  }

  final List<EgressSet> sets;

  /// Directories searched, most specific first. Empty means none is installed.
  final List<String> locations;

  Map<String, Object?> toJson() => {
    'sets': [for (final e1 in sets) e1.toJson()],
    'locations': locations,
  };

  @override
  String toString() => 'SetsAnswer(sets, locations)';
}

/// The request of Sets.
final class SetsRequest {
  const SetsRequest();

  factory SetsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const SetsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'SetsRequest()';
}

/// The known words; a later version may add one.
abstract final class WidenOutcome {
  static const widened = 'WIDENED';
  static const narrowed = 'NARROWED';
  static const previewed = 'PREVIEWED';
  static const noChange = 'NO_CHANGE';
  static const notRunning = 'NOT_RUNNING';
  static const refusedByClass = 'REFUSED_BY_CLASS';
  static const refusedName = 'REFUSED_NAME';
  static const noProjectFile = 'NO_PROJECT_FILE';
  static const failed = 'FAILED';

  static const values = [
    widened,
    narrowed,
    previewed,
    noChange,
    notRunning,
    refusedByClass,
    refusedName,
    noProjectFile,
    failed,
  ];
}

/// The answer of WidenTask.
final class WidenTaskAnswer {
  const WidenTaskAnswer({required this.outcome, required this.opens, required this.persisted, required this.detail});

  factory WidenTaskAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WidenTaskAnswer(
      outcome: members.required('outcome', Members.text),
      opens: members.required('opens', Members.listOf(Members.text)),
      persisted: members.required('persisted', Members.flag),
      detail: members.required('detail', Members.text),
    );
  }

  /// One of [WidenOutcome], or a word this code does not know.
  final String outcome;

  /// The names it grants, in the order they were asked for.
  final List<String> opens;

  /// Always false: Porelo changes no project file. With RUN_AND_PROJECT, detail holds what to write.
  final bool persisted;

  /// Why it was refused; with RUN_AND_PROJECT, the project file and the egress section a person writes into it. "" when
  /// there is nothing to say.
  final String detail;

  Map<String, Object?> toJson() => {'outcome': outcome, 'opens': opens, 'persisted': persisted, 'detail': detail};

  @override
  String toString() => 'WidenTaskAnswer(outcome, opens, persisted, detail)';
}

/// The request of WidenTask.
final class WidenTaskRequest {
  const WidenTaskRequest({required this.task, required this.domains, required this.scope, this.dryRun});

  factory WidenTaskRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WidenTaskRequest(
      task: members.required('task', Members.text),
      domains: members.required('domains', Members.listOf(Members.text)),
      scope: members.required('scope', Members.text),
      dryRun: members.optional('dryRun', Members.flag),
    );
  }

  /// Container name, from Task.name.
  final String task;

  /// Host names to grant. A grant covers what is under it, as the resolver does.
  final List<String> domains;

  /// Required. RUN or RUN_AND_PROJECT.
  ///
  /// One of [Scope], or a word this code does not know.
  final String scope;

  /// Stop before changing anything and report what would happen.
  final bool? dryRun;

  Map<String, Object?> toJson() => {'task': task, 'domains': domains, 'scope': scope, 'dryRun': ?dryRun};

  @override
  String toString() => 'WidenTaskRequest(task, domains, scope, dryRun)';
}
