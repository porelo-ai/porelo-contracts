/// The contract Messaging 1.3.
///
/// The conversations of a project, and the messages held for a person.
library;

import 'package:porelo_contracts_wire/wire.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart' show CheckImpossibleReason, HostKey, PlaceUnreadableReason;

/// The contract's name, version, calls and errors.
abstract final class MessagingContract {
  static const name = 'Messaging';
  static const major = 1, minor = 3;

  static const calls = [
    ContractCall('Held', '/Messaging/Held'),
    ContractCall('JoinMessages', '/Messaging/JoinMessages'),
    ContractCall('MessageKey', '/Messaging/MessageKey'),
    ContractCall('MessageMembers', '/Messaging/MessageMembers'),
    ContractCall('Moderate', '/Messaging/Moderate'),
    ContractCall('Peers', '/Messaging/Peers'),
    ContractCall('ReadHeld', '/Messaging/ReadHeld'),
    ContractCall('Release', '/Messaging/Release'),
    ContractCall('RoomMembers', '/Messaging/RoomMembers'),
    ContractCall('RoomMembersPage', '/Messaging/RoomMembersPage'),
    ContractCall('Say', '/Messaging/Say'),
    ContractCall('Talk', '/Messaging/Talk', streams: Streams.only),
    ContractCall('Tell', '/Messaging/Tell'),
  ];

  static const errors = [
    ListedError('CheckImpossible', 503),
    ListedError('ConversationRefused', 403),
    ListedError('EcosystemsNotListed', 500),
    ListedError('Failed', 500),
    ListedError('FileNameRefused', 422),
    ListedError('FirstStartRefused', 403),
    ListedError('HomeserverUnreachable', 503),
    ListedError('InvalidParameter', 422),
    ListedError('MemberExists', 409),
    ListedError('MethodNotFound', 404),
    ListedError('NoConversation', 404),
    ListedError('NoPullRequest', 404),
    ListedError('NoRoom', 404),
    ListedError('NoSuchDestination', 404),
    ListedError('NoSuchLog', 404),
    ListedError('NoSuchPeer', 404),
    ListedError('NoSuchProject', 404),
    ListedError('NoSuchPullRequest', 404),
    ListedError('NoSuchTask', 404),
    ListedError('NoTransport', 404),
    ListedError('NotAPicture', 422),
    ListedError('NotAllowed', 403),
    ListedError('NotItsOwn', 403),
    ListedError('NotTheTasksPush', 403),
    ListedError('PictureTooLarge', 422),
    ListedError('PlaceUnreadable', 503),
    ListedError('ProjectNotItsOwn', 403),
    ListedError('ProjectRequired', 422),
    ListedError('RoomMembersReadingGone', 404),
    ListedError('StreamRequired', 422),
    ListedError('UnknownForge', 404),
    ListedError('UnknownHostKey', 409),
    ListedError('UpstreamUnreadable', 503),
    ListedError('VaultLocked', 503),
  ];
}

