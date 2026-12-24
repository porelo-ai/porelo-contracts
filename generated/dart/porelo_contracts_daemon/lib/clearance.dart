/// The contract Clearance 1.0.
///
/// What the watcher of one task's network block answers: the blocked connections, the questions about them and the
/// answers. The watcher serves it, not the daemon, on a socket of its own for each task.
///
/// These are connections to bare addresses alone. A name the task may not reach is refused and logged by its resolver
/// or its proxy: it asks nobody and never comes here.
///
/// It trusts the daemon's word on who answered, because only the account reaches this socket, which lies owner-only in
/// an owner-only directory and admits only a connection of the account's own user.
library;

import 'package:porelo_contracts_wire/wire.dart';

export 'package:porelo_contracts_wire/wire.dart';

/// The contract's name, version, calls and errors.
abstract final class ClearanceContract {
  static const name = 'Clearance';
  static const major = 1, minor = 0;

  static const calls = [
    ContractCall('Report', '/Clearance/Report'),
    ContractCall('Subscribe', '/Clearance/Subscribe', streams: Streams.only),
    ContractCall('Verdict', '/Clearance/Verdict'),
  ];

  static const errors = [
    ListedError('Failed', 500),
    ListedError('InvalidParameter', 422),
    ListedError('MethodNotFound', 404),
    ListedError('StreamRequired', 422),
  ];
}

/// Calls Clearance. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class ClearanceClient {
  ClearanceClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// Reports one connection the task's network block stopped, and answers when it is decided: when a person answers or
  /// the question runs out. Called by the reader of the blocked packets, which runs inside the container's network
  /// namespace and cannot reach the session bus from there. The question goes out to every subscriber before it is
  /// decided.
  Future<ReportAnswer> report(ReportRequest request) =>
      _caller.once(ClearanceContract.name, 'Report', request.toJson(), ReportAnswer.fromJson);

  /// Every blocked connection of the task to a bare address, as it happens, for whatever wants to watch - a desktop
  /// client, a terminal, the daemon. Both the questions and the answers go out: an answer is the same event carrying a
  /// verdict, and a question that ran out is told the same way. Only a stream: one event alone would look like it
  /// worked and then deliver nothing ever again.
  ///
  /// A subscriber is first told the questions put and not yet decided, then what comes, each question and its answer in
  /// order. The watcher never waits for a subscriber that stopped reading: what does not fit is counted and told in
  /// missed.
  Stream<SubscribeAnswer> subscribeStream(SubscribeRequest request) =>
      _caller.stream(ClearanceContract.name, 'Subscribe', request.toJson(), SubscribeAnswer.fromJson);

  /// Answers a question, so a decision can come from somewhere other than the notification Porelo itself raised. It may
  /// arrive for a destination nobody asked about, and after a question ran out, which is the only way an expired one is
  /// ever answered. The first answer of a person stands.
  Future<VerdictAnswer> verdict(VerdictRequest request) =>
      _caller.once(ClearanceContract.name, 'Verdict', request.toJson(), VerdictAnswer.fromJson);
}

/// Who answered a question: an owner by owner, a task by project and task together, a caller nobody established by
/// unknown.
final class AnsweredBy {
  const AnsweredBy({this.owner, this.project, this.task, this.unknown});

  factory AnsweredBy.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnsweredBy(
      owner: members.optional('owner', Members.text),
      project: members.optional('project', Members.text),
      task: members.optional('task', Members.text),
      unknown: members.optional('unknown', Members.text),
    );
  }

  /// The login of the account that answered.
  final String? owner;

  /// The project of the task that answered.
  final String? project;

  /// The container of the task that answered.
  final String? task;

  /// Why nobody knows who answered.
  final String? unknown;

  Map<String, Object?> toJson() => {'owner': ?owner, 'project': ?project, 'task': ?task, 'unknown': ?unknown};

  @override
  String toString() => 'AnsweredBy(owner, project, task, unknown)';
}

/// The answer of Report.
final class ReportAnswer {
  const ReportAnswer({required this.verdict});

  factory ReportAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReportAnswer(verdict: members.required('verdict', Members.text));
  }

  /// What was decided.
  ///
  /// One of [VerdictWord], or a word this code does not know.
  final String verdict;

  Map<String, Object?> toJson() => {'verdict': verdict};

  @override
  String toString() => 'ReportAnswer(verdict)';
}

/// The request of Report.
final class ReportRequest {
  const ReportRequest({required this.destination, required this.protocol, this.port, this.prefix});

  factory ReportRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReportRequest(
      destination: members.required('destination', Members.text),
      protocol: members.required('protocol', Members.text),
      port: members.optional('port', Members.whole),
      prefix: members.optional('prefix', Members.text),
    );
  }

  /// The address the task asked for.
  final String destination;

  /// tcp or udp.
  final String protocol;

  /// The port; absent or 0 when there is none.
  final int? port;

  /// Where in the ruleset it was stopped. The watcher passes it on to nobody.
  final String? prefix;

  Map<String, Object?> toJson() => {'destination': destination, 'protocol': protocol, 'port': ?port, 'prefix': ?prefix};

  @override
  String toString() => 'ReportRequest(destination, protocol, port, prefix)';
}

