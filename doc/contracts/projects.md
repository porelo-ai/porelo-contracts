# Projects

The projects of this machine and their repositories: taking them in, starting in a new checkout, backing them up and
removing them.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /Projects/TrustHostKey` with

```json
{"host": "git.example.org", "fingerprint": "SHA256:uNiVztksCsDhcc0u9e8BrjhxxX2lOMF8sFvpVJ5vK8E"}
```

is answered with

```json
{
  "recorded": true,
  "type": "ssh-ed25519",
  "fingerprint": "SHA256:uNiVztksCsDhcc0u9e8BrjhxxX2lOMF8sFvpVJ5vK8E",
  "detail": ""
}
```

## What it does

- **`WatchProjects`** lists the projects and goes on at each change.
- **`FirstStart`** says what a first start in a checkout would set up, and **`ConfirmFirstStart`** does it after the
  person's yes.
- **`AddToDefault`** enters a repository in `default`, by its address or by a checkout on this machine.
- **`ForgeRepositories`** and **`RepositoryBranches`** offer what a person can pick from.
- **`HostKeys`** shows the keys of a git host, and **`TrustHostKey`** records the one the person confirmed.
- **`Subtrees`** and **`PullSubtrees`** keep the parts of a checkout that come from elsewhere up to date.
- **`Backups`**, **`RestoreBackup`**, **`RemoveProject`**, **`Clear`** and **`Prune`** keep and clear away.

## What to know

- **A yes names what was shown**: it carries the hash or the fingerprint of it. If that has changed since, nothing is
  done and you ask the person again.
- **`RemoveProject`, `Clear` and `RestoreBackup` refuse while pushed work waits for a review**, unless you pass `force`,
  which destroys it. With `dryRun` they only say what would happen.
- **`Prune` removes only with `apply`**, and **`DeleteBackup` may take the only copy** of work that never reached the
  gate.
- **`default` is a project every machine has.** A start in a checkout stays in it, also when a project names the
  checkout's `origin` or the checkout holds a `project.yml`: a project counts only when a start names it.
- **`AddToDefault` takes exactly one of `upstream` and `checkout`.** With `checkout`, approved work goes back into that
  checkout. Take the entry from the answer; do not look for it by the address you sent.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/projects/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/projects.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/projects.yaml).