/// Calls Messaging. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class MessagingClient {
  MessagingClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// Every message a person may be asked to decide about, as it stands now - for an interface that starts after a
  /// message was held, which the live stream alone would show as "nothing needs you".
  ///
  /// Found exactly as ReadHeld and Release find a message, so the list, the reading and the decision cannot disagree.
  /// Without what the messages say: reading one is a person's deliberate act, through ReadHeld. held, refused-by-filter
  /// and refused-by-porelo wait for a decision; refused-by-person and unchecked are listed because they are still
  /// there, and neither can be sent.
  Future<HeldAnswer> held(HeldRequest request) =>
      _caller.once(MessagingContract.name, 'Held', request.toJson(), HeldAnswer.fromJson);

  /// Lets a person into one conversation of a project with an account made for them; a person who has joined already is
  /// MemberExists. Answered once: the login is in this reply and nowhere else, never kept.
  ///
  /// 'login' is built from the transport's answer: homeserver, user and room, and port when the homeserver is on this
  /// machine's loopback - a client elsewhere then forwards that port (ssh -L port:127.0.0.1:port) before its client
  /// reaches the server. 'shown' is what a terminal prints, and the only place a password appears.
  Future<JoinMessagesAnswer> joinMessages(JoinMessagesRequest request) =>
      _caller.once(MessagingContract.name, 'JoinMessages', request.toJson(), JoinMessagesAnswer.fromJson);

  /// This machine's message key, for an interface that writes its machine-signers line into a project itself. It signs
  /// no message any more: a task signs with its own certified key, and nothing reads machine-signers.
  Future<MessageKeyAnswer> messageKey(MessageKeyRequest request) =>
      _caller.once(MessagingContract.name, 'MessageKey', request.toJson(), MessageKeyAnswer.fromJson);

  /// Who has joined one conversation of a project, by the name join was given.
  Future<MessageMembersAnswer> messageMembers(MessageMembersRequest request) =>
      _caller.once(MessagingContract.name, 'MessageMembers', request.toJson(), MessageMembersAnswer.fromJson);

  /// Holds a peer or releases it, in one conversation of the project: for every task of it, including tasks started
  /// later, and for no task of another conversation.
  ///
  /// A mode is not set here: the project's project.yml sets it once, for every task, and a 'mode' given here fails with
  /// a message that says where.
  Future<ModerateAnswer> moderate(ModerateRequest request) =>
      _caller.once(MessagingContract.name, 'Moderate', request.toJson(), ModerateAnswer.fromJson);

  /// The peers this task may address, and what a person decided about each: the project file's, and the project's other
  /// running tasks when it has a conversation (address '<transport>:', trust vouched).
  ///
  /// Two things at once because they are read together: the project says who may be addressed, and the mailbox says
  /// whether anything currently goes there. An interface that showed only the first would show a peer as available
  /// while every message to it waits.
  Future<PeersAnswer> peers(PeersRequest request) =>
      _caller.once(MessagingContract.name, 'Peers', request.toJson(), PeersAnswer.fromJson);

  /// Reads one message a person is asked to decide about, in full, so they decide about what it says rather than
  /// releasing it unread: a held one, one the filter refused, or one it could not check.
  ///
  /// Looked up exactly as Release looks it up. A refused message holds what was refused, secrets included, and is shown
  /// to the person asking - at the operator's word, so a person can still decide to deliver it. It is never in the
  /// stream or the record, which stay without content.
  Future<ReadHeldAnswer> readHeld(ReadHeldRequest request) =>
      _caller.once(MessagingContract.name, 'ReadHeld', request.toJson(), ReadHeldAnswer.fromJson);

  /// Releases one held message, or refuses it for good - or, for one the filter refused, delivers it after all, or
  /// keeps it refused as a person's decision.
  ///
  /// Released or refused, never edited: what the record shows a task said has to be what the task said. A refused
  /// message delivered after all goes straight to its transport, never through the filter's accepted directory, and the
  /// record says it went despite the filter. An external peer's own filter checks it again. What a person refused for
  /// good, and what the filter could not check, is never sent.
  Future<ReleaseAnswer> release(ReleaseRequest request) =>
      _caller.once(MessagingContract.name, 'Release', request.toJson(), ReleaseAnswer.fromJson);

  /// Reads the room of one conversation through its transport without setting it up or changing membership. An existing
  /// empty room returns members: []; no configured or set-up room is NoRoom. NoTransport means no installed transport
  /// offers members. HomeserverUnreachable is exit 75; missing settings or secrets (78) and malformed answers (76) are
  /// ConversationRefused. This operator-facing query is never offered through a task's MCP socket. A transport's answer
  /// may hold 16 MiB, a reply one of 8 MiB: when the members do not fit, members holds the first of them, paged says
  /// how many there are, and RoomMembersPage gives the rest of this same reading. Absent when every member is here.
  Future<RoomMembersAnswer> roomMembers(RoomMembersRequest request) =>
      _caller.once(MessagingContract.name, 'RoomMembers', request.toJson(), RoomMembersAnswer.fromJson);

  /// The rest of a RoomMembers reading that did not fit its reply, page by page: putting the pages after the first
  /// reply gives the members whole, in their order, each once. Each page fits one message. Never offered through a
  /// task's MCP socket, as RoomMembers is not.
  Future<RoomMembersPageAnswer> roomMembersPage(RoomMembersPageRequest request) =>
      _caller.once(MessagingContract.name, 'RoomMembersPage', request.toJson(), RoomMembersPageAnswer.fromJson);

  /// Writes a person's own message into a conversation.
  ///
  /// It lands in the outbox and goes out through the filter like any other message: a person is not a reason to skip
  /// the check. What differs is the role, which says a person wrote it.
  ///
  /// NoSuchPeer when the project has no conversation and no peer of that name - nothing would carry it.
  Future<SayAnswer> say(SayRequest request) =>
      _caller.once(MessagingContract.name, 'Say', request.toJson(), SayAnswer.fromJson);

  /// Every mailbox on this machine, as it moves. Streaming only, as Prompts is.
  ///
  /// The events come from each task's record, which is written as things happen. There is no second copy of the
  /// conversation to disagree with it, and an entry never carries what a message said - a stream that quoted refused
  /// messages would be a second copy of exactly what was refused.
  ///
  /// Live only: it says what happens from the moment a client listens, and replays nothing. What is already waiting for
  /// a person when a client starts is Held.
  Stream<TalkAnswer> talkStream(TalkRequest request) =>
      _caller.stream(MessagingContract.name, 'Talk', request.toJson(), TalkAnswer.fromJson);

  /// Puts a person's own words straight into a task's inbox, where its agent reads - to the task itself, where Say
  /// speaks for a person to a peer. It carries role ROLE_USER and metadata from "person"; it never leaves the machine,
  /// so it is neither signed nor filtered.
  Future<TellAnswer> tell(TellRequest request) =>
      _caller.once(MessagingContract.name, 'Tell', request.toJson(), TellAnswer.fromJson);
}

/// The answer of Held.
final class HeldAnswer {
  const HeldAnswer({required this.messages});

  factory HeldAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldAnswer(messages: members.required('messages', Members.listOf(HeldMessage.fromJson)));
  }

  final List<HeldMessage> messages;

  Map<String, Object?> toJson() => {
    'messages': [for (final e1 in messages) e1.toJson()],
  };

  @override
  String toString() => 'HeldAnswer(messages)';
}

/// The known words; a later version may add one.
abstract final class HeldCause {
  static const filter = 'filter';
  static const everyMessage = 'every-message';
  static const outside = 'outside';

  static const values = [filter, everyMessage, outside];
}

/// One explanation why a message waits. A reader shows the texts as they stand and words none of its own; a summary
/// that several of them share it shows once.
final class HeldExplanation {
  const HeldExplanation({required this.ruleId, required this.summary, required this.reason});

