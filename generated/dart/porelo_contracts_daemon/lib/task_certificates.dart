/// The contract TaskCertificates 1.3.
///
/// The certificates of tasks, and what is signed and checked with them.
///
/// Who certifies a project's tasks: the keys the organization names for the project. A project an organization names is
/// always the organization's, also when it names no key for it, and then nobody certifies. In a project of no
/// organization, on the person's own machine, it is the key of the person's own identity card; without a card, or with
/// one that has ended, is not signed as it must be or whose key is revoked, nobody certifies. Nobody certifies either
/// while it cannot be said whether the person's organization names the project. The project default names no certifier:
/// its starter's key certifies a task at its start.
library;

import 'package:porelo_contracts_wire/wire.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart' show CheckImpossibleReason, HostKey, PlaceUnreadableReason, ToolAccess;

/// The contract's name, version, calls and errors.
abstract final class TaskCertificatesContract {
  static const name = 'TaskCertificates';
  static const major = 1, minor = 3;

  static const calls = [
    ContractCall('Certify', '/TaskCertificates/Certify'),
    ContractCall('CertifyStock', '/TaskCertificates/CertifyStock'),
    ContractCall('EndStock', '/TaskCertificates/EndStock'),
    ContractCall('KeyStock', '/TaskCertificates/KeyStock'),
    ContractCall('SignFor', '/TaskCertificates/SignFor'),
    ContractCall('StockLeft', '/TaskCertificates/StockLeft'),
    ContractCall('ToolsGranted', '/TaskCertificates/ToolsGranted'),
    ContractCall('VerifySignature', '/TaskCertificates/VerifySignature'),
  ];

  static const errors = [
    ListedError('CertificateEnded', 403),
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
    ListedError('NoSuchStart', 404),
    ListedError('NoSuchTask', 404),
    ListedError('NotAPicture', 422),
    ListedError('NotAllowed', 403),
    ListedError('NotItsOwn', 403),
    ListedError('NotTheTasksPush', 403),
    ListedError('PictureTooLarge', 422),
    ListedError('PlaceUnreadable', 503),
    ListedError('ProjectNotItsOwn', 403),
    ListedError('ProjectRequired', 422),
    ListedError('ServiceNotSigned', 403),
    ListedError('SignatureRefused', 403),
    ListedError('StockCertificateRefused', 422),
    ListedError('StreamRequired', 422),
    ListedError('TaskUncertified', 403),
    ListedError('ToolNotGranted', 403),
    ListedError('UnknownForge', 404),
    ListedError('UnknownHostKey', 409),
    ListedError('UpstreamUnreadable', 503),
    ListedError('VaultLocked', 503),
  ];
}

