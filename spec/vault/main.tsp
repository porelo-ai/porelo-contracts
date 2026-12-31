import "@typespec/http";
import "@typespec/openapi";
import "@typespec/streams";
import "@typespec/events";
import "@typespec/sse";
import "../common/main.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;
using TypeSpec.Events;
using TypeSpec.SSE;
using Porelo.Common;

/** The credentials of this account, never their values. */
@service(#{ title: "Vault" })
@info(#{ version: "1.2" })
@extension("x-porelo-contract", #{
    service: "vault",
    contract: "Vault",
    functions: #[
        #{ name: "Vault", mandatory: true, since: 0 },
    ],
})
namespace Porelo.Vault;

/** What every call of this contract may answer instead. */
alias Errors =
    | CommonErrors
    | CredentialRefused
    | DestinationRefused
    | OtherVaultKey
    | NotAHostVault
    | HostIdentityUnknown
    | HostIdentityExists
    | HostIdentityNotReadOnAHost;

/**
 * The purposes a credential may serve: "git" and "any". "git" is the only one anything reads
 * today; a record with another is kept and used by nothing. When a second consumer appears it will
 * be named here.
 *
 * One entry in the vault. Never its value: this interface cannot be used to read a secret.
 */
model Credential {
    name: string;
    /** What kind of credential it is, or "" when nothing recorded it. */
    type: string;
    /** Length of the stored value, so an interface can show that something is there. */
    characters: int64;
    /**
     * What goes with the secret and is not secret - a client id, a token URL, scopes - by name.
     * Configuration, shown whole; never a secret.
     */
    settings: Record<string>;
    /**
     * True when nothing Porelo holds ends the secret it attaches, so a leak of it does not decay: an
     * entry with no expires_at setting, or a grant held as an access token that never expires. Never
     * for a renewable sign-in, an entry with expires_at, or a grant renewed by a refresh token, nor
     * for a grant nobody has granted yet.
     */
    noExpiry: boolean;
    /**
     * For an entry a person grants (oauth-device, oauth-code): who granted it and when, or absent while
     * nobody has. The grant itself is never shown.
     */
    grant?: Authorization;
}

/** A service a credential is for that is not a model provider: where it is, and where its key goes. */
model Destination {
    name: string;
    label: string;
    /** Where requests go, https. */
    upstream: string;
    /** The header the key goes in, and the text before it. */
    authHeader: string;
    authPrefix: string;
    /** The URL parameter the key goes in instead of the header, or "" for the header. */
    authQuery: string;
    /** The file that declares it. */
    file: string;
    /**
     * Whether a package installed it. A packaged one cannot be changed or removed here; writing one of
     * the same name puts the user's own in its place.
     */
    packaged: boolean;
    /**
     * Whether it is the one in force for its name. A packaged one the user's own takes the place of is
     * listed too, with this false.
     */
    inForce: boolean;
}

/** The request of Credentials. */
model CredentialsRequest {}

/** The answer of Credentials. */
model CredentialsAnswer {
    /** Where the vault file is. */
    vault: string;
    /** Whether that file exists. */
    exists: boolean;
    credentials: Credential[];
    /**
     * Whether the list can be believed. The vault opens only if its passphrase is already in the
     * kernel keyring - a daemon has no terminal to ask at - so an empty list from a locked vault
     * and an empty list from an empty vault are different things an interface must not conflate.
     * False means locked or undecryptable, and only then is there a passphrase to ask for. A vault
     * that does not exist yet is readable and empty: there is nothing to unlock.
     */
    readable: boolean;
    /**
     * The credential records: what this machine may use where, for whom, which is a different list
     * from the one above. Readable with the vault shut, because a record holds no secret - which is
     * what lets an interface say "a credential for this instance is recorded, unlock the vault"
     * instead of "nothing is here".
     */
    records: CredentialRecord[];
}

/** What the vault holds, without any of it. */
@post
@route("/Vault/Credentials")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the vault is the person's own")
op Credentials(@body request: CredentialsRequest): CredentialsAnswer | Errors;

/**
 * The one service, and optionally the functions of it, a record is narrowed to. Absent on a record
 * that serves every service of its instance.
 */
model CredentialException {
    /**
     * A service of the instance's adapter: "review", "build", ... or "git", which Porelo's own git adapter
     * serves at every instance whose adapter's describe names a git address (a push key of
     * forge-a\@https://forge.example/ is {service: git, functions: [push]}, kind ssh-key).
     */
    service: string;
    /** Functions of that service as its describe names them; empty for all of them. */
    functions: string[];
}

/** The account on the instance the credential acts as. */
model CredentialAccount {
    /** What the instance answered for the account; absent until it has answered. */
    id?: string;
    login: string;
}

/**
 * One credential this machine may use, described without its secret.
 *
 * The record is NOT secret: what exists, where, for whom, of what kind, under which id. That is why
 * an interface may write one (CredentialDeclare) while no value ever crosses this socket. These
 * fields are bound to the secret in the vault, by a SHA-256 stored beside it: id, instance,
 * exception, holder, account (id and login), kind, parameters, the names in carried and, for a VAULT
 * record, source. expires, confirmed, protected, present and, outside the vault, location are not
 * bound. A record whose bound fields were changed in credentials.yml after it was stored is refused
 * by name at its next use (FIELDS_CHANGED), and its secret stays in the vault. The secret is not
 * carried to another vault: SealCredential refuses a 'credential/' name.
 */
