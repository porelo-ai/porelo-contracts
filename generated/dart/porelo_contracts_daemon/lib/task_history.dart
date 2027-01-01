/// The contract TaskHistory 1.3.
///
/// What a task wrote and used: its logs, its usage and its work records.
library;

import 'package:porelo_contracts_wire/wire.dart';

import 'common.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart'
    show
        AgentEnded,
        Asked,
        Build,
        BuildJob,
        BuildRun,
        CheckImpossibleReason,
        CredentialHolder,
        CredentialInstance,
        EndOutcome,
        GatePush,
        GrantedNames,
        HeldRight,
        HostKey,
        Landed,
        MadeCheckout,
        MissingCredential,
        Need,
        ParameterValue,
        Place,
        PlaceUnreadableReason,
        SourcePush,
        SourcePushState,
        TaskAfterRestart,
        TaskBuilt,
        TaskEnded,
        TaskResult,
        TaskSource,
        TaskWorkspace,
        ToolAccess,
        ToolGrant;

/// The contract's name, version, calls and errors.
abstract final class TaskHistoryContract {
  static const name = 'TaskHistory';
  static const major = 1, minor = 3;

  static const calls = [
    ContractCall('LogArchive', '/TaskHistory/LogArchive'),
    ContractCall('LogBefore', '/TaskHistory/LogBefore'),
    ContractCall('Logs', '/TaskHistory/Logs'),
    ContractCall('RecordCalls', '/TaskHistory/RecordCalls'),
    ContractCall('Records', '/TaskHistory/Records'),
    ContractCall('ScreenBefore', '/TaskHistory/ScreenBefore'),
    ContractCall('Usage', '/TaskHistory/Usage'),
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
    ListedError('RecordChanged', 409),
    ListedError('StreamRequired', 422),
    ListedError('UnknownForge', 404),
    ListedError('UnknownHostKey', 409),
    ListedError('UpstreamUnreadable', 503),
    ListedError('VaultLocked', 503),
  ];
}

/// Calls TaskHistory. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class TaskHistoryClient {
  TaskHistoryClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// Keeps a task's logs, and what Porelo says about it, in one archive on this machine.
  ///
  /// Written under $XDG_STATE_HOME/porelo/archives/, readable by the account only, as 'porelo task logs <task> --zip'
  /// writes it: the helpers' logs and events.jsonl, the task's status, files and talk log as text, and SHA256SUMS. A
  /// daemon has no current directory, so it is written there and 'path' says where; an interface offers to save it from
  /// there. What the agent itself printed (task.log) goes in only with 'withAgentOutput', since it may hold
  /// confidential data.
  Future<LogArchiveAnswer> logArchive(LogArchiveRequest request) =>
      _caller.once(TaskHistoryContract.name, 'LogArchive', request.toJson(), LogArchiveAnswer.fromJson);

  /// A task log's lines before a position, for a client scrolling up past what Tail sent. A page, not a stream; the
  /// client asks again with the offset it got. A page fits one message as sent, escaped and formatted: fewer lines than
  /// asked when they are long, and one line too long alone comes cut.
  Future<LogBeforeAnswer> logBefore(LogBeforeRequest request) =>
      _caller.once(TaskHistoryContract.name, 'LogBefore', request.toJson(), LogBeforeAnswer.fromJson);

  /// Which logs a task has.
  ///
  /// Ask rather than assume: what a task writes depends on what it started - a task with no gate has no gate.log, one
  /// run with --clearance off has no clearance.log - so a client holding a list of names would show an empty viewer for
  /// a file that was never going to exist, and would never show one a later release adds. Empty for a task whose state
  /// directory is gone, which is what removal does.
  Future<LogsAnswer> logs(LogsRequest request) =>
      _caller.once(TaskHistoryContract.name, 'Logs', request.toJson(), LogsAnswer.fromJson);

  /// The rest of one record's tool calls, page by page, in the record's order, for the record as Records answered it.
  /// Each page fits one message; next is absent when this page holds the record's last call.
  Future<RecordCallsAnswer> recordCalls(RecordCallsRequest request) =>
      _caller.once(TaskHistoryContract.name, 'RecordCalls', request.toJson(), RecordCallsAnswer.fromJson);

  /// Answers a project's task records whose task ended at since or later, or works still, removed tasks' among them,
  /// oldest start first. since is ISO-8601: a time with its offset, or a date in the machine's zone. An empty project
  /// or a since that is no time answers InvalidParameter. Read as the person, never from a task's socket. A reply fits
  /// one message. What does not fit comes in pages: next is present when more records follow, and Records with the same
  /// project and since and with from set to that next answers them; the pages together give every record once, in
  /// order. A record too large alone for one message comes first in its page, alone, with its first calls and
  /// toolCallsNext. Records started after the first page was read (asOf) are left to the next Records without from; a
  /// record already answered that changes meanwhile is not answered again. A later page is answered from the records
  /// the first page read, which the daemon keeps five minutes (the 4 newest readings, at most 64 MiB of them together),
  /// so a run of pages reads the record files once; a page whose reading is no longer kept reads them again. A from
  /// whose record is then no longer stored answers RecordChanged; a from that is no RecordsFrom the daemon gave answers
  /// InvalidParameter naming from.
  Future<RecordsAnswer> records(RecordsRequest request) =>
      _caller.once(TaskHistoryContract.name, 'Records', request.toJson(), RecordsAnswer.fromJson);

  /// A terminal session's earlier output, from the recording porelod keeps of it, for scrolling past the lines Screen
  /// gives. Output older than the recording's start, which is kept as records.kept_days says, answers atStart true.
  Future<ScreenBeforeAnswer> screenBefore(ScreenBeforeRequest request) =>
      _caller.once(TaskHistoryContract.name, 'ScreenBefore', request.toJson(), ScreenBeforeAnswer.fromJson);

  /// Reads current usage or the last retained record of a removed task, without network access.
  Future<UsageAnswer> usage(UsageRequest request) =>
      _caller.once(TaskHistoryContract.name, 'Usage', request.toJson(), UsageAnswer.fromJson);
}