/// Calls TaskCertificates. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class TaskCertificatesClient {
  TaskCertificatesClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// Answers a start waiting for its certificate, with the certificate or with the words it ends with, one of them.
  /// What comes back is checked as any other, and the start refuses what does not hold. A start waits five minutes, or
  /// until its stream closes. An id no start waits by is NoSuchStart.
  Future<CertifyAnswer> certify(CertifyRequest request) =>
      _caller.once(TaskCertificatesContract.name, 'Certify', request.toJson(), CertifyAnswer.fromJson);

  /// Takes back the certificates for the keys KeyStock wanted, one OpenSSH certificate each. Each is checked as a start
  /// checks one: this key, exactly its principal, valid now, ending no later than its key's until and at most
  /// task.certificate_days away, signed by a certifier of the project, and carrying a release@porelo extension that
  /// reads, for exactly this purpose; one that does not hold - one with no release among them - is refused
  /// StockCertificateRefused and none of the call is kept. left counts the certified keys of the whole stock, whatever
  /// they are released for, those whose certificate or release does not read among them, while StockLeft lists only the
  /// readable ones. VaultLocked while the vault is locked.
  Future<CertifyStockAnswer> certifyStock(CertifyStockRequest request) =>
      _caller.once(TaskCertificatesContract.name, 'CertifyStock', request.toJson(), CertifyStockAnswer.fromJson);

  /// Drops the keys of the stock not yet drawn. A key a start has drawn belongs to its task and keeps its certificate
  /// until its own end, so ending right after a start that drew is safe.
  Future<EndStockAnswer> endStock(EndStockRequest request) =>
      _caller.once(TaskCertificatesContract.name, 'EndStock', request.toJson(), EndStockAnswer.fromJson);

  /// The person's own agent fills a stock of task keys for one project and one purpose. purpose is the caller's opaque
  /// text, 1 to 200 characters without control characters (else InvalidParameter, in every stock method); Porelo reads
  /// no structure from it and keeps one stock per project and purpose. release is what the keys are wanted for; one
  /// that cannot be signed in (a repository name of another shape or named twice, work too long or holding a forbidden
  /// character, no repository without wholeProject) is InvalidParameter naming release. Only the unused certified keys
  /// whose own release covers this one count, beside the keys not certified yet: a key covers it when its repositories
  /// hold each of release's, and wholeProject too when release asks it; work is not compared, and a key certified
  /// before releases covers every release. Makes keys on this machine up to count and answers in wanted those that lack
  /// a certificate, as many as count still needs; left counts the certified keys left that cover release. A higher
  /// count later adds keys, the same count adds none; until (ISO-8601 UTC) holds for the keys made by this call only,
  /// and each wanted key names its own. Certifying starts nothing. The private halves lie in the person's vault:
  /// VaultLocked while it is locked. Never over a task's endpoint or an MCP client. certifiers are the keys that may
  /// certify the project's keys, as a start's CertificateAsk gives them, once for the whole answer; empty where nobody
  /// certifies, and for the default project, which its starter's key certifies. Each certificate's key id is its key's
  /// key_id.
  Future<KeyStockAnswer> keyStock(KeyStockRequest request) =>
      _caller.once(TaskCertificatesContract.name, 'KeyStock', request.toJson(), KeyStockAnswer.fromJson);

  /// Signs one request a task's porelo-mcp sends a service its project names in the project file's signed list, so that
  /// service knows which task wrote. Served only on a task's own socket, and only while the project file's signed list
  /// names a service; any other socket answers MethodNotFound and its description lacks the call. The task is the
  /// socket's, never a parameter. service is checked first: one not shaped [a-z][a-z0-9-]*, at most 32 characters, is
  /// InvalidParameter naming service, and one the project file's signed list does not name is ServiceNotSigned. bytes
  /// is the standard base64 of the request form, at most 4096 bytes decoded, beginning with the label
  /// porelo-service-<service>-task-request-1 and a zero byte, else InvalidParameter names bytes; porelod checks the
  /// label and the size, never the fields after it. signature is the armored SSHSIG, as ssh-keygen -Y sign writes it,
  /// in the namespace porelo-service-<service>, made with the task's key and naming its certificate, read from the
  /// vault at each call; principal is task:<project>:<task>. TaskUncertified when the task has no key or certificate,
  /// its certificate names another principal, or the vault is locked; CertificateEnded when the certificate is no
  /// longer valid. Nothing is kept of the call. What the task may call of the service is not judged here, since the
  /// fields of the request form are the service's: the service asks VerifySignature when it receives the call.
  Future<SignForAnswer> signFor(SignForRequest request) =>
      _caller.once(TaskCertificatesContract.name, 'SignFor', request.toJson(), SignForAnswer.fromJson);

  /// The certified keys left in the stock, the end of each and what it is released for, read from its certificate; a
  /// key past its end is dropped and counts as missing at the next KeyStock, and one whose certificate or release does
  /// not read starts nothing and is not listed. Makes none and needs no open vault.
  Future<StockLeftAnswer> stockLeft(StockLeftRequest request) =>
      _caller.once(TaskCertificatesContract.name, 'StockLeft', request.toJson(), StockLeftAnswer.fromJson);

  /// Which of a service's operations the task may call now: those its own grant and the project file's release both
  /// allow. It is for listing alone, since the service asks VerifySignature at each call and only that answer counts.
  /// Served only on a task's own socket, and only while the project file lists a service; any other socket answers
  /// MethodNotFound and its description lacks the call. The task is the socket's, never a parameter. A service the file
  /// does not list is ServiceNotSigned; one it lists without a release grants nothing, which is an empty list. An
  /// operation without a name that is not sampling, or sampling with one, is InvalidParameter naming operations. A file
  /// or a record of the task that cannot be read is CheckImpossible (listingUnreadable), never a grant.
  Future<ToolsGrantedAnswer> toolsGranted(ToolsGrantedRequest request) =>
      _caller.once(TaskCertificatesContract.name, 'ToolsGranted', request.toJson(), ToolsGrantedAnswer.fromJson);

  /// Whose task signed a request to a service, for that service to know who wrote it: the signature verifies in the
  /// namespace porelo-service-<service>, through a certificate naming exactly one task of the project, issued by a key
  /// that certifies the project's tasks today, and valid now. service is one the project file's signed list names; it
  /// names the namespace, and a caller never gives one. bytes is the request form, its label
  /// porelo-service-<service>-task-request-1 and a zero byte first and at most 4096 bytes; signature is the SSH
  /// signature over it, not armored. Both are base64, base64url taken too. A service or project name of another shape,
  /// or a text that is no base64, answers InvalidParameter.
  ///
  /// The signature is judged first, so whoever is no task of the project learns nothing about a grant. Then the
  /// operation is judged: the task's recorded grant and the project file's release must both allow it now, else the
  /// answer is ToolNotGranted; a listed service without a release grants nothing. A call without a kind is judged as a
  /// tool. A call that names no operation is InvalidParameter naming operation, unless its kind is sampling or none.
  /// Sampling beside an operation is InvalidParameter naming operation, and none beside an operation or an access is
  /// InvalidParameter naming that member. The kind none proves who signed and says nothing about what the task may do:
  /// a service gives it only for a request it knows to be no operation, and refuses itself one it cannot name.
  ///
  /// Where the project's file is on this machine and does not list the service, the answer is ServiceNotSigned, and
  /// where a file found cannot be read it is CheckImpossible (listingUnreadable), both for every kind. Where the
  /// project's file is not on this machine, or the task's record is not or cannot be read, nothing says what was
  /// granted: an operation is CheckImpossible (listingUnreadable) too, its detail naming what is missing, never taken
  /// as granted, and the kind none is judged by the signature alone. A grant belongs to the task whose key signed:
  /// where this machine holds another key for a task of that name, that task's record is not here, and an operation is
  /// CheckImpossible in the same way. A daemon whose TaskCertificates is older than 1.2 judges no operation, so a
  /// service that names one takes its answer only from a daemon that Info gives as 1.2 or later. A name that is neither
  /// a project of the organization nor one of no organization whose file is on this machine is SignatureRefused
  /// (projectNotListed), and so is a project of no organization while nobody certifies its tasks. Where it cannot be
  /// said whether the organization names the project, the answer is CheckImpossible (listingUnreadable). Answered on
  /// the person's own socket alone.
  Future<VerifySignatureAnswer> verifySignature(VerifySignatureRequest request) =>
      _caller.once(TaskCertificatesContract.name, 'VerifySignature', request.toJson(), VerifySignatureAnswer.fromJson);
}