model CredentialRecord {
    /** The record's own name, given by the person and unique on this machine: [a-z][a-z0-9-]{0,62}. */
    id: string;
    instance: CredentialInstance;
    /** As AdapterInstance.forgeName, for this instance's adapter. */
    forgeName?: string;
    exception?: CredentialException;
    holder: CredentialHolder;
    /** Absent when nobody named the account and the instance was not asked. */
    account?: CredentialAccount;
    /**
     * As adapters spell it in a describe's credentialKinds: token, ssh-key, basic, header, ... Compared
     * with a service's credentialKinds as a plain string; a new one is never an error.
     */
    kind: string;
    /**
     * The kind's values that are not secret, by name: a basic credential's 'user', a header
     * credential's 'header' (the header's name); a kind that has none sends an empty map.
     */
    parameters: Record<string>;
    /** The names of the values carried beside the secret, which the vault holds; never the values. */
    carried: string[];
    /**
     * VAULT, FILE, ENVIRONMENT or AGENT.
     *
     * FILE and ENVIRONMENT point at something this machine did not create and does not protect - a
     * key in ~/.ssh, a token already exported - which is what somebody working on their own computer
     * wants, and is a state to SHOW rather than a fault. AGENT reads nothing at all: the command
     * inherits the account's own ssh-agent.
     */
    source: string;
    /**
     * Where the value is outside the vault: the path for FILE, the variable's name for ENVIRONMENT,
     * the SHA256: fingerprint for AGENT (absent for every agent key). Absent for VAULT.
     */
    location?: string;
    /**
     * Whether the secret is somewhere this machine encrypts and can shut. False for FILE,
     * ENVIRONMENT and AGENT. Show it; do not refuse it.
     */
    `protected`: boolean;
    /**
     * Whether the secret is actually there right now: an entry in the vault, a readable file, a set
     * variable. False with a shut vault only tells you the vault is shut - read 'readable' too.
     */
    present: boolean;
    /**
     * When the secret stops working, RFC 3339, or absent. A machine that knows this refuses first
     * and says what to run, instead of letting the destination answer 401.
     */
    expires?: string;
    /**
     * Whether the instance confirmed the account when the credential was stored. False where the
     * adapter does not serve the question; shown, never refused.
     */
    confirmed: boolean;
}

/** The request of CredentialDeclare. */
model CredentialDeclareRequest {
    /** The record's id. The same id again replaces its record. */
    id: string;
    instance: CredentialInstance;
    exception?: CredentialException;
    holder: CredentialHolder;
    /** The account's login the credential must act as. Absent: whatever the instance answers. */
    account?: string;
    kind: string;
    parameters?: Record<string>;
    /** VAULT (the default), FILE, ENVIRONMENT or AGENT. */
    source?: string;
    /**
     * For FILE the path, for ENVIRONMENT the variable, for AGENT one SHA256 fingerprint or public key
     * line (absent: every agent key). Absent for VAULT.
     */
    location?: string;
    /**
     * A file ON THAT MACHINE the value is in. Only with source VAULT, and only a convenience: the
     * answer's storeCommand then reads that file instead of asking for the value to be piped, so "use
     * the key that is already here" is one command a client runs unchanged. Nothing is read here.
     */
    fromFile?: string;
    /**
     * Says what declaring this would do, and writes NOTHING. Every refusal a real declaration gives.
     * For an ssh key it also asks the forge who that key logs in as - see 'identity'.
     */
    dryRun?: boolean;
}

/** The answer of CredentialDeclare. */
model CredentialDeclareAnswer {
    /** The record as it was or would be written. */
    `record`: CredentialRecord;
    /**
     * What to run ON THAT MACHINE to store the value, as ARGUMENTS rather than a string: a client
     * runs it over ssh and should never have to split a command line it did not write. Empty when
     * there is nothing to store.
     */
    storeCommand: string[];
    /**
     * What that command needs on its standard input, in words: the secret alone, or "the private key
     * file" for an ssh key, which cannot be typed.
     */
    storeStdin: string;
    /**
     * Whether this replaced the record of the same id. Declaring twice is not an error - a wizard
     * run again must land in the same place - so this is how an interface says "updated".
     */
    replaced: boolean;
    /** Whether anything was written. False for a dry run and for MISSING_VALUE. */
    recorded: boolean;
    /**
     * READY, MISSING_VALUE, ACCOUNT_DIFFERS ('identity' names the account the instance answered),
     * COLLIDES (another record answers the same need: 'collidesWith'), ADAPTER_UNKNOWN,
     * SERVICE_UNKNOWN, FUNCTION_UNKNOWN, INSTANCE_UNKNOWN (the adapter serves no instance at that
     * address), KIND_REFUSED (the service does not take that kind), ID_INVALID, NO_VAULT,
     * VAULT_LOCKED, EXPIRED or KEY_REFUSED. Read as a string.
     *
     * NO_VAULT is not MISSING_VALUE: there is nowhere to put anything yet, so 'porelo vault init'
     * comes first. KEY_REFUSED means the host turned this key, or the instance this token, away.
     */
    outcome: string;
    /** The id of the record this one collides with, for COLLIDES. */
    collidesWith?: string;
    /**
     * Who the instance says the credential acts as - "Hi fuinorg/utils4j!" for an ssh key, a login
     * for a token - or what it refused with; "" when nothing could be asked.
     */
    identity: string;
    /** One sentence for a person. */
    detail: string;
}

/**
 * Records a credential this machine may use. NO SECRET CROSSES THIS SOCKET.
 *
 * What this writes is the readable half. A value already somewhere - an agent key, a file, a
 * variable, a vault entry already present - is recorded here, and the account is asked of the
 * instance where its adapter serves the question. A value still to be stored records NOTHING: the
 * answer is MISSING_VALUE with 'storeCommand', 'porelo credentials declare ...' reading the secret on
 * its standard input, which asks the account first and writes record and secret in one vault
 * update, so a refused account leaves nothing behind.
 */
@post
@route("/Vault/CredentialDeclare")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false changes where a credential is sent")
op CredentialDeclare(@body request: CredentialDeclareRequest): CredentialDeclareAnswer | Errors;

/** The request of CredentialForget. */
model CredentialForgetRequest {
    /** The record's id, as CredentialRecord gives it. */
    id: string;
}

/** The answer of CredentialForget. */
model CredentialForgetAnswer {
    /** Whether a record was there to forget. */
    forgotten: boolean;
    /**
     * What still holds a value, so an interface can offer the second step rather than implying the
     * secret is gone. "" when nothing does.
     */
    leftBehind: string;
}

/**
 * Forgets a credential record. The secret is NOT removed: a key in ~/.ssh is the person's, and a
 * vault entry is removed with CredentialRemove, or 'porelo vault remove' at the machine.
 */
@post
@route("/Vault/CredentialForget")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the vault is the person's own")
op CredentialForget(@body request: CredentialForgetRequest): CredentialForgetAnswer | Errors;

/** The request of CredentialRemove. */
model CredentialRemoveRequest {
    /** The entry, as Credentials names it. */
    name: string;
}

/** The answer of CredentialRemove. */
model CredentialRemoveAnswer {}

