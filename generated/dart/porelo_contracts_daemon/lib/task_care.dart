/// The contract TaskCare 1.1.
///
/// Looking after tasks: holds, the emergency stop, captions, images and what a task still holds.
library;

import 'package:porelo_contracts_wire/wire.dart';

import 'common.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart' show CheckImpossibleReason, HostKey, PlaceUnreadableReason, RemovedSetting, StartsHold;

/// The contract's name, version, calls and errors.
abstract final class TaskCareContract {
  static const name = 'TaskCare';
  static const major = 1, minor = 1;

  static const calls = [
    ContractCall('ImageSettings', '/TaskCare/ImageSettings'),
    ContractCall('Label', '/TaskCare/Label'),
    ContractCall('LiftStartsHold', '/TaskCare/LiftStartsHold'),
    ContractCall('Panic', '/TaskCare/Panic'),
    ContractCall('Prepare', '/TaskCare/Prepare', streams: Streams.asked),
    ContractCall('RefreshTask', '/TaskCare/RefreshTask'),
    ContractCall('WorkHeld', '/TaskCare/WorkHeld'),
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
    ListedError('NotHeld', 404),
    ListedError('NotItsOwn', 403),
    ListedError('NotLiftable', 403),
    ListedError('NotTheTasksPush', 403),
    ListedError('PictureTooLarge', 422),
    ListedError('PlaceUnreadable', 503),
    ListedError('ProjectNotItsOwn', 403),
    ListedError('ProjectRequired', 422),
    ListedError('StreamRequired', 422),
    ListedError('UnknownForge', 404),
    ListedError('UnknownHostKey', 409),
    ListedError('UnknownRebuild', 422),
    ListedError('UpstreamUnreadable', 503),
    ListedError('VaultLocked', 503),
  ];
}