/// One log a task has written.
final class Log {
  const Log({required this.name, required this.bytes, required this.at, this.what});

  factory Log.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Log(
      name: members.required('name', Members.text),
      bytes: members.required('bytes', Members.whole),
      at: members.required('at', Members.text),
      what: members.optional('what', Members.text),
    );
  }

  /// Pass this to Tail unchanged.
  final String name;

  /// How large it is now.
  final int bytes;

  /// When it was last written, ISO-8601.
  final String at;

  /// What this log holds, for a name that does not say - absent where it does.
  ///
  /// Two files need it and they are the two somebody looks for: 'events.jsonl' is what the firewall stopped, and
  /// 'reader.err' is the process that records those complaining. A table of names at the client end would drift the day
  /// a file is added - the list grows, the new one has no sentence, and it looks like the ordinary case. Only this side
  /// knows which files exist.
  ///
  /// Absent, empty and whitespace all mean the same thing: nothing to say. Sent absent rather than empty, because an
  /// empty line under a name reads as a description that failed.
  final String? what;

  Map<String, Object?> toJson() => {'name': name, 'bytes': bytes, 'at': at, 'what': ?what};

  @override
  String toString() => 'Log(name, bytes, at, what)';
}

/// The answer of LogArchive.
final class LogArchiveAnswer {
  const LogArchiveAnswer({required this.path, required this.files});

  factory LogArchiveAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LogArchiveAnswer(
      path: members.required('path', Members.text),
      files: members.required('files', Members.listOf(Members.text)),
    );
  }

  final String path;

  final List<String> files;

  Map<String, Object?> toJson() => {'path': path, 'files': files};

  @override
  String toString() => 'LogArchiveAnswer(path, files)';
}

/// The request of LogArchive.
final class LogArchiveRequest {
  const LogArchiveRequest({required this.task, this.withAgentOutput});

  factory LogArchiveRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LogArchiveRequest(
      task: members.required('task', Members.text),
      withAgentOutput: members.optional('withAgentOutput', Members.flag),
    );
  }

  final String task;

  final bool? withAgentOutput;

  Map<String, Object?> toJson() => {'task': task, 'withAgentOutput': ?withAgentOutput};

  @override
  String toString() => 'LogArchiveRequest(task, withAgentOutput)';
}

/// The answer of LogBefore.
final class LogBeforeAnswer {
  const LogBeforeAnswer({required this.lines, required this.offset, required this.atStart});

  factory LogBeforeAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LogBeforeAnswer(
      lines: members.required('lines', Members.listOf(Members.text)),
      offset: members.required('offset', Members.whole),
      atStart: members.required('atStart', Members.flag),
    );
  }

  final List<String> lines;

  /// Byte position where the first returned line starts: the next call's before.
  final int offset;

  /// True when offset is 0: nothing lies before.
  final bool atStart;

  Map<String, Object?> toJson() => {'lines': lines, 'offset': offset, 'atStart': atStart};

  @override
  String toString() => 'LogBeforeAnswer(lines, offset, atStart)';
}

