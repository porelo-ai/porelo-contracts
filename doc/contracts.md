# The contracts

Every interface Porelo defines, with its version, who serves it and who calls it. The version is the one in the
contract's source, `spec/<contract>/main.tsp`; what each call does is written there and in every file generated from it.

## What the daemon serves

`porelod` serves these on the person's socket, and a part of them on the socket of each task. The command line, the
window, the IDE plugin, the planner and porelo-mcp call them.

| Contract | Version | What it is |
|---|---|---|
| `TaskControl` | 1.0 | What tasks there are, how one starts, runs and ends, and what this daemon is; `Info` names the other contracts |
| `TaskFiles` | 1.0 | Files handed to a running task |
| `TaskReports` | 1.0 | What a task reports and shows to whoever started it |
| `TaskHistory` | 1.0 | What a task wrote and used: logs, usage, work records |
| `TaskCertificates` | 1.0 | The certificates of tasks, and what is signed and checked with them |
| `TaskCare` | 1.0 | Holds, the emergency stop, captions, images, and what a task still holds |
| `Projects` | 1.0 | The projects of this machine and their repositories |
| `Egress` | 1.0 | What a task may reach, and the questions about what it may not |
| `Vault` | 1.0 | The credentials of the account, never their values |
| `Gate` | 1.0 | The review of what tasks pushed, and the way of approved work to its forge |
| `Agents` | 1.0 | The model providers, models, agents and ecosystems of this machine |
| `Messaging` | 1.0 | The conversations of a project, and the messages held for a person |
| `Machine` | 1.0 | This machine: its checks, limits, installation and folders |
| `Events` | 1.0 | The account's event log |

`generated/openapi/daemon.json` joins these fourteen in one document, and `daemon-task.json` is the same without the
members a task is not offered.

`Clearance` 1.0 stands beside them: the blocked connections of one task and the answers about them. The watcher of the
task's network block serves it on a socket of its own; `porelod` and the command line call it.

## Between the daemon and its adapters

An adapter is a program of its own on a socket of its own.

| Contract | Version | What it is | Served by | Called by |
|---|---|---|---|---|
| `Adapter` | 2.0 | What an adapter is and which services it offers | every adapter | `porelod`, the command line, the planner |
| `Agent` | 8.0 | How a coding agent is set up, started and read | porelo-claude-code, porelo-pi, porelo-omp, porelo-codex, porelo-agy | `porelod` |
| `Build` | 4.0 | Where a branch points, and what a commit's build did | porelo-adapters | `porelod`, the command line, the gate, the planner |
| `Review` | 3.0 | A pull request's review: its facts, its conversation, its merge | porelo-adapters | the same |
| `Directory` | 2.0 | The accounts, keys, organizations and repositories of a forge | porelo-adapters | the same |
| `Admin` | 2.0 | Deploy keys, and a repository created | porelo-adapters | the same |
| `Ecosystem` | 5.0 | What a build tool's project needs in a task | porelo-ecosystems | `porelod` |
| `Issues` | 2.0 | The issues of a tracker, read as views and changed by commands | porelo-adapters | the planner |

## Programs Porelo runs

These have no calls and no socket: the contract is a command line and the JSON documents it prints.

| Contract | Version | What it is | Served by | Run by | Command line |
|---|---|---|---|---|---|
| `Transport` | 1.0 | Carries signed messages between Porelo installations | porelo-message-matrix | `porelod` | [transport.md](transport.md) |
| `Filter` | 1.0 | Judges a message before it goes on | porelo-message-sluice | `porelod` | [filter.md](filter.md) |

## The planner

| Contract | Version | What it is | Served by | Called by |
|---|---|---|---|---|
| `Planner` | 1.0 | The planning board of a project and the work on it | porelo-planner | the planner's screen in the window, porelo-mcp |

It alone keeps paths, methods and errors in the way of a resource; every other call is `POST /<Contract>/<Method>`.

## What is not here

- An interface Porelo does not define: a forge's, Matrix's or a model provider's.
- The list of machines a program connects to, a file format of porelo-connections.
- The tools porelo-mcp offers, which it builds from these contracts.
