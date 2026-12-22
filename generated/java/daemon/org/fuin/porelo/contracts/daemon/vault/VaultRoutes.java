package org.fuin.porelo.contracts.daemon.vault;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Vault. */
public final class VaultRoutes {

    private VaultRoutes() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Makes the routes.
     *
     * @param server What serves the calls.
     * @param allowed Whom each call answers.
     * @param guard What stands around every call.
     * @return The routes, with no cut.
     */
    public static OperationRoutes<Operation> of(
            final VaultServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                VaultContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case AUTHORIZATIONS ->
                                    OperationRoutes.Binding.of(
                                            AuthorizationsRequest::read,
                                            (call, answers) ->
                                                    server.authorizations(
                                                            call.as(AuthorizationsRequest.class),
                                                            answers));
                            case AUTHORIZE ->
                                    OperationRoutes.Binding.of(
                                            AuthorizeRequest::read,
                                            (call, answers) ->
                                                    server.authorize(
                                                            call.as(AuthorizeRequest.class),
                                                            answers));
                            case CREDENTIAL_CHECK ->
                                    OperationRoutes.Binding.of(
                                            CredentialCheckRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.credentialCheck(
                                                                    call.as(
                                                                            CredentialCheckRequest
                                                                                    .class))));
                            case CREDENTIAL_DECLARE ->
                                    OperationRoutes.Binding.of(
                                            CredentialDeclareRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.credentialDeclare(
                                                                    call.as(
                                                                            CredentialDeclareRequest
                                                                                    .class))));
                            case CREDENTIAL_FORGET ->
                                    OperationRoutes.Binding.of(
                                            CredentialForgetRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.credentialForget(
                                                                    call.as(
                                                                            CredentialForgetRequest
                                                                                    .class))));
                            case CREDENTIAL_RECEIVER ->
                                    OperationRoutes.Binding.of(
                                            CredentialReceiverRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.credentialReceiver(
                                                                    call.as(
                                                                            CredentialReceiverRequest
                                                                                    .class))));
                            case CREDENTIAL_REMOVE ->
                                    OperationRoutes.Binding.of(
                                            CredentialRemoveRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.credentialRemove(
                                                                    call.as(
                                                                            CredentialRemoveRequest
                                                                                    .class))));
                            case CREDENTIAL_REPLACE ->
                                    OperationRoutes.Binding.of(
                                            CredentialReplaceRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.credentialReplace(
                                                                    call.as(
                                                                            CredentialReplaceRequest
                                                                                    .class))));
                            case CREDENTIALS ->
                                    OperationRoutes.Binding.of(
                                            CredentialsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.credentials(
                                                                    call.as(
                                                                            CredentialsRequest
                                                                                    .class))));
                            case DESTINATION ->
                                    OperationRoutes.Binding.of(
                                            DestinationRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.destination(
                                                                    call.as(
                                                                            DestinationRequest
                                                                                    .class))));
                            case DESTINATIONS ->
                                    OperationRoutes.Binding.of(
                                            DestinationsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.destinations(
                                                                    call.as(
                                                                            DestinationsRequest
                                                                                    .class))));
                            case ENROLL_DEVICE ->
                                    OperationRoutes.Binding.of(
                                            EnrollDeviceRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.enrollDevice(
                                                                    call.as(
                                                                            EnrollDeviceRequest
                                                                                    .class))));
                            case FORGET_HOST_VAULT_SHARE ->
                                    OperationRoutes.Binding.of(
                                            ForgetHostVaultShareRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.forgetHostVaultShare(
                                                                    call.as(
                                                                            ForgetHostVaultShareRequest
                                                                                    .class))));
                            case HOST_IDENTITIES ->
                                    OperationRoutes.Binding.of(
                                            HostIdentitiesRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.hostIdentities(
                                                                    call.as(
                                                                            HostIdentitiesRequest
                                                                                    .class))));
                            case HOST_IDENTITY_KEEP ->
                                    OperationRoutes.Binding.of(
                                            HostIdentityKeepRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.hostIdentityKeep(
                                                                    call.as(
                                                                            HostIdentityKeepRequest
                                                                                    .class))));
                            case HOST_IDENTITY_PUBLIC ->
                                    OperationRoutes.Binding.of(
                                            HostIdentityPublicRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.hostIdentityPublic(
                                                                    call.as(
                                                                            HostIdentityPublicRequest
                                                                                    .class))));
                            case HOST_IDENTITY_READ ->
                                    OperationRoutes.Binding.of(
                                            HostIdentityReadRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.hostIdentityRead(
                                                                    call.as(
                                                                            HostIdentityReadRequest
                                                                                    .class))));
                            case HOST_VAULT_SHARE ->
                                    OperationRoutes.Binding.of(
                                            HostVaultShareRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.hostVaultShare(
                                                                    call.as(
                                                                            HostVaultShareRequest
                                                                                    .class))));
                            case IMPORT_CREDENTIAL ->
                                    OperationRoutes.Binding.of(
                                            ImportCredentialRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.importCredential(
                                                                    call.as(
                                                                            ImportCredentialRequest
                                                                                    .class))));
                            case IMPORTABLE_CREDENTIALS ->
                                    OperationRoutes.Binding.of(
                                            ImportableCredentialsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.importableCredentials(
                                                                    call.as(
                                                                            ImportableCredentialsRequest
                                                                                    .class))));
                            case KEEP_HOST_VAULT_SHARE ->
                                    OperationRoutes.Binding.of(
                                            KeepHostVaultShareRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.keepHostVaultShare(
                                                                    call.as(
                                                                            KeepHostVaultShareRequest
                                                                                    .class))));
                            case KEYSLOTS ->
                                    OperationRoutes.Binding.of(
                                            KeyslotsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.keyslots(
                                                                    call.as(
                                                                            KeyslotsRequest
                                                                                    .class))));
                            case LOCK ->
                                    OperationRoutes.Binding.of(
                                            LockRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.lock(
                                                                    call.as(LockRequest.class))));
                            case READ_HOST_VAULT_SHARE ->
                                    OperationRoutes.Binding.of(
                                            ReadHostVaultShareRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.readHostVaultShare(
                                                                    call.as(
                                                                            ReadHostVaultShareRequest
                                                                                    .class))));
                            case RECEIVE_CREDENTIAL ->
                                    OperationRoutes.Binding.of(
                                            ReceiveCredentialRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.receiveCredential(
                                                                    call.as(
                                                                            ReceiveCredentialRequest
                                                                                    .class))));
                            case REMOVE_DESTINATION ->
                                    OperationRoutes.Binding.of(
                                            RemoveDestinationRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.removeDestination(
                                                                    call.as(
                                                                            RemoveDestinationRequest
                                                                                    .class))));
                            case REVOKE_KEYSLOT ->
                                    OperationRoutes.Binding.of(
                                            RevokeKeyslotRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.revokeKeyslot(
                                                                    call.as(
                                                                            RevokeKeyslotRequest
                                                                                    .class))));
                            case SEAL_CREDENTIAL ->
                                    OperationRoutes.Binding.of(
                                            SealCredentialRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.sealCredential(
                                                                    call.as(
                                                                            SealCredentialRequest
                                                                                    .class))));
                            case SSH_KEYS ->
                                    OperationRoutes.Binding.of(
                                            SshKeysRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.sshKeys(
                                                                    call.as(
                                                                            SshKeysRequest
                                                                                    .class))));
                            case UNLOCK_WITH_SHARE ->
                                    OperationRoutes.Binding.of(
                                            UnlockWithShareRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.unlockWithShare(
                                                                    call.as(
                                                                            UnlockWithShareRequest
                                                                                    .class))));
                            case VAULT_CLEAR ->
                                    OperationRoutes.Binding.of(
                                            VaultClearRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.vaultClear(
                                                                    call.as(
                                                                            VaultClearRequest
                                                                                    .class))));
                            case WRITE_DESTINATION ->
                                    OperationRoutes.Binding.of(
                                            WriteDestinationRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.writeDestination(
                                                                    call.as(
                                                                            WriteDestinationRequest
                                                                                    .class))));
                        });
    }
}
