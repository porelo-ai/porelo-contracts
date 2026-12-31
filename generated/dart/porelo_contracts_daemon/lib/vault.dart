/// The contract Vault 1.2.
///
/// The credentials of this account, never their values.
library;

import 'package:porelo_contracts_wire/wire.dart';

import 'common.dart';

export 'package:porelo_contracts_wire/wire.dart';

export 'common.dart'
    show
        Authorization,
        CheckImpossibleReason,
        ClearedItem,
        CredentialHolder,
        CredentialInstance,
        HostKey,
        MachineDeployKey,
        Need,
        PlaceUnreadableReason;

/// The contract's name, version, calls and errors.
abstract final class VaultContract {
  static const name = 'Vault';
  static const major = 1, minor = 2;

  static const calls = [
    ContractCall('Authorizations', '/Vault/Authorizations', streams: Streams.only),
    ContractCall('Authorize', '/Vault/Authorize', streams: Streams.only),
    ContractCall('CredentialCheck', '/Vault/CredentialCheck'),
    ContractCall('CredentialDeclare', '/Vault/CredentialDeclare'),
    ContractCall('CredentialForget', '/Vault/CredentialForget'),
    ContractCall('CredentialReceiver', '/Vault/CredentialReceiver'),
    ContractCall('CredentialRemove', '/Vault/CredentialRemove'),
    ContractCall('CredentialReplace', '/Vault/CredentialReplace'),
    ContractCall('Credentials', '/Vault/Credentials'),
    ContractCall('Destination', '/Vault/Destination'),
    ContractCall('Destinations', '/Vault/Destinations'),
    ContractCall('EnrollDevice', '/Vault/EnrollDevice'),
    ContractCall('ForgetHostVaultShare', '/Vault/ForgetHostVaultShare'),
    ContractCall('HostIdentities', '/Vault/HostIdentities'),
    ContractCall('HostIdentityKeep', '/Vault/HostIdentityKeep'),
    ContractCall('HostIdentityPublic', '/Vault/HostIdentityPublic'),
    ContractCall('HostIdentityRead', '/Vault/HostIdentityRead'),
    ContractCall('HostVaultShare', '/Vault/HostVaultShare'),
    ContractCall('ImportCredential', '/Vault/ImportCredential'),
    ContractCall('ImportableCredentials', '/Vault/ImportableCredentials'),
    ContractCall('KeepHostVaultShare', '/Vault/KeepHostVaultShare'),
    ContractCall('Keyslots', '/Vault/Keyslots'),
    ContractCall('Lock', '/Vault/Lock'),
    ContractCall('ReadHostVaultShare', '/Vault/ReadHostVaultShare'),
    ContractCall('ReceiveCredential', '/Vault/ReceiveCredential'),
    ContractCall('RemoveDestination', '/Vault/RemoveDestination'),
    ContractCall('RevokeKeyslot', '/Vault/RevokeKeyslot'),
    ContractCall('SealCredential', '/Vault/SealCredential'),
    ContractCall('SshKeys', '/Vault/SshKeys'),
    ContractCall('UnlockWithShare', '/Vault/UnlockWithShare'),
    ContractCall('VaultClear', '/Vault/VaultClear'),
    ContractCall('WriteDestination', '/Vault/WriteDestination'),
  ];

