/// The models several contracts share.
library;

import 'package:porelo_contracts_wire/wire.dart';

/// One service of an installed program, as its describe names it.
final class AdapterServiceDescribed {
  const AdapterServiceDescribed({
    required this.name,
    required this.contract,
    required this.version,
    this.minor,
    required this.functions,
    required this.credentialKinds,
  });

  factory AdapterServiceDescribed.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AdapterServiceDescribed(
      name: members.required('name', Members.text),
      contract: members.required('contract', Members.text),
      version: members.required('version', Members.whole),
      minor: members.optional('minor', Members.whole),
      functions: members.required('functions', Members.listOf(Members.text)),
      credentialKinds: members.required('credentialKinds', Members.listOf(Members.text)),
    );
  }

  /// The service's name: agent, build-tool or transport.
  final String name;

  /// The contract it follows.
  final String contract;

  /// The contract's major.
  final int version;

  /// The contract's minor the program describes; absent for 0 and from a daemon before this field.
  final int? minor;

  /// The functions it serves, in the contract's spelling.
  final List<String> functions;

  /// The kinds of credential it takes.
  final List<String> credentialKinds;

  Map<String, Object?> toJson() => {
    'name': name,
    'contract': contract,
    'version': version,
    'minor': ?minor,
    'functions': functions,
    'credentialKinds': credentialKinds,
  };

  @override
  String toString() => 'AdapterServiceDescribed(name, contract, version, minor, functions, credentialKinds)';
}

/// How a task's agent ended its run, as the agent read its own last event.
final class AgentEnded {
  const AgentEnded({
    required this.at,
    required this.finished,
    required this.error,
    required this.source,
    this.status,
    required this.unpushed,
    required this.answer,
    required this.answerCut,
    required this.limit,
    this.result,
  });

  factory AgentEnded.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AgentEnded(
      at: members.required('at', Members.text),
      finished: members.required('finished', Members.flag),
      error: members.required('error', Members.text),
      source: members.required('source', Members.text),
      status: members.optional('status', Members.whole),
      unpushed: members.required('unpushed', Members.whole),
      answer: members.required('answer', Members.text),
      answerCut: members.required('answerCut', Members.flag),
      limit: members.required('limit', Members.flag),
      result: members.optional('result', TaskResult.fromJson),
    );
  }

  /// When the task's log was last written, ISO-8601.
  final String at;

  /// Whether the prompt was answered to its end.
  final bool finished;

  /// "" when finished; else the text as the agent or its provider gave it.
  final String error;

  /// Whose the error is: "provider" or "agent". A provider's is named as the provider's, so a person looks there -
  /// credits, key, limits - and not at Porelo. "porelo" when Porelo ended the run at its time limit, or when a memory
  /// bound ended it.
  final String source;

  /// The provider's HTTP status, when the provider refused: 402, 401, 429, 403.
  final int? status;

  /// Changed files and commits in the workspace that never reached the gate: work an agent wrote before it ended and
  /// did not push.
  final int unpushed;

  /// What the agent answered: its last message, as the record its definition declares as the last message gives it, ""
  /// when it declares none or wrote none. A long answer keeps its end, at most 16 KiB of its UTF-8 and starting at a
  /// whole character, since a work order asks for its last line.
  final String answer;

  /// Whether the answer was longer and only its end is kept.
  final bool answerCut;

  /// Whether Porelo ended the run because its time limit passed (Start's minutes): its container was stopped as a stop
  /// does, its log, workspace and result kept. finished is false and error names the minutes.
  final bool limit;

  /// What was taken of the file the task hands back, once its end took it. Absent for a task started without Start's
  /// result, and while nothing was taken.
  final TaskResult? result;

  Map<String, Object?> toJson() => {
    'at': at,
    'finished': finished,
    'error': error,
    'source': source,
    'status': ?status,
    'unpushed': unpushed,
    'answer': answer,
    'answerCut': answerCut,
    'limit': limit,
    'result': ?result?.toJson(),
  };

  @override
  String toString() => 'AgentEnded(at, finished, error, source, status, unpushed, answer, answerCut, limit, result)';
}

/// The known words; a later version may add one.
abstract final class Asked {
  static const asked = 'ASKED';
  static const didNotAsk = 'DID_NOT_ASK';
  static const cannotSay = 'CANNOT_SAY';

  static const values = [asked, didNotAsk, cannotSay];
}

/// Who granted an authorization, and when. Not a secret: the audit fact that a task acts as this person.
final class Authorization {
  const Authorization({required this.grantedBy, required this.grantedAt});

  factory Authorization.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Authorization(
      grantedBy: members.required('grantedBy', Members.text),
      grantedAt: members.required('grantedAt', Members.text),
    );
  }

  /// The account that ran the grant.
  final String grantedBy;

  /// When, ISO 8601.
  final String grantedAt;

  Map<String, Object?> toJson() => {'grantedBy': grantedBy, 'grantedAt': grantedAt};

  @override
  String toString() => 'Authorization(grantedBy, grantedAt)';
}

/// The build of one commit the task pushed, as Porelo handed it into the task: build-<first 12 of commit>.txt in
/// /porelo/files, and each delivered log beside it. A log's text is in the task only.
final class Build {
  const Build({
    required this.commit,
    required this.verdict,
    required this.jobs,
    required this.since,
    required this.detail,
    required this.runs,
  });

  factory Build.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Build(
      commit: members.required('commit', Members.text),
      verdict: members.required('verdict', Members.text),
      jobs: members.required('jobs', Members.listOf(BuildJob.fromJson)),
      since: members.required('since', Members.text),
      detail: members.required('detail', Members.text),
      runs: members.required('runs', Members.listOf(BuildRun.fromJson)),
    );
  }

  final String commit;

  /// "queued" | "running" | "success" | "failure" | "cancelled" | "unknown"
  final String verdict;

  /// Every job the forge reports for the commit, in its order, once the verdict is "failure" or final: with the
  /// project's builds.logs "failure" (the default) a log for each failed job, with "all" a log for every job once the
  /// verdict is final. Empty while queued or running, and for "unknown". At most 50.
  final List<BuildJob> jobs;

  /// UTC, when the verdict last changed.
  final String since;

  /// Why "unknown" - a rate limit, a credential the forge refused, the vault shut, no build for that commit, no verdict
  /// within the deadline - or what more the forge said; empty otherwise.
  final String detail;

  /// Each run of a workflow for the commit, with its own state, at every answer of the reader - also while queued or
  /// running, one line each on a tile. Empty when the reader names none. At most 50.
  final List<BuildRun> runs;

  Map<String, Object?> toJson() => {
    'commit': commit,
    'verdict': verdict,
    'jobs': [for (final e1 in jobs) e1.toJson()],
    'since': since,
    'detail': detail,
    'runs': [for (final e1 in runs) e1.toJson()],
  };

  @override
  String toString() => 'Build(commit, verdict, jobs, since, detail, runs)';
}

/// One job of a build.
final class BuildJob {
  const BuildJob({required this.name, required this.result, required this.log, this.run, this.failedTests, this.url});

  factory BuildJob.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return BuildJob(
      name: members.required('name', Members.text),
      result: members.required('result', Members.text),
      log: members.required('log', Members.text),
      run: members.optional('run', Members.text),
      failedTests: members.optional('failedTests', Members.listOf(Members.text)),
      url: members.optional('url', Members.text),
    );
  }

  /// As the forge spells it, workflow and job: "Build / unit tests".
  final String name;

  /// What became of it, as the forge says it, lower case: "success" | "failure" | "cancelled" | "skipped" | ...; while
  /// it is not finished, its state: "queued" | "in_progress" | ... A client shows one it does not know as it comes.
  final String result;

  /// Its log's name in /porelo/files, the log's last 64 KiB: build-<first 12 of commit>-<n>.log, n counting from 1 in
  /// this list; empty when no log of it was delivered.
  final String log;

  /// The id of one of this build's runs; absent when the reader names none or an unknown run.
  final String? run;

  /// For a failed job, at most 50 failed tests as the runner names them, each one printable line of at most 200 code
  /// points. Absent when the reader names none.
  final List<String>? failedTests;

  /// The forge's HTTPS job page, at most 2048 ASCII characters without spaces or user information; absent when the
  /// reader gives none of that form. Build status prints a page only on the repository upstream's host; it groups jobs
  /// under their run's trigger and id, lists unassigned jobs apart, and prints a failed job's tests instead of its log
  /// when tests are named.
  final String? url;

  Map<String, Object?> toJson() => {
    'name': name,
    'result': result,
    'log': log,
    'run': ?run,
    'failedTests': ?failedTests,
    'url': ?url,
  };

  @override
  String toString() => 'BuildJob(name, result, log, run, failedTests, url)';
}