/// The request of LogBefore.
final class LogBeforeRequest {
  const LogBeforeRequest({
    required this.task,
    required this.log,
    required this.of,
    required this.before,
    required this.lines,
    this.formatted,
  });

  factory LogBeforeRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LogBeforeRequest(
      task: members.required('task', Members.text),
      log: members.required('log', Members.text),
      of: members.required('of', Members.text),
      before: members.required('before', Members.whole),
      lines: members.required('lines', Members.whole),
      formatted: members.optional('formatted', Members.flag),
    );
  }

  /// Container name.
  final String task;

  /// File name within the task's state directory, ending in .log. Not a path.
  final String log;

  /// Tail's of for the log the position is in. A log made anew since, as a new run's, is NoSuchLog, though the new one
  /// has grown past the position; a call without it is InvalidParameter.
  final String of;

  /// A byte position Tail or this method returned as offset; the lines end just before it. Any line start is taken, and
  /// so is the start of a piece of a line longer than a page, which comes in pieces from its end; any other position
  /// inside a line, or below 0, is InvalidParameter, never a guess, and one past the log's end is NoSuchLog.
  final int before;

  /// How many lines at most, 1 to 1000; anything else is InvalidParameter.
  final int lines;

  /// As for Tail.
  final bool? formatted;

  Map<String, Object?> toJson() => {
    'task': task,
    'log': log,
    'of': of,
    'before': before,
    'lines': lines,
    'formatted': ?formatted,
  };

  @override
  String toString() => 'LogBeforeRequest(task, log, of, before, lines, formatted)';
}

/// The answer of Logs.
final class LogsAnswer {
  const LogsAnswer({required this.logs});

  factory LogsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LogsAnswer(logs: members.required('logs', Members.listOf(Log.fromJson)));
  }

  final List<Log> logs;

  Map<String, Object?> toJson() => {
    'logs': [for (final e1 in logs) e1.toJson()],
  };

  @override
  String toString() => 'LogsAnswer(logs)';
}

/// The request of Logs.
final class LogsRequest {
  const LogsRequest({required this.task});

  factory LogsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LogsRequest(task: members.required('task', Members.text));
  }

  final String task;

  Map<String, Object?> toJson() => {'task': task};

  @override
  String toString() => 'LogsRequest(task)';
}

/// The answer of RecordCalls.
final class RecordCallsAnswer {
  const RecordCallsAnswer({required this.toolCalls, this.next});

  factory RecordCallsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RecordCallsAnswer(
      toolCalls: members.required('toolCalls', Members.listOf(ToolCall.fromJson)),
      next: members.optional('next', Members.whole),
    );
  }

  final List<ToolCall> toolCalls;

  final int? next;

  Map<String, Object?> toJson() => {
    'toolCalls': [for (final e1 in toolCalls) e1.toJson()],
    'next': ?next,
  };

  @override
  String toString() => 'RecordCallsAnswer(toolCalls, next)';
}

/// The request of RecordCalls.
final class RecordCallsRequest {
  const RecordCallsRequest({
    required this.project,
    required this.task,
    required this.startedAt,
    this.updatedAt,
    required this.from,
  });

  factory RecordCallsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RecordCallsRequest(
      project: members.required('project', Members.text),
      task: members.required('task', Members.text),
      startedAt: members.required('startedAt', Members.text),
      updatedAt: members.optional('updatedAt', Members.text),
      from: members.required('from', Members.whole),
    );
  }

  final String project;

  /// The record's task, startedAt and updatedAt, as Records answered them; updatedAt absent where the record had none.
  final String task;

  final String startedAt;

  final String? updatedAt;

  /// The record's toolCallsNext, or a page's next. A position at or past the record's last call, or below 0, answers
  /// InvalidParameter naming from.
  final int from;

  Map<String, Object?> toJson() => {
    'project': project,
    'task': task,
    'startedAt': startedAt,
    'updatedAt': ?updatedAt,
    'from': from,
  };

  @override
  String toString() => 'RecordCallsRequest(project, task, startedAt, updatedAt, from)';
}

/// The answer of Records.
final class RecordsAnswer {
  const RecordsAnswer({required this.records, this.next});

  factory RecordsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RecordsAnswer(
      records: members.required('records', Members.listOf(TaskRecord.fromJson)),
      next: members.optional('next', RecordsFrom.fromJson),
    );
  }

  final List<TaskRecord> records;

  final RecordsFrom? next;

  Map<String, Object?> toJson() => {
    'records': [for (final e1 in records) e1.toJson()],
    'next': ?next?.toJson(),
  };

  @override
  String toString() => 'RecordsAnswer(records, next)';
}