/// Calls TaskCare. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class TaskCareClient {
  TaskCareClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// What a task's image was built with, as the image recorded it at its build, whatever the settings say now.
  ///
  /// Answered for the image the task's container was made from, also after the project's image was built anew. A task
  /// whose image recorded nothing - built before Porelo recorded this - answers known false, with every value "" and
  /// every list empty: it does not know, and nothing is read from the project's file in its place. A label over 1 MiB
  /// answers the same. One limit stays: an image built before this, from a base image that itself carries this label,
  /// answers with the base image's claim, as nothing covered it. Empty lists with known true are an answer. A name that
  /// is no task here is NoSuchTask.
  Future<ImageSettingsAnswer> imageSettings(ImageSettingsRequest request) =>
      _caller.once(TaskCareContract.name, 'ImageSettings', request.toJson(), ImageSettingsAnswer.fromJson);

  /// Gives a task a changeable caption, or removes one.
  ///
  /// NOT a rename. A task's name is its identity in four places - the container, the gate ref it pushes to, the
  /// workspace and the log files - and moving a ref that may have unreviewed pushes behind it is a different and much
  /// larger thing. This changes what a person reads in a list and nothing else.
  Future<LabelAnswer> label(LabelRequest request) =>
      _caller.once(TaskCareContract.name, 'Label', request.toJson(), LabelAnswer.fromJson);

  /// The person's Go on: lifts the hold kind/id for this account alone; no other account on the host is released. For
  /// kind restart it keeps the host's present boot as the one the person let go on, and every unattended task of the
  /// account that the restart interrupted comes back with its own rights, certificate and session (afterRestart on its
  /// row says how it fares); listed names those tasks. A second lift of the same hold brings nothing back twice. For
  /// kind emergency it ends that hold alone and starts nothing again: listed is empty. NotHeld when kind/id no longer
  /// stands, NotLiftable when kind is none a person lifts (host), NotAllowed over a task's endpoint.
  Future<LiftStartsHoldAnswer> liftStartsHold(LiftStartsHoldRequest request) =>
      _caller.once(TaskCareContract.name, 'LiftStartsHold', request.toJson(), LiftStartsHoldAnswer.fromJson);

  /// Stops every running task and every helper any of them started, and holds the account's unattended starts until the
  /// person lifts the hold (see hold below); a stop with nothing running holds them too.
  ///
  /// No task names, on purpose: somebody reaching for this is not in a position to list what is running first, and a
  /// stop that needs an inventory is one they will get wrong.
  ///
  /// IT STOPS; IT NEVER REMOVES. Every workspace, log and unpushed commit survives, and Start brings a task back with
  /// the work it had. An interface that presented this as a cleanup would send somebody looking for work that is still
  /// exactly where it was. Discarding is a separate decision, made afterwards, by name, with Remove.
  Future<PanicAnswer> panic(PanicRequest request) =>
      _caller.once(TaskCareContract.name, 'Panic', request.toJson(), PanicAnswer.fromJson);

  /// Builds a project's task image without starting anything.
  ///
  /// The first task in a project otherwise waits minutes for something that has nothing to do with the work. Ask for a
  /// stream: a build takes minutes, and showing nothing for that long is indistinguishable from having hung.
  Future<PrepareAnswer> prepare(PrepareRequest request) =>
      _caller.once(TaskCareContract.name, 'Prepare', request.toJson(), PrepareAnswer.fromJson);

  /// As [prepare], each answer as it comes.
  Stream<PrepareAnswer> prepareStream(PrepareRequest request) =>
      _caller.stream(TaskCareContract.name, 'Prepare', request.toJson(), PrepareAnswer.fromJson);

  /// Brings a task's repository at the gate up to its source - the checkout it was started in, or its remote - and,
  /// when a branch moved, tells its agent through its mailbox, so 'git fetch porelo' in the task brings it. Starting a
  /// stopped task does the same on its own. outcome: MOVED (moved names each branch that moved and the commit it names
  /// now; told says whether the agent heard), UNCHANGED, NOT_GATED (an online task, which fetches its upstream itself),
  /// FAILED (detail says why). A name that is no task here is NoSuchTask.
  Future<RefreshTaskAnswer> refreshTask(RefreshTaskRequest request) =>
      _caller.once(TaskCareContract.name, 'RefreshTask', request.toJson(), RefreshTaskAnswer.fromJson);

  /// What a task holds that never reached the gate.
  ///
  /// Asked for ONE task, never on a listing. Every other field about a task comes from one 'ps' and the state
  /// directory; this one runs git inside the container, which on a list a client redraws would be a call per row - the
  /// cost 'since' and 'behindMeasured' both exist to avoid.
  ///
  /// 'readable' is not "holds nothing". Holding nothing is readable with two zeros. Unreadable means nobody could look:
  /// a task killed, or stopped by a Porelo that left no note. Absence rendering as nothing-to-worry-about is the
  /// failure this separation exists to prevent - the same one that put 'readable' on Credentials and Providers.
  ///
  /// 'asOf' is absent while the task runs, because the answer is current. For a stopped task it is when the answer was
  /// true: the workspace lives inside the container, so once it stops the only source is what the stop wrote down.
  Future<WorkHeldAnswer> workHeld(WorkHeldRequest request) =>
      _caller.once(TaskCareContract.name, 'WorkHeld', request.toJson(), WorkHeldAnswer.fromJson);
}

/// One thing an image was built with, and where it came from: "project.yml", "porelo" for Porelo's own settings (all of
/// the project default's that no checkout overrides, and the tools of every image), "agent package" for the agent, or
/// the file a repository's own image was read from, as a start names it. Show an unknown one as it comes.
final class ImageSetting {
  const ImageSetting({required this.value, required this.source});

  factory ImageSetting.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ImageSetting(
      value: members.required('value', Members.text),
      source: members.required('source', Members.text),
    );
  }

  final String value;

  final String source;

  Map<String, Object?> toJson() => {'value': value, 'source': source};

  @override
  String toString() => 'ImageSetting(value, source)';
}