/// The answer of Certify.
final class CertifyAnswer {
  const CertifyAnswer();

  factory CertifyAnswer.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const CertifyAnswer();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'CertifyAnswer()';
}

/// The request of Certify.
final class CertifyRequest {
  const CertifyRequest({required this.start, this.certificate, this.refused});

  factory CertifyRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CertifyRequest(
      start: members.required('start', Members.text),
      certificate: members.optional('certificate', Members.text),
      refused: members.optional('refused', Members.text),
    );
  }

  final String start;

  final String? certificate;

  final String? refused;

  Map<String, Object?> toJson() => {'start': start, 'certificate': ?certificate, 'refused': ?refused};

  @override
  String toString() => 'CertifyRequest(start, certificate, refused)';
}

/// The answer of CertifyStock.
final class CertifyStockAnswer {
  const CertifyStockAnswer({required this.left});

  factory CertifyStockAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CertifyStockAnswer(left: members.required('left', Members.whole));
  }

  final int left;

  Map<String, Object?> toJson() => {'left': left};

  @override
  String toString() => 'CertifyStockAnswer(left)';
}

/// The request of CertifyStock.
final class CertifyStockRequest {
  const CertifyStockRequest({required this.project, required this.purpose, required this.certificates});

  factory CertifyStockRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CertifyStockRequest(
      project: members.required('project', Members.text),
      purpose: members.required('purpose', Members.text),
      certificates: members.required('certificates', Members.listOf(Members.text)),
    );
  }

  final String project;

  final String purpose;

  final List<String> certificates;

  Map<String, Object?> toJson() => {'project': project, 'purpose': purpose, 'certificates': certificates};

  @override
  String toString() => 'CertifyStockRequest(project, purpose, certificates)';
}