/**
 * Removes a vault entry and its value - what 'porelo vault remove' does at the machine, from the same
 * code - with the client secret a sign-in left beside it.
 *
 * Only an entry Credentials lists, or the secret 'credential/<id>' of a credential record that no
 * longer exists: while the record exists it is refused as RECORDED. One whose grant or client registration has to be ended at its
 * service first is refused as GRANTED: that is 'porelo vault remove' at the machine, which can ask.
 */
@post
@route("/Vault/CredentialRemove")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false removes what cannot be had back")
op CredentialRemove(@body request: CredentialRemoveRequest): { @body answer: CredentialRemoveAnswer } | Errors;

/** The request of CredentialReplace. */
model CredentialReplaceRequest {
    /** The entry, as Credentials names it. */
    name: string;
    /** The new secret. A private key is kept as 'porelo vault put' keeps it, and read back first. */
    value: string;
}

/** The answer of CredentialReplace. */
model CredentialReplaceAnswer {
    /** Whether the vault was written; false when the entry already held exactly this. */
    changed: boolean;
}

/**
 * Replaces the value of a vault entry, keeping its kind and settings - what 'porelo vault put' does at
 * the machine, from the same code. The next task reads the new value. A replace never creates an entry.
 *
 * The value crosses this socket once, inbound: it is never logged, echoed or answered, and no
 * refusal carries any part of it.
 */
@post
@route("/Vault/CredentialReplace")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false removes what cannot be had back")
op CredentialReplace(@body request: CredentialReplaceRequest): CredentialReplaceAnswer | Errors;

/**
 * A vault entry was not removed or replaced, and nothing changed. Never carries any part of a value.
 *
 * reason is NO_VAULT, VAULT_LOCKED (the vault is shut: nothing held opens it, and the daemon has no
 * terminal to ask at), NO_SUCH_CREDENTIAL, RECORDED (a credential record still binds the secret
 * 'credential/<id>': CredentialForget it first), RESERVED (a task's, a grant's or a transport's own entry,
 * or a host's identity, which Credentials never lists), GRANTED, BORROWED (a running task holds it until it stops; tasks names
 * them), NO_VALUE or VALUE_UNREADABLE (a private key this machine cannot sign with).
 */
@error
@extension("x-porelo-kind", "refused")
model CredentialRefused {
    @statusCode _: 403;
    error: "CredentialRefused";
    parameters: {
        reason: string;
        name: string;
        tasks: string[];
    };
}

/** One ssh key this account has, described without its value. */
model SshKey {
    /** Where it is. This is what a FILE credential names. */
    path: string;
    /** The algorithm, or "" when a passphrase hides it - an encrypted key says nothing about itself. */
    type: string;
    /** SHA256:... of the public half, or "" when it cannot be worked out. */
    fingerprint: string;
    /**
     * What the public half calls it, usually an address. Often the only thing that tells two keys
     * apart to the person who made them.
     */
    comment: string;
    /** Whether a passphrase protects it. */
    encrypted: boolean;
    /**
     * Whether the PRIVATE half is there. False means only a .pub was found - which is not a
     * credential, and is the mistake anybody makes once.
     */
    privateHalf: boolean;
    /** Whether this machine can sign with it as it stands. */
    usable: boolean;
    /** DIRECTORY, CONFIGURED (IdentityFile in ~/.ssh/config), or AGENT (public identity from ssh-agent). */
    found: string;
    /** Why it cannot be used as it stands, with what to do about it, or "". */
    obstacle: string;
    /** Public half for an AGENT key, empty for files. No private value crosses this socket. */
    publicKey?: string;
}

/** The request of SshKeys. */
model SshKeysRequest {}

/** The answer of SshKeys. */
model SshKeysAnswer {
    keys: SshKey[];
}

/**
 * The ssh keys this account already has.
 *
 * So that "use the key that is already here" is a choice from a list rather than a path typed from
 * memory. NO VALUE is ever read out of here: a key is opened far enough to say what it is and
 * whether a passphrase protects it.
 *
 * Deciding what is a private key means reading files, which is why this is answered by the machine
 * rather than by a client listing a home directory over ssh.
 */
@post
@route("/Vault/SshKeys")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the person's own SSH keys")
op SshKeys(@body request: SshKeysRequest): SshKeysAnswer | Errors;

/** The request of CredentialCheck. */
model CredentialCheckRequest {
    need: Need;
}

/** The answer of CredentialCheck. */
model CredentialCheckAnswer {
    /**
     * READY, NO_CREDENTIAL, COLLIDES (two records answer the need equally: 'collidesWith'),
     * VAULT_LOCKED, MISSING_VALUE, EXPIRED, FIELDS_CHANGED (the record was changed after its secret
     * was stored), CREDENTIAL_ENDED (a token a sign-in granted ended and cannot be renewed: sign in
     * again), CREDENTIAL_UNAVAILABLE (a renewal could not be made now: try again), NOT_NEEDED, INSTANCE_UNKNOWN or INSTANCE_AMBIGUOUS ('detail' names both). Read as a
     * string.
     *
     * NOT_NEEDED is a local path: nothing authenticates, and offering to store something would waste
     * somebody's afternoon. MISSING_VALUE means a record exists and its value does not.
     */
    outcome: string;
    /** The record that would be used. */
    `record`?: CredentialRecord;
    /**
     * The instance the need maps to, also for NO_CREDENTIAL; absent for INSTANCE_UNKNOWN,
     * INSTANCE_AMBIGUOUS and NOT_NEEDED.
     */
    instance?: CredentialInstance;
    collidesWith: string[];
    /** What to run on that machine to fix it, as arguments. Empty when nothing would help. */
    storeCommand: string[];
    /** What that command needs on its standard input, or "". See CredentialDeclare. */
    storeStdin: string;
    /** One sentence for a person. */
    detail: string;
}

/**
 * Which credential a need would use, and whether it would work - before anything is tried.
 *
 * The call a dialog makes before offering 'Approve', without touching the network.
 */
@post
@route("/Vault/CredentialCheck")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the vault is the person's own")
op CredentialCheck(@body request: CredentialCheckRequest): CredentialCheckAnswer | Errors;

/** The request of ImportCredential. */
model ImportCredentialRequest {
    /** Which agent to import from. Omit when only one is installed. */
    agent?: string;
    /** Where it keeps its credentials. Omit for what the agent declares. */
    configDirectory?: string;
    /**
     * The provider whose API key to import, stored under that name. Omit for the one the agent
     * answers, which is stored under the provider it names, or else under its default.
     */
    provider?: string;
}

