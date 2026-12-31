# The contracts

Every interface Porelo defines, with its version, who serves it and who calls it. Each has a page of its own, which says
what it is for and what a caller has to know.

## What the daemon serves

`porelod` serves these on the person's socket, and a part of them on the socket of each task. The command line, the
window, the IDE plugin, the planner and porelo-mcp call them.

| Contract | Version | What it is |
|---|---|---|
| [`TaskControl`](contracts/task-control.md) | 1.16 | What tasks there are, how one starts, runs and ends, and what this daemon is; `Info` names the other contracts |
| [`TaskFiles`](contracts/task-files.md) | 1.3 | Files handed to a running task, and files a person takes out of a task |
| [`TaskReports`](contracts/task-reports.md) | 1.1 | What a task reports and shows to whoever started it |
| [`TaskHistory`](contracts/task-history.md) | 1.2 | What a task wrote and used: logs, usage, work records |
| [`TaskCertificates`](contracts/task-certificates.md) | 1.3 | The certificates of tasks, and what is signed and checked with them |
| [`TaskCare`](contracts/task-care.md) | 1.1 | Holds, the emergency stop, captions, images, and what a task still holds |
| [`Projects`](contracts/projects.md) | 2.1 | The projects of this machine and their repositories |
| [`Egress`](contracts/egress.md) | 2.0 | What a task may reach, and the questions about the addresses it may not |
| [`Vault`](contracts/vault.md) | 1.2 | The credentials of the account, never their values |
| [`Gate`](contracts/gate.md) | 1.8 | The review of what tasks pushed, and the way of approved work into its checkout or to its forge |
| [`Agents`](contracts/agents.md) | 1.1 | The model providers, models, agents and ecosystems of this machine |
| [`Messaging`](contracts/messaging.md) | 1.2 | The conversations of a project, and the messages held for a person |
| [`Machine`](contracts/machine.md) | 1.3 | This machine: its checks, limits, installation and folders |
| [`Events`](contracts/events.md) | 1.1 | The account's event log |

`generated/openapi/daemon.json` joins these fourteen in one document, and `daemon-task.json` is the same without the
members a task is not offered.

[`Clearance`](contracts/clearance.md) 1.0 stands beside them: the blocked connections of one task and the answers about
them. The watcher of the task's network block serves it on a socket of its own; `porelod` and the command line call it.

## Between the daemon and its adapters

An adapter is a program of its own on a socket of its own.

| Contract | Version | What it is | Served by | Called by |
|---|---|---|---|---|
| [`Adapter`](contracts/adapter.md) | 2.1 | What an adapter is and which services it offers | every adapter | `porelod`, the command line, the planner |
| [`Agent`](contracts/agent.md) | 8.2 | How a coding agent is set up, started and read | porelo-claude-code, porelo-pi, porelo-omp, porelo-codex, porelo-agy | `porelod` |
| [`Build`](contracts/build.md) | 4.0 | Where a branch points, and what a commit's build did | porelo-adapters | `porelod`, the command line, the gate, the planner |
| [`Review`](contracts/review.md) | 3.1 | A pull request's review: its facts, its conversation, its merge | porelo-adapters | the same |
| [`Directory`](contracts/directory.md) | 2.1 | The accounts, keys, organizations and repositories of a forge | porelo-adapters | the same |
| [`Admin`](contracts/admin.md) | 2.0 | Deploy keys, and a repository created | porelo-adapters | the same |
| [`Ecosystem`](contracts/ecosystem.md) | 7.0 | What a build tool's project needs in a task | porelo-ecosystems | `porelod` |
| [`Issues`](contracts/issues.md) | 3.0 | The issues of a tracker, read as views and changed by commands | porelo-adapters | the planner |

## Programs, run by a command line

These have no calls and no socket: the contract is a command line and the JSON documents it prints. `Setup` also holds the
record that porelo and porelo-host write.

| Contract | Version | What it is | Served by | Run by |
|---|---|---|---|---|
| [`Transport`](transport.md) | 1.0 | Carries signed messages between Porelo installations | porelo-message-matrix | `porelod` |
| [`Filter`](filter.md) | 1.1 | Judges a message before it goes on | porelo-message-sluice | `porelod` |
| [`Setup`](setup.md) | 1.1 | Sets up a machine for Porelo, says what is on it, and takes Porelo off again | porelo | a person, porelo-host, the window |

## The planner

| Contract | Version | What it is | Served by | Called by |
|---|---|---|---|---|
| [`Planner`](contracts/planner.md) | 8.1 | The planning board of a project and the work on it | porelo-planner | the planner's screen in the window, porelo-mcp |

It alone keeps paths, methods and errors in the way of a resource; every other call is `POST /<Contract>/<Method>`, but
for `GET /openapi`, by which the daemon answers its own description.

Any call may carry the trace it belongs to in the W3C headers `traceparent` and `tracestate`; they are no part of a
contract, and a malformed one refuses no call.

## What is not here

- An interface Porelo does not define: a forge's, Matrix's or a model provider's.
- The list of machines a program connects to, a file format of porelo-connections.
- The tools porelo-mcp offers, which it builds from these contracts.
