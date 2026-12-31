/// The contract TaskFiles 1.3.
///
/// Files handed to a running task, and files a person takes out of a task.
library;

import 'package:porelo_contracts_wire/wire.dart';

import 'common.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart' show CheckImpossibleReason, HandedFile, HostKey, PlaceUnreadableReason;

/// The contract's name, version, calls and errors.
abstract final class TaskFilesContract {
  static const name = 'TaskFiles';
  static const major = 1, minor = 3;

  static const calls = [
    ContractCall('FilesOf', '/TaskFiles/FilesOf'),
    ContractCall('HandIn', '/TaskFiles/HandIn'),
    ContractCall('HandInFetched', '/TaskFiles/HandInFetched'),
    ContractCall('HandIns', '/TaskFiles/HandIns'),
    ContractCall('TakeBack', '/TaskFiles/TakeBack'),
    ContractCall('TakeOut', '/TaskFiles/TakeOut'),
  ];

  static const errors = [
    ListedError('CheckImpossible', 503),
    ListedError('CopyGone', 409),
    ListedError('EcosystemsNotListed', 500),
    ListedError('Failed', 500),
    ListedError('FileDiffers', 422),
    ListedError('FileNameRefused', 422),
    ListedError('FileTooLarge', 422),
    ListedError('FirstStartRefused', 403),
    ListedError('FolderRefused', 403),
    ListedError('HandInInProgress', 409),
    ListedError('InvalidParameter', 422),
    ListedError('MethodNotFound', 404),
    ListedError('NoConversation', 404),
    ListedError('NoPullRequest', 404),
    ListedError('NoSuchDestination', 404),
    ListedError('NoSuchFile', 404),
    ListedError('NoSuchLog', 404),
    ListedError('NoSuchPath', 404),
    ListedError('NoSuchProject', 404),
    ListedError('NoSuchPullRequest', 404),
    ListedError('NoSuchTask', 404),
    ListedError('NotAPicture', 422),
    ListedError('NotAPlainFile', 422),
    ListedError('NotAllowed', 403),
    ListedError('NotItsOwn', 403),
    ListedError('NotRunning', 409),
    ListedError('NotTheTasksPush', 403),
    ListedError('PartOutOfOrder', 409),
    ListedError('PictureTooLarge', 422),
    ListedError('PlaceUnreadable', 503),
    ListedError('ProjectNotItsOwn', 403),
    ListedError('ProjectRequired', 422),
    ListedError('ReminderNotAccepted', 403),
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

  /// The files and folders in one folder of a task, one level, for the person alone. Served on the person's own socket
  /// only: a task's own socket answers MethodNotFound and its description lacks the call.
  ///
  /// It needs no accepted reminder, since only names and sizes leave the task, never what a file holds. Sorted by name,
  /// case ignored, at most 1000 entries in one answer. Each call reads the folder anew, so a page may miss or repeat an
  /// entry the agent made or removed meanwhile. The folder asked for, every link in its path and every link in it lead
  /// where they lead inside what the task itself sees, a directory a person mounted into it included, and never out of
  /// that to the host. The task may be running or stopped, and a stopped one stays stopped. A folder that cannot be
  /// read is FolderRefused, as Machine's Folder answers it, never with NO_CHECKOUT.
  Future<FilesOfAnswer> filesOf(FilesOfRequest request) =>
      _caller.once(TaskFilesContract.name, 'FilesOf', request.toJson(), FilesOfAnswer.fromJson);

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
  /// A name already in /porelo/files is replaced, and the record says so. The task must be running. This call brings
  /// nothing back: TakeOut takes a file out of a task, for the person alone and after the reminder.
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
  /// files and never holds their content. It records what HandIn, HandInFetched and TakeBack did; a file copied into a
  /// container by other means is not in it, nor is one TakeOut took out.
  Future<HandInsAnswer> handIns(HandInsRequest request) =>
      _caller.once(TaskFilesContract.name, 'HandIns', request.toJson(), HandInsAnswer.fromJson);

  /// Takes a handed-in file out of /porelo/files again. The task must be running.
  Future<TakeBackAnswer> takeBack(TakeBackRequest request) =>
      _caller.once(TaskFilesContract.name, 'TakeBack', request.toJson(), TakeBackAnswer.fromJson);

  /// Takes one file out of a task, in parts, for the person alone. Served on the person's own socket only: a task's own
  /// socket answers MethodNotFound and its description lacks the call.
  ///
  /// The first call copies the whole file, answers nothing before the copy is complete, and every part is read from
  /// that copy and never from the task again, so the parts fit together though the agent changes the file meanwhile.
  /// The limit holds for the bytes read, whatever size the file says it has. The first answer names the copy, the whole
  /// file's bytes and its sha256; the caller goes on at offset plus the part's length until it holds bytes, and
  /// believes the file only when the sha256 is right. After a lost connection it goes on where it stopped, with the
  /// same copy. An empty file is a success with an empty part, and so is an offset equal to bytes. A copy belongs to
  /// its task, to that run of it (Task.run) and to its path: with another one it is CopyGone. It stays after the last
  /// part, so an answer that was lost can be asked for again, and goes once an offset equal to bytes was answered, when
  /// nobody asked for a part for 10 minutes, and when the daemon starts again; CopyGone then says to begin anew, and a
  /// new copy may hold other bytes.
  ///
  /// Every part of the path, links in it too, is followed inside what the task itself sees, a directory a person
  /// mounted into it included, and never leads out of that to the host. Only a plain file comes out. The task may be
  /// running or stopped, and a stopped one stays stopped. Porelo writes down who took which file out, with its path,
  /// bytes and sha256, in a record of its own that HandIns does not list.
  Future<TakeOutAnswer> takeOut(TakeOutRequest request) =>
      _caller.once(TaskFilesContract.name, 'TakeOut', request.toJson(), TakeOutAnswer.fromJson);
}

/// The known words; a later version may add one.
abstract final class FileKind {
  static const folder = 'FOLDER';
  static const pipe = 'PIPE';
  static const socket = 'SOCKET';
  static const device = 'DEVICE';
  static const other = 'OTHER';