/** The answer of ImportCredential. */
model ImportCredentialAnswer {
    /**
     * IMPORTED, SIGN_IN_INSTEAD, NO_SUCH_AGENT, NO_CONFIG_DIRECTORY, NOTHING_TO_IMPORT, VAULT_LOCKED,
     * WRONG_PROVIDER or FAILED.
     *
     * SIGN_IN_INSTEAD stores nothing: the agent holds a sign-in that ends, such as a subscription's, not an
     * API key. A copy of it cannot be renewed, so the person signs in for Porelo instead; 'detail' names
     * the way that works on this machine, or says that no installed agent signs in to that provider.
     *
     * NOTHING_TO_IMPORT is the ordinary case rather than a fault: the agent is installed and nobody
     * has logged in with it here yet. VAULT_LOCKED is not a missing credential and must not be shown
     * as one - it is "we cannot tell you until you unlock it at the machine". WRONG_PROVIDER stores
     * nothing: this agent cannot drive that provider, or its answer named another or none.
     */
    outcome: string;
    /** The vault key it was stored under. "" when nothing was stored. */
    name: string;
    /** The kind, as the agent recorded it. "" when nothing was stored. */
    type: string;
    /**
     * How many characters arrived, so somebody can see that it worked without seeing what worked.
     * Never the value. 0 when nothing was stored.
     */
    length: int64;
    /** The file it was read from, on the daemon's machine. "" when nothing was stored. */
    source: string;
    /**
     * Why it failed, how to sign in with SIGN_IN_INSTEAD, or a warning about what was stored - a
     * credential that looks like a placeholder, or one a task will refuse. "" when there is nothing to say.
     */
    detail: string;
}

/**
 * Copies an API key an agent already holds on this machine into the vault. A subscription sign-in is never
 * copied: that is SIGN_IN_INSTEAD.
 *
 * The one credential operation that carries no secret over this socket in either direction: the
 * daemon reads a file on its own disk and writes its own vault, and all that crosses is an agent's
 * name. So it is unaffected by whether storing a typed secret is ever allowed.
 *
 * It is the better first offer wherever an agent holds an API key, because nothing has to be
 * retyped - and the commonest typo when retyping is storing the guide's placeholder.
 */
@post
@route("/Vault/ImportCredential")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the vault is the person's own")
op ImportCredential(@body request: ImportCredentialRequest): ImportCredentialAnswer | Errors;

/** The request of CredentialReceiver. */
model CredentialReceiverRequest {}

/** The answer of CredentialReceiver. */
model CredentialReceiverAnswer {
    /** READY, or VAULT_LOCKED: no key is made for a vault that could not store what it receives. */
    outcome: string;
    /** The public half, 32 bytes base64. "" unless READY. */
    key: string;
    /** When the key ends, an instant. "" unless READY. */
    until: string;
}

/**
 * Makes a key for one vault entry carried to this machine, sealed: the first of three calls that
 * copy an entry from the person's machine to a host's vault without the value crossing the window
 * between them.
 *
 * The private half stays in this daemon's memory until one entry opens with it or five minutes have
 * passed; an ended key opens nothing and is dropped at the next call. A few live at once, a newer
 * one ending the oldest. Nothing is written.
 */
@post
@route("/Vault/CredentialReceiver")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false a vault entry carried to a host is the person's to send, never a task's")
op CredentialReceiver(@body request: CredentialReceiverRequest): CredentialReceiverAnswer | Errors;

/** The request of SealCredential. */
model SealCredentialRequest {
    /** The receiving key, as CredentialReceiver answered it. */
    key: string;
    /** The vault entry to seal, by name. Omit to seal an API key an agent holds. */
    name?: string;
    /**
     * The agent whose API key to seal, as ImportCredential takes it. Omit when only one is installed
     * and a provider is given.
     */
    agent?: string;
    /**
     * The provider whose API key to seal, as ImportCredential takes it. Omit for the one the agent
     * answers.
     */
    provider?: string;
    /** Where the agent keeps its credentials. Omit for what the agent declares. */
    configDirectory?: string;
}

/** The answer of SealCredential. */
model SealCredentialAnswer {
    /**
     * SEALED, SIGN_IN_INSTEAD, NO_SUCH_ENTRY, RESERVED (a name Porelo keeps for itself, such as a task's entry or a
     * host's identity, which Credentials never lists and nothing carries), VAULT_LOCKED, BAD_KEY (not a 32-byte X25519 public key) or TOO_LARGE
     * (sealed, more than 1 MiB, which no receiver opens). For what an agent holds also, as
     * ImportCredential answers them: NO_SUCH_AGENT, NO_CONFIG_DIRECTORY, NOTHING_TO_IMPORT (the agent
     * holds nothing here; the ordinary case, not a fault), WRONG_PROVIDER or FAILED; FAILED too
     * when both name and agent or provider are given. Never VAULT_LOCKED for what an agent holds.
     *
     * SIGN_IN_INSTEAD seals nothing: what the agent holds, or the stored entry named, is a sign-in that ends,
     * such as a subscription's, not an API key. The person signs in on the machine it was meant for instead,
     * as 'detail' says.
     */
    outcome: string;
    /** The sealed entry, base64. "" unless SEALED. */
    `sealed`: string;
    /**
     * The entry's name, as it is to be stored there: for an agent's API key the vault key ImportCredential
     * would store it under. "" for one that was not read; once read, named even when the seal then fails
     * (BAD_KEY, TOO_LARGE). With SIGN_IN_INSTEAD the name given, "" for an agent's own sign-in.
     */
    name: string;
    /** The entry's kind, "" for none; ReceiveCredential needs it back unchanged. */
    kind: string;
    /** Why it was not sealed. "" when sealed. Never the value. */
    detail: string;
}

/**
 * Seals one entry of this machine's vault, or an API key an agent holds on this machine, to a key
 * CredentialReceiver made on another machine. A subscription sign-in is never carried, whether an agent
 * holds it or the vault does: that is SIGN_IN_INSTEAD.
 *
 * The answer holds ciphertext only that machine's daemon opens, and only under this name and kind:
 * a window carries it from one daemon to the other at once and must not keep or log it.
 *
 * Give either name or agent and provider. An agent's API key is read from the agent's own file as
 * ImportCredential reads it and sealed under the name and kind that import would store it under, so
 * the host keeps it where its tasks look; this machine's vault is neither opened nor written, and a
 * shut one does not matter.
 */