  static const errors = [
    ListedError('CheckImpossible', 503),
    ListedError('CredentialRefused', 403),
    ListedError('DestinationRefused', 422),
    ListedError('EcosystemsNotListed', 500),
    ListedError('Failed', 500),
    ListedError('FileNameRefused', 422),
    ListedError('FirstStartRefused', 403),
    ListedError('HostIdentityExists', 409),
    ListedError('HostIdentityNotReadOnAHost', 403),
    ListedError('HostIdentityUnknown', 404),
    ListedError('InvalidParameter', 422),
    ListedError('MethodNotFound', 404),
    ListedError('NoConversation', 404),
    ListedError('NoPullRequest', 404),
    ListedError('NoSuchDestination', 404),
    ListedError('NoSuchLog', 404),
    ListedError('NoSuchProject', 404),
    ListedError('NoSuchPullRequest', 404),
    ListedError('NoSuchTask', 404),
    ListedError('NotAHostVault', 422),
    ListedError('NotAPicture', 422),
    ListedError('NotAllowed', 403),
    ListedError('NotItsOwn', 403),
    ListedError('NotTheTasksPush', 403),
    ListedError('OtherVaultKey', 409),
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

/// Calls Vault. An error the contract names is thrown as a [ContractError], an answer that is none of the
/// contract's as a [BrokenAnswer], and what the transport throws unchanged.
final class VaultClient {
  VaultClient(Transport transport) : _caller = Caller(transport);
  final Caller _caller;

  /// What a person has to authorize before work can use it. Streaming only.
  ///
  /// First what is open now, then what changes: a start refused for want of a grant (state "never"), a grant the broker
  /// found revoked or expired at the service ("ended"), and "granted" when a grant lands - by Authorize, 'porelo vault
  /// authorize', or whoever answered. Raised once per credential until it is granted, not once per refused start.
  /// Answering it is Authorize with 'credential'.
  Stream<AuthorizationsAnswer> authorizationsStream(AuthorizationsRequest request) =>
      _caller.stream(VaultContract.name, 'Authorizations', request.toJson(), AuthorizationsAnswer.fromJson);

  /// Grants an authorization once, for this account's later tasks. Streaming only.
  ///
  /// The first reply is state "needed", with the link to open, whole. For a device code (kind oauth-device) it carries
  /// the code to type if the link does not, and the person decides in any browser anywhere. For a redirect (kind
  /// oauth-code) the code is empty and port is the loopback port on the machine the answer comes back to: a client
  /// whose browser is elsewhere forwards that port (ssh -L port:127.0.0.1:port) before opening the link. The last reply
  /// is "granted", "refused", "expired" or "failed" (with a detail). The grant is kept in the account's vault, hidden,
  /// with who granted it and when; no task holds it. A service that grants a token which never expires and nothing to
  /// renew it - a forge's device flow for an OAuth app - is kept as it is: "granted", with a detail saying it cannot be
  /// revoked from here. One that expires with nothing to renew it is "refused", saying why.
  Stream<AuthorizeAnswer> authorizeStream(AuthorizeRequest request) =>
      _caller.stream(VaultContract.name, 'Authorize', request.toJson(), AuthorizeAnswer.fromJson);

  /// Which credential a need would use, and whether it would work - before anything is tried.
  ///
  /// The call a dialog makes before offering 'Approve', without touching the network.
  Future<CredentialCheckAnswer> credentialCheck(CredentialCheckRequest request) =>
      _caller.once(VaultContract.name, 'CredentialCheck', request.toJson(), CredentialCheckAnswer.fromJson);

  /// Records a credential this machine may use. NO SECRET CROSSES THIS SOCKET.
  ///
  /// What this writes is the readable half. A value already somewhere - an agent key, a file, a variable, a vault entry
  /// already present - is recorded here, and the account is asked of the instance where its adapter serves the
  /// question. A value still to be stored records NOTHING: the answer is MISSING_VALUE with 'storeCommand', 'porelo
  /// credentials declare ...' reading the secret on its standard input, which asks the account first and writes record
  /// and secret in one vault update, so a refused account leaves nothing behind.
  Future<CredentialDeclareAnswer> credentialDeclare(CredentialDeclareRequest request) =>
      _caller.once(VaultContract.name, 'CredentialDeclare', request.toJson(), CredentialDeclareAnswer.fromJson);

  /// Forgets a credential record. The secret is NOT removed: a key in ~/.ssh is the person's, and a vault entry is
  /// removed with CredentialRemove, or 'porelo vault remove' at the machine.
  Future<CredentialForgetAnswer> credentialForget(CredentialForgetRequest request) =>
      _caller.once(VaultContract.name, 'CredentialForget', request.toJson(), CredentialForgetAnswer.fromJson);

  /// Makes a key for one vault entry carried to this machine, sealed: the first of three calls that copy an entry from
  /// the person's machine to a host's vault without the value crossing the window between them.
  ///
  /// The private half stays in this daemon's memory until one entry opens with it or five minutes have passed; an ended
  /// key opens nothing and is dropped at the next call. A few live at once, a newer one ending the oldest. Nothing is
  /// written.
  Future<CredentialReceiverAnswer> credentialReceiver(CredentialReceiverRequest request) =>
      _caller.once(VaultContract.name, 'CredentialReceiver', request.toJson(), CredentialReceiverAnswer.fromJson);

  /// Removes a vault entry and its value - what 'porelo vault remove' does at the machine, from the same code - with
  /// the client secret a sign-in left beside it.
  ///
  /// Only an entry Credentials lists, or the secret 'credential/<id>' of a credential record that no longer exists:
  /// while the record exists it is refused as RECORDED. One whose grant or client registration has to be ended at its
  /// service first is refused as GRANTED: that is 'porelo vault remove' at the machine, which can ask.
  Future<CredentialRemoveAnswer> credentialRemove(CredentialRemoveRequest request) =>
      _caller.once(VaultContract.name, 'CredentialRemove', request.toJson(), CredentialRemoveAnswer.fromJson);

  /// Replaces the value of a vault entry, keeping its kind and settings - what 'porelo vault put' does at the machine,
  /// from the same code. The next task reads the new value. A replace never creates an entry.
  ///
  /// The value crosses this socket once, inbound: it is never logged, echoed or answered, and no refusal carries any
  /// part of it.
  Future<CredentialReplaceAnswer> credentialReplace(CredentialReplaceRequest request) =>
      _caller.once(VaultContract.name, 'CredentialReplace', request.toJson(), CredentialReplaceAnswer.fromJson);

  /// What the vault holds, without any of it.
  Future<CredentialsAnswer> credentials(CredentialsRequest request) =>
      _caller.once(VaultContract.name, 'Credentials', request.toJson(), CredentialsAnswer.fromJson);

  /// One destination, as it is in force.
  Future<DestinationAnswer> destination(DestinationRequest request) =>
      _caller.once(VaultContract.name, 'Destination', request.toJson(), DestinationAnswer.fromJson);

  /// Every destination declared on this machine, the one in force for each name first.
  Future<DestinationsAnswer> destinations(DestinationsRequest request) =>
      _caller.once(VaultContract.name, 'Destinations', request.toJson(), DestinationsAnswer.fromJson);

  /// Lets a device open the vault from now on.
  ///
  /// The share arrives once, wraps the master key, and is discarded. It is never logged, never echoed back and never
  /// written anywhere. What is left here is worth nothing without the device, and what the device holds is worth
  /// nothing without this machine's vault file.
  Future<EnrollDeviceAnswer> enrollDevice(EnrollDeviceRequest request) =>
      _caller.once(VaultContract.name, 'EnrollDevice', request.toJson(), EnrollDeviceAnswer.fromJson);

  /// Forgets the share this daemon holds for the host vault.
  Future<ForgetHostVaultShareAnswer> forgetHostVaultShare(ForgetHostVaultShareRequest request) =>
      _caller.once(VaultContract.name, 'ForgetHostVaultShare', request.toJson(), ForgetHostVaultShareAnswer.fromJson);

  /// The hosts whose identity the vault keeps, sorted.
  Future<HostIdentitiesAnswer> hostIdentities(HostIdentitiesRequest request) =>
      _caller.once(VaultContract.name, 'HostIdentities', request.toJson(), HostIdentitiesAnswer.fromJson);

  /// Keeps a host's identity in this machine's vault, after the host's first setup and again before each 'down', as the
  /// host has carried more repositories. Refused with HostIdentityNotReadOnAHost by a host's own daemon. Each public
  /// half is derived from its private key here, once; a read checks the kept value's fields again and derives nothing.
  ///
  /// Without replace, an identity already kept is replaced only by one with the same organization key, the same host
  /// keys and every kept repository unchanged, which may add repositories; anything else is HostIdentityExists and
  /// nothing changes. The window asks the person before replace.
  Future<HostIdentityKeepAnswer> hostIdentityKeep(HostIdentityKeepRequest request) =>
      _caller.once(VaultContract.name, 'HostIdentityKeep', request.toJson(), HostIdentityKeepAnswer.fromJson);

  /// The identity without any private field, for pinning a host's keys and showing what it carries.
  Future<HostIdentityPublicAnswer> hostIdentityPublic(HostIdentityPublicRequest request) =>
      _caller.once(VaultContract.name, 'HostIdentityPublic', request.toJson(), HostIdentityPublicAnswer.fromJson);

  /// The whole identity, private halves included, for the moment it is piped into the host's setup. Refused with
  /// HostIdentityNotReadOnAHost by a host's own daemon, whose vault is not the person's.
  Future<HostIdentityReadAnswer> hostIdentityRead(HostIdentityReadRequest request) =>
      _caller.once(VaultContract.name, 'HostIdentityRead', request.toJson(), HostIdentityReadAnswer.fromJson);

  /// Whether this daemon holds a share for the host vault.
  Future<HostVaultShareAnswer> hostVaultShare(HostVaultShareRequest request) =>
      _caller.once(VaultContract.name, 'HostVaultShare', request.toJson(), HostVaultShareAnswer.fromJson);

  /// Copies an API key an agent already holds on this machine into the vault. A subscription sign-in is never copied:
  /// that is SIGN_IN_INSTEAD.
  ///
  /// The one credential operation that carries no secret over this socket in either direction: the daemon reads a file
  /// on its own disk and writes its own vault, and all that crosses is an agent's name. So it is unaffected by whether
  /// storing a typed secret is ever allowed.
  ///
  /// It is the better first offer wherever an agent holds an API key, because nothing has to be retyped - and the
  /// commonest typo when retyping is storing the guide's placeholder.
  Future<ImportCredentialAnswer> importCredential(ImportCredentialRequest request) =>
      _caller.once(VaultContract.name, 'ImportCredential', request.toJson(), ImportCredentialAnswer.fromJson);

  /// The API keys the installed agents hold on this machine, which ImportCredential would store and SealCredential
  /// would carry: for each agent, each provider it can drive whose API key its own file holds, or the one it answers
  /// when it is not brokered. A subscription sign-in is not listed, since it is never copied. Read from the agents'
  /// files, so a shut vault does not matter; names only, never a value. Each agent is asked once per provider, so this
  /// is not cheap.
  Future<ImportableCredentialsAnswer> importableCredentials(ImportableCredentialsRequest request) =>
      _caller.once(VaultContract.name, 'ImportableCredentials', request.toJson(), ImportableCredentialsAnswer.fromJson);

  /// Internal host helpers use the account's owner-only socket; shares are transient base64 here. Paths resolve to the
  /// daemon's vault, whose wrapped key must still match the held share. Every call requires SO_PEERCRED's uid to match
  /// this daemon's, including SSH connections. Forget compares the vault location without requiring the encrypted file
  /// to exist.
  Future<KeepHostVaultShareAnswer> keepHostVaultShare(KeepHostVaultShareRequest request) =>
      _caller.once(VaultContract.name, 'KeepHostVaultShare', request.toJson(), KeepHostVaultShareAnswer.fromJson);

  /// What can open this machine's vault.
  ///
  /// The vault's master key is stored only in wrapped form, once per credential allowed to open it. A passphrase vault
  /// has a recovery slot. A vault created by 'vault init --share-stdin' has only an ssh-agent slot and no passphrase
  /// recovery. Its supplied 32 bytes wrap the master key directly; USER_SCOPED records that another process with access
  /// to the person's agent can obtain the share. A device slot keeps a 32-byte share in its own platform's keystore.
  /// Adding a device adds a slot, removing one deletes a slot, and neither re-keys anything nor disturbs another
  /// device.
  ///
  /// Readable while the vault is locked: a screen has to show which devices can open a vault before anything opens it.
  /// Nothing here is secret.
  Future<KeyslotsAnswer> keyslots(KeyslotsRequest request) =>
      _caller.once(VaultContract.name, 'Keyslots', request.toJson(), KeyslotsAnswer.fromJson);

  /// Drops the cached passphrase, device share and daemon-owned host share.
  Future<LockAnswer> lock(LockRequest request) =>
      _caller.once(VaultContract.name, 'Lock', request.toJson(), LockAnswer.fromJson);

  /// Hands out the share this daemon holds for the host vault.
  Future<ReadHostVaultShareAnswer> readHostVaultShare(ReadHostVaultShareRequest request) =>
      _caller.once(VaultContract.name, 'ReadHostVaultShare', request.toJson(), ReadHostVaultShareAnswer.fromJson);

  /// Opens an entry SealCredential sealed to one of this daemon's live keys and stores it in this machine's vault. The
  /// key it opened with ends.
  Future<ReceiveCredentialAnswer> receiveCredential(ReceiveCredentialRequest request) =>
      _caller.once(VaultContract.name, 'ReceiveCredential', request.toJson(), ReceiveCredentialAnswer.fromJson);

  /// Removes the user's own declaration of a destination. A packaged one cannot be removed; if one of the same name
  /// exists, it is in force again afterwards.
  Future<RemoveDestinationAnswer> removeDestination(RemoveDestinationRequest request) =>
      _caller.once(VaultContract.name, 'RemoveDestination', request.toJson(), RemoveDestinationAnswer.fromJson);

  /// Takes a device's way in away.
  ///
  /// Deleting one wrapped blob and nothing else: no re-keying, no other device disturbed, no passphrase rotated.
  Future<RevokeKeyslotAnswer> revokeKeyslot(RevokeKeyslotRequest request) =>
      _caller.once(VaultContract.name, 'RevokeKeyslot', request.toJson(), RevokeKeyslotAnswer.fromJson);

  /// Seals one entry of this machine's vault, or an API key an agent holds on this machine, to a key CredentialReceiver
  /// made on another machine. A subscription sign-in is never carried, whether an agent holds it or the vault does:
  /// that is SIGN_IN_INSTEAD.
  ///
  /// The answer holds ciphertext only that machine's daemon opens, and only under this name and kind: a window carries
  /// it from one daemon to the other at once and must not keep or log it.
  ///
  /// Give either name or agent and provider. An agent's API key is read from the agent's own file as ImportCredential
  /// reads it and sealed under the name and kind that import would store it under, so the host keeps it where its tasks
  /// look; this machine's vault is neither opened nor written, and a shut one does not matter.
  Future<SealCredentialAnswer> sealCredential(SealCredentialRequest request) =>
      _caller.once(VaultContract.name, 'SealCredential', request.toJson(), SealCredentialAnswer.fromJson);

  /// The ssh keys this account already has.
  ///
  /// So that "use the key that is already here" is a choice from a list rather than a path typed from memory. NO VALUE
  /// is ever read out of here: a key is opened far enough to say what it is and whether a passphrase protects it.
  ///
  /// Deciding what is a private key means reading files, which is why this is answered by the machine rather than by a
  /// client listing a home directory over ssh.
  Future<SshKeysAnswer> sshKeys(SshKeysRequest request) =>
      _caller.once(VaultContract.name, 'SshKeys', request.toJson(), SshKeysAnswer.fromJson);

  /// Opens the vault with a share.
  ///
  /// A device's share is held in the kernel keyring with a timeout. A host vault's share refuses minutes and is held
  /// until it is locked or cleared, its vault is replaced or rekeyed, or the machine restarts: in the daemon's locked
  /// memory and in the account's kernel keyring, from which a restarted daemon takes it back. Where the kernel refuses
  /// the keyring, it is held until the daemon exits. The unwrapped master key is not retained, since it would outlive
  /// every revocation. An SSH share for a vault containing other slot kinds is refused with NotAHostVault.
  Future<UnlockWithShareAnswer> unlockWithShare(UnlockWithShareRequest request) =>
      _caller.once(VaultContract.name, 'UnlockWithShare', request.toJson(), UnlockWithShareAnswer.fromJson);

  /// Clears the vault from this machine in one step - 'porelo vault clear', from the same code.
  ///
  /// First each transport clears the account a project keeps on a server it names itself, while the vault still holds
  /// its token; then the vault file, its backup and its lock go, with every device's keyslot in it, and the passphrase
  /// and shares the kernel keyring caches for it; then each transport's account-wide clear runs. What the vault held is
  /// named: credentials, grants, the accounts a transport kept, stopped tasks' tokens. Its deploy keys are answered in
  /// keys, for a person to remove at the forge. Afterwards 'porelo vault init' starts as on a new machine.
  ///
  /// A running task that holds a token from the vault refuses it, force or not: stop the task first.
  Future<VaultClearAnswer> vaultClear(VaultClearRequest request) =>
      _caller.once(VaultContract.name, 'VaultClear', request.toJson(), VaultClearAnswer.fromJson);

  /// Declares a destination in the user's own directory, taking the place of a packaged one of the same name.
  ///
  /// With dryRun, nothing is written and the answer says what would be: the destination as it would be read back, or
  /// the refusal - a name that is not one, an upstream that is not https, no header. An upstream may also be
  /// 'unix:<path>', an endpoint on this host, taken only for a socket directly in $XDG_RUNTIME_DIR/porelo/mcp with no
  /// symbolic link on its path.
  Future<WriteDestinationAnswer> writeDestination(WriteDestinationRequest request) =>
      _caller.once(VaultContract.name, 'WriteDestination', request.toJson(), WriteDestinationAnswer.fromJson);
}

/// A credential somebody has to authorize.
final class AuthorizationNeeded {
  const AuthorizationNeeded({
    required this.credential,
    required this.task,
    required this.project,
    required this.state,
    required this.at,
  });

  factory AuthorizationNeeded.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AuthorizationNeeded(
      credential: members.required('credential', Members.text),
      task: members.required('task', Members.text),
      project: members.required('project', Members.text),
      state: members.required('state', Members.text),
      at: members.required('at', Members.text),
    );
  }

  /// The vault entry that names the service; pass it to Authorize as 'name'.
  final String credential;

  /// The task that needed it, or "".
  final String task;

  /// That task's project, or "".
  final String project;

  /// never, ended or granted.
  final String state;

  /// When it was raised - or, for granted, when the grant was seen - ISO 8601.
  final String at;

  Map<String, Object?> toJson() => {
    'credential': credential,
    'task': task,
    'project': project,
    'state': state,
    'at': at,
  };

  @override
  String toString() => 'AuthorizationNeeded(credential, task, project, state, at)';
}

/// The answer of Authorizations.
final class AuthorizationsAnswer {
  const AuthorizationsAnswer({
    required this.credential,
    required this.task,
    required this.project,
    required this.state,
    required this.at,
  });

