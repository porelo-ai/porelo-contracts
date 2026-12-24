/// The contract TaskFiles 1.2.
///
/// Files handed to a running task.
library;

import 'package:porelo_contracts_wire/wire.dart';

import 'common.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart' show CheckImpossibleReason, HandedFile, HostKey, PlaceUnreadableReason;

/// The contract's name, version, calls and errors.
abstract final class TaskFilesContract {
  static const name = 'TaskFiles';
  static const major = 1, minor = 2;

  static const calls = [
    ContractCall('HandIn', '/TaskFiles/HandIn'),
    ContractCall('HandInFetched', '/TaskFiles/HandInFetched'),
    ContractCall('HandIns', '/TaskFiles/HandIns'),
    ContractCall('TakeBack', '/TaskFiles/TakeBack'),
  ];

  static const errors = [
    ListedError('CheckImpossible', 503),
    ListedError('EcosystemsNotListed', 500),
    ListedError('Failed', 500),
    ListedError('FileDiffers', 422),
    ListedError('FileNameRefused', 422),
    ListedError('FileTooLarge', 422),
    ListedError('FirstStartRefused', 403),
    ListedError('HandInInProgress', 409),
    ListedError('InvalidParameter', 422),
    ListedError('MethodNotFound', 404),
    ListedError('NoConversation', 404),
    ListedError('NoPullRequest', 404),
    ListedError('NoSuchDestination', 404),
    ListedError('NoSuchFile', 404),
    ListedError('NoSuchLog', 404),
    ListedError('NoSuchProject', 404),
    ListedError('NoSuchPullRequest', 404),
    ListedError('NoSuchTask', 404),
    ListedError('NotAPicture', 422),
    ListedError('NotAllowed', 403),
    ListedError('NotItsOwn', 403),
    ListedError('NotRunning', 409),
    ListedError('NotTheTasksPush', 403),
    ListedError('PartOutOfOrder', 409),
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

/// Calls TaskFiles. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class TaskFilesClient {
  TaskFilesClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// Hands a file to a running task. It appears in the container as /porelo/files/<name>, owned by root and readable by
  /// the agent, which cannot change or remove it, and it appears whole or not at all: nothing reaches the task until
  /// the last part has arrived and the content's sha256 is what the caller said.
  ///
  /// In parts, because a reply is one message: a whole request, the JSON around 'part' included, may be at most 8 MiB
  /// (8 388 608 bytes), so a part's base64 stays below about 8 000 000 characters. Any part from 1 byte up is accepted;
  /// parts of at most 2 MiB decoded are recommended, and a client on a slow link sends smaller ones. Every part repeats
  /// name, bytes and sha256, and 'offset' is where it starts. A client on another machine carries bytes over this,
  /// never a path, so the same call works from anywhere the socket reaches.
  ///
  /// A part whose offset is not what the daemon holds for that name, bytes and sha256 is refused as PartOutOfOrder,
  /// which says where to go on: a client resumes there after a lost connection. A hand-in nobody continues for 10
  /// minutes is dropped, and the record says nothing of it - it never reached the task. A second hand-in of the same
  /// name with other bytes or sha256 while one is in flight is refused as HandInInProgress. A file HandInFetched is
  /// handing in never holds this call back, whatever its name.
  ///
  /// A name already in /porelo/files is replaced, and the record says so. The task must be running. Nothing comes back
  /// out of a task through this or any other method here.
  Future<HandInAnswer> handIn(HandInRequest request) =>
      _caller.once(TaskFilesContract.name, 'HandIn', request.toJson(), HandInAnswer.fromJson);

  /// Hands a file a task's porelo-mcp fetched into that task, and says from which address. Served only on a task's own
  /// socket, and only for that task, which is the socket's and never a parameter; any other socket answers
  /// MethodNotFound and its description lacks the call.
  ///
  /// The file appears, its parts are sent and resumed, and a call is refused as HandIn says. Every part repeats from
  /// too. One fetched file at a time is handed into a task: while one is unfinished, a part of another name, or of the
  /// same name with other bytes, sha256 or from, is refused as HandInInProgress, which names the unfinished one. One
  /// nobody continues for 10 minutes is dropped, as with HandIn. from is kept and shown as porelo-mcp said it, never
  /// checked against what was fetched.
  ///
  /// A fetched file replaces only a fetched one: a name that holds a person's or Porelo's file is refused as
  /// FileNameRefused, also with the last part when that file came while the parts were sent.
  Future<HandInFetchedAnswer> handInFetched(HandInFetchedRequest request) =>
      _caller.once(TaskFilesContract.name, 'HandInFetched', request.toJson(), HandInFetchedAnswer.fromJson);

  /// Every hand-in, replacement and removal under a task's name, oldest first: of every run that carried the name, told
  /// apart by 'run' - and also after the task is gone, since the record is kept in the state directory. It names the
  /// files and never holds their content. It records what these methods did; a file copied into a container by other
  /// means is not in it.
  Future<HandInsAnswer> handIns(HandInsRequest request) =>
      _caller.once(TaskFilesContract.name, 'HandIns', request.toJson(), HandInsAnswer.fromJson);

  /// Takes a handed-in file out of /porelo/files again. The task must be running.
  Future<TakeBackAnswer> takeBack(TakeBackRequest request) =>
      _caller.once(TaskFilesContract.name, 'TakeBack', request.toJson(), TakeBackAnswer.fromJson);
}

/// One line of a task's hand-in record.
final class HandIn {
  const HandIn({required this.event, required this.file});