/// The answer of EndStock.
final class EndStockAnswer {
  const EndStockAnswer();

  factory EndStockAnswer.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const EndStockAnswer();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'EndStockAnswer()';
}

/// The request of EndStock.
final class EndStockRequest {
  const EndStockRequest({required this.project, required this.purpose});

  factory EndStockRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EndStockRequest(
      project: members.required('project', Members.text),
      purpose: members.required('purpose', Members.text),
    );
  }

  final String project;

  final String purpose;

  Map<String, Object?> toJson() => {'project': project, 'purpose': purpose};

  @override
  String toString() => 'EndStockRequest(project, purpose)';
}

/// The answer of KeyStock.
final class KeyStockAnswer {
  const KeyStockAnswer({required this.wanted, required this.left, required this.certifiers});

  factory KeyStockAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return KeyStockAnswer(
      wanted: members.required('wanted', Members.listOf(StockKey.fromJson)),
      left: members.required('left', Members.whole),
      certifiers: members.required('certifiers', Members.listOf(Members.text)),
    );
  }

  final List<StockKey> wanted;

  final int left;

  final List<String> certifiers;

  Map<String, Object?> toJson() => {
    'wanted': [for (final e1 in wanted) e1.toJson()],
    'left': left,
    'certifiers': certifiers,
  };

  @override
  String toString() => 'KeyStockAnswer(wanted, left, certifiers)';
}

/// The request of KeyStock.
final class KeyStockRequest {
  const KeyStockRequest({
    required this.project,
    required this.purpose,
    required this.count,
    required this.until,
    required this.release,
  });

  factory KeyStockRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return KeyStockRequest(
      project: members.required('project', Members.text),
      purpose: members.required('purpose', Members.text),
      count: members.required('count', Members.whole),
      until: members.required('until', Members.text),
      release: members.required('release', StockRelease.fromJson),
    );
  }

  final String project;

  final String purpose;

  final int count;

  final String until;

  final StockRelease release;

  Map<String, Object?> toJson() => {
    'project': project,
    'purpose': purpose,
    'count': count,
    'until': until,
    'release': release.toJson(),
  };

  @override
  String toString() => 'KeyStockRequest(project, purpose, count, until, release)';
}

/// The known words; a later version may add one.
abstract final class OperationKind {
  static const tool = 'tool';
  static const resource = 'resource';
  static const prompt = 'prompt';
  static const sampling = 'sampling';

  static const values = [tool, resource, prompt, sampling];
}

/// The known words; a later version may add one.
abstract final class OperationKindWord {
  static const tool = 'tool';
  static const resource = 'resource';
  static const prompt = 'prompt';
  static const sampling = 'sampling';

  static const values = [tool, resource, prompt, sampling];
}

/// The known words; a later version may add one.
abstract final class RequestKind {
  static const tool = 'tool';
  static const resource = 'resource';
  static const prompt = 'prompt';
  static const sampling = 'sampling';
  static const none = 'none';

  static const values = [tool, resource, prompt, sampling, none];
}

/// The answer of SignFor.
final class SignForAnswer {
  const SignForAnswer({required this.signature, required this.principal});

  factory SignForAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SignForAnswer(
      signature: members.required('signature', Members.text),
      principal: members.required('principal', Members.text),
    );
  }

  final String signature;

  final String principal;

  Map<String, Object?> toJson() => {'signature': signature, 'principal': principal};

  @override
  String toString() => 'SignForAnswer(signature, principal)';
}

/// The request of SignFor.
final class SignForRequest {
  const SignForRequest({required this.service, required this.bytes});

  factory SignForRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SignForRequest(
      service: members.required('service', Members.text),
      bytes: members.required('bytes', Members.text),
    );
  }

  final String service;

  final String bytes;

  Map<String, Object?> toJson() => {'service': service, 'bytes': bytes};

  @override
  String toString() => 'SignForRequest(service, bytes)';
}

/// The known words; a later version may add one.
abstract final class SignatureRefusedReason {
  static const notARequest = 'notARequest';
  static const notASignature = 'notASignature';
  static const notCertified = 'notCertified';
  static const wrongPrincipal = 'wrongPrincipal';
  static const notValidNow = 'notValidNow';
  static const certifierNotListed = 'certifierNotListed';
  static const projectNotListed = 'projectNotListed';
  static const noPersonListed = 'noPersonListed';
  static const notVerified = 'notVerified';