/// The answer of ImageSettings.
final class ImageSettingsAnswer {
  const ImageSettingsAnswer({
    required this.known,
    required this.baseImage,
    required this.packages,
    required this.tools,
    required this.lines,
    required this.agent,
    required this.agentVersion,
    required this.securityClass,
    required this.recorded,
    required this.removed,
  });

  factory ImageSettingsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ImageSettingsAnswer(
      known: members.required('known', Members.flag),
      baseImage: members.required('baseImage', ImageSetting.fromJson),
      packages: members.required('packages', Members.listOf(ImageSetting.fromJson)),
      tools: members.required('tools', Members.listOf(ImageSetting.fromJson)),
      lines: members.required('lines', Members.listOf(ImageSetting.fromJson)),
      agent: members.required('agent', ImageSetting.fromJson),
      agentVersion: members.required('agentVersion', Members.text),
      securityClass: members.required('securityClass', ImageSetting.fromJson),
      recorded: members.required('recorded', Members.text),
      removed: members.required('removed', Members.listOf(RemovedSetting.fromJson)),
    );
  }

  /// Whether the image recorded its settings.
  final bool known;

  final ImageSetting baseImage;

  /// What the install commands (apt-get, apt, dnf, yum, microdnf, apk) in the build lines' RUN lines name, as written,
  /// each with its line's source. Read from those lines, never run: an installer counts as a command's own word, and a
  /// word after an option not known to stand alone is left out. What they fetch some other way is in lines and not
  /// here.
  final List<ImageSetting> packages;

  /// What Porelo asks for in every image, source "porelo". A base image may bring its own instead.
  final List<ImageSetting> tools;

  /// The project's or repository's own build lines, each with its own source: an image's lines can come from several
  /// places. As written, except that an ENV line (from image.env or a snippet) holds its names and "<withheld>" for
  /// each value, and so does a URL's user and password (https://<withheld>@host). That catches nothing else: a secret
  /// written into a snippet in any other way is shown as written. A record over 64 KiB loses lines from the end, and
  /// its last line then says, with source "porelo", that it was cut.
  final List<ImageSetting> lines;

  /// The agent whose tooling it carries. value "" for an image with none.
  final ImageSetting agent;

  /// That agent's version; "" when its definition names none, or names anything that is not a version. From the same
  /// source as agent.
  final String agentVersion;

  /// offline, guarded or online.
  final ImageSetting securityClass;

  /// When the image was built, ISO-8601. A later start that changed nothing reuses the image and keeps this.
  final String recorded;

  /// What a repository's porelo.yml or the local override took away from the project's image. Empty for an image that
  /// recorded none, and for every image built before the allowance of a repository's settings.
  final List<RemovedSetting> removed;

  Map<String, Object?> toJson() => {
    'known': known,
    'baseImage': baseImage.toJson(),
    'packages': [for (final e1 in packages) e1.toJson()],
    'tools': [for (final e1 in tools) e1.toJson()],
    'lines': [for (final e1 in lines) e1.toJson()],
    'agent': agent.toJson(),
    'agentVersion': agentVersion,
    'securityClass': securityClass.toJson(),
    'recorded': recorded,
    'removed': [for (final e1 in removed) e1.toJson()],
  };

  @override
  String toString() =>
      'ImageSettingsAnswer(known, baseImage, packages, tools, lines, agent, agentVersion, securityClass, recorded, removed)';
}

/// The request of ImageSettings.
final class ImageSettingsRequest {
  const ImageSettingsRequest({required this.task});

  factory ImageSettingsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ImageSettingsRequest(task: members.required('task', Members.text));
  }

  /// Container name.
  final String task;

  Map<String, Object?> toJson() => {'task': task};

  @override
  String toString() => 'ImageSettingsRequest(task)';
}

