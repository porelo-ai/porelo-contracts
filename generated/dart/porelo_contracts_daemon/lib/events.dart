/// The contract Events 1.1.
///
/// The account's event log: what matters for security, and the life of each task with its runs' numbers.
library;

import 'package:porelo_contracts_wire/wire.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart' show CheckImpossibleReason, HostKey, PlaceUnreadableReason;

/// The contract's name, version, calls and errors.
abstract final class EventsContract {
  static const name = 'Events';
  static const major = 1, minor = 1;

  static const calls = [ContractCall('Events', '/Events/Events'), ContractCall('VerifyEvents', '/Events/VerifyEvents')];

  static const errors = [
    ListedError('CheckImpossible', 503),
    ListedError('EcosystemsNotListed', 500),
    ListedError('Failed', 500),
    ListedError('FileNameRefused', 422),
    ListedError('FirstStartRefused', 403),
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

/// Calls Events. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class EventsClient {
  EventsClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// The account's event log: every security-relevant event of this node - an approval or rejection, a clearance at run
  /// time, a hand-in, a credential a start gave, a project file applied, every task stopped at once - and the life of
  /// each task, from its creation to its removal, with the numbers of its runs. One line each, hash-chained, and each
  /// line's hash anchored in the user's systemd journal, which the account can append to but not rewrite. A read:
  /// nothing here changes anything.
  Future<EventsAnswer> events(EventsRequest request) =>
      _caller.once(EventsContract.name, 'Events', request.toJson(), EventsAnswer.fromJson);

  /// Checks the log's chain, and every line against the hashes the user's journal holds. 'holds' is true only when the
  /// chain is whole, every line is anchored but those ahead of the first anchored one and older than the oldest hash
  /// the journal still holds of this log, and the journal holds no hash the log has lost. A log with lines and no hash
  /// in the journal does not hold.
  Future<VerifyEventsAnswer> verifyEvents(VerifyEventsRequest request) =>
      _caller.once(EventsContract.name, 'VerifyEvents', request.toJson(), VerifyEventsAnswer.fromJson);
}

/// One event of the log. The log on the machine holds more, which this call does not answer: each line's number, and
/// for some lines who decided, a run and values. The hash covers them too.
final class Event {
  const Event({
    required this.at,
    required this.kind,
    required this.project,
    required this.task,
    required this.detail,
    required this.hash,
    required this.previous,
  });

  factory Event.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Event(
      at: members.required('at', Members.text),
      kind: members.required('kind', Members.text),
      project: members.required('project', Members.text),
      task: members.required('task', Members.text),
      detail: members.required('detail', Members.text),
      hash: members.required('hash', Members.text),
      previous: members.required('previous', Members.text),
    );
  }

  /// When it was recorded, ISO-8601.
  final String at;

  /// What happened. A reader shows a kind it does not know as it is, since a further one changes no version.
  ///
  /// - `approved`: A task's work was approved.
  /// - `rejected`: A task's work was rejected at its gate. By a task holding the right reject: task is the one that
  /// pushed, and detail names the task that rejected it, or says that the push was not discarded after all.
  /// - `arrived`: A push arrived at a task's gate: detail names its commits, when it arrived, and whether it was
  /// accepted, accepted unsigned, or refused and why.
  /// - `source-released`: What a source repository got of a task's work: detail names its directory, the state, the
  /// branch with the commit, and a reason where there is one.
  /// - `unheld`: A task's comment, reply or resolving of a thread went to its place at once, held for nobody: detail
  /// names the place and which of them it was, never its text.
  /// - `clearance`: A connection was allowed or denied while the task ran, or the task's clearance mode was changed.
  /// - `hand-in`: A file was handed into a task, or taken back.
  /// - `credential`: A start gave a task a credential beyond its agent's own.
  /// - `project-applied`: A project file was applied to this machine.
  /// - `started`: A task was started by another through its MCP endpoint: task is the one started, detail names the
  /// parent.
  /// - `task-created`: A task was made.
  /// - `run-started`: A run of a task began.
  /// - `run-ended`: A run of a task ended: detail names how, as done, failed, stopped or removed.
  /// - `run-numbers`: What an ended run took was recorded: its time, requests, tokens and tool calls, as far as known.
  /// The numbers are in the log on the machine, not in detail. It comes after the line that ended the run, not always
  /// as the next one.
  /// - `task-stopped`: A task was stopped. A run still open ended with it and has no `run-ended`.
  /// - `task-removed`: A task was removed. A run still open ended with it and has no `run-ended`.
  /// - `stopped-all`: Every task of the account was to stop at once: detail names those that stopped and those that did
  /// not.
  /// - `starts-held`: The account's unattended starts are held, as after a restart of the host: detail names the hold.
  /// - `starts-lifted`: Such a hold was lifted: detail names it and who lifted it.
  /// - `task-back`: A task a restart of the host interrupted came back.
  /// - `task-not-back`: A task a restart of the host interrupted could not come back: detail says why.
  /// - `view-opened`: A view of a task's virtual screen was opened.
  /// - `view-ended`: A view of a task's virtual screen ended. Where its command was killed, the line is written at the
  /// next opening.
  /// - `unreadable`: A line that cannot be read. Its other fields are "".
  final String kind;

