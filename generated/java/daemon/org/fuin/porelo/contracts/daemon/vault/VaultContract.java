package org.fuin.porelo.contracts.daemon.vault;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Vault 1.0. */
public final class VaultContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "vault",
                    "Vault",
                    1,
                    0,
                    List.of(
                            new Function(
                                    "Vault",
                                    true,
                                    0,
                                    List.of(
                                            "Authorizations",
                                            "Authorize",
                                            "CredentialCheck",
                                            "CredentialDeclare",
                                            "CredentialForget",
                                            "CredentialReceiver",
                                            "CredentialRemove",
                                            "CredentialReplace",
                                            "Credentials",
                                            "Destination",
                                            "Destinations",
                                            "EnrollDevice",
                                            "ForgetHostVaultShare",
                                            "HostIdentities",
                                            "HostIdentityKeep",
                                            "HostIdentityPublic",
                                            "HostIdentityRead",
                                            "HostVaultShare",
                                            "ImportCredential",
                                            "ImportableCredentials",
                                            "KeepHostVaultShare",
                                            "Keyslots",
                                            "Lock",
                                            "ReadHostVaultShare",
                                            "ReceiveCredential",
                                            "RemoveDestination",
                                            "RevokeKeyslot",
                                            "SealCredential",
                                            "SshKeys",
                                            "UnlockWithShare",
                                            "VaultClear",
                                            "WriteDestination"))));

    private VaultContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