/// One run of a workflow for a commit.
final class BuildRun {
  const BuildRun({required this.name, required this.result, this.event, this.id});

  factory BuildRun.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return BuildRun(
      name: members.required('name', Members.text),
      result: members.required('result', Members.text),
      event: members.optional('event', Members.text),
      id: members.optional('id', Members.text),
    );
  }

  /// As the forge spells it, one line of printable text.
  final String name;

  /// What became of it, lower case, or its state while it is not finished: "queued" | "in_progress" | ...
  final String result;

  /// What started it, lower case as the forge spells it: "push", "pull_request", ...; at most 64 code points.
  final String? event;

  /// The forge's run id, one printable line of at most 64 code points; absent when the reader names none.
  final String? id;

  Map<String, Object?> toJson() => {'name': name, 'result': result, 'event': ?event, 'id': ?id};

  @override
  String toString() => 'BuildRun(name, result, event, id)';
}

/// The known words; a later version may add one.
abstract final class CheckImpossibleReason {
  static const listingUnreadable = 'listingUnreadable';
  static const verifierFailed = 'verifierFailed';

  static const values = [listingUnreadable, verifierFailed];
}

/// One thing a clearing handled: of a project, the account or the vault.
final class ClearedItem {
  const ClearedItem({
    required this.kind,
    required this.what,
    required this.status,
    required this.why,
    required this.transport,
    required this.project,
  });

  factory ClearedItem.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ClearedItem(
      kind: members.required('kind', Members.text),
      what: members.required('what', Members.text),
      status: members.required('status', Members.text),
      why: members.required('why', Members.text),
      transport: members.required('transport', Members.text),
      project: members.required('project', Members.text),
    );
  }

  /// task, mirror, image, conversation, transport, deploy key, signer, vault, keyring, grant and the like.
  final String kind;

  /// Which one, for a person.
  final String what;

  /// REMOVED, WOULD_REMOVE, NOT_REMOVED, or FOR_A_PERSON: only a person's credentials can remove it.
  final String status;

  /// Why, where it was not removed or is left for a person; "" otherwise.
  final String why;

  /// The transport whose account of a project it is, for a reader that acts on it; "" for anything else.
  final String transport;

  /// The project whose account it is; "" for anything not a project's account.
  final String project;

  Map<String, Object?> toJson() => {
    'kind': kind,
    'what': what,
    'status': status,
    'why': why,
    'transport': transport,
    'project': project,
  };

  @override
  String toString() => 'ClearedItem(kind, what, status, why, transport, project)';
}

/// Whose credential it is. A task's credential is never another task's, a project's never a person's.
final class CredentialHolder {
  const CredentialHolder({required this.kind, this.identity});

  factory CredentialHolder.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialHolder(
      kind: members.required('kind', Members.text),
      identity: members.optional('identity', Members.text),
    );
  }

  /// PERSON, TASK, PROJECT, HOST or ORGANIZATION. Read as a string; a new one is never an error.
  final String kind;

  /// A task's id or a project's name; absent for PERSON, HOST and ORGANIZATION.
  final String? identity;

  Map<String, Object?> toJson() => {'kind': kind, 'identity': ?identity};

  @override
  String toString() => 'CredentialHolder(kind, identity)';
}

/// Where a credential is used: one instance of an adapter, and optionally a part of it.
final class CredentialInstance {
  const CredentialInstance({required this.adapter, required this.address, this.path});

  factory CredentialInstance.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialInstance(
      adapter: members.required('adapter', Members.text),
      address: members.required('address', Members.text),
      path: members.optional('path', Members.text),
    );
  }

  /// The adapter serving the instance, as Adapters names it: "forge-a", "git" for Porelo's own.
  final String adapter;

  /// Scheme, host and port, ending in "/": "https://forge.example/".
  final String address;

  /// A part below the address, without a leading "/": "acme/" for one organization. Absent for the whole instance. A
  /// record for a part is chosen over one for the whole.
  final String? path;

  Map<String, Object?> toJson() => {'adapter': adapter, 'address': address, 'path': ?path};

  @override
  String toString() => 'CredentialInstance(adapter, address, path)';
}

/// The known words; a later version may add one.
abstract final class EndOutcome {
  static const done = 'DONE';
  static const blocked = 'BLOCKED';
  static const failed = 'FAILED';

  static const values = [done, blocked, failed];
}

/// A push at the gate. Its threads follow the task's container and the push's name, whatever its head.
final class GatePush {
  const GatePush({this.repository, required this.name, this.commit});

  factory GatePush.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return GatePush(
      repository: members.optional('repository', Members.text),
      name: members.required('name', Members.text),
      commit: members.optional('commit', Members.text),
    );
  }

  /// The project's repository; absent for the task's own.
  final String? repository;

  /// The push's name, which is its task's name (PendingPush.name).
  final String name;

  /// The full commit (40 or 64 lower-case hex digits) the push's head must still be, for another task's waiting push
  /// only: a start that tries reviewed work names the commit reviewed, and is refused as PlaceUnreadable
  /// MovedSinceReview when the head has moved since. Absent: whatever its head is.
  final String? commit;

  Map<String, Object?> toJson() => {'repository': ?repository, 'name': name, 'commit': ?commit};

  @override
  String toString() => 'GatePush(repository, name, commit)';
}

/// The address forms under which the adapter's instances host git, each with scheme, host and port and ending in "/",
/// as "https://forge.example/" and "ssh://git@forge.example/"; "<host>" stands for any instance's host.
final class Git {
  const Git({required this.addresses});

  factory Git.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Git(addresses: members.required('addresses', Members.listOf(Members.text)));
  }

  final List<String> addresses;

  Map<String, Object?> toJson() => {'addresses': addresses};

  @override
  String toString() => 'Git(addresses)';
}

/// One thing a repository may reach.
final class Grant {
  const Grant({required this.value, required this.kind, required this.from});

  factory Grant.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Grant(
      value: members.required('value', Members.text),
      kind: members.required('kind', Members.text),
      from: members.required('from', Members.text),
    );
  }

  /// The set name or the host.
  final String value;

  /// "set" or "domain".
  final String kind;

  /// Which block declared it: "project", since what a task may reach is the project's alone.
  final String from;

  Map<String, Object?> toJson() => {'value': value, 'kind': kind, 'from': from};

  @override
  String toString() => 'Grant(value, kind, from)';
}

/// Resources or prompts a task may use, by name, by pattern or both; without either it is none. A pattern is a regular
/// expression that has to match the whole name.
final class GrantedNames {
  const GrantedNames({this.names, this.patterns});

  factory GrantedNames.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return GrantedNames(
      names: members.optional('names', Members.listOf(Members.text)),
      patterns: members.optional('patterns', Members.listOf(Members.text)),
    );
  }

  final List<String>? names;

  final List<String>? patterns;

  Map<String, Object?> toJson() => {'names': ?names, 'patterns': ?patterns};

  @override
  String toString() => 'GrantedNames(names, patterns)';
}

/// One file handed to a running task, as the record holds it.
final class HandedFile {
  const HandedFile({
    required this.name,
    required this.bytes,
    required this.sha256,
    required this.at,
    required this.by,
    required this.run,
    this.from,
  });