  factory AuthorizationsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AuthorizationsAnswer(
      credential: members.required('credential', Members.text),
      task: members.required('task', Members.text),
      project: members.required('project', Members.text),
      state: members.required('state', Members.text),
      at: members.required('at', Members.text),
    );
  }

  /// The vault entry that names the service; pass it to Authorize as 'name'.
  final String credential;

  /// The task that needed it, or "".
  final String task;

  /// That task's project, or "".
  final String project;

  /// never, ended or granted.
  final String state;

  /// When it was raised - or, for granted, when the grant was seen - ISO 8601.
  final String at;

  Map<String, Object?> toJson() => {
    'credential': credential,
    'task': task,
    'project': project,
    'state': state,
    'at': at,
  };

  @override
  String toString() => 'AuthorizationsAnswer(credential, task, project, state, at)';
}

/// The request of Authorizations.
final class AuthorizationsRequest {
  const AuthorizationsRequest();

  factory AuthorizationsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const AuthorizationsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'AuthorizationsRequest()';
}

/// The answer of Authorize.
final class AuthorizeAnswer {
  const AuthorizeAnswer({
    required this.state,
    required this.link,
    required this.code,
    required this.port,
    required this.expiresIn,
    required this.detail,
  });

  factory AuthorizeAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AuthorizeAnswer(
      state: members.required('state', Members.text),
      link: members.required('link', Members.text),
      code: members.required('code', Members.text),
      port: members.required('port', Members.whole),
      expiresIn: members.required('expiresIn', Members.whole),
      detail: members.required('detail', Members.text),
    );
  }

  final String state;

  final String link;

  final String code;

  final int port;

  final int expiresIn;

  final String detail;

  Map<String, Object?> toJson() => {
    'state': state,
    'link': link,
    'code': code,
    'port': port,
    'expiresIn': expiresIn,
    'detail': detail,
  };

  @override
  String toString() => 'AuthorizeAnswer(state, link, code, port, expiresIn, detail)';
}

/// The request of Authorize.
final class AuthorizeRequest {
  const AuthorizeRequest({required this.name});

  factory AuthorizeRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AuthorizeRequest(name: members.required('name', Members.text));
  }

  /// The vault entry of kind oauth-device or oauth-code that names the service.
  final String name;

  Map<String, Object?> toJson() => {'name': name};

  @override
  String toString() => 'AuthorizeRequest(name)';
}

/// The purposes a credential may serve: "git" and "any". "git" is the only one anything reads today; a record with
/// another is kept and used by nothing. When a second consumer appears it will be named here.
///
/// One entry in the vault. Never its value: this interface cannot be used to read a secret.
final class Credential {
  const Credential({
    required this.name,
    required this.type,
    required this.characters,
    required this.settings,
    required this.noExpiry,
    this.grant,
  });

  factory Credential.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Credential(
      name: members.required('name', Members.text),
      type: members.required('type', Members.text),
      characters: members.required('characters', Members.whole),
      settings: members.required('settings', Members.mapOf(Members.text)),
      noExpiry: members.required('noExpiry', Members.flag),
      grant: members.optional('grant', Authorization.fromJson),
    );
  }

  final String name;

  /// What kind of credential it is, or "" when nothing recorded it.
  final String type;

  /// Length of the stored value, so an interface can show that something is there.
  final int characters;

  /// What goes with the secret and is not secret - a client id, a token URL, scopes - by name. Configuration, shown
  /// whole; never a secret.
  final Map<String, String> settings;

  /// True when nothing Porelo holds ends the secret it attaches, so a leak of it does not decay: an entry with no
  /// expires_at setting, or a grant held as an access token that never expires. Never for a renewable sign-in, an entry
  /// with expires_at, or a grant renewed by a refresh token, nor for a grant nobody has granted yet.
  final bool noExpiry;

  /// For an entry a person grants (oauth-device, oauth-code): who granted it and when, or absent while nobody has. The
  /// grant itself is never shown.
  final Authorization? grant;

  Map<String, Object?> toJson() => {
    'name': name,
    'type': type,
    'characters': characters,
    'settings': settings,
    'noExpiry': noExpiry,
    'grant': ?grant?.toJson(),
  };

  @override
  String toString() => 'Credential(name, type, characters, settings, noExpiry, grant)';
}

/// The account on the instance the credential acts as.
final class CredentialAccount {
  const CredentialAccount({this.id, required this.login});

  factory CredentialAccount.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialAccount(id: members.optional('id', Members.text), login: members.required('login', Members.text));
  }

  /// What the instance answered for the account; absent until it has answered.
  final String? id;

  final String login;

  Map<String, Object?> toJson() => {'id': ?id, 'login': login};

  @override
  String toString() => 'CredentialAccount(id, login)';
}

/// The answer of CredentialCheck.
final class CredentialCheckAnswer {
  const CredentialCheckAnswer({
    required this.outcome,
    this.record,
    this.instance,
    required this.collidesWith,
    required this.storeCommand,
    required this.storeStdin,
    required this.detail,
  });

  factory CredentialCheckAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialCheckAnswer(
      outcome: members.required('outcome', Members.text),
      record: members.optional('record', CredentialRecord.fromJson),
      instance: members.optional('instance', CredentialInstance.fromJson),
      collidesWith: members.required('collidesWith', Members.listOf(Members.text)),
      storeCommand: members.required('storeCommand', Members.listOf(Members.text)),
      storeStdin: members.required('storeStdin', Members.text),
      detail: members.required('detail', Members.text),
    );
  }

  /// READY, NO_CREDENTIAL, COLLIDES (two records answer the need equally: 'collidesWith'), VAULT_LOCKED, MISSING_VALUE,
  /// EXPIRED, FIELDS_CHANGED (the record was changed after its secret was stored), CREDENTIAL_ENDED (a token a sign-in
  /// granted ended and cannot be renewed: sign in again), CREDENTIAL_UNAVAILABLE (a renewal could not be made now: try
  /// again), NOT_NEEDED, INSTANCE_UNKNOWN or INSTANCE_AMBIGUOUS ('detail' names both). Read as a string.
  ///
  /// NOT_NEEDED is a local path: nothing authenticates, and offering to store something would waste somebody's
  /// afternoon. MISSING_VALUE means a record exists and its value does not.
  final String outcome;

  /// The record that would be used.
  final CredentialRecord? record;

  /// The instance the need maps to, also for NO_CREDENTIAL; absent for INSTANCE_UNKNOWN, INSTANCE_AMBIGUOUS and
  /// NOT_NEEDED.
  final CredentialInstance? instance;

  final List<String> collidesWith;

  /// What to run on that machine to fix it, as arguments. Empty when nothing would help.
  final List<String> storeCommand;

  /// What that command needs on its standard input, or "". See CredentialDeclare.
  final String storeStdin;

  /// One sentence for a person.
  final String detail;

  Map<String, Object?> toJson() => {
    'outcome': outcome,
    'record': ?record?.toJson(),
    'instance': ?instance?.toJson(),
    'collidesWith': collidesWith,
    'storeCommand': storeCommand,
    'storeStdin': storeStdin,
    'detail': detail,
  };

  @override
  String toString() =>
      'CredentialCheckAnswer(outcome, record, instance, collidesWith, storeCommand, storeStdin, detail)';
}

/// The request of CredentialCheck.
final class CredentialCheckRequest {
  const CredentialCheckRequest({required this.need});

  factory CredentialCheckRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialCheckRequest(need: members.required('need', Need.fromJson));
  }

  final Need need;

  Map<String, Object?> toJson() => {'need': need.toJson()};

  @override
  String toString() => 'CredentialCheckRequest(need)';
}

/// The answer of CredentialDeclare.
final class CredentialDeclareAnswer {
  const CredentialDeclareAnswer({
    required this.record,
    required this.storeCommand,
    required this.storeStdin,
    required this.replaced,
    required this.recorded,
    required this.outcome,
    this.collidesWith,
    required this.identity,
    required this.detail,
  });

  factory CredentialDeclareAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialDeclareAnswer(
      record: members.required('record', CredentialRecord.fromJson),
      storeCommand: members.required('storeCommand', Members.listOf(Members.text)),
      storeStdin: members.required('storeStdin', Members.text),
      replaced: members.required('replaced', Members.flag),
      recorded: members.required('recorded', Members.flag),
      outcome: members.required('outcome', Members.text),
      collidesWith: members.optional('collidesWith', Members.text),
      identity: members.required('identity', Members.text),
      detail: members.required('detail', Members.text),
    );
  }

  /// The record as it was or would be written.
  final CredentialRecord record;

  /// What to run ON THAT MACHINE to store the value, as ARGUMENTS rather than a string: a client runs it over ssh and
  /// should never have to split a command line it did not write. Empty when there is nothing to store.
  final List<String> storeCommand;

  /// What that command needs on its standard input, in words: the secret alone, or "the private key file" for an ssh
  /// key, which cannot be typed.
  final String storeStdin;

  /// Whether this replaced the record of the same id. Declaring twice is not an error - a wizard run again must land in
  /// the same place - so this is how an interface says "updated".
  final bool replaced;

  /// Whether anything was written. False for a dry run and for MISSING_VALUE.
  final bool recorded;

  /// READY, MISSING_VALUE, ACCOUNT_DIFFERS ('identity' names the account the instance answered), COLLIDES (another
  /// record answers the same need: 'collidesWith'), ADAPTER_UNKNOWN, SERVICE_UNKNOWN, FUNCTION_UNKNOWN,
  /// INSTANCE_UNKNOWN (the adapter serves no instance at that address), KIND_REFUSED (the service does not take that
  /// kind), ID_INVALID, NO_VAULT, VAULT_LOCKED, EXPIRED or KEY_REFUSED. Read as a string.
  ///
  /// NO_VAULT is not MISSING_VALUE: there is nowhere to put anything yet, so 'porelo vault init' comes first.
  /// KEY_REFUSED means the host turned this key, or the instance this token, away.
  final String outcome;

  /// The id of the record this one collides with, for COLLIDES.
  final String? collidesWith;

  /// Who the instance says the credential acts as - "Hi fuinorg/utils4j!" for an ssh key, a login for a token - or what
  /// it refused with; "" when nothing could be asked.
  final String identity;

  /// One sentence for a person.
  final String detail;

  Map<String, Object?> toJson() => {
    'record': record.toJson(),
    'storeCommand': storeCommand,
    'storeStdin': storeStdin,
    'replaced': replaced,
    'recorded': recorded,
    'outcome': outcome,
    'collidesWith': ?collidesWith,
    'identity': identity,
    'detail': detail,
  };

  @override
  String toString() =>
      'CredentialDeclareAnswer(record, storeCommand, storeStdin, replaced, recorded, outcome, collidesWith, identity, detail)';
}