/// Where the next page of Records starts: given by the daemon, passed back whole, never made by a client.
final class RecordsFrom {
  const RecordsFrom({required this.asOf, required this.startedAt, required this.task});

  factory RecordsFrom.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RecordsFrom(
      asOf: members.required('asOf', Members.text),
      startedAt: members.required('startedAt', Members.text),
      task: members.required('task', Members.text),
    );
  }

  /// When the first page was read, ISO-8601: no later page answers a record started after it.
  final String asOf;

  /// The startedAt and task of the first record the next page answers, which together name it.
  final String startedAt;

  final String task;

  Map<String, Object?> toJson() => {'asOf': asOf, 'startedAt': startedAt, 'task': task};

  @override
  String toString() => 'RecordsFrom(asOf, startedAt, task)';
}

/// The request of Records.
final class RecordsRequest {
  const RecordsRequest({required this.project, required this.since, this.from});

  factory RecordsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RecordsRequest(
      project: members.required('project', Members.text),
      since: members.required('since', Members.text),
      from: members.optional('from', RecordsFrom.fromJson),
    );
  }

  final String project;

  final String since;

  final RecordsFrom? from;

  Map<String, Object?> toJson() => {'project': project, 'since': since, 'from': ?from?.toJson()};

  @override
  String toString() => 'RecordsRequest(project, since, from)';
}

/// The answer of ScreenBefore.
final class ScreenBeforeAnswer {
  const ScreenBeforeAnswer({required this.lines, required this.offset, required this.atStart});

  factory ScreenBeforeAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ScreenBeforeAnswer(
      lines: members.required('lines', Members.listOf(Members.text)),
      offset: members.required('offset', Members.whole),
      atStart: members.required('atStart', Members.flag),
    );
  }

  final List<String> lines;

  /// Byte position where the first returned line starts: the next call's before.
  final int offset;

  /// True when nothing older is kept.
  final bool atStart;

  Map<String, Object?> toJson() => {'lines': lines, 'offset': offset, 'atStart': atStart};

  @override
  String toString() => 'ScreenBeforeAnswer(lines, offset, atStart)';
}

/// The request of ScreenBefore.
final class ScreenBeforeRequest {
  const ScreenBeforeRequest({
    required this.task,
    required this.of,
    required this.before,
    required this.lines,
    this.escapes,
  });

  factory ScreenBeforeRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ScreenBeforeRequest(
      task: members.required('task', Members.text),
      of: members.required('of', Members.text),
      before: members.required('before', Members.whole),
      lines: members.required('lines', Members.whole),
      escapes: members.optional('escapes', Members.flag),
    );
  }

  /// Container name.
  final String task;

  /// Screen's of for the recording the position is in. A recording begun anew since, as a new session's, is NoSuchLog,
  /// though the new one has grown past the position; a call without it is InvalidParameter.
  final String of;

  /// A byte position Screen gave as end or this method gave as offset; the lines end just before it. Any line start is
  /// taken, and so is a piece's start in a line longer than a page; any other position inside a line, or below 0, is
  /// InvalidParameter, one past the recording's end is NoSuchLog, and one older than what is kept answers atStart true.
  final int before;

  /// How many lines at most, 1 to 1000; anything else is InvalidParameter.
  final int lines;

  /// As for Screen.
  final bool? escapes;

  Map<String, Object?> toJson() => {'task': task, 'of': of, 'before': before, 'lines': lines, 'escapes': ?escapes};

  @override
  String toString() => 'ScreenBeforeRequest(task, of, before, lines, escapes)';
}

/// A sub-agent's tokens as its agent's stream counts them, each kind as UsageTotals names it.
final class SubAgentTokens {
  const SubAgentTokens({this.input, this.cacheRead, this.cacheWrite, this.output, this.reasoning});

  factory SubAgentTokens.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SubAgentTokens(
      input: members.optional('input', Members.whole),
      cacheRead: members.optional('cacheRead', Members.whole),
      cacheWrite: members.optional('cacheWrite', Members.whole),
      output: members.optional('output', Members.whole),
      reasoning: members.optional('reasoning', Members.whole),
    );
  }

  final int? input;

  final int? cacheRead;

  final int? cacheWrite;

  final int? output;

  final int? reasoning;

  Map<String, Object?> toJson() => {
    'input': ?input,
    'cacheRead': ?cacheRead,
    'cacheWrite': ?cacheWrite,
    'output': ?output,
    'reasoning': ?reasoning,
  };

  @override
  String toString() => 'SubAgentTokens(input, cacheRead, cacheWrite, output, reasoning)';
}