  factory HandedFile.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HandedFile(
      name: members.required('name', Members.text),
      bytes: members.required('bytes', Members.whole),
      sha256: members.required('sha256', Members.text),
      at: members.required('at', Members.text),
      by: members.required('by', Members.text),
      run: members.required('run', Members.text),
      from: members.optional('from', Members.text),
    );
  }

  /// As it appears in /porelo/files.
  final String name;

  final int bytes;

  /// Of the content, lower-case hex.
  final String sha256;

  /// UTC, when it was complete in the task.
  final String at;

  /// Who handed it in: the account the call came from, or "porelo" for what Porelo hands in itself (a build's verdict
  /// and log). A client compares against "porelo", never guesses from the file's name.
  final String by;

  /// The task's run it went to: Task.run then.
  final String run;

  /// The https address a fetched file came from, as the task's porelo-mcp said it, never checked. Absent for a file a
  /// person or Porelo handed in, never empty.
  final String? from;

  Map<String, Object?> toJson() => {
    'name': name,
    'bytes': bytes,
    'sha256': sha256,
    'at': at,
    'by': by,
    'run': run,
    'from': ?from,
  };

  @override
  String toString() => 'HandedFile(name, bytes, sha256, at, by, run, from)';
}

/// The known words; a later version may add one.
abstract final class HeldRight {
  static const push = 'push';
  static const reply = 'reply';
  static const openThreads = 'openThreads';
  static const resolveThreads = 'resolveThreads';
  static const start = 'start';
  static const stop = 'stop';
  static const done = 'done';
  static const report = 'report';
  static const reject = 'reject';

  static const values = [push, reply, openThreads, resolveThreads, start, stop, done, report, reject];
}

/// One key a host offers, as this machine saw it.
final class HostKey {
  const HostKey({required this.type, required this.fingerprint, this.published});

  factory HostKey.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostKey(
      type: members.required('type', Members.text),
      fingerprint: members.required('fingerprint', Members.text),
      published: members.optional('published', Members.flag),
    );
  }

  /// The algorithm, as ssh names it.
  final String type;

  /// SHA256:... - the form ssh itself prints, and the form a person is told out of band.
  final String fingerprint;

  /// Whether the forge at this very host publishes this key, asked over checked https through its adapter: true where
  /// it is among the keys the forge publishes, false where the forge publishes others, which may be another machine
  /// answering in its place. Absent where the adapter was not or could not be asked over https, the forge publishes
  /// none, or what it publishes is not for this port: nothing is known, and it is never read as true. True says that
  /// host and key belong together, never that the host is the one the person means. It trusts nothing by itself:
  /// trusting the key stays the person's act.
  final bool? published;

  Map<String, Object?> toJson() => {'type': type, 'fingerprint': fingerprint, 'published': ?published};

  @override
  String toString() => 'HostKey(type, fingerprint, published)';
}

/// Where a task's reviewed work landed.
final class Landed {
  const Landed({required this.branch, required this.ref, required this.remote, required this.commit});

  factory Landed.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Landed(
      branch: members.required('branch', Members.text),
      ref: members.required('ref', Members.text),
      remote: members.required('remote', Members.text),
      commit: members.required('commit', Members.text),
    );
  }

  /// The branch it was forwarded to, such as porelo/shell.
  final String branch;

  /// The ref a reading task fetches it by, refs/porelo/landed/<task>/<branch>.
  final String ref;

  /// What a reading task's clone holds it as after git fetch, origin/landed/<task>/<branch>: the name its order gives,
  /// copied unchanged.
  final String remote;

  /// The commit forwarded there.
  final String commit;

  Map<String, Object?> toJson() => {'branch': branch, 'ref': ref, 'remote': remote, 'commit': commit};

  @override
  String toString() => 'Landed(branch, ref, remote, commit)';
}

/// A deploy key this machine made for one repository: the public half, for a person or an interface to register at the
/// forge. The secret half never leaves this machine's vault.
final class MachineDeployKey {
  const MachineDeployKey({
    required this.credential,
    required this.repository,
    required this.upstream,
    required this.publicKey,
    required this.fingerprint,
    required this.title,
    required this.writeAccess,
    required this.made,
  });

  factory MachineDeployKey.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MachineDeployKey(
      credential: members.required('credential', Members.text),
      repository: members.required('repository', Members.text),
      upstream: members.required('upstream', Members.text),
      publicKey: members.required('publicKey', Members.text),
      fingerprint: members.required('fingerprint', Members.text),
      title: members.required('title', Members.text),
      writeAccess: members.required('writeAccess', Members.flag),
      made: members.required('made', Members.flag),
    );
  }

  /// The id of the credential that holds its secret half.
  final String credential;

  final String repository;

  /// The repository's upstream it is declared for.
  final String upstream;

  /// 'ssh-ed25519 AAAA... porelo@<host>'.
  final String publicKey;

  /// 'SHA256:...'.
  final String fingerprint;

  /// What the forge should call it: 'porelo <machine> <project>/<repository>'.
  final String title;

  /// Whether to register it with write access. False for the project's own repository, which a machine reads and never
  /// writes; true for a work repository, where approved work is pushed.
  final bool writeAccess;

  /// Whether it was made just now rather than found.
  final bool made;

  Map<String, Object?> toJson() => {
    'credential': credential,
    'repository': repository,
    'upstream': upstream,
    'publicKey': publicKey,
    'fingerprint': fingerprint,
    'title': title,
    'writeAccess': writeAccess,
    'made': made,
  };

  @override
  String toString() =>
      'MachineDeployKey(credential, repository, upstream, publicKey, fingerprint, title, writeAccess, made)';
}

/// A checkout Porelo made: its path on the machine, and the project and repository a start names to run there again.
final class MadeCheckout {
  const MadeCheckout({required this.path, required this.project, required this.repository});

  factory MadeCheckout.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MadeCheckout(
      path: members.required('path', Members.text),
      project: members.required('project', Members.text),
      repository: members.required('repository', Members.text),
    );
  }

  final String path;

  final String project;

  final String repository;

  Map<String, Object?> toJson() => {'path': path, 'project': project, 'repository': repository};

  @override
  String toString() => 'MadeCheckout(path, project, repository)';
}

/// A credential this machine lacks for something beside the agent: what it is for, what is needed, and what to run ON
/// THAT MACHINE to make it. storeCommand reads nothing on standard input.
final class MissingCredential {
  const MissingCredential({
    required this.for_,
    this.credential,
    required this.need,
    required this.forge,
    required this.storeCommand,
    required this.afterStore,
  });

  factory MissingCredential.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MissingCredential(
      for_: members.required('for', Members.text),
      credential: members.optional('credential', Members.text),
      need: members.required('need', Need.fromJson),
      forge: members.required('forge', Members.text),
      storeCommand: members.required('storeCommand', Members.listOf(Members.text)),
      afterStore: members.required('afterStore', Members.text),
    );
  }

  /// "builds" for now; show an unknown one as it comes.
  final String for_;

  /// The id of the credential that answers the need and whose value this machine does not hold, or that the project
  /// file names. Absent when no credential answers the need.
  final String? credential;

  /// What is needed: the instance of the adapter that reads the builds, the service "build" and the function
  /// "read-status", the holder (the person), as a credential is found by.
  final Need need;

  /// The adapter that reads the builds, by the name the project's builds.adapter gives it ("forge-a" for one); "" for a
  /// task whose record was kept before this field.
  final String forge;

  final List<String> storeCommand;

  /// What it takes after storeCommand ran: "ask-again" (CanStart answers anew) or "restart" (a running task follows its
  /// builds only from its next start). Show an unknown one as it comes.
  final String afterStore;

  Map<String, Object?> toJson() => {
    'for': for_,
    'credential': ?credential,
    'need': need.toJson(),
    'forge': forge,
    'storeCommand': storeCommand,
    'afterStore': afterStore,
  };

  @override
  String toString() => 'MissingCredential(for, credential, need, forge, storeCommand, afterStore)';
}