@post
@route("/Vault/SealCredential")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false a vault entry carried to a host is the person's to send, never a task's")
op SealCredential(@body request: SealCredentialRequest): SealCredentialAnswer | Errors;

/** One API key an installed agent holds on this machine, by name only. */
model ImportableCredential {
    /** The agent, as Agents names it. */
    agent: string;
    /** The provider it is for, as Providers names it; "" for an agent that is not brokered. */
    provider: string;
    /** Its kind: always api-key, as only an API key can be taken over. */
    kind: string;
}

/** The request of ImportableCredentials. */
model ImportableCredentialsRequest {}

/** The answer of ImportableCredentials. */
model ImportableCredentialsAnswer {
    rows: ImportableCredential[];
}

/**
 * The API keys the installed agents hold on this machine, which ImportCredential would store and
 * SealCredential would carry: for each agent, each provider it can drive whose API key its own file
 * holds, or the one it answers when it is not brokered. A subscription sign-in is not listed, since it is
 * never copied. Read from the agents' files, so a shut vault does not matter; names only, never a value. Each agent is asked once per provider, so this is not
 * cheap.
 */
@post
@route("/Vault/ImportableCredentials")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false a vault entry carried to a host is the person's to send, never a task's")
op ImportableCredentials(@body request: ImportableCredentialsRequest): ImportableCredentialsAnswer | Errors;

/** The request of ReceiveCredential. */
model ReceiveCredentialRequest {
    /** As SealCredential answered it. */
    `sealed`: string;
    /** The name to store it under, as SealCredential answered it; another name does not open. */
    name: string;
    /** The kind, as SealCredential answered it; another kind does not open. */
    kind: string;
    /** Whether an entry of that name already here is replaced. */
    replace: boolean;
}

/** The answer of ReceiveCredential. */
model ReceiveCredentialAnswer {
    /**
     * STORED, EXISTS (kept, as replace was false), RESERVED (a name Porelo keeps for itself, never
     * stored by a carry), VAULT_LOCKED, NO_RECEIVER (no live key: used or
     * past five minutes) or REFUSED (sealed to another key, or for another name or kind).
     */
    outcome: string;
    /** Why it was not stored. "" when stored. Never the value. */
    detail: string;
}

/**
 * Opens an entry SealCredential sealed to one of this daemon's live keys and stores it in this
 * machine's vault. The key it opened with ends.
 */
@post
@route("/Vault/ReceiveCredential")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false a vault entry carried to a host is the person's to send, never a task's")
op ReceiveCredential(@body request: ReceiveCredentialRequest): ReceiveCredentialAnswer | Errors;

/** The request of Keyslots. */
model KeyslotsRequest {}

/** The answer of Keyslots. */
model KeyslotsAnswer {
    slots: Keyslot[];
}

/**
 * What can open this machine's vault.
 *
 * The vault's master key is stored only in wrapped form, once per credential allowed to open it.
 * A passphrase vault has a recovery slot. A vault created by 'vault init --share-stdin' has only an
 * ssh-agent slot and no passphrase recovery. Its supplied 32 bytes wrap the master key directly;
 * USER_SCOPED records that another process with access to the person's agent can obtain the share.
 * A device slot keeps a 32-byte share in its own platform's keystore. Adding a device adds a slot, removing one deletes a
 * slot, and neither re-keys anything nor disturbs another device.
 *
 * Readable while the vault is locked: a screen has to show which devices can open a vault before
 * anything opens it. Nothing here is secret.
 */
@post
@route("/Vault/Keyslots")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the vault is the person's own")
op Keyslots(@body request: KeyslotsRequest): KeyslotsAnswer | Errors;

/** One way to open the vault. */
model Keyslot {
    /**
     * Assigned by the node and kept by the device beside its share. Not derived from the share: the
     * node discards that at enrollment and could derive nothing from it later.
     */
    id: string;
    /** What a person called this device. Shown in a list; never an identifier. */
    name: string;
    /**
     * USER_SCOPED, APPLICATION_SCOPED, FIDO2 or TPM2, as the device declared it. Recorded, not
     * verified - this machine cannot check what another one does with its own keystore.
     */
    storage: string;
    enrolled: string;
    /** "" when it has not been used since it was enrolled. */
    lastUsed: string;
    /**
     * True only for the slot whose share this machine is currently holding, so a list can mark
     * "this device". About the session, not about the file.
     */
    `self`: boolean;
    /** True for the passphrase, which is keyslot 0, is recovery only, and is not a device. */
    recovery: boolean;
}

/** The request of EnrollDevice. */
model EnrollDeviceRequest {
    /** What to call the device in a list. */
    name: string;
    /** 32 random bytes, base64. The device generates them and keeps them in its platform's keystore. */
    share: string;
    /** USER_SCOPED, APPLICATION_SCOPED, FIDO2 or TPM2. */
    storage: string;
}

/** The answer of EnrollDevice. */
model EnrollDeviceAnswer {
    /**
     * ENROLLED, ALREADY_ENROLLED, UNKNOWN_STORAGE, BAD_SHARE, VAULT_LOCKED,
     * VAULT_WITHOUT_KEYSLOTS or FAILED.
     */
    outcome: string;
    slot?: Keyslot;
    detail: string;
}

/**
 * Lets a device open the vault from now on.
 *
 * The share arrives once, wraps the master key, and is discarded. It is never logged, never echoed
 * back and never written anywhere. What is left here is worth nothing without the device, and what
 * the device holds is worth nothing without this machine's vault file.
 */
@post
@route("/Vault/EnrollDevice")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the person's own judgement")
op EnrollDevice(@body request: EnrollDeviceRequest): EnrollDeviceAnswer | Errors;

/** The request of RevokeKeyslot. */
model RevokeKeyslotRequest {
    id: string;
}

/** The answer of RevokeKeyslot. */
model RevokeKeyslotAnswer {
    /** REVOKED, NO_SUCH_SLOT, LAST_WAY_IN, VAULT_LOCKED, VAULT_WITHOUT_KEYSLOTS or FAILED. */
    outcome: string;
    /** What can still open the vault afterwards, so a screen can say it without asking again. */
    remaining: Keyslot[];
    detail: string;
}