  static const values = [folder, pipe, socket, device, other];
}

/// The answer of FilesOf.
final class FilesOfAnswer {
  const FilesOfAnswer({required this.path, this.parent, required this.home, required this.entries, this.next});

  factory FilesOfAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return FilesOfAnswer(
      path: members.required('path', Members.text),
      parent: members.optional('parent', Members.text),
      home: members.required('home', Members.text),
      entries: members.required('entries', Members.listOf(TaskFileEntry.fromJson)),
      next: members.optional('next', Members.whole),
    );
  }

  /// The folder as it was named, without . and .. in it; a link in it stays.
  final String path;

  /// The folder above it, absent for the root.
  final String? parent;

  /// Always /workspace, where the task's work is.
  final String home;

  final List<TaskFileEntry> entries;

  /// The from of the entries after these, absent when there are none.
  final int? next;

  Map<String, Object?> toJson() => {
    'path': path,
    'parent': ?parent,
    'home': home,
    'entries': [for (final e1 in entries) e1.toJson()],
    'next': ?next,
  };

  @override
  String toString() => 'FilesOfAnswer(path, parent, home, entries, next)';
}

/// The request of FilesOf.
final class FilesOfRequest {
  const FilesOfRequest({required this.task, this.path, this.hidden, this.from});

  factory FilesOfRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return FilesOfRequest(
      task: members.required('task', Members.text),
      path: members.optional('path', Members.text),
      hidden: members.optional('hidden', Members.flag),
      from: members.optional('from', Members.whole),
    );
  }

  final String task;

  /// The folder's absolute path in the task's container. Absent: /workspace. One that is not absolute is
  /// InvalidParameter.
  final String? path;

  /// Whether files and folders whose name begins with a dot are listed too. Absent: they are not.
  final bool? hidden;

  /// The next of the page before. Absent: the first page.
  final int? from;

  Map<String, Object?> toJson() => {'task': task, 'path': ?path, 'hidden': ?hidden, 'from': ?from};

  @override
  String toString() => 'FilesOfRequest(task, path, hidden, from)';
}

/// The known words; a later version may add one.
abstract final class FolderReason {
  static const notThere = 'NOT_THERE';
  static const noFolder = 'NO_FOLDER';
  static const noAccess = 'NO_ACCESS';
  static const noCheckout = 'NO_CHECKOUT';

  static const values = [notThere, noFolder, noAccess, noCheckout];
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

/// The answer of TakeOut: one part, and what the whole file is.
final class TakeOutAnswer {
  const TakeOutAnswer({
    required this.copy,
    required this.name,
    required this.bytes,
    required this.sha256,
    required this.offset,
    required this.part,
  });