  static const values = [
    notARequest,
    notASignature,
    notCertified,
    wrongPrincipal,
    notValidNow,
    certifierNotListed,
    projectNotListed,
    noPersonListed,
    notVerified,
  ];
}

/// A key of a stock: the task name Porelo chose for it (ahead-<8 hex>), its principal task:<project>:<name>, its public
/// key in OpenSSH form, and the key id its certificate carries, porelo task <name> by <login>, as every certificate of
/// a task does and a host checks.
final class StockKey {
  const StockKey({required this.name, required this.principal, required this.key, required this.key_id, this.until});

  factory StockKey.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StockKey(
      name: members.required('name', Members.text),
      principal: members.required('principal', Members.text),
      key: members.required('key', Members.text),
      key_id: members.required('key_id', Members.text),
      until: members.optional('until', Members.text),
    );
  }

  final String name;

  final String principal;

  final String key;

  final String key_id;

  /// The latest end its certificate may have, ISO-8601 UTC. A key an earlier call made keeps the until of that call, so
  /// it can be earlier than the one asked for now, and CertifyStock refuses a certificate that ends later. Every daemon
  /// that serves 1.3 names it for each wanted key. Absent, the daemon is older, and whether a kept key takes the end
  /// asked for now is not known.
  final String? until;

  Map<String, Object?> toJson() => {
    'name': name,
    'principal': principal,
    'key': key,
    'key_id': key_id,
    'until': ?until,
  };

  @override
  String toString() => 'StockKey(name, principal, key, key_id, until)';
}

/// The answer of StockLeft.
final class StockLeftAnswer {
  const StockLeftAnswer({required this.left});

  factory StockLeftAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StockLeftAnswer(left: members.required('left', Members.listOf(StockLeftKey.fromJson)));
  }

  final List<StockLeftKey> left;

  Map<String, Object?> toJson() => {
    'left': [for (final e1 in left) e1.toJson()],
  };

  @override
  String toString() => 'StockLeftAnswer(left)';
}

/// A certified key left in a stock, by the task name it will give, the end of its certificate, ISO-8601 UTC, and the
/// release its certificate carries, absent for a key certified before releases, which starts a task in any repository
/// of the project until it ends.
final class StockLeftKey {
  const StockLeftKey({required this.name, required this.until, this.release});

  factory StockLeftKey.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StockLeftKey(
      name: members.required('name', Members.text),
      until: members.required('until', Members.text),
      release: members.optional('release', StockRelease.fromJson),
    );
  }

  final String name;

  final String until;

  final StockRelease? release;

  Map<String, Object?> toJson() => {'name': name, 'until': until, 'release': ?release?.toJson()};

  @override
  String toString() => 'StockLeftKey(name, until, release)';
}

/// The request of StockLeft.
final class StockLeftRequest {
  const StockLeftRequest({required this.project, required this.purpose});

  factory StockLeftRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StockLeftRequest(
      project: members.required('project', Members.text),
      purpose: members.required('purpose', Members.text),
    );
  }

  final String project;

  final String purpose;

  Map<String, Object?> toJson() => {'project': project, 'purpose': purpose};

  @override
  String toString() => 'StockLeftRequest(project, purpose)';
}

/// What the keys of one KeyStock call are released for, signed into each key's certificate as its release@porelo
/// extension. work is what is started, in the words the person read, such as plan "Round 13", at most 300 characters
/// and no control, format or separator character, or empty; Porelo shows it and never compares it. repositories are the
/// keys the project file gives the repositories its tasks may work on, compared exactly, none twice; a repository
/// renamed later is no longer covered. wholeProject lets the released tasks also read every repository of the project;
/// it never lets a task work on a repository outside repositories. repositories may be empty only with wholeProject.
final class StockRelease {
  const StockRelease({required this.work, required this.repositories, required this.wholeProject});

  factory StockRelease.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StockRelease(
      work: members.required('work', Members.text),
      repositories: members.required('repositories', Members.listOf(Members.text)),
      wholeProject: members.required('wholeProject', Members.flag),
    );
  }

  final String work;

  final List<String> repositories;

  final bool wholeProject;

  Map<String, Object?> toJson() => {'work': work, 'repositories': repositories, 'wholeProject': wholeProject};

  @override
  String toString() => 'StockRelease(work, repositories, wholeProject)';
}