/// The answer of Label.
final class LabelAnswer {
  const LabelAnswer({required this.outcome, required this.label});

  factory LabelAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LabelAnswer(
      outcome: members.required('outcome', Members.text),
      label: members.required('label', Members.text),
    );
  }

  /// LABELLED the caption was written down CLEARED the caption was removed NOT_A_TASK no such task, or its state
  /// directory is gone NOT_RECORDED it exists but recorded nothing about itself - started by an older Porelo FAILED the
  /// profile could not be written
  final String outcome;

  /// What the task's caption is now. "" after CLEARED, and "" for every outcome that changed nothing.
  final String label;

  Map<String, Object?> toJson() => {'outcome': outcome, 'label': label};

  @override
  String toString() => 'LabelAnswer(outcome, label)';
}

/// The request of Label.
final class LabelRequest {
  const LabelRequest({required this.task, this.label});

  factory LabelRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LabelRequest(task: members.required('task', Members.text), label: members.optional('label', Members.text));
  }

  /// Task name, as List reports it.
  final String task;

  /// The caption. Omitted or blank removes it.
  final String? label;

  Map<String, Object?> toJson() => {'task': task, 'label': ?label};

  @override
  String toString() => 'LabelRequest(task, label)';
}

/// The answer of LiftStartsHold.
final class LiftStartsHoldAnswer {
  const LiftStartsHoldAnswer({required this.listed});

  factory LiftStartsHoldAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LiftStartsHoldAnswer(listed: members.required('listed', Members.listOf(Members.text)));
  }

  final List<String> listed;

  Map<String, Object?> toJson() => {'listed': listed};

  @override
  String toString() => 'LiftStartsHoldAnswer(listed)';
}

/// The request of LiftStartsHold.
final class LiftStartsHoldRequest {
  const LiftStartsHoldRequest({required this.kind, required this.id});

  factory LiftStartsHoldRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LiftStartsHoldRequest(
      kind: members.required('kind', Members.text),
      id: members.required('id', Members.text),
    );
  }

  final String kind;

  final String id;

  Map<String, Object?> toJson() => {'kind': kind, 'id': id};

  @override
  String toString() => 'LiftStartsHoldRequest(kind, id)';
}

/// The answer of Panic.
final class PanicAnswer {
  const PanicAnswer({
    required this.tasks,
    required this.surviving,
    required this.unrecorded,
    required this.previewed,
    required this.journalled,
    this.hold,
    this.holdFailed,
  });

  factory PanicAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PanicAnswer(
      tasks: members.required('tasks', Members.listOf(PanickedTask.fromJson)),
      surviving: members.required('surviving', Members.listOf(Members.text)),
      unrecorded: members.required('unrecorded', Members.listOf(Members.text)),
      previewed: members.required('previewed', Members.flag),
      journalled: members.required('journalled', Members.text),
      hold: members.optional('hold', StartsHold.fromJson),
      holdFailed: members.optional('holdFailed', Members.text),
    );
  }

  /// Every task that was running, in the order they were stopped. Empty means nothing was running.
  final List<PanickedTask> tasks;

  /// Every helper and container that outlived its stop, across all tasks. Non-empty means somebody has processes to
  /// stop by hand, and they are named rather than counted.
  final List<String> surviving;

  /// Every stopped task whose end could not be written into its work record, each with why. Non-empty means the stop
  /// happened and its record stays open, so the task can come back as interrupted.
  final List<String> unrecorded;

  /// Whether this only listed what would happen.
  final bool previewed;

  /// The line written to the account's stop journal, stops.log: when, who, from where, what stopped and what survived.
  /// Empty for a dry run, or when it could not be written - the stop happened all the same.
  final String journalled;

  /// The emergency hold that stands after the stop: written before the tasks are listed, or the one already standing,
  /// whose id and since a second stop keeps. It keeps back every start that runs an agent with nobody attached, whoever
  /// makes it, until the person lifts it (LiftStartsHold); an attended start goes on. On a dry run the one already
  /// standing. Absent when none stands or it could not be written.
  final StartsHold? hold;

  /// Absent when the hold was written (on a dry run: would be); otherwise why it could not be, in words. The tasks are
  /// stopped all the same.
  final String? holdFailed;

  Map<String, Object?> toJson() => {
    'tasks': [for (final e1 in tasks) e1.toJson()],
    'surviving': surviving,
    'unrecorded': unrecorded,
    'previewed': previewed,
    'journalled': journalled,
    'hold': ?hold?.toJson(),
    'holdFailed': ?holdFailed,
  };

  @override
  String toString() => 'PanicAnswer(tasks, surviving, unrecorded, previewed, journalled, hold, holdFailed)';
}