  factory HeldExplanation.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldExplanation(
      ruleId: members.required('ruleId', Members.text),
      summary: members.required('summary', Members.text),
      reason: members.required('reason', Members.text),
    );
  }

  /// The filter's rule, as Finding.ruleId of the contract Filter; "" for an explanation of Porelo's.
  final String ruleId;

  /// One short sentence, never with a part of the message: the finding's own summary, unchanged, or Porelo's.
  final String summary;

  /// The explanation in full: the finding's own reason, unchanged, or Porelo's.
  final String reason;

  Map<String, Object?> toJson() => {'ruleId': ruleId, 'summary': summary, 'reason': reason};

  @override
  String toString() => 'HeldExplanation(ruleId, summary, reason)';
}

/// One message a person may be asked to decide about.
final class HeldMessage {
  const HeldMessage({
    required this.task,
    required this.standing,
    required this.message,
    required this.id,
    required this.role,
    required this.peer,
    required this.kind,
    required this.at,
    required this.reason,
    required this.cause,
    required this.explanations,
    required this.direction,
    this.mark,
    this.runtime,
    this.lacks,
    this.weaker,
  });

  factory HeldMessage.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldMessage(
      task: members.required('task', Members.text),
      standing: members.required('standing', Members.text),
      message: members.required('message', Members.text),
      id: members.required('id', Members.text),
      role: members.required('role', Members.text),
      peer: members.required('peer', Members.text),
      kind: members.required('kind', Members.text),
      at: members.required('at', Members.text),
      reason: members.required('reason', Members.text),
      cause: members.required('cause', Members.text),
      explanations: members.required('explanations', Members.listOf(HeldExplanation.fromJson)),
      direction: members.required('direction', Members.text),
      mark: members.optional('mark', Members.text),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
      weaker: members.optional('weaker', Members.flag),
    );
  }

  /// Container name of the task whose mailbox holds it.
  final String task;

  /// held, refused-by-filter, refused-by-porelo, refused-by-person or unchecked.
  final String standing;

  /// The file, as ReadHeld and Release take it.
  final String message;

  /// The message id, or "" when none could be read.
  final String id;

  /// ROLE_USER when a person wrote it, ROLE_AGENT when a task did, or "".
  final String role;

  /// The peer it was going to or came from, or "".
  final String peer;

  /// question, answer, status, review-request or handover, or "".
  final String kind;

  /// When this host first recorded it, RFC 3339, or "".
  final String at;

  /// Why it is held; where the cause is filter, the filter's whole answer, unchanged, while it is still there.
  final String reason;

  /// What holds it, or "".
  ///
  /// One of [HeldCause], or a word this code does not know.
  final String cause;

  /// Why it waits, for a person. Where the cause is filter, one for each finding of the filter's that has a summary, in
  /// the order found, the same ruleId and summary once; the others, as for a known test value, stand only in the
  /// reason. Where no finding has one or the filter's answer is no longer there, a single one of Porelo's says so. For
  /// any other cause it is a single one of Porelo's. Empty only when the message waits for nobody or was not found.
  final List<HeldExplanation> explanations;

  /// "out" when this task was sending it, "in" when it was reaching this task - an external peer's message is held on
  /// its way in, before any agent sees it. "" for a message held before the record kept directions.
  final String direction;

  /// This machine's verdict on its sender when it held it, as TalkEvent.mark: "unsigned", "unverified" or "". Shown
  /// with the release action; never read from the message. Absent from a daemon before this field. An open set: today
  /// "unsigned", "unverified" or "". A reader shows a value it does not know as given, never as trusted.
  final String? mark;

  /// As Task.runtime of TaskControl, for the sending task, from this machine's own record of it, never from the
  /// message, as it stood when this host first recorded the message. Absent for a sender that is no task of this
  /// machine, and where nothing was recorded.
  final String? runtime;

  /// As Task.lacks of TaskControl, for the sending task, as runtime. Empty, it lacked none; absent, nothing is known
  /// here.
  final List<String>? lacks;

  /// Whether the sending task counts as weaker, as Task.weaker of TaskControl says, from the same record, as it stood
  /// when this host first recorded the message. True where that record does not say its runtime or what it lacks.
  /// Absent for a sender that is no task of this machine: not known here.
  final bool? weaker;

  Map<String, Object?> toJson() => {
    'task': task,
    'standing': standing,
    'message': message,
    'id': id,
    'role': role,
    'peer': peer,
    'kind': kind,
    'at': at,
    'reason': reason,
    'cause': cause,
    'explanations': [for (final e1 in explanations) e1.toJson()],
    'direction': direction,
    'mark': ?mark,
    'runtime': ?runtime,
    'lacks': ?lacks,
    'weaker': ?weaker,
  };

  @override
  String toString() =>
      'HeldMessage(task, standing, message, id, role, peer, kind, at, reason, cause, explanations, direction, mark, runtime, lacks, weaker)';
}

/// The request of Held.
final class HeldRequest {
  const HeldRequest({this.task});

  factory HeldRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldRequest(task: members.optional('task', Members.text));
  }

  /// Container name of one task, or absent for every task on this machine.
  final String? task;

  Map<String, Object?> toJson() => {'task': ?task};

  @override
  String toString() => 'HeldRequest(task)';
}

/// The answer of JoinMessages.
final class JoinMessagesAnswer {
  const JoinMessagesAnswer({required this.transport, required this.login, required this.shown});

  factory JoinMessagesAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return JoinMessagesAnswer(
      transport: members.required('transport', Members.text),
      login: members.required('login', Members.mapOf(Members.text)),
      shown: members.required('shown', Members.text),
    );
  }

  final String transport;

  final Map<String, String> login;

  final String shown;

  Map<String, Object?> toJson() => {'transport': transport, 'login': login, 'shown': shown};

  @override
  String toString() => 'JoinMessagesAnswer(transport, login, shown)';
}

