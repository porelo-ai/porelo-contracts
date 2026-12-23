/// The contract TaskReports 1.1.
///
/// What a task reports and shows to whoever started it.
library;

import 'package:porelo_contracts_wire/wire.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart' show CheckImpossibleReason, HostKey, PlaceUnreadableReason;

/// The contract's name, version, calls and errors.
abstract final class TaskReportsContract {
  static const name = 'TaskReports';
  static const major = 1, minor = 1;

  static const calls = [
    ContractCall('Done', '/TaskReports/Done'),
    ContractCall('Report', '/TaskReports/Report'),
    ContractCall('Reports', '/TaskReports/Reports'),
    ContractCall('Shown', '/TaskReports/Shown', streams: Streams.asked),
    ContractCall('ShownContent', '/TaskReports/ShownContent'),
  ];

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
    ListedError('NoSuchDraft', 404),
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

/// Calls TaskReports. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class TaskReportsClient {
  TaskReportsClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// The task's own declaration of how its work ended, carried only by a task socket whose project's mcp.methods
  /// includes Done. task must be that socket's task, never even a child or another project. A call over the person's
  /// socket, or naming anybody else, is NotItsOwn. outcome defaults to DONE. why is the one free text accepted: at most
  /// 1024 UTF-8 bytes, one line, no control characters, refused rather than trimmed or cut. BLOCKED requires a
  /// non-blank why; DONE without why stores "". It reaches only the task's reader, never another agent's prompt. Task
  /// sockets without Logs or Tail receive no ended in List or Watch. The daemon stores outcome, why and its time in its
  /// private durable task record, outside the mailbox mount. A declared DONE gives stopped or IDLE work activity DONE
  /// and state "done"; BLOCKED leaves activity as observed. Work that resumes output is WORKING again without losing
  /// the declaration; ENDED is unchanged. A later start clears the declaration. This replaces no completion message to
  /// the room, and neither stops nor removes the container.
  Future<DoneAnswer> done(DoneRequest request) =>
      _caller.once(TaskReportsContract.name, 'Done', request.toJson(), DoneAnswer.fromJson);

  /// The task reports back to whoever started it: plain text and a one-line kind, kept with the task's records and
  /// numbered in the task's own sequence. On the task socket only, when the project's limits.reports is above 0 and its
  /// mcp.methods includes Report; past the bound, NotAllowed names it. task must be that socket's task, else NotItsOwn.
  /// Porelo passes kind through unread and never checks it.
  Future<ReportAnswer> report(ReportRequest request) =>
      _caller.once(TaskReportsContract.name, 'Report', request.toJson(), ReportAnswer.fromJson);

  /// The reports after `after` (all when absent), oldest first, at most 1 MiB; `more` when some were left out. Kept as
  /// long as the task's records (records.kept_days), a removed task's included. Porelo keeps nothing about who read
  /// what: a reader keeps the last seq it took. last is the task's last sequence number.
  Future<ReportsAnswer> reports(ReportsRequest request) =>
      _caller.once(TaskReportsContract.name, 'Reports', request.toJson(), ReportsAnswer.fromJson);

  /// The task's kept drafts, oldest first, then, asked for a stream, one answer per change: a new draft, or one it was
  /// sent pushed out, again with dropped: true; each change is sent once. A draft kept and pushed out again between two
  /// looks, about twice a second, may never be sent. Without a stream it answers once with every kept draft. The drafts
  /// of a removed task are kept too: neither removing the task nor records.kept_days removes them, only limits.shown
  /// pushes them out. Never over a task socket.
  Future<ShownAnswer> shown(ShownRequest request) =>
      _caller.once(TaskReportsContract.name, 'Shown', request.toJson(), ShownAnswer.fromJson);

  /// As [shown], each answer as it comes.
  Stream<ShownAnswer> shownStream(ShownRequest request) =>
      _caller.stream(TaskReportsContract.name, 'Shown', request.toJson(), ShownAnswer.fromJson);