/// What something needs a credential for. Exactly one of instance and address is given.
final class Need {
  const Need({
    this.instance,
    this.address,
    required this.service,
    this.function,
    required this.holder,
    this.account,
    this.kind,
  });

  factory Need.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Need(
      instance: members.optional('instance', CredentialInstance.fromJson),
      address: members.optional('address', Members.text),
      service: members.required('service', Members.text),
      function: members.optional('function', Members.text),
      holder: members.required('holder', CredentialHolder.fromJson),
      account: members.optional('account', Members.text),
      kind: members.optional('kind', Members.text),
    );
  }

  final CredentialInstance? instance;

  /// A repository's address. Mapped to its instance as a project file without git or reviews is: the installed adapter
  /// whose git addresses cover it (INSTANCE_UNKNOWN when none does, INSTANCE_AMBIGUOUS when two do).
  final String? address;

  /// The service the credential is used with: "git", "review", "build", ...
  final String service;

  /// The function of that service, when only one is needed.
  final String? function;

  final CredentialHolder holder;

  /// The account's login, when it must be that one.
  final String? account;

  /// The kind, when it must be that one.
  final String? kind;

  Map<String, Object?> toJson() => {
    'instance': ?instance?.toJson(),
    'address': ?address,
    'service': service,
    'function': ?function,
    'holder': holder.toJson(),
    'account': ?account,
    'kind': ?kind,
  };

  @override
  String toString() => 'Need(instance, address, service, function, holder, account, kind)';
}

/// A value a task was started with, and where it came from: "command line", "file <path>", "environment", "default", or
/// what a client of Start says, such as "form" - "client" when it says nothing. values holds exactly one value for a
/// parameter project.yml does not declare a list, and 1 to 16 values, in the order given, each once, for one it
/// declares with list: true. Each value is checked against the declaration on its own and holds no control character,
/// so no newline.
final class ParameterValue {
  const ParameterValue({required this.values, required this.origin});

  factory ParameterValue.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ParameterValue(
      values: members.required('values', Members.listOf(Members.text)),
      origin: members.required('origin', Members.text),
    );
  }

  final List<String> values;

  final String origin;

  Map<String, Object?> toJson() => {'values': values, 'origin': origin};

  @override
  String toString() => 'ParameterValue(values, origin)';
}

/// Where a run works. Exactly one field is set; a Place with none or several is refused as InvalidParameter.
final class Place {
  const Place({this.gatePush, this.pullRequest, this.ownPullRequest});

  factory Place.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Place(
      gatePush: members.optional('gatePush', GatePush.fromJson),
      pullRequest: members.optional('pullRequest', Members.text),
      ownPullRequest: members.optional('ownPullRequest', Members.flag),
    );
  }

  /// A push at this machine's gate.
  final GatePush? gatePush;

  /// A pull request by its https address, such as "https://forge.example/owner/repo/pull/12": no user, query or
  /// fragment, at most 2048 ASCII characters, otherwise InvalidParameter. Its host names a forge instance this machine
  /// knows, otherwise UnknownForge.
  final String? pullRequest;

  /// The task's own pull request, the one its pushes opened.
  final bool? ownPullRequest;

  Map<String, Object?> toJson() => {
    'gatePush': ?gatePush?.toJson(),
    'pullRequest': ?pullRequest,
    'ownPullRequest': ?ownPullRequest,
  };

  @override
  String toString() => 'Place(gatePush, pullRequest, ownPullRequest)';
}

/// The known words; a later version may add one.
abstract final class PlaceUnreadableReason {
  static const noSuchPush = 'NoSuchPush';
  static const notInProject = 'NotInProject';
  static const movedSinceReview = 'MovedSinceReview';
  static const missingForgeToken = 'MissingForgeToken';
  static const forgeAdapterMissing = 'ForgeAdapterMissing';
  static const unreachable = 'Unreachable';
  static const headNotFetched = 'HeadNotFetched';

  static const values = [
    noSuchPush,
    notInProject,
    movedSinceReview,
    missingForgeToken,
    forgeAdapterMissing,
    unreachable,
    headNotFetched,
  ];
}

/// A project this machine knows about.
///
/// Not something Porelo creates: a project is somebody's directory with a project.yml in it, and this reports what has
/// been seen of one rather than owning it.
final class Project {
  const Project({
    required this.name,
    required this.securityClass,
    required this.file,
    required this.carried,
    this.host,
    this.hostState,
    this.hostWhy,
    this.hostTakingDone,
    this.hostTakingTotal,
    this.hostTakingSince,
    this.hostFileError,
    required this.hostedHere,
    required this.mirror,
    required this.pending,
    required this.tasks,
    required this.running,
    required this.prepared,
    required this.lastUsed,
    required this.repositories,
    required this.preparedState,
    required this.behind,
    required this.behindMeasured,
    required this.behindReason,
    required this.behindDetail,
    required this.credentials,
  });