/// The request of JoinMessages.
final class JoinMessagesRequest {
  const JoinMessagesRequest({required this.project, required this.conversation, required this.person});

  factory JoinMessagesRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return JoinMessagesRequest(
      project: members.required('project', Members.text),
      conversation: members.required('conversation', Members.text),
      person: members.required('person', Members.text),
    );
  }

  final String project;

  /// The conversation, as the starts of its tasks named it.
  final String conversation;

  /// Whom the account is for, as MessageMembers lists them.
  final String person;

  Map<String, Object?> toJson() => {'project': project, 'conversation': conversation, 'person': person};

  @override
  String toString() => 'JoinMessagesRequest(project, conversation, person)';
}

/// The answer of MessageKey.
final class MessageKeyAnswer {
  const MessageKeyAnswer({required this.principal, required this.key, required this.line, required this.fingerprint});

  factory MessageKeyAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MessageKeyAnswer(
      principal: members.required('principal', Members.text),
      key: members.required('key', Members.text),
      line: members.required('line', Members.text),
      fingerprint: members.required('fingerprint', Members.text),
    );
  }

  final String principal;

  final String key;

  final String line;

  final String fingerprint;

  Map<String, Object?> toJson() => {'principal': principal, 'key': key, 'line': line, 'fingerprint': fingerprint};

  @override
  String toString() => 'MessageKeyAnswer(principal, key, line, fingerprint)';
}

/// The request of MessageKey.
final class MessageKeyRequest {
  const MessageKeyRequest();

  factory MessageKeyRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const MessageKeyRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'MessageKeyRequest()';
}

/// Someone who has joined a conversation of a project.
final class MessageMember {
  const MessageMember({required this.person, required this.user});

  factory MessageMember.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MessageMember(
      person: members.required('person', Members.text),
      user: members.required('user', Members.text),
    );
  }

  /// The name join was given.
  final String person;

  /// The account the transport made for them.
  final String user;

  Map<String, Object?> toJson() => {'person': person, 'user': user};

  @override
  String toString() => 'MessageMember(person, user)';
}

/// The answer of MessageMembers.
final class MessageMembersAnswer {
  const MessageMembersAnswer({required this.members});

  factory MessageMembersAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MessageMembersAnswer(members: members.required('members', Members.listOf(MessageMember.fromJson)));
  }

  final List<MessageMember> members;

  Map<String, Object?> toJson() => {
    'members': [for (final e1 in members) e1.toJson()],
  };

  @override
  String toString() => 'MessageMembersAnswer(members)';
}

/// The request of MessageMembers.
final class MessageMembersRequest {
  const MessageMembersRequest({required this.project, required this.conversation});

  factory MessageMembersRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MessageMembersRequest(
      project: members.required('project', Members.text),
      conversation: members.required('conversation', Members.text),
    );
  }

  final String project;

  /// The conversation, as the starts of its tasks named it.
  final String conversation;

  Map<String, Object?> toJson() => {'project': project, 'conversation': conversation};

  @override
  String toString() => 'MessageMembersRequest(project, conversation)';
}

/// The answer of Moderate.
final class ModerateAnswer {
  const ModerateAnswer({required this.name, required this.mode, required this.held});

  factory ModerateAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ModerateAnswer(
      name: members.required('name', Members.text),
      mode: members.required('mode', Members.text),
      held: members.required('held', Members.flag),
    );
  }

  final String name;

  final String mode;

  final bool held;

  Map<String, Object?> toJson() => {'name': name, 'mode': mode, 'held': held};

  @override
  String toString() => 'ModerateAnswer(name, mode, held)';
}

/// The request of Moderate.
final class ModerateRequest {
  const ModerateRequest({this.task, required this.project, required this.name, this.held, this.mode});

  factory ModerateRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ModerateRequest(
      task: members.optional('task', Members.text),
      project: members.required('project', Members.text),
      name: members.required('name', Members.text),
      held: members.optional('held', Members.flag),
      mode: members.optional('mode', Members.text),
    );
  }

  /// A task of the conversation the decision is for. Absent, it is for the project's tasks that take part in no
  /// conversation.
  final String? task;

  /// The project's name, as the other project methods take it. Its verified project.yml decides whether unread work may
  /// leave.
  final String project;

  /// The peer to decide about.
  final String name;

  /// Whether to hold everything for it, or absent to leave that as it is.
  final bool? held;

  /// Refused when given: a mode is set in project.yml. Accepted so an older client is told why.
  final String? mode;

  Map<String, Object?> toJson() => {'task': ?task, 'project': project, 'name': name, 'held': ?held, 'mode': ?mode};

  @override
  String toString() => 'ModerateRequest(task, project, name, held, mode)';
}

/// The known words; a later version may add one.
abstract final class NotDeliverable {
  static const notInConversation = 'NOT_IN_CONVERSATION';
  static const refusedBefore = 'REFUSED_BEFORE';
  static const unchecked = 'UNCHECKED';
  static const noAddressee = 'NO_ADDRESSEE';
  static const peerNotAllowed = 'PEER_NOT_ALLOWED';
  static const signatureMissing = 'SIGNATURE_MISSING';

  static const values = [notInConversation, refusedBefore, unchecked, noAddressee, peerNotAllowed, signatureMissing];
}

/// The answer of Peers.
final class PeersAnswer {
  const PeersAnswer({required this.peers});

