# Gate

The review of what tasks pushed. What a guarded task pushes leaves the machine only after a person approved it here;
what an online task pushes goes on to its forge at once.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /Gate/Approve` with

```json
{"project": "shop", "name": "fix-login", "commit": "0123456789abcdef0123456789abcdef01234567"}
```

is answered with

```json
{"forwarded": "0123456789abcdef0123456789abcdef01234567", "branch": "porelo/fix-login"}
```

## What it does

- **`Pending`** lists what waits, and **`Review`** shows what one push contains.
- **`Approve`** sends it on, **`Reject`** drops the request, and **`Landed`** clears what was merged elsewhere.
- **`Comment`**, **`Reply`**, **`ResolveThread`** and **`Comments`** hold the conversation about it.
- **`HeldItems`** and **`DecideItem`** decide what a task wants to write at a pull request.
- **`PullRequests`** lists the pull requests of a project at its forge, and **`WatchPullRequests`** follows them.
- **`SignedMergePrepare`** and **`SignedMergeMake`** merge what another machine holds on the person's own computer,
  signed with their key.
- **`PushToCentral`** pushes what was approved on a host on to the central forge.

## What to know

- **`Approve` needs the commit the person read**, as `Review` answered it. If the push has moved since, it is refused.
- **`Approve` sends work out.** If the forge then refuses the pull request, `Failed` says so, and the push has happened.
  `PushToCentral` and `DecideItem` send something out too: approved work to the central forge, and a held comment to its
  pull request.
- **A signed merge is seen whole before it is signed.** `SignedMergePrepare` answers the address, the two commits and the
  whole diff; `SignedMergeMake` merges exactly those, and refuses as `BranchMoved` when the branch has moved.
- **A gate belongs to one repository**; without `repository` it is the one the project file lies in.
- **`Reject` keeps the work**: only the request is gone.
- **A large review comes in pages**, which `ReviewPage` reads on. `Review` and `Approve` refuse a push too large
  to be read at all as `PushTooLarge`; the push goes on waiting.

Every call, member and error: [the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/gate/main.tsp),
generated as [OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/gate.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/gate.yaml).