/// The answer of Subscribe.
final class SubscribeAnswer {
  const SubscribeAnswer({
    this.key,
    required this.destination,
    this.address,
    required this.protocol,
    required this.port,
    this.name,
    this.shown,
    this.project,
    this.at,
    this.prefix,
    this.deadline,
    this.verdict,
    this.source,
    this.missed,
  });

  factory SubscribeAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SubscribeAnswer(
      key: members.optional('key', Members.text),
      destination: members.required('destination', Members.text),
      address: members.optional('address', Members.text),
      protocol: members.required('protocol', Members.text),
      port: members.required('port', Members.whole),
      name: members.optional('name', Members.text),
      shown: members.optional('shown', Members.text),
      project: members.optional('project', Members.text),
      at: members.optional('at', Members.text),
      prefix: members.optional('prefix', Members.text),
      deadline: members.optional('deadline', Members.text),
      verdict: members.optional('verdict', Members.text),
      source: members.optional('source', Members.text),
      missed: members.optional('missed', Members.whole),
    );
  }

  /// Names the question, for Verdict: pass it back unchanged. Absent on a connection that is no question, since it is
  /// settled already or never asked about.
  final String? key;

  /// The address the task asked for.
  final String destination;

  /// The address an allow opens, for Verdict. Absent on a connection reported by the reader.
  final String? address;

  /// tcp or udp.
  final String protocol;

  /// The port, 0 when there is none.
  final int port;

  /// Always "", since no name belongs to a blocked address. On a question the watcher read itself alone.
  final String? name;

  /// What a person is shown: the address, with its port where there is one. Absent on a connection reported by the
  /// reader.
  final String? shown;

  /// The task's project. Absent on a connection reported by the reader.
  final String? project;

  /// When it was blocked, ISO-8601; with a verdict, when it was decided. Absent on a connection reported by the reader.
  final String? at;

  /// Where in the ruleset it was stopped. On a question the watcher read itself alone.
  final String? prefix;

  /// When the watcher gives up, ISO-8601: "" when it never will, and with a verdict, as nothing waits any more. It
  /// belongs to the question, not to the packet. Absent on a connection reported by the reader.
  final String? deadline;

  /// What was decided; absent while the question is open.
  ///
  /// One of [VerdictWord], or a word this code does not know.
  final String? verdict;

  /// Where the decision came from; absent while the question is open.
  ///
  /// One of [VerdictSource], or a word this code does not know.
  final String? source;

  /// How many events were dropped since the last one on this stream, because it was read more slowly than they arrived.
  /// Absent when none were.
  final int? missed;

  Map<String, Object?> toJson() => {
    'key': ?key,
    'destination': destination,
    'address': ?address,
    'protocol': protocol,
    'port': port,
    'name': ?name,
    'shown': ?shown,
    'project': ?project,
    'at': ?at,
    'prefix': ?prefix,
    'deadline': ?deadline,
    'verdict': ?verdict,
    'source': ?source,
    'missed': ?missed,
  };

  @override
  String toString() =>
      'SubscribeAnswer(key, destination, address, protocol, port, name, shown, project, at, prefix, deadline, verdict, source, missed)';
}

/// The request of Subscribe.
final class SubscribeRequest {
  const SubscribeRequest();

  factory SubscribeRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const SubscribeRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'SubscribeRequest()';
}

/// The answer of Verdict.
final class VerdictAnswer {
  const VerdictAnswer({required this.ok, this.error});

  factory VerdictAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return VerdictAnswer(ok: members.required('ok', Members.flag), error: members.optional('error', Members.text));
  }

  /// Whether the answer was taken.
  final bool ok;

  /// Why it was not taken, in words; absent with ok true.
  final String? error;

  Map<String, Object?> toJson() => {'ok': ok, 'error': ?error};

  @override
  String toString() => 'VerdictAnswer(ok, error)';
}

/// The request of Verdict.
final class VerdictRequest {
  const VerdictRequest({required this.key, required this.address, this.allow, this.by});

  factory VerdictRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return VerdictRequest(
      key: members.required('key', Members.text),
      address: members.required('address', Members.text),
      allow: members.optional('allow', Members.flag),
      by: members.optional('by', AnsweredBy.fromJson),
    );
  }

  /// The question's key, unchanged.
  final String key;

  /// The address to open when the verdict allows it, from the event.
  final String address;

  /// Whether to let it through; absent is no.
  final bool? allow;

  /// Who answered, as the daemon's own connection established them. The watcher records it as it is given. Absent when
  /// nobody established them.
  final AnsweredBy? by;

  Map<String, Object?> toJson() => {'key': key, 'address': address, 'allow': ?allow, 'by': ?by?.toJson()};

  @override
  String toString() => 'VerdictRequest(key, address, allow, by)';
}

/// The known words; a later version may add one.
abstract final class VerdictSource {
  static const prompt = 'prompt';
  static const client = 'client';
  static const granted = 'granted';
  static const limit = 'limit';
  static const host = 'host';
  static const withdrawal = 'withdrawal';

  static const values = [prompt, client, granted, limit, host, withdrawal];
}

/// The known words; a later version may add one.
abstract final class VerdictWord {
  static const allow = 'allow';
  static const deny = 'deny';
  static const timeout = 'timeout';
  static const withdrawn = 'withdrawn';

  static const values = [allow, deny, timeout, withdrawn];
}