/// What one task worked on, from when to when, and with what: written when the task is made, completed at each run's
/// end, at a stop and at its removal, and kept past the removal as its usage record is.
final class TaskRecord {
  const TaskRecord({
    required this.task,
    required this.name,
    required this.project,
    this.repository,
    this.noAgent,
    this.parameters,
    this.agent,
    this.model,
    required this.modelFrom,
    this.effort,
    required this.startedAt,
    this.updatedAt,
    this.callerKey,
    this.afterRestart,
    this.afterRestartWhy,
    this.resumedAt,
    this.agentEnded,
    this.ended,
    this.landed,
    this.endedAt,
    this.end,
    required this.totals,
    required this.toolCallsAsked,
    required this.toolCalls,
    this.toolCallsNext,
    this.runs,
    required this.workspace,
    required this.rights,
    required this.toolGrants,
    required this.readLanded,
    required this.projectServices,
    this.place,
    this.pullRequestNumber,
    this.held,
    this.sources,
    this.built,
    this.checkoutMade,
    this.runtime,
    this.lacks,
    this.weaker = true,
  });

  factory TaskRecord.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskRecord(
      task: members.required('task', Members.text),
      name: members.required('name', Members.text),
      project: members.required('project', Members.text),
      repository: members.optional('repository', Members.text),
      noAgent: members.optional('noAgent', Members.flag),
      parameters: members.optional('parameters', Members.mapOf(ParameterValue.fromJson)),
      agent: members.optional('agent', Members.text),
      model: members.optional('model', Members.text),
      modelFrom: members.required('modelFrom', Members.text),
      effort: members.optional('effort', Members.text),
      startedAt: members.required('startedAt', Members.text),
      updatedAt: members.optional('updatedAt', Members.text),
      callerKey: members.optional('callerKey', Members.text),
      afterRestart: members.optional('afterRestart', Members.text),
      afterRestartWhy: members.optional('afterRestartWhy', Members.text),
      resumedAt: members.optional('resumedAt', Members.text),
      agentEnded: members.optional('agentEnded', AgentEnded.fromJson),
      ended: members.optional('ended', TaskEnded.fromJson),
      landed: members.optional('landed', Members.listOf(Landed.fromJson)),
      endedAt: members.optional('endedAt', Members.text),
      end: members.optional('end', Members.text),
      totals: members.required('totals', UsageTotals.fromJson),
      toolCallsAsked: members.required('toolCallsAsked', Members.text),
      toolCalls: members.required('toolCalls', Members.listOf(ToolCall.fromJson)),
      toolCallsNext: members.optional('toolCallsNext', Members.whole),
      runs: members.optional('runs', Members.whole),
      workspace: members.required('workspace', Members.text),
      rights: members.required('rights', Members.listOf(Members.text)),
      toolGrants: members.required('toolGrants', Members.listOf(ToolGrant.fromJson)),
      readLanded: members.required('readLanded', Members.listOf(Members.text)),
      projectServices: members.required('projectServices', Members.flag),
      place: members.optional('place', Place.fromJson),
      pullRequestNumber: members.optional('pullRequestNumber', Members.whole),
      held: members.optional('held', Members.whole),
      sources: members.optional('sources', Members.listOf(TaskSource.fromJson)),
      built: members.optional('built', Members.text),
      checkoutMade: members.optional('checkoutMade', MadeCheckout.fromJson),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
      weaker: members.optional('weaker', Members.flag) ?? true,
    );
  }

  /// The task's container name.
  final String task;

  /// The task's own name, read from its identity: the name its branch porelo/<name> and a start's readLanded name it
  /// by. "" only for a record older than this field whose task's identity is gone.
  final String name;

  final String project;

  final String? repository;

  /// Whether it was started without an agent, as Task.noAgent; absent in older records.
  final bool? noAgent;

  /// The values it was started with, as Task.parameters; absent in older records.
  final Map<String, ParameterValue>? parameters;

  final String? agent;

  /// Absent for the agent's default; modelFrom as Task.modelFrom.
  final String? model;

  final String modelFrom;

  /// The reasoning effort, as Task.effort; absent when the start named none.
  final String? effort;

  /// ISO-8601. endedAt and end are absent while it works. A run whose waiting process is gone, a restarted porelod's
  /// too, gets them within a minute of its end; one a restart of the machine interrupted keeps them absent.
  final String startedAt;

  /// ISO-8601 time of the record's last write, preserved by keep and restore; absent in older records.
  final String? updatedAt;

  /// As Task.callerKey; absent when its start was given none.
  final String? callerKey;

  /// As Task.afterRestart and afterRestartWhy; absent for a task no restart took.
  ///
  /// One of [TaskAfterRestart], or a word this code does not know.
  final String? afterRestart;

  final String? afterRestartWhy;

  /// When Go on last brought the task back after a restart of the host, ISO-8601 UTC; the record stays the same one,
  /// not ended, with its name and caller key. Absent when it was never brought back.
  final String? resumedAt;

  /// As Task.agentEnded, ended and landed, kept with the record at a run's end and at the task's removal, so a reader
  /// that comes after the task left the list still reads how its run ended, what its task declared and where its work
  /// landed. Absent where the record kept none, and in older records.
  final AgentEnded? agentEnded;

  final TaskEnded? ended;

  final List<Landed>? landed;

  final String? endedAt;

  /// done or failed for a run's exit code, else stopped or removed, whichever came first since its last run.
  final String? end;

  /// The usage record's totals, as Usage answers them: live while the task is there, as kept at its removal after.
  final UsageTotals totals;

  /// ASKED when its agent read its runs' tool calls, CANNOT_SAY when it could not (never read as no tool having run),
  /// DID_NOT_ASK when no unattended run was read: an attended session is not measured. A run that ended after the
  /// process waiting for it is CANNOT_SAY.
  ///
  /// One of [Asked], or a word this code does not know.
  final String toolCallsAsked;

  /// Every call of all its runs, in their order; only the first of them when toolCallsNext is present.
  final List<ToolCall> toolCalls;

  /// Present when the record with all its calls would not fit one message: toolCalls holds its first calls, and
  /// RecordCalls from this position gives the rest. Absent when toolCalls is whole.
  final int? toolCallsNext;

  /// The unattended runs whose calls the record holds; absent in older records.
  final int? runs;

  /// As Task.workspace, rights, readLanded and projectServices, for the record's start.
  ///
  /// One of [TaskWorkspace], or a word this code does not know.
  final String workspace;

  /// One of [HeldRight], or a word this code does not know.
  final List<String> rights;

  /// As Task.toolGrants, for the record's start; [] in older records.
  final List<ToolGrant> toolGrants;

  final List<String> readLanded;

  final bool projectServices;

  /// As Task.place, for the record's last run; absent in older records.
  final Place? place;

  /// As Task.pullRequestNumber; absent in older records.
  final int? pullRequestNumber;

  /// As Task.held; absent in older records.
  final int? held;

  /// As Task.sources, built and checkoutMade; absent in older records.
  final List<TaskSource>? sources;

  /// One of [TaskBuilt], or a word this code does not know.
  final String? built;

  final MadeCheckout? checkoutMade;

  /// As Task.runtime of TaskControl, for the record's last start, kept after the task's removal. Absent, it is not
  /// known.
  final String? runtime;

  /// As Task.lacks of TaskControl, for the record's last start, kept after the task's removal. Empty, it lacked none;
  /// absent, nothing is known.
  final List<String>? lacks;

  /// As Task.weaker of TaskControl, for the record's last start, kept after the task's removal. Absent, it reads as
  /// true.
  final bool weaker;

  Map<String, Object?> toJson() => {
    'task': task,
    'name': name,
    'project': project,
    'repository': ?repository,
    'noAgent': ?noAgent,
    if (parameters case final v1?) 'parameters': {for (final e2 in v1.entries) e2.key: e2.value.toJson()},
    'agent': ?agent,
    'model': ?model,
    'modelFrom': modelFrom,
    'effort': ?effort,
    'startedAt': startedAt,
    'updatedAt': ?updatedAt,
    'callerKey': ?callerKey,
    'afterRestart': ?afterRestart,
    'afterRestartWhy': ?afterRestartWhy,
    'resumedAt': ?resumedAt,
    'agentEnded': ?agentEnded?.toJson(),
    'ended': ?ended?.toJson(),
    if (landed case final v1?) 'landed': [for (final e2 in v1) e2.toJson()],
    'endedAt': ?endedAt,
    'end': ?end,
    'totals': totals.toJson(),
    'toolCallsAsked': toolCallsAsked,
    'toolCalls': [for (final e1 in toolCalls) e1.toJson()],
    'toolCallsNext': ?toolCallsNext,
    'runs': ?runs,
    'workspace': workspace,
    'rights': rights,
    'toolGrants': [for (final e1 in toolGrants) e1.toJson()],
    'readLanded': readLanded,
    'projectServices': projectServices,
    'place': ?place?.toJson(),
    'pullRequestNumber': ?pullRequestNumber,
    'held': ?held,
    if (sources case final v1?) 'sources': [for (final e2 in v1) e2.toJson()],
    'built': ?built,
    'checkoutMade': ?checkoutMade?.toJson(),
    'runtime': ?runtime,
    'lacks': ?lacks,
    'weaker': weaker,
  };

  @override
  String toString() =>
      'TaskRecord(task, name, project, repository, noAgent, parameters, agent, model, modelFrom, effort, startedAt, updatedAt, callerKey, afterRestart, afterRestartWhy, resumedAt, agentEnded, ended, landed, endedAt, end, totals, toolCallsAsked, toolCalls, toolCallsNext, runs, workspace, rights, toolGrants, readLanded, projectServices, place, pullRequestNumber, held, sources, built, checkoutMade, runtime, lacks, weaker)';
}