/// The request of CredentialDeclare.
final class CredentialDeclareRequest {
  const CredentialDeclareRequest({
    required this.id,
    required this.instance,
    this.exception,
    required this.holder,
    this.account,
    required this.kind,
    this.parameters,
    this.source,
    this.location,
    this.fromFile,
    this.dryRun,
  });

  factory CredentialDeclareRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialDeclareRequest(
      id: members.required('id', Members.text),
      instance: members.required('instance', CredentialInstance.fromJson),
      exception: members.optional('exception', CredentialException.fromJson),
      holder: members.required('holder', CredentialHolder.fromJson),
      account: members.optional('account', Members.text),
      kind: members.required('kind', Members.text),
      parameters: members.optional('parameters', Members.mapOf(Members.text)),
      source: members.optional('source', Members.text),
      location: members.optional('location', Members.text),
      fromFile: members.optional('fromFile', Members.text),
      dryRun: members.optional('dryRun', Members.flag),
    );
  }

  /// The record's id. The same id again replaces its record.
  final String id;

  final CredentialInstance instance;

  final CredentialException? exception;

  final CredentialHolder holder;

  /// The account's login the credential must act as. Absent: whatever the instance answers.
  final String? account;

  final String kind;

  final Map<String, String>? parameters;

  /// VAULT (the default), FILE, ENVIRONMENT or AGENT.
  final String? source;

  /// For FILE the path, for ENVIRONMENT the variable, for AGENT one SHA256 fingerprint or public key line (absent:
  /// every agent key). Absent for VAULT.
  final String? location;

  /// A file ON THAT MACHINE the value is in. Only with source VAULT, and only a convenience: the answer's storeCommand
  /// then reads that file instead of asking for the value to be piped, so "use the key that is already here" is one
  /// command a client runs unchanged. Nothing is read here.
  final String? fromFile;

  /// Says what declaring this would do, and writes NOTHING. Every refusal a real declaration gives. For an ssh key it
  /// also asks the forge who that key logs in as - see 'identity'.
  final bool? dryRun;

  Map<String, Object?> toJson() => {
    'id': id,
    'instance': instance.toJson(),
    'exception': ?exception?.toJson(),
    'holder': holder.toJson(),
    'account': ?account,
    'kind': kind,
    'parameters': ?parameters,
    'source': ?source,
    'location': ?location,
    'fromFile': ?fromFile,
    'dryRun': ?dryRun,
  };

  @override
  String toString() =>
      'CredentialDeclareRequest(id, instance, exception, holder, account, kind, parameters, source, location, fromFile, dryRun)';
}

/// The one service, and optionally the functions of it, a record is narrowed to. Absent on a record that serves every
/// service of its instance.
final class CredentialException {
  const CredentialException({required this.service, required this.functions});

  factory CredentialException.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialException(
      service: members.required('service', Members.text),
      functions: members.required('functions', Members.listOf(Members.text)),
    );
  }

  /// A service of the instance's adapter: "review", "build", ... or "git", which Porelo's own git adapter serves at
  /// every instance whose adapter's describe names a git address (a push key of forge-a@https://forge.example/ is
  /// {service: git, functions: [push]}, kind ssh-key).
  final String service;

  /// Functions of that service as its describe names them; empty for all of them.
  final List<String> functions;

  Map<String, Object?> toJson() => {'service': service, 'functions': functions};

  @override
  String toString() => 'CredentialException(service, functions)';
}

/// The answer of CredentialForget.
final class CredentialForgetAnswer {
  const CredentialForgetAnswer({required this.forgotten, required this.leftBehind});

  factory CredentialForgetAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialForgetAnswer(
      forgotten: members.required('forgotten', Members.flag),
      leftBehind: members.required('leftBehind', Members.text),
    );
  }

  /// Whether a record was there to forget.
  final bool forgotten;

  /// What still holds a value, so an interface can offer the second step rather than implying the secret is gone. ""
  /// when nothing does.
  final String leftBehind;

  Map<String, Object?> toJson() => {'forgotten': forgotten, 'leftBehind': leftBehind};

  @override
  String toString() => 'CredentialForgetAnswer(forgotten, leftBehind)';
}

/// The request of CredentialForget.
final class CredentialForgetRequest {
  const CredentialForgetRequest({required this.id});

  factory CredentialForgetRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialForgetRequest(id: members.required('id', Members.text));
  }

  /// The record's id, as CredentialRecord gives it.
  final String id;

  Map<String, Object?> toJson() => {'id': id};

  @override
  String toString() => 'CredentialForgetRequest(id)';
}

/// The answer of CredentialReceiver.
final class CredentialReceiverAnswer {
  const CredentialReceiverAnswer({required this.outcome, required this.key, required this.until});

  factory CredentialReceiverAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialReceiverAnswer(
      outcome: members.required('outcome', Members.text),
      key: members.required('key', Members.text),
      until: members.required('until', Members.text),
    );
  }

  /// READY, or VAULT_LOCKED: no key is made for a vault that could not store what it receives.
  final String outcome;

  /// The public half, 32 bytes base64. "" unless READY.
  final String key;

  /// When the key ends, an instant. "" unless READY.
  final String until;

  Map<String, Object?> toJson() => {'outcome': outcome, 'key': key, 'until': until};

  @override
  String toString() => 'CredentialReceiverAnswer(outcome, key, until)';
}

/// The request of CredentialReceiver.
final class CredentialReceiverRequest {
  const CredentialReceiverRequest();

  factory CredentialReceiverRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const CredentialReceiverRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'CredentialReceiverRequest()';
}

/// One credential this machine may use, described without its secret.
///
/// The record is NOT secret: what exists, where, for whom, of what kind, under which id. That is why an interface may
/// write one (CredentialDeclare) while no value ever crosses this socket. These fields are bound to the secret in the
/// vault, by a SHA-256 stored beside it: id, instance, exception, holder, account (id and login), kind, parameters, the
/// names in carried and, for a VAULT record, source. expires, confirmed, protected, present and, outside the vault,
/// location are not bound. A record whose bound fields were changed in credentials.yml after it was stored is refused
/// by name at its next use (FIELDS_CHANGED), and its secret stays in the vault. The secret is not carried to another
/// vault: SealCredential refuses a 'credential/' name.
final class CredentialRecord {
  const CredentialRecord({
    required this.id,
    required this.instance,
    this.forgeName,
    this.exception,
    required this.holder,
    this.account,
    required this.kind,
    required this.parameters,
    required this.carried,
    required this.source,
    this.location,
    required this.protected,
    required this.present,
    this.expires,
    required this.confirmed,
  });

  factory CredentialRecord.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialRecord(
      id: members.required('id', Members.text),
      instance: members.required('instance', CredentialInstance.fromJson),
      forgeName: members.optional('forgeName', Members.text),
      exception: members.optional('exception', CredentialException.fromJson),
      holder: members.required('holder', CredentialHolder.fromJson),
      account: members.optional('account', CredentialAccount.fromJson),
      kind: members.required('kind', Members.text),
      parameters: members.required('parameters', Members.mapOf(Members.text)),
      carried: members.required('carried', Members.listOf(Members.text)),
      source: members.required('source', Members.text),
      location: members.optional('location', Members.text),
      protected: members.required('protected', Members.flag),
      present: members.required('present', Members.flag),
      expires: members.optional('expires', Members.text),
      confirmed: members.required('confirmed', Members.flag),
    );
  }

  /// The record's own name, given by the person and unique on this machine: [a-z][a-z0-9-]{0,62}.
  final String id;

  final CredentialInstance instance;

  /// As AdapterInstance.forgeName, for this instance's adapter.
  final String? forgeName;

  final CredentialException? exception;

  final CredentialHolder holder;

  /// Absent when nobody named the account and the instance was not asked.
  final CredentialAccount? account;

  /// As adapters spell it in a describe's credentialKinds: token, ssh-key, basic, header, ... Compared with a service's
  /// credentialKinds as a plain string; a new one is never an error.
  final String kind;

  /// The kind's values that are not secret, by name: a basic credential's 'user', a header credential's 'header' (the
  /// header's name); a kind that has none sends an empty map.
  final Map<String, String> parameters;

  /// The names of the values carried beside the secret, which the vault holds; never the values.
  final List<String> carried;

  /// VAULT, FILE, ENVIRONMENT or AGENT.
  ///
  /// FILE and ENVIRONMENT point at something this machine did not create and does not protect - a key in ~/.ssh, a
  /// token already exported - which is what somebody working on their own computer wants, and is a state to SHOW rather
  /// than a fault. AGENT reads nothing at all: the command inherits the account's own ssh-agent.
  final String source;

  /// Where the value is outside the vault: the path for FILE, the variable's name for ENVIRONMENT, the SHA256:
  /// fingerprint for AGENT (absent for every agent key). Absent for VAULT.
  final String? location;

  /// Whether the secret is somewhere this machine encrypts and can shut. False for FILE, ENVIRONMENT and AGENT. Show
  /// it; do not refuse it.
  final bool protected;

  /// Whether the secret is actually there right now: an entry in the vault, a readable file, a set variable. False with
  /// a shut vault only tells you the vault is shut - read 'readable' too.
  final bool present;

  /// When the secret stops working, RFC 3339, or absent. A machine that knows this refuses first and says what to run,
  /// instead of letting the destination answer 401.
  final String? expires;

  /// Whether the instance confirmed the account when the credential was stored. False where the adapter does not serve
  /// the question; shown, never refused.
  final bool confirmed;

  Map<String, Object?> toJson() => {
    'id': id,
    'instance': instance.toJson(),
    'forgeName': ?forgeName,
    'exception': ?exception?.toJson(),
    'holder': holder.toJson(),
    'account': ?account?.toJson(),
    'kind': kind,
    'parameters': parameters,
    'carried': carried,
    'source': source,
    'location': ?location,
    'protected': protected,
    'present': present,
    'expires': ?expires,
    'confirmed': confirmed,
  };

  @override
  String toString() =>
      'CredentialRecord(id, instance, forgeName, exception, holder, account, kind, parameters, carried, source, location, protected, present, expires, confirmed)';
}

/// The answer of CredentialRemove.
final class CredentialRemoveAnswer {
  const CredentialRemoveAnswer();

  factory CredentialRemoveAnswer.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const CredentialRemoveAnswer();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'CredentialRemoveAnswer()';
}

/// The request of CredentialRemove.
final class CredentialRemoveRequest {
  const CredentialRemoveRequest({required this.name});

  factory CredentialRemoveRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialRemoveRequest(name: members.required('name', Members.text));
  }

  /// The entry, as Credentials names it.
  final String name;

  Map<String, Object?> toJson() => {'name': name};

  @override
  String toString() => 'CredentialRemoveRequest(name)';
}