  /// The kept bytes of one draft from offset (0 when absent), standard base64, at most 262,144 bytes decoded per
  /// answer; more when bytes follow. NoSuchDraft for a number not kept. Never over a task socket.
  Future<ShownContentAnswer> shownContent(ShownContentRequest request) =>
      _caller.once(TaskReportsContract.name, 'ShownContent', request.toJson(), ShownContentAnswer.fromJson);
}

/// The answer of Done.
final class DoneAnswer {
  const DoneAnswer();

  factory DoneAnswer.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const DoneAnswer();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'DoneAnswer()';
}

/// The known words; a later version may add one.
abstract final class DoneOutcome {
  static const done = 'DONE';
  static const blocked = 'BLOCKED';

  static const values = [done, blocked];
}

/// The request of Done.
final class DoneRequest {
  const DoneRequest({required this.task, this.outcome, this.why});

  factory DoneRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DoneRequest(
      task: members.required('task', Members.text),
      outcome: members.optional('outcome', Members.text),
      why: members.optional('why', Members.text),
    );
  }

  final String task;

  /// One of [DoneOutcome], or a word this code does not know.
  final String? outcome;

  final String? why;

  Map<String, Object?> toJson() => {'task': task, 'outcome': ?outcome, 'why': ?why};

  @override
  String toString() => 'DoneRequest(task, outcome, why)';
}

/// The answer of Report.
final class ReportAnswer {
  const ReportAnswer({required this.seq});

  factory ReportAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReportAnswer(seq: members.required('seq', Members.whole));
  }

  final int seq;

  Map<String, Object?> toJson() => {'seq': seq};

  @override
  String toString() => 'ReportAnswer(seq)';
}

/// The request of Report.
final class ReportRequest {
  const ReportRequest({required this.task, required this.kind, required this.text});

  factory ReportRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReportRequest(
      task: members.required('task', Members.text),
      kind: members.required('kind', Members.text),
      text: members.required('text', Members.text),
    );
  }

  final String task;

  final String kind;

  final String text;

  Map<String, Object?> toJson() => {'task': task, 'kind': kind, 'text': text};

  @override
  String toString() => 'ReportRequest(task, kind, text)';
}

/// The answer of Reports.
final class ReportsAnswer {
  const ReportsAnswer({required this.reports, required this.last, required this.more});

  factory ReportsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReportsAnswer(
      reports: members.required('reports', Members.listOf(TaskReport.fromJson)),
      last: members.required('last', Members.whole),
      more: members.required('more', Members.flag),
    );
  }

  final List<TaskReport> reports;

  final int last;

  final bool more;

  Map<String, Object?> toJson() => {
    'reports': [for (final e1 in reports) e1.toJson()],
    'last': last,
    'more': more,
  };

  @override
  String toString() => 'ReportsAnswer(reports, last, more)';
}

/// The request of Reports.
final class ReportsRequest {
  const ReportsRequest({required this.task, this.after});

  factory ReportsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReportsRequest(
      task: members.required('task', Members.text),
      after: members.optional('after', Members.whole),
    );
  }

  final String task;

  final int? after;

  Map<String, Object?> toJson() => {'task': task, 'after': ?after};

  @override
  String toString() => 'ReportsRequest(task, after)';
}

/// The answer of Shown.
final class ShownAnswer {
  const ShownAnswer({required this.drafts});

  factory ShownAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ShownAnswer(drafts: members.required('drafts', Members.listOf(ShownDraft.fromJson)));
  }

  final List<ShownDraft> drafts;

  Map<String, Object?> toJson() => {
    'drafts': [for (final e1 in drafts) e1.toJson()],
  };

  @override
  String toString() => 'ShownAnswer(drafts)';
}

/// The answer of ShownContent.
final class ShownContentAnswer {
  const ShownContentAnswer({required this.data, required this.more});

  factory ShownContentAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ShownContentAnswer(
      data: members.required('data', Members.text),
      more: members.required('more', Members.flag),
    );
  }

  final String data;

  final bool more;

  Map<String, Object?> toJson() => {'data': data, 'more': more};

  @override
  String toString() => 'ShownContentAnswer(data, more)';
}