/// One operation of a service.
final class ToolOperation {
  const ToolOperation({this.name, required this.kind, this.access});

  factory ToolOperation.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ToolOperation(
      name: members.optional('name', Members.text),
      kind: members.required('kind', Members.text),
      access: members.optional('access', Members.text),
    );
  }

  /// The service's name for it; absent for sampling alone.
  final String? name;

  /// One of [OperationKind], or a word this code does not know.
  final String kind;

  /// What the service says it does; absent when it does not say, and then no grant by access covers it.
  ///
  /// One of [ToolAccess], or a word this code does not know.
  final String? access;

  Map<String, Object?> toJson() => {'name': ?name, 'kind': kind, 'access': ?access};

  @override
  String toString() => 'ToolOperation(name, kind, access)';
}

/// The answer of ToolsGranted.
final class ToolsGrantedAnswer {
  const ToolsGrantedAnswer({required this.granted});

  factory ToolsGrantedAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ToolsGrantedAnswer(granted: members.required('granted', Members.listOf(ToolOperation.fromJson)));
  }

  /// Those of the operations asked that the task may call now, as they were asked, in their order.
  final List<ToolOperation> granted;

  Map<String, Object?> toJson() => {
    'granted': [for (final e1 in granted) e1.toJson()],
  };

  @override
  String toString() => 'ToolsGrantedAnswer(granted)';
}

/// The request of ToolsGranted.
final class ToolsGrantedRequest {
  const ToolsGrantedRequest({required this.service, required this.operations});

  factory ToolsGrantedRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ToolsGrantedRequest(
      service: members.required('service', Members.text),
      operations: members.required('operations', Members.listOf(ToolOperation.fromJson)),
    );
  }

  final String service;

  /// The operations asked about, in any order.
  final List<ToolOperation> operations;

  Map<String, Object?> toJson() => {
    'service': service,
    'operations': [for (final e1 in operations) e1.toJson()],
  };

  @override
  String toString() => 'ToolsGrantedRequest(service, operations)';
}

/// The answer of VerifySignature.
final class VerifySignatureAnswer {
  const VerifySignatureAnswer({required this.principal, required this.project, required this.task});

  factory VerifySignatureAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return VerifySignatureAnswer(
      principal: members.required('principal', Members.text),
      project: members.required('project', Members.text),
      task: members.required('task', Members.text),
    );
  }

  /// task:<project>:<task>, the certificate's one principal.
  final String principal;

  final String project;

  /// The task's name within the project.
  final String task;

  Map<String, Object?> toJson() => {'principal': principal, 'project': project, 'task': task};

  @override
  String toString() => 'VerifySignatureAnswer(principal, project, task)';
}

/// The request of VerifySignature.
final class VerifySignatureRequest {
  const VerifySignatureRequest({
    required this.service,
    required this.project,
    required this.bytes,
    required this.signature,
    this.operation,
    this.kind,
    this.access,
  });

  factory VerifySignatureRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return VerifySignatureRequest(
      service: members.required('service', Members.text),
      project: members.required('project', Members.text),
      bytes: members.required('bytes', Members.text),
      signature: members.required('signature', Members.text),
      operation: members.optional('operation', Members.text),
      kind: members.optional('kind', Members.text),
      access: members.optional('access', Members.text),
    );
  }

  final String service;

  final String project;

  final String bytes;

  final String signature;

  /// The service's own name for the operation the request asks for. Required but for the kinds sampling and none.
  final String? operation;

  /// Absent means tool. none is a request that is no operation, such as reading the service's own description.
  ///
  /// One of [RequestKind], or a word this code does not know.
  final String? kind;

  /// What the service says the operation does; absent when it does not say, and then no grant by access covers it.
  ///
  /// One of [ToolAccess], or a word this code does not know.
  final String? access;

  Map<String, Object?> toJson() => {
    'service': service,
    'project': project,
    'bytes': bytes,
    'signature': signature,
    'operation': ?operation,
    'kind': ?kind,
    'access': ?access,
  };

  @override
  String toString() => 'VerifySignatureRequest(service, project, bytes, signature, operation, kind, access)';
}
