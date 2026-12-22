package org.fuin.porelo.contracts.daemon.vault;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Vault. */
public enum Operation implements ContractOperation {
    /** What a person has to authorize before work can use it. */
    AUTHORIZATIONS("Authorizations", "Vault", true, true),
    /** Grants an authorization once, for this account's later tasks. */
    AUTHORIZE("Authorize", "Vault", true, true, "name"),
    /** Which credential a need would use, and whether it would work - before anything is tried. */
    CREDENTIAL_CHECK("CredentialCheck", "Vault", false, false, "need"),
    /** Records a credential this machine may use. */
    CREDENTIAL_DECLARE(
            "CredentialDeclare",
            "Vault",
            false,
            false,
            "id",
            "instance",
            "exception",
            "holder",
            "account",
            "kind",
            "parameters",
            "source",
            "location",
            "fromFile",
            "dryRun"),
    /** Forgets a credential record. */
    CREDENTIAL_FORGET("CredentialForget", "Vault", false, false, "id"),
    /**
     * Makes a key for one vault entry carried to this machine, sealed: the first of three calls
     * that copy an entry from the person's machine to a host's vault without the value crossing the
     * window between them.
     */
    CREDENTIAL_RECEIVER("CredentialReceiver", "Vault", false, false),
    /**
     * Removes a vault entry and its value - what 'porelo vault remove' does at the machine, from
     * the same code - with the client secret a sign-in left beside it.
     */
    CREDENTIAL_REMOVE("CredentialRemove", "Vault", false, false, "name"),
    /**
     * Replaces the value of a vault entry, keeping its kind and settings - what 'porelo vault put'
     * does at the machine, from the same code.
     */
    CREDENTIAL_REPLACE("CredentialReplace", "Vault", false, false, "name", "value"),
    /** What the vault holds, without any of it. */
    CREDENTIALS("Credentials", "Vault", false, false),
    /** One destination, as it is in force. */
    DESTINATION("Destination", "Vault", false, false, "name"),
    /** Every destination declared on this machine, the one in force for each name first. */
    DESTINATIONS("Destinations", "Vault", false, false),
    /** Lets a device open the vault from now on. */
    ENROLL_DEVICE("EnrollDevice", "Vault", false, false, "name", "share", "storage"),
    /** Forgets the share this daemon holds for the host vault. */
    FORGET_HOST_VAULT_SHARE("ForgetHostVaultShare", "Vault", false, false, "vault"),
    /** The hosts whose identity the vault keeps, sorted. */
    HOST_IDENTITIES("HostIdentities", "Vault", false, false),
    /**
     * Keeps a host's identity in this machine's vault, after the host's first setup and again
     * before each 'down', as the host has carried more repositories.
     */
    HOST_IDENTITY_KEEP("HostIdentityKeep", "Vault", false, false, "host", "identity", "replace"),
    /**
     * The identity without any private field, for pinning a host's keys and showing what it
     * carries.
     */
    HOST_IDENTITY_PUBLIC("HostIdentityPublic", "Vault", false, false, "host"),
    /**
     * The whole identity, private halves included, for the moment it is piped into the host's
     * setup.
     */
    HOST_IDENTITY_READ("HostIdentityRead", "Vault", false, false, "host"),
    /** Whether this daemon holds a share for the host vault. */
    HOST_VAULT_SHARE("HostVaultShare", "Vault", false, false, "vault"),
    /** Copies a credential an agent already holds on this machine into the vault. */
    IMPORT_CREDENTIAL(
            "ImportCredential", "Vault", false, false, "agent", "configDirectory", "provider"),
    /**
     * The sign-ins the installed agents hold on this machine, which ImportCredential would store
     * and SealCredential would carry: for each agent, each provider it can drive whose sign-in its
     * own file holds, or the one it answers when it is not brokered.
     */
    IMPORTABLE_CREDENTIALS("ImportableCredentials", "Vault", false, false),
    /**
     * Internal host helpers use the account's owner-only socket; shares are transient base64 here.
     */
    KEEP_HOST_VAULT_SHARE("KeepHostVaultShare", "Vault", false, false, "vault", "share"),
    /** What can open this machine's vault. */
    KEYSLOTS("Keyslots", "Vault", false, false),
    /** Drops the cached passphrase, device share and daemon-owned host share. */
    LOCK("Lock", "Vault", false, false, "vault"),
    /** Hands out the share this daemon holds for the host vault. */
    READ_HOST_VAULT_SHARE("ReadHostVaultShare", "Vault", false, false, "vault"),
    /**
     * Opens an entry SealCredential sealed to one of this daemon's live keys and stores it in this
     * machine's vault.
     */
    RECEIVE_CREDENTIAL(
            "ReceiveCredential", "Vault", false, false, "sealed", "name", "kind", "replace"),
    /** Removes the user's own declaration of a destination. */
    REMOVE_DESTINATION("RemoveDestination", "Vault", false, false, "name"),
    /** Takes a device's way in away. */
    REVOKE_KEYSLOT("RevokeKeyslot", "Vault", false, false, "id"),
    /**
     * Seals one entry of this machine's vault, or a sign-in an agent holds on this machine, to a
     * key CredentialReceiver made on another machine.
     */
    SEAL_CREDENTIAL(
            "SealCredential",
            "Vault",
            false,
            false,
            "key",
            "name",
            "agent",
            "provider",
            "configDirectory"),
    /** The ssh keys this account already has. */
    SSH_KEYS("SshKeys", "Vault", false, false),
    /** Opens the vault with a share. */
    UNLOCK_WITH_SHARE("UnlockWithShare", "Vault", false, false, "vault", "share", "minutes"),
    /**
     * Clears the vault from this machine in one step - 'porelo vault clear', from the same code.
     */
    VAULT_CLEAR("VaultClear", "Vault", false, false, "vault", "dryRun", "force"),
    /**
     * Declares a destination in the user's own directory, taking the place of a packaged one of the
     * same name.
     */
    WRITE_DESTINATION(
            "WriteDestination",
            "Vault",
            false,
            false,
            "name",
            "label",
            "upstream",
            "authHeader",
            "authPrefix",
            "authQuery",
            "dryRun");
    private final String call;

    private final String function;

    private final boolean streams;

    private final boolean streamsOnly;

    private final Set<String> members;

    Operation(
            final String call,
            final String function,
            final boolean streams,
            final boolean streamsOnly,
            final String... members) {
        this.call = call;
        this.function = function;
        this.streams = streams;
        this.streamsOnly = streamsOnly;
        this.members = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(members)));
    }

    @Override
    public String contract() {
        return "Vault";
    }

    @Override
    public String call() {
        return call;
    }

    @Override
    public String function() {
        return function;
    }

    @Override
    public boolean streams() {
        return streams;
    }

    @Override
    public boolean streamsOnly() {
        return streamsOnly;
    }

    @Override
    public Set<String> members() {
        return members;
    }
}