  factory PeersAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PeersAnswer(peers: members.required('peers', Members.listOf(TalkPeer.fromJson)));
  }

  final List<TalkPeer> peers;

  Map<String, Object?> toJson() => {
    'peers': [for (final e1 in peers) e1.toJson()],
  };

  @override
  String toString() => 'PeersAnswer(peers)';
}

/// The request of Peers.
final class PeersRequest {
  const PeersRequest({required this.task, required this.project});

  factory PeersRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PeersRequest(
      task: members.required('task', Members.text),
      project: members.required('project', Members.text),
    );
  }

  /// Container name of the task.
  final String task;

  /// The project's name, as the other project methods take it. Its verified project.yml is where the peers are
  /// declared. It must be the task's own project, whose decisions each peer is answered with; another is refused as
  /// InvalidParameter naming project.
  final String project;

  Map<String, Object?> toJson() => {'task': task, 'project': project};

  @override
  String toString() => 'PeersRequest(task, project)';
}

/// The answer of ReadHeld.
final class ReadHeldAnswer {
  const ReadHeldAnswer({
    required this.outcome,
    required this.standing,
    required this.message,
    required this.id,
    required this.role,
    required this.peer,
    required this.kind,
    required this.at,
    required this.text,
    required this.reason,
    required this.cause,
    required this.explanations,
    required this.direction,
    this.mark,
  });

  factory ReadHeldAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReadHeldAnswer(
      outcome: members.required('outcome', Members.text),
      standing: members.required('standing', Members.text),
      message: members.required('message', Members.text),
      id: members.required('id', Members.text),
      role: members.required('role', Members.text),
      peer: members.required('peer', Members.text),
      kind: members.required('kind', Members.text),
      at: members.required('at', Members.text),
      text: members.required('text', Members.listOf(Members.text)),
      reason: members.required('reason', Members.text),
      cause: members.required('cause', Members.text),
      explanations: members.required('explanations', Members.listOf(HeldExplanation.fromJson)),
      direction: members.required('direction', Members.text),
      mark: members.optional('mark', Members.text),
    );
  }

  /// FOUND, NO_SUCH_MESSAGE or AMBIGUOUS.
  final String outcome;

  /// held, refused-by-filter, refused-by-porelo, refused-by-person or unchecked, or "". What Release can do with it
  /// follows from this: held, refused-by-filter and refused-by-porelo can be sent, the other two never.
  final String standing;

  /// The file, or "".
  final String message;

  /// The message id, or "".
  final String id;

  /// ROLE_USER when a person wrote it, ROLE_AGENT when a task did, or "".
  final String role;

  /// The peer it was going to or came from, or "".
  final String peer;

  /// question, answer, status, review-request or handover, or "".
  final String kind;

  /// When this host first recorded it, RFC 3339, or "".
  final String at;

  /// Its parts, in order, exactly as written: render them as text and never interpret them - no markup, no link
  /// resolved, nothing fetched. A part that is not text is named by its media type.
  final List<String> text;

  /// Why it is held; where the cause is filter, the filter's whole answer, unchanged, while it is still there.
  final String reason;

  /// What holds it, or "".
  ///
  /// One of [HeldCause], or a word this code does not know.
  final String cause;

  /// Why it waits, for a person. Where the cause is filter, one for each finding of the filter's that has a summary, in
  /// the order found, the same ruleId and summary once; the others, as for a known test value, stand only in the
  /// reason. Where no finding has one or the filter's answer is no longer there, a single one of Porelo's says so. For
  /// any other cause it is a single one of Porelo's. Empty only when the message waits for nobody or was not found.
  final List<HeldExplanation> explanations;

  /// "out" when this task was sending it, "in" when it was reaching this task - an external peer's message is held on
  /// its way in, before any agent sees it. "" for a message held before the record kept directions.
  final String direction;

  /// This machine's verdict on its sender when it held it, as TalkEvent.mark: "unsigned", "unverified" or "". Shown
  /// with the release action; never read from the message. Absent from a daemon before this field. An open set: today
  /// "unsigned", "unverified" or "". A reader shows a value it does not know as given, never as trusted.
  final String? mark;

  Map<String, Object?> toJson() => {
    'outcome': outcome,
    'standing': standing,
    'message': message,
    'id': id,
    'role': role,
    'peer': peer,
    'kind': kind,
    'at': at,
    'text': text,
    'reason': reason,
    'cause': cause,
    'explanations': [for (final e1 in explanations) e1.toJson()],
    'direction': direction,
    'mark': ?mark,
  };

  @override
  String toString() =>
      'ReadHeldAnswer(outcome, standing, message, id, role, peer, kind, at, text, reason, cause, explanations, direction, mark)';
}

/// The request of ReadHeld.
final class ReadHeldRequest {
  const ReadHeldRequest({required this.task, required this.id});

  factory ReadHeldRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReadHeldRequest(task: members.required('task', Members.text), id: members.required('id', Members.text));
  }

  /// Container name of the task.
  final String task;

  /// Message id or file name, as Talk, Release and 'porelo talk held' take it.
  final String id;

  Map<String, Object?> toJson() => {'task': task, 'id': id};

  @override
  String toString() => 'ReadHeldRequest(task, id)';
}

/// The answer of Release.
final class ReleaseAnswer {
  const ReleaseAnswer({
    required this.outcome,
    required this.message,
    required this.id,
    required this.detail,
    this.code,
  });