  factory Project.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Project(
      name: members.required('name', Members.text),
      securityClass: members.required('securityClass', Members.text),
      file: members.required('file', Members.text),
      carried: members.required('carried', Members.flag),
      host: members.optional('host', Members.text),
      hostState: members.optional('hostState', Members.text),
      hostWhy: members.optional('hostWhy', Members.text),
      hostTakingDone: members.optional('hostTakingDone', Members.whole),
      hostTakingTotal: members.optional('hostTakingTotal', Members.whole),
      hostTakingSince: members.optional('hostTakingSince', Members.text),
      hostFileError: members.optional('hostFileError', Members.text),
      hostedHere: members.required('hostedHere', Members.flag),
      mirror: members.required('mirror', Members.text),
      pending: members.required('pending', Members.whole),
      tasks: members.required('tasks', Members.whole),
      running: members.required('running', Members.whole),
      prepared: members.required('prepared', Members.flag),
      lastUsed: members.required('lastUsed', Members.text),
      repositories: members.required('repositories', Members.listOf(Repository.fromJson)),
      preparedState: members.required('preparedState', Members.text),
      behind: members.required('behind', Members.whole),
      behindMeasured: members.required('behindMeasured', Members.text),
      behindReason: members.required('behindReason', Members.text),
      behindDetail: members.required('behindDetail', Members.text),
      credentials: members.required('credentials', Members.mapOf(Members.text)),
    );
  }

  /// Project name, as its file declares it.
  final String name;

  /// offline, guarded or online. "" when no task has recorded one.
  final String securityClass;

  /// Absolute path of its project.yml on the daemon's machine, which every gate method and Start take. "" when nothing
  /// recorded one, or when the recorded file is no longer there - reported absent rather than as a path nothing can
  /// read, so a call made with it cannot fail for a reason that looks like a fault in the daemon.
  final String file;

  /// A host carries it for this person and it has no file here yet, so file is "". Nothing fetched it to say so.
  /// TakeProject brings the file, when the person acts on this row; false everywhere else, and once the file is here.
  final bool carried;

  /// The host the organization places it on, as this machine last read the organization; "" where it is placed on none.
  /// Absent where that is not known: no reading kept, one that cannot be read or that waits and does not name it, or a
  /// host that carries it and does not say its own name. Never read as none.
  final String? host;

  /// The host's published project progress: pending, carried, taking, waiting-for-token, held or refused. cannot-say
  /// when the checked publication is unavailable or refused. Absent off a host and for a valid older publication
  /// without progress. A state other than carried withholds carrying.
  final String? hostState;

  /// The host's explanation, or a bounded printable refusal naming the rejected field/value. Absent when there is no
  /// explanation. waiting-for-token needs the person's forge token once per new repository to install its read key and
  /// copy it; the host keeps no token.
  final String? hostWhy;

  /// Completed copies in the current taking run. Absent in every other state and while counting.
  final int? hostTakingDone;

  /// Deduplicated repositories to copy in this taking run. Absent while counting or outside taking.
  final int? hostTakingTotal;

  /// UTC instant when this project's current taking run began. Absent outside taking.
  final String? hostTakingSince;

  /// The project's host file and why it does not read. Absent when the file reads or this machine is no host of the
  /// project for this person; other projects remain listed when one file fails.
  final String? hostFileError;

  /// Whether this machine is a host of the project for this person: true where the host's file for it is here, readable
  /// or not (hostFileError then says why not), false everywhere else. The one field that decides "this machine is the
  /// project's host"; never read that from hostState, which is also absent on a host for a valid older publication
  /// without progress.
  final bool hostedHere;

  /// The gate's mirror for it. "" when it has never used the gate.
  final String mirror;

  /// How many pushes are waiting for review in that mirror.
  final int pending;

  /// How many of its tasks exist right now, running or stopped.
  final int tasks;

  /// How many of those are up. A project with none is the ordinary case - between tasks, or after one was stopped and
  /// can still be resumed - so both numbers are given rather than one being inferred from the other. This list is every
  /// project, not only the busy ones.
  final int running;

  /// Whether a task image for this project exists, so work can start here without building one first. That is the whole
  /// claim: it does NOT say the image still matches the project file as it stands now. A project that has never run
  /// answers false, which is a normal state and not a fault - it means the first task here will spend minutes building
  /// before anything happens.
  final bool prepared;

  /// Latest recorded task start or message event of this project on this machine, ISO-8601 instant. "" when none can be
  /// read. Not a judgment that the project is unused.
  final String lastUsed;

  /// The repositories this project has, its own first.
  ///
  /// Never empty for a project whose file can be read: every project has its own repository. Empty means the file could
  /// not be read, which is NOT the same as a project with one repository - do not render it as one.
  ///
  /// A project 'carried' and not taken here yet has no file: its rows are the repositories the host's file names, each
  /// carriedHere and nothing measured; none where the host carries it whole.
  ///
  /// Objects rather than parallel lists of names, mirrors and counts: lists indexed together drift the moment one is
  /// built from a different source, and the drift is silent.
  final List<Repository> repositories;

  /// ABSENT, READY, STALE or UNKNOWN - what 'prepared' cannot say.
  ///
  /// STALE means an image exists and was built before the project file changed under it, so work would start in
  /// something the file no longer describes and nothing would mention it. That is the state this field exists for; a
  /// bool could only ever say whether something was there.
  ///
  /// UNKNOWN is an image that does not record what it was built from - built by an older Porelo, or belonging to a
  /// project whose file has moved. Not stale: nothing here knows either way, and reporting it as stale would send
  /// somebody rebuilding for no reason.
  ///
  /// Only the base image and the image snippet decide this. Egress, limits and the upstream change what a task may do
  /// rather than what it is built from, and counting them would call an image stale after an edit that could not have
  /// changed it - which teaches people to ignore the word.
  final String preparedState;

  /// Commits the upstream has that this project's mirror does not. MEANINGLESS unless behindReason is MEASURED - it is
  /// 0 for every other reason, and 0 there does not mean up to date. Never render this number without behindMeasured
  /// beside it.
  final int behind;

  /// When 'behind' was measured, RFC 3339. "" when it never was.
  ///
  /// Not optional decoration. The daemon measures on a timer, because a reply field that fetched would make this list
  /// occasionally take thirty seconds for reasons nothing on screen explains
  /// - so what you get is a number with an age, and the only thing worse than a stale answer is a stale answer that
  /// looks fresh.
  final String behindMeasured;

  /// Why 'behind' is what it is. New values may appear; render an unrecognised one rather than throwing, by the same
  /// rule as every other enumeration here.
  ///
  /// MEASURED the number is real, and behindMeasured says when it was taken NEVER_CHECKED nothing has looked yet. NOT
  /// the same as being up to date NO_UPSTREAM the mirror was created empty, so there is nothing to be behind OFFLINE
  /// the project reaches nothing by class, so asking would break that promise FAILED looking failed; behindDetail says
  /// what git said
  final String behindReason;

  /// What went wrong, for FAILED. "" otherwise. Prose for a person - never parsed, and never rendered as a number.
  final String behindDetail;

  /// What project.yml names under 'credentials:': a vault entry's name to the destination it is for, which every task
  /// of the project holds. Names only, never a value.
  final Map<String, String> credentials;

  Map<String, Object?> toJson() => {
    'name': name,
    'securityClass': securityClass,
    'file': file,
    'carried': carried,
    'host': ?host,
    'hostState': ?hostState,
    'hostWhy': ?hostWhy,
    'hostTakingDone': ?hostTakingDone,
    'hostTakingTotal': ?hostTakingTotal,
    'hostTakingSince': ?hostTakingSince,
    'hostFileError': ?hostFileError,
    'hostedHere': hostedHere,
    'mirror': mirror,
    'pending': pending,
    'tasks': tasks,
    'running': running,
    'prepared': prepared,
    'lastUsed': lastUsed,
    'repositories': [for (final e1 in repositories) e1.toJson()],
    'preparedState': preparedState,
    'behind': behind,
    'behindMeasured': behindMeasured,
    'behindReason': behindReason,
    'behindDetail': behindDetail,
    'credentials': credentials,
  };

  @override
  String toString() =>
      'Project(name, securityClass, file, carried, host, hostState, hostWhy, hostTakingDone, hostTakingTotal, hostTakingSince, hostFileError, hostedHere, mirror, pending, tasks, running, prepared, lastUsed, repositories, preparedState, behind, behindMeasured, behindReason, behindDetail, credentials)';
}

/// Something a later source took away from what the project sets, and which source did.
final class RemovedSetting {
  const RemovedSetting({required this.key, required this.by});

  factory RemovedSetting.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RemovedSetting(key: members.required('key', Members.text), by: members.required('by', Members.text));
  }

  /// As SettingToAllow.key.
  final String key;

  /// The source that removed it: "porelo.yml of <repository>" or "the local override".
  final String by;

  Map<String, Object?> toJson() => {'key': key, 'by': by};

  @override
  String toString() => 'RemovedSetting(key, by)';
}

/// One repository of a project, and the state that belongs to it rather than to the project.
///
/// A project is a unit of work over one or more repositories and a task works on exactly one of them, so each of these
/// has its own mirror, its own review branch and its own distance from its own upstream. A screen that showed one of
/// each per PROJECT would be showing one repository's numbers against all of them.
final class Repository {
  const Repository({
    required this.name,
    required this.own,
    required this.upstream,
    required this.mirror,
    required this.pending,
    required this.behind,
    required this.behindMeasured,
    required this.behindReason,
    required this.behindDetail,
    this.ahead,
    this.aheadMeasured,
    this.central,
    this.centralWhy,
    this.carriedHere,
    this.hostState,
    this.hostWhy,
    required this.tasks,
    required this.running,
    required this.egress,
    required this.limits,
    required this.agent,
    required this.nickname,
    required this.goesBy,
    this.keptHere,
    this.subtrees,
  });