/// One tool call of a task's unattended run, in Porelo's own format: each agent maps its stream into it, and porelod
/// keeps no provider's shape.
final class ToolCall {
  const ToolCall({
    required this.task,
    this.id,
    this.parent,
    this.run,
    required this.tool,
    required this.kind,
    required this.start,
    required this.startFrom,
    this.end,
    this.endFrom,
    this.command,
    required this.background,
    this.subAgent,
    this.tokens,
  });

  factory ToolCall.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ToolCall(
      task: members.required('task', Members.text),
      id: members.optional('id', Members.text),
      parent: members.optional('parent', Members.text),
      run: members.optional('run', Members.whole),
      tool: members.required('tool', Members.text),
      kind: members.required('kind', Members.text),
      start: members.required('start', Members.text),
      startFrom: members.required('startFrom', Members.text),
      end: members.optional('end', Members.text),
      endFrom: members.optional('endFrom', Members.text),
      command: members.optional('command', Members.text),
      background: members.required('background', Members.flag),
      subAgent: members.optional('subAgent', Members.text),
      tokens: members.optional('tokens', SubAgentTokens.fromJson),
    );
  }

  /// The task's container name.
  final String task;

  /// The agent's own id of the call, 1 to 128 characters of printable ASCII without a space; with run, it names one
  /// call of the record. Absent in older records.
  final String? id;

  /// The id of the sub-agent call of the same run it ran under, when that call started before it and had not ended;
  /// absent outside any sub-agent.
  final String? parent;

  /// The unattended run of the task it came from, counted from 1; absent in older records.
  final int? run;

  /// The agent's own name for the tool, 1 to 128 characters of printable ASCII, else "".
  final String tool;

  /// shell, edit, read, search, web, sub-agent, mcp or other; a kind the agent cannot tell is other. A later release
  /// may add one; show an unknown one by its text.
  final String kind;

  /// ISO-8601, and where it came from: stream (the agent's own time), duration (the other end's time less or plus the
  /// duration the end gave) or arrival (when porelod read the line).
  final String start;

  final String startFrom;

  /// Absent for a call the run never ended. A call in the background ends when its job ends, joined by the job's id.
  final String? end;

  final String? endFrom;

  /// A shell call's whole command line, masked by porelod before it was stored: a token, password or key given as an
  /// option's value, an Authorization header's value, an environment value whose name ends in _TOKEN, _KEY, _SECRET or
  /// _PASSWORD, a URL's user information, a string shaped like a known credential (also inside a longer word) and every
  /// non-blank value of the vault read as ***, the rest of the line kept. Every command line is *** whole when the
  /// vault could not be read. Absent for any other kind.
  final String? command;

  final bool background;

  /// The name a sub-agent was given by its agent: for a sub-agent call its own, else the sub-agent's it ran under,
  /// followed up through nested sub-agents. Absent outside any named sub-agent.
  final String? subAgent;

  /// For a sub-agent call, the tokens the sub-agent spent as its agent's stream gave them at its first end, each kind
  /// absent where it gave none; absent for every other call and where the stream gives none. The task's totals stay the
  /// usage record's.
  final SubAgentTokens? tokens;

  Map<String, Object?> toJson() => {
    'task': task,
    'id': ?id,
    'parent': ?parent,
    'run': ?run,
    'tool': tool,
    'kind': kind,
    'start': start,
    'startFrom': startFrom,
    'end': ?end,
    'endFrom': ?endFrom,
    'command': ?command,
    'background': background,
    'subAgent': ?subAgent,
    'tokens': ?tokens?.toJson(),
  };

  @override
  String toString() =>
      'ToolCall(task, id, parent, run, tool, kind, start, startFrom, end, endFrom, command, background, subAgent, tokens)';
}