  factory ReleaseAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReleaseAnswer(
      outcome: members.required('outcome', Members.text),
      message: members.required('message', Members.text),
      id: members.required('id', Members.text),
      detail: members.required('detail', Members.text),
      code: members.optional('code', Members.text),
    );
  }

  /// RELEASED, REFUSED, DELIVERED_DESPITE_FILTER, NOT_DELIVERABLE, NO_SUCH_MESSAGE or AMBIGUOUS.
  final String outcome;

  /// The file it acted on, or "".
  final String message;

  /// The message id, or "".
  final String id;

  /// Why, in a sentence a person reads: for NOT_DELIVERABLE, and for a message held on its way in that RELEASED gave to
  /// this task. "" otherwise. Not a contract; code is.
  final String detail;

  /// Which case, for NOT_DELIVERABLE only; absent for every other outcome.
  ///
  /// One of [NotDeliverable], or a word this code does not know.
  final String? code;

  Map<String, Object?> toJson() => {'outcome': outcome, 'message': message, 'id': id, 'detail': detail, 'code': ?code};

  @override
  String toString() => 'ReleaseAnswer(outcome, message, id, detail, code)';
}

/// The request of Release.
final class ReleaseRequest {
  const ReleaseRequest({required this.task, required this.id, this.refuse, this.reason});

  factory ReleaseRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReleaseRequest(
      task: members.required('task', Members.text),
      id: members.required('id', Members.text),
      refuse: members.optional('refuse', Members.flag),
      reason: members.optional('reason', Members.text),
    );
  }

  /// Container name of the task.
  final String task;

  /// Message id or file name, as Talk and 'porelo talk held' show it.
  final String id;

  /// Whether to refuse it for good. The sender is told.
  final bool? refuse;

  /// With refuse: why, in the person's words. The sender is told them with the refusal.
  final String? reason;

  Map<String, Object?> toJson() => {'task': task, 'id': id, 'refuse': ?refuse, 'reason': ?reason};

  @override
  String toString() => 'ReleaseRequest(task, id, refuse, reason)';
}

/// Transport claims for display, never authority to deliver a message or act on a task.
final class RoomMember {
  const RoomMember({required this.id, required this.shown, required this.state, required this.kind, this.task});

  factory RoomMember.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RoomMember(
      id: members.required('id', Members.text),
      shown: members.required('shown', Members.text),
      state: members.required('state', Members.text),
      kind: members.required('kind', Members.text),
      task: members.optional('task', Members.text),
    );
  }

  /// The account's id in the room.
  final String id;

  /// The name the room shows for it.
  final String shown;

  /// join or invite.
  final String state;

  /// task, person, helper or other. An other member is never taken as a task.
  final String kind;

  /// Present only for a task recorded on this machine as belonging to the requested project. Only this account's own
  /// task members are included.
  final String? task;

  Map<String, Object?> toJson() => {'id': id, 'shown': shown, 'state': state, 'kind': kind, 'task': ?task};

  @override
  String toString() => 'RoomMember(id, shown, state, kind, task)';
}

/// The answer of RoomMembers.
final class RoomMembersAnswer {
  const RoomMembersAnswer({required this.room, required this.members, this.paged});

  factory RoomMembersAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RoomMembersAnswer(
      room: members.required('room', Members.text),
      members: members.required('members', Members.listOf(RoomMember.fromJson)),
      paged: members.optional('paged', RoomMembersPaged.fromJson),
    );
  }

  final String room;

  final List<RoomMember> members;

  final RoomMembersPaged? paged;

  Map<String, Object?> toJson() => {
    'room': room,
    'members': [for (final e1 in members) e1.toJson()],
    'paged': ?paged?.toJson(),
  };

  @override
  String toString() => 'RoomMembersAnswer(room, members, paged)';
}

/// The answer of RoomMembersPage.
final class RoomMembersPageAnswer {
  const RoomMembersPageAnswer({required this.members, this.next});

  factory RoomMembersPageAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RoomMembersPageAnswer(
      members: members.required('members', Members.listOf(RoomMember.fromJson)),
      next: members.optional('next', Members.whole),
    );
  }

  final List<RoomMember> members;

  /// Where the next page starts; absent when this page ends the reading.
  final int? next;

  Map<String, Object?> toJson() => {
    'members': [for (final e1 in members) e1.toJson()],
    'next': ?next,
  };

  @override
  String toString() => 'RoomMembersPageAnswer(members, next)';
}

/// The request of RoomMembersPage.
final class RoomMembersPageRequest {
  const RoomMembersPageRequest({required this.project, required this.reading, required this.from});

  factory RoomMembersPageRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RoomMembersPageRequest(
      project: members.required('project', Members.text),
      reading: members.required('reading', Members.text),
      from: members.required('from', Members.whole),
    );
  }

  final String project;

  /// RoomMembers.paged.reading.
  final String reading;

  /// paged.next, or a page's next. A position at or past the reading's last member, or below 0, answers
  /// InvalidParameter naming from.
  final int from;

  Map<String, Object?> toJson() => {'project': project, 'reading': reading, 'from': from};

  @override
  String toString() => 'RoomMembersPageRequest(project, reading, from)';
}

/// How much of a RoomMembers reading there is when its reply holds only the first members.
final class RoomMembersPaged {
  const RoomMembersPaged({required this.reading, required this.members, required this.next});