  factory Repository.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Repository(
      name: members.required('name', Members.text),
      own: members.required('own', Members.flag),
      upstream: members.required('upstream', Members.text),
      mirror: members.required('mirror', Members.text),
      pending: members.required('pending', Members.whole),
      behind: members.required('behind', Members.whole),
      behindMeasured: members.required('behindMeasured', Members.text),
      behindReason: members.required('behindReason', Members.text),
      behindDetail: members.required('behindDetail', Members.text),
      ahead: members.optional('ahead', Members.whole),
      aheadMeasured: members.optional('aheadMeasured', Members.text),
      central: members.optional('central', Members.text),
      centralWhy: members.optional('centralWhy', Members.text),
      carriedHere: members.optional('carriedHere', Members.flag),
      hostState: members.optional('hostState', Members.text),
      hostWhy: members.optional('hostWhy', Members.text),
      tasks: members.required('tasks', Members.whole),
      running: members.required('running', Members.whole),
      egress: members.required('egress', Members.listOf(Grant.fromJson)),
      limits: members.required('limits', ResolvedLimits.fromJson),
      agent: members.required('agent', Members.text),
      nickname: members.required('nickname', Members.text),
      goesBy: members.required('goesBy', Members.text),
      keptHere: members.optional('keptHere', Members.flag),
      subtrees: members.optional('subtrees', Members.listOf(Subtree.fromJson)),
    );
  }

  /// What Start and the gate methods take as 'repository'.
  final String name;

  /// Whether this is the project's own repository - where project.yml and what the project is run by live. Reported
  /// rather than left to be worked out by comparing this to the project's name.
  final bool own;

  /// Where approved work goes, or "" when it has none. A repository without an upstream is one whose work stays on this
  /// machine, which is a legitimate state.
  final String upstream;

  /// The bare mirror on this machine, or "" when it has never been used.
  final String mirror;

  /// Pushes waiting for review in that mirror. The project's own 'pending' is the sum of these.
  final int pending;

  /// Commits this repository's upstream has that its mirror does not. MEANINGLESS unless behindReason is MEASURED,
  /// exactly as on the project. Never render it without behindMeasured.
  final int behind;

  /// When 'behind' was measured, RFC 3339. "" when it never was.
  final String behindMeasured;

  /// Why 'behind' is what it is. Same values as the project's.
  final String behindReason;

  final String behindDetail;

  /// Commits the host forge's copy of this repository has that its central forge lacks, as the host last answered: the
  /// commits for 'central' ahead, 0 for up-to-date. Absent where no answer gave a number, which is NOT 0: 0 says
  /// nothing waits to reach central. Absent off a host.
  final int? ahead;

  /// When 'ahead' was answered, RFC 3339; absent with it. A later answer that was refused keeps both as they were.
  final String? aheadMeasured;

  /// How the host forge's copy stands against central, as the host last said: up-to-date, ahead, moved-on (central has
  /// commits the copy lacks, and the copy none central lacks, or which is not known), diverged (each holds commits the
  /// other lacks: a task merges central/main), cannot-say or no-central. cannot-say is also what Porelo records when
  /// the host's answer was refused or could not be asked. New values may appear. Absent off a host, before the host's
  /// first answer, and where carriedHere is not true; ahead, aheadMeasured and centralWhy with it.
  final String? central;

  /// Why 'central' is cannot-say, one line: the host's own (no-read-key, unreachable, no-central-main, local) or
  /// Porelo's (host-answer-refused: <field/value>, host-command-failed). Absent otherwise.
  final String? centralWhy;

  /// Whether this machine, a host of the project, carries this repository: the host's file names it or carries the
  /// project whole, and its forge keeps a copy. A start on one it does not carry is refused. Absent on a machine that
  /// is no host of the project.
  final bool? carriedHere;

  /// The project's hostState/hostWhy while it waits or cannot be read. Otherwise the repository's own progress when
  /// published: taken, waiting, not-carried, held or no-central; a legacy project progress without repository progress
  /// uses carried. Unknown states refuse the whole publication. Placement is always necessary: host progress can only
  /// withhold carriedHere, never grant it.
  final String? hostState;

  final String? hostWhy;

  /// The project's tasks on this repository, running or stopped; a task naming no repository counts on the project's
  /// own. A task of a repository the file no longer names counts on the project alone.
  final int tasks;

  /// How many of those are up.
  final int running;

  /// Everything a task on this repository may reach, each saying which block granted it: always the project's, since
  /// what a task may reach is the project's alone.
  final List<Grant> egress;

  /// What a task on this repository may consume, and where each key came from: always the project.
  final ResolvedLimits limits;

  /// The agent the project file names for this repository, by the name Agents reports; "" when it names none. Start
  /// takes it when its own 'agent' is omitted. Whether it is installed here is CanStart's question.
  final String agent;

  /// The nickname the project file gives this repository's agent, or "" when it gives none.
  final String nickname;

  /// The name this repository's agent goes by in a conversation and on its commits: "Agent <nickname>", or "Agent
  /// <Name>", capitalized, without one. Show it as it is; never build it.
  final String goesBy;

  /// Whether it is a checkout Porelo made for the project on this machine, which no project file names and no other
  /// machine offers. Absent when it is not.
  final bool? keptHere;

  /// With keptHere: the repositories it holds, as Subtrees answers them, their addresses not asked: moved is absent.
  final List<Subtree>? subtrees;

  Map<String, Object?> toJson() => {
    'name': name,
    'own': own,
    'upstream': upstream,
    'mirror': mirror,
    'pending': pending,
    'behind': behind,
    'behindMeasured': behindMeasured,
    'behindReason': behindReason,
    'behindDetail': behindDetail,
    'ahead': ?ahead,
    'aheadMeasured': ?aheadMeasured,
    'central': ?central,
    'centralWhy': ?centralWhy,
    'carriedHere': ?carriedHere,
    'hostState': ?hostState,
    'hostWhy': ?hostWhy,
    'tasks': tasks,
    'running': running,
    'egress': [for (final e1 in egress) e1.toJson()],
    'limits': limits.toJson(),
    'agent': agent,
    'nickname': nickname,
    'goesBy': goesBy,
    'keptHere': ?keptHere,
    if (subtrees case final v1?) 'subtrees': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() =>
      'Repository(name, own, upstream, mirror, pending, behind, behindMeasured, behindReason, behindDetail, ahead, aheadMeasured, central, centralWhy, carriedHere, hostState, hostWhy, tasks, running, egress, limits, agent, nickname, goesBy, keptHere, subtrees)';
}

/// What a task on one repository may consume, resolved.
///
/// What a task may consume is the project's alone, so the three '...From' fields say "project" - which covers BOTH a
/// value the project file wrote and Porelo's own default, which this side cannot tell apart today. Do not render
/// "project" as "written by hand".
final class ResolvedLimits {
  const ResolvedLimits({
    required this.memory,
    required this.cpus,
    required this.pids,
    required this.memoryFrom,
    required this.cpusFrom,
    required this.pidsFrom,
  });

  factory ResolvedLimits.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ResolvedLimits(
      memory: members.required('memory', Members.text),
      cpus: members.required('cpus', Members.text),
      pids: members.required('pids', Members.whole),
      memoryFrom: members.required('memoryFrom', Members.text),
      cpusFrom: members.required('cpusFrom', Members.text),
      pidsFrom: members.required('pidsFrom', Members.text),
    );
  }

  /// Memory limit, or "" for no limit.
  final String memory;

  /// CPU limit, or "" for no limit.
  final String cpus;

  /// Process limit.
  final int pids;

  final String memoryFrom;

  final String cpusFrom;

  final String pidsFrom;

  Map<String, Object?> toJson() => {
    'memory': memory,
    'cpus': cpus,
    'pids': pids,
    'memoryFrom': memoryFrom,
    'cpusFrom': cpusFrom,
    'pidsFrom': pidsFrom,
  };

  @override
  String toString() => 'ResolvedLimits(memory, cpus, pids, memoryFrom, cpusFrom, pidsFrom)';
}

/// The known words; a later version may add one.
abstract final class Right {
  static const push = 'push';
  static const reply = 'reply';
  static const openThreads = 'openThreads';
  static const resolveThreads = 'resolveThreads';
  static const start = 'start';
  static const stop = 'stop';
  static const done = 'done';
  static const report = 'report';
  static const reject = 'reject';

  static const values = [push, reply, openThreads, resolveThreads, start, stop, done, report, reject];
}

/// Where one source's builds are read, as project.yml's builds keys spell them; kept on this machine alone. credential
/// is the vault entry's name, never its value.
final class SourceBuild {
  const SourceBuild({required this.adapter, required this.address, this.api, this.credential, this.logs});