/// The answer of CredentialReplace.
final class CredentialReplaceAnswer {
  const CredentialReplaceAnswer({required this.changed});

  factory CredentialReplaceAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialReplaceAnswer(changed: members.required('changed', Members.flag));
  }

  /// Whether the vault was written; false when the entry already held exactly this.
  final bool changed;

  Map<String, Object?> toJson() => {'changed': changed};

  @override
  String toString() => 'CredentialReplaceAnswer(changed)';
}

/// The request of CredentialReplace.
final class CredentialReplaceRequest {
  const CredentialReplaceRequest({required this.name, required this.value});

  factory CredentialReplaceRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialReplaceRequest(
      name: members.required('name', Members.text),
      value: members.required('value', Members.text),
    );
  }

  /// The entry, as Credentials names it.
  final String name;

  /// The new secret. A private key is kept as 'porelo vault put' keeps it, and read back first.
  final String value;

  Map<String, Object?> toJson() => {'name': name, 'value': value};

  @override
  String toString() => 'CredentialReplaceRequest(name, value)';
}

/// The answer of Credentials.
final class CredentialsAnswer {
  const CredentialsAnswer({
    required this.vault,
    required this.exists,
    required this.credentials,
    required this.readable,
    required this.records,
  });

  factory CredentialsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CredentialsAnswer(
      vault: members.required('vault', Members.text),
      exists: members.required('exists', Members.flag),
      credentials: members.required('credentials', Members.listOf(Credential.fromJson)),
      readable: members.required('readable', Members.flag),
      records: members.required('records', Members.listOf(CredentialRecord.fromJson)),
    );
  }

  /// Where the vault file is.
  final String vault;

  /// Whether that file exists.
  final bool exists;

  final List<Credential> credentials;

  /// Whether the list can be believed. The vault opens only if its passphrase is already in the kernel keyring - a
  /// daemon has no terminal to ask at - so an empty list from a locked vault and an empty list from an empty vault are
  /// different things an interface must not conflate. False means locked or undecryptable, and only then is there a
  /// passphrase to ask for. A vault that does not exist yet is readable and empty: there is nothing to unlock.
  final bool readable;

  /// The credential records: what this machine may use where, for whom, which is a different list from the one above.
  /// Readable with the vault shut, because a record holds no secret - which is what lets an interface say "a credential
  /// for this instance is recorded, unlock the vault" instead of "nothing is here".
  final List<CredentialRecord> records;

  Map<String, Object?> toJson() => {
    'vault': vault,
    'exists': exists,
    'credentials': [for (final e1 in credentials) e1.toJson()],
    'readable': readable,
    'records': [for (final e1 in records) e1.toJson()],
  };

  @override
  String toString() => 'CredentialsAnswer(vault, exists, credentials, readable, records)';
}

/// The request of Credentials.
final class CredentialsRequest {
  const CredentialsRequest();

  factory CredentialsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const CredentialsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'CredentialsRequest()';
}

/// A service a credential is for that is not a model provider: where it is, and where its key goes.
final class Destination {
  const Destination({
    required this.name,
    required this.label,
    required this.upstream,
    required this.authHeader,
    required this.authPrefix,
    required this.authQuery,
    required this.file,
    required this.packaged,
    required this.inForce,
  });

  factory Destination.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Destination(
      name: members.required('name', Members.text),
      label: members.required('label', Members.text),
      upstream: members.required('upstream', Members.text),
      authHeader: members.required('authHeader', Members.text),
      authPrefix: members.required('authPrefix', Members.text),
      authQuery: members.required('authQuery', Members.text),
      file: members.required('file', Members.text),
      packaged: members.required('packaged', Members.flag),
      inForce: members.required('inForce', Members.flag),
    );
  }

  final String name;

  final String label;

  /// Where requests go, https.
  final String upstream;

  /// The header the key goes in, and the text before it.
  final String authHeader;

  final String authPrefix;

  /// The URL parameter the key goes in instead of the header, or "" for the header.
  final String authQuery;

  /// The file that declares it.
  final String file;

  /// Whether a package installed it. A packaged one cannot be changed or removed here; writing one of the same name
  /// puts the user's own in its place.
  final bool packaged;

  /// Whether it is the one in force for its name. A packaged one the user's own takes the place of is listed too, with
  /// this false.
  final bool inForce;

  Map<String, Object?> toJson() => {
    'name': name,
    'label': label,
    'upstream': upstream,
    'authHeader': authHeader,
    'authPrefix': authPrefix,
    'authQuery': authQuery,
    'file': file,
    'packaged': packaged,
    'inForce': inForce,
  };

  @override
  String toString() => 'Destination(name, label, upstream, authHeader, authPrefix, authQuery, file, packaged, inForce)';
}

/// The answer of Destination.
final class DestinationAnswer {
  const DestinationAnswer({required this.destination});

  factory DestinationAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DestinationAnswer(destination: members.required('destination', Destination.fromJson));
  }

  final Destination destination;

  Map<String, Object?> toJson() => {'destination': destination.toJson()};

  @override
  String toString() => 'DestinationAnswer(destination)';
}

/// The request of Destination.
final class DestinationRequest {
  const DestinationRequest({required this.name});

  factory DestinationRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DestinationRequest(name: members.required('name', Members.text));
  }

  final String name;

  Map<String, Object?> toJson() => {'name': name};

  @override
  String toString() => 'DestinationRequest(name)';
}

/// The answer of Destinations.
final class DestinationsAnswer {
  const DestinationsAnswer({required this.destinations});

  factory DestinationsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return DestinationsAnswer(destinations: members.required('destinations', Members.listOf(Destination.fromJson)));
  }

  final List<Destination> destinations;

  Map<String, Object?> toJson() => {
    'destinations': [for (final e1 in destinations) e1.toJson()],
  };

  @override
  String toString() => 'DestinationsAnswer(destinations)';
}

/// The request of Destinations.
final class DestinationsRequest {
  const DestinationsRequest();

  factory DestinationsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const DestinationsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'DestinationsRequest()';
}

/// The answer of EnrollDevice.
final class EnrollDeviceAnswer {
  const EnrollDeviceAnswer({required this.outcome, this.slot, required this.detail});

  factory EnrollDeviceAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EnrollDeviceAnswer(
      outcome: members.required('outcome', Members.text),
      slot: members.optional('slot', Keyslot.fromJson),
      detail: members.required('detail', Members.text),
    );
  }

  /// ENROLLED, ALREADY_ENROLLED, UNKNOWN_STORAGE, BAD_SHARE, VAULT_LOCKED, VAULT_WITHOUT_KEYSLOTS or FAILED.
  final String outcome;

  final Keyslot? slot;

  final String detail;

  Map<String, Object?> toJson() => {'outcome': outcome, 'slot': ?slot?.toJson(), 'detail': detail};

  @override
  String toString() => 'EnrollDeviceAnswer(outcome, slot, detail)';
}

/// The request of EnrollDevice.
final class EnrollDeviceRequest {
  const EnrollDeviceRequest({required this.name, required this.share, required this.storage});

  factory EnrollDeviceRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EnrollDeviceRequest(
      name: members.required('name', Members.text),
      share: members.required('share', Members.text),
      storage: members.required('storage', Members.text),
    );
  }

  /// What to call the device in a list.
  final String name;

  /// 32 random bytes, base64. The device generates them and keeps them in its platform's keystore.
  final String share;

  /// USER_SCOPED, APPLICATION_SCOPED, FIDO2 or TPM2.
  final String storage;

  Map<String, Object?> toJson() => {'name': name, 'share': share, 'storage': storage};

  @override
  String toString() => 'EnrollDeviceRequest(name, share, storage)';
}

/// The answer of ForgetHostVaultShare.
final class ForgetHostVaultShareAnswer {
  const ForgetHostVaultShareAnswer({required this.wasHeld});

  factory ForgetHostVaultShareAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ForgetHostVaultShareAnswer(wasHeld: members.required('wasHeld', Members.flag));
  }

  final bool wasHeld;

  Map<String, Object?> toJson() => {'wasHeld': wasHeld};

  @override
  String toString() => 'ForgetHostVaultShareAnswer(wasHeld)';
}

/// The request of ForgetHostVaultShare.
final class ForgetHostVaultShareRequest {
  const ForgetHostVaultShareRequest({required this.vault});

  factory ForgetHostVaultShareRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ForgetHostVaultShareRequest(vault: members.required('vault', Members.text));
  }

  final String vault;

  Map<String, Object?> toJson() => {'vault': vault};

  @override
  String toString() => 'ForgetHostVaultShareRequest(vault)';
}

/// The answer of HostIdentities.
final class HostIdentitiesAnswer {
  const HostIdentitiesAnswer({required this.hosts});

  factory HostIdentitiesAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostIdentitiesAnswer(hosts: members.required('hosts', Members.listOf(Members.text)));
  }

  final List<String> hosts;

  Map<String, Object?> toJson() => {'hosts': hosts};

  @override
  String toString() => 'HostIdentitiesAnswer(hosts)';
}

/// The request of HostIdentities.
final class HostIdentitiesRequest {
  const HostIdentitiesRequest();

  factory HostIdentitiesRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const HostIdentitiesRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'HostIdentitiesRequest()';
}

/// A host's identity: the keys a rented host is given again at each later rental, so that it is the same host to the
/// central forge and to every machine that pinned its host keys. The person's vault keeps one entry per host, encrypted
/// like every entry, under the reserved name host-identity/<host>; 'porelo vault put' and 'porelo vault remove',
/// CredentialReplace, CredentialRemove, SealCredential and ReceiveCredential refuse that name, Credentials never lists
/// it, and 'porelo vault clear' names each of its keys as left at the central forge.
///
/// Only the person's own socket reaches these methods: a task's socket never does, whatever its list says. A shut vault
/// answers VaultLocked. A value is checked whole when it is kept and its fields again on every read, and a refusal is
/// InvalidParameter naming the field, such as identity.repositories[0].key_id, never any part of a key; a field the
/// shape does not know is named by where it is, such as 'identity.repositories[0]: an unknown field', never by its
/// name.
///
/// A host's identity, at most 256 KiB written as JSON. Unknown fields are refused, and no text holds a control
/// character but the line breaks of a private key.
final class HostIdentity {
  const HostIdentity({
    required this.host,
    required this.organization,
    required this.repositories,
    required this.ssh_host_keys,
  });

  factory HostIdentity.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostIdentity(
      host: members.required('host', Members.text),
      organization: members.required('organization', HostIdentityKey.fromJson),
      repositories: members.required('repositories', Members.listOf(HostIdentityRepository.fromJson)),
      ssh_host_keys: members.required('ssh_host_keys', Members.listOf(HostIdentitySshKey.fromJson)),
    );
  }

  /// The host, as its card names it; the same as the call's host.
  final String host;

  /// The organization's read key, registered at the central forge as 'porelo host read key <fingerprint>'.
  final HostIdentityKey organization;

  /// At most 256, each project's repository once.
  final List<HostIdentityRepository> repositories;

  /// One to three, one of each type.
  final List<HostIdentitySshKey> ssh_host_keys;

  Map<String, Object?> toJson() => {
    'host': host,
    'organization': organization.toJson(),
    'repositories': [for (final e1 in repositories) e1.toJson()],
    'ssh_host_keys': [for (final e1 in ssh_host_keys) e1.toJson()],
  };

  @override
  String toString() => 'HostIdentity(host, organization, repositories, ssh_host_keys)';
}