  factory RoomMembersPaged.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RoomMembersPaged(
      reading: members.required('reading', Members.text),
      members: members.required('members', Members.whole),
      next: members.required('next', Members.whole),
    );
  }

  /// Names the reading, which the daemon keeps ten minutes for RoomMembersPage: 32 lowercase hexadecimal digits.
  final String reading;

  /// How many members the reading holds.
  final int members;

  /// Where the next page starts, as RoomMembersPage.from.
  final int next;

  Map<String, Object?> toJson() => {'reading': reading, 'members': members, 'next': next};

  @override
  String toString() => 'RoomMembersPaged(reading, members, next)';
}

/// The request of RoomMembers.
final class RoomMembersRequest {
  const RoomMembersRequest({required this.project, required this.conversation});

  factory RoomMembersRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RoomMembersRequest(
      project: members.required('project', Members.text),
      conversation: members.required('conversation', Members.text),
    );
  }

  final String project;

  /// The conversation, as the starts of its tasks named it.
  final String conversation;

  Map<String, Object?> toJson() => {'project': project, 'conversation': conversation};

  @override
  String toString() => 'RoomMembersRequest(project, conversation)';
}

/// The answer of Say.
final class SayAnswer {
  const SayAnswer({required this.message, required this.outcome});

  factory SayAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SayAnswer(
      message: members.required('message', Members.text),
      outcome: members.required('outcome', Members.text),
    );
  }

  /// The file written into the outbox.
  final String message;

  /// WRITTEN. Not 'sent': the next pass decides that.
  final String outcome;

  Map<String, Object?> toJson() => {'message': message, 'outcome': outcome};

  @override
  String toString() => 'SayAnswer(message, outcome)';
}

/// The request of Say.
final class SayRequest {
  const SayRequest({required this.task, required this.peer, required this.kind, required this.text, this.context});

  factory SayRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SayRequest(
      task: members.required('task', Members.text),
      peer: members.required('peer', Members.text),
      kind: members.required('kind', Members.text),
      text: members.required('text', Members.text),
      context: members.optional('context', Members.text),
    );
  }

  /// Container name of the task.
  final String task;

  /// Who it is addressed to.
  final String peer;

  /// question, answer, status, review-request or handover. Empty means question.
  final String kind;

  /// What it says.
  final String text;

  /// The conversation it belongs to, or empty for a new one.
  final String? context;

  Map<String, Object?> toJson() => {'task': task, 'peer': peer, 'kind': kind, 'text': text, 'context': ?context};

  @override
  String toString() => 'SayRequest(task, peer, kind, text, context)';
}

/// The answer of Talk.
final class TalkAnswer {
  const TalkAnswer({
    required this.task,
    required this.at,
    required this.event,
    required this.message,
    required this.id,
    required this.peer,
    required this.detail,
    this.mark,
    this.runtime,
    this.lacks,
    this.weaker,
  });

  factory TalkAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TalkAnswer(
      task: members.required('task', Members.text),
      at: members.required('at', Members.text),
      event: members.required('event', Members.text),
      message: members.required('message', Members.text),
      id: members.required('id', Members.text),
      peer: members.required('peer', Members.text),
      detail: members.required('detail', Members.text),
      mark: members.optional('mark', Members.text),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
      weaker: members.optional('weaker', Members.flag),
    );
  }

  /// Container name of the task whose mailbox this is about.
  final String task;

  /// When it happened, RFC 3339.
  final String at;

  /// taken, queued, sent, deferred, held, delivered, duplicate, refused (by a person), overridden (delivered by a
  /// person although the filter refused it) or read (what the task sent was read where it went, as a transport that
  /// confirms reading says; detail gives when).
  final String event;

  /// The message's file name.
  final String message;

  /// Its message id, or "" when none could be read.
  final String id;

  /// The peer it was going to or came from, or "".
  final String peer;

  /// Why, for the events that have a why. "" otherwise.
  final String detail;

  /// This machine's own verdict on who sent it: "unsigned" when no certified key of a task signed it - one that arrived
  /// without a believed signature, or one its own task had no key to sign - "unverified" when its key is believed and
  /// nothing here verified the sending task's project, "" otherwise. Read from what the pass checked, never from the
  /// message; a sender that leaves a mark out is not certified by that. Absent from a daemon before this field. An open
  /// set: today "unsigned", "unverified" or "". A reader shows a value it does not know as given, never as trusted.
  final String? mark;

  /// As Task.runtime of TaskControl, for the sending task, from this machine's own record of it, never from the
  /// message, as it stood at this event. Absent for a sender that is no task of this machine, and where nothing was
  /// recorded.
  final String? runtime;

  /// As Task.lacks of TaskControl, for the sending task, as runtime. Empty, it lacked none; absent, nothing is known
  /// here.
  final List<String>? lacks;

  /// Whether the sending task counts as weaker, as Task.weaker of TaskControl says, from the same record, as it stood
  /// at this event. True where that record does not say its runtime or what it lacks. Absent for a sender that is no
  /// task of this machine: not known here.
  final bool? weaker;

  Map<String, Object?> toJson() => {
    'task': task,
    'at': at,
    'event': event,
    'message': message,
    'id': id,
    'peer': peer,
    'detail': detail,
    'mark': ?mark,
    'runtime': ?runtime,
    'lacks': ?lacks,
    'weaker': ?weaker,
  };

  @override
  String toString() => 'TalkAnswer(task, at, event, message, id, peer, detail, mark, runtime, lacks, weaker)';
}

/// What happened to one message of a task's mailbox.
final class TalkEvent {
  const TalkEvent({
    required this.task,
    required this.at,
    required this.event,
    required this.message,
    required this.id,
    required this.peer,
    required this.detail,
    this.mark,
    this.runtime,
    this.lacks,
    this.weaker,
  });