/**
 * Takes a device's way in away.
 *
 * Deleting one wrapped blob and nothing else: no re-keying, no other device disturbed, no
 * passphrase rotated.
 */
@post
@route("/Vault/RevokeKeyslot")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false removes what cannot be had back")
op RevokeKeyslot(@body request: RevokeKeyslotRequest): RevokeKeyslotAnswer | Errors;

/** The request of UnlockWithShare. */
model UnlockWithShareRequest {
    /** When supplied, must resolve to this daemon's vault. */
    vault?: string;
    /** The opening share, base64. */
    share: string;
    /** Device shares only: how long, in minutes. Absent means eight hours; omit for a host share. */
    minutes?: int64;
}

/** The answer of UnlockWithShare. */
model UnlockWithShareAnswer {
    /**
     * UNLOCKED, SHARE_REJECTED, BAD_SHARE, VAULT_WITHOUT_KEYSLOTS or FAILED.
     * SHARE_REJECTED means no slot takes the share; a malformed file or content authentication failure
     * is FAILED. Rejection never authorizes clearing the vault.
     */
    outcome: string;
    /** When the unlock runs out, RFC 3339, or "". */
    until: string;
    slot?: Keyslot;
    detail: string;
}

/**
 * Opens the vault with a share.
 *
 * A device's share is held in the kernel keyring with a timeout. A host vault's share refuses minutes
 * and is held until it is locked or cleared, its vault is replaced or rekeyed, or the machine restarts:
 * in the daemon's locked memory and in the account's kernel keyring, from which a restarted daemon takes
 * it back. Where the kernel refuses the keyring, it is held until the daemon exits. The unwrapped master key
 * is not retained, since it would outlive every revocation.
 * An SSH share for a vault containing other slot kinds is refused with NotAHostVault.
 */
@post
@route("/Vault/UnlockWithShare")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the person's own judgement")
op UnlockWithShare(@body request: UnlockWithShareRequest): UnlockWithShareAnswer | Errors;

/** The request of Authorizations. */
model AuthorizationsRequest {}

/** The answer of Authorizations. */
model AuthorizationsAnswer {
    ...AuthorizationNeeded;
}

/** The events of Authorizations. */
@events
union AuthorizationsEvents {
    more: AuthorizationsAnswer,
    last: AuthorizationsAnswer,
}

/**
 * What a person has to authorize before work can use it. Streaming only.
 *
 * First what is open now, then what changes: a start refused for want of a grant (state "never"), a grant
 * the broker found revoked or expired at the service ("ended"), and "granted" when a grant lands - by
 * Authorize, 'porelo vault authorize', or whoever answered. Raised once per credential until it is granted,
 * not once per refused start. Answering it is Authorize with 'credential'.
 */
@post
@route("/Vault/Authorizations")
@extension("x-porelo-function", "Vault")
@extension("x-porelo-stream", "only")
@extension("x-mcp", "false the prompts waiting for the person's own answer")
op Authorizations(
    @body request: AuthorizationsRequest,
): AuthorizationsAnswer | SSEStream<AuthorizationsEvents> | Errors;

/** The request of Authorize. */
model AuthorizeRequest {
    /** The vault entry of kind oauth-device or oauth-code that names the service. */
    name: string;
}

/** The answer of Authorize. */
model AuthorizeAnswer {
    state: string;
    link: string;
    code: string;
    port: int64;
    expiresIn: int64;
    detail: string;
}

/** The events of Authorize. */
@events
union AuthorizeEvents {
    more: AuthorizeAnswer,
    last: AuthorizeAnswer,
}

/**
 * Grants an authorization once, for this account's later tasks. Streaming only.
 *
 * The first reply is state "needed", with the link to open, whole. For a device code (kind oauth-device) it
 * carries the code to type if the link does not, and the person decides in any browser anywhere. For a
 * redirect (kind oauth-code) the code is empty and port is the loopback port on the machine the answer comes
 * back to: a client whose browser is elsewhere forwards that port (ssh -L port:127.0.0.1:port) before opening
 * the link. The last reply is "granted", "refused", "expired" or "failed" (with a detail). The grant is kept
 * in the account's vault, hidden, with who granted it and when; no task holds it. A service that grants a
 * token which never expires and nothing to renew it - a forge's device flow for an OAuth app - is kept as it
 * is: "granted", with a detail saying it cannot be revoked from here. One that expires with nothing to renew
 * it is "refused", saying why.
 */
@post
@route("/Vault/Authorize")
@extension("x-porelo-function", "Vault")
@extension("x-porelo-stream", "only")
@extension("x-mcp", "false the person's own judgement")
op Authorize(@body request: AuthorizeRequest): AuthorizeAnswer | SSEStream<AuthorizeEvents> | Errors;

/** The request of Destinations. */
model DestinationsRequest {}

/** The answer of Destinations. */
model DestinationsAnswer {
    destinations: Destination[];
}

/** Every destination declared on this machine, the one in force for each name first. */
@post
@route("/Vault/Destinations")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the vault is the person's own")
op Destinations(@body request: DestinationsRequest): DestinationsAnswer | Errors;

/** The request of Destination. */
model DestinationRequest {
    name: string;
}

/** The answer of Destination. */
model DestinationAnswer {
    destination: Destination;
}

/** One destination, as it is in force. */
@post
@route("/Vault/Destination")
@operationId("Destination")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the vault is the person's own")
op destination(@body request: DestinationRequest): DestinationAnswer | Errors;

/** The request of WriteDestination. */
model WriteDestinationRequest {
    name: string;
    label?: string;
    upstream: string;
    /** Default: "Authorization". */
    authHeader?: string;
    authPrefix?: string;
    authQuery?: string;
    dryRun?: boolean;
}

/** The answer of WriteDestination. */
model WriteDestinationAnswer {
    destination: Destination;
    written: boolean;
}

/**
 * Declares a destination in the user's own directory, taking the place of a packaged one of the same name.
 *
 * With dryRun, nothing is written and the answer says what would be: the destination as it would be read
 * back, or the refusal - a name that is not one, an upstream that is not https, no header. An upstream may
 * also be 'unix:<path>', an endpoint on this host, taken only for a socket directly in
 * $XDG_RUNTIME_DIR/porelo/mcp with no symbolic link on its path.
 */
@post
@route("/Vault/WriteDestination")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false changes where a credential is sent")
op WriteDestination(@body request: WriteDestinationRequest): WriteDestinationAnswer | Errors;