/// The answer of HostIdentityKeep.
final class HostIdentityKeepAnswer {
  const HostIdentityKeepAnswer();

  factory HostIdentityKeepAnswer.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const HostIdentityKeepAnswer();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'HostIdentityKeepAnswer()';
}

/// The request of HostIdentityKeep.
final class HostIdentityKeepRequest {
  const HostIdentityKeepRequest({required this.host, required this.identity, this.replace});

  factory HostIdentityKeepRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostIdentityKeepRequest(
      host: members.required('host', Members.text),
      identity: members.required('identity', HostIdentity.fromJson),
      replace: members.optional('replace', Members.flag),
    );
  }

  /// The host, as its card names it.
  final String host;

  final HostIdentity identity;

  /// Replaces whatever is kept for the host.
  final bool? replace;

  Map<String, Object?> toJson() => {'host': host, 'identity': identity.toJson(), 'replace': ?replace};

  @override
  String toString() => 'HostIdentityKeepRequest(host, identity, replace)';
}

/// One key: an OpenSSH public key line, 'ssh-ed25519 AAAA... comment', and its private half.
final class HostIdentityKey {
  const HostIdentityKey({required this.public, this.private});

  factory HostIdentityKey.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostIdentityKey(
      public: members.required('public', Members.text),
      private: members.optional('private', Members.text),
    );
  }

  final String public;

  /// One unencrypted OpenSSH private key whose public half is public. Absent in HostIdentityPublic.
  final String? private;

  Map<String, Object?> toJson() => {'public': public, 'private': ?private};

  @override
  String toString() => 'HostIdentityKey(public, private)';
}

/// The answer of HostIdentityPublic.
final class HostIdentityPublicAnswer {
  const HostIdentityPublicAnswer({required this.identity});

  factory HostIdentityPublicAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostIdentityPublicAnswer(identity: members.required('identity', HostIdentity.fromJson));
  }

  final HostIdentity identity;

  Map<String, Object?> toJson() => {'identity': identity.toJson()};

  @override
  String toString() => 'HostIdentityPublicAnswer(identity)';
}

/// The request of HostIdentityPublic.
final class HostIdentityPublicRequest {
  const HostIdentityPublicRequest({required this.host});

  factory HostIdentityPublicRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostIdentityPublicRequest(host: members.required('host', Members.text));
  }

  final String host;

  Map<String, Object?> toJson() => {'host': host};

  @override
  String toString() => 'HostIdentityPublicRequest(host)';
}

/// The answer of HostIdentityRead.
final class HostIdentityReadAnswer {
  const HostIdentityReadAnswer({required this.identity});

  factory HostIdentityReadAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostIdentityReadAnswer(identity: members.required('identity', HostIdentity.fromJson));
  }

  final HostIdentity identity;

  Map<String, Object?> toJson() => {'identity': identity.toJson()};

  @override
  String toString() => 'HostIdentityReadAnswer(identity)';
}

/// The request of HostIdentityRead.
final class HostIdentityReadRequest {
  const HostIdentityReadRequest({required this.host});

  factory HostIdentityReadRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostIdentityReadRequest(host: members.required('host', Members.text));
  }

  final String host;

  Map<String, Object?> toJson() => {'host': host};

  @override
  String toString() => 'HostIdentityReadRequest(host)';
}

/// A repository's read key, registered at the central forge as the project's migration registered it.
final class HostIdentityRepository {
  const HostIdentityRepository({
    required this.project,
    required this.repository,
    required this.address,
    required this.key_id,
    required this.title,
    required this.public,
    this.private,
  });

  factory HostIdentityRepository.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostIdentityRepository(
      project: members.required('project', Members.text),
      repository: members.required('repository', Members.text),
      address: members.required('address', Members.text),
      key_id: members.required('key_id', Members.whole),
      title: members.required('title', Members.text),
      public: members.required('public', Members.text),
      private: members.optional('private', Members.text),
    );
  }

  /// The project, as the host names it.
  final String project;

  /// The repository at the central forge.
  final String repository;

  /// Its address at the central forge, https or ssh and without a credential, at the organization's own forge.
  final String address;

  /// The deploy key's id at the central forge, above 0.
  final int key_id;

  /// 'porelo host <host> project <project>', exactly.
  final String title;

  final String public;

  /// As HostIdentityKey's private.
  final String? private;

  Map<String, Object?> toJson() => {
    'project': project,
    'repository': repository,
    'address': address,
    'key_id': key_id,
    'title': title,
    'public': public,
    'private': ?private,
  };

  @override
  String toString() => 'HostIdentityRepository(project, repository, address, key_id, title, public, private)';
}

/// One of the host's SSH host keys.
final class HostIdentitySshKey {
  const HostIdentitySshKey({required this.type, required this.public, this.private});

  factory HostIdentitySshKey.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostIdentitySshKey(
      type: members.required('type', Members.text),
      public: members.required('public', Members.text),
      private: members.optional('private', Members.text),
    );
  }

  /// ed25519, ecdsa or rsa, the key's own algorithm; each at most once.
  final String type;

  final String public;

  /// As HostIdentityKey's private.
  final String? private;

  Map<String, Object?> toJson() => {'type': type, 'public': public, 'private': ?private};

  @override
  String toString() => 'HostIdentitySshKey(type, public, private)';
}

/// The answer of HostVaultShare.
final class HostVaultShareAnswer {
  const HostVaultShareAnswer({required this.open});

  factory HostVaultShareAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostVaultShareAnswer(open: members.required('open', Members.flag));
  }

  final bool open;

  Map<String, Object?> toJson() => {'open': open};

  @override
  String toString() => 'HostVaultShareAnswer(open)';
}

/// The request of HostVaultShare.
final class HostVaultShareRequest {
  const HostVaultShareRequest({required this.vault});

  factory HostVaultShareRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HostVaultShareRequest(vault: members.required('vault', Members.text));
  }

  final String vault;

  Map<String, Object?> toJson() => {'vault': vault};

  @override
  String toString() => 'HostVaultShareRequest(vault)';
}

/// The answer of ImportCredential.
final class ImportCredentialAnswer {
  const ImportCredentialAnswer({
    required this.outcome,
    required this.name,
    required this.type,
    required this.length,
    required this.source,
    required this.detail,
  });

  factory ImportCredentialAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ImportCredentialAnswer(
      outcome: members.required('outcome', Members.text),
      name: members.required('name', Members.text),
      type: members.required('type', Members.text),
      length: members.required('length', Members.whole),
      source: members.required('source', Members.text),
      detail: members.required('detail', Members.text),
    );
  }

  /// IMPORTED, SIGN_IN_INSTEAD, NO_SUCH_AGENT, NO_CONFIG_DIRECTORY, NOTHING_TO_IMPORT, VAULT_LOCKED, WRONG_PROVIDER or
  /// FAILED.
  ///
  /// SIGN_IN_INSTEAD stores nothing: the agent holds a sign-in that ends, such as a subscription's, not an API key. A
  /// copy of it cannot be renewed, so the person signs in for Porelo instead; 'detail' names the way that works on this
  /// machine, or says that no installed agent signs in to that provider.
  ///
  /// NOTHING_TO_IMPORT is the ordinary case rather than a fault: the agent is installed and nobody has logged in with
  /// it here yet. VAULT_LOCKED is not a missing credential and must not be shown as one - it is "we cannot tell you
  /// until you unlock it at the machine". WRONG_PROVIDER stores nothing: this agent cannot drive that provider, or its
  /// answer named another or none.
  final String outcome;

  /// The vault key it was stored under. "" when nothing was stored.
  final String name;

  /// The kind, as the agent recorded it. "" when nothing was stored.
  final String type;

  /// How many characters arrived, so somebody can see that it worked without seeing what worked. Never the value. 0
  /// when nothing was stored.
  final int length;

  /// The file it was read from, on the daemon's machine. "" when nothing was stored.
  final String source;

  /// Why it failed, how to sign in with SIGN_IN_INSTEAD, or a warning about what was stored - a credential that looks
  /// like a placeholder, or one a task will refuse. "" when there is nothing to say.
  final String detail;

  Map<String, Object?> toJson() => {
    'outcome': outcome,
    'name': name,
    'type': type,
    'length': length,
    'source': source,
    'detail': detail,
  };

  @override
  String toString() => 'ImportCredentialAnswer(outcome, name, type, length, source, detail)';
}

/// The request of ImportCredential.
final class ImportCredentialRequest {
  const ImportCredentialRequest({this.agent, this.configDirectory, this.provider});

  factory ImportCredentialRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ImportCredentialRequest(
      agent: members.optional('agent', Members.text),
      configDirectory: members.optional('configDirectory', Members.text),
      provider: members.optional('provider', Members.text),
    );
  }

  /// Which agent to import from. Omit when only one is installed.
  final String? agent;

  /// Where it keeps its credentials. Omit for what the agent declares.
  final String? configDirectory;

  /// The provider whose API key to import, stored under that name. Omit for the one the agent answers, which is stored
  /// under the provider it names, or else under its default.
  final String? provider;

  Map<String, Object?> toJson() => {'agent': ?agent, 'configDirectory': ?configDirectory, 'provider': ?provider};

  @override
  String toString() => 'ImportCredentialRequest(agent, configDirectory, provider)';
}

/// One API key an installed agent holds on this machine, by name only.
final class ImportableCredential {
  const ImportableCredential({required this.agent, required this.provider, required this.kind});

  factory ImportableCredential.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ImportableCredential(
      agent: members.required('agent', Members.text),
      provider: members.required('provider', Members.text),
      kind: members.required('kind', Members.text),
    );
  }

  /// The agent, as Agents names it.
  final String agent;

  /// The provider it is for, as Providers names it; "" for an agent that is not brokered.
  final String provider;

  /// Its kind: always api-key, as only an API key can be taken over.
  final String kind;

  Map<String, Object?> toJson() => {'agent': agent, 'provider': provider, 'kind': kind};

  @override
  String toString() => 'ImportableCredential(agent, provider, kind)';
}

/// The answer of ImportableCredentials.
final class ImportableCredentialsAnswer {
  const ImportableCredentialsAnswer({required this.rows});

  factory ImportableCredentialsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ImportableCredentialsAnswer(rows: members.required('rows', Members.listOf(ImportableCredential.fromJson)));
  }

  final List<ImportableCredential> rows;

  Map<String, Object?> toJson() => {
    'rows': [for (final e1 in rows) e1.toJson()],
  };

  @override
  String toString() => 'ImportableCredentialsAnswer(rows)';
}