  factory TalkEvent.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TalkEvent(
      task: members.required('task', Members.text),
      at: members.required('at', Members.text),
      event: members.required('event', Members.text),
      message: members.required('message', Members.text),
      id: members.required('id', Members.text),
      peer: members.required('peer', Members.text),
      detail: members.required('detail', Members.text),
      mark: members.optional('mark', Members.text),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
      weaker: members.optional('weaker', Members.flag),
    );
  }

  /// Container name of the task whose mailbox this is about.
  final String task;

  /// When it happened, RFC 3339.
  final String at;

  /// taken, queued, sent, deferred, held, delivered, duplicate, refused (by a person), overridden (delivered by a
  /// person although the filter refused it) or read (what the task sent was read where it went, as a transport that
  /// confirms reading says; detail gives when).
  final String event;

  /// The message's file name.
  final String message;

  /// Its message id, or "" when none could be read.
  final String id;

  /// The peer it was going to or came from, or "".
  final String peer;

  /// Why, for the events that have a why. "" otherwise.
  final String detail;

  /// This machine's own verdict on who sent it: "unsigned" when no certified key of a task signed it - one that arrived
  /// without a believed signature, or one its own task had no key to sign - "unverified" when its key is believed and
  /// nothing here verified the sending task's project, "" otherwise. Read from what the pass checked, never from the
  /// message; a sender that leaves a mark out is not certified by that. Absent from a daemon before this field. An open
  /// set: today "unsigned", "unverified" or "". A reader shows a value it does not know as given, never as trusted.
  final String? mark;

  /// As Task.runtime of TaskControl, for the sending task, from this machine's own record of it, never from the
  /// message, as it stood at this event. Absent for a sender that is no task of this machine, and where nothing was
  /// recorded.
  final String? runtime;

  /// As Task.lacks of TaskControl, for the sending task, as runtime. Empty, it lacked none; absent, nothing is known
  /// here.
  final List<String>? lacks;

  /// Whether the sending task counts as weaker, as Task.weaker of TaskControl says, from the same record, as it stood
  /// at this event. True where that record does not say its runtime or what it lacks. Absent for a sender that is no
  /// task of this machine: not known here.
  final bool? weaker;

  Map<String, Object?> toJson() => {
    'task': task,
    'at': at,
    'event': event,
    'message': message,
    'id': id,
    'peer': peer,
    'detail': detail,
    'mark': ?mark,
    'runtime': ?runtime,
    'lacks': ?lacks,
    'weaker': ?weaker,
  };

  @override
  String toString() => 'TalkEvent(task, at, event, message, id, peer, detail, mark, runtime, lacks, weaker)';
}

/// A peer a task may address, and what a person decided about it.
final class TalkPeer {
  const TalkPeer({
    required this.name,
    required this.address,
    required this.trust,
    required this.perDay,
    required this.sentToday,
    required this.receivedToday,
    required this.mode,
    required this.held,
  });

  factory TalkPeer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TalkPeer(
      name: members.required('name', Members.text),
      address: members.required('address', Members.text),
      trust: members.required('trust', Members.text),
      perDay: members.required('perDay', Members.whole),
      sentToday: members.required('sentToday', Members.whole),
      receivedToday: members.required('receivedToday', Members.whole),
      mode: members.required('mode', Members.text),
      held: members.required('held', Members.flag),
    );
  }

  /// What a message addresses.
  final String name;

  /// '<transport>:<rest>'.
  final String address;

  /// 'vouched' or 'external'. It decides whether what arrives is checked again here.
  final String trust;

  /// How many messages a day this task may exchange with it, each way.
  final int perDay;

  /// How many went out to it in the last day, as the budget counts them: a rolling day, so nothing is released by
  /// midnight arriving. The next one out is refused at perDay.
  final int sentToday;

  /// How many from it reached the agent in the last day, counted the same way.
  final int receivedToday;

  /// 'prompt', 'allow', 'deny' or 'off' - clearance's four, with the same meanings. Set once in the project's
  /// project.yml: 'mail.rules' for the project's own tasks, its conversation and everyone else, or the peer's own
  /// 'mode'.
  final String mode;

  /// Whether a person holds everything for this peer, whatever the mode says. For the project: every task of it,
  /// including tasks started later, sees the same.
  final bool held;

  Map<String, Object?> toJson() => {
    'name': name,
    'address': address,
    'trust': trust,
    'perDay': perDay,
    'sentToday': sentToday,
    'receivedToday': receivedToday,
    'mode': mode,
    'held': held,
  };

  @override
  String toString() => 'TalkPeer(name, address, trust, perDay, sentToday, receivedToday, mode, held)';
}

/// The request of Talk.
final class TalkRequest {
  const TalkRequest();

  factory TalkRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const TalkRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'TalkRequest()';
}

/// The answer of Tell.
final class TellAnswer {
  const TellAnswer({required this.message});

  factory TellAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TellAnswer(message: members.required('message', Members.text));
  }

  /// The file written into the task's inbox.
  final String message;

  Map<String, Object?> toJson() => {'message': message};

  @override
  String toString() => 'TellAnswer(message)';
}

/// The request of Tell.
final class TellRequest {
  const TellRequest({required this.task, required this.text});

  factory TellRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TellRequest(task: members.required('task', Members.text), text: members.required('text', Members.text));
  }

  /// Container name of the task.
  final String task;

  /// What the person says.
  final String text;

  Map<String, Object?> toJson() => {'task': task, 'text': text};

  @override
  String toString() => 'TellRequest(task, text)';
}