/** The request of RemoveDestination. */
model RemoveDestinationRequest {
    name: string;
}

/** The answer of RemoveDestination. */
model RemoveDestinationAnswer {
    removed: boolean;
    file: string;
}

/**
 * Removes the user's own declaration of a destination. A packaged one cannot be removed; if one of the same
 * name exists, it is in force again afterwards.
 */
@post
@route("/Vault/RemoveDestination")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the vault is the person's own")
op RemoveDestination(@body request: RemoveDestinationRequest): RemoveDestinationAnswer | Errors;

/** The destination as given is not one Porelo can use; the message says why. */
@error
@extension("x-porelo-kind", "invalid")
model DestinationRefused {
    @statusCode _: 422;
    error: "DestinationRefused";
    parameters: {
        message: string;
    };
}

/** The request of VaultClear. */
model VaultClearRequest {
    /** When supplied, must resolve to this daemon's vault. */
    vault?: string;
    /** Says what would go, and removes nothing. */
    dryRun?: boolean;
    /** Clears a locked vault unread, or one whose transport could not clear a project's account. */
    force?: boolean;
}

/** The answer of VaultClear. */
model VaultClearAnswer {
    /** Each thing, in the order it was handled. */
    items: ClearedItem[];
    /** The deploy keys this machine had at forges, for a person to remove there by title and fingerprint. */
    keys: MachineDeployKey[];
    /**
     * Whether it stopped before removing the vault: a running task holding a token, a locked vault, or a
     * transport that could not clear a project's account.
     */
    refused: boolean;
    /**
     * Why it kept the vault, for a reader deciding on force: tasks (force does not get past it) or
     * locked; "" when it did not.
     */
    kept: string;
}

/**
 * Clears the vault from this machine in one step - 'porelo vault clear', from the same code.
 *
 * First each transport clears the account a project keeps on a server it names itself, while the vault still
 * holds its token; then the vault file, its backup and its lock go, with every device's keyslot in it, and
 * the passphrase and shares the kernel keyring caches for it; then each transport's account-wide clear runs.
 * What the vault held is named: credentials, grants, the accounts a transport kept, stopped tasks' tokens.
 * Its deploy keys are answered in keys, for a person to remove at the forge. Afterwards 'porelo vault init'
 * starts as on a new machine.
 *
 * A running task that holds a token from the vault refuses it, force or not: stop the task first.
 */
@post
@route("/Vault/VaultClear")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false removes what cannot be had back")
op VaultClear(@body request: VaultClearRequest): VaultClearAnswer | Errors;

/** The request of KeepHostVaultShare. */
model KeepHostVaultShareRequest {
    vault: string;
    share: string;
}

/** The answer of KeepHostVaultShare. */
model KeepHostVaultShareAnswer {}

/**
 * Internal host helpers use the account's owner-only socket; shares are transient base64 here.
 * Paths resolve to the daemon's vault, whose wrapped key must still match the held share.
 * Every call requires SO_PEERCRED's uid to match this daemon's, including SSH connections.
 * Forget compares the vault location without requiring the encrypted file to exist.
 */
@post
@route("/Vault/KeepHostVaultShare")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the vault is the person's own")
op KeepHostVaultShare(@body request: KeepHostVaultShareRequest): { @body answer: KeepHostVaultShareAnswer } | Errors;

/** The request of HostVaultShare. */
model HostVaultShareRequest {
    vault: string;
}

/** The answer of HostVaultShare. */
model HostVaultShareAnswer {
    open: boolean;
}

/** Whether this daemon holds a share for the host vault. */
@post
@route("/Vault/HostVaultShare")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the vault is the person's own")
op HostVaultShare(@body request: HostVaultShareRequest): HostVaultShareAnswer | Errors;

/** The request of ReadHostVaultShare. */
model ReadHostVaultShareRequest {
    vault: string;
}

/** The answer of ReadHostVaultShare. */
model ReadHostVaultShareAnswer {
    share: string;
}

/** Hands out the share this daemon holds for the host vault. */
@post
@route("/Vault/ReadHostVaultShare")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false hands out a secret")
op ReadHostVaultShare(@body request: ReadHostVaultShareRequest): ReadHostVaultShareAnswer | Errors;

/** The request of ForgetHostVaultShare. */
model ForgetHostVaultShareRequest {
    vault: string;
}

/** The answer of ForgetHostVaultShare. */
model ForgetHostVaultShareAnswer {
    wasHeld: boolean;
}

/** Forgets the share this daemon holds for the host vault. */
@post
@route("/Vault/ForgetHostVaultShare")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the vault is the person's own")
op ForgetHostVaultShare(@body request: ForgetHostVaultShareRequest): ForgetHostVaultShareAnswer | Errors;

/** The offered share opens no slot; the vault has not been cleared or changed. */
@error
@extension("x-porelo-kind", "conflict")
model OtherVaultKey {
    @statusCode _: 409;
    error: "OtherVaultKey";
    parameters: {};
}

/** The vault contains passphrase or other slots; host-key unlock and reset are refused. */
@error
@extension("x-porelo-kind", "invalid")
model NotAHostVault {
    @statusCode _: 422;
    error: "NotAHostVault";
    parameters: {};
}

/** One key: an OpenSSH public key line, 'ssh-ed25519 AAAA... comment', and its private half. */
model HostIdentityKey {
    `public`: string;
    /** One unencrypted OpenSSH private key whose public half is public. Absent in HostIdentityPublic. */
    `private`?: string;
}

/** A repository's read key, registered at the central forge as the project's migration registered it. */
model HostIdentityRepository {
    /** The project, as the host names it. */
    project: string;
    /** The repository at the central forge. */
    repository: string;
    /**
     * Its address at the central forge, https or ssh and without a credential, at the organization's
     * own forge.
     */
    address: string;
    /** The deploy key's id at the central forge, above 0. */
    key_id: int64;
    /** 'porelo host <host> project <project>', exactly. */
    title: string;
    `public`: string;
    /** As HostIdentityKey's private. */
    `private`?: string;
}

/** One of the host's SSH host keys. */
model HostIdentitySshKey {
    /** ed25519, ecdsa or rsa, the key's own algorithm; each at most once. */
    type: string;
    `public`: string;
    /** As HostIdentityKey's private. */
    `private`?: string;
}

