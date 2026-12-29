# Gate

The review of what tasks pushed. What a guarded task pushes waits here until a person approved it, and then goes to
its target: the checkout a task of `default` was started in, else its forge or its sources. What an online task pushes
goes on to its forge at once.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /Gate/Approve` with

```json
{"project": "shop", "name": "fix-login", "commit": "0123456789abcdef0123456789abcdef01234567"}
```

is answered with

```json
{"forwarded": "fix-login", "branch": "porelo/fix-login"}
```

## What it does

- **`Pending`** lists what waits, and **`Review`** shows what one push contains.
- **`Approve`** brings it to its target, **`Reject`** drops the request, and **`Landed`** clears what was merged elsewhere.
- **`Comment`**, **`Reply`**, **`ResolveThread`** and **`Comments`** hold the conversation about it.
- **`HeldItems`**, **`EditItem`** and **`DecideItem`** show, change and decide what a task wants to write at a pull
  request, and **`HeldItemFile`** answers the file a held comment is on.
- **`PullRequests`** lists the pull requests of a project at its forge, and **`WatchPullRequests`** follows them.
- **`SignedMergePrepare`** and **`SignedMergeMake`** merge what another machine holds on the person's own computer,
  signed with their key.
- **`PushToCentral`** pushes what was approved on a host on to the central forge.

## What to know

- **`Approve` needs the commit the person read**, as `Review` answered it. If the push has moved since, it is refused.
- **`base` of `Review` is what the push was compared with**, `""` for the whole history. Show it with `baseBranch` where
  that is there, and never work out a base from a branch of your own choice: a task can start elsewhere.
- **`target` of a waiting push says where `Approve` brings it.** Judge by its `kind`, never by the form of the address:
    - `CHECKOUT`: into the checkout, and nothing leaves the machine. The person pushes on; at a pull request, `pullRequest`
      says where to.
    - `FORGE`: to the central forge. A host with its own forge gets it there first, and `PushToCentral` brings it on.
    - `SOURCES`: each directory to its own repository, whose address the task's row names.
- **`Approve` to a forge sends work out.** If the forge then refuses the pull request, `Failed` says so, and the push has
  happened. `PushToCentral` and `DecideItem` send something out too: approved work to the central forge, and a held
  comment to its pull request.
- **`Approve` never replaces somebody else's commit.** Three refusals write nothing and ask for different things:
    - `BranchMoved`: the branch moved at the forge. The work has to be brought up to date first; offer no other name.
    - `BranchExists`: `porelo/<task>`, or a branch in the checkout, holds other work. Offer the next free name.
    - `BranchCheckedOut`: the branch is checked out in the folder `checkout` names. Offer another name.
- **`EditItem` changes only the text of a held comment or reply** and answers the whole item with its new `digest`, which
  `DecideItem` then needs. Show an item with `edited` as one a person changed.
- **`HeldItemFile` answers each side for itself.** An absent `old` or `new` means that the side has no such file; one with
  `withheld` cannot be shown, so say why, and never show the other side as added or removed.
  `content` is the file's bytes: the caller finds the encoding, and whether it is text at all.
- **An item with `originalCommit` has the lines of that commit**, not of `commit`: its thread is outdated. Mark it in no
  file read at `commit`.
- **A released item that did not arrive comes back in `HeldItems`** with `undelivered`. At `refused` it was not written:
  show its `reason`, and let the person release, edit or refuse it again. At `unknown` it may stand at the pull request:
  let the person look there, and offer only `refuse`, which takes it off the list. It stays over later runs until a
  person decides it, and counts in `held` of `ReviewOpen` and of the task.
- **A signed merge is seen whole before it is signed.** `SignedMergePrepare` answers the address, the two commits and the
  whole diff; `SignedMergeMake` merges exactly those, and refuses as `BranchMoved` when the branch has moved.
- **A gate belongs to one repository**; without `repository` it is the one the project file lies in.
- **`Reject` keeps the work**: only the request is gone.
- **A large review comes in pages**, which `ReviewPage` reads on. `Review` and `Approve` refuse a push too large
  to be read at all as `PushTooLarge`; the push goes on waiting.

Every call, member and error: [the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/gate/main.tsp),
generated as [OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/gate.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/gate.yaml).