/// The request of Panic.
final class PanicRequest {
  const PanicRequest({this.dryRun});

  factory PanicRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PanicRequest(dryRun: members.optional('dryRun', Members.flag));
  }

  /// Lists what would be stopped and stops nothing.
  final bool? dryRun;

  Map<String, Object?> toJson() => {'dryRun': ?dryRun};

  @override
  String toString() => 'PanicRequest(dryRun)';
}

/// One task a panic stopped, or would have stopped.
final class PanickedTask {
  const PanickedTask({required this.name, required this.helpers, required this.surviving});

  factory PanickedTask.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PanickedTask(
      name: members.required('name', Members.text),
      helpers: members.required('helpers', Members.whole),
      surviving: members.required('surviving', Members.listOf(Members.text)),
    );
  }

  /// Container name, which is what Start takes to bring it back.
  final String name;

  /// How many helper processes it had.
  final int helpers;

  /// Helpers, and the container, that outlived the stop and have to be stopped by hand. Empty is the normal case.
  final List<String> surviving;

  Map<String, Object?> toJson() => {'name': name, 'helpers': helpers, 'surviving': surviving};

  @override
  String toString() => 'PanickedTask(name, helpers, surviving)';
}

/// The answer of Prepare. Streamed, each answer before the last holds 'line' alone; the last holds all but 'line'.
final class PrepareAnswer {
  const PrepareAnswer({this.line, this.outcome, this.image, this.rebuild, this.output, this.detail});

  factory PrepareAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PrepareAnswer(
      line: members.optional('line', Members.text),
      outcome: members.optional('outcome', Members.text),
      image: members.optional('image', Members.text),
      rebuild: members.optional('rebuild', Members.text),
      output: members.optional('output', Members.listOf(Members.text)),
      detail: members.optional('detail', Members.text),
    );
  }

  /// One line of progress, in a stream's answers before the last.
  final String? line;

  /// PREPARED, PREVIEWED, NO_SUCH_PROJECT or FAILED.
  final String? outcome;

  /// The image name, or "" when nothing was built.
  final String? image;

  /// The depth actually used, so an unrecognised one is visible rather than silently defaulted.
  final String? rebuild;

  /// Progress, when no stream was asked for. Empty when it was streamed.
  final List<String>? output;

  /// Why it failed, naming the step. "" otherwise.
  final String? detail;

  Map<String, Object?> toJson() => {
    'line': ?line,
    'outcome': ?outcome,
    'image': ?image,
    'rebuild': ?rebuild,
    'output': ?output,
    'detail': ?detail,
  };

  @override
  String toString() => 'PrepareAnswer(line, outcome, image, rebuild, output, detail)';
}

/// The request of Prepare.
final class PrepareRequest {
  const PrepareRequest({required this.project, this.agent, this.rebuild, this.dryRun});