/// The request of ImportableCredentials.
final class ImportableCredentialsRequest {
  const ImportableCredentialsRequest();

  factory ImportableCredentialsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const ImportableCredentialsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'ImportableCredentialsRequest()';
}

/// The answer of KeepHostVaultShare.
final class KeepHostVaultShareAnswer {
  const KeepHostVaultShareAnswer();

  factory KeepHostVaultShareAnswer.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const KeepHostVaultShareAnswer();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'KeepHostVaultShareAnswer()';
}

/// The request of KeepHostVaultShare.
final class KeepHostVaultShareRequest {
  const KeepHostVaultShareRequest({required this.vault, required this.share});

  factory KeepHostVaultShareRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return KeepHostVaultShareRequest(
      vault: members.required('vault', Members.text),
      share: members.required('share', Members.text),
    );
  }

  final String vault;

  final String share;

  Map<String, Object?> toJson() => {'vault': vault, 'share': share};

  @override
  String toString() => 'KeepHostVaultShareRequest(vault, share)';
}

/// One way to open the vault.
final class Keyslot {
  const Keyslot({
    required this.id,
    required this.name,
    required this.storage,
    required this.enrolled,
    required this.lastUsed,
    required this.self,
    required this.recovery,
  });

  factory Keyslot.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Keyslot(
      id: members.required('id', Members.text),
      name: members.required('name', Members.text),
      storage: members.required('storage', Members.text),
      enrolled: members.required('enrolled', Members.text),
      lastUsed: members.required('lastUsed', Members.text),
      self: members.required('self', Members.flag),
      recovery: members.required('recovery', Members.flag),
    );
  }

  /// Assigned by the node and kept by the device beside its share. Not derived from the share: the node discards that
  /// at enrollment and could derive nothing from it later.
  final String id;

  /// What a person called this device. Shown in a list; never an identifier.
  final String name;

  /// USER_SCOPED, APPLICATION_SCOPED, FIDO2 or TPM2, as the device declared it. Recorded, not verified - this machine
  /// cannot check what another one does with its own keystore.
  final String storage;

  final String enrolled;

  /// "" when it has not been used since it was enrolled.
  final String lastUsed;

  /// True only for the slot whose share this machine is currently holding, so a list can mark "this device". About the
  /// session, not about the file.
  final bool self;

  /// True for the passphrase, which is keyslot 0, is recovery only, and is not a device.
  final bool recovery;

  Map<String, Object?> toJson() => {
    'id': id,
    'name': name,
    'storage': storage,
    'enrolled': enrolled,
    'lastUsed': lastUsed,
    'self': self,
    'recovery': recovery,
  };

  @override
  String toString() => 'Keyslot(id, name, storage, enrolled, lastUsed, self, recovery)';
}

/// The answer of Keyslots.
final class KeyslotsAnswer {
  const KeyslotsAnswer({required this.slots});

  factory KeyslotsAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return KeyslotsAnswer(slots: members.required('slots', Members.listOf(Keyslot.fromJson)));
  }

  final List<Keyslot> slots;

  Map<String, Object?> toJson() => {
    'slots': [for (final e1 in slots) e1.toJson()],
  };

  @override
  String toString() => 'KeyslotsAnswer(slots)';
}

/// The request of Keyslots.
final class KeyslotsRequest {
  const KeyslotsRequest();

  factory KeyslotsRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const KeyslotsRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'KeyslotsRequest()';
}

/// The answer of Lock.
final class LockAnswer {
  const LockAnswer({required this.keyring, required this.wasCached, required this.holding});

  factory LockAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LockAnswer(
      keyring: members.required('keyring', Members.flag),
      wasCached: members.required('wasCached', Members.flag),
      holding: members.required('holding', Members.whole),
    );
  }

  /// Whether the kernel keyring exists. A host share uses the daemon's locked memory instead.
  final bool keyring;

  /// Whether a cached way in was held and has now been dropped. False means it was already locked.
  final bool wasCached;

  /// Running tasks whose credential proxy already read the credential and holds it in its own memory, where locking
  /// cannot reach. Stopping them is what ends that. An interface reporting "locked" without this would be claiming more
  /// than happened.
  final int holding;

  Map<String, Object?> toJson() => {'keyring': keyring, 'wasCached': wasCached, 'holding': holding};

  @override
  String toString() => 'LockAnswer(keyring, wasCached, holding)';
}

/// The request of Lock.
final class LockRequest {
  const LockRequest({this.vault});

  factory LockRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LockRequest(vault: members.optional('vault', Members.text));
  }

  /// When supplied, must resolve to this daemon's vault.
  final String? vault;

  Map<String, Object?> toJson() => {'vault': ?vault};

  @override
  String toString() => 'LockRequest(vault)';
}

/// The answer of ReadHostVaultShare.
final class ReadHostVaultShareAnswer {
  const ReadHostVaultShareAnswer({required this.share});

  factory ReadHostVaultShareAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReadHostVaultShareAnswer(share: members.required('share', Members.text));
  }

  final String share;

  Map<String, Object?> toJson() => {'share': share};

  @override
  String toString() => 'ReadHostVaultShareAnswer(share)';
}

/// The request of ReadHostVaultShare.
final class ReadHostVaultShareRequest {
  const ReadHostVaultShareRequest({required this.vault});

  factory ReadHostVaultShareRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReadHostVaultShareRequest(vault: members.required('vault', Members.text));
  }

  final String vault;

  Map<String, Object?> toJson() => {'vault': vault};

  @override
  String toString() => 'ReadHostVaultShareRequest(vault)';
}

/// The answer of ReceiveCredential.
final class ReceiveCredentialAnswer {
  const ReceiveCredentialAnswer({required this.outcome, required this.detail});

  factory ReceiveCredentialAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReceiveCredentialAnswer(
      outcome: members.required('outcome', Members.text),
      detail: members.required('detail', Members.text),
    );
  }

  /// STORED, EXISTS (kept, as replace was false), RESERVED (a name Porelo keeps for itself, never stored by a carry),
  /// VAULT_LOCKED, NO_RECEIVER (no live key: used or past five minutes) or REFUSED (sealed to another key, or for
  /// another name or kind).
  final String outcome;

  /// Why it was not stored. "" when stored. Never the value.
  final String detail;

  Map<String, Object?> toJson() => {'outcome': outcome, 'detail': detail};

  @override
  String toString() => 'ReceiveCredentialAnswer(outcome, detail)';
}

/// The request of ReceiveCredential.
final class ReceiveCredentialRequest {
  const ReceiveCredentialRequest({required this.sealed, required this.name, required this.kind, required this.replace});

  factory ReceiveCredentialRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReceiveCredentialRequest(
      sealed: members.required('sealed', Members.text),
      name: members.required('name', Members.text),
      kind: members.required('kind', Members.text),
      replace: members.required('replace', Members.flag),
    );
  }

  /// As SealCredential answered it.
  final String sealed;

  /// The name to store it under, as SealCredential answered it; another name does not open.
  final String name;

  /// The kind, as SealCredential answered it; another kind does not open.
  final String kind;

  /// Whether an entry of that name already here is replaced.
  final bool replace;

  Map<String, Object?> toJson() => {'sealed': sealed, 'name': name, 'kind': kind, 'replace': replace};

  @override
  String toString() => 'ReceiveCredentialRequest(sealed, name, kind, replace)';
}

/// The answer of RemoveDestination.
final class RemoveDestinationAnswer {
  const RemoveDestinationAnswer({required this.removed, required this.file});

  factory RemoveDestinationAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RemoveDestinationAnswer(
      removed: members.required('removed', Members.flag),
      file: members.required('file', Members.text),
    );
  }

  final bool removed;

  final String file;

  Map<String, Object?> toJson() => {'removed': removed, 'file': file};

  @override
  String toString() => 'RemoveDestinationAnswer(removed, file)';
}

/// The request of RemoveDestination.
final class RemoveDestinationRequest {
  const RemoveDestinationRequest({required this.name});

  factory RemoveDestinationRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RemoveDestinationRequest(name: members.required('name', Members.text));
  }

  final String name;

  Map<String, Object?> toJson() => {'name': name};

  @override
  String toString() => 'RemoveDestinationRequest(name)';
}

/// The answer of RevokeKeyslot.
final class RevokeKeyslotAnswer {
  const RevokeKeyslotAnswer({required this.outcome, required this.remaining, required this.detail});

  factory RevokeKeyslotAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RevokeKeyslotAnswer(
      outcome: members.required('outcome', Members.text),
      remaining: members.required('remaining', Members.listOf(Keyslot.fromJson)),
      detail: members.required('detail', Members.text),
    );
  }

  /// REVOKED, NO_SUCH_SLOT, LAST_WAY_IN, VAULT_LOCKED, VAULT_WITHOUT_KEYSLOTS or FAILED.
  final String outcome;

  /// What can still open the vault afterwards, so a screen can say it without asking again.
  final List<Keyslot> remaining;

  final String detail;

  Map<String, Object?> toJson() => {
    'outcome': outcome,
    'remaining': [for (final e1 in remaining) e1.toJson()],
    'detail': detail,
  };

  @override
  String toString() => 'RevokeKeyslotAnswer(outcome, remaining, detail)';
}

/// The request of RevokeKeyslot.
final class RevokeKeyslotRequest {
  const RevokeKeyslotRequest({required this.id});

  factory RevokeKeyslotRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RevokeKeyslotRequest(id: members.required('id', Members.text));
  }

  final String id;

  Map<String, Object?> toJson() => {'id': id};

  @override
  String toString() => 'RevokeKeyslotRequest(id)';
}

/// The answer of SealCredential.
final class SealCredentialAnswer {
  const SealCredentialAnswer({
    required this.outcome,
    required this.sealed,
    required this.name,
    required this.kind,
    required this.detail,
  });

  factory SealCredentialAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SealCredentialAnswer(
      outcome: members.required('outcome', Members.text),
      sealed: members.required('sealed', Members.text),
      name: members.required('name', Members.text),
      kind: members.required('kind', Members.text),
      detail: members.required('detail', Members.text),
    );
  }

  /// SEALED, SIGN_IN_INSTEAD, NO_SUCH_ENTRY, RESERVED (a name Porelo keeps for itself, such as a task's entry or a
  /// host's identity, which Credentials never lists and nothing carries), VAULT_LOCKED, BAD_KEY (not a 32-byte X25519
  /// public key) or TOO_LARGE (sealed, more than 1 MiB, which no receiver opens). For what an agent holds also, as
  /// ImportCredential answers them: NO_SUCH_AGENT, NO_CONFIG_DIRECTORY, NOTHING_TO_IMPORT (the agent holds nothing
  /// here; the ordinary case, not a fault), WRONG_PROVIDER or FAILED; FAILED too when both name and agent or provider
  /// are given. Never VAULT_LOCKED for what an agent holds.
  ///
  /// SIGN_IN_INSTEAD seals nothing: what the agent holds, or the stored entry named, is a sign-in that ends, such as a
  /// subscription's, not an API key. The person signs in on the machine it was meant for instead, as 'detail' says.
  final String outcome;

  /// The sealed entry, base64. "" unless SEALED.
  final String sealed;

  /// The entry's name, as it is to be stored there: for an agent's API key the vault key ImportCredential would store
  /// it under. "" for one that was not read; once read, named even when the seal then fails (BAD_KEY, TOO_LARGE). With
  /// SIGN_IN_INSTEAD the name given, "" for an agent's own sign-in.
  final String name;

  /// The entry's kind, "" for none; ReceiveCredential needs it back unchanged.
  final String kind;

  /// Why it was not sealed. "" when sealed. Never the value.
  final String detail;

  Map<String, Object?> toJson() => {'outcome': outcome, 'sealed': sealed, 'name': name, 'kind': kind, 'detail': detail};

  @override
  String toString() => 'SealCredentialAnswer(outcome, sealed, name, kind, detail)';
}