/// The request of ShownContent.
final class ShownContentRequest {
  const ShownContentRequest({required this.task, required this.number, this.offset});

  factory ShownContentRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ShownContentRequest(
      task: members.required('task', Members.text),
      number: members.required('number', Members.whole),
      offset: members.optional('offset', Members.whole),
    );
  }

  final String task;

  final int number;

  final int? offset;

  Map<String, Object?> toJson() => {'task': task, 'number': number, 'offset': ?offset};

  @override
  String toString() => 'ShownContentRequest(task, number, offset)';
}

/// A picture a task showed its person, as Porelo kept it: Porelo's own copy, named by Porelo's number.
final class ShownDraft {
  const ShownDraft({
    required this.number,
    required this.at,
    required this.kind,
    required this.size,
    required this.sha256,
    this.width,
    this.height,
    required this.name,
    this.dropped,
  });

  factory ShownDraft.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ShownDraft(
      number: members.required('number', Members.whole),
      at: members.required('at', Members.text),
      kind: members.required('kind', Members.text),
      size: members.required('size', Members.whole),
      sha256: members.required('sha256', Members.text),
      width: members.optional('width', Members.whole),
      height: members.optional('height', Members.whole),
      name: members.required('name', Members.text),
      dropped: members.optional('dropped', Members.flag),
    );
  }

  /// The task's own sequence, 1, 2, ...; never reused, also after the task is removed.
  final int number;

  /// When the host kept it, ISO-8601 UTC.
  final String at;

  /// png, jpeg, webp, gif or svg, as Porelo read it from the bytes, never from the file's name.
  final String kind;

  /// The kept bytes; for an svg, the cleaned ones.
  final int size;

  /// Lower-case hex SHA-256 of the kept bytes; for an svg, of the cleaned ones.
  final String sha256;

  /// In pixels, read from the picture's header; for an svg from its root's width and height, else its viewBox, and
  /// absent when it states none.
  final int? width;

  final int? height;

  /// The file name the agent gave, cleaned to display text (at most 128 characters, no control or bidirectional
  /// characters, no path). Shown only as text: never a path, link or name to open.
  final String name;

  /// true when this draft was pushed out past limits.shown: Porelo no longer keeps it, and ShownContent answers
  /// NoSuchDraft for it. Absent otherwise.
  final bool? dropped;

  Map<String, Object?> toJson() => {
    'number': number,
    'at': at,
    'kind': kind,
    'size': size,
    'sha256': sha256,
    'width': ?width,
    'height': ?height,
    'name': name,
    'dropped': ?dropped,
  };

  @override
  String toString() => 'ShownDraft(number, at, kind, size, sha256, width, height, name, dropped)';
}

/// The request of Shown.
final class ShownRequest {
  const ShownRequest({required this.task});

  factory ShownRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ShownRequest(task: members.required('task', Members.text));
  }

  final String task;

  Map<String, Object?> toJson() => {'task': task};

  @override
  String toString() => 'ShownRequest(task)';
}

/// Something a task reported back to whoever started it: plain text, numbered per task.
final class TaskReport {
  const TaskReport({required this.seq, required this.kind, required this.text, required this.at});

  factory TaskReport.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskReport(
      seq: members.required('seq', Members.whole),
      kind: members.required('kind', Members.text),
      text: members.required('text', Members.text),
      at: members.required('at', Members.text),
    );
  }

  /// The task's own sequence, 1, 2, ...; never reused, also after the task is removed.
  final int seq;

  /// One line the caller's brief asks for; Porelo passes it through unread and never checks it.
  final String kind;

  /// At most 65,536 characters; it may hold line breaks.
  final String text;

  /// When the host kept it, ISO-8601 UTC.
  final String at;

  Map<String, Object?> toJson() => {'seq': seq, 'kind': kind, 'text': text, 'at': at};

  @override
  String toString() => 'TaskReport(seq, kind, text, at)';
}