/**
 * A host's identity: the keys a rented host is given again at each later rental, so that it is the
 * same host to the central forge and to every machine that pinned its host keys. The person's vault
 * keeps one entry per host, encrypted like every entry, under the reserved name
 * host-identity/<host>; 'porelo vault put' and 'porelo vault remove', CredentialReplace,
 * CredentialRemove, SealCredential and ReceiveCredential refuse that name, Credentials never lists
 * it, and 'porelo vault clear' names each of its keys as left at the central forge.
 *
 * Only the person's own socket reaches these methods: a task's socket never does, whatever its list
 * says. A shut vault answers VaultLocked. A value is checked whole when it is kept and its fields
 * again on every read, and a refusal is InvalidParameter naming the field, such
 * as identity.repositories[0].key_id, never any part of a key; a field the shape does not know is
 * named by where it is, such as 'identity.repositories[0]: an unknown field', never by its name.
 *
 * A host's identity, at most 256 KiB written as JSON. Unknown fields are refused, and no text holds
 * a control character but the line breaks of a private key.
 */
model HostIdentity {
    /** The host, as its card names it; the same as the call's host. */
    host: string;
    /**
     * The organization's read key, registered at the central forge as 'porelo host read key
     * <fingerprint>'.
     */
    organization: HostIdentityKey;
    /** At most 256, each project's repository once. */
    repositories: HostIdentityRepository[];
    /** One to three, one of each type. */
    ssh_host_keys: HostIdentitySshKey[];
}

/** The request of HostIdentityKeep. */
model HostIdentityKeepRequest {
    /** The host, as its card names it. */
    host: string;
    identity: HostIdentity;
    /** Replaces whatever is kept for the host. */
    replace?: boolean;
}

/** The answer of HostIdentityKeep. */
model HostIdentityKeepAnswer {}

/**
 * Keeps a host's identity in this machine's vault, after the host's first setup and again before
 * each 'down', as the host has carried more repositories. Refused with HostIdentityNotReadOnAHost by
 * a host's own daemon. Each public half is derived from its private key here, once; a read checks
 * the kept value's fields again and derives nothing.
 *
 * Without replace, an identity already kept is replaced only by one with the same organization key,
 * the same host keys and every kept repository unchanged, which may add repositories; anything else
 * is HostIdentityExists and nothing changes. The window asks the person before replace.
 */
@post
@route("/Vault/HostIdentityKeep")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false a host's keys are the person's to keep, read and replace")
op HostIdentityKeep(@body request: HostIdentityKeepRequest): { @body answer: HostIdentityKeepAnswer } | Errors;

/** The request of HostIdentityRead. */
model HostIdentityReadRequest {
    host: string;
}

/** The answer of HostIdentityRead. */
model HostIdentityReadAnswer {
    identity: HostIdentity;
}

/**
 * The whole identity, private halves included, for the moment it is piped into the host's setup.
 * Refused with HostIdentityNotReadOnAHost by a host's own daemon, whose vault is not the person's.
 */
@post
@route("/Vault/HostIdentityRead")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false a host's keys are the person's to keep, read and replace")
op HostIdentityRead(@body request: HostIdentityReadRequest): HostIdentityReadAnswer | Errors;

/** The request of HostIdentityPublic. */
model HostIdentityPublicRequest {
    host: string;
}

/** The answer of HostIdentityPublic. */
model HostIdentityPublicAnswer {
    identity: HostIdentity;
}

/** The identity without any private field, for pinning a host's keys and showing what it carries. */
@post
@route("/Vault/HostIdentityPublic")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false a host's keys are the person's to keep, read and replace")
op HostIdentityPublic(@body request: HostIdentityPublicRequest): HostIdentityPublicAnswer | Errors;

/** The request of HostIdentities. */
model HostIdentitiesRequest {}

/** The answer of HostIdentities. */
model HostIdentitiesAnswer {
    hosts: string[];
}

/** The hosts whose identity the vault keeps, sorted. */
@post
@route("/Vault/HostIdentities")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false a host's keys are the person's to keep, read and replace")
op HostIdentities(@body request: HostIdentitiesRequest): HostIdentitiesAnswer | Errors;

/** The vault keeps no identity for this host. */
@error
@extension("x-porelo-kind", "unknown")
model HostIdentityUnknown {
    @statusCode _: 404;
    error: "HostIdentityUnknown";
    parameters: {
        host: string;
    };
}

/**
 * The vault keeps another identity for this host: another organization key or host key, or a kept
 * repository dropped or changed. Nothing changed; keep it with replace at the person's word.
 */
@error
@extension("x-porelo-kind", "conflict")
model HostIdentityExists {
    @statusCode _: 409;
    error: "HostIdentityExists";
    parameters: {
        host: string;
    };
}

/**
 * This daemon's vault is a host's: the private halves of a host's identity are kept in and read
 * from the person's own vault alone, so HostIdentityKeep and HostIdentityRead are refused here.
 */
@error
@extension("x-porelo-kind", "refused")
model HostIdentityNotReadOnAHost {
    @statusCode _: 403;
    error: "HostIdentityNotReadOnAHost";
    parameters: {};
}

/** The request of Lock. */
model LockRequest {
    /** When supplied, must resolve to this daemon's vault. */
    vault?: string;
}

/** The answer of Lock. */
model LockAnswer {
    /** Whether the kernel keyring exists. A host share uses the daemon's locked memory instead. */
    keyring: boolean;
    /** Whether a cached way in was held and has now been dropped. False means it was already locked. */
    wasCached: boolean;
    /**
     * Running tasks whose credential proxy already read the credential and holds it in its own
     * memory, where locking cannot reach. Stopping them is what ends that. An interface reporting
     * "locked" without this would be claiming more than happened.
     */
    holding: int64;
}

/** Drops the cached passphrase, device share and daemon-owned host share. */
@post
@route("/Vault/Lock")
@extension("x-porelo-function", "Vault")
@extension("x-mcp", "false the vault is the person's own")
op Lock(@body request: LockRequest): LockAnswer | Errors;

/** A credential somebody has to authorize. */
model AuthorizationNeeded {
    /** The vault entry that names the service; pass it to Authorize as 'name'. */
    credential: string;
    /** The task that needed it, or "". */
    task: string;
    /** That task's project, or "". */
    project: string;
    /** never, ended or granted. */
    state: string;
    /** When it was raised - or, for granted, when the grant was seen - ISO 8601. */
    at: string;
}