  factory PrepareRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PrepareRequest(
      project: members.required('project', Members.text),
      agent: members.optional('agent', Members.text),
      rebuild: members.optional('rebuild', Members.text),
      dryRun: members.optional('dryRun', Members.flag),
    );
  }

  /// The name of a project, or the absolute path of its file as Projects reports it, which answers for that name. An
  /// organization's project is read anew as a start reads it, with a start's refusals in detail under FAILED. A path
  /// this machine does not report is NO_SUCH_PROJECT.
  final String project;

  /// Whose tooling to install. Omit when only one agent is installed. An image with no agent is a real thing to want -
  /// it is what somebody working in the container by hand needs - so this is not refused when no agent is found.
  final String? agent;

  /// CACHED, AGENT or EVERYTHING. Default CACHED.
  ///
  /// CACHED is not "skip the build": the build runs and podman's cache decides layer by layer, so an edited project
  /// file rebuilds what it changed and nothing else. It is what every task start already does.
  ///
  /// AGENT replaces the agent's tooling and keeps the base image and its packages. There is no podman flag for "rebuild
  /// from here" - it works by changing a build argument placed where the agent's layers begin, which invalidates the
  /// cache from that line down. So it is real, and it is a mechanism rather than a switch.
  ///
  /// EVERYTHING discards the base image's packages too, which means downloading them again.
  final String? rebuild;

  /// Says what it would do and does nothing.
  final bool? dryRun;

  Map<String, Object?> toJson() => {'project': project, 'agent': ?agent, 'rebuild': ?rebuild, 'dryRun': ?dryRun};

  @override
  String toString() => 'PrepareRequest(project, agent, rebuild, dryRun)';
}

/// The answer of RefreshTask.
final class RefreshTaskAnswer {
  const RefreshTaskAnswer({required this.outcome, required this.moved, required this.detail, required this.told});

  factory RefreshTaskAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RefreshTaskAnswer(
      outcome: members.required('outcome', Members.text),
      moved: members.required('moved', Members.mapOf(Members.text)),
      detail: members.required('detail', Members.text),
      told: members.required('told', Members.flag),
    );
  }

  final String outcome;

  final Map<String, String> moved;

  final String detail;

  final bool told;

  Map<String, Object?> toJson() => {'outcome': outcome, 'moved': moved, 'detail': detail, 'told': told};

  @override
  String toString() => 'RefreshTaskAnswer(outcome, moved, detail, told)';
}

/// The request of RefreshTask.
final class RefreshTaskRequest {
  const RefreshTaskRequest({required this.task});

  factory RefreshTaskRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RefreshTaskRequest(task: members.required('task', Members.text));
  }

  final String task;

  Map<String, Object?> toJson() => {'task': task};

  @override
  String toString() => 'RefreshTaskRequest(task)';
}

/// The answer of WorkHeld.
final class WorkHeldAnswer {
  const WorkHeldAnswer({required this.readable, required this.changedFiles, required this.unpushedCommits, this.asOf});

  factory WorkHeldAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WorkHeldAnswer(
      readable: members.required('readable', Members.flag),
      changedFiles: members.required('changedFiles', Members.whole),
      unpushedCommits: members.required('unpushedCommits', Members.whole),
      asOf: members.optional('asOf', Members.text),
    );
  }

  /// Whether what it holds could be established at all.
  final bool readable;

  /// Files changed and not committed.
  final int changedFiles;

  /// Commits on no remote.
  final int unpushedCommits;

  /// When this was true, ISO-8601. Absent while the task runs.
  final String? asOf;

  Map<String, Object?> toJson() => {
    'readable': readable,
    'changedFiles': changedFiles,
    'unpushedCommits': unpushedCommits,
    'asOf': ?asOf,
  };

  @override
  String toString() => 'WorkHeldAnswer(readable, changedFiles, unpushedCommits, asOf)';
}

/// The request of WorkHeld.
final class WorkHeldRequest {
  const WorkHeldRequest({required this.task});

  factory WorkHeldRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WorkHeldRequest(task: members.required('task', Members.text));
  }

  /// Container name.
  final String task;

  Map<String, Object?> toJson() => {'task': task};

  @override
  String toString() => 'WorkHeldRequest(task)';
}
