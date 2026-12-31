package org.fuin.porelo.contracts.daemon.vault;

import java.util.function.Predicate;
import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;
import org.jspecify.annotations.Nullable;

/**
 * Calls Vault.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record VaultClient(HttpClient http) {

    /**
     * What a person has to authorize before work can use it. Streaming only.
     *
     * <p>First what is open now, then what changes: a start refused for want of a grant (state
     * "never"), a grant the broker found revoked or expired at the service ("ended"), and "granted"
     * when a grant lands - by Authorize, 'porelo vault authorize', or whoever answered. Raised once
     * per credential until it is granted, not once per refused start. Answering it is Authorize
     * with 'credential'.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable AuthorizationsAnswer authorizations(
            final AuthorizationsRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<AuthorizationsAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<AuthorizationsAnswer> last =
                    http.stream(
                            Operation.AUTHORIZATIONS,
                            request,
                            AuthorizationsAnswer::read,
                            limits,
                            more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Grants an authorization once, for this account's later tasks. Streaming only.
     *
     * <p>The first reply is state "needed", with the link to open, whole. For a device code (kind
     * oauth-device) it carries the code to type if the link does not, and the person decides in any
     * browser anywhere. For a redirect (kind oauth-code) the code is empty and port is the loopback
     * port on the machine the answer comes back to: a client whose browser is elsewhere forwards
     * that port (ssh -L port:127.0.0.1:port) before opening the link. The last reply is "granted",
     * "refused", "expired" or "failed" (with a detail). The grant is kept in the account's vault,
     * hidden, with who granted it and when; no task holds it. A service that grants a token which
     * never expires and nothing to renew it - a forge's device flow for an OAuth app - is kept as
     * it is: "granted", with a detail saying it cannot be revoked from here. One that expires with
     * nothing to renew it is "refused", saying why.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable AuthorizeAnswer authorize(
            final AuthorizeRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<AuthorizeAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<AuthorizeAnswer> last =
                    http.stream(Operation.AUTHORIZE, request, AuthorizeAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Which credential a need would use, and whether it would work - before anything is tried.
     *
     * <p>The call a dialog makes before offering 'Approve', without touching the network.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CredentialCheckAnswer credentialCheck(
            final CredentialCheckRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.CREDENTIAL_CHECK,
                            request,
                            CredentialCheckAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Records a credential this machine may use. NO SECRET CROSSES THIS SOCKET.
     *
     * <p>What this writes is the readable half. A value already somewhere - an agent key, a file, a
     * variable, a vault entry already present - is recorded here, and the account is asked of the
     * instance where its adapter serves the question. A value still to be stored records NOTHING:
     * the answer is MISSING_VALUE with 'storeCommand', 'porelo credentials declare ...' reading the
     * secret on its standard input, which asks the account first and writes record and secret in
     * one vault update, so a refused account leaves nothing behind.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CredentialDeclareAnswer credentialDeclare(
            final CredentialDeclareRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.CREDENTIAL_DECLARE,
                            request,
                            CredentialDeclareAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Forgets a credential record. The secret is NOT removed: a key in ~/.ssh is the person's, and
     * a vault entry is removed with CredentialRemove, or 'porelo vault remove' at the machine.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CredentialForgetAnswer credentialForget(
            final CredentialForgetRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.CREDENTIAL_FORGET,
                            request,
                            CredentialForgetAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Makes a key for one vault entry carried to this machine, sealed: the first of three calls
     * that copy an entry from the person's machine to a host's vault without the value crossing the
     * window between them.
     *
     * <p>The private half stays in this daemon's memory until one entry opens with it or five
     * minutes have passed; an ended key opens nothing and is dropped at the next call. A few live
     * at once, a newer one ending the oldest. Nothing is written.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CredentialReceiverAnswer credentialReceiver(
            final CredentialReceiverRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.CREDENTIAL_RECEIVER,
                            request,
                            CredentialReceiverAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Removes a vault entry and its value - what 'porelo vault remove' does at the machine, from
     * the same code - with the client secret a sign-in left beside it.
     *
     * <p>Only an entry Credentials lists, or the secret 'credential/&lt;id&gt;' of a credential
     * record that no longer exists: while the record exists it is refused as RECORDED. One whose
     * grant or client registration has to be ended at its service first is refused as GRANTED: that
     * is 'porelo vault remove' at the machine, which can ask.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CredentialRemoveAnswer credentialRemove(
            final CredentialRemoveRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.CREDENTIAL_REMOVE,
                            request,
                            CredentialRemoveAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Replaces the value of a vault entry, keeping its kind and settings - what 'porelo vault put'
     * does at the machine, from the same code. The next task reads the new value. A replace never
     * creates an entry.
     *
     * <p>The value crosses this socket once, inbound: it is never logged, echoed or answered, and
     * no refusal carries any part of it.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CredentialReplaceAnswer credentialReplace(
            final CredentialReplaceRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.CREDENTIAL_REPLACE,
                            request,
                            CredentialReplaceAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * What the vault holds, without any of it.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CredentialsAnswer credentials(final CredentialsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.CREDENTIALS, request, CredentialsAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * One destination, as it is in force.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public DestinationAnswer destination(final DestinationRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.DESTINATION, request, DestinationAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Every destination declared on this machine, the one in force for each name first.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public DestinationsAnswer destinations(final DestinationsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.DESTINATIONS, request, DestinationsAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Lets a device open the vault from now on.
     *
     * <p>The share arrives once, wraps the master key, and is discarded. It is never logged, never
     * echoed back and never written anywhere. What is left here is worth nothing without the
     * device, and what the device holds is worth nothing without this machine's vault file.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public EnrollDeviceAnswer enrollDevice(final EnrollDeviceRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.ENROLL_DEVICE, request, EnrollDeviceAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Forgets the share this daemon holds for the host vault.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ForgetHostVaultShareAnswer forgetHostVaultShare(
            final ForgetHostVaultShareRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.FORGET_HOST_VAULT_SHARE,
                            request,
                            ForgetHostVaultShareAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * The hosts whose identity the vault keeps, sorted.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HostIdentitiesAnswer hostIdentities(
            final HostIdentitiesRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(Operation.HOST_IDENTITIES, request, HostIdentitiesAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Keeps a host's identity in this machine's vault, after the host's first setup and again
     * before each 'down', as the host has carried more repositories. Refused with
     * HostIdentityNotReadOnAHost by a host's own daemon. Each public half is derived from its
     * private key here, once; a read checks the kept value's fields again and derives nothing.
     *
     * <p>Without replace, an identity already kept is replaced only by one with the same
     * organization key, the same host keys and every kept repository unchanged, which may add
     * repositories; anything else is HostIdentityExists and nothing changes. The window asks the
     * person before replace.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HostIdentityKeepAnswer hostIdentityKeep(
            final HostIdentityKeepRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.HOST_IDENTITY_KEEP,
                            request,
                            HostIdentityKeepAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * The identity without any private field, for pinning a host's keys and showing what it
     * carries.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HostIdentityPublicAnswer hostIdentityPublic(
            final HostIdentityPublicRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.HOST_IDENTITY_PUBLIC,
                            request,
                            HostIdentityPublicAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * The whole identity, private halves included, for the moment it is piped into the host's
     * setup. Refused with HostIdentityNotReadOnAHost by a host's own daemon, whose vault is not the
     * person's.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HostIdentityReadAnswer hostIdentityRead(
            final HostIdentityReadRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.HOST_IDENTITY_READ,
                            request,
                            HostIdentityReadAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Whether this daemon holds a share for the host vault.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HostVaultShareAnswer hostVaultShare(
            final HostVaultShareRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.HOST_VAULT_SHARE, request, HostVaultShareAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Copies an API key an agent already holds on this machine into the vault. A subscription
     * sign-in is never copied: that is SIGN_IN_INSTEAD.
     *
     * <p>The one credential operation that carries no secret over this socket in either direction:
     * the daemon reads a file on its own disk and writes its own vault, and all that crosses is an
     * agent's name. So it is unaffected by whether storing a typed secret is ever allowed.
     *
     * <p>It is the better first offer wherever an agent holds an API key, because nothing has to be
     * retyped - and the commonest typo when retyping is storing the guide's placeholder.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ImportCredentialAnswer importCredential(
            final ImportCredentialRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.IMPORT_CREDENTIAL,
                            request,
                            ImportCredentialAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * The API keys the installed agents hold on this machine, which ImportCredential would store
     * and SealCredential would carry: for each agent, each provider it can drive whose API key its
     * own file holds, or the one it answers when it is not brokered. A subscription sign-in is not
     * listed, since it is never copied. Read from the agents' files, so a shut vault does not
     * matter; names only, never a value. Each agent is asked once per provider, so this is not
     * cheap.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ImportableCredentialsAnswer importableCredentials(
            final ImportableCredentialsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.IMPORTABLE_CREDENTIALS,
                            request,
                            ImportableCredentialsAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Internal host helpers use the account's owner-only socket; shares are transient base64 here.
     * Paths resolve to the daemon's vault, whose wrapped key must still match the held share. Every
     * call requires SO_PEERCRED's uid to match this daemon's, including SSH connections. Forget
     * compares the vault location without requiring the encrypted file to exist.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public KeepHostVaultShareAnswer keepHostVaultShare(
            final KeepHostVaultShareRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.KEEP_HOST_VAULT_SHARE,
                            request,
                            KeepHostVaultShareAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * What can open this machine's vault.
     *
     * <p>The vault's master key is stored only in wrapped form, once per credential allowed to open
     * it. A passphrase vault has a recovery slot. A vault created by 'vault init --share-stdin' has
     * only an ssh-agent slot and no passphrase recovery. Its supplied 32 bytes wrap the master key
     * directly; USER_SCOPED records that another process with access to the person's agent can
     * obtain the share. A device slot keeps a 32-byte share in its own platform's keystore. Adding
     * a device adds a slot, removing one deletes a slot, and neither re-keys anything nor disturbs
     * another device.
     *
     * <p>Readable while the vault is locked: a screen has to show which devices can open a vault
     * before anything opens it. Nothing here is secret.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public KeyslotsAnswer keyslots(final KeyslotsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.KEYSLOTS, request, KeyslotsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Drops the cached passphrase, device share and daemon-owned host share.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public LockAnswer lock(final LockRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.LOCK, request, LockAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Hands out the share this daemon holds for the host vault.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReadHostVaultShareAnswer readHostVaultShare(
            final ReadHostVaultShareRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.READ_HOST_VAULT_SHARE,
                            request,
                            ReadHostVaultShareAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Opens an entry SealCredential sealed to one of this daemon's live keys and stores it in this
     * machine's vault. The key it opened with ends.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReceiveCredentialAnswer receiveCredential(
            final ReceiveCredentialRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.RECEIVE_CREDENTIAL,
                            request,
                            ReceiveCredentialAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Removes the user's own declaration of a destination. A packaged one cannot be removed; if one
     * of the same name exists, it is in force again afterwards.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public RemoveDestinationAnswer removeDestination(
            final RemoveDestinationRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.REMOVE_DESTINATION,
                            request,
                            RemoveDestinationAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Takes a device's way in away.
     *
     * <p>Deleting one wrapped blob and nothing else: no re-keying, no other device disturbed, no
     * passphrase rotated.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public RevokeKeyslotAnswer revokeKeyslot(
            final RevokeKeyslotRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(Operation.REVOKE_KEYSLOT, request, RevokeKeyslotAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Seals one entry of this machine's vault, or an API key an agent holds on this machine, to a
     * key CredentialReceiver made on another machine. A subscription sign-in is never carried,
     * whether an agent holds it or the vault does: that is SIGN_IN_INSTEAD.
     *
     * <p>The answer holds ciphertext only that machine's daemon opens, and only under this name and
     * kind: a window carries it from one daemon to the other at once and must not keep or log it.
     *
     * <p>Give either name or agent and provider. An agent's API key is read from the agent's own
     * file as ImportCredential reads it and sealed under the name and kind that import would store
     * it under, so the host keeps it where its tasks look; this machine's vault is neither opened
     * nor written, and a shut one does not matter.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public SealCredentialAnswer sealCredential(
            final SealCredentialRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(Operation.SEAL_CREDENTIAL, request, SealCredentialAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * The ssh keys this account already has.
     *
     * <p>So that "use the key that is already here" is a choice from a list rather than a path
     * typed from memory. NO VALUE is ever read out of here: a key is opened far enough to say what
     * it is and whether a passphrase protects it.
     *
     * <p>Deciding what is a private key means reading files, which is why this is answered by the
     * machine rather than by a client listing a home directory over ssh.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public SshKeysAnswer sshKeys(final SshKeysRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.SSH_KEYS, request, SshKeysAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Opens the vault with a share.
     *
     * <p>A device's share is held in the kernel keyring with a timeout. A host vault's share
     * refuses minutes and is held until it is locked or cleared, its vault is replaced or rekeyed,
     * or the machine restarts: in the daemon's locked memory and in the account's kernel keyring,
     * from which a restarted daemon takes it back. Where the kernel refuses the keyring, it is held
     * until the daemon exits. The unwrapped master key is not retained, since it would outlive
     * every revocation. An SSH share for a vault containing other slot kinds is refused with
     * NotAHostVault.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public UnlockWithShareAnswer unlockWithShare(
            final UnlockWithShareRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.UNLOCK_WITH_SHARE,
                            request,
                            UnlockWithShareAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Clears the vault from this machine in one step - 'porelo vault clear', from the same code.
     *
     * <p>First each transport clears the account a project keeps on a server it names itself, while
     * the vault still holds its token; then the vault file, its backup and its lock go, with every
     * device's keyslot in it, and the passphrase and shares the kernel keyring caches for it; then
     * each transport's account-wide clear runs. What the vault held is named: credentials, grants,
     * the accounts a transport kept, stopped tasks' tokens. Its deploy keys are answered in keys,
     * for a person to remove at the forge. Afterwards 'porelo vault init' starts as on a new
     * machine.
     *
     * <p>A running task that holds a token from the vault refuses it, force or not: stop the task
     * first.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public VaultClearAnswer vaultClear(final VaultClearRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.VAULT_CLEAR, request, VaultClearAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }

    /**
     * Declares a destination in the user's own directory, taking the place of a packaged one of the
     * same name.
     *
     * <p>With dryRun, nothing is written and the answer says what would be: the destination as it
     * would be read back, or the refusal - a name that is not one, an upstream that is not https,
     * no header. An upstream may also be 'unix:&lt;path&gt;', an endpoint on this host, taken only
     * for a socket directly in $XDG_RUNTIME_DIR/porelo/mcp with no symbolic link on its path.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public WriteDestinationAnswer writeDestination(
            final WriteDestinationRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.WRITE_DESTINATION,
                            request,
                            WriteDestinationAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw VaultErrors.typed(ex);
        }
    }
}
