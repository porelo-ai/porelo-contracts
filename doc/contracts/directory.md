# Directory

The people, keys, organizations and repositories of a forge. It only reads.

**Served by** porelo-adapters. **Called by** `porelod`, the command line, the gate, the planner.

For example, `POST /Directory/Membership` with

```json
{"api": "https://git.example.org/", "token": "<token>", "organization": "shop", "login": "alex"}
```

is answered with

```json
{"role": "member"}
```

## What it does

- **`Profile`** and **`Keys`** answer a person's public name and SSH keys; **`Membership`** says how a person stands in
  an organization.
- **`Repositories`** and **`Reachable`** list repositories, page by page; **`Revision`** answers the newest commit of
  one.
- **`Reach`** and **`Installation`** say what a token may do.
- **`HostKeys`** answers the SSH host keys the forge publishes, without a token.

## What to know

- **Every function is optional.** Ask `Describe` of the [Adapter](adapter.md) first.
- **Without `login`**, `Membership` answers for the account the token stands for.
- **`Keys` answers Ed25519 keys alone**, `HostKeys` every type the forge publishes.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/directory/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/directory.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/directory.yaml).