  factory HandIn.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HandIn(event: members.required('event', Members.text), file: members.required('file', HandedFile.fromJson));
  }

  /// "given", "replaced" (a file of that name was there and is replaced) or "taken back".
  final String event;

  final HandedFile file;

  Map<String, Object?> toJson() => {'event': event, 'file': file.toJson()};

  @override
  String toString() => 'HandIn(event, file)';
}

/// The answer of HandIn.
final class HandInAnswer {
  const HandInAnswer({required this.received, this.file});

  factory HandInAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HandInAnswer(
      received: members.required('received', Members.whole),
      file: members.optional('file', HandedFile.fromJson),
    );
  }

  /// Bytes the daemon holds for this file.
  final int received;

  /// Set once the last part made it complete and it is in the task.
  final HandedFile? file;

  Map<String, Object?> toJson() => {'received': received, 'file': ?file?.toJson()};

  @override
  String toString() => 'HandInAnswer(received, file)';
}

/// The answer of HandInFetched.
final class HandInFetchedAnswer {
  const HandInFetchedAnswer({required this.received, this.file});

  factory HandInFetchedAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HandInFetchedAnswer(
      received: members.required('received', Members.whole),
      file: members.optional('file', HandedFile.fromJson),
    );
  }

  /// Bytes the daemon holds for this file.
  final int received;

  /// Set once the last part made it complete and it is in the task.
  final HandedFile? file;

  Map<String, Object?> toJson() => {'received': received, 'file': ?file?.toJson()};

  @override
  String toString() => 'HandInFetchedAnswer(received, file)';
}

/// The request of HandInFetched.
final class HandInFetchedRequest {
  const HandInFetchedRequest({
    required this.name,
    required this.bytes,
    required this.sha256,
    required this.offset,
    required this.part,
    required this.from,
  });

  factory HandInFetchedRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HandInFetchedRequest(
      name: members.required('name', Members.text),
      bytes: members.required('bytes', Members.whole),
      sha256: members.required('sha256', Members.text),
      offset: members.required('offset', Members.whole),
      part: members.required('part', Members.text),
      from: members.required('from', Members.text),
    );
  }

  /// As HandIn takes it, and without a format character or a line or paragraph separator (Unicode Cf, Zl and Zp), which
  /// are InvalidParameter naming name.
  final String name;

  /// The whole file's size.
  final int bytes;

  /// The whole file's sha256, lower-case hex.
  final String sha256;

  /// Where this part starts.
  final int offset;

  /// The part, base64.
  final String part;

  /// The address the file was fetched from: https, without a user, a query, a fragment or a control character, at most
  /// 2048 characters. Anything else, an empty one too, is InvalidParameter naming from.
  final String from;

  Map<String, Object?> toJson() => {
    'name': name,
    'bytes': bytes,
    'sha256': sha256,
    'offset': offset,
    'part': part,
    'from': from,
  };

  @override
  String toString() => 'HandInFetchedRequest(name, bytes, sha256, offset, part, from)';
}

/// The request of HandIn.
final class HandInRequest {
  const HandInRequest({
    required this.task,
    required this.name,
    required this.bytes,
    required this.sha256,
    required this.offset,
    required this.part,
  });

  factory HandInRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HandInRequest(
      task: members.required('task', Members.text),
      name: members.required('name', Members.text),
      bytes: members.required('bytes', Members.whole),
      sha256: members.required('sha256', Members.text),
      offset: members.required('offset', Members.whole),
      part: members.required('part', Members.text),
    );
  }

  final String task;

  /// A plain file name: not empty, at most 255 bytes, no '/', not starting with '.', no control characters.
  final String name;

  /// The whole file's size.
  final int bytes;

  /// The whole file's sha256, lower-case hex.
  final String sha256;

  /// Where this part starts.
  final int offset;

  /// The part, base64.
  final String part;

  Map<String, Object?> toJson() => {
    'task': task,
    'name': name,
    'bytes': bytes,
    'sha256': sha256,
    'offset': offset,
    'part': part,
  };

  @override
  String toString() => 'HandInRequest(task, name, bytes, sha256, offset, part)';
}

/// The answer of HandIns.
final class HandInsAnswer {
  const HandInsAnswer({required this.record});

  factory HandInsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HandInsAnswer(record: members.required('record', Members.listOf(HandIn.fromJson)));
  }

  final List<HandIn> record;

  Map<String, Object?> toJson() => {
    'record': [for (final e1 in record) e1.toJson()],
  };

  @override
  String toString() => 'HandInsAnswer(record)';
}

/// The request of HandIns.
final class HandInsRequest {
  const HandInsRequest({required this.task});

  factory HandInsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HandInsRequest(task: members.required('task', Members.text));
  }

  final String task;

  Map<String, Object?> toJson() => {'task': task};

  @override
  String toString() => 'HandInsRequest(task)';
}

/// The answer of TakeBack.
final class TakeBackAnswer {
  const TakeBackAnswer({required this.file});

  factory TakeBackAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TakeBackAnswer(file: members.required('file', HandedFile.fromJson));
  }

  final HandedFile file;

  Map<String, Object?> toJson() => {'file': file.toJson()};

  @override
  String toString() => 'TakeBackAnswer(file)';
}

/// The request of TakeBack.
final class TakeBackRequest {
  const TakeBackRequest({required this.task, required this.name});

  factory TakeBackRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TakeBackRequest(task: members.required('task', Members.text), name: members.required('name', Members.text));
  }

  final String task;

  final String name;

  Map<String, Object?> toJson() => {'task': task, 'name': name};

  @override
  String toString() => 'TakeBackRequest(task, name)';
}