  factory TakeOutAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TakeOutAnswer(
      copy: members.required('copy', Members.text),
      name: members.required('name', Members.text),
      bytes: members.required('bytes', Members.whole),
      sha256: members.required('sha256', Members.text),
      offset: members.required('offset', Members.whole),
      part: members.required('part', Members.text),
    );
  }

  /// The copy every further part is read from, a name the daemon drew.
  final String copy;

  /// The last segment of the path asked for. The agent chose it: it is a proposal to show as text, never a path to
  /// write to. The person chooses where the file goes; a client takes over no right to run it and never opens it by
  /// itself.
  final String name;

  /// The whole file's size.
  final int bytes;

  /// The whole file's sha256, lower-case hex.
  final String sha256;

  /// Where this part starts, as asked.
  final int offset;

  /// The part, base64, at most 2 MiB (2 097 152 bytes) decoded; empty only where offset equals bytes.
  final String part;

  Map<String, Object?> toJson() => {
    'copy': copy,
    'name': name,
    'bytes': bytes,
    'sha256': sha256,
    'offset': offset,
    'part': part,
  };

  @override
  String toString() => 'TakeOutAnswer(copy, name, bytes, sha256, offset, part)';
}

/// The request of TakeOut.
final class TakeOutRequest {
  const TakeOutRequest({
    required this.task,
    required this.path,
    required this.accepted,
    required this.offset,
    this.copy,
  });

  factory TakeOutRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TakeOutRequest(
      task: members.required('task', Members.text),
      path: members.required('path', Members.text),
      accepted: members.required('accepted', Members.flag),
      offset: members.required('offset', Members.whole),
      copy: members.optional('copy', Members.text),
    );
  }

  final String task;

  /// The file's absolute path in the task's container, such as /workspace/shop/report.pdf. One that is not absolute is
  /// InvalidParameter naming path. Every part repeats it.
  final String path;

  /// True says that the person was reminded, for this one file, that it comes from an agent and may do harm when it is
  /// opened or run, and goes on; a yes to one file is none to another. False is ReminderNotAccepted, before anything is
  /// read; left out, null or no truth value it is InvalidParameter naming accepted. Every part repeats it.
  final bool accepted;

  /// Where the part starts, 0 for the first; below 0 or above the file's bytes is InvalidParameter naming offset.
  final int offset;

  /// The copy the first answer named; every later part names it. Absent, a new copy is made, and offset is then 0, or
  /// InvalidParameter naming offset.
  final String? copy;

  Map<String, Object?> toJson() => {'task': task, 'path': path, 'accepted': accepted, 'offset': offset, 'copy': ?copy};

  @override
  String toString() => 'TakeOutRequest(task, path, accepted, offset, copy)';
}

/// One file or folder in a folder of a task. Its name is the agent's: show it as text, never as markup, a command or a
/// path of the person's machine, and make characters nobody sees visible, such as those that turn the direction of
/// writing.
final class TaskFileEntry {
  const TaskFileEntry({
    required this.name,
    this.path,
    required this.folder,
    required this.link,
    required this.readable,
    this.bytes,
  });

  factory TaskFileEntry.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskFileEntry(
      name: members.required('name', Members.text),
      path: members.optional('path', Members.text),
      folder: members.required('folder', Members.flag),
      link: members.required('link', Members.flag),
      readable: members.required('readable', Members.flag),
      bytes: members.optional('bytes', Members.whole),
    );
  }

  /// Its name; what is no valid text and each control character in it is replaced by U+FFFD.
  final String name;

  /// Its absolute path in the container, to ask with. Absent where a character of the name was replaced: shown, not to
  /// be chosen.
  final String? path;

  /// Whether it opens as a folder; true for a link that leads to one.
  final bool folder;

  /// Whether it is a link.
  final bool link;

  /// Whether it can be opened, as a folder, or taken out, as a file. False for a link that leads nowhere, for a pipe, a
  /// socket or a device, and for what the daemon cannot read.
  final bool readable;

  /// A plain file's size, through a link the size of the file it leads to. Absent for everything else.
  final int? bytes;

  Map<String, Object?> toJson() => {
    'name': name,
    'path': ?path,
    'folder': folder,
    'link': link,
    'readable': readable,
    'bytes': ?bytes,
  };

  @override
  String toString() => 'TaskFileEntry(name, path, folder, link, readable, bytes)';
}