  factory SourceBuild.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SourceBuild(
      adapter: members.required('adapter', Members.text),
      address: members.required('address', Members.text),
      api: members.optional('api', Members.text),
      credential: members.optional('credential', Members.text),
      logs: members.optional('logs', Members.text),
    );
  }

  final String adapter;

  final String address;

  final String? api;

  final String? credential;

  final String? logs;

  Map<String, Object?> toJson() => {
    'adapter': adapter,
    'address': address,
    'api': ?api,
    'credential': ?credential,
    'logs': ?logs,
  };

  @override
  String toString() => 'SourceBuild(adapter, address, api, credential, logs)';
}

/// What one source got from a release of the task's work.
final class SourcePush {
  const SourcePush({
    required this.directory,
    required this.address,
    required this.branch,
    required this.state,
    required this.commit,
    required this.at,
    required this.detail,
  });

  factory SourcePush.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SourcePush(
      directory: members.required('directory', Members.text),
      address: members.required('address', Members.text),
      branch: members.required('branch', Members.text),
      state: members.required('state', Members.text),
      commit: members.required('commit', Members.text),
      at: members.required('at', Members.text),
      detail: members.required('detail', Members.text),
    );
  }

  final String directory;

  final String address;

  /// The branch at the source.
  final String branch;

  /// pushed: branch holds the task's work, put there by this release or an earlier one of the same work. unchanged: the
  /// task changed nothing in the directory, so no branch was made. refused: nothing went, and detail says why.
  /// uncertain: a push was sent and its end is not known. Releasing again is safe: no push is forced, and work that did
  /// land answers pushed.
  ///
  /// One of [SourcePushState], or a word this code does not know.
  final String state;

  /// The commit split out, and when it was pushed (ISO-8601 UTC), both of the push that put it there; "" unless pushed.
  final String commit;

  final String at;

  /// For a person; "" when there is nothing to say.
  final String detail;

  Map<String, Object?> toJson() => {
    'directory': directory,
    'address': address,
    'branch': branch,
    'state': state,
    'commit': commit,
    'at': at,
    'detail': detail,
  };

  @override
  String toString() => 'SourcePush(directory, address, branch, state, commit, at, detail)';
}

/// The known words; a later version may add one.
abstract final class SourcePushState {
  static const pushed = 'pushed';
  static const unchanged = 'unchanged';
  static const refused = 'refused';
  static const uncertain = 'uncertain';

  static const values = [pushed, unchanged, refused, uncertain];
}

/// One thing that keeps the account's unattended starts back. kind is restart, after a restart of the host until the
/// person says Go on; emergency, after an emergency stop (Panic) until the person lifts it; host, set by the host's
/// administration while it locks the person or is taken down, and lifted only by it. A client shows a kind it does not
/// know by its word, never as no hold. id names this one hold: a lift names it, and a hold set anew (a second restart)
/// has another. since is when it began, ISO-8601 UTC, "" where it cannot be read. by names who set it, as "<kind>:<id>"
/// (person:cli, person:socket, host:porelo-host); absent for a restart. reasons, for kind host only: lock, down, or
/// both.
final class StartsHold {
  const StartsHold({required this.kind, required this.id, required this.since, this.by, this.reasons});

  factory StartsHold.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StartsHold(
      kind: members.required('kind', Members.text),
      id: members.required('id', Members.text),
      since: members.required('since', Members.text),
      by: members.optional('by', Members.text),
      reasons: members.optional('reasons', Members.listOf(Members.text)),
    );
  }

  final String kind;

  final String id;

  final String since;

  final String? by;

  final List<String>? reasons;

  Map<String, Object?> toJson() => {'kind': kind, 'id': id, 'since': since, 'by': ?by, 'reasons': ?reasons};

  @override
  String toString() => 'StartsHold(kind, id, since, by, reasons)';
}

/// A subtree of a checkout, as its history and this machine say.
final class Subtree {
  const Subtree({
    required this.directory,
    this.address,
    this.addressFrom,
    this.remote,
    this.branch,
    required this.split,
    required this.squashed,
    this.moved,
    this.movedWhy,
    this.build,
  });

  factory Subtree.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Subtree(
      directory: members.required('directory', Members.text),
      address: members.optional('address', Members.text),
      addressFrom: members.optional('addressFrom', Members.text),
      remote: members.optional('remote', Members.text),
      branch: members.optional('branch', Members.text),
      split: members.required('split', Members.text),
      squashed: members.required('squashed', Members.flag),
      moved: members.optional('moved', Members.flag),
      movedWhy: members.optional('movedWhy', Members.text),
      build: members.optional('build', SourceBuild.fromJson),
    );
  }

  /// Its prefix in the checkout, of one path component or several (vendor/lib).
  final String directory;

  /// Where it comes from. Absent while no remote of the checkout holds its split commit and nothing is kept for it on
  /// this machine.
  final String? address;

  /// How the address was found: remote (a remote of the checkout holds the split commit), kept (KeepSubtreeSource),
  /// project (project.yml names it) or made (this machine made the checkout). Absent with address. Found by remote or
  /// project it is a suggestion: a start uses it only once the person keeps it with KeepSubtreeSource.
  ///
  /// One of [SubtreeAddressFrom], or a word this code does not know.
  final String? addressFrom;

  /// The remote, with addressFrom remote.
  final String? remote;

  /// The branch it is pulled from, as kept, made, or the remote's branch that holds the split commit. Absent when none
  /// is known.
  final String? branch;

  /// The source's commit it was last added or pulled at (git-subtree-split).
  final String split;

  /// Whether it was added and pulled with --squash. A false one refuses a start, since its whole history would reach
  /// the task.
  final bool squashed;

  /// Whether the source's branch moved past split, as its address answered. Absent where it was not asked, as an
  /// address only suggested, or could not be; movedWhy then says why.
  final bool? moved;

  final String? movedWhy;

  /// The build source kept for it. Absent where none is kept; the project's builds then serve it where they read its
  /// address.
  final SourceBuild? build;

  Map<String, Object?> toJson() => {
    'directory': directory,
    'address': ?address,
    'addressFrom': ?addressFrom,
    'remote': ?remote,
    'branch': ?branch,
    'split': split,
    'squashed': squashed,
    'moved': ?moved,
    'movedWhy': ?movedWhy,
    'build': ?build?.toJson(),
  };

  @override
  String toString() =>
      'Subtree(directory, address, addressFrom, remote, branch, split, squashed, moved, movedWhy, build)';
}

/// The known words; a later version may add one.
abstract final class SubtreeAddressFrom {
  static const remote = 'remote';
  static const kept = 'kept';
  static const project = 'project';
  static const made = 'made';

  static const values = [remote, kept, project, made];
}

/// The known words; a later version may add one.
abstract final class TaskAfterRestart {
  static const held = 'HELD';
  static const waiting = 'WAITING';
  static const back = 'BACK';
  static const notBack = 'NOT_BACK';
  static const person = 'PERSON';

  static const values = [held, waiting, back, notBack, person];
}

/// The known words; a later version may add one.
abstract final class TaskBuilt {
  static const pending = 'pending';
  static const success = 'success';
  static const failure = 'failure';

  static const values = [pending, success, failure];
}

/// How the work of a task ended, and why.
final class TaskEnded {
  const TaskEnded({required this.outcome, required this.why, required this.at});

  factory TaskEnded.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskEnded(
      outcome: members.required('outcome', Members.text),
      why: members.required('why', Members.text),
      at: members.required('at', Members.text),
    );
  }

  /// One of [EndOutcome], or a word this code does not know.
  final String outcome;

  /// The task's reason, or agentEnded.error for a derived FAILED.
  final String why;

  /// When the task declared it, or agentEnded.at for a derived FAILED, ISO-8601.
  final String at;

  Map<String, Object?> toJson() => {'outcome': outcome, 'why': why, 'at': at};

  @override
  String toString() => 'TaskEnded(outcome, why, at)';
}