/// The request of SealCredential.
final class SealCredentialRequest {
  const SealCredentialRequest({required this.key, this.name, this.agent, this.provider, this.configDirectory});

  factory SealCredentialRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SealCredentialRequest(
      key: members.required('key', Members.text),
      name: members.optional('name', Members.text),
      agent: members.optional('agent', Members.text),
      provider: members.optional('provider', Members.text),
      configDirectory: members.optional('configDirectory', Members.text),
    );
  }

  /// The receiving key, as CredentialReceiver answered it.
  final String key;

  /// The vault entry to seal, by name. Omit to seal an API key an agent holds.
  final String? name;

  /// The agent whose API key to seal, as ImportCredential takes it. Omit when only one is installed and a provider is
  /// given.
  final String? agent;

  /// The provider whose API key to seal, as ImportCredential takes it. Omit for the one the agent answers.
  final String? provider;

  /// Where the agent keeps its credentials. Omit for what the agent declares.
  final String? configDirectory;

  Map<String, Object?> toJson() => {
    'key': key,
    'name': ?name,
    'agent': ?agent,
    'provider': ?provider,
    'configDirectory': ?configDirectory,
  };

  @override
  String toString() => 'SealCredentialRequest(key, name, agent, provider, configDirectory)';
}

/// One ssh key this account has, described without its value.
final class SshKey {
  const SshKey({
    required this.path,
    required this.type,
    required this.fingerprint,
    required this.comment,
    required this.encrypted,
    required this.privateHalf,
    required this.usable,
    required this.found,
    required this.obstacle,
    this.publicKey,
  });

  factory SshKey.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SshKey(
      path: members.required('path', Members.text),
      type: members.required('type', Members.text),
      fingerprint: members.required('fingerprint', Members.text),
      comment: members.required('comment', Members.text),
      encrypted: members.required('encrypted', Members.flag),
      privateHalf: members.required('privateHalf', Members.flag),
      usable: members.required('usable', Members.flag),
      found: members.required('found', Members.text),
      obstacle: members.required('obstacle', Members.text),
      publicKey: members.optional('publicKey', Members.text),
    );
  }

  /// Where it is. This is what a FILE credential names.
  final String path;

  /// The algorithm, or "" when a passphrase hides it - an encrypted key says nothing about itself.
  final String type;

  /// SHA256:... of the public half, or "" when it cannot be worked out.
  final String fingerprint;

  /// What the public half calls it, usually an address. Often the only thing that tells two keys apart to the person
  /// who made them.
  final String comment;

  /// Whether a passphrase protects it.
  final bool encrypted;

  /// Whether the PRIVATE half is there. False means only a .pub was found - which is not a credential, and is the
  /// mistake anybody makes once.
  final bool privateHalf;

  /// Whether this machine can sign with it as it stands.
  final bool usable;

  /// DIRECTORY, CONFIGURED (IdentityFile in ~/.ssh/config), or AGENT (public identity from ssh-agent).
  final String found;

  /// Why it cannot be used as it stands, with what to do about it, or "".
  final String obstacle;

  /// Public half for an AGENT key, empty for files. No private value crosses this socket.
  final String? publicKey;

  Map<String, Object?> toJson() => {
    'path': path,
    'type': type,
    'fingerprint': fingerprint,
    'comment': comment,
    'encrypted': encrypted,
    'privateHalf': privateHalf,
    'usable': usable,
    'found': found,
    'obstacle': obstacle,
    'publicKey': ?publicKey,
  };

  @override
  String toString() =>
      'SshKey(path, type, fingerprint, comment, encrypted, privateHalf, usable, found, obstacle, publicKey)';
}

/// The answer of SshKeys.
final class SshKeysAnswer {
  const SshKeysAnswer({required this.keys});

  factory SshKeysAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SshKeysAnswer(keys: members.required('keys', Members.listOf(SshKey.fromJson)));
  }

  final List<SshKey> keys;

  Map<String, Object?> toJson() => {
    'keys': [for (final e1 in keys) e1.toJson()],
  };

  @override
  String toString() => 'SshKeysAnswer(keys)';
}

/// The request of SshKeys.
final class SshKeysRequest {
  const SshKeysRequest();

  factory SshKeysRequest.fromJson(Object? document, [String place = '']) {
    Members.of(document, place);
    return const SshKeysRequest();
  }

  Map<String, Object?> toJson() => {};

  @override
  String toString() => 'SshKeysRequest()';
}

/// The answer of UnlockWithShare.
final class UnlockWithShareAnswer {
  const UnlockWithShareAnswer({required this.outcome, required this.until, this.slot, required this.detail});

  factory UnlockWithShareAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return UnlockWithShareAnswer(
      outcome: members.required('outcome', Members.text),
      until: members.required('until', Members.text),
      slot: members.optional('slot', Keyslot.fromJson),
      detail: members.required('detail', Members.text),
    );
  }

  /// UNLOCKED, SHARE_REJECTED, BAD_SHARE, VAULT_WITHOUT_KEYSLOTS or FAILED. SHARE_REJECTED means no slot takes the
  /// share; a malformed file or content authentication failure is FAILED. Rejection never authorizes clearing the
  /// vault.
  final String outcome;

  /// When the unlock runs out, RFC 3339, or "".
  final String until;

  final Keyslot? slot;

  final String detail;

  Map<String, Object?> toJson() => {'outcome': outcome, 'until': until, 'slot': ?slot?.toJson(), 'detail': detail};

  @override
  String toString() => 'UnlockWithShareAnswer(outcome, until, slot, detail)';
}

/// The request of UnlockWithShare.
final class UnlockWithShareRequest {
  const UnlockWithShareRequest({this.vault, required this.share, this.minutes});

  factory UnlockWithShareRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return UnlockWithShareRequest(
      vault: members.optional('vault', Members.text),
      share: members.required('share', Members.text),
      minutes: members.optional('minutes', Members.whole),
    );
  }

  /// When supplied, must resolve to this daemon's vault.
  final String? vault;

  /// The opening share, base64.
  final String share;

  /// Device shares only: how long, in minutes. Absent means eight hours; omit for a host share.
  final int? minutes;

  Map<String, Object?> toJson() => {'vault': ?vault, 'share': share, 'minutes': ?minutes};

  @override
  String toString() => 'UnlockWithShareRequest(vault, share, minutes)';
}

/// The answer of VaultClear.
final class VaultClearAnswer {
  const VaultClearAnswer({required this.items, required this.keys, required this.refused, required this.kept});

  factory VaultClearAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return VaultClearAnswer(
      items: members.required('items', Members.listOf(ClearedItem.fromJson)),
      keys: members.required('keys', Members.listOf(MachineDeployKey.fromJson)),
      refused: members.required('refused', Members.flag),
      kept: members.required('kept', Members.text),
    );
  }

  /// Each thing, in the order it was handled.
  final List<ClearedItem> items;

  /// The deploy keys this machine had at forges, for a person to remove there by title and fingerprint.
  final List<MachineDeployKey> keys;

  /// Whether it stopped before removing the vault: a running task holding a token, a locked vault, or a transport that
  /// could not clear a project's account.
  final bool refused;

  /// Why it kept the vault, for a reader deciding on force: tasks (force does not get past it) or locked; "" when it
  /// did not.
  final String kept;

  Map<String, Object?> toJson() => {
    'items': [for (final e1 in items) e1.toJson()],
    'keys': [for (final e1 in keys) e1.toJson()],
    'refused': refused,
    'kept': kept,
  };

  @override
  String toString() => 'VaultClearAnswer(items, keys, refused, kept)';
}

/// The request of VaultClear.
final class VaultClearRequest {
  const VaultClearRequest({this.vault, this.dryRun, this.force});

  factory VaultClearRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return VaultClearRequest(
      vault: members.optional('vault', Members.text),
      dryRun: members.optional('dryRun', Members.flag),
      force: members.optional('force', Members.flag),
    );
  }

  /// When supplied, must resolve to this daemon's vault.
  final String? vault;

  /// Says what would go, and removes nothing.
  final bool? dryRun;

  /// Clears a locked vault unread, or one whose transport could not clear a project's account.
  final bool? force;

  Map<String, Object?> toJson() => {'vault': ?vault, 'dryRun': ?dryRun, 'force': ?force};

  @override
  String toString() => 'VaultClearRequest(vault, dryRun, force)';
}

/// The answer of WriteDestination.
final class WriteDestinationAnswer {
  const WriteDestinationAnswer({required this.destination, required this.written});

  factory WriteDestinationAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WriteDestinationAnswer(
      destination: members.required('destination', Destination.fromJson),
      written: members.required('written', Members.flag),
    );
  }

  final Destination destination;

  final bool written;

  Map<String, Object?> toJson() => {'destination': destination.toJson(), 'written': written};

  @override
  String toString() => 'WriteDestinationAnswer(destination, written)';
}

/// The request of WriteDestination.
final class WriteDestinationRequest {
  const WriteDestinationRequest({
    required this.name,
    this.label,
    required this.upstream,
    this.authHeader,
    this.authPrefix,
    this.authQuery,
    this.dryRun,
  });

  factory WriteDestinationRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WriteDestinationRequest(
      name: members.required('name', Members.text),
      label: members.optional('label', Members.text),
      upstream: members.required('upstream', Members.text),
      authHeader: members.optional('authHeader', Members.text),
      authPrefix: members.optional('authPrefix', Members.text),
      authQuery: members.optional('authQuery', Members.text),
      dryRun: members.optional('dryRun', Members.flag),
    );
  }

  final String name;

  final String? label;

  final String upstream;

  /// Default: "Authorization".
  final String? authHeader;

  final String? authPrefix;

  final String? authQuery;

  final bool? dryRun;

  Map<String, Object?> toJson() => {
    'name': name,
    'label': ?label,
    'upstream': upstream,
    'authHeader': ?authHeader,
    'authPrefix': ?authPrefix,
    'authQuery': ?authQuery,
    'dryRun': ?dryRun,
  };

  @override
  String toString() => 'WriteDestinationRequest(name, label, upstream, authHeader, authPrefix, authQuery, dryRun)';
}