/// Local hours include the UTC offset so repeated hours remain separate.
final class Usage {
  const Usage({
    required this.state,
    required this.totals,
    required this.models,
    required this.agents,
    required this.days,
    required this.hours,
  });

  factory Usage.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Usage(
      state: members.required('state', Members.text),
      totals: members.required('totals', UsageTotals.fromJson),
      models: members.required('models', Members.listOf(UsageGroup.fromJson)),
      agents: members.required('agents', Members.listOf(UsageGroup.fromJson)),
      days: members.required('days', Members.listOf(UsageGroup.fromJson)),
      hours: members.required('hours', Members.listOf(UsageGroup.fromJson)),
    );
  }

  /// One of [UsageState], or a word this code does not know.
  final String state;

  final UsageTotals totals;

  final List<UsageGroup> models;

  final List<UsageGroup> agents;

  final List<UsageGroup> days;

  final List<UsageGroup> hours;

  Map<String, Object?> toJson() => {
    'state': state,
    'totals': totals.toJson(),
    'models': [for (final e1 in models) e1.toJson()],
    'agents': [for (final e1 in agents) e1.toJson()],
    'days': [for (final e1 in days) e1.toJson()],
    'hours': [for (final e1 in hours) e1.toJson()],
  };

  @override
  String toString() => 'Usage(state, totals, models, agents, days, hours)';
}