/// What the host took of the one file a task hands back, named by Start's result.
final class TaskResult {
  const TaskResult({required this.name, required this.state, required this.bytes});

  factory TaskResult.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskResult(
      name: members.required('name', Members.text),
      state: members.required('state', Members.text),
      bytes: members.required('bytes', Members.whole),
    );
  }

  /// The file's name, as Start was given it.
  final String name;

  /// "handed": taken whole, its text answered by Result. "missing": no file of that name was there. "too-large": larger
  /// than 1 MiB (1048576 bytes). "unreadable": a link, a directory or anything but a regular file, one the host may not
  /// read, or one that is not UTF-8 text or holds a control character other than tab, line feed and carriage return. A
  /// client shows a word it does not know by itself; this list may grow.
  final String state;

  /// What was read; for "too-large" the size the file's attributes give. 0 for "missing", and for "unreadable" where
  /// nothing could be read.
  final int bytes;

  Map<String, Object?> toJson() => {'name': name, 'state': state, 'bytes': bytes};

  @override
  String toString() => 'TaskResult(name, state, bytes)';
}

/// One source of a task, as its start recorded it.
final class TaskSource {
  const TaskSource({
    required this.directory,
    required this.address,
    required this.branch,
    required this.pushChecked,
    this.push,
    required this.builds,
    required this.buildReader,
    required this.buildProblem,
    this.buildsCredential,
  });

  factory TaskSource.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskSource(
      directory: members.required('directory', Members.text),
      address: members.required('address', Members.text),
      branch: members.required('branch', Members.text),
      pushChecked: members.required('pushChecked', Members.flag),
      push: members.optional('push', SourcePush.fromJson),
      builds: members.required('builds', Members.listOf(Build.fromJson)),
      buildReader: members.required('buildReader', Members.text),
      buildProblem: members.required('buildProblem', Members.text),
      buildsCredential: members.optional('buildsCredential', MissingCredential.fromJson),
    );
  }

  final String directory;

  /// "" in what a task itself is answered, as in its push: where a source lies is the person's alone.
  final String address;

  /// The branch its changes go to.
  final String branch;

  /// As SourceCheck.pushChecked was at the start.
  final bool pushChecked;

  /// Its last release, kept in every state until the next one replaces it; absent before the first.
  final SourcePush? push;

  /// As Task.builds, buildReader, buildProblem and buildsCredential, for this source's branch. Followed in an online
  /// project alone.
  final List<Build> builds;

  final String buildReader;

  final String buildProblem;

  final MissingCredential? buildsCredential;

  Map<String, Object?> toJson() => {
    'directory': directory,
    'address': address,
    'branch': branch,
    'pushChecked': pushChecked,
    'push': ?push?.toJson(),
    'builds': [for (final e1 in builds) e1.toJson()],
    'buildReader': buildReader,
    'buildProblem': buildProblem,
    'buildsCredential': ?buildsCredential?.toJson(),
  };

  @override
  String toString() =>
      'TaskSource(directory, address, branch, pushChecked, push, builds, buildReader, buildProblem, buildsCredential)';
}

/// The known words; a later version may add one.
abstract final class TaskWorkspace {
  static const own = 'own';
  static const foreign = 'foreign';
  static const readOnly = 'readOnly';
  static const allRepositories = 'allRepositories';
  static const none = 'none';

  static const values = [own, foreign, readOnly, allRepositories, none];
}

/// The known words; a later version may add one.
abstract final class ToolAccess {
  static const read = 'read';
  static const write = 'write';

  static const values = [read, write];
}

/// What a task may call of one service or outside MCP server. Each member but service adds to the grant, so one that
/// names the service alone grants nothing. It is judged at each call, so a pattern also covers what the service adds
/// later.
final class ToolGrant {
  const ToolGrant({
    required this.service,
    this.tools,
    this.patterns,
    this.access,
    this.resources,
    this.prompts,
    this.sampling,
  });

  factory ToolGrant.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ToolGrant(
      service: members.required('service', Members.text),
      tools: members.optional('tools', Members.listOf(Members.text)),
      patterns: members.optional('patterns', Members.listOf(Members.text)),
      access: members.optional('access', Members.text),
      resources: members.optional('resources', GrantedNames.fromJson),
      prompts: members.optional('prompts', GrantedNames.fromJson),
      sampling: members.optional('sampling', Members.flag),
    );
  }

  /// A service the project file lists as signed, or an outside MCP server it names.
  final String service;

  /// The tools by their exact names.
  final List<String>? tools;

  /// Regular expressions for tools; each has to match the whole name.
  final List<String>? patterns;

  /// Every tool the service gives this access; write covers read too. A tool whose access is not known is never granted
  /// by it. An outside server's tools never have one Porelo trusts, so naming it there is refused as toolNotReleased.
  ///
  /// One of [ToolAccess], or a word this code does not know.
  final String? access;

  final GrantedNames? resources;

  final GrantedNames? prompts;

  /// Whether the server may ask the task's model for an answer. Absent means false.
  final bool? sampling;

  Map<String, Object?> toJson() => {
    'service': service,
    'tools': ?tools,
    'patterns': ?patterns,
    'access': ?access,
    'resources': ?resources?.toJson(),
    'prompts': ?prompts?.toJson(),
    'sampling': ?sampling,
  };

  @override
  String toString() => 'ToolGrant(service, tools, patterns, access, resources, prompts, sampling)';
}

/// The pull request a task's own commits are meant for.
final class WorkPullRequest {
  const WorkPullRequest({required this.url, this.owner, this.branch});

  factory WorkPullRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WorkPullRequest(
      url: members.required('url', Members.text),
      owner: members.optional('owner', Members.text),
      branch: members.optional('branch', Members.text),
    );
  }

  /// Its https address.
  final String url;

  /// Who owns the repository its branch is in: for one from a fork, not the owner of url's. Absent where the forge does
  /// not say it.
  final String? owner;

  /// The branch it comes from. Absent where the forge does not say it.
  final String? branch;

  Map<String, Object?> toJson() => {'url': url, 'owner': ?owner, 'branch': ?branch};

  @override
  String toString() => 'WorkPullRequest(url, owner, branch)';
}

/// Where a task's work goes: at once for an online task, once approved for a guarded one.
final class WorkTarget {
  const WorkTarget({required this.kind, required this.address, required this.branch, this.pullRequest});

  factory WorkTarget.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WorkTarget(
      kind: members.required('kind', Members.text),
      address: members.required('address', Members.text),
      branch: members.required('branch', Members.text),
      pullRequest: members.optional('pullRequest', WorkPullRequest.fromJson),
    );
  }

  /// One of [WorkTargetKind], or a word this code does not know.
  final String kind;

  /// With CHECKOUT the checkout's top folder on the daemon's machine, with FORGE the central forge's address without a
  /// credential, with SOURCES "": each address stands in CanStart's sources before the start and in the task's own
  /// (Task.sources) after it.
  final String address;

  /// The branch the work goes to when none is named. With CHECKOUT the branch named at the start, else porelo/<task>,
  /// at a pull request too. With FORGE the branch of the pull request the task works at or goes on in, else the branch
  /// recorded for the task, else porelo/<task>. "" with SOURCES, and where Approve would answer BranchRequired or
  /// BranchRefused.
  final String branch;

  /// The pull request the task was placed at with the right push, with CHECKOUT and FORGE alike; absent otherwise. With
  /// CHECKOUT it says where the person pushes the approved branch to.
  final WorkPullRequest? pullRequest;

  Map<String, Object?> toJson() => {
    'kind': kind,
    'address': address,
    'branch': branch,
    'pullRequest': ?pullRequest?.toJson(),
  };

  @override
  String toString() => 'WorkTarget(kind, address, branch, pullRequest)';
}

/// The known words; a later version may add one.
abstract final class WorkTargetKind {
  static const checkout = 'CHECKOUT';
  static const forge = 'FORGE';
  static const sources = 'SOURCES';

  static const values = [checkout, forge, sources];
}