  /// The project, or "".
  final String project;

  /// The task's container, or "".
  final String task;

  /// What happened, in words and values; never a secret.
  final String detail;

  /// This line's hash, and the one before it ("" for the first).
  final String hash;

  final String previous;

  Map<String, Object?> toJson() => {
    'at': at,
    'kind': kind,
    'project': project,
    'task': task,
    'detail': detail,
    'hash': hash,
    'previous': previous,
  };

  @override
  String toString() => 'Event(at, kind, project, task, detail, hash, previous)';
}

/// The answer of Events.
final class EventsAnswer {
  const EventsAnswer({required this.events});

  factory EventsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EventsAnswer(events: members.required('events', Members.listOf(Event.fromJson)));
  }

  final List<Event> events;

  Map<String, Object?> toJson() => {
    'events': [for (final e1 in events) e1.toJson()],
  };

  @override
  String toString() => 'EventsAnswer(events)';
}

/// The request of Events.
final class EventsRequest {
  const EventsRequest({this.since});

  factory EventsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EventsRequest(since: members.optional('since', Members.text));
  }

  /// Only events at or after this instant, as 2026-10-28T03:00:00Z. Omitted, all.
  final String? since;

  Map<String, Object?> toJson() => {'since': ?since};

  @override
  String toString() => 'EventsRequest(since)';
}

/// The answer of VerifyEvents.
final class VerifyEventsAnswer {
  const VerifyEventsAnswer({
    required this.holds,
    required this.lines,
    required this.firstBroken,
    required this.notAnchored,
    required this.missing,
    required this.anchorRead,
    required this.beforeAnchor,
  });

  factory VerifyEventsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return VerifyEventsAnswer(
      holds: members.required('holds', Members.flag),
      lines: members.required('lines', Members.whole),
      firstBroken: members.required('firstBroken', Members.whole),
      notAnchored: members.required('notAnchored', Members.listOf(Members.whole)),
      missing: members.required('missing', Members.listOf(Members.text)),
      anchorRead: members.required('anchorRead', Members.flag),
      beforeAnchor: members.required('beforeAnchor', Members.whole),
    );
  }

  final bool holds;

  final int lines;

  /// The number of the first line whose chain breaks, or 0.
  final int firstBroken;

  /// Lines whose hash the journal does not hold, other than those counted in beforeAnchor.
  final List<int> notAnchored;

  /// Hashes the journal holds that no line has: a line changed or removed afterwards.
  final List<String> missing;

  /// Whether the journal could be read at all; false means nothing was checked against it.
  final bool anchorRead;

  /// Lines ahead of the first anchored one and older than the oldest hash the journal still holds of this log, and not
  /// held: rotated out, vouched for by the chain alone.
  final int beforeAnchor;

  Map<String, Object?> toJson() => {
    'holds': holds,
    'lines': lines,
    'firstBroken': firstBroken,
    'notAnchored': notAnchored,
    'missing': missing,
    'anchorRead': anchorRead,
    'beforeAnchor': beforeAnchor,
  };

  @override
  String toString() => 'VerifyEventsAnswer(holds, lines, firstBroken, notAnchored, missing, anchorRead, beforeAnchor)';
}

/// The request of VerifyEvents.
final class VerifyEventsRequest {
  const VerifyEventsRequest();

  factory VerifyEventsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const VerifyEventsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'VerifyEventsRequest()';
}
