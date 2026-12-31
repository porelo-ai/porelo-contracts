# Vault

The credentials of this account: which there are, which one some work would use, and who can open the vault.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /Vault/CredentialCheck` with

```json
{
  "need": {
    "service": "git",
    "address": "https://git.example.org/shop/web.git",
    "holder": {
      "kind": "PERSON"
    }
  }
}
```

is answered with

```json
{
  "outcome": "NO_CREDENTIAL",
  "instance": {"adapter": "example", "address": "https://git.example.org/"},
  "collidesWith": [],
  "storeCommand": ["porelo", "credentials", "declare", "..."],
  "storeStdin": "the token",
  "detail": "No credential is recorded for https://git.example.org/."
}
```

## What it does

- **`Credentials`** lists what is stored, and **`CredentialCheck`** says which credential a need would use and whether
  it would work.
- **`CredentialDeclare`** records one, **`ImportCredential`** takes over an API key an agent holds, and
  **`CredentialForget`** and **`CredentialRemove`** take one away.
- **`Authorize`** grants an authorization once, for later tasks.
- **`CredentialReceiver`**, **`SealCredential`** and **`ReceiveCredential`** carry an entry to another machine,
  encrypted all the way.
- **`Destinations`** are the services a credential may be sent to.
- **`UnlockWithShare`** and **`Lock`** open and close the vault; **`Keyslots`**, **`EnrollDevice`** and
  **`RevokeKeyslot`** say who can open it.
- **`VaultClear`** removes the vault from this machine.

## What to know

- **No list and no check answers a value.** You learn that a credential is there, not what it is.
- **To store a new credential**, run the command `storeCommand` names and give it the value on standard input.
- **Only an API key is taken over from an agent, and a subscription sign-in is never carried.** `SIGN_IN_INSTEAD` of `ImportCredential` and `SealCredential` says that
  they met a subscription sign-in: nothing was stored or sealed, and `detail` says how the person signs in for Porelo
  instead.
- **Forgetting is not removing**: `CredentialForget` drops the record and leaves the secret where it is.
- **A few calls do carry a secret** over the socket, such as `CredentialReplace`, `UnlockWithShare` and
  `HostIdentityRead`. Never log their requests and answers.

Every call, member and error: [the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/vault/main.tsp),
generated as [OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/vault.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/vault.yaml).