/// The answer of Usage.
final class UsageAnswer {
  const UsageAnswer({required this.usage});

  factory UsageAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return UsageAnswer(usage: members.required('usage', Usage.fromJson));
  }

  final Usage usage;

  Map<String, Object?> toJson() => {'usage': usage.toJson()};

  @override
  String toString() => 'UsageAnswer(usage)';
}

/// Reported token totals. tokens is null only where no request of the set reported the kind; missing counts only the
/// requests whose format reports the kind and whose reply left it out (a cut stream, a failed request), never one whose
/// format does not report it. A line of a format Porelo does not know counts every kind it left out as missing.
final class UsageCount {
  const UsageCount({required this.tokens, required this.missing});

  factory UsageCount.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return UsageCount(
      tokens: members.nullable('tokens', Members.whole),
      missing: members.required('missing', Members.whole),
    );
  }

  final int? tokens;

  final int missing;

  Map<String, Object?> toJson() => {'tokens': tokens, 'missing': missing};

  @override
  String toString() => 'UsageCount(tokens, missing)';
}

/// The totals of one group: a model, an agent, a day or an hour.
final class UsageGroup {
  const UsageGroup({required this.name, required this.totals});

  factory UsageGroup.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return UsageGroup(
      name: members.required('name', Members.text),
      totals: members.required('totals', UsageTotals.fromJson),
    );
  }

  final String name;

  final UsageTotals totals;

  Map<String, Object?> toJson() => {'name': name, 'totals': totals.toJson()};

  @override
  String toString() => 'UsageGroup(name, totals)';
}

/// The request of Usage.
final class UsageRequest {
  const UsageRequest({required this.task});

  factory UsageRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return UsageRequest(task: members.required('task', Members.text));
  }

  final String task;

  Map<String, Object?> toJson() => {'task': task};

  @override
  String toString() => 'UsageRequest(task)';
}

/// The known words; a later version may add one.
abstract final class UsageState {
  static const available = 'available';
  static const absent = 'absent';
  static const unreadable = 'unreadable';

  static const values = [available, absent, unreadable];
}

/// output includes reasoning in every format; reasoning is the part of it a format names, and absent for a format that
/// names none. A total of tokens is input + cacheRead + cacheWrite + output, never output plus reasoning.
final class UsageTotals {
  const UsageTotals({
    required this.requests,
    required this.input,
    required this.cacheRead,
    required this.cacheWrite,
    required this.output,
    required this.reasoning,
  });

  factory UsageTotals.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return UsageTotals(
      requests: members.required('requests', Members.whole),
      input: members.required('input', UsageCount.fromJson),
      cacheRead: members.required('cacheRead', UsageCount.fromJson),
      cacheWrite: members.required('cacheWrite', UsageCount.fromJson),
      output: members.required('output', UsageCount.fromJson),
      reasoning: members.required('reasoning', UsageCount.fromJson),
    );
  }

  final int requests;

  final UsageCount input;

  final UsageCount cacheRead;

  final UsageCount cacheWrite;

  final UsageCount output;

  final UsageCount reasoning;

  Map<String, Object?> toJson() => {
    'requests': requests,
    'input': input.toJson(),
    'cacheRead': cacheRead.toJson(),
    'cacheWrite': cacheWrite.toJson(),
    'output': output.toJson(),
    'reasoning': reasoning.toJson(),
  };

  @override
  String toString() => 'UsageTotals(requests, input, cacheRead, cacheWrite, output, reasoning)';
}
